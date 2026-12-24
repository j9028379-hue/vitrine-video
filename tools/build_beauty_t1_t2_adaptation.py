#!/usr/bin/env python3
"""Build the independent Beauty T1 adaptation using Commerce T2's declared visual/audio source.

The founder package inputs are read-only. This emits a new versioned Beauty package and
its own music rotation profile referencing Commerce T2's already-sealed tracks; audio bytes are not duplicated.
"""
from __future__ import annotations
import subprocess
import sys
import base64, hashlib, json, zipfile
from pathlib import Path
from approved_packages import refuse_overwrite

ROOT = Path(__file__).resolve().parents[1]
PACKAGES = ROOT / "vitrine-video-app/src/main/assets/packages"
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
BEAUTY_SOURCE = ROOT / "test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip"
COMMERCE_SOURCE = PACKAGES / "COMMERCE-T2-1.0.0.zip"
OUT_ID, OUT_VERSION, PROFILE = "BEAUTE-T1-ADAPTE", "1.0.0", "beauty_t1_commerce_t2_cycle_v1"
DEST = PACKAGES / f"{OUT_ID}-{OUT_VERSION}.zip"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def jread(z: zipfile.ZipFile, name: str):
    return json.loads(z.read(name))



def main() -> None:
    refuse_overwrite(DEST)
    if DEST.exists():
        DEST.unlink()
    with zipfile.ZipFile(BEAUTY_SOURCE) as beauty, zipfile.ZipFile(COMMERCE_SOURCE) as commerce:
        base_manifest = jread(beauty, "MANIFEST.json")
        contract = jread(beauty, "montage/partition.json")
        screens = jread(beauty, "capture-guide/ecrans.json")
        commerce_plan = jread(commerce, "reverse-engineering/effets.json")
        source_library = json.loads((ASSETS / "music/COMMERCE-T2/1.0.0/library.json").read_text())
        commerce_catalogue = jread(commerce, "audio/catalogue.json")
        commerce_voice = jread(commerce, "audio/voix.json")

        # Re-time only scene boundaries to Beauty's fixed 6/7/7/7 second capture guide.
        # The 900-frame output and all T2 effect intervals are retained, with S3/S4 shifted
        # together by 30 frames so source and render durations remain coherent.
        starts = [0, 180, 420, 630]
        ends = [180, 420, 630, 900]
        scenes = []
        for i, src in enumerate(commerce_plan["scenes"]):
            capture_frames = [180, 210, 210, 210][i]
            scene = dict(src)
            scene["id"] = f"S{i+1}"
            scene["images_sortie"] = [starts[i], ends[i]]
            scene["images_source"] = [0, capture_frames]
            scene["vitesse_source_par_sortie"] = capture_frames / (ends[i] - starts[i])
            scene["duree_capture_min_s"] = [6, 7, 7, 7][i]
            scene["prise"] = f"capture_validee_S{i+1}"
            scene["fonction"] = ["Avant la prestation", "Le geste", "Le détail", "Le résultat beauté"][i]
            scene["donnees_ecran"] = []
            scenes.append(scene)
        effect_data = dict(commerce_plan)
        effect_data.update(template_id=OUT_ID, version=OUT_VERSION,
                           statut="Adaptation Beauté indépendante du contrat visuel Commerce T2")
        effect_data["scenes"] = scenes
        effect_data["effets"] = [dict(effect) for effect in commerce_plan["effets"]]

        contract.update({"id": "beauty_t1_commerce_t2_adaptation_v1", "template_id": OUT_ID,
                         "version": OUT_VERSION, "etat": "Adaptation indépendante de Commerce T2; guide Beauté fondateur conservé",
                         "audio_profile": PROFILE, "format_propose": effect_data["format_propose"],
                         "scenes": scenes, "effets": effect_data["effets"], "cadrage": effect_data["cadrage"]})
        # Beauty T1 is the four-question V1.7 contract. The selected specialty is
        # parcours context, never a fifth merchant answer.
        contract["formulaire"]["champs_requis"] = ["salon", "ville", "contact"]
        contract["audio"] = {"include_capture_audio": True,
                              "note": "Voix réellement enregistrée pendant les scènes Beauté, alignée au montage et mixée avec la musique; aucune narration de démonstration Commerce T2."}
        for legacy_key in ("plans", "raccords", "calques", "typographie", "polices", "font_hashes",
                           "text_motion_source", "decorations", "metadata_source_plan", "source_sha256"):
            contract.pop(legacy_key, None)
        contract["field_bindings"] = {key: [key] for key in ("salon", "ville", "contact", "prix")}

        # Reference script is consumed as declarative text, not executed by Android.
        # It only binds the four target answers; absent optional values remove their block.
        script = '''"""Déclaration texte Beauté, parser Android; voix issue des prises CameraX."""
from pathlib import Path
import numpy as np
warm=(240,222,186);cream=(251,245,230);sage=(209,192,157)
def text(x,y,txt,size=35,face='Sans',color=cream,maxw=624): pass
# Only the four target answers are available. Empty optional values produce no text block.
if j==0:
 text(46,858,ans['salon'],35,'Sans',warm)
elif j==1:
 if phase==0:
  text(42,1010,ans['prix'],42,'Sans',warm)
 else:text(42,1010,ans['prix'],42,'Sans',warm)
elif j==3:
 if phase==0:text(46,884,ans['salon'],49,'Serif');text(47,959,ans['ville'],31,'Sans',warm)
 else:text(46,881,ans['contact'],48,'Serif')
a,b=([(8,177)] if j==0 else ([(187,291),(294,408)] if j==1 else [(643,750),(755,878)]))[phase]
visibility=np.clip(min((i-a)/8,(b-i)/8),0,1)
img=np.uint8(img*(1-.36*visibility*np.exp(-((yy-.745)/.15)**2)[:,:,None]))
'''

        form = jread(beauty, "form/questions.json")
        form["titre"] = "Informations de ton salon et de ton activité"
        form["champs"] = [field for field in form["champs"] if field.get("cle") != "service"]
        for field in form["champs"]:
            if field.get("cle") in {"ville", "contact"}:
                field["obligatoire"] = True
        # The effective schema/job schema below are rewritten from this exact four-field contract.
        def scrub_legacy_placeholders(value):
            if isinstance(value, str):
                return value.replace("{service}", "{prestation}")
            if isinstance(value, list):
                return [scrub_legacy_placeholders(item) for item in value]
            if isinstance(value, dict):
                return {key: scrub_legacy_placeholders(item) for key, item in value.items()}
            return value
        screens = scrub_legacy_placeholders(screens)
        catalogue_root = {"schema_version": "1.0.0", "entries": [{
            "template_id": OUT_ID, "version": OUT_VERSION, "secteur": "Beauté",
            "titre": "Ma vidéo beauté — adaptation T2", "statut": "adaptation indépendante",
            "duree_s": 30.0, "format": "9:16", "contrat": "montage/partition.json",
            "audio_profile": PROFILE, "formulaire": "form/questions.json",
            "cartes": "capture-guide/ecrans.json", "schema_job": "schemas/render-job.json",
            "validation": "approvals/validation.json"}]}

        # Beauty owns its own profile/rotation state but references the exact sealed Commerce
        # T2 vaults already shipped in the app. No second ciphertext or MP3 is emitted.
        metadata = {p["numero"]: p for p in commerce_catalogue["pistes"]}
        library_tracks, tracks = [], []
        for entry in source_library["tracks"]:
            n = entry["numero"]
            source_track = metadata[n]
            library_tracks.append({"numero": n, "resource": f"audio/pistes/{n:02d}.mp3",
                "vault": entry["vault"], "vault_template_id": "COMMERCE-T2", "vault_version": "1.0.0",
                "iv_b64": entry["iv_b64"], "sha256": entry["sha256"],
                "bytes": entry["bytes"], "source_debut_s": entry["source_debut_s"],
                "resource_debut_s": 0.0})
            tracks.append({"numero": n, "id": str(source_track.get("pixabay_id", n)),
                "titre": source_track["titre"], "artiste": source_track.get("artiste", ""),
                "page": source_track.get("page", ""), "source": source_track.get("page", ""),
                "source_mp3": source_track.get("source_mp3", ""), "sha256": entry["sha256"],
                "octets": entry["bytes"], "licence": "Pixabay Content License",
                "licence_affichee": source_track.get("licence_affichee", "Free for use under the Pixabay Content License"),
                "licence_url": source_track.get("page", "https://pixabay.com/service/license-summary/"),
                "credit": f"{source_track['titre']} — {source_track.get('artiste','')} | {source_track.get('page','')} | {source_track.get('licence_affichee','Pixabay Content License')} | source approved in COMMERCE-T2-1.0.0; Content ID not independently verified.",
                "source_debut_s": entry["source_debut_s"], "resource_debut_s": 0.0,
                "fade_in_ms": 0, "fade_out_ms": 0})
        library = {"template_id": OUT_ID, "version": OUT_VERSION, "audio_profile": PROFILE,
                   "cipher": "HMAC_SHA256_CTR_V1", "note": "Independent Beauty T1 rotation profile; reuses the original Commerce T2 sealed vaults without copying or re-keying.",
                   "tracks": library_tracks}

        audio_catalogue = {"schema_version": "1.0.0", "pack_version": OUT_VERSION,
            "audio_profile": PROFILE, "rotation": "cycle_4_apres_succes",
            "approbation": "Quatre pistes reprises de la sélection approuvée Commerce T2; crédits conservés. Mix technique dérivé; écoute créative Beauté par le fondateur encore requise. Content ID non vérifié.",
            "pistes": tracks,
            "mix": {"music_open_gain_db": -3.0, "music_under_voice_gain_db": -10.0,
                    "duck_depth_db": -7.0, "duck_attack_ms": 120, "duck_release_ms": 450,
                    "duck_attack_curve": "linear_db", "duck_release_curve": "linear_db",
                    "voice_gain_db": 0.0, "master_target_lufs": -16.0,
                    "master_true_peak_dbtp_max": -2.0, "delivery_audio": "stereo 48 kHz",
                    "capture_audio": "captured Beauty scene audio retained; no synthetic or reused voiceover"}}
        voices = {"schema_version": "1.0.0", "voice_mode": "beauty_captured_scene_audio_only",
            "synthetic_voice": False,
            "clips": [{"scene": f"S{i}", "source": "captured_scene_audio"} for i in range(1, 5)],
            "mix": audio_catalogue["mix"], "gates": {"exact_music_variant_count": 4,
                    "duration_s": 30.0, "creative_mix_approval": "founder listening pending"}}
        validation = {"template_id": OUT_ID, "version": OUT_VERSION,
                      "decision": "independent Beauty T1 adaptation; track choices linked from Commerce T2",
                      "music_ids": [t["id"] for t in tracks],
                      "audio_note": "Beauty camera voice retained; no T2 demo narration included; physical founder review required."}

        # Keep only runtime visual guidance, capture assets, form/schema, fonts and approvals;
        # remove the old Beauty T1 music library and unrelated founder engineering material.
        keep_prefixes = ("capture-guide/", "assets/fonts/", "assets/images/", "schemas/")
        keep_files = {"approvals/validation.json", "form/questions.json",
                      "form/schema.json", "montage/partition.json", "catalogue/catalogue.json",
                      "audio/catalogue.json", "audio/voix.json"}
        files: dict[str, bytes] = {}
        for name in beauty.namelist():
            if name == "MANIFEST.json" or name.endswith("/"):
                continue
            if name in keep_files or name.startswith(keep_prefixes):
                files[name] = beauty.read(name)
        template_schema = {"type": "object", "required": ["id", "template_id", "version", "schema_version",
            "format_propose", "scenes", "effets", "cadrage", "audio_profile"],
            "properties": {"template_id": {"const": OUT_ID}, "version": {"const": OUT_VERSION}}}
        form_schema = {
            "type": "object", "additionalProperties": False,
            "required": ["salon", "ville", "contact"],
            "properties": {key: {"type": "string"} for key in ("salon", "ville", "contact", "prix")}
        }
        job_schema = json.loads(files["schemas/render-job.json"])
        job_schema["properties"]["template_id"]["const"] = OUT_ID
        job_schema["properties"]["template_version"]["const"] = OUT_VERSION
        payload = job_schema["properties"].get("merchant_payload", {})
        payload["required"] = ["salon", "ville", "contact"]
        payload["properties"] = {key: {"type": "string"} for key in ("salon", "ville", "contact", "prix")}
        payload["additionalProperties"] = False
        job_schema["properties"]["merchant_payload"] = payload
        files.update({"capture-guide/ecrans.json": json.dumps(screens, ensure_ascii=False, indent=2).encode()+b"\n",
                      "montage/partition.json": json.dumps(contract, ensure_ascii=False, indent=2).encode()+b"\n",
                      "catalogue/catalogue.json": json.dumps(catalogue_root, ensure_ascii=False, indent=2).encode()+b"\n",
                      "form/questions.json": json.dumps(form, ensure_ascii=False, indent=2).encode()+b"\n",
                      "form/schema.json": json.dumps(form_schema, ensure_ascii=False, indent=2).encode()+b"\n",
                      "audio/catalogue.json": json.dumps(audio_catalogue, ensure_ascii=False, indent=2).encode()+b"\n",
                      "audio/voix.json": json.dumps(voices, ensure_ascii=False, indent=2).encode()+b"\n",
                      "approvals/validation.json": json.dumps(validation, ensure_ascii=False, indent=2).encode()+b"\n",
                      "schemas/render-job.json": json.dumps(job_schema, ensure_ascii=False, indent=2).encode()+b"\n",
                      "schemas/template.json": json.dumps(template_schema, ensure_ascii=False, indent=2).encode()+b"\n",
                      "render/film.py": script.encode(),
                      "README-INTEGRATION.txt": ("Beauty T1 is a versioned independent adaptation of the Commerce T2 visual contract. "
                          "It keeps the founder's four-question Beauty form and four-scene capture guide, does not carry the Commerce demo narration, "
                          "and uses an independent four-track rotation profile referencing the already-bundled Commerce T2 vaults. "
                          "The selected specialty remains parcours context; no additional merchant answer is requested or synthesized. "
                          "The creative audio mix still requires founder listening and physical-device validation.\n").encode(),
                      f"music/{OUT_ID}/{OUT_VERSION}/library.json": json.dumps(library, ensure_ascii=False, indent=2).encode()+b"\n"})
        manifest_files = [{"path": n, "bytes": len(data), "sha256": sha(data), "role": n.split("/", 1)[0]}
                          for n, data in sorted(files.items())]
        manifest = {"template_id": OUT_ID, "version": OUT_VERSION, "schema_version": "1.0.0",
                    "package_id": f"{OUT_ID}-{OUT_VERSION}", "package_layout": "vitrine.integrator.root-layout/1",
                    "runtime_bundle": True, "independent_adaptation": True,
                    "source_packages": {"beauty_t1": "BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip", "commerce_t2": "COMMERCE-T2-1.0.0.zip"},
                    "creative_contract": {"width": 720, "height": 1280, "fps": 30, "frames": 900,
                        "duration_sec": 30, "scene_count": 4, "capture_state_count": 12,
                        "question_count": 4, "question_keys": ["salon", "ville", "contact", "prix"],
                        "music_profile": PROFILE, "music_ids": [t["id"] for t in tracks]},
                    "compatible_template_ids": ["BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"],
                    "files": manifest_files}
        def zip_write(out: zipfile.ZipFile, name: str, data: bytes) -> None:
            info = zipfile.ZipInfo(name, date_time=(2020, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            out.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=6)

        with zipfile.ZipFile(DEST, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as out:
            for name, data in sorted(files.items()): zip_write(out, name, data)
            zip_write(out, "MANIFEST.json", json.dumps(manifest, ensure_ascii=False, indent=2).encode()+b"\n")
    print(f"Built {DEST} ({DEST.stat().st_size} bytes), {len(manifest_files)} manifest files")
    print("Beauty T1 references Commerce T2 sealed vaults; no duplicate music payload emitted")
    # Founder rule 2026-12-23: every displayed question is required.
    subprocess.run([sys.executable, str(ROOT / "tools/enforce_required_questions.py"), str(DEST)], check=True)

if __name__ == "__main__": main()
