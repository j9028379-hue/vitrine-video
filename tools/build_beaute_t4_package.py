#!/usr/bin/env python3
"""Build the independent Beauté T4 runtime package from the verified Restauration T1 runtime source.

No Restauration T1 package or asset is modified. The T4 ZIP intentionally contains no encrypted
music vaults; the Android repository stages the already-approved shared T1 vaults privately.
"""
from __future__ import annotations
import subprocess
import sys
import hashlib
import json
import zipfile
from pathlib import Path
from approved_packages import refuse_overwrite

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "vitrine-video-app/src/main/assets/packages/RESTAURATION-T1-1.0.0.zip"
OUT = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T4-ADAPTE-1.0.0.zip"
TEMPLATE = "BEAUTE-T4-ADAPTE"
VERSION = "1.0.0"
SPECIALTIES = ["BEAUTE-COIFFEUR-T4", "BEAUTE-COIFFEUSE-T4", "BEAUTE-ESTHETICIENNE-T4"]
BASE = "templates/beauty/beaute-t4"
PROFILE = "beaute_t4_t1_music_cycle_v1"

def dump(obj):
    return (json.dumps(obj, ensure_ascii=False, indent=2) + "\n").encode("utf-8")

def main():
    refuse_overwrite(OUT)
    with zipfile.ZipFile(SRC) as source:
        original = {name: source.read(name) for name in source.namelist() if not name.endswith('/')}
    c = json.loads(original[f"templates/restauration/restauration-t1/montage/contrat-candidat.json"])
    source_form = json.loads(original["templates/restauration/restauration-t1/form/questions.json"])
    source_schema = json.loads(original["templates/restauration/restauration-t1/form/schema.json"])
    source_audio = json.loads(original["audio/catalogue.json"])
    source_voice = json.loads(original["audio/voix.json"])

    # Copy only reusable typography/runtime files. Restaurant examples/provenance and source
    # restaurant documents are not carried into the Beauty package.
    files: dict[str, bytes] = {}
    font_src = "templates/restauration/restauration-t1/assets/fonts/"
    for name, data in original.items():
        if name.startswith(font_src) and name.endswith((".ttf", ".txt")):
            files[name.replace("templates/restauration/restauration-t1", BASE)] = data

    c.update({
        "id": "BEAUTE-T4-ADAPTE-1.0.0",
        "template_id": TEMPLATE,
        "version": VERSION,
        "etat": "adaptation indépendante — Beauté T4",
        "schema_version": "1.0.0",
        "source_templates": ["RESTAURATION-T1-1.0.0 (structure de montage réinterprétée)"],
        "asset_root": f"{BASE}/assets/fonts",
        "guide": {"path": "capture-guide/ecrans.json"},
        "formulaire": {
            "schema": "form/schema.json",
            "questions": "form/questions.json",
            "champs_requis": ["salon", "ville", "contact"],
        },
        "audio_profile": PROFILE,
        "audio": {
            **c["audio"],
            "source": "Audio de capture CameraX du commerçant, à vitesse naturelle; paroles facultatives.",
            "speech_optional": True,
            "silence_policy": "L'absence de voix garde une piste musicale sans narration ajoutée.",
            "voice_timing": "Les prises CameraX sont assemblées dans l'ordre, à vitesse 1x; la voix n'est ni étirée ni coupée.",
        },
        "visual_policy": {
            "scope": "Beauté T4 uniquement",
            "empty_optional_values": "omit_layer",
            "no_generated_contact_or_price": True,
        },
    })
    # Keep every scene's voice and picture on that scene's own CameraX clock. The
    # approved guide takes are 5/12/7/6 s, so the Beauty copy uses those same output
    # durations; this preserves the 30 s overall cadence without speed-changing speech
    # or requiring longer/shorter camera takes. Retiming maps the source's 14 shot beats
    # and its declared effect timeline piecewise into those four scene windows.
    source_bounds = [0, 180, 420, 630, 900]  # Restauration T1's approved 6/8/7/9 s scene boundaries at 30 fps
    capture_frames = [150, 360, 210, 180]
    output_bounds = [0]
    for duration in capture_frames:
        output_bounds.append(output_bounds[-1] + duration)

    def retime_frame(frame: int) -> int:
        frame = max(0, min(900, int(frame)))
        for scene_index in range(4):
            src_a, src_b = source_bounds[scene_index:scene_index + 2]
            if frame <= src_b or scene_index == 3:
                dst_a, dst_b = output_bounds[scene_index:scene_index + 2]
                return round(dst_a + (frame - src_a) * (dst_b - dst_a) / (src_b - src_a))
        return 900

    scene_titles = ["Découvrir", "Présenter", "Détail", "Terminer"]
    c["scenes"] = []
    for i, title in enumerate(scene_titles):
        start, end = output_bounds[i] / 30.0, output_bounds[i + 1] / 30.0
        duration = capture_frames[i] / 30.0
        c["scenes"].append({"id": f"S{i + 1}", "prise": f"capture_validee_S{i + 1}",
            "titre": title, "sortie_s": [start, end], "capture_s": duration,
            "source_s": [0.0, duration], "textes": ["{salon}", "{prix}", "{ville}", "{contact}"]})

    original_plans = c["plans"]
    plans = []
    for original in original_plans:
        scene_index = int(original["scene"][1:]) - 1
        src_scene_start = source_bounds[scene_index]
        out_scene_start = output_bounds[scene_index]
        src_scene_duration = source_bounds[scene_index + 1] - src_scene_start
        out_scene_duration = capture_frames[scene_index]
        out_start = round(out_scene_start + (original["out_start_f"] - src_scene_start) * out_scene_duration / src_scene_duration)
        out_end = round(out_scene_start + (original["out_end_f_exclusive"] - src_scene_start) * out_scene_duration / src_scene_duration)
        local_in = out_start - out_scene_start
        local_out = out_end - out_scene_start
        plans.append({**original, "id": f"B4_{original['id']}",
            "out_start_f": out_start, "out_end_f_exclusive": out_end,
            "source_in_f": local_in, "source_out_f_exclusive": local_out,
            "playback_speed": 1.0})
    c["plans"] = plans

    def retime_effect(effect):
        mapped = dict(effect)
        for key in ("start_f", "end_f_exclusive"):
            if key in mapped:
                mapped[key] = retime_frame(mapped[key])
        for key in ("opacity_keyframes", "alpha_keyframes"):
            if key in mapped:
                mapped[key] = [[retime_frame(point[0]), *point[1:]] for point in mapped[key]]
        mapped["end_f_exclusive"] = max(mapped.get("start_f", 0) + 1, mapped.get("end_f_exclusive", 1))
        return mapped

    # All 32 declared composite effects from the source remain declarative and are
    # retimed with their reference scenes. Their actual renderer coverage is separately
    # reported by the package verifier; unsupported source-only effects are not invented.
    c["effets"] = []
    c["visual_effects"] = [retime_effect(effect) for effect in c.get("visual_effects", [])]
    def retime_source_event(event):
        mapped = dict(event)
        cut = event["cut_f"]
        scene_index = next((i for i in range(4) if cut <= source_bounds[i + 1]), 3)
        scale = capture_frames[scene_index] / (source_bounds[scene_index + 1] - source_bounds[scene_index])
        mapped["cut_f"] = retime_frame(cut)
        for key in ("pre_frames", "post_frames"):
            if key in mapped:
                mapped[key] = max(1, round(mapped[key] * scale))
        if "stable_after_f" in mapped:
            mapped["stable_after_f"] = retime_frame(mapped["stable_after_f"])
        return mapped

    c["source_effect_events"] = [retime_source_event(event) for event in c.get("source_effect_events", [])]
    c["text_motion_source"] = {"graphics":[
        {"id":"B4_ACTIVITY","motion":"left_to_right_mask_plus_soft_rise","start_f":20,"reveal_end_f":40,"end_f_exclusive":150},
        {"id":"B4_STARTING_PRICE","motion":"left_to_right_mask_plus_soft_rise","start_f":185,"reveal_end_f":215,"end_f_exclusive":480},
        {"id":"B4_CITY","motion":"left_to_right_mask_plus_soft_rise","start_f":540,"reveal_end_f":560,"end_f_exclusive":700},
        {"id":"B4_BUSINESS","motion":"left_to_right_mask_plus_soft_rise","start_f":724,"reveal_end_f":744,"end_f_exclusive":797},
        {"id":"B4_CONTACT","motion":"left_to_right_mask_plus_soft_rise","start_f":797,"reveal_end_f":817,"end_f_exclusive":887}],"legibility":{"scrims":{}}}
    # Reusable typography and measured font hashes remain from the source; only dynamic text
    # bindings are rebuilt to exclude restaurant fields and empty optional contact/price values.
    layers=[]
    def layer(scene, start, end, ident, text, y, size, color="#FBF7EE", font="display_serif", maxlines=2):
        layers.append({"scene":scene,"images":[start,end],"entree":18,"sortie":0,
            "mouvement":"left_to_right_mask_plus_soft_rise","motion_group_id":ident,
            "maxHeightPx":size*2.4,"lignes_max":maxlines,"tracking_px":0.0,"couleur":color,
            "taille_min_px":max(24,int(size*.55)),"taille_px":size,"largeur_max":580,
            "interligne_ratio":0.98,"police":font,"poids":400,"id":ident,"texte":text,
            "centre":[360.0,y]})
    layer("S1", 20, 150, "B4_ACTIVITY", "{salon}", 382, 76)
    layer("S2", 185, 480, "B4_STARTING_PRICE", "{prix}", 810, 84)
    layers[-1]["first_non_empty_binding"]=True
    layer("S3", 540, 700, "B4_CITY", "{ville}", 930, 52, "#FBF7EE", "display_serif", 1)
    # One answer at a time; the contact closes the video, alone and large.
    layer("S4", 724, 797, "B4_BUSINESS", "{salon}", 800, 60)
    layers[-1]["entree"]=20
    layer("S4", 797, 887, "B4_CONTACT", "{contact}", 910, 66, "#FBF7EE", "light_sans", 1)
    layers[-1].update(entree=20, maxHeightPx=81.6, taille_min_px=24)
    layers[-1]["sans_prefixe_whatsapp"]=True
    c["calques"] = layers
    c["capture_stable_screens"] = []

    questions = {
        "schema_version":"1.0.0", "template_id":TEMPLATE, "version":VERSION,
        "titre":"Ma boutique & mon service — informations Beauté",
        "champs":[
            {"cle":"salon","question":"Nom de l’activité","obligatoire":True,"type":"texte"},
            {"cle":"ville","question":"Ville","obligatoire":True,"type":"texte"},
            {"cle":"contact","question":"Téléphone / WhatsApp","obligatoire":True,"type":"texte"},
            {"cle":"prix","question":"Prix de départ (facultatif)","obligatoire":False,"type":"texte"},
        ]}
    schema={"type":"object","additionalProperties":False,"required":["salon","ville","contact"],"properties":{
        "salon":{"type":"string","minLength":1},"ville":{"type":"string","minLength":1},
        "contact":{"type":"string","minLength":1},"prix":{"type":"string"}}}
    # The form schema contains no hidden channel, consent, specialty, or inferred data.
    capture_props={f"S{i}":{"type":"object","required":["uri","sha256"],"properties":{
        "uri":{"type":"string"},"sha256":{"type":"string","pattern":"^[0-9a-f]{64}$"}}} for i in range(1,5)}
    render_job={"type":"object","required":["template_id","template_version","merchant_payload","captures","ecrans"],"properties":{
        "template_id":{"const":TEMPLATE},"template_version":{"const":VERSION},
        "merchant_payload":{"type":"object","required":["salon","ville","contact"],"additionalProperties":False,
            "properties":{"salon":{"type":"string"},"ville":{"type":"string"},"contact":{"type":"string"},"prix":{"type":"string"}}},
        "captures":{"type":"object","required":["S1","S2","S3","S4"],"properties":capture_props},
        "ecrans":{"type":"array","minItems":12,"maxItems":12}}}
    ecrans=[]
    guide=[
        ("Découvrir",5,"Montre ton espace ou ton installation dans un cadre assez large, avec une image lumineuse et stable.",
         ["Ton espace de travail.","L’ambiance générale.","Un plan large et clair."],["Un mouvement brusque.","Un cadrage trop serré."]),
        ("Présenter",12,"Filme naturellement une prestation ou un geste de travail, du début à la fin de la prise.",
         ["Un geste représentatif de ton activité.","Tes mains et ton espace.","Un rythme régulier."],["Accélérer le geste.","Cacher ce que tu fais."]),
        ("Détail",7,"Approche-toi doucement pour montrer une finition, un outil ou un détail du service, sans masquer l’image.",
         ["Un détail bien net.","Une lumière suffisante.","Un téléphone stable."],["Filmer de trop près.","Bouger trop vite."]),
        ("Terminer",6,"Montre le résultat et termine sur un plan propre de ton espace ou de ton activité.",
         ["Le résultat ou l’espace.","Un cadre simple.","Une image stable jusqu’à la fin."],["Filmer vers une zone sombre.","Arrêter avant la fin de la prise."]),
    ]
    screen=1
    for i,(title,duration,instruction,needed,avoid) in enumerate(guide,1):
        base_entry={"scene":i,"scene_id":f"S{i}","duree_s":duration,"titre":title.upper(),
            "parole":"Tu peux parler naturellement pendant ta prise. La parole est facultative.","etat":"guide",
            "blocs":{"CE QUE TU VAS FILMER":instruction,"À FILMER":needed,"À ÉVITER":avoid}}
        ecrans.append({**base_entry,"numero":screen});screen+=1
        ecrans.append({"scene":i,"scene_id":f"S{i}","duree_s":duration,"titre":title.upper(),
            "parole":base_entry["parole"],"numero":screen,"etat":"enregistrement","indication":instruction});screen+=1
        ecrans.append({"scene":i,"scene_id":f"S{i}","duree_s":duration,"titre":title.upper(),
            "parole":base_entry["parole"],"numero":screen,"etat":"verification",
            "consigne":"Vérifie que ta prise est bien enregistrée.",
            "bouton":"VOIR MON MONTAGE" if i==4 else "SCÈNE SUIVANTE"});screen+=1
    files[f"{BASE}/montage/contrat-candidat.json"] = dump(c)
    files[f"{BASE}/form/questions.json"] = dump(questions)
    files[f"{BASE}/form/schema.json"] = dump(schema)
    files[f"{BASE}/schemas/render-job.json"] = dump(render_job)
    files[f"{BASE}/capture-guide/ecrans.json"] = dump({"template_id":TEMPLATE,"version":VERSION,
        "source_contract":f"{BASE}/capture-guide/ecrans.json","ecrans":ecrans})

    audio = dict(source_audio)
    audio["audio_profile"] = PROFILE
    audio["source_contract"] = "shared approved Restauration T1 music catalogue (vaults referenced, not copied)"
    audio["approbation"] = "Four approved music items reused without duplicate encrypted assets; private T4 rotation is Go Down → ALONE → PAUSE → Match Out and commits only after a verified successful render."
    audio["rotation"]={"mode":"strict","scope":"BEAUTE-T4-ADAPTE only","state_update_policy":"after_success_only",
        "failed_render_state_policy":"unchanged","first_render_variant_id":"t1_music_239426"}
    voice = dict(source_voice)
    voice["template_id"]=TEMPLATE
    voice["source_contract_sha256"]=""
    voice["voice_mode"]="merchant_captured_scene_audio_only"
    voice["voice_capture"]={"source":"CameraX microphone capture","source_speed":1.0,"pitch_shift":0,
        "speech_optional":True,"automatic_subtitles":False,"fixed_exemplar_clips_used":False,
        "preserve_full_capture_voice":True,"audio_scene_order":["S1","S2","S3","S4"]}
    voice["mix"]={"master_target_lufs":-16.0,"master_true_peak_dbtp_max":-2.0,"music_open_gain_db":-3.0,
        "music_under_voice_gain_db":-10.0,"duck_depth_db":-7.0,"duck_attack_ms":120,"duck_release_ms":450,
        "duck_attack_curve":"linear_db","duck_release_curve":"linear_db","voice_gain_db":0.0,
        "minimum_active_speech_to_music_db":4.0,"delivery_audio":"stereo 48 kHz","sfx":"none"}
    voice["gates"]=dict(source_voice["gates"])
    for i in range(1,5):
        voice["clips"][i-1]={"scene":f"S{i}","source":"captured_scene_audio","capture_slot":f"captures.S{i}.uri","source_speed":1.0}
    files["audio/catalogue.json"]=dump(audio)
    files["audio/voix.json"]=dump(voice)
    catalogue={"schema_version":"1.0.0","entries":[{"template_id":TEMPLATE,"version":VERSION,
        "secteur":"Beauté","titre":"Ma boutique & mon service","audio_profile":PROFILE,
        "contrat":f"{BASE}/montage/contrat-candidat.json","paquet":"BEAUTE-T4-ADAPTE-1.0.0.zip",
        "formulaire":f"{BASE}/form/questions.json","cartes":f"{BASE}/capture-guide/ecrans.json",
        "schema_job":f"{BASE}/schemas/render-job.json","tag":"beaute-t4-independent-1.0.0",
        "profil":"Android / moteur universel"}]}
    files["catalogue/catalogue.json"]=dump(catalogue)
    manifest={"template_id":TEMPLATE,"version":VERSION,"schema_version":"1.0.0",
        "package_id":f"{TEMPLATE}-{VERSION}","runtime_bundle":True,"production_only":True,
        "independent_adaptation":True,"source_package":"RESTAURATION-T1-1.0.0",
        "source_package_sha256":hashlib.sha256(SRC.read_bytes()).hexdigest(),
        "compatible_template_ids":SPECIALTIES,"files":[]}
    for path,data in sorted(files.items()):
        manifest["files"].append({"path":path,"role":"Beauté T4 runtime contract or reusable licensed font",
                                  "bytes":len(data),"sha256":hashlib.sha256(data).hexdigest()})
    files["MANIFEST.json"]=dump(manifest)
    OUT.parent.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(OUT,"w",compression=zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for path,data in sorted(files.items()):
            info=zipfile.ZipInfo(path, date_time=(2020, 1, 1, 0, 0, 0))
            info.compress_type=zipfile.ZIP_DEFLATED
            info.external_attr=0o100644 << 16
            z.writestr(info,data,compress_type=zipfile.ZIP_DEFLATED,compresslevel=9)
    print(f"Wrote {OUT.relative_to(ROOT)} ({OUT.stat().st_size} bytes, sha256 {hashlib.sha256(OUT.read_bytes()).hexdigest()})")
    print(f"Included {len(files)-1} manifest-verified files; music vault files included: 0")
    # Founder rule 2026-12-23: every displayed question is required.
    subprocess.run([sys.executable, str(ROOT / "tools/enforce_required_questions.py"), str(OUT)], check=True)

if __name__ == "__main__": main()
