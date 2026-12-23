#!/usr/bin/env python3
"""Verify the standalone Beauté T2 adaptation and its independent sealed T3 music pool.

No audio is written in cleartext; vaults are authenticated, decrypted, hashed, and checked in memory.
Optionally pass an APK to audit that both versioned assets are embedded in the Release package.
"""
from __future__ import annotations

import base64
import hashlib
import hmac
import io
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TEMPLATE_ID = "BEAUTE-T2"
VERSION = "3.0.0"
PROFILE = "beaute_T2_t3_afrobeat_v1_0_0"
PACKAGE_REL = f"packages/{TEMPLATE_ID}-{VERSION}.zip"
MUSIC_REL = f"music/{TEMPLATE_ID}/{VERSION}"
TRACK_IDS = ["t3_music_481806", "t3_music_360659", "t3_music_485507", "t3_music_245452"]
SPECIALTY_IDS = ["BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUSE-T2", "BEAUTE-ESTHETICIENNE-T2"]
KDF_LABEL = "vitrine-internal-music-v1"
PROTECTED_EIGHT = {
    "COMMERCE-T1-2.0.0.zip": "e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24",
    "COMMERCE-T2-1.0.0.zip": "2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e",
    "COMMERCE-T3-1.0.0.zip": "ac0d97567d84e9318cd06220082482a799bfd5f746c8fc8a5e89d267127873d2",
    "COMMERCE-T4-1.0.0.zip": "e316027b7199518c2c32f860065e85d7c409c22ba8f00fd7d3fb480e2b92dfb5",
    "RESTAURATION-T1-1.0.0.zip": "7163db613f941df2e8dffa614b4fc2ea45d78f3a6250f4e75d735178eb4e9437",
    "RESTAURATION-T2-1.0.0.zip": "87a9a15db17eca32252ed367f387fd550e7950fab6488f8f442401b15f1ec953",
    "RESTAURATION-T3-1.0.0.zip": "6a886216d33642dd38e98fce228d3b036ccb544c08de3e4c4782afc11b29e471",
    "RESTAURATION-T5-1.0.0.zip": "6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a",
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def decrypt_vault(sealed: bytes, number: int, iv: bytes) -> bytes:
    if len(sealed) < 48 or sealed[:4] != b"VMP1" or sealed[4:16] != iv or len(iv) != 12:
        raise ValueError(f"vault #{number}: invalid VMP1 header or IV")
    prefix = f"{KDF_LABEL}|{TEMPLATE_ID}|{VERSION}|{number}|"
    mac_key = hashlib.sha256((prefix + "hmac").encode()).digest()
    if not hmac.compare_digest(hmac.new(mac_key, sealed[:-32], hashlib.sha256).digest(), sealed[-32:]):
        raise ValueError(f"vault #{number}: HMAC authentication failed")
    key = hashlib.sha256(prefix.encode()).digest()
    cipher = sealed[16:-32]
    clear = bytearray(len(cipher))
    for offset in range(0, len(cipher), 32):
        stream = hmac.new(key, (offset // 32).to_bytes(4, "big") + iv, hashlib.sha256).digest()
        for i, value in enumerate(cipher[offset:offset + 32]):
            clear[offset + i] = value ^ stream[i]
    return bytes(clear)


def audit_package(raw: bytes) -> dict[str, object]:
    with zipfile.ZipFile(io.BytesIO(raw)) as z:
        names = set(z.namelist())
        manifest = json.loads(z.read("MANIFEST.json"))
        if (manifest.get("template_id"), manifest.get("version")) != (TEMPLATE_ID, VERSION):
            raise ValueError("runtime package identity/version mismatch")
        if manifest.get("compatible_template_ids") != SPECIALTY_IDS:
            raise ValueError("runtime package specialty aliases mismatch")
        rows = manifest.get("files", [])
        if {row["path"] for row in rows} != names - {"MANIFEST.json"}:
            raise ValueError("package manifest inventory differs from ZIP members")
        for row in rows:
            content = z.read(row["path"])
            if len(content) != row["bytes"] or sha(content) != row["sha256"]:
                raise ValueError(f"package manifest checksum mismatch: {row['path']}")

        catalogue = json.loads(z.read("catalogue/catalogue.json"))["entries"]
        if len(catalogue) != 1 or (catalogue[0].get("template_id"), catalogue[0].get("version")) != (TEMPLATE_ID, VERSION):
            raise ValueError("catalogue must contain exactly the independent Beauté T2 identity")
        if catalogue[0].get("audio_profile") != PROFILE:
            raise ValueError("catalogue is not routed through the isolated Beauté profile")
        if "plan_multicouche" in catalogue[0]:
            raise ValueError("T3-based copy must use its universal montage contract, not the legacy layered-plan adapter")

        form = json.loads(z.read("templates/beauty/beaute-t2/form/questions.json"))
        fields = form.get("champs", [])
        if [x.get("cle") for x in fields] != ["salon", "ville", "contact", "prix"]:
            raise ValueError("Beauté form must contain the four requested questions in order")
        if [x.get("obligatoire") for x in fields] != [True, True, True, True]:
            raise ValueError("every displayed question must be required")
        schema = json.loads(z.read("templates/beauty/beaute-t2/form/schema.json"))
        if schema.get("required") != ["salon", "ville", "contact", "prix"] or set(schema.get("properties", {})) != {"salon", "ville", "contact", "prix"}:
            raise ValueError("form schema doesn't match the four-answer contract")
        job = json.loads(z.read("templates/beauty/beaute-t2/schemas/render-job.json"))
        response = job["properties"]["merchant_payload"]
        if response.get("required") != ["salon", "ville", "contact", "prix"] or set(response.get("properties", {})) != {"salon", "ville", "contact", "prix"} or response.get("additionalProperties") is not False:
            raise ValueError("render-job response payload doesn't match form schema")

        plan = json.loads(z.read("templates/beauty/beaute-t2/montage/contrat-candidat.json"))
        if (plan.get("template_id"), plan.get("version"), len(plan.get("scenes", []))) != (TEMPLATE_ID, VERSION, 4):
            raise ValueError("layered montage contract identity or four-scene count mismatch")
        if [x.get("id") for x in plan["scenes"]] != ["S1", "S2", "S3", "S4"]:
            raise ValueError("four scenes aren't bound to the expected scene IDs")
        if plan.get("audio_profile") != PROFILE or plan.get("audio", {}).get("audio_profile") != PROFILE:
            raise ValueError("universal plan doesn't use the independent Beauté profile")
        form_contract = plan.get("formulaire", {})
        if form_contract.get("champs_requis") != ["salon", "ville", "contact", "prix"] or form_contract.get("champs_optionnels") != []:
            raise ValueError("montage contract does not preserve the four-required-answer contract")
        if plan.get("audio", {}).get("rotation") != {"1": "2", "2": "3", "3": "4", "4": "1"}:
            raise ValueError("four-track strict rotation declaration mismatch")
        if plan.get("audio", {}).get("voix_off_ajoutee") is not False:
            raise ValueError("unexpected synthesized/narrated voice")
        layer_texts = [layer.get("texte", "") for layer in plan.get("calques", []) if layer.get("texte", "")]
        placeholder_values = [text[1:-1] for text in layer_texts if text.startswith("{") and text.endswith("}")]
        placeholders = set(placeholder_values)
        if not layer_texts or len(placeholder_values) != len(layer_texts) or not placeholders <= {"salon", "ville", "contact", "prix"}:
            raise ValueError(f"visible text layers must be only declared merchant response placeholders: {layer_texts}")
        if plan.get("text_motion_source", {}).get("allowed_merchant_fields") != ["salon", "ville", "contact", "prix"]:
            raise ValueError("text-motion contract permits undeclared commercial fields")
        if plan.get("text_motion_source", {}).get("allowed_fixed_texts") != []:
            raise ValueError("legacy fixed restaurant copy remains enabled")
        guide = json.loads(z.read("templates/beauty/beaute-t2/capture-guide/ecrans.json"))
        if len(guide.get("ecrans", [])) != 12:
            raise ValueError("capture guide no longer preserves the twelve native guide/record/review states")
        instructions = [x.get("consigne", "") for x in guide["ecrans"] if x.get("etat") == "B"]
        if len(instructions) != 4 or any(not text for text in instructions):
            raise ValueError("one or more adapted Beauté capture instructions are missing")
        provenance = json.loads(z.read("provenance/adaptation.json"))
        if provenance.get("adapted_from_template") != "RESTAURATION-T3@1.0.0":
            raise ValueError("source provenance missing or unexpected")
        return {"package_sha256": sha(raw), "package_bytes": len(raw), "package_files": len(rows), "scene_count": len(plan["scenes"]), "placeholders": sorted(placeholders)}


def audit_library(library: dict[str, object], vault_reader) -> int:
    if (library.get("template_id"), library.get("version"), library.get("audio_profile")) != (TEMPLATE_ID, VERSION, PROFILE):
        raise ValueError("music library identity/profile isn't independent")
    tracks = library.get("tracks", [])
    if [x.get("candidate_id") for x in tracks] != TRACK_IDS or [x.get("numero") for x in tracks] != [1, 2, 3, 4]:
        raise ValueError("music library doesn't contain the four T3 source tracks in strict order")
    total = 0
    for n, track in enumerate(tracks, 1):
        clear = decrypt_vault(vault_reader(track["vault"]), n, base64.b64decode(track["iv_b64"], validate=True))
        if len(clear) != track["bytes"] or sha(clear) != track["sha256"] or track.get("source_sha256") != track["sha256"]:
            raise ValueError(f"music payload checksum/size mismatch for track {n}")
        if not clear.startswith(b"ID3"):
            raise ValueError(f"track {n} isn't the expected unchanged MP3 source")
        total += len(clear)
    return total


def audit_protected_eight() -> dict[str, str]:
    directory = ROOT / "vitrine-video-app/src/main/assets/packages"
    actuals: dict[str, str] = {}
    for name, expected in PROTECTED_EIGHT.items():
        path = directory / name
        if not path.is_file():
            raise ValueError(f"protected package missing: {name}")
        actual = sha(path.read_bytes())
        if actual != expected:
            raise ValueError(f"protected package changed: {name} expected={expected} actual={actual}")
        actuals[name] = actual
    # The repository's existing baseline includes one additional protected package (Beauté T1).
    # Keep that broader shared guard in addition to this task's explicitly scoped eight.
    import subprocess
    subprocess.run([sys.executable, str(ROOT / "tools/verify_protected_package_hashes.py")], check=True)
    return actuals


def main() -> None:
    apk_path = Path(sys.argv[1]) if len(sys.argv) > 1 else None
    package_path = ROOT / "vitrine-video-app/src/main/assets" / PACKAGE_REL
    music_dir = ROOT / "vitrine-video-app/src/main/assets" / MUSIC_REL
    if not package_path.is_file() or not music_dir.is_dir():
        raise SystemExit("Beauté T2 3.0.0 package/music assets missing; run the adaptation builder first")
    legacy_package = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T2-2.0.4-rc.1.zip"
    legacy_music = ROOT / "vitrine-video-app/src/main/assets/music/BEAUTE-T2/2.0.4-rc.1"
    if legacy_package.exists() or legacy_music.exists():
        raise ValueError("obsolete Beauté T2 package/music assets remain available as an accidental fallback")
    package_report = audit_package(package_path.read_bytes())
    library = json.loads((music_dir / "library.json").read_text(encoding="utf-8"))
    decrypted = audit_library(library, lambda name: (music_dir / name).read_bytes())
    protected_hashes = audit_protected_eight()
    if apk_path is not None:
        with zipfile.ZipFile(apk_path) as apk:
            names = set(apk.namelist())
            prefix = "assets/"
            if prefix + PACKAGE_REL not in names or prefix + MUSIC_REL + "/library.json" not in names:
                raise ValueError("Release APK is missing Beauté T2 3.0.0 package or music library")
            embedded_lib = json.loads(apk.read(prefix + MUSIC_REL + "/library.json"))
            decrypted += audit_library(embedded_lib, lambda name: apk.read(prefix + MUSIC_REL + "/" + name))
            package_report = audit_package(apk.read(prefix + PACKAGE_REL))
            dex = b"".join(apk.read(n) for n in names if n.startswith("classes") and n.endswith(".dex"))
            if not dex or TEMPLATE_ID.encode() not in dex or SPECIALTY_IDS[0].encode() not in dex:
                raise ValueError("Release APK DEX lacks the active Beauté T2 routing identity")
    print("BEAUTE-T2 T3-BASED ADAPTATION: PASS")
    print("protected_eight_hashes=unchanged from task baseline (per-package SHA-256 follows)")
    for name, digest in protected_hashes.items():
        print(f"protected_sha256[{name}]={digest}")
    print("repository_baseline_packages=9 (8 task packages + broader Beauté T1 guard)")
    print(f"package={package_report}")
    print(f"verified_decrypted_music_bytes={decrypted}")
    if apk_path:
        print(f"apk={apk_path.name} apk_sha256={sha(apk_path.read_bytes())}")


if __name__ == "__main__":
    main()
