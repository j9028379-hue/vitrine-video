#!/usr/bin/env python3
"""Deep, read-only inspection of APKs extracted from a delivery candidate.

The inspector never changes application sources or the APK. It uses Android
build-tools on the runner, extracts each APK with unzip, compares extracted
assets by path and SHA-256, parses DEX class descriptors, and runs the independent
JSDOM journey against the extracted JavaScript. It writes a report even when a
check fails so CI can retain the evidence without publishing a final delivery.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import struct
import subprocess
import sys
import zipfile
from collections import Counter

REFERENCE = "781b3b2667ae18704f0f1ceaa3ceb06646556b37"
ROOT = Path(__file__).resolve().parents[1]
STATE_KEY = "vitrine-livraison-moteur-state-v1"
QA_ACTIVITY = "com.vitrinevideo.delivery.QaSubscriptionPreviewActivity"
QA_DESCRIPTOR = "Lcom/vitrinevideo/delivery/QaSubscriptionPreviewActivity;"
QA_URL = "file:///android_asset/mockup/v17/etapes/index.html?ecran=expire&lang=fr"

# These are the exact Sync exclusions declared in vitrine-video-app/build.gradle.kts.
# They are not a blanket permission to drop or change a V17 resource.
EXCLUDED_PREFIXES = ("mockup/v10/", "mockup/assets/")
EXCLUDED_FILES = {
    "mockup/vitrine-video-maquette.html",
    "mockup/android-bridge.js",
    "mockup/android-host.css",
    "config/global-music-approval-policy.json",
}
OLD_SURFACES = {
    "assets/mockup/vitrine-video-maquette.html",
    "assets/mockup/android-bridge.js",
    "assets/mockup/android-host.css",
    "assets/mockup/v10/index.html",
}
# Exact APK member paths only. No wildcard or blanket generated-file allowance.
GENERATED_WHITELIST: dict[str, str] = {}
PROTECTED_SOURCES = (
    "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt",
    "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt",
    "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/player/VitrineMediaPlayer.kt",
    "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt",
    "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt",
    "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt",
    "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateFormContract.kt",
)
REQUIRED_DEFINED_CLASSES = {
    "CaptureActivity": "Lcom/vitrinevideo/delivery/CaptureActivity;",
    "DeliveryMainActivity": "Lcom/vitrinevideo/delivery/DeliveryMainActivity;",
    "CameraXSceneRecorder": "Lcom/vitrinevideo/app/camera/CameraXSceneRecorder;",
    "SessionLifecycleManager": "Lcom/vitrinevideo/app/flow/SessionLifecycleManager;",
    "VitrineMediaPlayer": "Lcom/vitrinevideo/app/player/VitrineMediaPlayer;",
    "VitrineRenderEngine": "Lcom/vitrinevideo/engine/api/VitrineRenderEngine;",
    "Media3RenderPipeline": "Lcom/vitrinevideo/engine/export/Media3RenderPipeline;",
}
REQUIRED_DEPENDENCY_CLASSES = {
    "CameraSelector": "Landroidx/camera/core/CameraSelector;",
    "CameraXPreview": "Landroidx/camera/core/Preview;",
    "CameraXProcessProvider": "Landroidx/camera/lifecycle/ProcessCameraProvider;",
    "CameraXRecorder": "Landroidx/camera/video/Recorder;",
    "CameraXVideoCapture": "Landroidx/camera/video/VideoCapture;",
    "CameraXPreviewView": "Landroidx/camera/view/PreviewView;",
    "Media3ExoPlayer": "Landroidx/media3/exoplayer/ExoPlayer;",
    "Media3Transformer": "Landroidx/media3/transformer/Transformer;",
    "Media3Player": "Landroidx/media3/common/Player;",
}
CLASS_IDENTICAL = "identique"
CLASS_GENERATED = "générée volontairement"
CLASS_ADAPTED = "adaptée Android"
CLASS_MISSING = "manquante"
CLASS_UNEXPECTED = "inattendue"
CLASS_MODIFIED = "modifiée sans justification"
EXPECTED_METADATA = {
    "debug": {
        "applicationId": "com.vitrinevideo.app",
        "versionName": "1.0.0",
        "versionCode": "1",
        "minSdkVersion": "23",
        "targetSdkVersion": "35",
        "launcher": "com.vitrinevideo.delivery.DeliveryMainActivity",
    },
    "release": {
        "applicationId": "com.vitrinevideo.app",
        "versionName": "1.0.0",
        "versionCode": "1",
        "minSdkVersion": "23",
        "targetSdkVersion": "35",
        "launcher": "com.vitrinevideo.delivery.DeliveryMainActivity",
    },
    "device-tests": {
        "applicationId": "com.vitrinevideo.app.test",
        "versionName": "1.0.0",
        "versionCode": "1",
        "minSdkVersion": "23",
        "targetSdkVersion": "35",
        "launcher": None,
    },
}


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def write_text(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8")


def write_json(path: Path, value) -> None:
    write_text(path, json.dumps(value, ensure_ascii=False, indent=2, sort_keys=True) + "\n")


def run_command(command: list[str], cwd: Path | None = None, timeout: int = 180) -> subprocess.CompletedProcess:
    return subprocess.run(command, cwd=cwd, capture_output=True, text=True, timeout=timeout)


def excluded_source(relative: str) -> bool:
    return relative in EXCLUDED_FILES or any(relative.startswith(prefix) for prefix in EXCLUDED_PREFIXES)


def is_v17_member(member: str) -> bool:
    return member.startswith("assets/mockup/v17/")


def is_critical_member(member: str) -> bool:
    return (
        is_v17_member(member)
        or member.startswith("assets/packages/")
        or member in {
            "assets/pack-contracts.json",
            "assets/pack-contracts.js",
            "assets/livraison-moteur-adapter.js",
            "assets/livraison-moteur-native.js",
        }
    )


def uleb128(data: bytes, offset: int) -> tuple[int, int]:
    value = 0
    shift = 0
    for index in range(5):
        if offset + index >= len(data):
            raise ValueError("DEX uleb128 tronqué")
        byte = data[offset + index]
        value |= (byte & 0x7F) << shift
        if not byte & 0x80:
            return value, offset + index + 1
        shift += 7
    raise ValueError("DEX uleb128 invalide")


def read_dex(path: Path) -> dict:
    """Read DEX class descriptors without decompiling or rewriting bytecode."""
    data = path.read_bytes()
    if len(data) < 0x70 or not data.startswith(b"dex\n"):
        raise ValueError(f"DEX invalide: {path.name}")
    string_count, string_offset = struct.unpack_from("<II", data, 0x38)
    type_count, type_offset = struct.unpack_from("<II", data, 0x40)
    class_count, class_offset = struct.unpack_from("<II", data, 0x60)
    if not all((string_count, string_offset, type_count, type_offset, class_count, class_offset)):
        raise ValueError(f"DEX sans tables attendues: {path.name}")
    strings: list[str] = []
    for index in range(string_count):
        string_data_offset = struct.unpack_from("<I", data, string_offset + index * 4)[0]
        _, cursor = uleb128(data, string_data_offset)
        end = data.find(b"\x00", cursor)
        if end < 0:
            raise ValueError(f"chaîne DEX non terminée: {path.name}")
        strings.append(data[cursor:end].decode("utf-8", errors="replace"))
    descriptors: list[str] = []
    for index in range(type_count):
        descriptor_index = struct.unpack_from("<I", data, type_offset + index * 4)[0]
        descriptors.append(strings[descriptor_index])
    defined: list[str] = []
    for index in range(class_count):
        class_index = struct.unpack_from("<I", data, class_offset + index * 32)[0]
        defined.append(descriptors[class_index])
    return {
        "file": path.name,
        "defined": set(defined),
        "referenced": set(descriptors),
        "raw": data,
    }


def parse_badging(text: str) -> dict:
    result: dict = {"permissions": [], "launchable_activities": []}
    package = re.search(
        r"package: name='([^']+)'[^\n]*versionCode='([^']+)'[^\n]*versionName='([^']+)'", text
    )
    if package:
        result.update(applicationId=package.group(1), versionCode=package.group(2), versionName=package.group(3))
    for key, pattern in (
        ("minSdkVersion", r"sdkVersion:'([^']+)'"),
        ("targetSdkVersion", r"targetSdkVersion:'([^']+)'"),
    ):
        match = re.search(pattern, text)
        if match:
            result[key] = match.group(1)
    result["launchable_activities"] = re.findall(r"launchable-activity: name='([^']+)'", text)
    result["permissions"] = re.findall(r"uses-permission: name='([^']+)'", text)
    return result


def certificate_digests(text: str) -> list[str]:
    return re.findall(r"SHA-256 digest:\s*([0-9A-Fa-f]{64})", text)


class Inspection:
    def __init__(self, repo: Path, output: Path, commit: str, run_id: str, reference: str,
                 manifest: Path | None = None, r8_mapping: Path | None = None):
        self.repo = repo.resolve()
        self.output = output.resolve()
        self.work = self.output / "inspection-work"
        self.evidence = self.output / "evidence"
        self.commit = commit
        self.run_id = str(run_id)
        self.reference = reference
        self.manifest_path = manifest.resolve() if manifest else None
        self.r8_mapping_path = r8_mapping.resolve() if r8_mapping else None
        self.manifest: dict = {}
        self.r8_mapping: dict[str, str] = {}
        self.findings: list[dict] = []
        self.results: dict[str, dict] = {}
        self.annotation_count = 0
        self.work.mkdir(parents=True, exist_ok=True)
        self.evidence.mkdir(parents=True, exist_ok=True)

    def finding(self, kind: str, severity: str, category: str, message: str, path: str | None = None, evidence: str | None = None) -> None:
        row = {
            "apk": kind,
            "severity": severity,
            "category": category,
            "path": path,
            "message": message,
            "evidence": evidence,
        }
        self.findings.append(row)
        self.results.setdefault(kind, {"findings": []})["findings"].append(row)
        location = f" [{path}]" if path else ""
        print(f"{severity} {kind} {category}{location}: {message}", file=sys.stderr)
        if severity in ("P0", "P1") and self.annotation_count < 50:
            annotation = f"{kind} {category}{location}: {message}"
            annotation = annotation.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
            print(f"::error title=APK deep inspection::{annotation}", file=sys.stderr)
            self.annotation_count += 1

    def require(self, kind: str, condition: bool, severity: str, category: str, message: str, path: str | None = None, evidence: str | None = None) -> None:
        if not condition:
            self.finding(kind, severity, category, message, path, evidence)

    @staticmethod
    def descriptor_from_mapping_name(name: str) -> str:
        return "L" + name.strip().replace(".", "/") + ";"

    def check_manifest(self) -> None:
        if self.manifest_path is None:
            self.finding("global", "P0", "provenance", "manifeste de candidat obligatoire", evidence="MANIFEST.json")
            return
        try:
            self.manifest = json.loads(self.manifest_path.read_text(encoding="utf-8"))
        except Exception as error:
            self.finding("global", "P0", "provenance", f"manifeste illisible: {error}", evidence=str(self.manifest_path))
            return
        expected_scalars = {
            "commit": self.commit,
            "workflow_run": str(self.run_id),
            "reference": self.reference,
            "release_apk": "VitrineVideo-release.apk",
            "debug_apk": "VitrineVideo-debug.apk",
            "device_test_apk": "VitrineVideo-device-tests.apk",
        }
        for key, expected in expected_scalars.items():
            self.require("global", str(self.manifeste_value(key)) == expected, "P0", "provenance",
                         f"manifeste {key}: attendu {expected}, obtenu {self.manifeste_value(key)}",
                         evidence=str(self.manifest_path))
        self.require("global", self.manifest.get("candidate") is True, "P0", "provenance",
                     "le candidat F doit être explicitement marqué candidate=true", evidence=str(self.manifest_path))
        self.require("global", self.manifest.get("final_delivery") is False, "P0", "provenance",
                     "F ne doit pas être présenté comme la livraison finale", evidence=str(self.manifest_path))
        self.require("global", self.manifest.get("inspection_required") == "G", "P0", "provenance",
                     "le candidat doit imposer le contrôle G", evidence=str(self.manifest_path))
        apks = self.manifest.get("apks")
        self.require("global", isinstance(apks, dict) and len(apks) == 3, "P0", "provenance",
                     "manifeste: apks doit contenir Debug, Release et device-tests", evidence=str(self.manifest_path))
        if isinstance(apks, dict):
            for name in expected_scalars.values():
                if name.endswith(".apk") and name not in apks:
                    self.finding("global", "P0", "provenance", f"manifeste sans empreinte pour {name}", evidence=str(self.manifest_path))

    def manifeste_value(self, key: str):
        # Kept as a separate method so a malformed JSON value cannot crash the
        # evidence renderer before the report is written.
        return self.manifest.get(key)

    def read_r8_mapping(self) -> None:
        if self.r8_mapping_path is None:
            return
        try:
            for line in self.r8_mapping_path.read_text(encoding="utf-8").splitlines():
                if not line or line[0].isspace():
                    continue
                match = re.match(r"^(\S+)\s+->\s+(\S+):", line)
                if match:
                    self.r8_mapping[self.descriptor_from_mapping_name(match.group(1))] = \
                        self.descriptor_from_mapping_name(match.group(2))
        except Exception as error:
            self.finding("global", "P0", "r8_mapping", f"mapping R8 illisible: {error}", evidence=str(self.r8_mapping_path))

    def binary_identity(self, original: str) -> dict:
        mapped = self.r8_mapping.get(original)
        binary = mapped or original
        return {"original": original, "binary": binary, "mapped": bool(mapped)}

    def tool(self, kind: str, name: str, command: list[str], optional: bool = False) -> subprocess.CompletedProcess | None:
        target = self.work / kind / "android-tools" / f"{name}.log"
        try:
            completed = run_command(command, cwd=self.repo)
            write_text(target, "$ " + " ".join(command) + "\n\n" + completed.stdout + completed.stderr)
            if completed.returncode != 0:
                level = "P2" if optional else "P0"
                self.finding(kind, level, "outil_android", f"échec {name} (code {completed.returncode})", evidence=str(target))
            return completed
        except Exception as error:
            write_text(target, f"{type(error).__name__}: {error}\n")
            if not optional:
                self.finding(kind, "P0", "outil_android", f"outil {name} indisponible: {error}", evidence=str(target))
            else:
                self.finding(kind, "P2", "outil_optionnel", f"{name} non disponible: {error}", evidence=str(target))
            return None

    def check_protected_sources(self) -> dict:
        rows = []
        for relative in PROTECTED_SOURCES:
            current = self.repo / relative
            try:
                historical = subprocess.run(
                    ["git", "show", f"{self.reference}:{relative}"], cwd=self.repo, capture_output=True
                )
                if historical.returncode != 0:
                    self.finding("global", "P0", "source_protegee", f"référence historique illisible: {relative}", relative, historical.stderr.decode("utf-8", errors="replace"))
                    rows.append({"path": relative, "status": "référence_illisible"})
                    continue
                expected = historical.stdout
                actual = current.read_bytes()
                row = {
                    "path": relative,
                    "reference_sha256": sha256_bytes(expected),
                    "current_sha256": sha256_bytes(actual),
                    "status": "identique" if actual == expected else "modifié_sans_justification",
                }
                rows.append(row)
                self.require(
                    "global", actual == expected, "P0", "source_protegee",
                    f"source native protégée différente de {self.reference}", relative,
                    f"référence={row['reference_sha256']} actuelle={row['current_sha256']}",
                )
            except Exception as error:
                self.finding("global", "P0", "source_protegee", f"contrôle impossible: {relative}: {error}", relative)
                rows.append({"path": relative, "status": "contrôle_impossible"})
        write_json(self.output / "protected-native-sources.json", rows)
        return {row["path"]: row for row in rows}

    def check_source_audit(self) -> None:
        completed = self.tool("global", "source-v17-audit", [
            sys.executable, "tools/verify_v17_delivery.py", "--source"
        ])
        if completed is not None and completed.returncode != 0:
            # tool() already records P0; retain a specific category as well.
            self.finding("global", "P0", "audit_source", "audit source V17 existant en échec", evidence="source-v17-audit.log")

    def extract(self, kind: str, apk: Path) -> tuple[Path | None, dict]:
        target = self.work / kind / "extracted"
        if target.exists():
            shutil.rmtree(target)
        target.mkdir(parents=True, exist_ok=True)
        info: dict = {"apk": str(apk), "extracted_path": str(target), "members": []}
        try:
            with zipfile.ZipFile(apk) as archive:
                bad = archive.testzip()
                self.require(kind, bad is None, "P0", "integrite_zip", f"entrée ZIP corrompue: {bad}", evidence=apk.name)
                names = archive.namelist()
                info["members"] = names
                for name in names:
                    pure = Path(name)
                    self.require(kind, not pure.is_absolute() and ".." not in pure.parts, "P0", "chemin_apk", f"chemin ZIP dangereux: {name}", name)
                self.require(kind, any(name == "classes.dex" or (name.startswith("classes") and name.endswith(".dex")) for name in names),
                             "P0", "dex", "APK sans DEX", evidence=apk.name)
            completed = self.tool(kind, "unzip-test", ["unzip", "-tq", str(apk)])
            self.require(kind, completed is not None and completed.returncode == 0, "P0", "integrite_zip", "unzip -tq a échoué", evidence=apk.name)
            completed = self.tool(kind, "unzip-extract", ["unzip", "-q", str(apk), "-d", str(target)])
            self.require(kind, completed is not None and completed.returncode == 0, "P0", "extraction", "extraction unzip impossible", evidence=str(target))
            info["extracted"] = target.is_dir()
            info["file_count"] = sum(1 for path in target.rglob("*") if path.is_file()) if target.is_dir() else 0
        except Exception as error:
            self.finding(kind, "P0", "extraction", f"extraction interrompue: {error}", evidence=str(apk))
            info["error"] = str(error)
        return (target if target.is_dir() else None), info

    def android_tools(self, kind: str, apk: Path) -> dict:
        android_home = Path(os.environ.get("ANDROID_HOME", os.environ.get("ANDROID_SDK_ROOT", "")))
        build_tools = android_home / "build-tools" / os.environ.get("ANDROID_BUILD_TOOLS", "35.0.0")
        tools = {
            "aapt": build_tools / "aapt",
            "apksigner": build_tools / "apksigner",
            "zipalign": build_tools / "zipalign",
        }
        apkanalyzer = shutil.which("apkanalyzer")
        if not apkanalyzer and android_home:
            candidates = sorted(android_home.glob("cmdline-tools/*/bin/apkanalyzer"))
            apkanalyzer = str(candidates[0]) if candidates else None
        result: dict = {"tools": {name: str(path) for name, path in tools.items()}, "apkanalyzer": apkanalyzer}
        for name, path in tools.items():
            self.require(kind, path.is_file() and os.access(path, os.X_OK), "P0", "outils_android", f"outil requis absent: {path}", evidence=name)
        if not all(path.is_file() for path in tools.values()):
            return result
        badging = self.tool(kind, "aapt-badging", [str(tools["aapt"]), "dump", "badging", str(apk)])
        xmltree = self.tool(kind, "aapt-manifest", [str(tools["aapt"]), "dump", "xmltree", str(apk), "AndroidManifest.xml"])
        signature = self.tool(kind, "apksigner", [str(tools["apksigner"]), "verify", "--verbose", "--print-certs", str(apk)])
        aligned = self.tool(kind, "zipalign", [str(tools["zipalign"]), "-c", "4", str(apk)])
        checksum = self.tool(kind, "sha256sum", ["sha256sum", str(apk)])
        if apkanalyzer:
            self.tool(kind, "apkanalyzer-manifest", [apkanalyzer, "manifest", "print", str(apk)], optional=True)
            self.tool(kind, "apkanalyzer-dex", [apkanalyzer, "dex", "packages", str(apk)], optional=True)
        else:
            self.finding(kind, "P2", "outil_optionnel", "apkanalyzer absent; aapt et parsing DEX Python sont utilisés", evidence="aapt-manifest.log")
        result.update(
            badging=badging.stdout if badging else "",
            manifest_xmltree=xmltree.stdout if xmltree else "",
            signature=signature.stdout + signature.stderr if signature else "",
            zipalign_ok=bool(aligned and aligned.returncode == 0),
            unzip_sha256=checksum.stdout if checksum else "",
            metadata=parse_badging(badging.stdout if badging else ""),
            certificate_sha256=certificate_digests(signature.stdout + signature.stderr if signature else ""),
        )
        self.require(kind, bool(result["metadata"]), "P0", "metadonnees", "métadonnées Android illisibles", evidence="aapt-badging.log")
        self.require(kind, result["zipalign_ok"], "P0", "zipalign", "alignement ZIP invalide", evidence=apk.name)
        self.require(kind, bool(result["certificate_sha256"]), "P0", "signature", "certificat de signature illisible", evidence="apksigner.log")
        return result

    def check_metadata(self, kind: str, tools: dict) -> None:
        expected = EXPECTED_METADATA[kind]
        metadata = tools.get("metadata", {})
        for key in ("applicationId", "versionName", "versionCode", "minSdkVersion", "targetSdkVersion"):
            self.require(kind, metadata.get(key) == expected[key], "P0", "identite_apk",
                         f"{key}: attendu {expected[key]}, obtenu {metadata.get(key)}", evidence="aapt-badging.log")
        launchers = metadata.get("launchable_activities", [])
        if expected["launcher"]:
            self.require(kind, expected["launcher"] in launchers, "P0", "activite_principale",
                         f"activité principale absente: {expected['launcher']}", evidence="aapt-badging.log")
        if kind in ("debug", "release"):
            permissions = set(metadata.get("permissions", []))
            for permission in ("android.permission.CAMERA", "android.permission.RECORD_AUDIO"):
                self.require(kind, permission in permissions, "P0", "permissions", f"permission absente: {permission}", evidence="aapt-badging.log")
            manifest_text = tools.get("manifest_xmltree", "")
            self.require(kind, "com.vitrinevideo.delivery.DeliveryMainActivity" in manifest_text,
                         "P0", "manifest", "DeliveryMainActivity absent du manifeste binaire", evidence="aapt-manifest.log")
            qa_present = QA_ACTIVITY in manifest_text
            self.require(kind, qa_present == (kind == "debug"), "P0", "qa_abonnement",
                         f"activité QA attendue={'présente' if kind == 'debug' else 'absente'}, état={qa_present}", evidence="aapt-manifest.log")

    def compare_assets(self, kind: str, extracted: Path) -> dict:
        source_assets = self.repo / "vitrine-video-app/src/main/assets"
        extracted_assets = extracted / "assets"
        expected: dict[str, Path] = {}
        excluded: dict[str, Path] = {}
        for source in source_assets.rglob("*"):
            if not source.is_file():
                continue
            relative = source.relative_to(source_assets).as_posix()
            member = "assets/" + relative
            if excluded_source(relative):
                excluded[member] = source
            else:
                expected[member] = source
        actual: dict[str, Path] = {}
        if extracted_assets.is_dir():
            for target in extracted_assets.rglob("*"):
                if target.is_file():
                    actual["assets/" + target.relative_to(extracted_assets).as_posix()] = target
        inventory = []
        adaptations = []
        counts: Counter = Counter()
        divergent = []

        def add(member: str, classification: str, source: Path | None, target: Path | None,
                severity: str | None = None, message: str | None = None, reason: str | None = None) -> None:
            source_hash = sha256_file(source) if source and source.is_file() else None
            target_hash = sha256_file(target) if target and target.is_file() else None
            size = target.stat().st_size if target and target.is_file() else 0
            row = {
                "path": member,
                "classification": classification,
                "source_sha256": source_hash,
                "extracted_sha256": target_hash,
                "size": size,
                "justification": reason,
            }
            inventory.append(row)
            counts[classification] += 1
            if classification == CLASS_ADAPTED:
                adaptations.append({"path": member, "source_sha256": source_hash, "reason": reason})
            if severity:
                divergent.append(row)
                self.finding(kind, severity, "comparaison_assets", message or classification, member,
                             f"source={source_hash} extrait={target_hash}")

        for member, source in sorted(expected.items()):
            target = actual.get(member)
            if target is None:
                add(member, CLASS_MISSING, source, None, "P0" if is_critical_member(member) else "P1",
                    "fichier source attendu absent de l'APK extrait")
            elif sha256_file(source) != sha256_file(target):
                add(member, CLASS_MODIFIED, source, target, "P0" if is_critical_member(member) else "P1",
                    "SHA-256 différent de la référence du commit")
            else:
                add(member, CLASS_IDENTICAL, source, target)
        for member, source in sorted(excluded.items()):
            target = actual.get(member)
            if target is not None:
                add(member, CLASS_UNEXPECTED, source, target, "P0" if member in OLD_SURFACES else "P1",
                    "ressource exclue par Gradle mais présente dans l'APK")
            else:
                add(member, CLASS_ADAPTED, source, None,
                    reason="Exclu explicitement par prepareLot17Assets dans vitrine-video-app/build.gradle.kts; absence vérifiée dans l'APK")
        for member, target in sorted(actual.items()):
            if member not in expected and member not in excluded:
                # No broad whitelist: a new generated file must be added explicitly
                # with its reason after inspecting evidence.
                if member in GENERATED_WHITELIST:
                    add(member, CLASS_GENERATED, None, target,
                        reason=GENERATED_WHITELIST[member])
                else:
                    add(member, CLASS_UNEXPECTED, None, target, "P0" if member in OLD_SURFACES else "P1",
                        "fichier asset inattendu dans l'APK; aucune liste blanche de génération ne l'autorise")
        v17_count = sum(1 for member in actual if is_v17_member(member))
        self.require(kind, v17_count == 458, "P0", "inventaire_v17", f"attendu 458 fichiers V17 extraits, obtenu {v17_count}", evidence="resources-inventory.json")
        write_json(self.output / f"resources-inventory-{kind}.json", {
            "apk": kind,
            "extracted_assets": str(extracted_assets),
            "counts": dict(sorted(counts.items())),
            "files": sorted(inventory, key=lambda row: row["path"]),
            "divergent": divergent,
            "generated_whitelist": [
                {"path": row["path"], "reason": row["justification"]}
                for row in inventory if row["classification"] == CLASS_GENERATED
            ],
            "android_adaptation_whitelist": adaptations,
        })
        return {"counts": dict(sorted(counts.items())), "inventory": inventory, "divergent": divergent,
                "adaptations": adaptations, "v17_count": v17_count}

    def check_native(self, kind: str, extracted: Path, tools: dict) -> dict:
        dex_files = sorted((extracted).glob("classes*.dex"), key=lambda path: path.name)
        parsed = []
        defined: set[str] = set()
        referenced: set[str] = set()
        raw_dex = b""
        for dex in dex_files:
            try:
                item = read_dex(dex)
                parsed.append({"file": dex.name, "defined_classes": len(item["defined"]), "referenced_types": len(item["referenced"])})
                defined.update(item["defined"])
                referenced.update(item["referenced"])
                raw_dex += item["raw"]
            except Exception as error:
                self.finding(kind, "P0", "dex", f"lecture DEX impossible: {dex.name}: {error}", evidence=str(dex))
        components = {}
        for name, descriptor in REQUIRED_DEFINED_CLASSES.items():
            identity = self.binary_identity(descriptor)
            binary = identity["binary"]
            original_present = descriptor in defined
            binary_present = binary in defined or binary in referenced
            components[name] = {
                **identity,
                "defined": binary in defined,
                "referenced": binary in referenced,
                "status": "identique" if original_present else "obfusqué_mappé" if binary_present and identity["mapped"] else "absent"
            }
            self.require(kind, binary_present, "P0", "composant_natif",
                         f"composant natif absent du DEX (original={descriptor}, binaire={binary})", evidence="classes*.dex")
            if kind == "release" and not identity["mapped"] and not original_present:
                self.finding(kind, "P0", "r8_mapping", f"aucun mapping R8 ne justifie l'absence du nom {descriptor}", evidence=str(self.r8_mapping_path))
        dependencies = {}
        for name, descriptor in REQUIRED_DEPENDENCY_CLASSES.items():
            identity = self.binary_identity(descriptor)
            binary = identity["binary"]
            present = binary in defined or binary in referenced
            dependencies[name] = {**identity, "present": present, "defined": binary in defined}
            self.require(kind, present, "P0", "dependance_native", f"dépendance absente du DEX: {descriptor} (binaire={binary})", evidence="classes*.dex")
        qa = {
            "activity_defined": QA_DESCRIPTOR in defined,
            "url_in_dex": QA_URL.encode("utf-8") in raw_dex,
            "manifest_present": QA_ACTIVITY in tools.get("manifest_xmltree", ""),
        }
        if kind == "debug":
            self.require(kind, all(qa.values()), "P0", "qa_abonnement", "accès QA Debug absent ou incomplet dans le binaire", evidence="DEX/manifeste")
        elif kind == "release":
            self.require(kind, not any(qa.values()), "P0", "qa_abonnement", "accès QA présent dans Release", evidence="DEX/manifeste")
        return {"dex_files": parsed, "defined_class_count": len(defined), "components": components,
                "dependencies": dependencies, "qa": qa}

    def existing_audits(self, kind: str, apk: Path) -> dict:
        if kind == "device-tests":
            return {"status": "non_applicable", "reason": "APK de tests sans assets V17"}
        rows = []
        for script in ("verify_v17_delivery.py", "verify_baseline_apk.py"):
            completed = self.tool(kind, script.replace(".py", ""), [sys.executable, f"tools/{script}", "--apk", str(apk)])
            ok = bool(completed and completed.returncode == 0)
            rows.append({"script": script, "status": "PASS" if ok else "FAIL"})
            self.require(kind, ok, "P0" if script == "verify_v17_delivery.py" else "P1", "audit_existant",
                         f"audit existant en échec: {script}", evidence=script.replace(".py", "") + ".log")
        return {"status": "PASS" if all(row["status"] == "PASS" for row in rows) else "FAIL", "audits": rows}

    def dom_journey(self, kind: str, extracted: Path) -> dict:
        if kind == "device-tests":
            return {"status": "non_applicable"}
        output = self.work / kind / "dom-report.json"
        log = self.work / kind / "dom-harness.log"
        command = [
            shutil.which("node") or "node", str(self.repo / "tools/test_v17_extracted_apk_dom.js"),
            "--assets", str(extracted / "assets"), "--output", str(output),
        ]
        try:
            completed = run_command(command, cwd=self.repo, timeout=240)
            write_text(log, "$ " + " ".join(command) + "\n\n" + completed.stdout + completed.stderr)
            report = json.loads(output.read_text(encoding="utf-8")) if output.is_file() else None
            ok = completed.returncode == 0 and report and report.get("result") == "PASS"
            self.require(kind, bool(ok), "P1", "parcoursDom", "parcours DOM sur assets extraits en échec", evidence=str(log))
            return {"status": "PASS" if ok else "FAIL", "report": report, "log": str(log),
                    "simulation": report.get("simulation") if report else "non disponible"}
        except Exception as error:
            write_text(log, f"{type(error).__name__}: {error}\n")
            self.finding(kind, "P1", "parcoursDom", f"harness DOM impossible: {error}", evidence=str(log))
            return {"status": "FAIL", "log": str(log), "error": str(error)}

    def preserve_evidence(self, kind: str, extracted: Path | None) -> None:
        target = self.evidence / kind
        target.mkdir(parents=True, exist_ok=True)
        for source in (self.work / kind).rglob("*"):
            if source.is_file() and "extracted" not in source.relative_to(self.work / kind).parts:
                destination = target / source.relative_to(self.work / kind)
                destination.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(source, destination)
        if extracted:
            # Small, human-readable proof that the DOM harness really consumed
            # extracted bytes; the full inventory remains in JSON.
            for relative in (
                "assets/livraison-moteur-adapter.js",
                "assets/livraison-moteur-native.js",
                "assets/pack-contracts.js",
                "assets/mockup/v17/etapes/index.html",
                "assets/mockup/v17/etapes/etapes.js",
                "assets/mockup/v17/resultat/index.html",
                "assets/mockup/v17/resultat/resultat.js",
            ):
                source = extracted / relative
                if source.is_file():
                    destination = target / "extracted-proof" / relative
                    destination.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copy2(source, destination)

    def inspect_apk(self, kind: str, apk: Path) -> None:
        result: dict = {"kind": kind, "apk": str(apk), "findings": []}
        self.results[kind] = result
        self.require(kind, apk.is_file() and apk.stat().st_size > 0, "P0", "apk", "APK absent ou vide", evidence=str(apk))
        if not apk.is_file() or apk.stat().st_size == 0:
            return
        result.update(size_bytes=apk.stat().st_size, sha256=sha256_file(apk))
        expected_apk = self.manifest.get("apks", {}).get(apk.name) if isinstance(self.manifest.get("apks"), dict) else None
        if isinstance(expected_apk, dict):
            self.require(kind, expected_apk.get("sha256") == result["sha256"], "P0", "provenance",
                         f"empreinte {apk.name} différente du manifeste candidat", evidence=str(self.manifest_path))
            self.require(kind, int(expected_apk.get("bytes", -1)) == result["size_bytes"], "P0", "provenance",
                         f"taille {apk.name} différente du manifeste candidat", evidence=str(self.manifest_path))
        else:
            self.finding(kind, "P0", "provenance", f"aucune entrée apks pour {apk.name}", evidence=str(self.manifest_path))
        expected_name = {
            "debug": "VitrineVideo-debug.apk",
            "release": "VitrineVideo-release.apk",
            "device-tests": "VitrineVideo-device-tests.apk",
        }[kind]
        self.require(kind, apk.name == expected_name, "P0", "provenance", f"nom APK inattendu: {apk.name}", evidence=str(apk))
        extracted, extraction = self.extract(kind, apk)
        result["extraction"] = extraction
        tools = self.android_tools(kind, apk)
        result["android"] = tools
        self.check_metadata(kind, tools)
        if extracted and kind != "device-tests":
            result["assets"] = self.compare_assets(kind, extracted)
            result["native"] = self.check_native(kind, extracted, tools)
            result["existing_audits"] = self.existing_audits(kind, apk)
            result["dom"] = self.dom_journey(kind, extracted)
            self.preserve_evidence(kind, extracted)
        elif extracted:
            result["assets"] = {"status": "non_applicable", "reason": "APK de tests sans assets V17"}
            result["native"] = {"status": "non_applicable", "reason": "APK de tests sans moteur applicatif"}
            result["existing_audits"] = {"status": "non_applicable", "reason": "APK de tests"}
            result["dom"] = {"status": "non_applicable", "reason": "APK de tests"}
            self.preserve_evidence(kind, extracted)
        else:
            result["existing_audits"] = {"status": "FAIL", "reason": "extraction impossible"}
            result["dom"] = {"status": "FAIL", "reason": "extraction impossible"}
        result["decision"] = "NON CONFORME" if any(row["severity"] in ("P0", "P1") for row in result["findings"]) else "CONFORME"
        write_json(self.output / f"inspection-{kind}.json", result)

    def render(self) -> str:
        blocking = [row for row in self.findings if row["severity"] in ("P0", "P1")]
        warnings = [row for row in self.findings if row["severity"] == "P2"]
        decision = "NON CONFORME" if blocking else "CONFORME"
        lines = [
            "# APK DEEP INSPECTION REPORT",
            "",
            f"- Commit source : `{self.commit}`",
            f"- Run GitHub Actions : `{self.run_id}`",
            f"- Référence native : `{self.reference}`",
            f"- Manifeste candidat : `{self.manifest_path or 'absent'}`",
            f"- Mapping R8 Release : `{self.r8_mapping_path or 'non fourni'}`",
            f"- Décision finale : **{decision}**",
            f"- Anomalies P0/P1 : {len(blocking)} ; avertissements P2 : {len(warnings)}",
            "- Inspection réalisée sur les runners GitHub Actions après extraction des APK du candidat F.",
            "- Les tests DOM utilisent un faux endpoint natif et des doubles média JSDOM ; ils ne valident ni CameraX, ni Media3, ni microphone, ni un MP4 réel.",
            "- Aucune correction de source n'est effectuée dans le runner CI.",
            "",
            "## Résumé des APK",
            "",
            "| APK | Taille | SHA-256 | Extraction | Décision |",
            "|---|---:|---|---|---|",
        ]
        apk_kinds = [kind for kind in sorted(self.results) if kind != "global"]
        for kind in apk_kinds:
            row = self.results[kind]
            lines.append(f"| {kind} | {row.get('size_bytes', 0)} | `{row.get('sha256', 'indisponible')}` | `{row.get('extraction', {}).get('extracted_path', 'extraction échouée')}` | {row.get('decision', 'NON CONFORME')} |")
        for kind in apk_kinds:
            row = self.results[kind]
            lines += ["", f"## {kind}", ""]
            metadata = row.get("android", {}).get("metadata", {})
            lines += [
                f"- APK : `{row.get('apk')}`",
                f"- Chemin d'extraction : `{row.get('extraction', {}).get('extracted_path', 'non disponible')}`",
                f"- applicationId : `{metadata.get('applicationId', 'illisible')}` ; versionName : `{metadata.get('versionName', 'illisible')}` ; versionCode : `{metadata.get('versionCode', 'illisible')}`",
                f"- minSdkVersion : `{metadata.get('minSdkVersion', 'illisible')}` ; targetSdkVersion : `{metadata.get('targetSdkVersion', 'illisible')}`",
                f"- Activités lançables : `{metadata.get('launchable_activities', [])}`",
                f"- Permissions : `{metadata.get('permissions', [])}`",
                f"- Certificats SHA-256 : `{row.get('android', {}).get('certificate_sha256', [])}`",
                f"- ZIP aligné : `{row.get('android', {}).get('zipalign_ok', False)}`",
                "",
                "### Inventaire et comparaison V17",
                "",
            ]
            assets = row.get("assets", {})
            if assets.get("status") == "non_applicable":
                lines.append(f"- Inventaire V17 non applicable : `{assets.get('reason')}`")
            else:
                lines.append(f"- Fichiers V17 extraits : `{assets.get('v17_count', 0)}` / 458 attendus.")
                lines.append(f"- Classifications : `{assets.get('counts', {})}`")
                lines.append(f"- Inventaire complet chemin + SHA-256 : `resources-inventory-{kind}.json`.")
                lines.append(f"- Fichiers conformes : `{sum(1 for item in assets.get('inventory', []) if item['classification'] == CLASS_IDENTICAL)}` identiques ; divergences listées ci-dessous.")
                for adaptation in assets.get("adaptations", []):
                    lines.append(f"- Adaptation Android whitelistée : `{adaptation['path']}` — {adaptation['reason']}")
            if assets.get("divergent"):
                lines += ["", "Fichiers divergents :", ""]
                for item in assets["divergent"]:
                    lines.append(f"- `{item['path']}` — **{item['classification']}** — extrait `{item.get('extracted_sha256')}`")
            elif assets.get("status") == "non_applicable":
                lines.append("- Comparaison des assets non applicable à cet APK de tests.")
            else:
                lines.append("- Aucun fichier divergent dans la comparaison des assets.")
            native = row.get("native")
            if native and native.get("status") != "non_applicable":
                lines += ["", "### Composants CameraX / Media3 et pont natif", ""]
                for name, item in native.get("components", {}).items():
                    lines.append(f"- {name} : original=`{item['original']}`, binaire=`{item['binary']}` — {item['status']}, défini={item['defined']}, référencé={item['referenced']}")
                for name, item in native.get("dependencies", {}).items():
                    lines.append(f"- {name} : présent={item['present']}")
                lines.append(f"- DEX lus : `{native.get('dex_files', [])}`")
                lines.append(f"- QA abonnement : `{native.get('qa', {})}`")
            elif native:
                lines += ["", "### Composants CameraX / Media3 et pont natif", "", f"- Non applicable : `{native.get('reason')}`"]
            dom = row.get("dom", {})
            dom_report = dom.get("report") or {}
            lines += ["", "### Parcours DOM sur fichiers extraits", "", f"- Statut : `{dom.get('status')}`", f"- Simulation : `{dom.get('simulation', 'non applicable')}`", f"- Rapport : `{'dom-report.json' if dom_report else 'indisponible'}`"]
            if dom_report.get("steps"):
                lines.append("- Étapes : " + " → ".join(dom_report["steps"]))
            lines += ["", "### Divergence classée", ""]
            kind_findings = [item for item in self.findings if item["apk"] == kind]
            if kind_findings:
                for item in kind_findings:
                    lines.append(f"- **{item['severity']} / {item['category']}** : {item['message']} (`{item.get('path') or 'global'}`)")
            else:
                lines.append("- Aucune divergence P0/P1/P2 détectée pour cet APK.")
        protected_report = self.output / "protected-native-sources.json"
        if protected_report.is_file():
            lines += ["", "## Sources natives protégées", ""]
            for item in json.loads(protected_report.read_text(encoding="utf-8")):
                lines.append(f"- `{item['path']}` — **{item['status']}** — référence `{item.get('reference_sha256')}`, actuelle `{item.get('current_sha256')}`")
        if self.findings:
            lines += ["", "## Registre global des divergences", ""]
            for item in self.findings:
                lines.append(f"- **{item['severity']} / {item['category']}** [{item['apk']}] : {item['message']}")
        else:
            lines += ["", "## Registre global des divergences", "", "- Aucune divergence détectée."]
        lines += [
            "",
            "## Corrections et publication",
            "",
            "- Corrections automatiques dans CI : aucune ; le runner ne modifie jamais les sources pour produire un APK différent du commit.",
            "- Publication finale autorisée uniquement si ce rapport est CONFORME et si G réussit.",
            "- Validation physique CameraX, microphone, quatre captures réelles et montage MP4 : toujours à effectuer par le fondateur.",
            "",
        ]
        write_text(self.output / "APK_DEEP_INSPECTION_REPORT.md", "\n".join(lines))
        write_json(self.output / "APK_DEEP_INSPECTION_REPORT.json", {
            "commit": self.commit,
            "workflow_run": self.run_id,
            "reference": self.reference,
            "decision": decision,
            "findings": self.findings,
            "results": self.results,
        })
        return decision


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", action="append", required=True, type=Path, help="APK à inspecter; répéter pour Debug/Release")
    parser.add_argument("--kind", action="append", required=True, choices=("debug", "release", "device-tests"))
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--repo", type=Path, default=ROOT)
    parser.add_argument("--commit", required=True)
    parser.add_argument("--run-id", required=True)
    parser.add_argument("--reference", default=REFERENCE)
    parser.add_argument("--manifest", type=Path, help="MANIFEST.json du candidat F")
    parser.add_argument("--r8-mapping", type=Path, help="mapping R8 Release fourni par le build")
    args = parser.parse_args()
    if len(args.apk) != len(args.kind):
        parser.error("--apk et --kind doivent avoir le même nombre d'entrées")
    inspection = Inspection(args.repo, args.output, args.commit, args.run_id, args.reference,
                            manifest=args.manifest, r8_mapping=args.r8_mapping)
    try:
        inspection.check_manifest()
        inspection.read_r8_mapping()
        inspection.check_protected_sources()
        inspection.check_source_audit()
        inspection.preserve_evidence("global", None)
        for apk, kind in zip(args.apk, args.kind):
            inspection.inspect_apk(kind, apk.resolve())
    except Exception as error:
        inspection.finding("global", "P0", "inspecteur", f"inspection interrompue: {type(error).__name__}: {error}")
    decision = inspection.render()
    print(f"APK_DEEP_INSPECTION_DECISION={decision}")
    print(f"RAPPORT={inspection.output / 'APK_DEEP_INSPECTION_REPORT.md'}")
    return 1 if decision == "NON CONFORME" else 0


if __name__ == "__main__":
    raise SystemExit(main())
