#!/usr/bin/env python3
"""Verify optimized v10 WebView assets in an APK against before/after SHA pins."""
from __future__ import annotations

import csv
import hashlib
import re
from pathlib import Path
from typing import Callable, Iterable

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "docs/PHASE1_V10_ASSET_OPTIMIZATION.tsv"
SOURCE_ASSETS = ROOT / "vitrine-video-app/src/main"
V10_ASSET_PREFIX = "assets/mockup/v10/assets/"
V10_PAGE = "assets/mockup/v10/index.html"
V10_BRIDGE = "assets/mockup/v10/android-v10-bridge.js"
LEGACY_ASSETS_PREFIX = "assets/mockup/assets/"
LEGACY_ROOT_FILES = {
    "assets/mockup/vitrine-video-maquette.html",
    "assets/mockup/android-bridge.js",
    "assets/mockup/android-host.css",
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
    if len(expected) != 241:
        raise ValueError(f"Expected 241 referenced v10 assets in manifest, found {len(expected)}")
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

    if V10_PAGE not in names or V10_BRIDGE not in names:
        raise ValueError("APK is missing the v10 HTML entry or Android bridge")
    legacy = sorted(name for name in names if name.startswith(LEGACY_ASSETS_PREFIX) or name in LEGACY_ROOT_FILES)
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
    relative_refs = {
        raw.split("?", 1)[0]
        for raw in re.findall(r'''[\"']((?:assets/)[^\"'\s<>]+)[\"']''', html)
    }
    manifest_refs = {path.removeprefix("assets/mockup/v10/") for path in expected_names}
    if relative_refs != manifest_refs:
        missing = sorted(relative_refs - manifest_refs)
        stale = sorted(manifest_refs - relative_refs)
        raise ValueError(f"v10 HTML/static asset manifest mismatch; unpinned={missing}; unused={stale}")

    mp3_expected = {name for name in expected_names if name.lower().endswith(".mp3")}
    mp4_expected = {name for name in expected_names if name.lower().endswith(".mp4")}
    if len(mp3_expected) != 134 or len(mp4_expected) != 50:
        raise ValueError(f"Unexpected optimized media counts: MP3={len(mp3_expected)} MP4={len(mp4_expected)}")
    if {name for name in names if name.lower().endswith(".mp3")} != mp3_expected:
        raise ValueError("APK has missing or unapproved MP3 assets outside the pinned v10 tree")
    if {name for name in names if name.lower().endswith(".mp4")} != mp4_expected:
        raise ValueError("APK has missing or unapproved MP4 assets outside the pinned v10 tree")
    unexpected = sorted(name for name in names if name.lower().endswith(FORBIDDEN_MEDIA_SUFFIXES))
    if unexpected:
        raise ValueError(f"Unexpected WAV/PCM/non-MP4 video assets in APK: {unexpected[:12]}")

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
