#!/usr/bin/env python3
"""Audit the Lot 17 Android asset boundary and an optional Candidate APK.

The checkout intentionally still contains historical source material used by old
host contracts.  This audit makes the delivery boundary explicit: the Android
Candidate packages the official mockup/v17 tree, template packages and the
native music vaults; it does not package the superseded v10 WebView, the old
shared mockup library, WebM fallback copies, or the unused guide illustration.

No media is downloaded by this tool.  It verifies paths and bytes already in the
checkout/APK, which keeps the report useful in CI and reproducible offline.
"""
from __future__ import annotations

import argparse
import hashlib
import re
import zipfile
from collections import defaultdict
from pathlib import Path
from typing import Iterable

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
V17 = ASSETS / "mockup/v17"

FORBIDDEN_APK_PREFIXES = (
    "assets/mockup/v10/",
    "assets/mockup/assets/",
)
FORBIDDEN_APK_EXACT = {
    "assets/mockup/vitrine-video-maquette.html",
    "assets/mockup/android-bridge.js",
    "assets/mockup/android-host.css",
}
EXCLUDED_V17_RELATIVE = {
    "avant-tournage/assets/personnage-original-detoure.png",
}

# This is the delivery boundary for the current native app. The eight
# Commerce/Restauration archives and the three adapted Beauty archives are
# operational assets; the original Beauty T1 archive remains a historical test
# fixture and must never become an APK asset by accident.
RUNTIME_PACKAGE_NAMES = {
    "COMMERCE-T1-2.0.0.zip",
    "COMMERCE-T2-1.0.0.zip",
    "COMMERCE-T3-1.0.0.zip",
    "COMMERCE-T4-1.0.0.zip",
    "RESTAURATION-T1-1.0.0.zip",
    "RESTAURATION-T2-1.0.0.zip",
    "RESTAURATION-T3-1.0.0.zip",
    "RESTAURATION-T5-1.0.0.zip",
    "BEAUTE-T1-ADAPTE-1.0.0.zip",
    "BEAUTE-T2-3.0.0.zip",
    "BEAUTE-T4-ADAPTE-1.0.0.zip",
}
BEAUTY_RUNTIME_PACKAGE_NAMES = {
    "BEAUTE-T1-ADAPTE-1.0.0.zip",
    "BEAUTE-T2-3.0.0.zip",
    "BEAUTE-T4-ADAPTE-1.0.0.zip",
}
HISTORICAL_BEAUTY_T1_FIXTURE = ROOT / "test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1.zip"


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def file_bytes(paths: Iterable[Path]) -> int:
    return sum(path.stat().st_size for path in paths if path.is_file())


def grouped_by_hash(paths: Iterable[Path]) -> list[list[Path]]:
    groups: dict[str, list[Path]] = defaultdict(list)
    for path in paths:
        if path.is_file():
            groups[sha256_file(path)].append(path)
    return [items for items in groups.values() if len(items) > 1]


def rel(path: Path, base: Path = ASSETS) -> str:
    return path.relative_to(base).as_posix()


def source_files() -> list[Path]:
    return sorted(path for path in ASSETS.rglob("*") if path.is_file())


def v17_delivery_files() -> list[Path]:
    return sorted(
        path
        for path in V17.rglob("*")
        if path.is_file()
        and path.relative_to(V17).as_posix() not in EXCLUDED_V17_RELATIVE
        and path.suffix.lower() != ".webm"
    )


def delivery_source_files() -> list[Path]:
    return sorted(
        [
            *v17_delivery_files(),
            *(path for path in (ASSETS / "packages").glob("*") if path.is_file()),
            *(path for path in (ASSETS / "music").rglob("*") if path.is_file()),
        ]
    )


def classify_excluded_source(path: Path) -> str | None:
    asset_rel = rel(path)
    if asset_rel.startswith("mockup/v10/"):
        return "historical mockup/v10 WebView tree (not an active route)"
    if asset_rel.startswith("mockup/assets/"):
        return "superseded shared mockup library (consumers moved to Lot 17)"
    if asset_rel in {
        "mockup/vitrine-video-maquette.html",
        "mockup/android-bridge.js",
        "mockup/android-host.css",
    }:
        return "historical root mockup entry/bridge/style"
    if asset_rel.startswith("mockup/v17/") and path.suffix.lower() == ".webm":
        return "WebM fallback copy; Android Candidate serves the bundled H.264 MP4"
    if asset_rel.startswith("mockup/v17/") and asset_rel.removeprefix("mockup/v17/") in EXCLUDED_V17_RELATIVE:
        return "unused historical illustration; no Lot 17 document references it"
    if asset_rel.startswith("mockup/") and not asset_rel.startswith("mockup/v17/"):
        return "historical mockup material outside the official Lot 17 tree"
    return None


def active_reference_checks() -> list[str]:
    errors: list[str] = []
    handler = (ROOT / "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt").read_text()
    main_activity = (ROOT / "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").read_text()
    guide_audio = (ROOT / "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/audio/GuideAudioPlayer.kt").read_text()
    catalogue = (ROOT / "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplateCatalogue.kt").read_text()
    repository = (ROOT / "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt").read_text()
    package_dir = ASSETS / "packages"
    actual_packages = {path.name for path in package_dir.glob("*.zip")}
    if actual_packages != RUNTIME_PACKAGE_NAMES:
        errors.append(
            "runtime package boundary mismatch: "
            f"expected={sorted(RUNTIME_PACKAGE_NAMES)} actual={sorted(actual_packages)}"
        )
    if not HISTORICAL_BEAUTY_T1_FIXTURE.is_file():
        errors.append("historical Beauty T1 test fixture is missing")
    if "BEAUTE-T1-1.0.1.zip" in actual_packages:
        errors.append("historical Beauty T1 source fixture must not be shipped under assets/packages")
    for package_name in BEAUTY_RUNTIME_PACKAGE_NAMES:
        if package_name not in repository:
            errors.append(f"active package repository does not map operational Beauty package: {package_name}")
    for beauty_id in ("BEAUTY_COIFFEUR_T1", "BEAUTY_COIFFEUR_T2", "BEAUTY_COIFFEUR_T4"):
        if beauty_id not in catalogue:
            errors.append(f"TemplateCatalogue does not expose operational Beauty route: {beauty_id}")
    if 'const val ENTRY_URL = "https://$HOST/mockup/v17/' not in handler:
        errors.append("AssetWebRequestHandler does not start at the official mockup/v17 entry")
    if "mockup/v10" in handler or "mockup/assets" in main_activity or "mockup/assets" in guide_audio:
        errors.append("active native runtime still references a suppressed legacy asset prefix")

    required = [
        "etapes/index.html",
        "parcours/index.html",
        "presentations/index.html",
        "formats/index.html",
        "index.html",
        "suite/index.html",
        "avant-tournage/guide-intro.html",
        "avant-tournage/parle-fort.html",
        "scenes/guide.html",
        "previsualisation/vue.html",
        "resultat/index.html",
        "pays/index.html",
        "pass/index.html",
        "previsualisation/audio/vo-recap-scene1.mp3",
        "previsualisation/audio/en/vo-recap-scene1.mp3",
    ]
    for relative in required:
        if not (V17 / relative).is_file():
            errors.append(f"missing active Lot 17 file: mockup/v17/{relative}")

    data = (V17 / "scenes/donnees-scenes.js").read_text()
    for raw in sorted(set(re.findall(r'"(assets/video/[^"?]+\.mp4)"', data))):
        relative = raw.removeprefix("assets/")
        if not (V17 / "scenes/assets" / relative).is_file():
            errors.append(f"scene data references missing MP4: {raw}")
    return errors


def format_bytes(value: int) -> str:
    return f"{value:,} octets ({value / 1_000_000:.3f} MB décimaux)"


def source_report(lines: list[str]) -> None:
    all_source = source_files()
    kept = delivery_source_files()
    excluded = [(path, classify_excluded_source(path)) for path in all_source]
    excluded = [(path, reason) for path, reason in excluded if reason]
    lines.extend(
        [
            "## Inventaire source et frontière Candidate",
            f"- Source assets total: {len(all_source)} fichiers, {format_bytes(file_bytes(all_source))}",
            f"- Conservé pour packaging: {len(kept)} fichiers, {format_bytes(file_bytes(kept))}",
            f"- Supprimé de l’APK par frontière Gradle: {len(excluded)} fichiers, {format_bytes(file_bytes(path for path, _ in excluded))}",
            "- Conservé: `mockup/v17/**` (MP4 H.264, voix FR/EN, images, illustrations, pages et bridge), `packages/**`, `music/**`.",
            "- Packages opérationnels: 11 ZIPs — huit Commerce/Restauration et trois Beauty adaptés (T1, T2, T4).",
            "- `test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1.zip` est une fixture historique de tests; il reste hors de `assets/packages/**` et de l’APK.",
            "- Exclu: `mockup/v10/**`, `mockup/assets/**`, trois fichiers mockup racine, les 49 WebM de secours et `personnage-original-detoure.png`.",
            "- Les deux voix de récapitulatif natives utilisent désormais les copies uniques de `mockup/v17/previsualisation/audio/`; aucune copie `mockup/assets/audio/` n’est requise par l’application active.",
        ]
    )
    lines.append("### Exclusions par catégorie")
    by_reason: dict[str, list[Path]] = defaultdict(list)
    for path, reason in excluded:
        by_reason[reason].append(path)
    for reason, paths in sorted(by_reason.items()):
        lines.append(f"- {reason}: {len(paths)} fichiers, {format_bytes(file_bytes(paths))}")
    lines.append("### Doublons binaires exacts conservés")
    duplicate_groups = grouped_by_hash(kept)
    duplicate_bytes = sum(sum(path.stat().st_size for path in group) - group[0].stat().st_size for group in duplicate_groups)
    lines.append(f"- {len(duplicate_groups)} groupes, {format_bytes(duplicate_bytes)} de copies répétées dans la source conservée.")
    for group in sorted(duplicate_groups, key=lambda items: -items[0].stat().st_size):
        lines.append(f"  - {group[0].stat().st_size} octets: " + " = ".join(rel(path) for path in group))


def apk_report(apk: Path, lines: list[str]) -> int:
    if not apk.is_file() or apk.stat().st_size <= 0:
        raise ValueError(f"APK absent ou vide: {apk}")
    with zipfile.ZipFile(apk) as archive:
        bad = archive.testzip()
        if bad:
            raise ValueError(f"ZIP APK corrompu à l’entrée {bad}")
        names = set(archive.namelist())
        forbidden = sorted(
            name for name in names if name in FORBIDDEN_APK_EXACT or name.startswith(FORBIDDEN_APK_PREFIXES)
        )
        forbidden += sorted(name for name in names if name.lower().endswith(".webm"))
        if forbidden:
            raise ValueError("ressources supprimées encore présentes dans l’APK: " + ", ".join(forbidden[:20]))
        required = [
            "assets/mockup/v17/etapes/index.html",
            "assets/mockup/v17/android-v17-bridge.js",
            "assets/mockup/v17/scenes/donnees-scenes.js",
            "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T1/S1.mp4",
            "assets/mockup/v17/previsualisation/audio/vo-recap-scene1.mp3",
            "assets/mockup/v17/previsualisation/audio/en/vo-recap-scene1.mp3",
            "assets/packages/COMMERCE-T3-1.0.0.zip",
            "assets/music/RESTAURATION-T1/1.0.0/01.mp3.vault",
        ]
        missing = sorted(name for name in required if name not in names)
        if missing:
            raise ValueError("ressources actives absentes de l’APK: " + ", ".join(missing))
        infos = [info for info in archive.infolist() if not info.is_dir()]
        by_prefix: dict[str, list[zipfile.ZipInfo]] = defaultdict(list)
        for info in infos:
            if info.filename.startswith("assets/mockup/v17/"):
                by_prefix["mockup/v17"].append(info)
            elif info.filename.startswith("assets/packages/"):
                by_prefix["packages"].append(info)
            elif info.filename.startswith("assets/music/"):
                by_prefix["music"].append(info)
        lines.extend(
            [
                "## APK Candidate",
                f"- Fichier: `{apk}`",
                f"- Taille exacte: {format_bytes(apk.stat().st_size)}",
                f"- SHA-256: `{sha256_file(apk)}`",
                "- ZIP intégrité: PASS (`ZipFile.testzip`)",
                f"- Seuil `<100000000`: {'PASS' if apk.stat().st_size < 100_000_000 else 'FAIL'}",
            ]
        )
        for prefix, prefix_infos in sorted(by_prefix.items()):
            lines.append(
                f"- APK {prefix}: {len(prefix_infos)} entrées, {format_bytes(sum(info.file_size for info in prefix_infos))} décompressés"
            )
        digest_groups: dict[str, list[str]] = defaultdict(list)
        for info in infos:
            digest_groups[sha256_bytes(archive.read(info))].append(info.filename)
        duplicate_groups = [items for items in digest_groups.values() if len(items) > 1]
        duplicate_bytes = 0
        for items in duplicate_groups:
            size = archive.getinfo(items[0]).file_size
            duplicate_bytes += size * (len(items) - 1)
        lines.append(f"- Doublons binaires exacts dans l’APK: {len(duplicate_groups)} groupes, {format_bytes(duplicate_bytes)} répétées")
    return apk.stat().st_size


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path, help="APK Candidate à vérifier")
    parser.add_argument("--output", type=Path, help="Rapport texte à écrire")
    args = parser.parse_args()

    errors = active_reference_checks()
    lines = [
        "# Lot 17 — audit de poids et références Android",
        "",
        "Généré par `tools/lot17_android_asset_audit.py`. Les octets mesurés sont des octets exacts; MB est donné en base 10.",
        "",
    ]
    source_report(lines)
    lines.append("## Contrats de références")
    if errors:
        lines.extend(f"- FAIL: {error}" for error in errors)
    else:
        lines.append("- PASS: entrée, whitelist native, pages actives, récapitulatif FR/EN et tous les MP4 du catalogue sont présents.")

    if args.apk:
        try:
            apk_report(args.apk, lines)
        except (OSError, ValueError, zipfile.BadZipFile) as error:
            lines.append(f"- APK audit FAIL: {error}")
            errors.append(str(error))

    report = "\n".join(lines) + "\n"
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(report)
    print(report, end="")
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
