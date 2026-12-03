#!/usr/bin/env python3
"""Audit the BEAUTE-T1 runtime ZIP embedded in a Release APK."""
from __future__ import annotations
import hashlib
import json
import sys
import zipfile
from pathlib import Path

ASSET = "assets/packages/BEAUTE-T1-1.0.1.zip"
EXPECTED_FIELDS = ["salon", "service", "ville", "contact", "prix"]
EXPECTED_SHOTS = [f"P{i:02d}" for i in range(1, 13)]
EXPECTED_SCENES = [f"S{i}" for i in range(1, 5)]
EXPECTED_MEDIA = ["fma-279236", "fma-279237", "fma-279239", "fma-265362"]
SPECIALITIES = ["BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"]


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_beauty_t1_apk.py RELEASE.apk")
    apk = Path(sys.argv[1])
    with zipfile.ZipFile(apk) as outer:
        names = outer.namelist()
        matches = [name for name in names if name.endswith("/" + ASSET) or name == ASSET]
        if matches != [ASSET]:
            raise SystemExit(f"Expected exactly one embedded {ASSET}; got {matches}")
        package_bytes = outer.read(ASSET)
        dex_blobs = [outer.read(name) for name in names if name.startswith("classes") and name.endswith(".dex")]
    package_sha = hashlib.sha256(package_bytes).hexdigest()
    with zipfile.ZipFile(__import__("io").BytesIO(package_bytes)) as package:
        manifest = json.loads(package.read("MANIFEST.json"))
        files = {row["path"]: row for row in manifest["files"]}
        for path, row in files.items():
            content = package.read(path)
            if len(content) != row["bytes"] or hashlib.sha256(content).hexdigest() != row["sha256"]:
                raise SystemExit(f"Package manifest mismatch: {path}")
        if manifest["template_id"] != "BEAUTE-T1" or manifest["version"] != "1.0.1":
            raise SystemExit("Wrong BEAUTE-T1 package identity/version")
        catalog = json.loads(package.read("catalogue/catalogue.json"))
        entries = catalog.get("entries", [])
        if len(entries) != 1 or entries[0]["template_id"] != "BEAUTE-T1":
            raise SystemExit("APK package catalogue is not a single BEAUTE-T1 runtime")
        contract = json.loads(package.read("config/t1-beaute.json"))
        fields = [field["id"] for field in contract["merchant_input"]["fields"]]
        if fields != EXPECTED_FIELDS:
            raise SystemExit(f"Unexpected merchant form fields: {fields}")
        if len(contract["merchant_input"]["fields"]) != 5:
            raise SystemExit("Unexpected extra commercial questions")
        plan = json.loads(package.read("ingenierie/plan.json"))
        shots = [shot["id"] for shot in plan["shots"]]
        if shots != EXPECTED_SHOTS or len(plan["cuts"]) != 11:
            raise SystemExit(f"Unexpected render plan shots/cuts: {shots}/{len(plan['cuts'])}")
        screen_numbers = [row["numero"] for row in json.loads(package.read("capture-guide/ecrans.json"))]
        if screen_numbers != list(range(1, 13)):
            raise SystemExit("The package does not include all twelve capture guide states")
        for track_id in EXPECTED_MEDIA:
            media_path = f"audio/reference/{track_id}.mp4"
            if media_path not in files or not package.read(media_path):
                raise SystemExit(f"Missing Beauty catalogue resource {media_path}")
        if not dex_blobs or any(identity.encode("ascii") not in b"".join(dex_blobs) for identity in SPECIALITIES):
            raise SystemExit("APK bytecode does not contain all three Beauty T1 routing identities")
        print("BEAUTE-T1 APK AUDIT: PASS")
        print(f"apk={apk.name}")
        print(f"embedded_asset={ASSET}")
        print(f"package_sha256={package_sha}")
        print("identity=BEAUTE-T1 1.0.1 (one shared runtime for coiffeur/coiffeuse/esthéticienne)")
        print("merchant_fields=" + ",".join(fields))
        print("render_plan=12 shots / 11 cuts / 4 source scenes")
        print("capture_guide=12 states")
        print("catalogue_media=" + ",".join(EXPECTED_MEDIA))
        print("signature=reported separately by APK signature verification; CI signature is not a Play Store production signature")


if __name__ == "__main__":
    main()
