#!/usr/bin/env python3
"""Verify optimized v10 WebView assets in an APK against before/after SHA pins."""
from __future__ import annotations

import csv
import hashlib
import re
import sys
import zipfile
from pathlib import Path
from typing import Callable, Iterable

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "docs/PHASE1_V10_ASSET_OPTIMIZATION.tsv"
SOURCE_ASSETS = ROOT / "vitrine-video-app/src/main"
V10_ASSET_PREFIX = "assets/mockup/v10/assets/"
V10_PAGE = "assets/mockup/v10/index.html"
V10_BRIDGE = "assets/mockup/v10/android-v10-bridge.js"
V10_ADAPTIVE_CSS = "assets/mockup/v10/adaptive-v10-ui.css"
V10_ADAPTIVE_JS = "assets/mockup/v10/adaptive-v10-ui.js"
# Retained package assets that are intentionally not rendered by the current
# responsive UI. They remain pinned for compatibility and review provenance:
# the old welcome collage, the legacy beauty presentation voice exercised by
# the instrumentation contract, and the two montre pilot crops documented as
# previous candidates in the screen registry. The welcome motion remains
# statically referenced by the download action and therefore is not listed here.
UNREFERENCED_RETAINED_ASSETS = {
    "assets/audio/vo-presentation-beaute.mp3",
    "assets/images/adaptive-crops/montre-header.webp",
    "assets/images/adaptive-crops/montre-presenter.webp",
    "assets/images/intro-collage.webp",
}
LEGACY_ASSETS_PREFIX = "assets/mockup/assets/"
LEGACY_ROOT_FILES = {
    "assets/mockup/vitrine-video-maquette.html",
    "assets/mockup/android-bridge.js",
    "assets/mockup/android-host.css",
}
RETAINED_NATIVE_AUDIO = {
    "assets/mockup/assets/audio/vo-recap-scene1.mp3",
    "assets/mockup/assets/audio/en/vo-recap-scene1.mp3",
}
FORBIDDEN_MEDIA_SUFFIXES = (".wav", ".pcm", ".mov", ".avi", ".mkv")


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def expected_asset_hashes() -> dict[str, tuple[str, int, str, int]]:
    """Map APK path to (optimized SHA, bytes, original SHA, original bytes)."""
    expected: dict[str, tuple[str, int, str, int]] = {}
    with MANIFEST.open(encoding="utf-8", newline="") as stream:
        rows = csv.DictReader(stream, delimiter="\t")
        if rows.fieldnames != ["source_sha256", "app_sha256", "source_bytes", "app_bytes", "apk_asset_path"]:
            raise ValueError("v10 optimization manifest header is malformed")
        for row in rows:
            path = row["apk_asset_path"]
            if not path.startswith(V10_ASSET_PREFIX) or path in expected:
                raise ValueError(f"Unexpected or duplicate v10 APK asset manifest path: {path}")
            source_sha, app_sha = row["source_sha256"].lower(), row["app_sha256"].lower()
            if any(len(value) != 64 or any(c not in "0123456789abcdef" for c in value) for value in (source_sha, app_sha)):
                raise ValueError(f"Invalid SHA-256 in v10 asset manifest: {path}")
            source_bytes, app_bytes = int(row["source_bytes"]), int(row["app_bytes"])
            if source_bytes < 0 or app_bytes < 0:
                raise ValueError(f"Invalid size in v10 asset manifest: {path}")
            expected[path] = (app_sha, app_bytes, source_sha, source_bytes)
    if len(expected) != 271:
        raise ValueError(f"Expected 271 referenced and explicitly retained v10 assets in manifest, found {len(expected)}")
    return expected


def audit_apk_media(apk_names: Iterable[str], read_asset: Callable[[str], bytes]) -> tuple[str, ...]:
    """Check source pins, exact WebView asset inventory, APK bytes and legacy exclusions."""
    expected = expected_asset_hashes()
    names = set(apk_names)
    expected_names = set(expected)
    actual_v10 = {name for name in names if name.startswith(V10_ASSET_PREFIX)}
    if actual_v10 != expected_names:
        missing = sorted(expected_names - actual_v10)
        extra = sorted(actual_v10 - expected_names)
        raise ValueError(f"APK v10 asset inventory mismatch; missing={missing}; extra={extra}")

    if V10_PAGE not in names or V10_BRIDGE not in names or V10_ADAPTIVE_CSS not in names or V10_ADAPTIVE_JS not in names:
        raise ValueError("APK is missing the v10 HTML entry, Android bridge, or adaptive UI assets")
    legacy = sorted(
        name for name in names
        if name not in RETAINED_NATIVE_AUDIO
        and (name.startswith(LEGACY_ASSETS_PREFIX) or name in LEGACY_ROOT_FILES)
    )
    if legacy:
        raise ValueError(f"Superseded v1 mockup files remain in APK: {legacy[:12]}")

    source_root = SOURCE_ASSETS / V10_ASSET_PREFIX
    source_names = {
        V10_ASSET_PREFIX + path.relative_to(source_root).as_posix()
        for path in source_root.rglob("*") if path.is_file()
    }
    if source_names != expected_names:
        missing = sorted(expected_names - source_names)
        extra = sorted(source_names - expected_names)
        raise ValueError(f"v10 source asset inventory mismatch; missing={missing}; extra={extra}")

    html = (SOURCE_ASSETS / V10_PAGE).read_text(encoding="utf-8")
    if 'href="adaptive-v10-ui.css"' not in html or 'src="adaptive-v10-ui.js"' not in html:
        raise ValueError("v10 entry does not wire the adaptive layout stylesheet and controller")
    adaptive_sources = []
    for root_file in (V10_ADAPTIVE_CSS, V10_ADAPTIVE_JS):
        source_file = SOURCE_ASSETS / root_file
        if not source_file.is_file() or read_asset(root_file) != source_file.read_bytes():
            raise ValueError(f"APK adaptive UI file differs from source: {root_file}")
        adaptive_sources.append(source_file.read_text(encoding="utf-8"))
    # UI controller and stylesheet can reference static media not named in the
    # HTML itself (e.g. the standalone welcome presenter crop).
    relative_refs = {
        raw.split("?", 1)[0]
        for raw in re.findall(r'''[\"']((?:assets/)[^\"'\s<>]+)[\"']''', "\n".join((html, *adaptive_sources)))
    }
    manifest_refs = {path.removeprefix("assets/mockup/v10/") for path in expected_names}
    unpinned = relative_refs - manifest_refs
    unused = manifest_refs - relative_refs
    if unpinned or unused != UNREFERENCED_RETAINED_ASSETS:
        missing = sorted(unpinned)
        stale = sorted(unused)
        raise ValueError(f"v10 HTML/static asset manifest mismatch; unpinned={missing}; unused={stale}")

    mp3_expected = {name for name in expected_names if name.lower().endswith(".mp3")}
    mp4_expected = {name for name in expected_names if name.lower().endswith(".mp4")}
    if len(mp3_expected) != 134 or len(mp4_expected) != 50:
        raise ValueError(f"Unexpected optimized media counts: MP3={len(mp3_expected)} MP4={len(mp4_expected)}")
    expected_apk_mp3 = mp3_expected | RETAINED_NATIVE_AUDIO
    if {name for name in names if name.lower().endswith(".mp3")} != expected_apk_mp3:
        raise ValueError("APK has missing or unapproved MP3 assets outside the pinned v10 tree and native recap allowlist")
    if {name for name in names if name.lower().endswith(".mp4")} != mp4_expected:
        raise ValueError("APK has missing or unapproved MP4 assets outside the pinned v10 tree")
    unexpected = sorted(name for name in names if name.lower().endswith(FORBIDDEN_MEDIA_SUFFIXES))
    if unexpected:
        raise ValueError(f"Unexpected WAV/PCM/non-MP4 video assets in APK: {unexpected[:12]}")

    for native_name in sorted(RETAINED_NATIVE_AUDIO):
        relative = native_name.removeprefix("assets/mockup/assets/")
        root_source = SOURCE_ASSETS / native_name
        v10_source = SOURCE_ASSETS / "assets/mockup/v10/assets" / relative
        if not root_source.is_file() or not v10_source.is_file():
            raise ValueError(f"Native recap audio source is missing: {native_name}")
        root_bytes = root_source.read_bytes()
        v10_bytes = v10_source.read_bytes()
        if root_bytes != v10_bytes:
            raise ValueError(f"Native recap audio differs from its official v10 source: {native_name}")
        payload = read_asset(native_name)
        if payload != root_bytes:
            raise ValueError(f"APK native recap audio differs from the official source: {native_name}")

    for asset_name, (app_sha, app_size, _source_sha, _source_size) in expected.items():
        source = SOURCE_ASSETS / asset_name
        if not source.is_file():
            raise ValueError(f"v10 asset missing from source tree: {asset_name}")
        source_bytes = source.read_bytes()
        if len(source_bytes) != app_size or sha256(source_bytes) != app_sha:
            raise ValueError(f"Working-tree v10 asset differs from optimization manifest: {asset_name}")
        payload = read_asset(asset_name)
        if len(payload) != app_size or sha256(payload) != app_sha:
            raise ValueError(f"APK v10 asset differs from optimization manifest: {asset_name}")
    return tuple(sorted(expected_names))


def main() -> int:
    if len(sys.argv) != 2:
        print("usage: v10_apk_media_audit.py <release.apk>", file=sys.stderr)
        return 2
    apk = Path(sys.argv[1])
    if not apk.is_file() or apk.stat().st_size == 0:
        print(f"APK is missing or empty: {apk}", file=sys.stderr)
        return 2
    try:
        with zipfile.ZipFile(apk) as archive:
            corrupt = archive.testzip()
            if corrupt:
                raise ValueError(f"APK ZIP entry is corrupt: {corrupt}")
            names = archive.namelist()
            assets = audit_apk_media(names, archive.read)
        mp3 = sum(name.lower().endswith(".mp3") for name in assets)
        mp4 = sum(name.lower().endswith(".mp4") for name in assets)
        print(f"V10_APK_MEDIA_AUDIT=PASS assets={len(assets)} mp3={mp3} mp4={mp4} APK_BYTES={apk.stat().st_size} APK_SHA256={sha256(apk.read_bytes())}")
        print("PASS active v10 HTML, Android bridge, all optimized media SHA/bytes, and retained FR/EN native recap assets")
        print("PASS no superseded v1 mockup assets or unapproved media extensions in APK")
        return 0
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        print(f"V10_APK_MEDIA_AUDIT=FAIL: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
