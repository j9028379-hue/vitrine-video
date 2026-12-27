#!/usr/bin/env python3
"""Read-only assembly contract gate for sources and, optionally, a generated APK.

The checker intentionally does not build, render, deploy, extract an APK to disk,
or modify a package.  Source mode checks the approved assets in the checkout.
APK mode reads the same semantic contracts from ``assets/`` inside the APK and
recursively inspects ZIP assets, including ZIPs nested inside a package.

A static/Node/APK result is not a substitute for Kotlin tests or a phone test.
"""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import subprocess
import sys
import zipfile
from pathlib import Path, PurePosixPath
from typing import Iterable, Iterator

ROOT = Path(__file__).resolve().parents[1]
MAP_PATH = ROOT / "docs/engineering/assembly-wiring-map.json"
APP = ROOT / "vitrine-video-app/src/main/assets"
ENGINE = ROOT / "vitrine-render-engine/src/main/assets"
SCENE_IDS = ["S1", "S2", "S3", "S4"]
DEFAULT_CURRENCY = "FCFA"
MAX_ZIP_DEPTH = 5
MAX_ZIP_BYTES = 128 * 1024 * 1024
MAX_TEXT_BYTES = 8 * 1024 * 1024
TEXT_SUFFIXES = {
    ".css", ".html", ".htm", ".js", ".mjs", ".cjs", ".json", ".kt",
    ".py", ".sh", ".toml", ".xml", ".yaml", ".yml", ".md", ".txt",
}
EXECUTABLE_SUFFIXES = {".js", ".mjs", ".cjs", ".py", ".sh", ".toml", ".yaml", ".yml"}
SKIP_PARTS = {
    ".git", ".arena", ".cache", "build", "node_modules", "design-demo",
    "reference-maquette-v17", "google_drive", "ci-artifacts", "docs",
}

# A dry-run only bundles locally; it is not a Cloudflare deployment.  Documentation
# is handled separately: a command written in a README is not executed by the app.
DEPLOY_RE = re.compile(
    r"\b(?:npx\s+(?:--yes\s+)?wrangler(?:@[\w.-]+)?|wrangler(?:@[\w.-]+)?)"
    r"\s+(?:(?:pages|workers)\s+)?deploy\b",
    re.IGNORECASE,
)
TEST_MARKER_RE = re.compile(
    r"vitrine-lot17-test-pass-end|vitrine-test-lot|"
    r"fin\s+d['’]abonnement\s*\(test\)|end\s+of\s+subscription\s*\(test\)|"
    r"refaire\s+un\s+montage\s*\(test\)|utiliser\s+mes\s+4\s+scènes\s*\(test\)",
    re.IGNORECASE,
)
FORM_METADATA = {
    "schema_version", "template_id", "version", "titre", "title",
    "source_contract", "regles", "groups", "groupes",
}


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def object_value(value):
    return value if isinstance(value, dict) else {}


def array_value(value):
    return value if isinstance(value, list) else []


def clean_relative(path: str) -> str:
    """Normalize a ZIP-relative path and reject traversal/absolute names."""
    if not path or path.startswith("/") or "\\" in path:
        raise ValueError(f"unsafe ZIP path: {path!r}")
    parts: list[str] = []
    for part in PurePosixPath(path).parts:
        if part in ("", "."):
            continue
        if part == "..":
            if not parts:
                raise ValueError(f"ZIP path escapes its root: {path!r}")
            parts.pop()
        else:
            parts.append(part)
    return "/".join(parts)


def resolve_relative(base: str, relative: str) -> str:
    return clean_relative(str(PurePosixPath(base) / relative)) if base else clean_relative(relative)


def contract_root(contract_path: str) -> str:
    # This is the same parent.parent rule used by TemplatePackageLoader.kt.
    parent = PurePosixPath(contract_path).parent.parent
    return "" if str(parent) in ("", ".") else str(parent)


def read_json(data: bytes, label: str):
    try:
        return json.loads(data.decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        raise ValueError(f"invalid JSON in {label}: {exc}") from exc


def form_rows(document) -> list[dict]:
    """Extract fields with the same source shapes accepted by TemplateFormParser."""
    rows: list[dict] = []
    if isinstance(document, list):
        for group in document:
            if not isinstance(group, dict):
                continue
            fields = group.get("champs") or group.get("fields") or []
            rows.extend(field for field in array_value(fields) if isinstance(field, dict))
        return rows
    if not isinstance(document, dict):
        return rows

    # groups/groupes use `id` as their primary key in the Kotlin parser.
    for group_name in ("groups", "groupes"):
        for group in array_value(document.get(group_name)):
            if not isinstance(group, dict):
                continue
            fields = group.get("fields") or group.get("champs") or group.get("questions") or []
            rows.extend(field for field in array_value(fields) if isinstance(field, dict))
    if isinstance(document.get("fields"), list):
        rows.extend(field for field in document["fields"] if isinstance(field, dict))

    if not rows and "champs" not in document and "questions" not in document and "fields" not in document:
        # COMMERCE-T1 uses a JSON object whose string values are the prompts.
        rows = [{"cle": key} for key, value in document.items()
                if isinstance(value, str) and key not in FORM_METADATA]
    if not rows:
        fields = document.get("champs") or document.get("questions") or []
        rows.extend(field for field in array_value(fields) if isinstance(field, dict))
    return rows


def field_key(field: dict, primary: str = "cle") -> str:
    # Keep the parser's fallback order: primary, cle, key, name (id is primary
    # for fields/groups, and is therefore already covered here).
    for name in (primary, "cle", "key", "name", "id"):
        value = field.get(name)
        if value is not None and str(value).strip():
            return str(value).strip()
    return ""


def form_keys_and_required(document) -> tuple[list[str], set[str]]:
    if isinstance(document, list):
        rows = form_rows(document)
        primary = "cle"
    elif isinstance(document, dict) and isinstance(document.get("fields"), list):
        rows = form_rows(document)
        primary = "id"
    elif isinstance(document, dict) and (
        isinstance(document.get("groups"), list) or isinstance(document.get("groupes"), list)
    ):
        rows = form_rows(document)
        primary = "id"
    else:
        rows = form_rows(document)
        primary = "cle"
    keys = [field_key(row, primary) for row in rows]
    required: set[str] = set()
    for row, key in zip(rows, keys):
        if not key:
            continue
        # The Kotlin parser defaults a missing required flag to true.
        if isinstance(row.get("obligatoire"), bool):
            is_required = row["obligatoire"]
        elif isinstance(row.get("required"), bool):
            is_required = row["required"]
        else:
            is_required = True
        if is_required:
            required.add(key)
    return keys, required


def guide_scene_ids(document) -> list[str]:
    """Mirror GuidedCaptureGuideParser's scene numbering, not its presentation."""
    if isinstance(document, list):
        by_scene: dict[str, list] = {}
        for item in document:
            if not isinstance(item, dict):
                continue
            scene = item.get("scene", "")
            if isinstance(scene, str) and re.fullmatch(r"S[1-4]", scene):
                by_scene.setdefault(scene, []).append(item)
        if by_scene:
            return sorted(by_scene, key=lambda value: int(value[1:]))
        return []
    if not isinstance(document, dict):
        return []
    if isinstance(document.get("scenes"), list):
        result = []
        for index, scene in enumerate(document["scenes"]):
            if not isinstance(scene, dict):
                result.append("")
                continue
            raw = str(scene.get("id", ""))
            if raw.isdigit():
                number = int(raw)
            elif re.fullmatch(r"S[1-4]", raw):
                number = int(raw[1:])
            else:
                number = index + 1
            result.append(f"S{number}")
        return result
    rows = document.get("ecrans") or document.get("ecrans_capture") or []
    numbers = {
        int(row.get("scene")) for row in array_value(rows)
        if isinstance(row, dict) and isinstance(row.get("scene"), int) and row.get("scene") > 0
    }
    return [f"S{number}" for number in sorted(numbers)]


def guide_durations(document) -> dict[str, list[float]]:
    """Collect declared positive durations by scene for the capture contract."""
    result: dict[str, list[float]] = {scene: [] for scene in SCENE_IDS}
    rows: list = []
    if isinstance(document, list):
        rows = document
    elif isinstance(document, dict):
        rows = array_value(document.get("scenes")) or array_value(document.get("ecrans")) or array_value(document.get("ecrans_capture"))
    for row in rows:
        if not isinstance(row, dict):
            continue
        raw_scene = row.get("scene", row.get("scene_id", row.get("id", "")))
        if isinstance(raw_scene, int):
            scene = f"S{raw_scene}"
        else:
            scene = str(raw_scene)
            if scene.isdigit():
                scene = f"S{scene}"
        if scene not in result:
            continue
        for key in ("capture", "capture_s", "captureDurationSec", "duree_capture_min_s",
                    "capture_min_s", "arret_automatique_s", "duree_s", "duree_proposee_s",
                    "secondes", "duration_s"):
            value = row.get(key)
            if isinstance(value, (int, float)) and not isinstance(value, bool) and value > 0:
                result[scene].append(float(value))
    return result


def schema_scene_ids(captures) -> list[str]:
    """Read scene coverage from object, array, and prefixItems JSON Schema forms."""
    captures = object_value(captures)
    properties = object_value(captures.get("properties"))
    if properties:
        required = captures.get("required")
        if isinstance(required, list) and required:
            return [str(value) for value in required]
        scene = object_value(properties.get("scene"))
        if isinstance(scene.get("enum"), list):
            return [str(value) for value in scene["enum"]]

    items = object_value(captures.get("items"))
    item_properties = object_value(items.get("properties"))
    scene = object_value(item_properties.get("scene"))
    if isinstance(scene.get("enum"), list):
        return [str(value) for value in scene["enum"]]

    prefix = array_value(captures.get("prefixItems"))
    if prefix:
        result: list[str] = []
        for item in prefix:
            item = object_value(item)
            item_properties = object_value(item.get("properties"))
            scene = object_value(item_properties.get("scene"))
            if scene.get("const") is not None:
                result.append(str(scene["const"]))
            elif isinstance(scene.get("enum"), list) and len(scene["enum"]) == 1:
                result.append(str(scene["enum"][0]))
            else:
                result.append("")
        return result
    return []


def check_timeline(partition: dict, scenes: list, label: str, errors: list[str]) -> None:
    fps = partition.get("fps", 30)
    if not isinstance(fps, (int, float)) or isinstance(fps, bool) or fps <= 0:
        errors.append(f"{label}: fps is missing or invalid")
        return
    cursor = 0
    for index, scene in enumerate(scenes):
        if not isinstance(scene, dict):
            errors.append(f"{label}: scene {index + 1} is not an object")
            continue
        start = end = None
        if "debut" in scene:
            start = scene.get("debut")
            end = scene.get("fin_exclue", scene.get("fin"))
        elif isinstance(scene.get("images_sortie"), list) and len(scene["images_sortie"]) == 2:
            start, end = scene["images_sortie"]
        elif isinstance(scene.get("sortie_s"), list) and len(scene["sortie_s"]) == 2:
            start = round(float(scene["sortie_s"][0]) * fps)
            end = round(float(scene["sortie_s"][1]) * fps)
        if not isinstance(start, (int, float)) or not isinstance(end, (int, float)):
            errors.append(f"{label}: {scene.get('id', index + 1)} has no readable output interval")
            continue
        if start != cursor or end <= start:
            errors.append(f"{label}: {scene.get('id', index + 1)} interval is not contiguous/positive")
        cursor = int(end)
    total = partition.get("images")
    if total is None and isinstance(partition.get("duree_s"), (int, float)):
        total = round(float(partition["duree_s"]) * fps)
    if isinstance(total, (int, float)) and int(total) != cursor:
        errors.append(f"{label}: scene intervals end at {cursor}, total is {total}")


class Audit:
    def __init__(self, apk_path: Path | None = None):
        self.apk_path = apk_path
        self.apk = zipfile.ZipFile(apk_path) if apk_path else None
        self.apk_names = set(self.apk.namelist()) if self.apk else set()
        self.errors: list[str] = []
        self.rows: list[dict] = []
        self.plan = json.loads(MAP_PATH.read_text(encoding="utf-8"))
        self.exclusions = [re.compile(rule) for rule in self.plan["packaging"]["excluded"]]

    def close(self) -> None:
        if self.apk:
            self.apk.close()

    def error(self, code: str, message: str) -> None:
        self.errors.append(f"{code}: {message}")

    def read_repo(self, relative: str) -> bytes:
        return (ROOT / relative).read_bytes()

    def read_asset(self, relative: str) -> bytes:
        if self.apk:
            name = "assets/" + relative
            if name not in self.apk_names:
                raise KeyError(name)
            return self.apk.read(name)
        return (APP / relative).read_bytes()

    def source_excluded(self, relative: str) -> bool:
        return any(rule.search(relative) for rule in self.exclusions)

    def asset_names(self, root: str = "app") -> Iterator[tuple[str, str]]:
        """Yield (root, relative path), without reading binary payloads."""
        if self.apk:
            for name in sorted(self.apk.namelist()):
                if name.startswith("assets/") and not name.endswith("/"):
                    yield "apk", name[len("assets/"):]
            return
        roots = (("app", APP), ("engine", ENGINE)) if root == "all" else ((root, APP if root == "app" else ENGINE),)
        for root_name, directory in roots:
            for path in sorted(item for item in directory.rglob("*") if item.is_file()):
                relative = path.relative_to(directory).as_posix()
                if root_name == "app" and self.source_excluded(relative):
                    continue
                yield root_name, relative

    def read_named_asset(self, root_name: str, relative: str) -> bytes:
        if self.apk:
            return self.apk.read("assets/" + relative)
        directory = APP if root_name in ("app", "apk") else ENGINE
        return (directory / relative).read_bytes()

    def check_contract_metadata(self) -> None:
        contract = self.plan.get("assembly_contract")
        if not isinstance(contract, dict):
            self.error("CONTRACT_METADATA", "assembly_contract is missing")
            return
        expected = {
            "scene_ids": SCENE_IDS,
            "default_currency": DEFAULT_CURRENCY,
            "closed_render_job_responses": True,
            "commercial_test_button_ids": [],
        }
        for key, value in expected.items():
            if contract.get(key) != value:
                self.error("CONTRACT_METADATA", f"assembly_contract.{key} must be {value!r}")
        controls = object_value(contract.get("candidate_test_controls"))
        if controls.get("pass_end_id") != "vitrine-lot17-test-pass-end":
            self.error("CONTRACT_METADATA", "candidate pass-end control ID differs")
        cloudflare = object_value(contract.get("cloudflare_deployment"))
        for key in ("effective_deploy_commands_forbidden", "nested_zip_assets_in_scope",
                    "public_workers_dev_or_preview_urls_forbidden"):
            if cloudflare.get(key) is not True:
                self.error("CONTRACT_METADATA", f"assembly_contract.cloudflare_deployment.{key} must be true")

    def check_map_links(self) -> None:
        required = {
            "UI-1", "UI-2", "UI-3", "CAM-1", "CAM-2", "JSON-2",
            "PRICE-1", "PRICE-2", "SHOP-1", "SHOP-2", "OUT-1", "OUT-2",
        }
        links = {link["id"]: link for link in self.plan["links"]}
        for link_id in sorted(required - links.keys()):
            self.error("MAP_LINK", f"required link {link_id} is absent")
        for link_id in sorted(required & links.keys()):
            for check in links[link_id]["checks"]:
                relative = check["file"]
                try:
                    data = self.read_repo(relative)
                except OSError:
                    self.error("MAP_LINK", f"{link_id}: {relative} is missing")
                    continue
                if "not_header" in check and data.startswith(check["not_header"].encode("latin-1")):
                    self.error("MAP_LINK", f"{link_id}: {relative} has a forbidden header")
                if not check.keys() & {"has", "hasnt"}:
                    continue
                text = data.decode("utf-8", errors="replace")
                for expected in check.get("has", []):
                    if expected not in text:
                        self.error("MAP_LINK", f"{link_id}: {relative} lacks {expected!r}")
                for forbidden in check.get("hasnt", []):
                    if forbidden in text:
                        self.error("MAP_LINK", f"{link_id}: {relative} contains {forbidden!r}")

    def check_currency(self) -> None:
        try:
            source = self.read_asset("mockup/v17/suite/devise.js").decode("utf-8")
        except (OSError, KeyError, UnicodeDecodeError) as exc:
            self.error("CURRENCY", f"devise.js is unreadable: {exc}")
            return
        probe = r"""
const fs = require('node:fs');
const vm = require('node:vm');
const source = fs.readFileSync(0, 'utf8');
const context = { window: {} };
vm.createContext(context);
vm.runInContext(source, context, { timeout: 2000 });
const api = context.window.vitrineDevise;
if (!api || !Array.isArray(api.names) || api.names[0] !== 'FCFA') {
  throw new Error('FCFA is not the first currency');
}
if (api.compose('2500', 'FCFA') !== '2500 FCFA') throw new Error('FCFA composition failed');
if (api.compose('2500', 'Naira') !== '2500 Naira') throw new Error('explicit currency failed');
if (!/let\s+code=NAMES\[0\]/.test(source)) throw new Error('attach does not initialize NAMES[0]');
"""
        try:
            run = subprocess.run(
                ["node", "-e", probe], input=source, text=True,
                capture_output=True, timeout=15, cwd=ROOT,
            )
        except (OSError, subprocess.TimeoutExpired) as exc:
            self.error("CURRENCY", f"Node probe could not run: {exc}")
            return
        if run.returncode:
            self.error("CURRENCY", (run.stderr or run.stdout).strip()[-800:])
        try:
            native = self.read_repo("vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/graphics/PriceCurrency.kt").decode("utf-8")
            if not re.search(r"val\s+NAMES\s*=\s*listOf\(\"FCFA\"", native):
                self.error("CURRENCY", "native PriceCurrency.NAMES does not start with FCFA")
        except OSError as exc:
            self.error("CURRENCY", f"native PriceCurrency.kt is unreadable: {exc}")

    @staticmethod
    def function_span(text: str, name: str) -> tuple[int, int] | None:
        start = text.find(f"function {name}(")
        if start < 0:
            return None
        next_function = re.search(r"\n  function\s+", text[start + 1:])
        end = start + 1 + next_function.start() if next_function else len(text)
        return start, end

    def check_test_controls(self, texts: Iterable[tuple[str, str]]) -> None:
        try:
            bridge = self.read_asset("mockup/v17/android-v17-bridge.js").decode("utf-8")
        except (OSError, KeyError, UnicodeDecodeError) as exc:
            self.error("TEST_BUTTON", f"android-v17-bridge.js is unreadable: {exc}")
            return
        texts = list(texts)
        spans = [self.function_span(bridge, name) for name in ("syncTestPassEnd", "syncTestLot")]
        allowed_spans = [span for span in spans if span is not None]
        pass_span = self.function_span(bridge, "syncTestPassEnd")
        lot_span = self.function_span(bridge, "syncTestLot")
        markers = list(TEST_MARKER_RE.finditer(bridge))
        for match in markers:
            if not any(start <= match.start() < end for start, end in allowed_spans):
                self.error("TEST_BUTTON", f"test control marker outside a guarded test-only function: {match.group(0)!r}")
        for label, text in texts:
            if label == "mockup/v17/android-v17-bridge.js":
                continue
            for match in TEST_MARKER_RE.finditer(text):
                self.error("TEST_BUTTON", f"test control marker in {label}: {match.group(0)!r}")
        # Catch a generic <button>Test</button> or a dynamically created test
        # button too, not only the historical IDs.  The two known Candidate
        # functions remain the sole allowed location for their own controls.
        html_button = re.compile(r"<button\b[^>]*>.*?</button>", re.IGNORECASE | re.DOTALL)
        dynamic_button = re.compile(r"""createElement\(\s*['"]button['"]\s*\).{0,600}""", re.IGNORECASE | re.DOTALL)
        for label, text in [("mockup/v17/android-v17-bridge.js", bridge)] + texts:
            candidates = list(html_button.finditer(text)) + list(dynamic_button.finditer(text))
            for match in candidates:
                if not re.search(r"test|diagnostic|debug", match.group(0), re.IGNORECASE):
                    continue
                if label == "mockup/v17/android-v17-bridge.js" and any(
                    start <= match.start() < end for start, end in allowed_spans
                ):
                    continue
                self.error("TEST_BUTTON", f"generic test button in {label}: {match.group(0)[:160]!r}")
        if not markers:
            return
        required = [
            "callNative('isCandidateTestBuild') === true",
            "hasNative('expireTestPass')",
            "state.screenId !== 's-result'",
        ]
        for snippet in required:
            if snippet not in bridge:
                self.error("TEST_BUTTON", f"candidate-only guard is missing: {snippet}")
        if pass_span:
            pass_body = bridge[slice(*pass_span)]
            if pass_body.count("document.createElement('button')") > 1:
                self.error("TEST_BUTTON", "more than one test end button is created")
        if lot_span:
            lot_body = bridge[slice(*lot_span)]
            if "document.getElementById('vitrine-test-lot')?.remove()" not in lot_body:
                self.error("TEST_BUTTON", "the test lot control is not removed")
            if "createElement('button')" in lot_body:
                self.error("TEST_BUTTON", "the test lot function creates a visible button")
        try:
            native = self.read_repo("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").decode("utf-8")
            gradle = self.read_repo("vitrine-video-app/build.gradle.kts").decode("utf-8")
        except OSError as exc:
            self.error("TEST_BUTTON", f"native build guard is unreadable: {exc}")
            return
        if "ApplicationInfo.FLAG_DEBUGGABLE" not in native:
            self.error("TEST_BUTTON", "native candidate check is not based on FLAG_DEBUGGABLE")
        if "if (!this@MainActivity.isCandidateTestBuild()) return@post" not in native:
            self.error("TEST_BUTTON", "native test callback is not candidate-gated")
        release = gradle.split('release {', 1)[-1].split('create("candidate")', 1)[0]
        if "isDebuggable = true" in release:
            self.error("TEST_BUTTON", "release is debuggable; commercial test controls could be visible")
        if 'create("candidate")' not in gradle or "isDebuggable = true" not in gradle:
            self.error("TEST_BUTTON", "candidate build is not explicitly debuggable")

    def cloudflare_findings(self, label: str, text: str, *, workflow: bool = False,
                            documentation: bool = False, config: bool = False) -> list[str]:
        findings: list[str] = []
        if config:
            for setting in ("workers_dev", "preview_urls"):
                if re.search(rf"(?m)^\s*{setting}\s*=\s*true\s*(?:#.*)?$", text):
                    findings.append(f"{label}: Cloudflare {setting}=true")
        if documentation:
            return findings
        # Join shell line continuations so a split deploy command cannot hide.
        logical = re.sub(r"\\\s*\n", " ", text)
        for line in logical.splitlines():
            stripped = line.strip()
            if stripped.startswith(("#", "//", "*")):
                continue
            for match in DEPLOY_RE.finditer(line):
                if "--dry-run" in line:
                    continue
                findings.append(f"{label}: effective Cloudflare deploy command: {match.group(0)}")
        if workflow and re.search(r"uses:\s*[^\n]*(?:cloudflare|wrangler)", text, re.IGNORECASE) \
                and re.search(r"command:\s*deploy\b", text, re.IGNORECASE) and "--dry-run" not in text:
            findings.append(f"{label}: Cloudflare deployment action is configured")
        return findings

    def scan_text(self, label: str, data: bytes, *, workflow: bool = False) -> None:
        suffix = PurePosixPath(label).suffix.lower()
        if suffix not in TEXT_SUFFIXES or len(data) > MAX_TEXT_BYTES:
            return
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            return
        documentation = suffix in {".md", ".txt"} or PurePosixPath(label).name.lower().startswith("readme")
        config = PurePosixPath(label).name.startswith("wrangler") and suffix == ".toml"
        workflow = workflow or ".github/workflows/" in label
        for finding in self.cloudflare_findings(label, text, workflow=workflow,
                                                documentation=documentation, config=config):
            self.error("CLOUDFLARE", finding)

    def scan_zip(self, data: bytes, label: str, depth: int = 0) -> None:
        if depth > MAX_ZIP_DEPTH or len(data) > MAX_ZIP_BYTES:
            self.error("CLOUDFLARE_ZIP", f"{label}: ZIP nesting/size limit exceeded")
            return
        try:
            archive = zipfile.ZipFile(io.BytesIO(data))
        except zipfile.BadZipFile as exc:
            self.error("CLOUDFLARE_ZIP", f"{label}: invalid ZIP: {exc}")
            return
        with archive:
            infos = [info for info in archive.infolist() if not info.is_dir()]
            names = [info.filename for info in infos]
            if len(names) != len(set(names)):
                self.error("CLOUDFLARE_ZIP", f"{label}: duplicate ZIP entries")
            total = 0
            for info in infos:
                try:
                    name = clean_relative(info.filename)
                except ValueError as exc:
                    self.error("CLOUDFLARE_ZIP", f"{label}: {exc}")
                    continue
                total += info.file_size
                if total > MAX_ZIP_BYTES:
                    self.error("CLOUDFLARE_ZIP", f"{label}: uncompressed ZIP limit exceeded")
                    return
                nested_label = f"{label}!{name}"
                if name.lower().endswith(".zip"):
                    try:
                        nested = archive.read(info)
                    except (KeyError, RuntimeError, zipfile.BadZipFile) as exc:
                        self.error("CLOUDFLARE_ZIP", f"{nested_label}: unreadable nested ZIP: {exc}")
                        continue
                    self.scan_zip(nested, nested_label, depth + 1)
                    continue
                if PurePosixPath(name).suffix.lower() not in TEXT_SUFFIXES or info.file_size > MAX_TEXT_BYTES:
                    continue
                try:
                    content = archive.read(info)
                except (KeyError, RuntimeError, zipfile.BadZipFile) as exc:
                    self.error("CLOUDFLARE_ZIP", f"{nested_label}: unreadable entry: {exc}")
                    continue
                self.scan_text(nested_label, content)

    def scan_cloudflare(self) -> None:
        # Automation and server-side executable sources, plus every shipped ZIP.
        paths: list[Path] = []
        for directory in (ROOT / ".github", ROOT / "vitrine-server", ROOT / "tools"):
            if not directory.exists():
                continue
            for path in directory.rglob("*"):
                if not path.is_file() or any(part in SKIP_PARTS for part in path.parts):
                    continue
                if path.name in {"verify_assembly_contract.py", "test_assembly_contract.py"}:
                    continue
                if path.suffix.lower() in EXECUTABLE_SUFFIXES or path.name == "package.json":
                    paths.append(path)
        for path in sorted(set(paths)):
            relative = path.relative_to(ROOT).as_posix()
            try:
                data = path.read_bytes()
            except OSError as exc:
                self.error("CLOUDFLARE", f"{relative}: unreadable: {exc}")
                continue
            self.scan_text(relative, data, workflow=relative.startswith(".github/workflows/"))
        for root_name, relative in self.asset_names("all"):
            suffix = PurePosixPath(relative).suffix.lower()
            if suffix == ".zip":
                try:
                    data = self.read_named_asset(root_name, relative)
                except (OSError, KeyError) as exc:
                    self.error("CLOUDFLARE_ZIP", f"{relative}: unreadable: {exc}")
                    continue
                self.scan_zip(data, relative)
            elif root_name == "apk" or not self.source_excluded(relative):
                try:
                    data = self.read_named_asset(root_name, relative)
                except (OSError, KeyError):
                    continue
                self.scan_text(relative, data)

    def check_package(self, template: dict) -> None:
        package_name = template["package"]
        label = f"packages/{package_name}"
        try:
            data = self.read_asset(label)
        except (OSError, KeyError) as exc:
            self.error("PACKAGE", f"{label}: missing: {exc}")
            return
        actual_hash = sha256(data)
        if actual_hash != template["sha256"]:
            self.error("PACKAGE_HASH", f"{label}: expected {template['sha256']}, got {actual_hash}")
        try:
            archive = zipfile.ZipFile(io.BytesIO(data))
        except zipfile.BadZipFile as exc:
            self.error("PACKAGE", f"{label}: invalid ZIP: {exc}")
            return
        with archive:
            names = set(archive.namelist())

            def read(name: str) -> bytes:
                name = clean_relative(name)
                if name not in names:
                    raise KeyError(name)
                return archive.read(name)

            try:
                catalogue = read_json(read("catalogue/catalogue.json"), f"{label}/catalogue.json")
                entries = catalogue.get("entries", catalogue.get("templates", [])) if isinstance(catalogue, dict) else []
                if not entries:
                    raise ValueError("empty catalogue")
                entry = entries[0]
                if entry.get("template_id") != template["engine_id"]:
                    self.error("PACKAGE_ID", f"{label}: catalogue/template map identity differs")
                contract_path = clean_relative(entry.get("contrat") or entry.get("partition") or "montage/partition.json")
                partition = read_json(read(contract_path), f"{label}/{contract_path}")
                if partition.get("template_id") != entry.get("template_id"):
                    self.error("PACKAGE_ID", f"{label}: partition/catalogue identity differs")
                scenes = array_value(partition.get("scenes"))
                scene_ids = [str(scene.get("id", "")) if isinstance(scene, dict) else "" for scene in scenes]
                if scene_ids != SCENE_IDS:
                    self.error("SCENES", f"{label}: expected {SCENE_IDS}, got {scene_ids}")
                check_timeline(partition, scenes, label, self.errors)

                root = contract_root(contract_path)
                form_contract = object_value(partition.get("formulaire"))
                form_relative = form_contract.get("questions") or entry.get("formulaire") or "form/questions.json"
                form_path = resolve_relative(root, form_relative) if form_contract.get("questions") else clean_relative(form_relative)
                form_document = read_json(read(form_path), f"{label}/{form_path}")
                keys, required = form_keys_and_required(form_document)
                expected_keys = list(template["answers"])
                if keys != expected_keys:
                    self.error("FORM_KEYS", f"{label}: expected {expected_keys}, got {keys}")
                if len(keys) != len(set(keys)) or any(not key for key in keys):
                    self.error("FORM_KEYS", f"{label}: empty or duplicate field key")
                declared_required = form_contract.get("champs_requis")
                if isinstance(declared_required, list) and set(declared_required) != required:
                    self.error("FORM_REQUIRED", f"{label}: declared required keys differ from the form")
                if form_contract.get("schema"):
                    schema_path = resolve_relative(root, form_contract["schema"])
                    schema = read_json(read(schema_path), f"{label}/{schema_path}")
                    schema_required = schema.get("required")
                    if not isinstance(schema_required, list) or set(schema_required) != required:
                        self.error("FORM_SCHEMA", f"{label}: schema required keys differ from the form")
                    if schema.get("additionalProperties") is not False:
                        self.error("FORM_SCHEMA", f"{label}: form schema allows unknown keys")

                job_relative = clean_relative(entry.get("schema_job") or "schemas/render-job.json")
                job_path = job_relative
                if job_path not in names:
                    fallback = resolve_relative(root, "schemas/render-job.json")
                    if fallback in names:
                        job_path = fallback
                job = read_json(read(job_path), f"{label}/{job_path}")
                properties = object_value(job.get("properties"))
                payload_key = "merchant_payload" if "merchant_payload" in properties else "reponses"
                payload = object_value(properties.get(payload_key))
                payload_properties = object_value(payload.get("properties"))
                if set(payload_properties) != set(expected_keys):
                    self.error("JOB_KEYS", f"{label}: render-job response keys differ from the form")
                job_required = payload.get("required")
                if not isinstance(job_required, list) or set(job_required) != required:
                    self.error("JOB_REQUIRED", f"{label}: render-job required keys differ from the form")
                if payload.get("additionalProperties") is not False:
                    self.error("JOB_KEYS", f"{label}: render-job responses allow unknown keys")
                job_scenes = schema_scene_ids(properties.get("captures"))
                if job_scenes != SCENE_IDS:
                    self.error("JOB_SCENES", f"{label}: render-job scenes are {job_scenes}, expected {SCENE_IDS}")

                guide_contract = object_value(partition.get("guide"))
                if guide_contract.get("path"):
                    guide_path = resolve_relative(root, guide_contract["path"])
                else:
                    guide_path = clean_relative(entry.get("cartes") or "capture-guide/ecrans.json")
                guide = read_json(read(guide_path), f"{label}/{guide_path}")
                if guide_scene_ids(guide) != SCENE_IDS:
                    self.error("GUIDE_SCENES", f"{label}: guide scenes do not match S1..S4")
                durations = guide_durations(guide)
                for index, scene in enumerate(scenes):
                    scene_id = SCENE_IDS[index] if index < len(SCENE_IDS) else str(scene.get("id", index))
                    declared = [scene.get(key) for key in ("capture_s", "duree_capture_min_s", "capture_min_s")]
                    has_duration = any(isinstance(value, (int, float)) and not isinstance(value, bool) and value > 0 for value in declared)
                    if not has_duration and not durations.get(scene_id):
                        self.error("CAPTURE_DURATION", f"{label}: {scene_id} has no positive written capture duration")
                self.rows.append({
                    "package": package_name,
                    "template": template["engine_id"],
                    "sha256": actual_hash,
                    "contract": contract_path,
                    "form": form_path,
                    "guide": guide_path,
                    "job_schema": job_path,
                    "scenes": scene_ids,
                    "form_keys": keys,
                })
            except (KeyError, OSError, ValueError, TypeError, zipfile.BadZipFile) as exc:
                self.error("PACKAGE", f"{label}: {exc}")

    def check_packages(self) -> None:
        for template in self.plan["templates"]:
            self.check_package(template)

    def check_embedded_test_controls(self) -> None:
        texts: list[tuple[str, str]] = []
        for root_name, relative in self.asset_names("all"):
            suffix = PurePosixPath(relative).suffix.lower()
            if suffix not in {".html", ".htm", ".js", ".mjs", ".cjs"}:
                continue
            try:
                data = self.read_named_asset(root_name, relative)
                if len(data) > MAX_TEXT_BYTES:
                    continue
                texts.append((relative, data.decode("utf-8")))
            except (OSError, KeyError, UnicodeDecodeError):
                continue
        self.check_test_controls(texts)

    def run(self) -> int:
        self.check_contract_metadata()
        self.check_map_links()
        self.check_currency()
        self.check_packages()
        self.check_embedded_test_controls()
        self.scan_cloudflare()
        for row in self.rows:
            print(
                f"PASS package {row['template']} scenes={','.join(row['scenes'])} "
                f"form={','.join(row['form_keys'])} sha256={row['sha256']}"
            )
        print(f"CONTRACT packages={len(self.rows)} scenes={len(SCENE_IDS)} "
              f"default_currency={DEFAULT_CURRENCY} mode={'apk' if self.apk else 'source'}")
        for error in self.errors:
            print("ERROR", error)
        print(f"RESULT contract={'FAIL' if self.errors else 'PASS'} errors={len(self.errors)}")
        return 1 if self.errors else 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, help="read an existing APK; never modify it")
    args = parser.parse_args()
    try:
        audit = Audit(args.apk.resolve() if args.apk else None)
    except (OSError, zipfile.BadZipFile, json.JSONDecodeError) as exc:
        print(f"ERROR CONTRACT: cannot open input: {exc}", file=sys.stderr)
        return 1
    try:
        return audit.run()
    finally:
        audit.close()


if __name__ == "__main__":
    raise SystemExit(main())
