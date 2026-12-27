#!/usr/bin/env python3
"""Generate the WebView pack contract from the validated LIVRAISON-MOTEUR ZIP.

This is a provenance/tooling script, not part of the Android runtime.  The generated
JSON is committed so CI does not need access to Google Drive.  Every value that
controls a render (keys, required flags and durations) comes from the pack itself.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import zipfile
from pathlib import Path, PurePosixPath

FORMATS = {
    "t1": "COMMERCE-T1",
    "t2": "COMMERCE-T2",
    "t3": "COMMERCE-T3",
    "t4": "COMMERCE-T4",
    "r1": "RESTAURATION-T1",
    "r2": "RESTAURATION-T2",
    "r3": "RESTAURATION-T3",
    "r4": "RESTAURATION-T5",
}
PACKS = {
    "t1": "COMMERCE-T1-2.0.0.zip",
    "t2": "COMMERCE-T2-1.0.0.zip",
    "t3": "COMMERCE-T3-1.0.0.zip",
    "t4": "COMMERCE-T4-1.0.0.zip",
    "r1": "RESTAURATION-T1-1.0.0.zip",
    "r2": "RESTAURATION-T2-1.0.0.zip",
    "r3": "RESTAURATION-T3-1.0.0.zip",
    "r4": "RESTAURATION-T5-1.0.0.zip",
}
# The existing WebView intentionally keeps its q-* IDs.  These are translations,
# not aliases sent to the engine.  T1 therefore keeps q-accroche -> accroche;
# T3 keeps the historical q-accroche -> demonstration bridge.
UI_IDS = {
    "COMMERCE-T1": {"nom": "q-nom", "produit": "q-produit", "prix": "q-prix", "accroche": "q-accroche", "quartier": "q-quartier", "whatsapp": "q-whatsapp"},
    "COMMERCE-T2": {"nom": "q-nom", "produit": "q-produit", "prix": "q-prix", "accroche": "q-accroche", "quartier": "q-quartier", "whatsapp": "q-whatsapp"},
    "COMMERCE-T3": {"nom": "q-nom", "produit": "q-produit", "prix": "q-prix", "demonstration": "q-accroche", "quartier": "q-quartier", "whatsapp": "q-whatsapp"},
    "COMMERCE-T4": {"commerce": "q-nom", "produit": "q-produit", "habituel": "q-prix", "promo": "q-promo", "fin": "q-fin", "localisation": "q-quartier", "whatsapp": "q-whatsapp"},
    "RESTAURATION-T1": {"nom": "q-nom", "produit": "q-produit", "prix": "q-prix", "whatsapp": "q-whatsapp", "quartier": "q-quartier", "accroche": "q-accroche"},
    "RESTAURATION-T2": {"nom": "q-nom", "produit": "q-produit", "prix": "q-prix", "whatsapp": "q-whatsapp", "quartier": "q-quartier", "accroche": "q-accroche"},
    "RESTAURATION-T3": {"nom": "q-nom", "produit": "q-produit", "prix": "q-prix", "whatsapp": "q-whatsapp", "quartier": "q-quartier", "accroche": "q-accroche"},
    "RESTAURATION-T5": {"nom": "q-nom", "offre": "q-produit", "contenu": "q-accroche", "prix": "q-prix", "whatsapp": "q-whatsapp", "quartier": "q-quartier"},
}


def one_name(names, suffix):
    matches = [n for n in names if n.endswith(suffix)]
    if len(matches) != 1:
        raise ValueError(f"expected one {suffix}, got {matches}")
    return matches[0]


def read_json(archive, name):
    return json.loads(archive.read(name).decode("utf-8"))


def fields_from_questions(value):
    """Return (key, field, parent question) without changing pack semantics."""
    if isinstance(value, dict) and isinstance(value.get("champs"), list):
        result = []
        for field in value["champs"]:
            result.append((field["cle"], field, value.get("titre", "")))
        return result
    if isinstance(value, list):
        result = []
        for group in value:
            if not isinstance(group, dict):
                continue
            for field in group.get("champs", []):
                result.append((field["cle"], field, group.get("question", "")))
        return result
    if isinstance(value, dict):
        # COMMERCE-T1 uses a direct key -> question object.
        return [(key, {"cle": key, "question": label}, "") for key, label in value.items()]
    raise ValueError("unsupported questions.json shape")


PHONE_EXAMPLE = re.compile(r"(?<![\w])\+?\d{1,3}(?:[ .-]\d{2,4}){2,}(?!\w)")


def mask_phone_example(value):
    """Keep UI examples synthetic without changing any engine response key."""
    if not isinstance(value, str):
        return value

    def replace(match):
        raw = match.group(0)
        return "+229 XX XX XX XX" if raw.lstrip().startswith("+") else "01 XX XX XX XX"

    return PHONE_EXAMPLE.sub(replace, value)


def response_contract(archive, names):
    """Locate the merchant-response schema, not the render job's outer schema.

    The packs use four layouts: a direct form schema, reponses, merchant_payload,
    and (for T1) a direct form/schema-v2.  Keeping this explicit prevents the
    top-level required list (template_id, captures, ...) from being mistaken for
    a list of form fields.
    """
    form_names = [n for n in names if n.endswith("form/schema.json") or n.endswith("form/schema-v2.json")]
    if form_names:
        name = sorted(form_names)[0]
        return read_json(archive, name), name
    render_names = [n for n in names if n.endswith("schemas/render-job.json")]
    for name in sorted(render_names):
        schema = read_json(archive, name)
        properties = schema.get("properties", {})
        for container in ("reponses", "merchant_payload"):
            candidate = properties.get(container)
            if isinstance(candidate, dict) and isinstance(candidate.get("properties"), dict):
                return candidate, name + "#" + container
    raise ValueError(f"no merchant response schema found in {names}")


def required_keys(archive, names, questions):
    contract, _ = response_contract(archive, names)
    return set(contract.get("required", []))


def schema_properties(archive, names):
    contract, _ = response_contract(archive, names)
    return contract.get("properties", {})


def durations_from_guide(archive, names):
    guide_name = next((n for n in names if n.endswith("capture-guide/ecrans.json")), None)
    if guide_name is None:
        guide_name = next((n for n in names if n.endswith("capture-guide/guide.json")), None)
    if guide_name is None:
        raise ValueError("capture guide not found")
    guide = read_json(archive, guide_name)
    if isinstance(guide, dict) and isinstance(guide.get("scenes"), list):
        # COMMERCE-T1: capture is the recorded duration; kept is the rendered part.
        ordered = sorted(guide["scenes"], key=lambda s: int(s["id"]))
        return {
            "capture": [int(scene["capture"]) for scene in ordered],
            "kept": [int(scene["kept"]) for scene in ordered],
        }
    else:
        screens = guide.get("ecrans", guide) if isinstance(guide, dict) else guide
        if not isinstance(screens, list):
            raise ValueError("capture guide has no screens")
        grouped = {}
        for screen in screens:
            if not isinstance(screen, dict):
                continue
            raw_scene = screen.get("scene", screen.get("scene_id", screen.get("sceneId")))
            match = re.search(r"([1-4])", str(raw_scene))
            if not match:
                continue
            scene = int(match.group(1))
            state = str(screen.get("etat", screen.get("state", ""))).lower()
            duration = next((screen[k] for k in ("duree_proposee_s", "duree_s", "capture", "duration_sec", "durationSec") if k in screen), None)
            if duration is None:
                continue
            recording = state in {"b", "enregistrement", "recording", "record"}
            # Prefer the recording state; if a pack omits states, use its first entry.
            grouped.setdefault(scene, []).append((0 if recording else 1, int(duration)))
        durations = [min(grouped[scene])[1] for scene in sorted(grouped)]
    if len(durations) != 4 or any(value <= 0 for value in durations):
        raise ValueError(f"expected four positive capture durations, got {durations}")
    return {"capture": durations, "kept": durations}


def generate(zip_path, old_questions_path, output_json, output_js):
    old_text = old_questions_path.read_text(encoding="utf-8")
    old = json.loads(old_text[old_text.index("{"):old_text.rindex("}") + 1])
    templates = {}
    with zipfile.ZipFile(zip_path) as outer:
        for format_id, template_id in FORMATS.items():
            pack_name = PACKS[format_id]
            pack_path = f"LIVRAISON-MOTEUR/assets-runtime/packages/{pack_name}"
            pack_bytes = outer.read(pack_path)
            import io
            with zipfile.ZipFile(io.BytesIO(pack_bytes)) as pack:
                names = pack.namelist()
                questions_name = one_name(names, "/form/questions.json") if any(n.endswith("/form/questions.json") for n in names) else one_name(names, "form/questions.json")
                questions = read_json(pack, questions_name)
                fields = fields_from_questions(questions)
                required = required_keys(pack, names, questions)
                properties = schema_properties(pack, names)
                old_fields = old.get(format_id, [])
                output_fields = []
                for key, field, parent_question in fields:
                    ui_id = UI_IDS[template_id][key]
                    previous = next((item for item in old_fields if item.get("id") == ui_id), {})
                    label = field.get("libelle") or field.get("question") or parent_question or previous.get("fr", key)
                    prop = properties.get(key, {})
                    explicit_required = field.get("obligatoire")
                    if isinstance(explicit_required, bool):
                        required_nonempty = explicit_required
                    elif isinstance(prop.get("minLength"), int):
                        required_nonempty = prop["minLength"] > 0
                    else:
                        required_nonempty = key in required
                    output_fields.append({
                        "id": ui_id,
                        "engineKey": key,
                        "fr": label,
                        "en": previous.get("en", label),
                        "pfr": mask_phone_example(field.get("exemple", previous.get("pfr", ""))),
                        "pen": mask_phone_example(previous.get("pen", field.get("exemple", ""))),
                        "required": required_nonempty,
                        "requiredKey": key in required,
                    })
                duration_contract = durations_from_guide(pack, names)
                version = questions.get("version") if isinstance(questions, dict) else None
                if not version:
                    match = re.search(r"(\d+\.\d+\.\d+)", pack_name)
                    version = match.group(1) if match else "1.0.0"
                templates[format_id] = {
                    "templateId": template_id,
                    "version": version,
                    "asset": f"packages/{pack_name}",
                    "title": questions.get("titre", questions.get("title", "")) if isinstance(questions, dict) else "",
                    "fields": output_fields,
                    "durations": duration_contract["capture"],
                    "keptDurations": duration_contract["kept"],
                    "packSha256": hashlib.sha256(pack_bytes).hexdigest(),
                }
    document = {
        "source": "LIVRAISON-MOTEUR.zip",
        "engineSha256": "ee7799c1e219d93633947cef3472494a959f639613940fd62a8aee7feb30488f",
        "templates": templates,
    }
    output_json.parent.mkdir(parents=True, exist_ok=True)
    output_json.write_text(json.dumps(document, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    output_js.write_text("/* Generated from the validated pack JSON; do not edit by hand. */\nwindow.vitrinePackContracts = " + json.dumps(document, ensure_ascii=False, separators=(",", ":")) + ";\n", encoding="utf-8")
    print(f"generated {len(templates)} pack contracts")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--zip", type=Path, required=True)
    parser.add_argument("--old-questions", type=Path, required=True)
    parser.add_argument("--output-json", type=Path, required=True)
    parser.add_argument("--output-js", type=Path, required=True)
    args = parser.parse_args()
    generate(args.zip, args.old_questions, args.output_json, args.output_js)


if __name__ == "__main__":
    main()
