#!/usr/bin/env python3
"""Rebuild the single production BEAUTE-T1 1.0.1 package from pinned T1 source fixtures."""
from __future__ import annotations
import hashlib, json, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "test-fixtures/beauty-t1-source/T1"
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
OUT = ASSETS / "packages/BEAUTE-T1-1.0.1.zip"
PKG = "templates/beauty/beauty-t1/"
VERSION = "1.0.1"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def dump(value) -> bytes:
    return (json.dumps(value, ensure_ascii=False, indent=2) + "\n").encode("utf-8")


def build_files() -> dict[str, bytes]:
    contract_bytes = (SOURCE / "config/t1-beaute.json").read_bytes()
    plan_bytes = (SOURCE / "ingenierie/plan.json").read_bytes()
    contract = json.loads(contract_bytes)
    plan = json.loads(plan_bytes)
    catalogue = json.loads((SOURCE / "ingenierie/afrobeat.json").read_text())
    recipe = json.loads((SOURCE / "ingenierie/recette-sonore.json").read_text())
    media_hashes = json.loads((SOURCE / "ingenierie/media-hashes.json").read_text())
    assert contract["template_id"] == "T1_BEAUTE" and contract["version"] == VERSION
    assert contract["technical_renderer_id"] == "T2"
    assert plan["template_id"] == "T2" and plan["version"] == VERSION
    assert len(plan["shots"]) == 12 and len(plan["cuts"]) == 11
    assert [x["id"] for x in catalogue["pistes"]] == ["fma-279236", "fma-279237", "fma-279239", "fma-265362"]
    recipe_by_id = {row["id"]: row for row in recipe["pistes"]}
    proof_by_id = {row["id"]: row for row in media_hashes["files"]}

    files: dict[str, bytes] = {
        "catalogue/catalogue.json": dump({
            "schema_version": "1.0.0",
            "entries": [{
                "template_id": "BEAUTE-T1", "version": VERSION,
                "secteur": "Beauté", "titre": "Ma vidéo beauté", "statut": "production",
                "duree_s": 30.0, "format": "9:16",
                "contrat": "config/t1-beaute.json",
                "audio": "audio/profil.json",
                "formulaire": "form/questions.json",
                "cartes": "capture-guide/ecrans.json",
                "schema_job": "schemas/render-job.json",
                "validation": "approvals/validation.json",
                "tag": "beaute-t1-universel-v1.0.1"
            }]
        }),
        "config/t1-beaute.json": contract_bytes,
        "ingenierie/plan.json": plan_bytes,
        "ingenierie/afrobeat.json": (SOURCE / "ingenierie/afrobeat.json").read_bytes(),
        "ingenierie/recette-sonore.json": (SOURCE / "ingenierie/recette-sonore.json").read_bytes(),
        "ingenierie/media-hashes.json": (SOURCE / "ingenierie/media-hashes.json").read_bytes(),
    }

    fields = contract["merchant_input"]["fields"]
    files["form/questions.json"] = dump({
        "titre": "Informations de ton activité",
        "champs": [{
            "cle": f["id"], "question": f["question"], "exemple": f["example"],
            "obligatoire": f["required"], "type": "telephone" if f["type"] == "tel" else "texte"
        } for f in fields]
    })
    files["form/schema.json"] = dump({
        "type": "object", "additionalProperties": False,
        "required": [f["id"] for f in fields if f["required"]],
        "properties": {f["id"]: {"type": "string"} for f in fields}
    })

    guide_scenes = contract["capture"]["scenes"]
    screen_rows = []
    for screen in contract["capture"]["screens"]:
        # Direct ordinal-to-scene mapping is stable for the official 12-state A/B/C graph.
        scene_index = (screen["ordinal"] - 1) // 3
        scene = guide_scenes[scene_index]
        state = {"A_GUIDE": "guide", "B_RECORDING": "enregistrement", "C_REVIEW": "verification"}[screen["state"]]
        row = {
            "scene": scene["id"], "scene_id": scene["id"], "etat": state,
            "numero": screen["ordinal"], "duree_s": scene["secondes"], "titre": scene["titre"],
            "indication": scene["consigne"], "question_relecture": scene["question_relecture"],
            "exemple": scene["example"],
            "blocs": {
                "CE QUE TU VAS FILMER": scene["consigne"],
                "À FILMER": scene["a_filmer"], "À ÉVITER": scene["a_eviter"]
            }
        }
        screen_rows.append(row)
    files["capture-guide/ecrans.json"] = dump(screen_rows)

    captures = {f"S{i}": {
        "type": "object", "required": ["uri", "sha256"],
        "properties": {
            "uri": {"const": f"S{i}.mp4"},
            "sha256": {"type": "string", "pattern": "^[0-9a-f]{64}$"},
            "validation": {"const": "C"}, "prise": {"const": 1}
        }
    } for i in range(1, 5)}
    screen_enum = list(range(1, 13))
    files["schemas/render-job.json"] = dump({
        "type": "object",
        "required": ["template_id", "template_version", "merchant_payload", "captures", "ecrans"],
        "properties": {
            "template_id": {"const": "BEAUTE-T1"},
            "template_version": {"const": VERSION},
            "merchant_payload": {
                "type": "object", "additionalProperties": False,
                "required": [f["id"] for f in fields if f["required"]],
                "properties": {f["id"]: {"type": "string"} for f in fields}
            },
            "captures": {"type": "object", "required": ["S1", "S2", "S3", "S4"], "properties": captures},
            "ecrans": {"type": "array", "minItems": 12, "maxItems": 12,
                "items": {"type": "integer", "enum": screen_enum}}
        }
    })
    files["schemas/template.json"] = dump({
        "type": "object",
        "required": ["schema", "template_id", "version", "merchant_input", "capture", "renderer"]
    })
    files["schemas/render-result.json"] = dump({
        "type": "object", "required": ["template_id", "template_version", "output", "sha256"],
        "properties": {"template_id": {"const": "BEAUTE-T1"}, "template_version": {"const": VERSION}}
    })
    files["approvals/validation.json"] = dump({
        "template_id": "BEAUTE-T1", "version": VERSION,
        "decision": "integration-package; render-validation-pending",
        "audio_policy": "no_stream; reference catalogue retained; no musical final asserted"
    })

    media_catalog = []
    for track in catalogue["pistes"]:
        track_id = track["id"]
        source_media = SOURCE / "media/afrobeat" / f"{track_id}.mp4"
        raw = source_media.read_bytes()
        expected = proof_by_id[track_id]
        recipe_row = recipe_by_id[track_id]
        assert len(raw) == expected["bytes"] == source_media.stat().st_size
        assert sha(raw) == expected["sha256"] == recipe_row["video_sha256"]
        assert track["licence"] == expected["license"] == "https://creativecommons.org/licenses/by/4.0/"
        assert track["content_id"] == expected["content_id"] == "non-verifie"
        rel = f"audio/reference/{track_id}.mp4"
        files[rel] = raw
        media_catalog.append({
            "id": track_id, "titre": track["titre"], "auteur": track["auteur"],
            "source": track["source"], "licence": track["licence"],
            "content_id": track["content_id"], "sha256": expected["sha256"],
            "bytes": expected["bytes"], "resource": rel,
            "usage": "reference_only_no_stream", "video_sha256": recipe_row["video_sha256"]
        })
    files["audio/catalogue-reference.json"] = dump({
        "schema": "vitrine.beaute.t1.music-reference/1",
        "template_id": "BEAUTE-T1", "version": VERSION,
        "status": "source catalogue retained; Content ID remains unverified",
        "rotation_enabled": False, "render_policy": "no_stream",
        "tracks": media_catalog
    })

    fonts = SOURCE / "assets/fonts-t2"
    font_hashes = {
        "DMSerifDisplay-Regular.ttf": "8cc3643535edf039aa5d95440a8542735e9197e4f4b8d9303e980fefbf5ab616",
        "PinyonScript-Regular.ttf": "4aab130a6ed27f8b8117738c84a5602edf9300cdcc0651a9a65bf96f451ac29a",
        "PlusJakartaSans-Variable.ttf": "89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8",
    }
    for name in [
        "DMSerifDisplay-Regular.ttf", "PinyonScript-Regular.ttf", "PlusJakartaSans-Variable.ttf",
        "OFL-dmserifdisplay.txt", "OFL-pinyonscript.txt", "OFL-PlusJakartaSans.txt"
    ]:
        data = (fonts / name).read_bytes()
        if name in font_hashes:
            assert sha(data) == font_hashes[name], f"Font integrity failure: {name}"
        files[f"assets/fonts/{name}"] = data

    # The source contract + historical Web plan stay byte-for-byte unchanged.
    assert files["config/t1-beaute.json"] == (SOURCE / "config/t1-beaute.json").read_bytes()
    assert files["ingenierie/plan.json"] == (SOURCE / "ingenierie/plan.json").read_bytes()
    return files


def write_package(files: dict[str, bytes]) -> None:
    manifest = {
        "template_id": "BEAUTE-T1", "version": VERSION,
        "schema_version": "1.0.0", "package_id": f"BEAUTE-T1-{VERSION}",
        "runtime_bundle": True, "production_only": True,
        "source_identity": "T1_BEAUTE; historical technical_renderer_id T2; isolated Android package ID BEAUTE-T1",
        "files": [{"path": p, "role": "runtime contract, source plan, licensed font, music reference, or schema",
                   "bytes": len(data), "sha256": sha(data)} for p, data in sorted(files.items())]
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        for path, data in sorted(files.items()):
            info = zipfile.ZipInfo(path, date_time=(2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            zf.writestr(info, data)
        info = zipfile.ZipInfo("MANIFEST.json", date_time=(2026, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        info.external_attr = 0o644 << 16
        zf.writestr(info, dump(manifest))


def main() -> None:
    files = build_files()
    write_package(files)
    print(f"created {OUT.relative_to(ROOT)} ({OUT.stat().st_size} bytes, {len(files)} verified files)")
    print(f"sha256 {sha(OUT.read_bytes())}")

if __name__ == "__main__":
    main()
