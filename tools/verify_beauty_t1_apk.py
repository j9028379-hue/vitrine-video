#!/usr/bin/env python3
"""Backward-compatible entry point for auditing the active, independent Beauty T1 APK package."""
from __future__ import annotations
import sys
from pathlib import Path

from verify_beauty_t1_t2_adaptation import verify_apk, verify_package


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_beauty_t1_apk.py RELEASE.apk")
    apk = Path(sys.argv[1])
    digest, manifest = verify_package()
    verify_apk(apk, digest)
    print("BEAUTE-T1 ADAPTATION APK AUDIT: PASS")
    print(f"apk={apk.name}")
    print(f"embedded_package=BEAUTE-T1-ADAPTE-1.0.0.zip sha256={digest}")
    print(f"manifest_files={len(manifest['files'])}; independent template/music identity; four authenticated T2 tracks")
    print("form=salon/ville/contact required; prix optional; no fifth Beauty question; capture guide preserved")
    print("rotation=cycle_4_apres_succes; Commerce T2 demo voice is not included")


if __name__ == "__main__": main()
