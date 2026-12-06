#!/usr/bin/env python3
"""Build deterministic sealed Android library files for the four active T2 M4A beds."""
from __future__ import annotations
import base64
import hashlib
import hmac
import json
from pathlib import Path
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "integration-sources/beauty-t2/T2-ingenierie-sans-videos.zip"
DEST = ROOT / "vitrine-video-app/src/main/assets/music/BEAUTE-T2/2.0.4-rc.1"
TEMPLATE_ID = "BEAUTE-T2"
VERSION = "2.0.4-rc.1"
KDF_LABEL = "vitrine-internal-music-v1"
EXPECTED_ARCHIVE_SHA256 = "8a9beca158f539e98bb8270ad9ec8d7e15a2e6f06de2a3d95e8fec94196145e6"
EXPECTED_TRACKS = {
    "A": ("fma-279239", "e6c9f21e2d9dd3b66156197eb491f6a3767e7597f0f49abc38e3662827865c0e"),
    "B": ("fma-277070", "6a05fe7670a0f8c32c3aa07e6ea00a13198a1bdeffbfbdbbfc8925a3d6b09fe9"),
    "C": ("fma-228953", "592680399f40d785ea70649838612ea4343b6cd24c1dc14ed2051d943a9a7f25"),
    "D": ("fma-224058", "92b80ae9456c2d7793abbdf383e584166c9ebaf207c8830fc45c752e617bcdac"),
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def key_for(number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"{KDF_LABEL}|{TEMPLATE_ID}|{VERSION}|{number}|{suffix}".encode()).digest()


def xor_stream(data: bytes, key: bytes, iv: bytes) -> bytes:
    out = bytearray(len(data))
    offset = 0
    counter = 0
    while offset < len(data):
        block = hmac.new(key, counter.to_bytes(4, "big") + iv, hashlib.sha256).digest()
        count = min(len(block), len(data) - offset)
        for j in range(count):
            out[offset + j] = data[offset + j] ^ block[j]
        offset += count
        counter += 1
    return bytes(out)


def seal(plain: bytes, number: int, iv: bytes) -> bytes:
    cipher = xor_stream(plain, key_for(number), iv)
    header = b"VMP1" + iv
    return header + cipher + hmac.new(key_for(number, "hmac"), header + cipher, hashlib.sha256).digest()


def main() -> None:
    archive_bytes = SOURCE.read_bytes()
    if sha(archive_bytes) != EXPECTED_ARCHIVE_SHA256:
        raise SystemExit("Pinned Drive source archive SHA-256 mismatch")
    with zipfile.ZipFile(SOURCE) as zf:
        src_catalogue = json.loads(zf.read("T2/audio/music/catalogue.json"))
        credit_text = zf.read("T2/audio/music/CREDITS.md").decode("utf-8")
        tracks_by_id = {track["id"]: track for track in src_catalogue["tracks"]}
        if set(tracks_by_id) != set(EXPECTED_TRACKS):
            raise SystemExit(f"Unexpected active music tracks: {sorted(tracks_by_id)}")

        runtime_tracks = []
        library_tracks = []
        generated = []
        for number, letter in enumerate("ABCD", start=1):
            source_track = tracks_by_id[letter]
            track_id, expected_sha = EXPECTED_TRACKS[letter]
            source_rel = f"T2/audio/music/{source_track['path']}"
            plain = zf.read(source_rel)
            actual_sha = sha(plain)
            if source_track["track_id"] != track_id or source_track["sha256"] != expected_sha or actual_sha != expected_sha:
                raise SystemExit(f"Track identity/hash mismatch for {letter}")
            if len(plain) != source_track["bytes"]:
                raise SystemExit(f"Track byte length mismatch for {letter}")

            iv = hashlib.sha256(f"{TEMPLATE_ID}|{VERSION}|{number}|T2-M4A".encode()).digest()[:12]
            vault_name = f"{number:02d}.m4a.vault"
            sealed = seal(plain, number, iv)
            if sha(xor_stream(sealed[16:-32], key_for(number), iv)) != actual_sha:
                raise SystemExit(f"Deterministic vault self-check failed for {letter}")
            (DEST / vault_name).parent.mkdir(parents=True, exist_ok=True)
            (DEST / vault_name).write_bytes(sealed)
            generated.append(vault_name)

            resource_path = f"audio/pistes/{number:02d}.m4a"
            source_start = float(source_track.get("source_offset_s", 0.0))
            runtime_tracks.append({
                "numero": number,
                "id": track_id,
                "titre": source_track["title"],
                "artiste": source_track["artist"],
                "page": source_track["source"],
                "source": source_track["source"],
                "source_file": source_track["path"],
                "sha256": actual_sha,
                "octets": len(plain),
                "licence": "CC BY 4.0",
                "licence_affichee": "CC BY 4.0",
                "licence_url": source_track["licence"],
                "credit": f"{source_track['title']} — {source_track['artist']} | {source_track['source']} | CC BY 4.0 : {source_track['licence']} | extrait AAC-LC de 30 s, niveau et fondus tels que fournis dans la source T2.",
                "source_debut_s": source_start,
                "resource_debut_s": 0.0,
                "fade_in_ms": 0,
                "fade_out_ms": 0,
                "duree_s": 30.0,
                "lufs": source_track["lufs_i"],
                "true_peak_dbtp": source_track["dbtp"],
                "content_id": "non vérifié",
                "ai_disclosed": source_track.get("ai_disclosed", False),
            })
            library_tracks.append({
                "numero": number,
                "candidate_id": track_id,
                "resource": resource_path,
                "vault": vault_name,
                "iv_b64": base64.b64encode(iv).decode("ascii"),
                "sha256": actual_sha,
                "derived_sha256": actual_sha,
                "bytes": len(plain),
                "source_sha256": actual_sha,
                "source_debut_s": source_start,
                "resource_debut_s": 0.0,
                "duration_s": 30.0,
                "source_lufs_i": source_track["lufs_i"],
                "source_true_peak_dbtp": source_track["dbtp"],
                "titre": source_track["title"],
                "artiste": source_track["artist"],
                "source": source_track["source"],
                "licence": "CC BY 4.0",
            })

        catalogue = {
            "schema_version": "1.0.0",
            "catalogue_version": src_catalogue["version"],
            "pack_version": VERSION,
            "audio_profile": src_catalogue["audio_profile"],
            "status": src_catalogue["status"],
            "network_required": False,
            "selection": src_catalogue["selection"],
            "approbation": src_catalogue["status"],
            "sources": src_catalogue["sources"],
            "attribution_generale": "Four local FMA tracks; CC BY 4.0. Content ID non vérifié.",
            "pistes": runtime_tracks,
        }
        voices = {
            "schema_version": "1.0.0",
            "voice_mode": "captured_camera_x_voice_enabled",
            "synthetic_voice": False,
            "clips": [{"scene": f"S{i}", "source": "camera_x_capture_audio"} for i in range(1, 5)],
            "mix": {
                "music_open_gain_db": -3.0,
                "music_under_voice_gain_db": -10.0,
                "duck_attack_ms": 120,
                "duck_release_ms": 450,
                "duck_attack_curve": "linear_db",
                "duck_release_curve": "linear_db",
                "voice_gain_db": 0.0,
                "music_fade_out_ms": 550,
                "master_target_lufs": -20.0,
                "master_true_peak_dbtp_max": -2.0,
                "delivery_audio": "AAC-LC stereo 48 kHz",
            },
            "gates": {"exact_music_variant_count": 4, "duration_s": 30.0, "content_id": "non-verifie"},
        }
        library = {
            "template_id": TEMPLATE_ID,
            "version": VERSION,
            "audio_profile": src_catalogue["audio_profile"],
            "catalogue_version": src_catalogue["version"],
            "cipher": "HMAC_SHA256_CTR_V1",
            "note": "Four source-supplied T2 AAC-LC beds sealed as deterministic Android library vaults; no T1 or shared/partner catalogue entries.",
            "rotation": "A-B-C-D-A; commit only after verified successful render",
            "source_audio_policy": "CameraX captured voice is mixed only from each segment's primary source layer; silent captures contribute silence",
            "tracks": library_tracks,
        }
        (DEST / "library.json").write_text(json.dumps(library, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        # Catalogue/profile JSON are staged beside the source-derived contract for package generation.
        staging = ROOT / "build/beauty-t2-music"
        staging.mkdir(parents=True, exist_ok=True)
        (staging / "catalogue.json").write_text(json.dumps(catalogue, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        (staging / "voix.json").write_text(json.dumps(voices, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        (staging / "CREDITS.md").write_text(credit_text, encoding="utf-8")
        summary = {
            "template_id": TEMPLATE_ID,
            "version": VERSION,
            "audio_profile": src_catalogue["audio_profile"],
            "catalogue_version": src_catalogue["version"],
            "active_ids": [tracks_by_id[k]["track_id"] for k in "ABCD"],
            "vaults": [{"path": name, "sha256": sha((DEST / name).read_bytes()), "bytes": (DEST / name).stat().st_size} for name in generated],
            "plaintext_resources": "not packaged in APK assets",
            "verification": "source hashes, bytes and HMAC-CTR self-decryption verified",
        }
        (staging / "BUILD.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(json.dumps(summary, ensure_ascii=False, indent=2))

if __name__ == "__main__":
    main()
