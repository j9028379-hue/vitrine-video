#!/usr/bin/env python3
"""Build the independent Beauty T1 adaptation using Commerce T2's declared visual/audio source.

The founder package inputs are read-only. This emits a new versioned Beauty package and
its separately keyed, authenticated music vaults; no plaintext audio is persisted.
"""
from __future__ import annotations
import base64, hashlib, hmac, json, shutil, tempfile, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKAGES = ROOT / "vitrine-video-app/src/main/assets/packages"
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
BEAUTY_SOURCE = ROOT / "test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip"
COMMERCE_SOURCE = PACKAGES / "COMMERCE-T2-1.0.0.zip"
OUT_ID, OUT_VERSION, PROFILE = "BEAUTE-T1-ADAPTE", "1.0.0", "beauty_t1_commerce_t2_cycle_v1"
DEST = PACKAGES / f"{OUT_ID}-{OUT_VERSION}.zip"
MUSIC_DEST = ROOT / "build/beauty-t1-adaptation-music"
KDF_LABEL = "vitrine-internal-music-v1"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def jread(z: zipfile.ZipFile, name: str):
    return json.loads(z.read(name))


def key_for(tpl: str, ver: str, num: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"{KDF_LABEL}|{tpl}|{ver}|{num}|{suffix}".encode()).digest()


def xor_stream(data: bytes, key: bytes, iv: bytes) -> bytes:
    out = bytearray(len(data))
    for offset in range(0, len(data), 32):
        counter = offset // 32
        block = hmac.new(key, counter.to_bytes(4, "big") + iv, hashlib.sha256).digest()
        for i, value in enumerate(data[offset:offset + 32]):
            out[offset + i] = value ^ block[i]
    return bytes(out)


def decrypt(sealed: bytes, tpl: str, ver: str, num: int, iv: bytes) -> bytes:
    assert sealed[:4] == b"VMP1" and sealed[4:16] == iv
    body, tag = sealed[:-32], sealed[-32:]
    assert hmac.compare_digest(tag, hmac.new(key_for(tpl, ver, num, "hmac"), body, hashlib.sha256).digest())
    return xor_stream(sealed[16:-32], key_for(tpl, ver, num), iv)


def seal(plain: bytes, num: int, iv: bytes) -> bytes:
    header = b"VMP1" + iv
    cipher = xor_stream(plain, key_for(OUT_ID, OUT_VERSION, num), iv)
    return header + cipher + hmac.new(key_for(OUT_ID, OUT_VERSION, num, "hmac"), header + cipher, hashlib.sha256).digest()


def main() -> None:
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
        contract["formulaire"]["champs_requis"] = ["salon", "service"]
        contract["audio"] = {"include_capture_audio": False,
                              "note": "Pas de voix de démonstration T2; les fichiers voix caméra ne sont pas réutilisés."}
        for legacy_key in ("plans", "raccords", "calques", "typographie", "polices", "font_hashes",
                           "text_motion_source", "decorations", "metadata_source_plan", "source_sha256"):
            contract.pop(legacy_key, None)
        contract["field_bindings"] = {key: [key] for key in ("salon", "service", "ville", "contact", "prix")}

        # Reference script is consumed as declarative text, not executed by Android.
        # Its source labels/bindings use only the five existing Beauty form keys.
        script = '''"""Déclaration texte Beauté, parser Android; aucune voix de démonstration réutilisée."""
from pathlib import Path
import numpy as np
warm=(240,222,186);cream=(251,245,230);sage=(209,192,157)
def text(x,y,txt,size=35,face='Sans',color=cream,maxw=624): pass
# Les cinq réponses restent facultatives sauf salon/service; les champs vides sont omis.
if j==0:
 text(46,858,ans['salon'],35,'Sans',warm);text(43,922,ans['service'],61,'Serif')
elif j==1:
 text(46,940,ans['service'],50,'Serif')
 text(42,1010,ans['prix'],42,'Sans',warm)
elif j==3:
 if phase==0:text(46,884,ans['salon'],49,'Serif');text(47,959,ans['ville'],31,'Sans',warm)
 else:text(46,881,ans['contact'],48,'Serif')
a,b=([(8,177)] if j==0 else ([(187,291),(294,408)] if j==1 else [(643,750),(755,878)]))[phase]
visibility=np.clip(min((i-a)/8,(b-i)/8),0,1)
img=np.uint8(img*(1-.36*visibility*np.exp(-((yy-.745)/.15)**2)[:,:,None]))
'''

        form = jread(beauty, "form/questions.json")
        form["titre"] = "Informations de ton salon et de ta prestation"
        # Existing schema/job schema already embody exactly these fields and 12 founded screens.
        catalogue_root = {"schema_version": "1.0.0", "entries": [{
            "template_id": OUT_ID, "version": OUT_VERSION, "secteur": "Beauté",
            "titre": "Ma vidéo beauté — adaptation T2", "statut": "adaptation indépendante",
            "duree_s": 30.0, "format": "9:16", "contrat": "montage/partition.json",
            "audio_profile": PROFILE, "formulaire": "form/questions.json",
            "cartes": "capture-guide/ecrans.json", "schema_job": "schemas/render-job.json",
            "validation": "approvals/validation.json"}]}

        # Build a new library keyed to the Beauty adaptation, preserving commerce T2 hashes,
        # music order, original start offsets and published credits.
        metadata = {p["numero"]: p for p in commerce_catalogue["pistes"]}
        library_tracks, tracks = [], []
        MUSIC_DEST.mkdir(parents=True, exist_ok=True)
        for entry in source_library["tracks"]:
            n = entry["numero"]
            iv = hashlib.sha256(f"{OUT_ID}|{OUT_VERSION}|{n}|commerce-t2-approved-track".encode()).digest()[:12]
            plain = decrypt((ASSETS / "music/COMMERCE-T2/1.0.0" / entry["vault"]).read_bytes(),
                            "COMMERCE-T2", "1.0.0", n, base64.b64decode(entry["iv_b64"]))
            assert sha(plain) == entry["sha256"] and len(plain) == entry["bytes"]
            vault_name = f"{n:02d}.mp3.vault"
            sealed = seal(plain, n, iv)
            (MUSIC_DEST / vault_name).write_bytes(sealed)
            source_track = metadata[n]
            library_tracks.append({"numero": n, "resource": f"audio/pistes/{n:02d}.mp3",
                "vault": vault_name, "iv_b64": base64.b64encode(iv).decode(), "sha256": sha(plain),
                "bytes": len(plain), "source_debut_s": entry["source_debut_s"],
                "resource_debut_s": 0.0})
            tracks.append({"numero": n, "id": str(source_track.get("pixabay_id", n)),
                "titre": source_track["titre"], "artiste": source_track.get("artiste", ""),
                "page": source_track.get("page", ""), "source": source_track.get("page", ""),
                "source_mp3": source_track.get("source_mp3", ""), "sha256": sha(plain),
                "octets": len(plain), "licence": "Pixabay Content License",
                "licence_affichee": source_track.get("licence_affichee", "Free for use under the Pixabay Content License"),
                "licence_url": source_track.get("page", "https://pixabay.com/service/license-summary/"),
                "credit": f"{source_track['titre']} — {source_track.get('artiste','')} | {source_track.get('page','')} | {source_track.get('licence_affichee','Pixabay Content License')} | source approved in COMMERCE-T2-1.0.0; Content ID not independently verified.",
                "source_debut_s": entry["source_debut_s"], "resource_debut_s": 0.0,
                "fade_in_ms": 0, "fade_out_ms": 0})
        library = {"template_id": OUT_ID, "version": OUT_VERSION, "audio_profile": PROFILE,
                   "cipher": "HMAC_SHA256_CTR_V1", "note": "Beauty-only keyed vault; derived from Commerce T2's four selected tracks.",
                   "tracks": library_tracks}
        (MUSIC_DEST / "library.json").write_text(json.dumps(library, ensure_ascii=False, indent=2) + "\n")

        audio_catalogue = {"schema_version": "1.0.0", "pack_version": OUT_VERSION,
            "audio_profile": PROFILE, "rotation": "cycle_4_apres_succes",
            "approbation": "Quatre pistes reprises de la sélection approuvée Commerce T2; crédits conservés. Mix technique dérivé; écoute créative Beauté par le fondateur encore requise. Content ID non vérifié.",
            "pistes": tracks,
            "mix": {"music_open_gain_db": -3.0, "music_under_voice_gain_db": -10.0,
                    "duck_depth_db": -7.0, "duck_attack_ms": 120, "duck_release_ms": 450,
                    "duck_attack_curve": "linear_db", "duck_release_curve": "linear_db",
                    "voice_gain_db": 0.0, "master_target_lufs": -16.0,
                    "master_true_peak_dbtp_max": -2.0, "delivery_audio": "stereo 48 kHz",
                    "capture_audio": "capture audio only; no synthetic or reused voiceover"}}
        voices = {"schema_version": "1.0.0", "voice_mode": "merchant_captured_scene_audio_only",
            "synthetic_voice": False,
            "clips": [{"scene": f"S{i}", "source": "captured_scene_audio"} for i in range(1, 5)],
            "mix": audio_catalogue["mix"], "gates": {"exact_music_variant_count": 4,
                    "duration_s": 30.0, "creative_mix_approval": "founder listening pending"}}
        validation = {"template_id": OUT_ID, "version": OUT_VERSION,
                      "decision": "independent Beauty T1 adaptation; track choices linked from Commerce T2",
                      "music_ids": [t["id"] for t in tracks],
                      "audio_note": "No T2 demo narration included; Beauty-specific physical founder review required."}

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
        job_schema = json.loads(files["schemas/render-job.json"])
        job_schema["properties"]["template_id"]["const"] = OUT_ID
        job_schema["properties"]["template_version"]["const"] = OUT_VERSION
        files.update({"montage/partition.json": json.dumps(contract, ensure_ascii=False, indent=2).encode()+b"\n",
                      "catalogue/catalogue.json": json.dumps(catalogue_root, ensure_ascii=False, indent=2).encode()+b"\n",
                      "form/questions.json": json.dumps(form, ensure_ascii=False, indent=2).encode()+b"\n",
                      "audio/catalogue.json": json.dumps(audio_catalogue, ensure_ascii=False, indent=2).encode()+b"\n",
                      "audio/voix.json": json.dumps(voices, ensure_ascii=False, indent=2).encode()+b"\n",
                      "approvals/validation.json": json.dumps(validation, ensure_ascii=False, indent=2).encode()+b"\n",
                      "schemas/render-job.json": json.dumps(job_schema, ensure_ascii=False, indent=2).encode()+b"\n",
                      "schemas/template.json": json.dumps(template_schema, ensure_ascii=False, indent=2).encode()+b"\n",
                      "render/film.py": script.encode(),
                      "README-INTEGRATION.txt": ("Beauty T1 is a versioned independent adaptation of the Commerce T2 visual contract. "
                          "It keeps the founder's five-field Beauty form and capture guide, does not carry the Commerce demo narration, "
                          "and uses a separately keyed music profile with four credited tracks rotating only after successful render. "
                          "The creative audio mix still requires founder listening and physical-device validation.\n").encode(),
                      f"music/{OUT_ID}/{OUT_VERSION}/library.json": json.dumps(library, ensure_ascii=False, indent=2).encode()+b"\n"})
        for track in library_tracks:
            files[f"music/{OUT_ID}/{OUT_VERSION}/{track['vault']}"] = (MUSIC_DEST / track["vault"]).read_bytes()
        manifest_files = [{"path": n, "bytes": len(data), "sha256": sha(data), "role": n.split("/", 1)[0]}
                          for n, data in sorted(files.items())]
        manifest = {"template_id": OUT_ID, "version": OUT_VERSION, "schema_version": "1.0.0",
                    "package_id": f"{OUT_ID}-{OUT_VERSION}", "package_layout": "vitrine.integrator.root-layout/1",
                    "runtime_bundle": True, "independent_adaptation": True,
                    "source_packages": {"beauty_t1": "BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip", "commerce_t2": "COMMERCE-T2-1.0.0.zip"},
                    "creative_contract": {"width": 720, "height": 1280, "fps": 30, "frames": 900,
                        "duration_sec": 30, "scene_count": 4, "capture_state_count": 12,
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
    print(f"Music vaults in {MUSIC_DEST}")

if __name__ == "__main__": main()
