#!/usr/bin/env python3
"""Read-only verification of the assets in the newly built baseline APK.

This checks bytes inside the APK; it does not claim CameraX, Media3, a phone, or
new MP4 execution. Native compilation and device tests remain separate gates.
"""
from __future__ import annotations

import argparse
import hashlib
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
V17 = ASSETS / "mockup/v17"
EXPECTED_PACKAGES = {
    "COMMERCE-T1-2.0.0.zip",
    "COMMERCE-T2-1.0.0.zip",
    "COMMERCE-T3-1.0.0.zip",
    "COMMERCE-T4-1.0.0.zip",
    "RESTAURATION-T1-1.0.0.zip",
    "RESTAURATION-T2-1.0.0.zip",
    "RESTAURATION-T3-1.0.0.zip",
    "RESTAURATION-T5-1.0.0.zip",
}


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--repo", type=Path, default=ROOT)
    args = parser.parse_args()
    apk = args.apk.resolve()
    repo = args.repo.resolve()
    assets = repo / "vitrine-video-app/src/main/assets"
    v17 = assets / "mockup/v17"
    if not apk.is_file() or apk.stat().st_size == 0:
        raise ValueError(f"APK absent ou vide: {apk}")
    with zipfile.ZipFile(apk) as archive:
        names = set(archive.namelist())
        v17_files = sorted(path for path in v17.rglob("*") if path.is_file())
        if len(v17_files) != 458:
            raise ValueError(f"attendu 458 fichiers V17 dans la source, obtenu {len(v17_files)}")
        for path in v17_files:
            relative = path.relative_to(assets).as_posix()
            member = "assets/" + relative
            if member not in names:
                raise ValueError(f"fichier V17 absent de l’APK: {member}")
            if archive.read(member) != path.read_bytes():
                raise ValueError(f"fichier V17 modifié dans l’APK: {member}")
        packages = {path.name for path in (assets / "packages").glob("*.zip")}
        if packages != EXPECTED_PACKAGES:
            raise ValueError(f"paquets opérationnels inattendus: {sorted(packages)}")
        for name in sorted(EXPECTED_PACKAGES):
            member = "assets/packages/" + name
            if member not in names or archive.read(member) != (assets / "packages" / name).read_bytes():
                raise ValueError(f"ZIP historique absent ou modifié: {member}")
        if any("BEAUTE" in name.upper() for name in names if name.startswith("assets/packages/")):
            raise ValueError("un ZIP Beauté est présent dans les assets opérationnels")
        if any(name.startswith("assets/music/BEAUTE") for name in names):
            raise ValueError("une bibliothèque musicale Beauté est présente dans l’APK")
        if any("test-fixtures" in name or "historical-app-assets" in name for name in names):
            raise ValueError("une fixture historique est présente dans l’APK")
        old_surfaces = (
            "assets/mockup/vitrine-video-maquette.html",
            "assets/mockup/android-bridge.js",
            "assets/mockup/android-host.css",
        )
        if any(name in old_surfaces or name.startswith("assets/mockup/assets/") for name in names):
            raise ValueError("une ancienne prévisualisation a été réintroduite dans l’APK")
        for name in ("pack-contracts.json", "pack-contracts.js", "livraison-moteur-adapter.js", "livraison-moteur-native.js"):
            member = "assets/" + name
            if member not in names or archive.read(member) != (assets / name).read_bytes():
                raise ValueError(f"adaptateur/contrat absent ou modifié: {member}")
        if not any(name == "classes.dex" or name.startswith("classes") and name.endswith(".dex") for name in names):
            raise ValueError("aucun DEX dans l’APK")
    digest = sha256(apk.read_bytes())
    print(f"PASS APK baseline: {len(v17_files)} fichiers V17, 8 ZIP, contrats et adaptateur exacts.")
    print(f"APK {apk} ({apk.stat().st_size} octets) SHA-256 {digest}")
    print("NON PROUVÉ par ce contrôle: CameraX, Media3, téléphone, MP4 nouveau.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"FAIL APK baseline: {error}", file=sys.stderr)
        raise SystemExit(1)
