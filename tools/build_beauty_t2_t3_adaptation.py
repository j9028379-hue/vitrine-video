#!/usr/bin/env python3
"""Build an independently identified Beauté T2 runtime copy of the validated Restauration T3 package.

The protected Restauration T3 package and its music vaults are read-only inputs. T3 music is
verified/decrypted only in memory and resealed under the independent BEAUTE-T2/3.0.0 KDF namespace.
No plaintext music is written to the repository.
Then run tools/sequence_endings.py: the answers of scene 4 follow each other.
"""
from __future__ import annotations

import subprocess
import sys
import base64
import hashlib
import hmac
import json
import zipfile
from pathlib import Path
from typing import Any
from approved_packages import refuse_overwrite

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
SOURCE_PACKAGE = ASSETS / "packages/RESTAURATION-T3-1.0.0.zip"
SOURCE_LIBRARY_DIR = ASSETS / "music/RESTAURATION-T3/1.0.0"
PACKAGE_OUT = ASSETS / "packages/BEAUTE-T2-3.0.0.zip"
MUSIC_OUT = ASSETS / "music/BEAUTE-T2/3.0.0"
TEMPLATE_ID = "BEAUTE-T2"
VERSION = "3.0.0"
AUDIO_PROFILE = "beaute_T2_t3_afrobeat_v1_0_0"
KDF_LABEL = "vitrine-internal-music-v1"
MAGIC = b"VMP1"
SOURCE_ROOT = "templates/restauration/restauration-t3/"
DEST_ROOT = "templates/beauty/beaute-t2/"
SPECIALTY_IDS = ["BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUSE-T2", "BEAUTE-ESTHETICIENNE-T2"]
FIELD_MAP = {
    "nom": "salon",
    "produit": "ville",
    "prix": "prix",
    "whatsapp": "contact",
    "quartier": "ville",
    "accroche": "ville",
}
TRACK_IDS = ["t3_music_481806", "t3_music_360659", "t3_music_485507", "t3_music_245452"]
TRACK_SHA256 = [
    "f84455f2611bdd54c3907d1f13f90b1561f0bbff04b4d8279f51364b14579e21",
    "6ae8005d99dd67001b47a8137b1be4224d262b2e6bce8cc6b5f776c53e2251fc",
    "729e2c20058d005c432160297f8243b72026ed89cb26b85bc60f880b9bd8eedf",
    "7128e7da92c1bf9b94b9973a8c190994bec2c227d55860f81e0db19a77e7ee87",
]
SCENE_TITLES = ["LA PRESTATION", "LE GESTE", "LE DÉTAIL", "LE RÉSULTAT"]
SCENE_INSTRUCTIONS = [
    "Montre ton salon ou ton espace de beauté et ce que tu proposes.",
    "Filme naturellement un geste de la prestation, sans accélérer.",
    "Montre un détail de ton travail en gardant l’image stable.",
    "Montre le résultat et garde le téléphone stable jusqu’à la fin.",
]


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def key_for(template_id: str, version: str, number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"{KDF_LABEL}|{template_id}|{version}|{number}|{suffix}".encode()).digest()


def xor_stream(data: bytes, key: bytes, iv: bytes) -> bytes:
    out = bytearray()
    for offset in range(0, len(data), 32):
        counter = (offset // 32).to_bytes(4, "big")
        stream = hmac.new(key, counter + iv, hashlib.sha256).digest()
        out.extend(a ^ b for a, b in zip(data[offset:offset + 32], stream))
    return bytes(out)


def open_vault(data: bytes, template_id: str, version: str, number: int, iv: bytes) -> bytes:
    if len(data) < 48 or data[:4] != MAGIC or data[4:16] != iv:
        raise ValueError(f"invalid source vault header/IV #{number}")
    body, tag = data[:-32], data[-32:]
    expected = hmac.new(key_for(template_id, version, number, "hmac"), body, hashlib.sha256).digest()
    if not hmac.compare_digest(tag, expected):
        raise ValueError(f"source vault authentication failed #{number}")
    return xor_stream(data[16:-32], key_for(template_id, version, number), iv)


def seal_vault(data: bytes, template_id: str, version: str, number: int, iv: bytes) -> bytes:
    body = MAGIC + iv + xor_stream(data, key_for(template_id, version, number), iv)
    return body + hmac.new(key_for(template_id, version, number, "hmac"), body, hashlib.sha256).digest()


def remap(value: Any) -> Any:
    if isinstance(value, dict):
        return {key: remap(child) for key, child in value.items()}
    if isinstance(value, list):
        return [remap(child) for child in value]
    if isinstance(value, str):
        if value == "RESTAURATION-T3":
            return TEMPLATE_ID
        if value == "restauration_T3_afrobeat_music_v1_0_0":
            return AUDIO_PROFILE
        if value == "Coulisses de préparation":
            return "Ma vidéo beauté"
        if value == "RESTAURATION":
            return "BEAUTE"
        if value.startswith(SOURCE_ROOT):
            return DEST_ROOT + value[len(SOURCE_ROOT):]
        return value
    return value


def map_fields(value: Any) -> Any:
    if isinstance(value, dict):
        return {key: map_fields(child) for key, child in value.items()}
    if isinstance(value, list):
        return [map_fields(child) for child in value]
    if isinstance(value, str):
        if value.startswith("{") and value.endswith("}"):
            token = value[1:-1]
            return "{" + FIELD_MAP.get(token, token) + "}"
        return FIELD_MAP.get(value, value)
    return value


def replace_values(doc: Any, replacements: dict[str, str]) -> Any:
    if isinstance(doc, dict):
        return {key: replace_values(value, replacements) for key, value in doc.items()}
    if isinstance(doc, list):
        return [replace_values(value, replacements) for value in doc]
    if isinstance(doc, str):
        return replacements.get(doc, doc)
    return doc


def json_bytes(value: Any) -> bytes:
    return (json.dumps(value, ensure_ascii=False, indent=2) + "\n").encode("utf-8")


def build_adapted_files() -> dict[str, bytes]:
    with zipfile.ZipFile(SOURCE_PACKAGE) as archive:
        source_entries = {name: archive.read(name) for name in archive.namelist() if not name.endswith("/")}
    manifest_source = json.loads(source_entries["MANIFEST.json"])
    source_zip_sha = sha(SOURCE_PACKAGE.read_bytes())
    if manifest_source.get("template_id") != "RESTAURATION-T3" or manifest_source.get("version") != "1.0.0":
        raise SystemExit("The pinned Restauration T3 package identity changed; refusing to adapt an unexpected source")

    entries: dict[str, bytes] = {}
    for name, raw in source_entries.items():
        if name == "MANIFEST.json":
            continue
        new_name = name.replace(SOURCE_ROOT, DEST_ROOT)
        if name.endswith(".json"):
            try:
                doc = json.loads(raw)
            except (UnicodeDecodeError, json.JSONDecodeError):
                entries[new_name] = raw
                continue
            doc = remap(doc)
            # Identity/version fields are changed only on files that identify the runtime template.
            if isinstance(doc, dict) and doc.get("template_id") == TEMPLATE_ID:
                if "version" in doc:
                    doc["version"] = VERSION
                if "template_version" in doc:
                    doc["template_version"] = VERSION
            if new_name == "catalogue/catalogue.json":
                for entry in doc["entries"]:
                    entry.update({
                        "template_id": TEMPLATE_ID,
                        "version": VERSION,
                        "secteur": "Beauté",
                        "titre": "Ma vidéo beauté",
                        "audio_profile": AUDIO_PROFILE,
                        "contrat": f"{DEST_ROOT}montage/contrat-candidat.json",
                        "paquet": f"{TEMPLATE_ID}-{VERSION}.zip",
                        "tag": "beaute-t2-t3-adaptation-v3.0.0",
                        "formulaire": f"{DEST_ROOT}form/questions.json",
                        "cartes": f"{DEST_ROOT}capture-guide/ecrans.json",
                        "schema_job": f"{DEST_ROOT}schemas/render-job.json",
                    })
            elif new_name == "audio/catalogue.json":
                doc["pack_version"] = VERSION
                doc["audio_profile"] = AUDIO_PROFILE
                doc["approbation"] = "Four owner-approved Restauration T3 instrumentals reused in the independent Beauté T2 profile; strict 1→2→3→4→1 order committed only after a verified successful render."
                doc["selection"]["persistent_state_schema"] = "contracts/schemas/T3_music_selection_state.schema.json"
            elif new_name == "audio/voix.json":
                doc["template_id"] = TEMPLATE_ID
                doc["version"] = VERSION
                doc["audio_profile"] = AUDIO_PROFILE
                doc["rotation"] = {"1": "2", "2": "3", "3": "4", "4": "1"}
                doc["state_update_policy"] = "after_success_only"
                doc["failed_render_state_policy"] = "unchanged"
                doc["clips"] = [{"scene": f"S{i}", "source": "captured_scene_audio", "default": False} for i in range(1, 5)]
            elif new_name == f"{DEST_ROOT}montage/contrat-candidat.json":
                doc = map_fields(doc)
                doc["id"] = "BEAUTE_T2_ADAPTED_FROM_RESTAURATION_T3_V1"
                doc["template_id"] = TEMPLATE_ID
                doc["version"] = VERSION
                doc["audio_profile"] = AUDIO_PROFILE
                doc["audio"]["audio_profile"] = AUDIO_PROFILE
                doc["audio"]["rotation"] = {"1": "2", "2": "3", "3": "4", "4": "1"}
                doc["audio"]["voix_off_ajoutee"] = False
                doc["formulaire"]["questions"] = "form/questions.json"
                doc["formulaire"]["schema"] = "form/schema.json"
                doc["formulaire"]["champs_requis"] = ["salon", "ville", "contact"]
                doc["formulaire"]["champs_optionnels"] = ["prix"]
                doc["formulaire"]["origine"] = "Uniquement les quatre réponses fournies par la commerçante; le prix reste facultatif."
                doc["guide"]["path"] = "capture-guide/ecrans.json"
                doc["asset_root"] = DEST_ROOT + "assets/fonts/"
                doc["scenes"] = [
                    {**scene, "titre": SCENE_TITLES[i], "textes": ["{salon}", "{ville}", "{prix}", "{contact}"]}
                    for i, scene in enumerate(doc["scenes"])
                ]
                doc["calques"] = [
                    layer for layer in doc["calques"]
                    if layer.get("texte") != "COMMANDER MAINTENANT"
                ]
                doc["text_motion_source"]["allowed_merchant_fields"] = ["salon", "ville", "contact", "prix"]
                doc["text_motion_source"]["allowed_fixed_texts"] = []
                for graphic in doc["text_motion_source"].get("graphics", []):
                    graphic.pop("fixed_text", None)
                    graphic.pop("optional_field", None)
                    graphic.pop("empty_behavior", None)
                    if graphic.get("scene") == "S1": graphic["fields"] = ["salon", "ville"]
                    elif graphic.get("scene") == "S2": graphic["fields"] = ["salon", "prix"]
                    elif graphic.get("scene") == "S3": graphic["fields"] = ["ville", "salon"]
                    elif graphic.get("scene") == "S4": graphic["fields"] = ["salon", "ville", "prix", "contact"]
                doc["visual_policy"]["fixed_texts"] = []
                doc["visual_policy"].pop("cta_opacity_at_frame_899", None)
                doc["visual_policy"].pop("whatsapp_opacity_at_frame_899", None)
            elif new_name == f"{DEST_ROOT}capture-guide/ecrans.json":
                for screen in doc.get("ecrans", []):
                    scene_no = int(screen.get("scene", 1))
                    screen["titre"] = SCENE_TITLES[scene_no - 1]
                    if screen.get("etat") == "B":
                        screen["consigne"] = SCENE_INSTRUCTIONS[scene_no - 1]
            elif new_name == f"{DEST_ROOT}form/questions.json":
                doc = {
                    "schema_version": "1.0.0",
                    "template_id": TEMPLATE_ID,
                    "version": VERSION,
                    "titre": "Informations de la vidéo beauté",
                    "source_contract": "provenance/adaptation.json",
                    "champs": [
                        {"cle": "salon", "question": "Nom de l’activité ou du salon", "obligatoire": True, "type": "texte"},
                        {"cle": "ville", "question": "Ville de l’activité", "obligatoire": True, "type": "texte"},
                        {"cle": "contact", "question": "Numéro de contact", "obligatoire": True, "type": "texte"},
                        {"cle": "prix", "question": "Prix de départ à afficher (facultatif)", "obligatoire": False, "type": "texte"},
                    ],
                }
            elif new_name == f"{DEST_ROOT}form/schema.json":
                doc = {
                    "$schema": "https://json-schema.org/draft/2020-12/schema",
                    "type": "object",
                    "additionalProperties": False,
                    "required": ["salon", "ville", "contact"],
                    "properties": {key: {"type": "string"} for key in ("salon", "ville", "contact", "prix")},
                }
            elif new_name == f"{DEST_ROOT}schemas/render-job.json":
                properties = doc["properties"]
                payload = properties.pop("merchant_payload")
                payload["required"] = ["salon", "ville", "contact"]
                payload["additionalProperties"] = False
                payload["properties"] = {key: {"type": "string"} for key in ("salon", "ville", "contact", "prix")}
                properties["merchant_payload"] = payload
                properties["template_id"]["const"] = TEMPLATE_ID
                properties["template_version"]["const"] = VERSION
            elif new_name == "contracts/config/T3_TEXT_MOTION_V0_4_0.json":
                doc = map_fields(doc)
                doc["allowed_merchant_fields"] = ["salon", "ville", "contact", "prix"]
                doc["allowed_fixed_texts"] = []
                for graphic in doc.get("graphics", []):
                    graphic.pop("fixed_text", None)
                    graphic.pop("optional_field", None)
                    graphic.pop("empty_behavior", None)
                    if graphic.get("scene") == "S1": graphic["fields"] = ["salon", "ville"]
                    elif graphic.get("scene") == "S2": graphic["fields"] = ["salon", "prix"]
                    elif graphic.get("scene") == "S3": graphic["fields"] = ["ville", "salon"]
                    elif graphic.get("scene") == "S4": graphic["fields"] = ["salon", "ville", "prix", "contact"]
            elif new_name == "contracts/config/T3_MUSIC_PACK_V1_0_0.json":
                doc["template_id"] = TEMPLATE_ID
                doc["pack_version"] = VERSION
                doc["audio_profile"] = AUDIO_PROFILE
                doc["id"] = AUDIO_PROFILE
                doc["display_name"] = "Beauté T2 — quatre pistes afrobeat"
            elif new_name == "contracts/form/questions_T3.json":
                doc = {
                    "schema_version": "1.0.0",
                    "template_id": TEMPLATE_ID,
                    "title": "Informations de la vidéo beauté",
                    "status": "adapted_from_approved_T3_form_structure",
                    "additionalProperties": False,
                    "fields": [
                        {"id": "salon", "question": "Nom de l’activité ou du salon", "required": True, "type": "text"},
                        {"id": "ville", "question": "Ville de l’activité", "required": True, "type": "text"},
                        {"id": "contact", "question": "Numéro de contact", "required": True, "type": "text"},
                        {"id": "prix", "question": "Prix de départ à afficher (facultatif)", "required": False, "type": "text"},
                    ],
                }
            elif new_name == "contracts/config/T3_COULISSES_TEMPLATE_V1_0_0.json":
                doc["template_id"] = TEMPLATE_ID
                doc["version"] = VERSION
                doc["display_name"] = "Ma vidéo beauté"
                doc["sector"] = "BEAUTE"
                doc["purpose"] = "Présenter une activité beauté avec les seules informations fournies par la commerçante."
                doc["merchant_payload"] = {
                    "ordered_fields": ["salon", "ville", "contact", "prix"],
                    "required_fields": ["salon", "ville", "contact"],
                    "optional_fields": ["prix"],
                    "source": "templates/beauty/beaute-t2/form/questions.json",
                }
                doc["approved_reference"] = {"source_package_sha256": source_zip_sha, "status": "adaptation; founder device review pending"}
            elif new_name == "contracts/config/T3_CAPTURE_FLOW_V1_0_0.json":
                doc["template_id"] = TEMPLATE_ID
                doc["template_version"] = VERSION
                for screen in doc.get("screens", []):
                    scene_no = int(screen.get("scene", screen.get("scene_number", 1)))
                    if 1 <= scene_no <= 4:
                        screen["title"] = SCENE_TITLES[scene_no - 1]
            elif new_name == "contracts/capture-guide/consignes_T3.json":
                doc["template_id"] = TEMPLATE_ID
                if isinstance(doc.get("scenes"), list):
                    for index, scene in enumerate(doc["scenes"][:4]):
                        scene["title"] = SCENE_TITLES[index]
                        scene["instruction"] = SCENE_INSTRUCTIONS[index]
                        scene.pop("exemple", None)
            elif new_name == "contracts/schemas/T3_music_selection_state.schema.json":
                # New package/profile identity; schema shape and strict cycle semantics remain intact.
                doc["$id"] = "https://vitrinevideo.local/schemas/beauty-t2-music-selection-state-v3.schema.json"
                doc["title"] = "Independent Beauté T2 music selection state"
            entries[new_name] = json_bytes(doc)
        else:
            entries[new_name] = raw

    # Add explicit, machine-readable provenance. Original T3 package and source archive remain untouched.
    source_audio = json.loads((SOURCE_LIBRARY_DIR / "library.json").read_text(encoding="utf-8"))
    provenance = {
        "adaptation": "BEAUTE-T2-3.0.0",
        "adapted_from_template": "RESTAURATION-T3@1.0.0",
        "source_package": "vitrine-video-app/src/main/assets/packages/RESTAURATION-T3-1.0.0.zip",
        "source_package_sha256": source_zip_sha,
        "official_t3_source_archive_sha256": manifest_source.get("source_sha256"),
        "copy_policy": "T3 scene cuts, timeline, transitions, effect parameters, typefaces and voice/music mix copied; only template identity, merchant field mapping, Beauty capture instructions and unrelated fixed restaurant CTA were adapted.",
        "beauty_session_ids": SPECIALTY_IDS,
        "response_mapping": {"salon": "salon/activity", "ville": "city", "contact": "contact number", "prix": "optional starting price"},
        "scene_ids": ["S1", "S2", "S3", "S4"],
        "music_candidate_ids": [row["candidate_id"] for row in source_audio["tracks"]],
        "music_rotation": {"1": "2", "2": "3", "3": "4", "4": "1", "commit": "after verified successful render only"},
        "mix_source": "RESTAURATION-T3 audio/voix.json, copied without changing gain, ducking, natural pitch/speed, or captured-scene voice policy",
    }
    entries["provenance/adaptation.json"] = json_bytes(provenance)

    # Ensure all ID and version-bearing runtime documents agree, including nested schema source references.
    for name, raw in list(entries.items()):
        if not name.endswith(".json") or name == "provenance/adaptation.json":
            continue
        try:
            doc = json.loads(raw)
        except json.JSONDecodeError:
            continue
        if isinstance(doc, dict):
            if doc.get("template_id") == TEMPLATE_ID and name not in {
                "contracts/config/T3_TEXT_MOTION_V0_4_0.json",
                "contracts/config/T3_MUSIC_PACK_V1_0_0.json",
            }:
                if "version" in doc and name not in {"audio/catalogue.json"}:
                    doc["version"] = VERSION
            entries[name] = json_bytes(doc)

    return entries


def build_music_library() -> None:
    source_library = json.loads((SOURCE_LIBRARY_DIR / "library.json").read_text(encoding="utf-8"))
    if source_library.get("template_id") != "RESTAURATION-T3" or source_library.get("version") != "1.0.0":
        raise SystemExit("Pinned T3 music library identity changed; refusing to reseal")
    if [row["candidate_id"] for row in source_library["tracks"]] != TRACK_IDS:
        raise SystemExit("T3 approved track order changed; refusing to adapt")
    MUSIC_OUT.mkdir(parents=True, exist_ok=True)
    tracks = []
    for number, source_track in enumerate(source_library["tracks"], 1):
        source_iv = base64.b64decode(source_track["iv_b64"], validate=True)
        sealed_source = (SOURCE_LIBRARY_DIR / source_track["vault"]).read_bytes()
        plain = open_vault(sealed_source, "RESTAURATION-T3", "1.0.0", number, source_iv)
        if sha(plain) != TRACK_SHA256[number - 1] or len(plain) != source_track["bytes"]:
            raise SystemExit(f"T3 source music verification failed for track {number}")
        filename = f"{number:02d}.mp3"
        new_iv = hashlib.sha256(f"{TEMPLATE_ID}|{VERSION}|{filename}|iv".encode()).digest()[:12]
        new_sealed = seal_vault(plain, TEMPLATE_ID, VERSION, number, new_iv)
        (MUSIC_OUT / source_track["vault"]).write_bytes(new_sealed)
        tracks.append({
            **source_track,
            "source_sha256": source_track.get("source_sha256", source_track["sha256"]),
            "iv_b64": base64.b64encode(new_iv).decode("ascii"),
        })
        print(f"RESEALED {source_track['candidate_id']} bytes={len(plain)} sha256={sha(plain)}")

    library = {
        **source_library,
        "template_id": TEMPLATE_ID,
        "version": VERSION,
        "audio_profile": AUDIO_PROFILE,
        "source_contract": "contracts/config/T3_MUSIC_PACK_V1_0_0.json",
        "tracks": tracks,
    }
    (MUSIC_OUT / "library.json").write_bytes(json_bytes(library))


def build_package() -> None:
    entries = build_adapted_files()
    manifest = {
        "template_id": TEMPLATE_ID,
        "version": VERSION,
        "schema_version": "1.0.0",
        "package_id": f"{TEMPLATE_ID}-{VERSION}",
        "generated_at": "reproducible-build",
        "runtime_bundle": True,
        "production_only": True,
        "source_archive": "RESTAURATION-T3-1.0.0.zip",
        "source_sha256": sha(SOURCE_PACKAGE.read_bytes()),
        "source_official_archive_sha256": "372136baba5173a452850bbb7a9379041048f3e583651af964e2d541c020e6f3",
        "composer": "tools/build_beauty_t2_t3_adaptation.py",
        "compatible_template_ids": SPECIALTY_IDS,
        "files": [
            {"path": name, "bytes": len(data), "sha256": sha(data)}
            for name, data in sorted(entries.items())
        ],
    }
    PACKAGE_OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(PACKAGE_OUT, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name, data in [("MANIFEST.json", json_bytes(manifest)), *sorted(entries.items())]:
            info = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            archive.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
    print(f"PACKAGE {PACKAGE_OUT.relative_to(ROOT)} bytes={PACKAGE_OUT.stat().st_size} sha256={sha(PACKAGE_OUT.read_bytes())} files={len(entries)}")


def main() -> None:
    refuse_overwrite(PACKAGE_OUT)
    if not SOURCE_PACKAGE.is_file() or not SOURCE_LIBRARY_DIR.is_dir():
        raise SystemExit("Validated Restauration T3 package or sealed music library is missing")
    build_music_library()
    build_package()
    # Founder rule 2026-12-23: every displayed question is required.
    subprocess.run([sys.executable, str(ROOT / "tools/enforce_required_questions.py"), str(PACKAGE_OUT)], check=True)


if __name__ == "__main__":
    main()
