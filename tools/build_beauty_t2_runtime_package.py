#!/usr/bin/env python3
"""Build the app-loadable BEAUTE-T2 package from the pinned Drive engineering ZIP."""
from __future__ import annotations

import hashlib
import json
import shutil
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "integration-sources/beauty-t2/T2-ingenierie-sans-videos.zip"
MUSIC_BUILD = ROOT / "build/beauty-t2-music"
MUSIC_ASSETS = ROOT / "vitrine-video-app/src/main/assets/music/BEAUTE-T2/2.0.4-rc.1"
DEST = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T2-2.0.4-rc.1.zip"
ARCHIVE_SHA = "8a9beca158f539e98bb8270ad9ec8d7e15a2e6f06de2a3d95e8fec94196145e6"
PLAN_SHA = "a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d"
TEMPLATE_ID = "BEAUTE-T2"
VERSION = "2.0.4-rc.1"
COMPATIBLE_CAPTURE_IDS = ["BEAUTE-COIFFEUR-T2"]


def digest(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def dump(path: Path, value: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def copy_member(archive: zipfile.ZipFile, member: str, root: Path, target: str) -> None:
    path = root / target
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(archive.read(member))


def main() -> None:
    source_bytes = SOURCE.read_bytes()
    if digest(source_bytes) != ARCHIVE_SHA:
        raise SystemExit("Drive T2-ingenierie-sans-videos.zip SHA-256 differs from the pinned source")
    if not (MUSIC_BUILD / "catalogue.json").is_file() or not (MUSIC_BUILD / "voix.json").is_file():
        raise SystemExit("Run tools/build_beauty_t2_music_library.py before building the runtime package")
    if not (MUSIC_ASSETS / "library.json").is_file():
        raise SystemExit("T2 sealed internal music library is missing")

    with zipfile.ZipFile(SOURCE) as src:
        plan = src.read("T2/ingenierie/plan.json")
        if digest(plan) != PLAN_SHA:
            raise SystemExit("Official source plan SHA-256 mismatch")
        guide = json.loads(src.read("T2/capture/guide.json"))
        if [scene["secondes"] for scene in guide["scenes"]] != [6, 8, 7, 9]:
            raise SystemExit("Pinned T2 capture minima differ from the approved guide")
        if [scene["id"] for scene in guide["scenes"]] != ["S1", "S2", "S3", "S4"]:
            raise SystemExit("Pinned T2 guide scene order differs from the four app capture slots")

        with tempfile.TemporaryDirectory(prefix="beauty-t2-package-") as tmp:
            package = Path(tmp)
            # Retain the pinned plan and editorial source data. The runtime form below is
            # deliberately normalized to its four visible answers; CameraX supplies the captures.
            members = {
                "T2/ingenierie/plan.json": "ingenierie/plan.json",
                "T2/capture/guide.json": "capture-guide/ecrans.json",
                "T2/formulaire/habillage.json": "formulaire/habillage.json",
                "T2/CREDITS.md": "docs/CREDITS-source.md",
            }
            for src_name, target in members.items():
                copy_member(src, src_name, package, target)
            source_questions = json.loads(src.read("T2/formulaire/questions.json"))
            fields = source_questions["fields"]
            runtime_fields = [{
                key: field[key]
                for key in ("id", "group", "question", "required", "min", "max", "example", "render_targets", "type")
                if key in field
            } for field in fields]
            dump(package / "form/questions.json", {
                "schema": source_questions["schema"],
                "revision": source_questions["revision"],
                "language": source_questions["language"],
                "fields": runtime_fields,
            })
            # The ordinary RenderPlan describes the existing four capture slots and their
            # independent minimum capture durations. The official montage stays in the
            # separate lossless plan above and is dispatched through the multilayer path.
            cursor = 0
            scenes = []
            for scene in guide["scenes"]:
                duration = scene["secondes"] * 30
                scenes.append({
                    "id": scene["id"],
                    "debut": cursor,
                    "fin": cursor + duration,
                    "capture_min_s": scene["secondes"],
                    "role": scene["titre"],
                })
                cursor += duration
            if cursor != 900:
                raise SystemExit(f"Capture minima no longer cover 900 frames: {cursor}")
            partition = {
                "id": "beaute_t2_capture_contract_v1",
                "template_id": TEMPLATE_ID,
                "version": VERSION,
                "statut": "release_candidate",
                "dimensions": [720, 1280],
                "fps": 30,
                "images": 900,
                "audio_profile": "coiffure-en-etapes",
                "audio": {"include_capture_audio": False},
                "effets": {"type": "coupe_franche"},
                "scenes": scenes,
            }
            (package / "audio").mkdir(parents=True, exist_ok=True)
            shutil.copyfile(MUSIC_BUILD / "catalogue.json", package / "audio/catalogue.json")
            shutil.copyfile(MUSIC_BUILD / "voix.json", package / "audio/voix.json")
            shutil.copyfile(MUSIC_BUILD / "CREDITS.md", package / "audio/CREDITS.md")

            fields = json.loads(src.read("T2/formulaire/questions.json"))["fields"]
            base_keys = [f["id"] for f in fields]
            if base_keys != ["salon", "ville", "contact", "prix"]:
                raise SystemExit(f"T2 official question set changed unexpectedly: {base_keys}")
            editorial = json.loads(src.read("T2/formulaire/habillage.json"))
            variants = editorial["variants"]
            common = editorial["common"]
            windows = []
            for index in range(4):
                windows.append({
                    "champ": f"editorial_intro_{index}",
                    "debut": min(variant["beats"]["intro"][index] for variant in variants.values()),
                    "fin_exclue": common["introEnd"],
                    "debut_par_edition": {key: variant["beats"]["intro"][index] for key, variant in variants.items()},
                    "editions": {key: variant["hook"][index] for key, variant in variants.items()},
                    "entree": "coupe",
                    "y": [1018, 1082, 1138, 1180][index],
                })
            for source_key, end_key, y in (("before", "beforeEnd", 990), ("work", "workEnd", 965),
                                           ("detail", "detailEnd", 965), ("reveal", "revealEnd", 965)):
                windows.append({
                    "champ": f"editorial_{source_key}",
                    "debut": min(variant["beats"][source_key] for variant in variants.values()),
                    "fin_exclue": common[end_key],
                    "debut_par_edition": {key: variant["beats"][source_key] for key, variant in variants.items()},
                    "editions": {key: variant[source_key] for key, variant in variants.items()},
                    "entree": "fondu",
                    "y": y,
                })
            windows.extend([
                {"champ": "editorial_closing", "debut": 735, "fin_exclue": common["end"],
                 "editions": {key: variant["closing"] for key, variant in variants.items()}, "entree": "fondu", "y": 952},
                {"champ": "signature", "debut": 745, "fin_exclue": common["end"], "entree": "fondu", "y": 1030,
                 "separateur": " · "},
                {"champ": "prix", "debut": 753, "fin_exclue": common["end"], "entree": "fondu", "y": 1080,
                 "prefixe_prix_absent": "À partir de", "devise_absente": "FCFA", "grouper_prix": True},
                {"champ": "contact", "debut": 761, "fin_exclue": common["end"], "entree": "fondu", "y": 1132,
                 "sans_prefixe_whatsapp": True},
            ])
            partition["texte"] = {
                "famille": "sans-serif", "graisse": 700, "couleur": "#FFFFFF", "alignement": "centre",
                "taille_px": 44, "largeur_max_px": 650, "interligne_px": 52,
                "y": 1060, "entree_images": editorial["common"]["captionAnimation"]["entryFrames"],
                "sortie_images": editorial["common"]["captionAnimation"]["releaseFrames"],
                "bande_export": {"haut": 850, "hauteur": 390},
                "relief": {"ombre": "rgba(20,17,26,0.76)", "decalage_y_px": 2.4, "flou_px": 6.5,
                           "liseré": "rgba(20,17,26,0.82)", "largeur_trait_px": 2.5},
                "liaison_champs": {"signature": ["salon", "ville"], "contact": ["contact"], "prix": ["prix"]},
                "fenetres": windows,
            }
            dump(package / "montage/partition.json", partition)
            dump(package / "schemas/render-job.json", {
                "$schema": "https://json-schema.org/draft/2020-12/schema",
                "type": "object",
                "required": ["template_id", "template_version", "reponses", "captures"],
                "properties": {
                    "template_id": {"const": TEMPLATE_ID},
                    "template_version": {"const": VERSION},
                    "reponses": {
                        "type": "object",
                        "required": ["salon", "ville", "contact"],
                        "additionalProperties": False,
                        "properties": {key: {"type": "string"} for key in base_keys},
                    },
                    "captures": {
                        "type": "object",
                        "required": ["S1", "S2", "S3", "S4"],
                        "properties": {
                            sid: {"type": "object", "required": ["uri", "validation", "prise", "sha256"], "properties": {
                                "uri": {"const": f"{sid}.mp4"}, "sha256": {"type": "string", "pattern": "^[0-9a-f]{64}$"}
                            }} for sid in ["S1", "S2", "S3", "S4"]
                        },
                    },
                    "ecrans": {"type": "array", "items": {"type": "integer", "enum": list(range(1, 13))}, "minItems": 12, "maxItems": 12},
                },
            })
            dump(package / "form/schema.json", {"required": ["salon", "ville", "contact"]})
            dump(package / "schemas/template.json", {"required": ["template_id", "version", "dimensions", "fps", "images", "scenes"]})
            dump(package / "catalogue/catalogue.json", {
                "entries": [{
                    "template_id": TEMPLATE_ID,
                    "version": VERSION,
                    "titre": "Coiffure en étapes",
                    "secteur": "beaute",
                    "statut": "release_candidate",
                    "duree_s": 30,
                    "format": "720x1280-30fps",
                    "contrat": "montage/partition.json",
                    "plan_multicouche": "ingenierie/plan.json",
                    # Deliberately point at the conventional profile path, which is not
                    # shipped: TemplatePackageLoader then resolves this catalogue through
                    # the sealed internal-library path instead of treating it as a legacy
                    # `audio/profil.json` payload.
                    "audio": "audio/profil.json",
                    "formulaire": "form/questions.json",
                    "cartes": "capture-guide/ecrans.json",
                    "schema_job": "schemas/render-job.json",
                    "schema_template": "schemas/template.json",
                }]
            })
            dump(package / "provenance/source.json", {
                "source_archive": "T2-ingenierie-sans-videos.zip",
                "source_archive_sha256": ARCHIVE_SHA,
                "source_plan_sha256": PLAN_SHA,
                "source_template_id": "COIFFURE-T2",
                "source_revision": "2.0.0-revue.4",
                "runtime_template_id": TEMPLATE_ID,
                "runtime_version": VERSION,
                "capture_media_policy": "real CameraX captures supplied per session; source engineering ZIP deliberately contains no rushes",
                "source_audio_policy": "review_only; never included in rendered audio",
            })

            files = []
            for path in sorted(p for p in package.rglob("*") if p.is_file()):
                data = path.read_bytes()
                files.append({"path": path.relative_to(package).as_posix(), "sha256": digest(data), "bytes": len(data)})
            dump(package / "MANIFEST.json", {
                "schema_version": "1.0.0",
                "package_id": f"{TEMPLATE_ID}-{VERSION}",
                "template_id": TEMPLATE_ID,
                "version": VERSION,
                "genere_le": "reproducible-build",
                "compatible_template_ids": COMPATIBLE_CAPTURE_IDS,
                "files": files,
            })

            DEST.parent.mkdir(parents=True, exist_ok=True)
            with zipfile.ZipFile(DEST, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as out:
                for path in sorted(p for p in package.rglob("*") if p.is_file()):
                    info = zipfile.ZipInfo(path.relative_to(package).as_posix(), date_time=(2020, 1, 1, 0, 0, 0))
                    info.compress_type = zipfile.ZIP_DEFLATED
                    info.external_attr = 0o100644 << 16
                    out.writestr(info, path.read_bytes(), compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)

    print(json.dumps({"package": DEST.relative_to(ROOT).as_posix(), "bytes": DEST.stat().st_size, "sha256": digest(DEST.read_bytes()), "files": len(files), "source_plan_sha256": PLAN_SHA}, indent=2))


if __name__ == "__main__":
    main()
