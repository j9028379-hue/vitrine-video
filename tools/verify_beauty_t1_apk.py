#!/usr/bin/env python3
"""Audit the real BEAUTE-T1 package and its isolated sealed FMA music library in an APK."""
from __future__ import annotations
import base64
import hashlib
import hmac
import io
import json
import math
import sys
import zipfile
from pathlib import Path

TEMPLATE_ID = "BEAUTE-T1"
VERSION = "1.0.1"
AUDIO_PROFILE = "beauty_t1_fma_rotation_v1"
ASSET = f"assets/packages/{TEMPLATE_ID}-{VERSION}.zip"
LIBRARY = f"assets/music/{TEMPLATE_ID}/{VERSION}/library.json"
EXPECTED_FIELDS = ["salon", "service", "ville", "contact", "prix"]
EXPECTED_SHOTS = [f"P{i:02d}" for i in range(1, 13)]
EXPECTED_MEDIA = ["fma-279236", "fma-279237", "fma-279239", "fma-265362"]
EXPECTED_SCENES = ["S1", "S2", "S3", "S4"]
SPECIALITIES = ["BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"]
KDF = "vitrine-internal-music-v1"
MAGIC = b"VMP1"


def fail(message: str) -> None:
    raise SystemExit(f"BEAUTE-T1 APK AUDIT FAILED: {message}")


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def json_entry(z: zipfile.ZipFile, path: str) -> dict:
    try:
        return json.loads(z.read(path))
    except Exception as exc:
        fail(f"invalid/missing {path}: {exc}")


def key_for(version: str, number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"{KDF}|{TEMPLATE_ID}|{version}|{number}|{suffix}".encode()).digest()


def open_vault(data: bytes, version: str, number: int, iv: bytes) -> bytes:
    if len(data) < 48 or data[:4] != MAGIC or data[4:16] != iv:
        fail(f"track {number} vault header or IV invalid")
    mac_key = key_for(version, number, "hmac")
    if not hmac.compare_digest(hmac.new(mac_key, data[:-32], hashlib.sha256).digest(), data[-32:]):
        fail(f"track {number} vault HMAC invalid")
    cipher = data[16:-32]
    out = bytearray()
    key = key_for(version, number)
    for off in range(0, len(cipher), 32):
        counter = (off // 32).to_bytes(4, "big")
        stream = hmac.new(key, counter + iv, hashlib.sha256).digest()
        out.extend(a ^ b for a, b in zip(cipher[off:off + 32], stream))
    return bytes(out)


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_beauty_t1_apk.py RELEASE.apk")
    apk = Path(sys.argv[1])
    if not apk.is_file() or apk.stat().st_size == 0:
        fail("APK absent ou vide")

    with zipfile.ZipFile(apk) as outer:
        names = set(outer.namelist())
        if ASSET not in names:
            fail(f"APK package absent: {ASSET}")
        if LIBRARY not in names:
            fail(f"bibliothèque musicale Beauty séparée absente: {LIBRARY}")
        package_bytes = outer.read(ASSET)
        package_sha = sha(package_bytes)
        package = zipfile.ZipFile(io.BytesIO(package_bytes))
        manifest = json_entry(package, "MANIFEST.json")
        if manifest.get("template_id") != TEMPLATE_ID or manifest.get("version") != VERSION:
            fail("identité/version package runtime incorrecte")
        for row in manifest.get("files", []):
            raw = package.read(row["path"])
            if len(raw) != row["bytes"] or sha(raw) != row["sha256"]:
                fail(f"MANIFEST package mismatch: {row['path']}")

        catalog = json_entry(package, "catalogue/catalogue.json")
        entries = catalog.get("entries", [])
        if len(entries) != 1 or entries[0].get("template_id") != TEMPLATE_ID:
            fail("le catalogue n'embarque pas un runtime Beauty partagé unique")
        runtime_contract_path = "templates/beauty/beauty-t1/montage/contrat-candidat.json"
        if entries[0].get("contrat") != runtime_contract_path:
            fail("le catalogue ne référence pas le contrat runtime commun Beauty")
        runtime_contract = json_entry(package, runtime_contract_path)
        if runtime_contract.get("template_id") != TEMPLATE_ID or runtime_contract.get("version") != VERSION:
            fail("identité/version du contrat runtime commun incorrecte")
        if [scene.get("id") for scene in runtime_contract.get("scenes", [])] != EXPECTED_SCENES:
            fail("le contrat runtime partagé ne contient pas les quatre scènes de capture")
        if [shot.get("id") for shot in runtime_contract.get("plans", [])] != EXPECTED_SHOTS:
            fail("le contrat runtime partagé ne contient pas P01–P12")
        contract = json_entry(package, "config/t1-beaute.json")
        fields = [row["id"] for row in contract["merchant_input"]["fields"]]
        if fields != EXPECTED_FIELDS or len(fields) != 5:
            fail(f"champs commerciaux inattendus: {fields}")
        required = [row["id"] for row in contract["merchant_input"]["fields"] if row["required"]]
        if required != ["salon", "service"]:
            fail(f"champs obligatoires inattendus: {required}")
        plan = json_entry(package, "ingenierie/plan.json")
        if [shot["id"] for shot in plan["shots"]] != EXPECTED_SHOTS or len(plan["cuts"]) != 11:
            fail("le RenderPlan ne contient pas P01–P12 et les onze raccords")
        if contract["renderer"].get("width") != 720 or contract["renderer"].get("height") != 1280 or contract["renderer"].get("fps") != 30 or contract["renderer"].get("frames") != 900:
            fail("dimensions/cadence/durée du contrat RenderPlan inattendues")
        if plan.get("audio", {}).get("enabled") is not False or plan.get("audio", {}).get("policy") != "no_stream":
            fail("le JSON Web source no_stream a été altéré")
        guide = json_entry(package, "templates/beauty/beauty-t1/capture-guide/ecrans.json")
        if [row.get("numero") for row in guide] != list(range(1, 13)):
            fail("guide de capture incomplet")
        source_rushes = json_entry(package, "ingenierie/media-hashes.json")["files"]
        if [row["id"] for row in source_rushes] != EXPECTED_MEDIA:
            fail("les quatre MP4 de référence ne correspondent pas aux IDs sources")
        reference_catalog = json_entry(package, "audio/catalogue-reference.json")
        reference_tracks = reference_catalog.get("tracks", [])
        if reference_catalog.get("render_policy") != "reference_only_not_a_music_source" or reference_catalog.get("media_embedded") is not False:
            fail("le catalogue de référence doit rester metadata-only et no-stream")
        if [row.get("id") for row in reference_tracks] != EXPECTED_MEDIA or len(reference_tracks) != 4:
            fail("le catalogue metadata-only ne contient pas les quatre sources attendues")
        for row, proof in zip(reference_tracks, source_rushes):
            expected_source = f"test-fixtures/beauty-t1-source/T1/media/afrobeat/{row['id']}.mp4"
            if row.get("source_file") != expected_source or row.get("usage") != "reference_only_no_stream":
                fail(f"provenance/usage incorrecte pour {row.get('id')}")
            if row.get("sha256") != proof.get("sha256") or row.get("bytes") != proof.get("bytes"):
                fail(f"hash/taille de référence incorrects pour {row.get('id')}")
        if any(name.startswith("audio/reference/") and name.lower().endswith(".mp4") for name in package.namelist()):
            fail("un master MP4 reference-only fuit dans le package de production")

        adaptation = json_entry(package, "ingenierie/android-audio-adaptation-v1.json")
        if adaptation.get("schema") != "vv.android.beaute.t1.audio-adaptation/1":
            fail("adaptation Android versionnée manquante")
        if adaptation.get("source_policy", {}).get("policy") != "no_stream" or adaptation.get("source_policy", {}).get("source_is_preserved_verbatim") is not True:
            fail("l'adaptation Android ne préserve pas le contrat Web no_stream")
        audio = json_entry(package, "audio/catalogue.json")
        voices = json_entry(package, "audio/voix.json")
        if audio.get("audio_profile") != AUDIO_PROFILE or audio.get("rotation") != "cycle_4_apres_succes":
            fail("profil/rotation A-B-C-D non raccordés dans le package")
        tracks = audio.get("pistes", [])
        if [row.get("id") for row in tracks] != EXPECTED_MEDIA or len(tracks) != 4:
            fail("le catalogue jouable n'a pas exactement les quatre pistes approuvées")
        if voices.get("voice_mode") != "merchant_captured_scene_audio_only" or voices.get("synthetic_voice") is not False:
            fail("audio CameraX ou exclusion de voix synthétique non déclarée")

        library = json.loads(outer.read(LIBRARY))
        if library.get("template_id") != TEMPLATE_ID or library.get("version") != VERSION:
            fail("identité/version bibliothèque interne incorrecte")
        if library.get("audio_profile") != AUDIO_PROFILE or library.get("cipher") != "HMAC_SHA256_CTR_V1":
            fail("profil/coffre bibliothèque interne invalide")
        library_tracks = library.get("tracks", [])
        if [row.get("candidate_id") for row in library_tracks] != EXPECTED_MEDIA or len(library_tracks) != 4:
            fail("bibliothèque Beauté isolée: ordre ou nombre de pistes incorrect")
        beauty_music_root = f"assets/music/{TEMPLATE_ID}/{VERSION}/"
        if any(name.startswith(beauty_music_root) and name.lower().endswith((".mp3", ".wav", ".m4a")) for name in names):
            fail("un fichier musical FMA en clair fuit dans la bibliothèque Beauté")

        music_source_bytes = 0
        music_derived_bytes = 0
        for position, (track, item, adapted) in enumerate(zip(tracks, library_tracks, adaptation["tracks"]), start=1):
            if len({track.get("numero"), item.get("numero"), adapted.get("numero")}) != 1:
                fail(f"numéro bibliothèque/catalogue incohérent #{position}")
            expected_id = EXPECTED_MEDIA[position - 1]
            if len({track.get("id"), item.get("candidate_id"), adapted.get("id")}) != 1:
                fail(f"ID bibliothèque/catalogue incohérent #{position}")
            expected_source_sha = adapted["source_sha256"]
            if track.get("sha256") != expected_source_sha or item.get("source_sha256") != expected_source_sha:
                fail(f"SHA de l’original source non aligné pour {expected_id}")
            if item.get("sha256") != item.get("derived_sha256"):
                fail(f"SHA de l’extrait dérivé non aligné pour {expected_id}")
            if item.get("source_debut_s") != track.get("source_debut_s") or item.get("source_debut_s") != adapted.get("source_start_sec"):
                fail(f"départ original de recette non aligné pour {expected_id}")
            if item.get("resource_debut_s") != 0.0:
                fail(f"l’extrait utilisé ne commence pas au début de sa ressource pour {expected_id}")
            if item.get("duration_s") != adapted.get("duration_sec") or item.get("duration_s") != 30.0:
                fail(f"fenêtre musicale utilisée différente de 30 s pour {expected_id}")
            source_duration = item.get("source_duration_s")
            used_end = item.get("source_debut_s", 0.0) + item.get("duration_s", 0.0)
            if not isinstance(source_duration, (int, float)) or source_duration < used_end:
                fail(f"fenêtre dérivée dépasse la durée originale pour {expected_id}")
            derivation = item.get("derivation", {})
            if derivation.get("codec") != "MP3/libmp3lame" or derivation.get("quality_mode") != "VBR q=0" or not derivation.get("encoder"):
                fail(f"paramètres d’encodage dérivé non documentés pour {expected_id}")
            if not isinstance(derivation.get("sample_rate_hz"), int) or derivation["sample_rate_hz"] <= 0:
                fail(f"fréquence d’échantillonnage dérivée invalide pour {expected_id}")
            if derivation.get("channels") not in (1, 2):
                fail(f"nombre de canaux dérivé invalide pour {expected_id}")
            if not (29.94 <= item.get("derived_duration_s", 0.0) <= 30.12):
                fail(f"durée encodée de l’extrait inattendue pour {expected_id}")
            if track.get("target_lufs_i") != adapted.get("target_lufs_i") or item.get("target_lufs_i") != adapted.get("target_lufs_i"):
                fail(f"niveau LUFS de recette non aligné pour {expected_id}")
            if track.get("true_peak_dbtp") != adapted.get("true_peak_dbtp") or item.get("target_true_peak_dbtp") != adapted.get("true_peak_dbtp"):
                fail(f"true peak recette non aligné pour {expected_id}")
            if track.get("fade_in_ms") != adapted.get("fade_in_ms") or track.get("fade_out_ms") != adapted.get("fade_out_ms"):
                fail(f"fondus de la recette non alignés pour {expected_id}")
            source_lufs = item.get("source_lufs_i")
            source_tp = item.get("source_true_peak_dbtp")
            if not isinstance(source_lufs, (int, float)) or not math.isfinite(source_lufs):
                fail(f"LUFS source non mesuré pour {expected_id}")
            if not isinstance(source_tp, (int, float)) or not math.isfinite(source_tp):
                fail(f"true peak source non mesuré pour {expected_id}")
            for required_key in ("source", "licence", "credit"):
                if not track.get(required_key):
                    fail(f"attribution {required_key} absente pour {expected_id}")
            if track.get("licence") != "CC BY 4.0" or track.get("content_id") != "non-verifie":
                fail(f"licence ou statut Content ID incorrect pour {expected_id}")

            vault_path = f"assets/music/{TEMPLATE_ID}/{VERSION}/{item['vault']}"
            if vault_path not in names:
                fail(f"fichier scellé absent: {item['vault']}")
            iv = base64.b64decode(item["iv_b64"], validate=True)
            clear = open_vault(outer.read(vault_path), VERSION, item["numero"], iv)
            derived_sha = item["derived_sha256"]
            if len(clear) != item["bytes"] or sha(clear) != derived_sha:
                fail(f"SHA/bytes extrait dérivé non vérifiés #{position}")
            if not isinstance(item.get("source_bytes"), int) or item["source_bytes"] <= len(clear):
                fail(f"taille/provenance originale invalide ou extrait non réduit #{position}")
            original_lufs = item.get("original_source_lufs_i")
            original_tp = item.get("original_source_true_peak_dbtp")
            if not isinstance(original_lufs, (int, float)) or not math.isfinite(original_lufs):
                fail(f"LUFS original non mesuré pour {expected_id}")
            if not isinstance(original_tp, (int, float)) or not math.isfinite(original_tp):
                fail(f"true peak original non mesuré pour {expected_id}")
            music_source_bytes += item["source_bytes"]
            music_derived_bytes += len(clear)
            print(
                f"FMA_DERIVATION_AUDIT id={expected_id} source_bytes={item['source_bytes']} "
                f"source_duration_sec={source_duration:.6f} source_start_sec={item['source_debut_s']:.6f} "
                f"used_sec={item['duration_s']:.3f} derived_bytes={len(clear)} "
                f"derived_sha256={derived_sha} measured_lufs_i={source_lufs:.2f} "
                f"measured_true_peak_dbtp={source_tp:.2f} target_lufs_i={item['target_lufs_i']} "
                f"target_true_peak_dbtp={item['target_true_peak_dbtp']} fade_in_ms={track['fade_in_ms']} "
                f"fade_out_ms={track['fade_out_ms']}"
            )
            if not (clear.startswith(b"ID3") or (len(clear) > 2 and clear[0] == 0xFF and clear[1] & 0xE0 == 0xE0)):
                fail(f"ressource scellée #{position} n'est pas un MP3")

        dex_blobs = [outer.read(name) for name in names if name.startswith("classes") and name.endswith(".dex")]
        if not dex_blobs or any(identity.encode("ascii") not in b"".join(dex_blobs) for identity in SPECIALITIES):
            fail("routage DEX ne contient pas les trois spécialités Beauté T1")

    print("BEAUTE-T1 APK AUDIT: PASS")
    print(f"apk={apk.name}")
    print(f"embedded_package={ASSET}")
    print(f"package_sha256={package_sha}")
    print("runtime=BEAUTE-T1 1.0.1; one shared package for coiffeur/coiffeuse/esthéticienne")
    print("render_plan=720x1280, 30 fps, 900 frames, 12 shots, 11 raccords, 4 CameraX scenes")
    print("merchant_fields=salon,service,ville,contact,prix; required=salon,service")
    print("android_audio_profile=beauty_t1_fma_rotation_v1; source Web no_stream preserved")
    print(f"fma_original_bytes={music_source_bytes}; sealed_derived_bytes={music_derived_bytes}; reduced={music_source_bytes - music_derived_bytes}")
    print("fma_tracks=" + ",".join(EXPECTED_MEDIA) + "; original + derived SHA-256, MP3 frames, vault HMAC verified")
    print("rotation=A-B-C-D-A after successful verified render; capture audio retained; no generated voice")
    print("music_mix=AAC; stereo 48 kHz target; source measurement and recipe LUFS/true-peak metadata checked")
    print("content_id=non-verifie")


if __name__ == "__main__":
    main()
