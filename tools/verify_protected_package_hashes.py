#!/usr/bin/env python3
"""Fail if any baseline template ZIP changes; newly added packages are allowed."""
from __future__ import annotations
import hashlib
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
BASELINE = ROOT / "docs/BEAUTE_T2_PROTECTED_PACKAGE_SHA256.txt"

def main() -> int:
    failures = []
    entries = []
    for line in BASELINE.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        try:
            digest, relpath = line.split(maxsplit=1)
        except ValueError:
            failures.append(f"Malformed baseline line: {line!r}")
            continue
        path = ROOT / relpath.strip()
        if not path.is_file():
            failures.append(f"Missing protected package: {relpath.strip()}")
            continue
        actual = hashlib.sha256(path.read_bytes()).hexdigest()
        if actual != digest:
            failures.append(f"Hash changed: {relpath.strip()} expected={digest} actual={actual}")
        entries.append(relpath.strip())
    if not entries:
        failures.append("Protected-package baseline is empty")
    if len(entries) != len(set(entries)):
        failures.append("Protected-package baseline contains duplicate paths")
    if failures:
        print("\n".join(failures), file=sys.stderr)
        return 1
    print(f"Protected ZIP hashes unchanged: {len(entries)} baseline packages")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
