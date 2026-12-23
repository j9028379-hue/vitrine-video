#!/usr/bin/env python3
"""Verify the transferred Vitrine Video V1.7 archive without changing source files.

Run from any directory:
    python3 00_MANIFESTE/verify_transfer.py
"""
from __future__ import annotations

import binascii
import hashlib
import json
import sys
import zipfile
from collections import Counter
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
UPDATED = BASE / "02_MAQUETTE_BILINGUE_ACTUALISEE"
PRIMARY_ZIP = UPDATED / "VITRINE-V17-MAQUETTE-BILINGUE-VOIX-VALIDEES.zip"
EXPECTED_PRIMARY_SHA256 = "f7f6bd92d5e253210c1537ac6deffb172adf7869f78e3c8e54ed2e183992636f"
EXPECTED_PRIMARY_FILES = 509
EXPECTED_PRIMARY_BYTES = 99_480_234


def sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            h.update(block)
    return h.hexdigest()


def crc32(path: Path) -> str:
    value = 0
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            value = binascii.crc32(block, value)
    return f"{value & 0xFFFFFFFF:08x}"


def main() -> int:
    errors: list[str] = []
    if not PRIMARY_ZIP.is_file():
        print(f"ERROR: missing {PRIMARY_ZIP}", file=sys.stderr)
        return 1

    archive_sha = sha256(PRIMARY_ZIP)
    if archive_sha != EXPECTED_PRIMARY_SHA256:
        errors.append(f"primary ZIP SHA-256 mismatch: {archive_sha}")

    with zipfile.ZipFile(PRIMARY_ZIP) as archive:
        members = [info for info in archive.infolist() if not info.is_dir()]
        if len(members) != EXPECTED_PRIMARY_FILES:
            errors.append(f"primary ZIP file count: {len(members)} != {EXPECTED_PRIMARY_FILES}")
        uncompressed = sum(info.file_size for info in members)
        if uncompressed != EXPECTED_PRIMARY_BYTES:
            errors.append(f"primary ZIP uncompressed bytes: {uncompressed} != {EXPECTED_PRIMARY_BYTES}")
        verified = 0
        for info in members:
            target = UPDATED / info.filename
            if not target.is_file():
                errors.append(f"missing extracted member: {info.filename}")
                continue
            if target.stat().st_size != info.file_size:
                errors.append(f"size mismatch: {info.filename}")
                continue
            if crc32(target) != f"{info.CRC:08x}":
                errors.append(f"CRC-32 mismatch: {info.filename}")
                continue
            verified += 1

    json_files = list(UPDATED.rglob("*.json"))
    invalid_json: list[str] = []
    for path in json_files:
        try:
            json.loads(path.read_text(encoding="utf-8"))
        except Exception as exc:  # noqa: BLE001 - report the exact source failure
            invalid_json.append(f"{path.relative_to(BASE)}: {exc}")
    errors.extend(f"invalid JSON: {entry}" for entry in invalid_json)

    suffixes = Counter(path.suffix.lower() for path in UPDATED.joinpath("MAQUETTE-BILINGUE").rglob("*"))
    guide_inventory = BASE / "10_GUIDES_DES_QUATRE_SCENES/GUIDES_INVENTORY.json"
    guide_data = json.loads(guide_inventory.read_text(encoding="utf-8"))
    if guide_data.get("resolved_from_clone") != guide_data.get("actual_combinations_in_map"):
        errors.append("not all guide audio/video references resolve from the clone")

    result = {
        "status": "PASS" if not errors else "FAIL",
        "primary_zip_sha256": archive_sha,
        "primary_zip_file_members": len(members),
        "primary_zip_uncompressed_bytes": uncompressed,
        "primary_extracted_members_verified": verified,
        "json_files_checked": len(json_files),
        "json_files_invalid": len(invalid_json),
        "primary_asset_suffix_counts": dict(sorted(suffixes.items())),
        "guide_combinations": guide_data.get("actual_combinations_in_map"),
        "guide_resources_resolved": guide_data.get("resolved_from_clone"),
        "errors": errors,
    }
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
