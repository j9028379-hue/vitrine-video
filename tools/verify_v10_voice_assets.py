#!/usr/bin/env python3
"""Integrity and MP3-frame-duration audit for V10 spoken voice assets.

This checks the official source ZIP against the app's unpacked asset tree. It is
not an audio decoder or a claim of listening; Android playback still needs a
real device. Duration is derived from MPEG audio frame headers, including VBR.
"""
from __future__ import annotations

import hashlib
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ARCHIVE = ROOT / "google_drive/Maquette-Vitrine-Video-T23-v10.zip"
ASSET_ROOT = ROOT / "vitrine-video-app/src/main/assets/mockup/v10"
HTML = ASSET_ROOT / "index.html"
EXPECTED_ARCHIVE_SHA256 = "ba5585e6d36fcd35aa9d25ef3a636f72e363f543afb8fba1e83881be6d908043"

BITRATES = {
    (1, 1): [0, 32, 64, 96, 128, 160, 192, 224, 256, 288, 320, 352, 384, 416, 448],
    (1, 2): [0, 32, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384],
    (1, 3): [0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320],
    (2, 1): [0, 32, 48, 56, 64, 80, 96, 112, 128, 144, 160, 176, 192, 224, 256],
    (2, 2): [0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160],
    (2, 3): [0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160],
}
SAMPLE_RATES = {1: [44100, 48000, 32000], 2: [22050, 24000, 16000], 2.5: [11025, 12000, 8000]}


def mp3_duration(data: bytes) -> tuple[float, int]:
    """Return frame-derived duration in seconds and MPEG frame count."""
    pos = 0
    if data[:3] == b"ID3" and len(data) >= 10:
        size_bytes = data[6:10]
        tag_size = ((size_bytes[0] & 0x7F) << 21) | ((size_bytes[1] & 0x7F) << 14) | ((size_bytes[2] & 0x7F) << 7) | (size_bytes[3] & 0x7F)
        pos = 10 + tag_size + (10 if data[5] & 0x10 else 0)
    frames = 0
    duration = 0.0
    while pos + 4 <= len(data):
        header = int.from_bytes(data[pos:pos + 4], "big")
        if (header >> 21) & 0x7FF != 0x7FF:
            # Accept a trailing ID3v1 tag; any other unframed tail is not decoded audio.
            if data[pos:pos + 3] == b"TAG":
                break
            raise ValueError(f"invalid MPEG frame sync at byte {pos}")
        version_bits = (header >> 19) & 0x3
        layer_bits = (header >> 17) & 0x3
        bitrate_index = (header >> 12) & 0xF
        sample_index = (header >> 10) & 0x3
        padding = (header >> 9) & 1
        if version_bits == 1 or layer_bits == 0 or bitrate_index in (0, 15) or sample_index == 3:
            raise ValueError(f"invalid MPEG frame header at byte {pos}")
        version = {3: 1, 2: 2, 0: 2.5}[version_bits]
        layer = 4 - layer_bits
        table_version = 1 if version == 1 else 2
        bitrate = BITRATES[(table_version, layer)][bitrate_index] * 1000
        sample_table_key = 1 if version == 1 else version
        sample_rate = SAMPLE_RATES[sample_table_key][sample_index]
        samples = 384 if layer == 1 else (1152 if layer != 3 or version == 1 else 576)
        frame_length = int((12 * bitrate / sample_rate + padding) * 4) if layer == 1 else int((144 if layer != 3 or version == 1 else 72) * bitrate / sample_rate + padding)
        if frame_length < 4 or pos + frame_length > len(data):
            raise ValueError(f"truncated MPEG frame at byte {pos}: need {frame_length}, have {len(data) - pos}")
        frames += 1
        duration += samples / sample_rate
        pos += frame_length
    if not frames:
        raise ValueError("no MPEG audio frames found")
    return duration, frames


def audio_references() -> set[str]:
    content = HTML.read_text(encoding="utf-8")
    refs = set(re.findall(r"(?:mockup/)?assets/audio/[A-Za-z0-9_./-]+\.mp3", content, flags=re.I))
    # The reference HTML uses relative asset URLs and query strings; the normalized
    # key below is relative to the V10 asset root.
    return {ref.removeprefix("mockup/") for ref in refs}


def main() -> int:
    archive_digest = hashlib.sha256(ARCHIVE.read_bytes()).hexdigest()
    if archive_digest != EXPECTED_ARCHIVE_SHA256:
        raise SystemExit(f"Official archive hash mismatch: {archive_digest}")
    refs = audio_references()
    if not refs:
        raise SystemExit("No V10 audio references found in the app HTML")
    failures: list[str] = []
    checked = 0
    total_seconds = 0.0
    with zipfile.ZipFile(ARCHIVE) as archive:
        names = set(archive.namelist())
        source_root = "vitrine-parcours-interactif/"
        for ref in sorted(refs):
            app_file = ASSET_ROOT / ref
            if not app_file.is_file():
                failures.append(f"missing app asset: {ref}")
                continue
            app_data = app_file.read_bytes()
            try:
                seconds, frames = mp3_duration(app_data)
            except ValueError as exc:
                failures.append(f"invalid MP3 {ref}: {exc}")
                continue
            checked += 1
            total_seconds += seconds
            source_name = source_root + ref
            if source_name in names:
                source_data = archive.read(source_name)
                source_duration, source_frames = mp3_duration(source_data)
                # V10 app audio was previously size-optimized/re-encoded. Compare
                # decoded-frame duration with tolerance for encoder delay/padding;
                # do not mistake harmless bitstream differences for truncation.
                if abs(seconds - source_duration) > 0.12:
                    failures.append(f"app/source duration mismatch: {ref} ({seconds:.3f}s vs {source_duration:.3f}s)")
            print(f"{ref}\t{len(app_data)} bytes\t{seconds:.3f}s\t{frames} frames\tsha256={hashlib.sha256(app_data).hexdigest()}")
    print(f"SUMMARY referenced={len(refs)} checked={checked} duration_seconds={total_seconds:.3f} failures={len(failures)}")
    for failure in failures:
        print(f"FAIL: {failure}", file=sys.stderr)
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
