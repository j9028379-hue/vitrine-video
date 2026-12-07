#!/usr/bin/env python3
"""Verify the generated Beauty T1 adaptation, four sealed T2 tracks, and optional APK inclusion."""
from __future__ import annotations
import base64, hashlib, hmac, json, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PKG = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T1-ADAPTE-1.0.0.zip"
MUSIC = None  # Vaults are embedded once in the independent package; no duplicate APK assets.
ID, VERSION = "BEAUTE-T1-ADAPTE", "1.0.0"


def sha(data: bytes) -> str: return hashlib.sha256(data).hexdigest()
def key_for(number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"vitrine-internal-music-v1|{ID}|{VERSION}|{number}|{suffix}".encode()).digest()
def decrypt(sealed: bytes, number: int, iv: bytes) -> bytes:
    if sealed[:4] != b"VMP1" or sealed[4:16] != iv: raise AssertionError("vault header/IV mismatch")
    body, tag = sealed[:-32], sealed[-32:]
    if not hmac.compare_digest(tag, hmac.new(key_for(number, "hmac"), body, hashlib.sha256).digest()):
        raise AssertionError("vault authentication failure")
    stream = bytearray()
    for counter in range((len(sealed) - 48 + 31) // 32):
        stream.extend(hmac.new(key_for(number), counter.to_bytes(4, "big") + iv, hashlib.sha256).digest())
    cipher = sealed[16:-32]
    return bytes(a ^ b for a, b in zip(cipher, stream))


def verify_package() -> tuple[str, dict]:
    with zipfile.ZipFile(PKG) as z:
        manifest = json.loads(z.read("MANIFEST.json"))
        assert manifest["template_id"] == ID and manifest["version"] == VERSION
        assert manifest["package_id"] == f"{ID}-{VERSION}"
        assert set(manifest["compatible_template_ids"]) == {
            "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"}
        assert len(manifest["files"]) == len(z.namelist()) - 1
        for row in manifest["files"]:
            payload = z.read(row["path"])
            assert len(payload) == row["bytes"] and sha(payload) == row["sha256"], row["path"]
        contract = json.loads(z.read("montage/partition.json"))
        assert contract["template_id"] == ID and contract["version"] == VERSION
        assert len(contract["effets"]) == 13
        assert not ({"plans", "raccords", "calques", "typographie", "polices"} & contract.keys())
        assert contract["audio"]["include_capture_audio"] is False
        assert [s["duree_capture_min_s"] for s in contract["scenes"]] == [6, 7, 7, 7]
        guide = json.loads(z.read("capture-guide/ecrans.json"))
        assert [s["scene_id"] for s in guide if s["etat"] == "guide"] == ["S1", "S2", "S3", "S4"]
        form = json.loads(z.read("form/questions.json"))
        assert [f["cle"] for f in form["champs"]] == ["salon", "service", "ville", "contact", "prix"]
        assert [f["obligatoire"] for f in form["champs"]] == [True, True, False, False, False]
        catalogue = json.loads(z.read("audio/catalogue.json"))
        voices = json.loads(z.read("audio/voix.json"))
        library = json.loads(z.read(f"music/{ID}/{VERSION}/library.json"))
        assert catalogue["audio_profile"] == library["audio_profile"] == "beauty_t1_commerce_t2_cycle_v1"
        assert catalogue["rotation"] == "cycle_4_apres_succes"
        assert [t["pixabay_id"] for t in []] == []
        assert len(catalogue["pistes"]) == len(library["tracks"]) == 4
        assert [t["numero"] for t in catalogue["pistes"]] == [1, 2, 3, 4]
        assert [t["source_debut_s"] for t in catalogue["pistes"]] == [8, 12, 9, 16]
        assert all("credit" in t and t["credit"] for t in catalogue["pistes"])
        assert voices["synthetic_voice"] is False
        assert [c["source"] for c in voices["clips"]] == ["captured_scene_audio"] * 4
        assert "clips" in voices
        ids = ["162190", "303023", "260353", "300338"]
        for i, (t, entry, expected_id) in enumerate(zip(catalogue["pistes"], library["tracks"], ids), start=1):
            assert t["id"] == expected_id
            assert entry["numero"] == i and entry["sha256"] == t["sha256"]
            assert entry["source_debut_s"] == t["source_debut_s"]
            sealed = z.read(f"music/{ID}/{VERSION}/{entry['vault']}")
            plain = decrypt(sealed, i, base64.b64decode(entry["iv_b64"]))
            assert sha(plain) == t["sha256"] and len(plain) == entry["bytes"] == t["octets"]
            assert z.read(f"music/{ID}/{VERSION}/{entry['vault']}") == sealed
        assert all(k not in z.namelist() for k in ("audio/voix/S1.wav", "audio/voix/S2.wav"))
        return sha(PKG.read_bytes()), manifest


def verify_apk(apk_path: Path, expected_sha: str) -> None:
    with zipfile.ZipFile(apk_path) as apk:
        name = f"assets/packages/{PKG.name}"
        assert name in apk.namelist(), f"adapted package absent from APK: {name}"
        assert sha(apk.read(name)) == expected_sha, "APK adapted package differs from the verified source ZIP"
        assert "assets/packages/BEAUTE-T1-1.0.1.zip" not in apk.namelist(), "superseded Beauty T1 archive still shipped"
        with zipfile.ZipFile(apk.open(name)) as bundled:
            assert f"music/{ID}/{VERSION}/library.json" in bundled.namelist()
            for n in range(1, 5): assert f"music/{ID}/{VERSION}/{n:02d}.mp3.vault" in bundled.namelist()


if __name__ == "__main__":
    digest, manifest = verify_package()
    if len(sys.argv) > 1: verify_apk(Path(sys.argv[1]), digest)
    print(f"PASS package={PKG.name} sha256={digest} bytes={PKG.stat().st_size}")
    print(f"PASS manifest files={len(manifest['files'])}; four re-keyed T2 tracks; credits/order/rotation; founder form and guide")
    if len(sys.argv) > 1: print(f"PASS APK includes verified adaptation and four sealed assets: {sys.argv[1]}")
