#!/usr/bin/env python3
"""Allow only the SHA-pinned official v10 MP4 demo assets in app APKs."""
from __future__ import annotations

import hashlib
from pathlib import Path
from typing import Callable, Iterable

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "docs/PHASE1_V10_VIDEO_SHA256.txt"
SOURCE_ASSETS = ROOT / "vitrine-video-app/src/main"
V10_VIDEO_PREFIX = "assets/mockup/v10/assets/video/"
FORBIDDEN_MEDIA_SUFFIXES = (".wav", ".pcm", ".mov", ".avi", ".mkv")


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def expected_video_hashes() -> dict[str, str]:
    expected: dict[str, str] = {}
    for line in MANIFEST.read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        digest, asset_name = line.split(maxsplit=1)
        asset_name = asset_name.strip()
        if not asset_name.startswith(V10_VIDEO_PREFIX) or not asset_name.lower().endswith(".mp4"):
            raise ValueError(f"Unexpected path in official v10 MP4 manifest: {asset_name}")
        if len(digest) != 64 or any(ch not in "0123456789abcdef" for ch in digest.lower()):
            raise ValueError(f"Invalid SHA-256 in official v10 MP4 manifest: {asset_name}")
        if asset_name in expected:
            raise ValueError(f"Duplicate official v10 MP4 manifest entry: {asset_name}")
        expected[asset_name] = digest.lower()
    if not expected:
        raise ValueError("Official v10 MP4 manifest is empty")
    return expected


def audit_apk_media(apk_names: Iterable[str], read_asset: Callable[[str], bytes]) -> tuple[str, ...]:
    """Verify exact official demo MP4 set and bytes; reject every other video/PCM asset."""
    expected = expected_video_hashes()
    names = set(apk_names)
    actual_mp4 = {name for name in names if name.lower().endswith(".mp4")}
    if actual_mp4 != set(expected):
        missing = sorted(set(expected) - actual_mp4)
        extra = sorted(actual_mp4 - set(expected))
        raise ValueError(f"APK v10 MP4 inventory mismatch; missing={missing}; extra={extra}")
    other_media = sorted(
        name for name in names
        if name.lower().endswith(FORBIDDEN_MEDIA_SUFFIXES)
    )
    if other_media:
        raise ValueError(f"Unexpected WAV/PCM/non-MP4 video assets in APK: {other_media}")

    for asset_name, expected_sha in expected.items():
        source = SOURCE_ASSETS / asset_name
        if not source.is_file():
            raise ValueError(f"Official v10 MP4 missing from source tree: {asset_name}")
        source_sha = sha256(source.read_bytes())
        if source_sha != expected_sha:
            raise ValueError(f"Source v10 MP4 differs from pinned archive hash: {asset_name}")
        apk_sha = sha256(read_asset(asset_name))
        if apk_sha != expected_sha:
            raise ValueError(f"APK v10 MP4 differs from pinned archive hash: {asset_name}")
    return tuple(sorted(expected))
