#!/usr/bin/env python3
"""Verify the preserved founder-supplied Beauty T1 source fixture (protected normalized source/runtime package)."""
from __future__ import annotations

import base64
import hashlib
import hmac
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T1-1.0.1.zip"
INTEGRATOR_SOURCE = ROOT / "test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip"
INTEGRATOR_SOURCE_SHA256 = "99c45221b411cde088c68aaa4c2e7fdee50febc1ae6e4db975aa2b2ed408f878"
SOURCE_ROOT = ROOT / "test-fixtures/beauty-t1-source/T1"
COMPATIBLE_CAPTURE_IDS = ["BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"]
TEMPLATE_ID = "BEAUTE-T1"
VERSION = "1.0.1"
PROFILE = "beauty_t1_fma_rotation_v1"
TRACK_IDS = ["fma-279236", "fma-279237", "fma-279239", "fma-265362"]
SOURCE_HASHES = {
    "config/t1-beaute.json": "1e0b83c02189ef8df7f0bbcb2d66b6cf7e3702b476f69e73be19343543e88d7d",
    "ingenierie/plan.json": "3fe0735002bdcb2025305322a3a577821e46557d2fd5291fc81075196fc37dc7",
    "ingenierie/manifest-rushs.json": "2c026f43472354ab7b07fee73f4b86d77192c4ea36200fcdc0658efbc99e03a0",
    "ingenierie/afrobeat.json": "f0c03b1ae2979420242b97ba3d3b6068ecaa1baac2043b66e6b87b26ff650302",
    "ingenierie/recette-sonore.json": "89c334f383a057121652d7b0d6b728aafc638381a827cd0cb0e34fa5f4cb0aa1",
    "ingenierie/recette-video.json": "1ca65eca9ad9d2cfcc805bbfadda7572c4c080932b3156bdec195250f06206a1",
    "ingenierie/media-hashes.json": "a6edd81adcaed4ba7d3585807c863c47df9d555f1724754f5abfab16735bdea9",
}
KDF = "vitrine-internal-music-v1"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def decrypt_vault(sealed: bytes, number: int, iv: bytes) -> bytes:
    if len(sealed) < 48 or sealed[:4] != b"VMP1" or sealed[4:16] != iv:
        raise ValueError(f"piste {number}: enveloppe/IV invalide")
    mac_key = hashlib.sha256(f"{KDF}|{TEMPLATE_ID}|{VERSION}|{number}|hmac".encode()).digest()
    if not hmac.compare_digest(hmac.new(mac_key, sealed[:-32], hashlib.sha256).digest(), sealed[-32:]):
        raise ValueError(f"piste {number}: authentification HMAC invalide")
    key = hashlib.sha256(f"{KDF}|{TEMPLATE_ID}|{VERSION}|{number}|".encode()).digest()
    ciphertext = sealed[16:-32]
    plain = bytearray(len(ciphertext))
    for offset in range(0, len(ciphertext), 32):
        counter = (offset // 32).to_bytes(4, "big")
        stream = hmac.new(key, counter + iv, hashlib.sha256).digest()
        for index, value in enumerate(ciphertext[offset:offset + 32]):
            plain[offset + index] = value ^ stream[index]
    return bytes(plain)


def verify() -> dict[str, object]:
    if not PACKAGE.is_file():
        raise ValueError(f"paquet absent: {PACKAGE}")
    if not INTEGRATOR_SOURCE.is_file() or sha(INTEGRATOR_SOURCE.read_bytes()) != INTEGRATOR_SOURCE_SHA256:
        raise ValueError("archive Integrateur-avec-musiques absente ou empreinte source invalide")
    package_sha = sha(PACKAGE.read_bytes())
    with zipfile.ZipFile(INTEGRATOR_SOURCE) as source_archive, zipfile.ZipFile(PACKAGE) as archive:
        source_names = set(source_archive.namelist())
        if set(archive.namelist()) != source_names:
            raise ValueError("contenu runtime différent de l'archive Integrateur source")
        for path in source_names - {"MANIFEST.json"}:
            if archive.read(path) != source_archive.read(path):
                raise ValueError(f"fichier runtime différent de l'archive source: {path}")
        source_manifest = json.loads(source_archive.read("MANIFEST.json"))
        if source_manifest.get("compatible_template_ids") not in (None, [], COMPATIBLE_CAPTURE_IDS):
            raise ValueError("identifiants de capture incompatibles avec le catalogue app")
        files = set(archive.namelist())
        manifest = json.loads(archive.read("MANIFEST.json"))
        if (manifest.get("template_id"), manifest.get("version")) != (TEMPLATE_ID, VERSION):
            raise ValueError("identité/version MANIFEST incorrecte")
        if manifest.get("compatible_template_ids") != COMPATIBLE_CAPTURE_IDS:
            raise ValueError("les trois cartes Beauty T1 ne sont pas reliées au paquet")
        manifest_rows = manifest.get("files", [])
        declared_paths = {row["path"] for row in manifest_rows}
        if declared_paths != files - {"MANIFEST.json"}:
            raise ValueError("inventaire MANIFEST différent des entrées ZIP")
        for row in manifest_rows:
            data = archive.read(row["path"])
            if len(data) != row["bytes"] or sha(data) != row["sha256"]:
                raise ValueError(f"SHA/taille MANIFEST invalide: {row['path']}")
        for relative, expected in SOURCE_HASHES.items():
            packaged = archive.read(relative)
            fixture = (SOURCE_ROOT / relative).read_bytes()
            if sha(packaged) != expected or packaged != fixture:
                raise ValueError(f"source officielle modifiée ou différente: {relative}")

        catalog = json.loads(archive.read("catalogue/catalogue.json"))
        entries = catalog.get("entries", [])
        if len(entries) != 1 or entries[0].get("template_id") != TEMPLATE_ID:
            raise ValueError("catalogue runtime Beauty non unique")
        if entries[0].get("contrat") != "montage/partition.json":
            raise ValueError("le catalogue ne référence pas montage/partition.json")
        partition = json.loads(archive.read("montage/partition.json"))
        if (partition.get("template_id"), partition.get("version")) != (TEMPLATE_ID, VERSION):
            raise ValueError("identité/version partition incorrecte")
        if (partition.get("largeur"), partition.get("hauteur"), partition.get("fps"), partition.get("duree_s")) != (720, 1280, 30, 30):
            raise ValueError("cadence/canvas/durée partition incorrects")
        if [scene["id"] for scene in partition.get("scenes", [])] != ["S1", "S2", "S3", "S4"]:
            raise ValueError("les quatre slots S1–S4 ne sont pas dans l'ordre officiel")
        if len(partition.get("plans", [])) != 12 or len(partition.get("raccords", [])) != 11:
            raise ValueError("le contrat doit conserver 12 plans et 11 raccords")
        if [row["id"] for row in partition["plans"]] != [f"P{i:02d}" for i in range(1, 13)]:
            raise ValueError("IDs/ordre des 12 plans altérés")
        if partition.get("audio_profile") != PROFILE:
            raise ValueError("profil audio différent du profil approuvé")

        questions = json.loads(archive.read("form/questions.json"))["champs"]
        schema = json.loads(archive.read("form/schema.json"))
        if [row["cle"] for row in questions] != ["salon", "service", "ville", "contact", "prix"]:
            raise ValueError("questions ou leur ordre a changé")
        if schema.get("required") != ["salon", "service"]:
            raise ValueError("champs obligatoires différents du formulaire approuvé")
        guide = json.loads(archive.read("capture-guide/ecrans.json"))
        expected_states = [(scene, state) for scene in ("S1", "S2", "S3", "S4")
                           for state in ("guide", "enregistrement", "verification")]
        if [(row.get("scene_id"), row.get("etat")) for row in guide] != expected_states:
            raise ValueError("les douze états du guide capture ont changé")

        audio = json.loads(archive.read("audio/catalogue.json"))
        if audio.get("audio_profile") != PROFILE or audio.get("rotation") != "cycle_4_apres_succes":
            raise ValueError("profil ou politique de rotation incorrect")
        tracks = audio.get("pistes", [])
        library = json.loads(archive.read(f"music/{TEMPLATE_ID}/{VERSION}/library.json"))
        library_tracks = library.get("tracks", [])
        if [row.get("id") for row in tracks] != TRACK_IDS:
            raise ValueError("ordre des quatre pistes du catalogue altéré")
        if [row.get("candidate_id") for row in library_tracks] != TRACK_IDS:
            raise ValueError("ordre des quatre pistes scellées altéré")
        for number, (track, item) in enumerate(zip(tracks, library_tracks), 1):
            if track.get("sha256") != item.get("source_sha256") or track.get("id") != item.get("candidate_id"):
                raise ValueError(f"métadonnées source incohérentes piste {number}")
            iv = base64.b64decode(item["iv_b64"])
            vault_path = f"music/{TEMPLATE_ID}/{VERSION}/{item['vault']}"
            plain = decrypt_vault(archive.read(vault_path), number, iv)
            if len(plain) != item["bytes"] or sha(plain) != item["sha256"]:
                raise ValueError(f"empreinte/taille de la ressource déchiffrée invalide piste {number}")
            if item.get("duration_s") != 30.0 or item.get("derived_duration_s") != 30.0:
                raise ValueError(f"durée dérivée inattendue piste {number}")
        for name in files:
            if name.startswith(f"music/{TEMPLATE_ID}/{VERSION}/") and name.lower().endswith((".mp3", ".wav", ".m4a")):
                raise ValueError(f"audio en clair dans le paquet: {name}")
        font_paths = [name for name in files if name.startswith("assets/fonts/") and name.lower().endswith(".ttf")]
        if len(font_paths) < 3:
            raise ValueError("polices embarquées manquantes")
        return {
            "package_sha256": package_sha,
            "package_bytes": PACKAGE.stat().st_size,
            "manifest_files": len(manifest_rows),
            "scenes": len(partition["scenes"]),
            "shots": len(partition["plans"]),
            "transitions": len(partition["raccords"]),
            "sealed_tracks": len(library_tracks),
        }


def main() -> None:
    result = verify()
    print("BEAUTE-T1 normalized package verification: PASS")
    for key, value in result.items():
        print(f"{key}={value}")


if __name__ == "__main__":
    main()
