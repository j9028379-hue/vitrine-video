#!/usr/bin/env python3
"""Manufacturing-only adapter: immutable Beauty T1 sources -> shared candidate contract.

This file is intentionally not used by Android at runtime. The generated JSON is the
normal runtime contract and is parsed only by ContratCandidatParser.
"""
from __future__ import annotations
import copy
import json

FPS = 30


def convert(source_contract: dict, source_plan: dict) -> dict:
    assert source_contract["template_id"] == "T1_BEAUTE"
    assert source_plan["schema"] == "vv.coiffure.plan/1.0"
    design = source_plan["design"]
    palette = design["palette"]
    shots = source_plan["shots"]
    cuts = source_plan["cuts"]
    scenes_source = source_contract["capture"]["scenes"]
    assert len(scenes_source) == 4 and len(shots) == 12 and len(cuts) == 11

    # Output scene boundaries are exactly the contiguous shot groups from the source.
    scene_rows = []
    for capture_scene in scenes_source:
        owned = [shot for shot in shots if shot["scene"] == capture_scene["id"]]
        if not owned:
            raise ValueError(f"No source shots for {capture_scene['id']}")
        start, end = owned[0]["in"], owned[-1]["out"]
        scene_rows.append({
            "id": capture_scene["id"], "prise": f"capture_validee_{capture_scene['id']}",
            "titre": capture_scene["titre"], "sortie_s": [start / FPS, end / FPS],
            "capture_s": capture_scene["secondes"], "source_s": [0.0, capture_scene["secondes"]],
            "textes": ["{salon}", "{service}", "{ville}", "{contact}", "{prix}"],
            "capture_slot": capture_scene["capture_slot"],
            "capture_instruction": capture_scene["consigne"],
            "review_question": capture_scene["question_relecture"],
        })

    plans = []
    for source in shots:
        start, end = source["in"], source["out"]
        speed = source["speed"]
        if not isinstance(speed, (int, float)) or speed <= 0:
            raise ValueError(f"Invalid source speed for {source['id']}")
        zoom = source["zoom"]
        anchor = source["anchor"]
        if len(zoom) != 2 or len(anchor) != 2:
            raise ValueError(f"Malformed camera movement for {source['id']}")
        plans.append({
            "id": source["id"], "scene": source["scene"],
            "out_start_f": start, "out_end_f_exclusive": end,
            "source_in_f": source["src"],
            "source_out_f_exclusive": source["src"] + int((end - start - 1) * speed) + 1,
            "playback_speed": speed,
            "zoom": {"start": zoom[0], "end": zoom[1], "easing": "smoothstep"},
            "anchor_normalized": anchor,
            "stage": source["stage"], "reason": source["reason"],
        })

    # Known named source raccords are mapped only to their corresponding generic
    # renderer primitive. Zero-frame gesture/match raccords remain hard cuts.
    mapping = {
        "split_slide": ("SPLIT_SLIDE", "SPLIT_SLIDE"),
        "iris_vert": ("RADIAL_IRIS", "RADIAL_IRIS"),
        "cut_geste": ("CUT", "cut_geste"),
        "match_outil": ("CUT", "match_outil"),
        "match_profil": ("CUT", "match_profil"),
        "ui_push": ("DIAGONAL_PUSH", "DIAGONAL_PUSH"),
        "rail_vert": ("CUT", "rail_vert"),
    }
    raccords = []
    effects = []
    for index, cut in enumerate(cuts):
        motif = cut["id"]
        if motif not in mapping:
            raise ValueError(f"No exact generic rendering mapping for source raccord {motif}")
        kind, runtime_motif = mapping[motif]
        row = {
            "id": motif, "at_f": cut["at"], "duration_f": cut["frames"],
            "kind": kind, "source_order": index + 1, "source_family": "BEAUTE-T1",
            "from_shot": shots[index]["id"], "to_shot": shots[index + 1]["id"],
        }
        raccords.append(row)
        if cut["frames"] > 0:
            if motif in {"split_slide", "iris_vert"}:
                a = cut["at"] - cut["frames"] / 2
                b = cut["at"] + cut["frames"] / 2
            else:
                a, b = cut["at"], cut["at"] + cut["frames"]
            effect = {
                "motif": runtime_motif, "sortie_s": [a / FPS, b / FPS],
                "source_id": motif, "source_at_f": cut["at"],
                "source_duration_f": cut["frames"],
                "source_frames_inclusive": [cut["at"], cut["at"] + cut["frames"] - 1],
                "source_family": "BEAUTE-T1", "source_scene": shots[index + 1]["scene"],
                "source_profile": source_plan["audio_profile"],
                "source_parameters_json": json.dumps(cut, ensure_ascii=False, separators=(",", ":")),
            }
            if motif == "iris_vert":
                cx, cy = design["motion"]["iris_center"]
                effect.update({"geometry_parameters": [cx / 720, cy / 1280, 720 / 1280],
                               "primary_color_hex": palette["green"],
                               "secondary_color_hex": palette["deep"],
                               "accent_color_hex": palette["light"]})
            elif motif == "ui_push":
                effect.update({"geometry_parameters": [42 / 720, 3 / 720],
                               "primary_color_hex": palette["light"]})
            effects.append(effect)

    fields = source_contract["merchant_input"]["fields"]
    required = [field["id"] for field in fields if field["required"]]
    field_bindings = {}
    for field in fields:
        for destination in field["render_targets"]:
            field_bindings[destination] = [field["id"]]
    field_bindings.update({
        "salon": ["salon"], "service": ["service"], "ville": ["ville"],
        "contact": ["contact"], "prix": ["prix"],
        "geste": ["service"], "detail": ["service"], "resultat": ["service"],
        "booking_cta": ["service"], "action_cta": ["salon"],
        "contact_or_service": ["contact", "service"],
        "contact_or_city": ["contact", "ville"],
        "location_price": ["ville", "prix"], "signature_cta": [],
    })

    # The official plan stores safe-area, font roles, palette and reveal timing;
    # the production Android layout is an explicit derived composition, not runtime code.
    safe = design["safe"]
    left, top, right, bottom = safe
    content_width = right - left
    mid = (left + right) / 2
    palette = design["palette"]
    ivory, gold, mint = palette["white"], "#DBC393", palette["mint"]
    font_roles = {
        "serif": "DMSerifDisplay-Regular.ttf",
        "script": "PinyonScript-Regular.ttf",
        "sans": "PlusJakartaSans-Variable.ttf",
    }
    layers, graphics = [], []
    def add_layer(key, start, end, x, y, size, font="serif", color=ivory,
                  max_width=None, max_lines=2, center=False, fixed=None,
                  reveal_start=None, reveal_frames=1, rise=0, join="\n",
                  skip_phone=False, first=False):
        reveal_start = start if reveal_start is None else reveal_start
        if not (0 <= start < end <= 900 and reveal_start >= start and reveal_frames > 0):
            raise ValueError(f"Invalid derived animation window: {key}@{start}")
        motion_id = f"beauty_{key}_{start}"
        layers.append({
            "id": motion_id, "texte": fixed if fixed is not None else "{" + key + "}",
            "binding_fields": [] if fixed is not None else ({
                "geste": ["service"], "detail": ["service"], "resultat": ["service"],
                "booking_cta": ["service"], "action_cta": ["salon"],
                "contact_or_service": ["contact", "service"],
                "contact_or_city": ["contact", "ville"],
                "location_price": ["ville", "prix"], "signature_cta": [],
            }.get(key, [key])),
            "images": [start, end], "reveal_start_f": reveal_start,
            "reveal_frames": reveal_frames, "centre": [x, y], "centered": center,
            "left_x": None if center else x, "lignes_max": max_lines,
            "max_height_px": size * max_lines * 1.3, "line_spacing_ratio": 1.16,
            "taille_px": size, "largeur_max": max_width if max_width is not None else content_width - 20,
            "police": font_roles[font], "couleur": color,
            "mouvement": "left_to_right_mask_plus_soft_rise",
            "motion_group_id": motion_id, "rise_px": rise,
            "join_separator": join, "sans_prefixe_whatsapp": skip_phone,
            "first_non_empty_binding": first,
        })
        reveal_end = min(reveal_start + reveal_frames, end)
        graphics.append({"id": motion_id, "motion": "horizontal_mask_reveal",
                         "start_f": reveal_start, "reveal_end_f": reveal_end,
                         "end_f_exclusive": end, "rise_px": rise})

    first = shots[0]
    hook_start, hook_end = first["in"], first["out"]
    hook_ease = design["motion"]["hook_ease"]
    add_layer("salon", hook_start, hook_end, mid, 907, 70, "script", gold,
              content_width - 26, 2, True, reveal_start=hook_start + 1,
              reveal_frames=hook_ease + 7, rise=14)
    add_layer("service", hook_start, hook_end, mid, 1032, 40, "serif", ivory,
              content_width - 20, 2, True, reveal_start=hook_start + 10,
              reveal_frames=hook_ease + 6, rise=14)
    add_layer("ville", hook_start, hook_end, mid, 1122, 23, "sans", mint,
              content_width - 35, 2, True, reveal_start=hook_start + 17,
              reveal_frames=17, rise=14)
    offer = shots[1]
    os, oe = offer["in"], offer["out"]
    add_layer("offer_label", os, oe, left + 27, 861, 23, "sans", gold,
              content_width - 54, 1, fixed="LA PRESTATION", reveal_frames=18, rise=50)
    add_layer("service", os, oe, left + 27, 922, 49, max_width=content_width - 54,
              reveal_start=os + 4, reveal_frames=19, rise=50)
    add_layer("prix", os, oe, left + 27, 1015, 66, color=gold, max_width=content_width - 54,
              max_lines=1, reveal_start=os + 11, reveal_frames=19, rise=50)
    add_layer("ville", os, oe, left + 27, 1059, 23, "sans", mint, content_width - 54,
              1, reveal_start=os + 19, reveal_frames=19, rise=50)
    cut_start, detail_start = shots[2]["in"], shots[5]["in"]
    result_start, booking_start = shots[7]["in"], shots[9]["in"]
    action_start, lockup_start = shots[10]["in"], shots[11]["in"]
    add_layer("service", cut_start, detail_start, left, 984, 56, max_width=content_width - 18,
              reveal_start=cut_start + 3, reveal_frames=22)
    add_layer("geste", cut_start, detail_start, left, 1069, 31, "sans", mint, content_width - 14,
              reveal_start=cut_start + 15, reveal_frames=23)
    add_layer("prix", cut_start, lockup_start, left, 1108, 23, "sans", gold, content_width - 18,
              1, reveal_start=cut_start + 15, reveal_frames=23)
    add_layer("detail_heading", detail_start, result_start, left, 984, 56, fixed="Tout est dans le détail",
              max_width=content_width - 18, reveal_start=detail_start + 3, reveal_frames=22)
    add_layer("detail", detail_start, result_start, left, 1069, 31, "sans", mint, content_width - 14,
              reveal_start=detail_start + 15, reveal_frames=23)
    add_layer("result_heading", result_start, booking_start, left, 984, 56, fixed="Le résultat",
              max_width=content_width - 18, reveal_start=result_start + 3, reveal_frames=22)
    add_layer("resultat", result_start, booking_start, left, 1069, 31, "sans", mint, content_width - 14,
              reveal_start=result_start + 15, reveal_frames=23)
    booking = shots[9]
    select_frame = booking_start + int((booking["out"] - booking_start) * design["motion"]["booking_select_at"])
    add_layer("ville", booking_start, booking["out"], left + 26, 908, 23, "sans", gold,
              content_width - 52, reveal_frames=12, rise=120)
    add_layer("booking_cta", booking_start, booking["out"], left + 26, 969, 51,
              max_width=content_width - 52, reveal_start=booking_start + 2,
              reveal_frames=22, rise=120)
    add_layer("contact_or_service", booking_start, booking["out"], left + 26, 1052, 25,
              "sans", mint, content_width - 52, reveal_start=booking_start + 11,
              reveal_frames=22, rise=120, first=True)
    add_layer("action_cta", action_start, lockup_start, left, 989, 61,
              max_width=content_width - 18, reveal_start=action_start + 3, reveal_frames=22)
    add_layer("contact_or_city", action_start, lockup_start, left, 1071, 28, "sans", mint,
              content_width - 18, 3, reveal_start=action_start + 14, reveal_frames=19, first=True)
    lockup = design["motion"]["lockup_reponses"]
    delay = lockup["delais_images"]
    duration = lockup["entree_images"]
    add_layer("salon", lockup_start, 900, mid, 697, 60, "script", gold, content_width - 22,
              2, True, reveal_start=lockup_start + delay["nom"], reveal_frames=duration)
    add_layer("service", lockup_start, 900, mid, 810, 36, max_width=content_width - 20,
              max_lines=2, center=True, reveal_start=lockup_start + delay["service"], reveal_frames=duration)
    add_layer("location_price", lockup_start, 900, mid, 883, 24, "sans", gold, content_width - 25,
              2, True, reveal_start=lockup_start + delay["lieu_prix"], reveal_frames=duration, join="  ·  ")
    add_layer("signature_cta", lockup_start, 900, mid, 975, 39, max_width=content_width - 44,
              center=True, reveal_start=lockup_start + delay["action"], reveal_frames=duration)
    add_layer("contact", lockup_start, 900, mid, 1043, 25, "sans", mint, content_width - 44,
              3, True, reveal_start=lockup_start + delay["contact"], reveal_frames=duration, skip_phone=True)
    decorations = [
        {"id":"hook-rule", "start_f":hook_start+1, "end_f_exclusive":hook_end,
         "x":left+content_width*.35, "y":825, "width":content_width*.30, "height":1.5, "color":gold},
        {"id":"booking-selection-rail", "start_f":booking_start, "end_f_exclusive":booking["out"],
         "x":left+27, "y":1003, "width":80, "height":3, "color":palette["light"],
         "alternate_color":gold, "switch_frame":select_frame},
        {"id":"lockup-rule", "start_f":lockup_start, "end_f_exclusive":900,
         "x":mid-35, "y":961, "width":70, "height":1.5, "color":gold},
    ]

    return {
        "id": "beauty_t1_shared_candidate_v1_0_1",
        "template_id": "BEAUTE-T1", "version": source_contract["version"],
        "etat": "derived from immutable T1_BEAUTE and vv.coiffure.plan/1.0 sources",
        "schema_version": "1.0.0",
        "source_templates": {
            "capture_contract": "config/t1-beaute.json",
            "engineering_plan": "ingenierie/plan.json",
            "converter": "tools/convert_beauty_t1_contract.py",
        },
        "asset_root": "templates/beauty/beauty-t1/assets/fonts/",
        "guide": {"path": "capture-guide/ecrans.json"},
        "formulaire": {
            "schema": "form/schema.json", "questions": "form/questions.json",
            "champs_requis": required,
        },
        "duree_s": 30, "largeur": 720, "hauteur": 1280, "fps": FPS,
        "fade_frames": 0,
        "scenes": scene_rows,
        "field_bindings": field_bindings,
        "plans": plans,
        "raccords": raccords,
        "effets": effects,
        "typographie": {
            "encre_rgb": [255, 245, 223], "relief_rgb": [6, 38, 41],
            "shadow_rgba": "#cc041a1b",
            "shadow_dx_px": 0, "shadow_dy_px": 3, "shadow_blur_px": 5,
            "outline_rgba": "#ff1a211a", "outline_width_px": 2,
            "alignment": "centre",
            "default_style": {
                "font_size_px": 36, "max_width_px": content_width,
                "line_spacing_px": 42, "two_line_base_y": 810,
                "single_line_base_y": 810, "em_ref_px": 36,
            },
            "source_palette": copy.deepcopy(design["palette"]),
            "safe_area": copy.deepcopy(design["safe"]),
            "format": design["format"],
            "composition": "layouts are declared by calques; no absent source layout is inferred",
        },
        "polices": {
            "script": "PinyonScript-Regular.ttf",
            "serif": "DMSerifDisplay-Regular.ttf",
            "sans": "PlusJakartaSans-Variable.ttf",
            "fallback": "DMSerifDisplay-Regular.ttf",
        },
        "font_hashes": {
            "PinyonScript-Regular.ttf": "4aab130a6ed27f8b8117738c84a5602edf9300cdcc0651a9a65bf96f451ac29a",
            "DMSerifDisplay-Regular.ttf": "8cc3643535edf039aa5d95440a8542735e9197e4f4b8d9303e980fefbf5ab616",
            "PlusJakartaSans-Variable.ttf": "89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8",
        },
        "calques": layers,
        "text_motion_source": {"graphics": graphics, "legibility": {"scrims": {}}},
        "decorations": decorations,
        "audio_profile": "beauty_t1_fma_rotation_v1",
        "metadata_source_plan": {
            "schema": source_plan["schema"], "audio_profile": source_plan["audio_profile"],
            "design": copy.deepcopy(design), "shot_stage_reason": [
                {"id": row["id"], "stage": row["stage"], "reason": row["reason"]} for row in shots
            ],
            "source_cut_ids": [row["id"] for row in cuts],
        },
    }
