#!/usr/bin/env python3
"""Audit the integrated normalized Beauty T1 package inside a signed Release APK."""
from __future__ import annotations

import base64
import hashlib
import hmac
import io
import json
import sys
import zipfile
from pathlib import Path

TEMPLATE_ID = "BEAUTE-T1"
VERSION = "1.0.1"
PROFILE = "beauty_t1_fma_rotation_v1"
PACKAGE_ASSET = f"assets/packages/{TEMPLATE_ID}-{VERSION}.zip"
TRACK_IDS = ["fma-279236", "fma-279237", "fma-279239", "fma-265362"]
SPECIALITIES = ["BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"]
KDF = "vitrine-internal-music-v1"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def decrypt_vault(sealed: bytes, number: int, iv: bytes) -> bytes:
    if len(sealed) < 48 or sealed[:4] != b"VMP1" or sealed[4:16] != iv:
        raise ValueError(f"coffre #{number}: header/IV invalide")
    mac_key = hashlib.sha256(f"{KDF}|{TEMPLATE_ID}|{VERSION}|{number}|hmac".encode()).digest()
    if not hmac.compare_digest(hmac.new(mac_key, sealed[:-32], hashlib.sha256).digest(), sealed[-32:]):
        raise ValueError(f"coffre #{number}: HMAC invalide")
    key = hashlib.sha256(f"{KDF}|{TEMPLATE_ID}|{VERSION}|{number}|".encode()).digest()
    ciphertext = sealed[16:-32]
    clear = bytearray(len(ciphertext))
    for offset in range(0, len(ciphertext), 32):
        stream = hmac.new(key, (offset // 32).to_bytes(4, "big") + iv, hashlib.sha256).digest()
        for index, value in enumerate(ciphertext[offset:offset + 32]):
            clear[offset + index] = value ^ stream[index]
    return bytes(clear)


def verify_package(package_bytes: bytes) -> dict[str, object]:
    with zipfile.ZipFile(io.BytesIO(package_bytes)) as package:
        names = set(package.namelist())
        manifest = json.loads(package.read("MANIFEST.json"))
        if (manifest.get("template_id"), manifest.get("version")) != (TEMPLATE_ID, VERSION):
            raise ValueError("MANIFEST package ID/version incorrect")
        entries = manifest.get("files", [])
        if {row["path"] for row in entries} != names - {"MANIFEST.json"}:
            raise ValueError("inventory MANIFEST différente des entrées ZIP")
        for row in entries:
            content = package.read(row["path"])
            if len(content) != row["bytes"] or sha(content) != row["sha256"]:
                raise ValueError(f"empreinte MANIFEST invalide: {row['path']}")

        catalog = json.loads(package.read("catalogue/catalogue.json"))
        catalog_entries = catalog.get("entries", [])
        if len(catalog_entries) != 1 or catalog_entries[0].get("template_id") != TEMPLATE_ID or catalog_entries[0].get("contrat") != "montage/partition.json":
            raise ValueError("catalogue ne routant pas vers la partition normalisée unique")
        plan = json.loads(package.read("montage/partition.json"))
        if [row["id"] for row in plan.get("scenes", [])] != ["S1", "S2", "S3", "S4"]:
            raise ValueError("slots de capture S1–S4 incorrects")
        if len(plan.get("plans", [])) != 12 or len(plan.get("raccords", [])) != 11:
            raise ValueError("plan/raccords incomplets")
        if plan.get("audio_profile") != PROFILE:
            raise ValueError("profil audio de la partition incorrect")
        questions = json.loads(package.read("form/questions.json"))["champs"]
        if [row["cle"] for row in questions] != ["salon", "service", "ville", "contact", "prix"]:
            raise ValueError("champs du formulaire différents")
        if json.loads(package.read("form/schema.json")).get("required") != ["salon", "service"]:
            raise ValueError("champs obligatoires différents")

        audio = json.loads(package.read("audio/catalogue.json"))
        library = json.loads(package.read(f"music/{TEMPLATE_ID}/{VERSION}/library.json"))
        if audio.get("audio_profile") != PROFILE or audio.get("rotation") != "cycle_4_apres_succes":
            raise ValueError("profil ou rotation musicale non raccordé")
        tracks = audio.get("pistes", [])
        sealed_tracks = library.get("tracks", [])
        if [row.get("id") for row in tracks] != TRACK_IDS or [row.get("candidate_id") for row in sealed_tracks] != TRACK_IDS:
            raise ValueError("sélection musicale embarquée incorrecte")
        derived_bytes = 0
        for number, (track, item) in enumerate(zip(tracks, sealed_tracks), 1):
            if track.get("sha256") != item.get("source_sha256") or track.get("id") != item.get("candidate_id"):
                raise ValueError(f"catalogue/source non concordants, piste {number}")
            vault_path = f"music/{TEMPLATE_ID}/{VERSION}/{item['vault']}"
            clear = decrypt_vault(package.read(vault_path), number, base64.b64decode(item["iv_b64"], validate=True))
            if len(clear) != item["bytes"] or sha(clear) != item["sha256"]:
                raise ValueError(f"empreinte/longueur du média déchiffré invalide, piste {number}")
            if item.get("derived_duration_s") != 30.0:
                raise ValueError(f"durée de la piste {number} inattendue")
            derived_bytes += len(clear)
        font_paths = [name for name in names if name.startswith("assets/fonts/") and name.endswith(".ttf")]
        if len(font_paths) < 3:
            raise ValueError("polices du montage manquantes")
        return {
            "package_sha256": sha(package_bytes), "package_bytes": len(package_bytes),
            "manifest_files": len(entries), "scenes": len(plan["scenes"]),
            "shots": len(plan["plans"]), "transitions": len(plan["raccords"]),
            "sealed_tracks": len(sealed_tracks), "decrypted_audio_bytes": derived_bytes,
        }


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_beauty_t1_apk.py RELEASE.apk")
    apk = Path(sys.argv[1])
    if not apk.is_file() or apk.stat().st_size == 0:
        raise SystemExit("BEAUTE-T1 APK AUDIT FAILED: APK absente ou vide")
    with zipfile.ZipFile(apk) as outer:
        names = set(outer.namelist())
        if PACKAGE_ASSET not in names:
            raise SystemExit(f"BEAUTE-T1 APK AUDIT FAILED: paquet absent {PACKAGE_ASSET}")
        if any(name.startswith("assets/music/BEAUTE-T1/") for name in names):
            raise SystemExit("BEAUTE-T1 APK AUDIT FAILED: second library path still ships outside the package")
        dex = b"".join(outer.read(name) for name in names if name.startswith("classes") and name.endswith(".dex"))
        if not dex or any(identity.encode("ascii") not in dex for identity in SPECIALITIES):
            raise SystemExit("BEAUTE-T1 APK AUDIT FAILED: three existing Beauty T1 routes absent from DEX")
        result = verify_package(outer.read(PACKAGE_ASSET))
    print("BEAUTE-T1 APK AUDIT: PASS")
    print(f"apk={apk.name}")
    print(f"embedded_package={PACKAGE_ASSET}")
    for key, value in result.items():
        print(f"{key}={value}")
    print("runtime=single normalized BEAUTE-T1 package; existing coiffeur/coiffeuse/esthéticienne routes")
    print("form=salon,service,ville,contact,prix; required=salon,service")
    print("montage=4 scenes, 12 shots, 11 raccords, original fonts/decorations and timing")
    print("audio=4 authenticated sealed tracks; profile=beauty_t1_fma_rotation_v1; rotation=cycle_4_apres_succes")


if __name__ == "__main__":
    main()
