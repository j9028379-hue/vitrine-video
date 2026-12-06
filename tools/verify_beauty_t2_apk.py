#!/usr/bin/env python3
"""Audit BEAUTE-T2 package, sealed music and routes in a Release APK."""
from __future__ import annotations

import base64
import hashlib
import hmac
import io
import json
import sys
import zipfile
from pathlib import Path

TEMPLATE_ID = "BEAUTE-T2"
VERSION = "2.0.4-rc.1"
PACKAGE_ASSET = f"assets/packages/{TEMPLATE_ID}-{VERSION}.zip"
LIBRARY_ASSET = f"assets/music/{TEMPLATE_ID}/{VERSION}/library.json"
TRACK_IDS = ["fma-279239", "fma-277070", "fma-228953", "fma-224058"]
SPECIALITY_ID = "BEAUTE-COIFFEUR-T2"
ARCHIVE_SHA = "8a9beca158f539e98bb8270ad9ec8d7e15a2e6f06de2a3d95e8fec94196145e6"
PLAN_SHA = "a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d"
KDF = "vitrine-internal-music-v1"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def decrypt_vault(sealed: bytes, number: int, iv: bytes) -> bytes:
    if len(sealed) < 48 or sealed[:4] != b"VMP1" or sealed[4:16] != iv:
        raise ValueError(f"music vault #{number}: invalid header/IV")
    prefix = f"{KDF}|{TEMPLATE_ID}|{VERSION}|{number}|"
    mac_key = hashlib.sha256((prefix + "hmac").encode()).digest()
    if not hmac.compare_digest(hmac.new(mac_key, sealed[:-32], hashlib.sha256).digest(), sealed[-32:]):
        raise ValueError(f"music vault #{number}: HMAC mismatch")
    key = hashlib.sha256(prefix.encode()).digest()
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
            raise ValueError("runtime package identity/version mismatch")
        entries = manifest.get("files", [])
        if {row["path"] for row in entries} != names - {"MANIFEST.json"}:
            raise ValueError("runtime package manifest inventory mismatch")
        for row in entries:
            content = package.read(row["path"])
            if len(content) != row["bytes"] or sha(content) != row["sha256"]:
                raise ValueError(f"runtime package manifest hash mismatch: {row['path']}")
        provenance = json.loads(package.read("provenance/source.json"))
        if provenance.get("source_archive_sha256") != ARCHIVE_SHA:
            raise ValueError("pinned source archive hash not embedded")
        form = json.loads(package.read("form/questions.json"))
        response_fields = form.get("fields", [])
        if "conditional" in form or "engine_fields" in form:
            raise ValueError("Beauté T2 runtime question file contains hidden fields/conditional metadata")
        if [field.get("id") for field in response_fields] != ["salon", "ville", "contact", "prix"]:
            raise ValueError("Beauté T2 commercial question order/keys mismatch")
        if [field.get("required") for field in response_fields] != [True, True, True, False]:
            raise ValueError("Beauté T2 required/optional question contract mismatch")
        job_schema = json.loads(package.read("schemas/render-job.json"))
        responses = job_schema["properties"]["reponses"]
        if list(responses.get("properties", {})) != ["salon", "ville", "contact", "prix"]:
            raise ValueError("Beauté T2 RenderJob must allow exactly four response keys")
        if responses.get("required") != ["salon", "ville", "contact"] or responses.get("additionalProperties") is not False:
            raise ValueError("Beauté T2 RenderJob required/optional response shape mismatch")
        if "x-vitrine-conditional-responses" in job_schema:
            raise ValueError("Beauté T2 RenderJob unexpectedly has conditional commercial metadata")
        plan_bytes = package.read("ingenierie/plan.json")
        if sha(plan_bytes) != PLAN_SHA:
            raise ValueError("official layered plan hash mismatch")
        plan = json.loads(plan_bytes)
        if (len(plan["shots"]), sum(len(row["layers"]) for row in plan["shots"]), len(plan["impacts"])) != (18, 23, 7):
            raise ValueError("official plan segment/layer/impact inventory mismatch")
        catalog = json.loads(package.read("catalogue/catalogue.json"))["entries"]
        if len(catalog) != 1 or catalog[0].get("template_id") != TEMPLATE_ID:
            raise ValueError("package catalogue does not define exactly BEAUTE-T2")
        if catalog[0].get("audio") != "audio/profil.json" or "audio/profil.json" in names:
            raise ValueError("package is not routed through sealed internal music resolution")
        audio = json.loads(package.read("audio/catalogue.json"))
        if [row.get("id") for row in audio.get("pistes", [])] != TRACK_IDS:
            raise ValueError("T2 audio catalogue IDs/order mismatch")
        partition = json.loads(package.read("montage/partition.json"))
        if partition["audio"]["include_capture_audio"] is not True:
            raise ValueError("CameraX capture audio must be included in the derived T2 runtime plan")
        windows = partition["texte"]["fenetres"]
        if [window.get("champ") for window in windows] != ["salon", "ville", "prix", "contact"]:
            raise ValueError("T2 progressive response windows are not in the required order")
        if any(window.get("entree") != "vague" for window in windows) or any(
            key in window for window in windows for key in ("editions", "debut_par_edition", "fin_par_edition")
        ):
            raise ValueError("T2 runtime text still contains fixed editorial variants or lacks vague entry")
        if "formulaire/habillage.json" in names:
            raise ValueError("T2 runtime package must not ship fixed editorial source text")
        voice = json.loads(package.read("audio/voix.json"))
        mix = voice.get("mix", {})
        if voice.get("voice_mode") != "captured_camera_x_voice_enabled" or [clip.get("source") for clip in voice.get("clips", [])] != ["camera_x_capture_audio"] * 4:
            raise ValueError("T2 CameraX voice source contract is not enabled")
        if (mix.get("music_open_gain_db"), mix.get("music_under_voice_gain_db"), mix.get("duck_attack_ms"), mix.get("duck_release_ms"), mix.get("voice_gain_db"), mix.get("delivery_audio")) != (-3.0, -10.0, 120, 450, 0.0, "AAC-LC stereo 48 kHz"):
            raise ValueError("T2 voice/music mix contract mismatch")
        return {"package_sha256": sha(package_bytes), "package_bytes": len(package_bytes), "manifest_files": len(entries)}


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_beauty_t2_apk.py RELEASE.apk")
    apk = Path(sys.argv[1])
    if not apk.is_file() or apk.stat().st_size == 0:
        raise SystemExit("BEAUTE-T2 APK AUDIT FAILED: APK missing/empty")
    with zipfile.ZipFile(apk) as outer:
        names = set(outer.namelist())
        if PACKAGE_ASSET not in names or LIBRARY_ASSET not in names:
            raise SystemExit("BEAUTE-T2 APK AUDIT FAILED: runtime package or sealed music library missing")
        library = json.loads(outer.read(LIBRARY_ASSET))
        if library.get("template_id") != TEMPLATE_ID or library.get("version") != VERSION:
            raise ValueError("embedded music library identity mismatch")
        tracks = library.get("tracks", [])
        if [row.get("candidate_id") for row in tracks] != TRACK_IDS:
            raise ValueError("embedded T2 music rotation pool differs from the four approved IDs")
        decrypted_bytes = 0
        for number, track in enumerate(tracks, 1):
            vault_path = f"assets/music/{TEMPLATE_ID}/{VERSION}/{track['vault']}"
            clear = decrypt_vault(outer.read(vault_path), number, base64.b64decode(track["iv_b64"], validate=True))
            if len(clear) != track["bytes"] or sha(clear) != track["sha256"] or track["source_sha256"] != track["sha256"]:
                raise ValueError(f"embedded T2 music integrity mismatch for {track['candidate_id']}")
            decrypted_bytes += len(clear)
        dex = b"".join(outer.read(name) for name in names if name.startswith("classes") and name.endswith(".dex"))
        if not dex or SPECIALITY_ID.encode("ascii") not in dex or TEMPLATE_ID.encode("ascii") not in dex:
            raise ValueError("BEAUTE-T2 routing identity missing from application DEX")
        result = verify_package(outer.read(PACKAGE_ASSET))
    print("BEAUTE-T2 APK AUDIT: PASS")
    print(f"apk={apk.name}")
    print(f"apk_sha256={sha(apk.read_bytes())}")
    print(f"apk_bytes={apk.stat().st_size}")
    print(f"embedded_package={PACKAGE_ASSET}")
    for key, value in result.items():
        print(f"{key}={value}")
    print(f"sealed_music_tracks={len(tracks)}")
    print(f"verified_decrypted_audio_bytes={decrypted_bytes}")
    print("plan=720x1280@30fps, 900 frames, 18 segments, 23 layers, 7 impacts")
    print("capture_audio=CameraX primary-layer voice enabled; four progressive merchant text windows; source_plan=official pinned SHA-256 verified")


if __name__ == "__main__":
    main()
