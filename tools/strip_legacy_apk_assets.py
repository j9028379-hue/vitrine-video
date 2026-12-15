#!/usr/bin/env python3
"""Remove superseded mockup-only payload from an unsigned APK before signing.

This deliberately edits only legacy WebView files whose active application route
has moved to mockup/v10. The source files remain in Git for historical tests.
"""
from __future__ import annotations

import os
import shutil
import sys
import zipfile
from pathlib import Path

LEGACY_PREFIX = "assets/mockup/assets/"
LEGACY_FILES = {
    "assets/mockup/vitrine-video-maquette.html",
    "assets/mockup/android-bridge.js",
    "assets/mockup/android-host.css",
}
# The native review overlay loads this recap through GuideAudioPlayer's stable
# mockup/assets/audio path. Keep these official v10 voices while removing the
# superseded Web mockup tree from Release APKs.
RETAINED_NATIVE_AUDIO = {
    "assets/mockup/assets/audio/vo-recap-scene1.mp3",
    "assets/mockup/assets/audio/en/vo-recap-scene1.mp3",
}


def is_legacy(name: str) -> bool:
    return name not in RETAINED_NATIVE_AUDIO and (
        name.startswith(LEGACY_PREFIX) or name in LEGACY_FILES
    )


def strip(apk: Path) -> tuple[int, int]:
    if not apk.is_file() or apk.stat().st_size == 0:
        raise ValueError(f"APK does not exist or is empty: {apk}")
    temp = apk.with_name(apk.name + ".filtered")
    removed_files = 0
    removed_bytes = 0
    try:
        with zipfile.ZipFile(apk, "r") as source:
            bad = source.testzip()
            if bad:
                raise ValueError(f"Input APK has corrupt ZIP entry: {bad}")
            infos = source.infolist()
            source_names = {item.filename for item in infos}
            missing_native_audio = sorted(RETAINED_NATIVE_AUDIO - source_names)
            if missing_native_audio:
                raise ValueError(f"Required native recap audio is absent from the APK: {missing_native_audio}")
            targets = [item for item in infos if is_legacy(item.filename)]
            target_names = {item.filename for item in targets}
            if not LEGACY_FILES.issubset(target_names):
                missing = sorted(LEGACY_FILES - target_names)
                raise ValueError(f"Expected legacy mockup files are absent: {missing}")
            if not any(item.filename.startswith(LEGACY_PREFIX) for item in targets):
                raise ValueError("No superseded mockup asset tree was found in the APK")
            with zipfile.ZipFile(temp, "w", allowZip64=True) as output:
                output.comment = source.comment
                for info in infos:
                    if is_legacy(info.filename):
                        removed_files += 1
                        removed_bytes += info.file_size
                        continue
                    with source.open(info, "r") as input_stream, output.open(info, "w", force_zip64=True) as output_stream:
                        shutil.copyfileobj(input_stream, output_stream, length=1024 * 1024)
        with zipfile.ZipFile(temp, "r") as result:
            bad = result.testzip()
            if bad:
                raise ValueError(f"Filtered APK has corrupt ZIP entry: {bad}")
            result_names = set(result.namelist())
            leftovers = [name for name in result_names if is_legacy(name)]
            if leftovers:
                raise ValueError(f"Legacy assets remain after filtering: {leftovers[:10]}")
            missing_native_audio = sorted(RETAINED_NATIVE_AUDIO - result_names)
            if missing_native_audio:
                raise ValueError(f"Native recap audio was unexpectedly removed: {missing_native_audio}")
            if "assets/mockup/v10/index.html" not in result_names:
                raise ValueError("Filtering unexpectedly removed the active v10 WebView entry")
        os.replace(temp, apk)
    finally:
        if temp.exists():
            temp.unlink()
    return removed_files, removed_bytes


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: strip_legacy_apk_assets.py <unsigned.apk>")
    try:
        count, size = strip(Path(sys.argv[1]))
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        raise SystemExit(f"APK legacy asset filtering failed: {error}") from error
    print(f"Removed {count} legacy mockup APK entries ({size} uncompressed bytes); source tree unchanged.")


if __name__ == "__main__":
    main()
