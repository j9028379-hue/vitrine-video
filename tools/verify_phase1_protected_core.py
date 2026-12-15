#!/usr/bin/env python3
"""Verify the phase-1 immutable media/capture/render core against its frozen SHA-256 baseline."""
from __future__ import annotations

import hashlib
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
BASELINE = ROOT / "docs/PHASE1_PROTECTED_CORE_SHA256.txt"


def main() -> int:
    mismatches: list[str] = []
    count = 0
    for line in BASELINE.read_text(encoding="utf-8").splitlines():
        if not line or line.startswith("#"):
            continue
        expected, relative = line.split("  ", 1)
        path = ROOT / relative
        count += 1
        if not path.is_file():
            mismatches.append(f"MISSING {relative}")
            continue
        actual = hashlib.sha256(path.read_bytes()).hexdigest()
        if actual != expected:
            mismatches.append(f"CHANGED {relative}: expected {expected}, got {actual}")
    if mismatches:
        print("Protected-core integrity FAILED:")
        print("\n".join(mismatches))
        return 1
    print(f"Protected-core SHA-256 unchanged: {count} files")
    return 0


if __name__ == "__main__":
    sys.exit(main())
