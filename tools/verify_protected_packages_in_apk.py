#!/usr/bin/env python3
"""Static byte-for-byte audit of the eleven founder-protected template package assets in an APK.

Does not load packages through the application engine and does not render them.
"""
from __future__ import annotations

import hashlib
import io
import json
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
BASELINE = ROOT / "docs/BEAUTE_T2_PROTECTED_PACKAGE_SHA256.txt"
PROTECTED_NAMES = {
    "COMMERCE-T1-2.0.0.zip": ("COMMERCE-T1", "2.0.0"),
    "COMMERCE-T2-1.0.0.zip": ("COMMERCE-T2", "1.0.0"),
    "COMMERCE-T3-1.0.0.zip": ("COMMERCE-T3", "1.0.0"),
    "COMMERCE-T4-1.0.0.zip": ("COMMERCE-T4", "1.0.0"),
    "RESTAURATION-T1-1.0.0.zip": ("RESTAURATION-T1", "1.0.0"),
    "RESTAURATION-T2-1.0.0.zip": ("RESTAURATION-T2", "1.0.0"),
    "RESTAURATION-T3-1.0.0.zip": ("RESTAURATION-T3", "1.0.0"),
    "RESTAURATION-T5-1.0.0.zip": ("RESTAURATION-T5", "1.0.0"),
    "BEAUTE-T1-1.0.1.zip": ("BEAUTE-T1", "1.0.1"),
    "BEAUTE-T1-ADAPTE-1.0.0.zip": ("BEAUTE-T1-ADAPTE", "1.0.0"),
    "BEAUTE-T2-3.0.0.zip": ("BEAUTE-T2", "3.0.0"),
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def expected_hashes() -> dict[str, str]:
    entries: dict[str, str] = {}
    for line in BASELINE.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        digest, path = line.split(maxsplit=1)
        name = Path(path.strip()).name
        if name in PROTECTED_NAMES:
            entries[name] = digest
    if set(entries) != set(PROTECTED_NAMES):
        missing = sorted(set(PROTECTED_NAMES) - set(entries))
        raise ValueError(f"Protected baseline does not contain all eleven APK-protected packages; missing={missing}")
    return entries


def verify(apk_path: Path) -> None:
    if not apk_path.is_file() or apk_path.stat().st_size == 0:
        raise ValueError(f"APK missing or empty: {apk_path}")
    hashes = expected_hashes()
    with zipfile.ZipFile(apk_path) as apk:
        for filename, (template_id, version) in PROTECTED_NAMES.items():
            asset = f"assets/packages/{filename}"
            try:
                package_bytes = apk.read(asset)
            except KeyError as exc:
                raise ValueError(f"Protected package missing from APK: {asset}") from exc
            actual = sha(package_bytes)
            expected = hashes[filename]
            if actual != expected:
                raise ValueError(f"Protected package SHA mismatch: {filename}: expected={expected} actual={actual}")
            with zipfile.ZipFile(io.BytesIO(package_bytes)) as package:
                manifest = json.loads(package.read("MANIFEST.json"))
            if (manifest.get("template_id"), manifest.get("version")) != (template_id, version):
                raise ValueError(
                    f"Protected package identity mismatch in APK: {filename}: "
                    f"{manifest.get('template_id')}@{manifest.get('version')}"
                )
            print(f"{template_id}\t{version}\t{expected}\t{actual}\tMATCH")
    print(f"APK_SHA256\t{sha(apk_path.read_bytes())}")
    print(f"APK_BYTES\t{apk_path.stat().st_size}")


def main() -> int:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_protected_packages_in_apk.py RELEASE.apk")
    try:
        verify(Path(sys.argv[1]))
    except (OSError, ValueError, zipfile.BadZipFile, KeyError, json.JSONDecodeError) as exc:
        print(f"PROTECTED APK PACKAGE AUDIT FAILED: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
