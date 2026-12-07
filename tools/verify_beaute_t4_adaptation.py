#!/usr/bin/env python3
"""Audit the independent Beauté T4 runtime package and its preserved source assets.

This verifies ZIP manifests/contracts and optionally the packaged APK bytes. It does not perform
an Android package load, a device render, or a human audio/listening review.
"""
from __future__ import annotations
import hashlib
import io
import json
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T4-ADAPTE-1.0.0.zip"
SOURCE = ROOT / "vitrine-video-app/src/main/assets/packages/RESTAURATION-T1-1.0.0.zip"
SHARED_LIBRARY = ROOT / "vitrine-video-app/src/main/assets/music/RESTAURATION-T1/1.0.0/library.json"
EXPECTED_PROFILE = "beaute_t4_t1_music_cycle_v1"
EXPECTED_IDS = ["t1_music_239426", "t1_music_464383", "t1_music_406552", "t1_music_178406"]
SPECIALTIES = ["BEAUTE-COIFFEUR-T4", "BEAUTE-COIFFEUSE-T4", "BEAUTE-ESTHETICIENNE-T4"]

def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()

def audit(raw: bytes) -> tuple[str, int]:
    with zipfile.ZipFile(io.BytesIO(raw)) as z:
        names = set(z.namelist())
        if "MANIFEST.json" not in names:
            raise ValueError("MANIFEST.json is missing")
        manifest = json.loads(z.read("MANIFEST.json"))
        if (manifest.get("template_id"), manifest.get("version"), manifest.get("package_id")) != (
            "BEAUTE-T4-ADAPTE", "1.0.0", "BEAUTE-T4-ADAPTE-1.0.0"):
            raise ValueError("wrong Beauty T4 package identity/version")
        if manifest.get("compatible_template_ids") != SPECIALTIES:
            raise ValueError("package does not accept all three Beauty T4 specialties")
        rows = manifest.get("files", [])
        listed = {row.get("path") for row in rows}
        if listed != names - {"MANIFEST.json"}:
            raise ValueError("manifest inventory doesn't match ZIP members")
        for row in rows:
            data = z.read(row["path"])
            if len(data) != row["bytes"] or sha(data) != row["sha256"]:
                raise ValueError(f"package-file integrity mismatch: {row['path']}")
        if any(n.endswith(".vault") or n.startswith("music/") for n in names):
            raise ValueError("Beauty T4 duplicated music vaults/library files in the APK package")

        catalogue = json.loads(z.read("catalogue/catalogue.json"))["entries"]
        if len(catalogue) != 1 or catalogue[0]["template_id"] != "BEAUTE-T4-ADAPTE":
            raise ValueError("catalogue package identity mismatch")
        if catalogue[0].get("audio_profile") != EXPECTED_PROFILE:
            raise ValueError("Beauty T4 doesn't have its independent audio/rotation profile")

        root = "templates/beauty/beaute-t4"
        contract = json.loads(z.read(f"{root}/montage/contrat-candidat.json"))
        if (contract.get("template_id"), contract.get("version"), contract.get("duree_s"), contract.get("fps")) != (
            "BEAUTE-T4-ADAPTE", "1.0.0", 30.0, 30):
            raise ValueError("Beauty T4 universal montage contract identity/cadence/duration mismatch")
        scenes = contract.get("scenes", [])
        if [s.get("id") for s in scenes] != ["S1", "S2", "S3", "S4"]:
            raise ValueError("expected four montage scenes S1-S4")
        if [s.get("titre") for s in scenes] != ["Découvrir", "Présenter", "Détail", "Terminer"]:
            raise ValueError("Beauty scene titles changed")
        if [s.get("capture_s") for s in scenes] != [5.0, 12.0, 7.0, 6.0]:
            raise ValueError("capture durations must stay 5/12/7/6 seconds")
        if [s.get("sortie_s") for s in scenes] != [[0.0,6.0],[6.0,14.0],[14.0,21.0],[21.0,30.0]]:
            raise ValueError("T1-derived 6/8/7/9 output timing changed")
        plans = contract.get("plans", [])
        if len(plans) != 4:
            raise ValueError("expected one continuous source shot per T4 scene")
        for i, (plan, capture, output) in enumerate(zip(plans, [5,12,7,6], [6,8,7,9]), 1):
            out_frames = output * 30
            expected_source = int((out_frames - 1) * (capture / output)) + 1
            if plan.get("scene") != f"S{i}" or plan.get("source_in_f") != 0:
                raise ValueError(f"scene {i} source mapping is not continuous")
            if plan.get("source_out_f_exclusive") != expected_source:
                raise ValueError(f"scene {i} source-frame window doesn't cover its capture at picture-only speed")
        fields = json.loads(z.read(f"{root}/form/questions.json"))["champs"]
        if [x.get("cle") for x in fields] != ["salon","ville","contact","prix"] or [x.get("obligatoire") for x in fields] != [True,True,True,False]:
            raise ValueError("form must have only business/city/contact required and price optional")
        schema = json.loads(z.read(f"{root}/form/schema.json"))
        if schema.get("required") != ["salon","ville","contact"] or set(schema.get("properties",{})) != {"salon","ville","contact","prix"}:
            raise ValueError("form JSON schema mismatches the verified four questions")
        if contract.get("formulaire",{}).get("champs_requis") != ["salon","ville","contact"]:
            raise ValueError("montage required fields don't match Beauty T4 form")
        allowed_fields = {"salon","ville","contact","prix"}
        placeholders=[]
        for layer in contract.get("calques",[]):
            text=layer.get("texte","")
            if text.startswith("{") and text.endswith("}"):
                placeholders.append(text[1:-1])
            elif text:
                raise ValueError(f"unexpected fixed text in Beauty T4 render layer: {text!r}")
        if not placeholders or not set(placeholders) <= allowed_fields:
            raise ValueError(f"render layer contains undeclared fields: {placeholders}")
        voice=json.loads(z.read("audio/voix.json"))
        if voice.get("template_id") != "BEAUTE-T4-ADAPTE" or voice.get("voice_mode") != "merchant_captured_scene_audio_only":
            raise ValueError("T4 audio must use merchant CameraX audio, not narration")
        if voice.get("voice_capture",{}).get("source_speed") != 1.0 or voice.get("voice_capture",{}).get("speech_optional") is not True:
            raise ValueError("capture voice speed/silence policy changed")
        if [c.get("scene") for c in voice.get("clips",[])] != ["S1","S2","S3","S4"]:
            raise ValueError("capture voice scene order changed")
        if contract.get("audio_profile") != EXPECTED_PROFILE:
            raise ValueError("montage audio profile doesn't match T4")
        music=json.loads(z.read("audio/catalogue.json"))
        if music.get("audio_profile") != EXPECTED_PROFILE or [t.get("candidate_id") for t in music.get("pistes",[])] != EXPECTED_IDS:
            raise ValueError("music IDs/order/profile must be Go Down, ALONE, PAUSE, Match Out")
        shared_library=json.loads(SHARED_LIBRARY.read_text())
        shared_tracks=shared_library.get("tracks",[])
        if [t.get("candidate_id") for t in shared_tracks] != EXPECTED_IDS:
            raise ValueError("Beauté T4 track order differs from the single shipped Restauration T1 library")
        for beauty_track, shared_track in zip(music["pistes"], shared_tracks):
            if (beauty_track.get("numero"), beauty_track.get("sha256"), beauty_track.get("octets")) != (
                shared_track.get("numero"), shared_track.get("sha256"), shared_track.get("bytes")):
                raise ValueError(f"Beauté track #{beauty_track.get('numero')} is not byte-identical to its shared T1 source")
        if music.get("selection",{}).get("state_update_policy") != "after_success_only":
            raise ValueError("music rotation may only advance after successful render")
        if "SILENT" in json.dumps(contract, ensure_ascii=False).upper():
            raise ValueError("unexpected silent-audio workaround")
        forbidden = ["plat du jour", "maquis", "restaurant", "commande"]
        runtime_text = "\n".join(z.read(n).decode("utf-8", "ignore") for n in names if n.endswith((".json", ".txt"))).lower()
        if any(word in runtime_text for word in forbidden):
            raise ValueError("restaurant-specific copy remains in the Beauty T4 package")
        return sha(raw), len(raw)

def main() -> int:
    try:
        raw=PACKAGE.read_bytes()
        digest,size=audit(raw)
        if SOURCE.is_file():
            source_sha=sha(SOURCE.read_bytes())
            if source_sha != "ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76":
                raise ValueError("reference Restauration T1 source package changed")
        else:
            raise ValueError("verified Restauration T1 reference package is missing")
        if len(sys.argv)>1:
            apk=Path(sys.argv[1])
            if not apk.is_file() or apk.stat().st_size==0: raise ValueError("APK missing or empty")
            with zipfile.ZipFile(apk) as app:
                members=set(app.namelist())
                embedded=app.read("assets/packages/BEAUTE-T4-ADAPTE-1.0.0.zip")
                if "assets/music/RESTAURATION-T1/1.0.0/library.json" not in members:
                    raise ValueError("APK is missing the one shared Restauration T1 music manifest")
                apk_library=json.loads(app.read("assets/music/RESTAURATION-T1/1.0.0/library.json"))
                if apk_library != json.loads(SHARED_LIBRARY.read_text()):
                    raise ValueError("APK shared T1 music manifest differs from the audited source")
                for number in range(1,5):
                    vault=f"assets/music/RESTAURATION-T1/1.0.0/{number:02d}.mp3.vault"
                    if vault not in members: raise ValueError(f"APK missing shared T1 vault {number}")
                duplicate=[n for n in members if n.startswith("assets/music/BEAUTE-T4-ADAPTE/") and n.endswith(".vault")]
                if duplicate: raise ValueError(f"T4 vaults are duplicated in APK: {duplicate}")
            if embedded!=raw: raise ValueError("Beauté T4 APK asset differs from audited package")
            if audit(embedded)!=(digest,size): raise ValueError("embedded package audit mismatch")
            print(f"APK_BYTES={apk.stat().st_size} APK_SHA256={sha(apk.read_bytes())}")
        print(f"BEAUTE_T4_PACKAGE_BYTES={size} BEAUTE_T4_PACKAGE_SHA256={digest}")
        print("FOUR_SCENES=5/12/7/6 capture -> 6/8/7/9 picture; merchant voice 1x; four shared music tracks; no duplicated vaults")
        print("BEAUTE T4 PACKAGE AUDIT PASSED (static package check only)")
        return 0
    except (OSError, ValueError, KeyError, json.JSONDecodeError, zipfile.BadZipFile) as exc:
        print(f"BEAUTE T4 PACKAGE AUDIT FAILED: {exc}", file=sys.stderr)
        return 1
if __name__ == "__main__": raise SystemExit(main())
