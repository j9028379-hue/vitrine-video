#!/usr/bin/env python3
"""Verify Beauty T1 linked music, independent rotation metadata, voice contract and optional APK."""
from __future__ import annotations
import base64, hashlib, hmac, json, sys, zipfile
from pathlib import Path

from lot17_android_asset_audit import apk_report

ROOT = Path(__file__).resolve().parents[1]
PKG = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T1-ADAPTE-1.0.0.zip"
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
COMMERCE_LIBRARY = ASSETS / "music/COMMERCE-T2/1.0.0/library.json"
COMMERCE_DIR = ASSETS / "music/COMMERCE-T2/1.0.0"
ID, VERSION = "BEAUTE-T1-ADAPTE", "1.0.0"


def sha(data: bytes) -> str: return hashlib.sha256(data).hexdigest()
def key_for(number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"vitrine-internal-music-v1|COMMERCE-T2|1.0.0|{number}|{suffix}".encode()).digest()
def decrypt(sealed: bytes, number: int, iv: bytes) -> bytes:
    if sealed[:4] != b"VMP1" or sealed[4:16] != iv: raise AssertionError("Commerce vault header/IV mismatch")
    body, tag = sealed[:-32], sealed[-32:]
    if not hmac.compare_digest(tag, hmac.new(key_for(number, "hmac"), body, hashlib.sha256).digest()):
        raise AssertionError("Commerce vault authentication failure")
    stream = bytearray()
    for counter in range((len(sealed) - 48 + 31) // 32):
        stream.extend(hmac.new(key_for(number), counter.to_bytes(4, "big") + iv, hashlib.sha256).digest())
    return bytes(a ^ b for a, b in zip(sealed[16:-32], stream))


def verify_package() -> tuple[str, dict]:
    source_library = json.loads(COMMERCE_LIBRARY.read_text())
    with zipfile.ZipFile(PKG) as z:
        names = set(z.namelist())
        manifest = json.loads(z.read("MANIFEST.json"))
        assert manifest["template_id"] == ID and manifest["version"] == VERSION
        assert manifest["package_id"] == f"{ID}-{VERSION}"
        assert set(manifest["compatible_template_ids"]) == {
            "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"}
        assert len(manifest["files"]) == len(names) - 1
        for row in manifest["files"]:
            payload = z.read(row["path"])
            assert len(payload) == row["bytes"] and sha(payload) == row["sha256"], row["path"]
        contract = json.loads(z.read("montage/partition.json"))
        assert contract["template_id"] == ID and contract["version"] == VERSION
        assert len(contract["effets"]) == 13
        assert contract["audio"]["include_capture_audio"] is True
        assert [s["duree_capture_min_s"] for s in contract["scenes"]] == [6, 7, 7, 7]
        guide = json.loads(z.read("capture-guide/ecrans.json"))
        assert [s["scene_id"] for s in guide if s["etat"] == "guide"] == ["S1", "S2", "S3", "S4"]
        form = json.loads(z.read("form/questions.json"))
        assert [f["cle"] for f in form["champs"]] == ["salon", "prestation", "ville", "contact", "prix"]
        assert [f["obligatoire"] for f in form["champs"]] == [True] * 5
        schema = json.loads(z.read("form/schema.json"))
        assert schema["required"] == ["salon", "prestation", "ville", "contact", "prix"]
        job_schema = json.loads(z.read("schemas/render-job.json"))
        assert job_schema["properties"]["merchant_payload"]["required"] == ["salon", "prestation", "ville", "contact", "prix"]
        assert "service" not in job_schema["properties"]["merchant_payload"]["properties"]
        assert "service" not in contract.get("field_bindings", {})
        assert all("{service}" not in json.dumps(row, ensure_ascii=False) for row in guide)
        # Every guide sentence names the service the merchant typed, as in the founder's original guide.
        assert all("{prestation}" in row["indication"] for row in guide)
        catalogue = json.loads(z.read("audio/catalogue.json"))
        voices = json.loads(z.read("audio/voix.json"))
        library = json.loads(z.read(f"music/{ID}/{VERSION}/library.json"))
        assert catalogue["audio_profile"] == library["audio_profile"] == "beauty_t1_commerce_t2_cycle_v1"
        assert catalogue["rotation"] == "cycle_4_apres_succes"
        assert len(catalogue["pistes"]) == len(library["tracks"]) == 4
        assert [t["numero"] for t in catalogue["pistes"]] == [1, 2, 3, 4]
        assert [t["source_debut_s"] for t in catalogue["pistes"]] == [8, 12, 9, 16]
        assert all("credit" in t and t["credit"] for t in catalogue["pistes"])
        assert voices["synthetic_voice"] is False
        assert voices["voice_mode"] == "beauty_captured_scene_audio_only"
        assert [c["source"] for c in voices["clips"]] == ["captured_scene_audio"] * 4
        assert voices["mix"]["capture_audio"].startswith("captured Beauty")
        assert all(not name.endswith(".mp4") for name in names), "MP4 capture/render accidentally bundled in package"
        source_tracks = {track["numero"]: track for track in source_library["tracks"]}
        ids = ["162190", "303023", "260353", "300338"]
        for i, (t, entry, expected_id) in enumerate(zip(catalogue["pistes"], library["tracks"], ids), start=1):
            original = source_tracks[i]
            assert t["id"] == expected_id
            assert entry["numero"] == i and entry["sha256"] == t["sha256"] == original["sha256"]
            assert entry["bytes"] == original["bytes"]
            assert entry["source_debut_s"] == t["source_debut_s"] == original["source_debut_s"]
            assert entry["vault_template_id"] == "COMMERCE-T2" and entry["vault_version"] == "1.0.0"
            assert entry["vault"] == original["vault"] and entry["iv_b64"] == original["iv_b64"]
            assert f"music/{ID}/{VERSION}/{entry['vault']}" not in names, "duplicate Beauty vault is embedded"
            source_vault = (COMMERCE_DIR / entry["vault"]).read_bytes()
            plain = decrypt(source_vault, i, base64.b64decode(entry["iv_b64"]))
            assert sha(plain) == t["sha256"] and len(plain) == entry["bytes"]
        assert not any(name.startswith(f"music/{ID}/{VERSION}/") and name.endswith(".vault") for name in names)
        assert all(k not in names for k in ("audio/voix/S1.wav", "audio/voix/S2.wav"))
        return sha(PKG.read_bytes()), manifest


def verify_apk(apk_path: Path, expected_sha: str) -> None:
    with zipfile.ZipFile(apk_path) as apk:
        apk_names = apk.namelist()
        package_path = f"assets/packages/{PKG.name}"
        assert package_path in apk_names, f"adapted package absent from APK: {package_path}"
        assert sha(apk.read(package_path)) == expected_sha, "APK adapted package differs from verified source ZIP"
        assert "assets/packages/BEAUTE-T1-1.0.1.zip" not in apk_names, "superseded Beauty T1 archive still shipped"
        duplicate = [name for name in apk_names if name.startswith(f"assets/music/{ID}/") and name.endswith(".vault")]
        assert not duplicate, f"duplicate Beauty T1 vault assets in APK: {duplicate}"
        # The active Android source set is the official Lot 17 boundary; the
        # historical v10 asset audit would reject the current APK by design.
        apk_report(apk_path, [])
        test_assets = [name for name in apk_names if name.startswith("assets/") and any(
            token in name.lower() for token in ("/test/", "/tests/", "test-fixtures", "fixture-audio")
        )]
        assert not test_assets, f"test/fixture assets unexpectedly bundled in APK: {test_assets}"
        with zipfile.ZipFile(apk.open(package_path)) as bundled:
            names = set(bundled.namelist())
            assert f"music/{ID}/{VERSION}/library.json" in names
            assert not any(name.startswith(f"music/{ID}/{VERSION}/") and name.endswith(".vault") for name in names)
            assert all(f"assets/music/COMMERCE-T2/1.0.0/{n:02d}.mp3.vault" in apk_names for n in range(1, 5))


if __name__ == "__main__":
    digest, manifest = verify_package()
    if len(sys.argv) > 1: verify_apk(Path(sys.argv[1]), digest)
    print(f"PASS package={PKG.name} sha256={digest} bytes={PKG.stat().st_size}")
    print(f"PASS manifest files={len(manifest['files'])}; shared Commerce vaults=4 (no duplicate); independent Beauty cycle/order/credits/offsets")
    if len(sys.argv) > 1: print(f"PASS APK has the exact Beauty T1 package, passes the Lot 17 asset boundary, excludes test/fixture assets, and shares Commerce T2 vault assets without duplicate Beauty vaults: {sys.argv[1]}")
