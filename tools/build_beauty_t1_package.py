#!/usr/bin/env python3
"""Rebuild the single production BEAUTE-T1 1.0.1 package from pinned T1 source fixtures."""
from __future__ import annotations
import hashlib, json, zipfile
from pathlib import Path
from convert_beauty_t1_contract import convert as convert_contract

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "test-fixtures/beauty-t1-source/T1"
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
OUT = ASSETS / "packages/BEAUTE-T1-1.0.1.zip"
OUT_CONTRACT = ROOT / "docs/derived/BEAUTE-T1-1.0.1/montage/contrat-candidat.json"
PKG = "templates/beauty/beauty-t1/"
VERSION = "1.0.1"
SOURCE_SHA256 = {
    "config/t1-beaute.json": "1e0b83c02189ef8df7f0bbcb2d66b6cf7e3702b476f69e73be19343543e88d7d",
    "ingenierie/plan.json": "3fe0735002bdcb2025305322a3a577821e46557d2fd5291fc81075196fc37dc7",
    "ingenierie/manifest-rushs.json": "2c026f43472354ab7b07fee73f4b86d77192c4ea36200fcdc0658efbc99e03a0",
    "ingenierie/afrobeat.json": "f0c03b1ae2979420242b97ba3d3b6068ecaa1baac2043b66e6b87b26ff650302",
    "ingenierie/recette-sonore.json": "89c334f383a057121652d7b0d6b728aafc638381a827cd0cb0e34fa5f4cb0aa1",
    "ingenierie/recette-video.json": "1ca65eca9ad9d2cfcc805bbfadda7572c4c080932b3156bdec195250f06206a1",
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def dump(value) -> bytes:
    return (json.dumps(value, ensure_ascii=False, indent=2) + "\n").encode("utf-8")


def build_files() -> dict[str, bytes]:
    source_bytes = {relative: (SOURCE / relative).read_bytes() for relative in SOURCE_SHA256}
    for relative, expected in SOURCE_SHA256.items():
        actual = sha(source_bytes[relative])
        assert actual == expected, f"Official source SHA-256 changed before conversion: {relative} ({actual})"
    contract_bytes = source_bytes["config/t1-beaute.json"]
    plan_bytes = source_bytes["ingenierie/plan.json"]
    contract = json.loads(contract_bytes)
    plan = json.loads(plan_bytes)
    runtime_contract = convert_contract(contract, plan)
    runtime_contract["source_sha256"] = dict(SOURCE_SHA256)
    runtime_contract_bytes = dump(runtime_contract)
    catalogue = json.loads((SOURCE / "ingenierie/afrobeat.json").read_text())
    recipe = json.loads((SOURCE / "ingenierie/recette-sonore.json").read_text())
    media_hashes = json.loads((SOURCE / "ingenierie/media-hashes.json").read_text())
    android_audio = json.loads((ROOT / "tools/beauty_t1_android_audio_v1.json").read_text())
    assert contract["template_id"] == "T1_BEAUTE" and contract["version"] == VERSION
    assert contract["technical_renderer_id"] == "T2"
    assert plan["template_id"] == "T2" and plan["version"] == VERSION
    assert len(plan["shots"]) == 12 and len(plan["cuts"]) == 11
    assert [x["id"] for x in catalogue["pistes"]] == ["fma-279236", "fma-279237", "fma-279239", "fma-265362"]
    recipe_by_id = {row["id"]: row for row in recipe["pistes"]}
    proof_by_id = {row["id"]: row for row in media_hashes["files"]}
    adaptation_tracks = android_audio["tracks"]
    assert android_audio["schema"] == "vv.android.beaute.t1.audio-adaptation/1"
    assert android_audio["template_id"] == "BEAUTE-T1" and android_audio["package_version"] == VERSION
    assert android_audio["source_policy"] == {
        "enabled": False, "policy": "no_stream", "source_file": "ingenierie/plan.json",
        "source_is_preserved_verbatim": True
    }
    assert [row["id"] for row in adaptation_tracks] == [row["id"] for row in catalogue["pistes"]]
    for index, (track, recipe_row) in enumerate(zip(catalogue["pistes"], recipe["pistes"])):
        adapted = adaptation_tracks[index]
        assert adapted["id"] == track["id"] == recipe_row["id"]
        assert adapted["source_sha256"] == track["sha256"] == recipe_row["source_sha256"]
        assert adapted["source_start_sec"] == recipe_row["debut_s"]
        assert adapted["duration_sec"] == recipe_row["duree_s"] == 30.0
        assert adapted["target_lufs_i"] == recipe_row["lufs_i"]
        assert adapted["true_peak_dbtp"] == recipe_row["dbtp"]

    audio_tracks = []
    for track, adapted in zip(catalogue["pistes"], adaptation_tracks):
        recipe_row = recipe_by_id[track["id"]]
        audio_tracks.append({
            "numero": adapted["numero"], "id": track["id"],
            "titre": track["titre"], "artiste": track["auteur"],
            "page": track["source"], "source_mp3": track["fichier"],
            "source_sha256": adapted["source_sha256"],
            "source_debut_s": adapted["source_start_sec"],
            "fade_in_ms": adapted["fade_in_ms"], "fade_out_ms": adapted["fade_out_ms"],
            "duree_s": adapted["duration_sec"],
            "target_lufs_i": adapted["target_lufs_i"],
            "true_peak_dbtp": adapted["true_peak_dbtp"],
            "lufs_source": None,
            "licence": "CC BY 4.0",
            "licence_url": track["licence"],
            "attribution": recipe_row["attribution"],
            "content_id": "non-verifie",
            "depart_original": recipe_row["depart_original"]
        })
    audio_catalogue = {
        "schema_version": "1.0.0", "pack_version": VERSION,
        "adaptation_schema": android_audio["schema"],
        "adaptation_version": android_audio["adaptation_version"],
        "source_audio_policy": android_audio["source_policy"],
        "audio_profile": android_audio["audio_profile"],
        "rotation": "cycle_4_apres_succes",
        "approbation": "Sélection des quatre fonds approuvée par le fondateur; Content ID non vérifié.",
        "attribution_generale": android_audio["attribution"],
        "pistes": [{
            "numero": row["numero"], "id": row["id"], "titre": row["titre"],
            "artiste": row["artiste"], "page": row["page"], "source": row["page"],
            "source_mp3": row["source_mp3"], "sha256": row["source_sha256"],
            "licence": row["licence"],
            "source_debut_s": row["source_debut_s"],
            "fade_in_ms": row["fade_in_ms"], "fade_out_ms": row["fade_out_ms"],
            "duree_s": row["duree_s"], "target_lufs_i": row["target_lufs_i"],
            "true_peak_dbtp": row["true_peak_dbtp"], "licence_affichee": row["licence"],
            "licence_url": row["licence_url"], "credit": row["attribution"],
            "content_id": row["content_id"], "depart_original": row["depart_original"]
        } for row in audio_tracks],
        "mix": android_audio["mix"]
    }
    audio_voices = {
        "schema_version": "1.0.0", "voice_mode": "merchant_captured_scene_audio_only",
        "synthetic_voice": False,
        "clips": [{"scene": f"S{i}", "source": "captured_scene_audio"} for i in range(1, 5)],
        "mix": {
            "music_open_gain_db": android_audio["mix"]["music_open_gain_db"],
            "music_under_voice_gain_db": android_audio["mix"]["music_under_voice_gain_db"],
            "duck_attack_ms": android_audio["mix"]["duck_attack_ms"],
            "duck_release_ms": android_audio["mix"]["duck_release_ms"],
            "duck_attack_curve": android_audio["mix"]["duck_attack_curve"],
            "duck_release_curve": android_audio["mix"]["duck_release_curve"],
            "voice_gain_db": android_audio["mix"]["voice_gain_db"],
            "music_fade_out_ms": android_audio["mix"]["music_fade_out_ms"],
            "master_target_lufs": -20.0,
            "master_true_peak_dbtp_max": android_audio["mix"]["master_true_peak_ceiling_dbtp"],
            "delivery_audio": android_audio["mix"]["delivery_audio"]
        },
        "gates": {"exact_music_variant_count": 4, "duration_s": 30.0, "content_id": "non-verifie"}
    }

    files: dict[str, bytes] = {
        "catalogue/catalogue.json": dump({
            "schema_version": "1.0.0",
            "entries": [{
                "template_id": "BEAUTE-T1", "version": VERSION,
                "secteur": "Beauté", "titre": "Ma vidéo beauté", "statut": "production",
                "duree_s": 30.0, "format": "9:16",
                "contrat": "templates/beauty/beauty-t1/montage/contrat-candidat.json",
                "audio_profile": android_audio["audio_profile"],
                "formulaire": "templates/beauty/beauty-t1/form/questions.json",
                "cartes": "templates/beauty/beauty-t1/capture-guide/ecrans.json",
                "schema_job": "templates/beauty/beauty-t1/schemas/render-job.json",
                "validation": "approvals/validation.json",
                "tag": "beaute-t1-universel-v1.0.1"
            }]
        }),
        # Immutable source artifacts stay byte-for-byte intact; Android reads only
        # the derived common candidate contract below.
        "config/t1-beaute.json": contract_bytes,
        "ingenierie/plan.json": plan_bytes,
        "templates/beauty/beauty-t1/montage/contrat-candidat.json": runtime_contract_bytes,
        "ingenierie/afrobeat.json": source_bytes["ingenierie/afrobeat.json"],
        "ingenierie/recette-sonore.json": source_bytes["ingenierie/recette-sonore.json"],
        "ingenierie/manifest-rushs.json": source_bytes["ingenierie/manifest-rushs.json"],
        "ingenierie/recette-video.json": source_bytes["ingenierie/recette-video.json"],
        "ingenierie/media-hashes.json": (SOURCE / "ingenierie/media-hashes.json").read_bytes(),
        "ingenierie/android-audio-adaptation-v1.json": dump(android_audio),
        "audio/catalogue.json": dump(audio_catalogue),
        "audio/voix.json": dump(audio_voices),
    }

    fields = contract["merchant_input"]["fields"]
    files["templates/beauty/beauty-t1/form/questions.json"] = dump({
        "titre": "Informations de ton activité",
        "champs": [{
            "cle": f["id"], "question": f["question"], "exemple": f["example"],
            "obligatoire": f["required"], "type": "telephone" if f["type"] == "tel" else "texte"
        } for f in fields]
    })
    files["templates/beauty/beauty-t1/form/schema.json"] = dump({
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
    files["templates/beauty/beauty-t1/capture-guide/ecrans.json"] = dump(screen_rows)

    captures = {f"S{i}": {
        "type": "object", "required": ["uri", "sha256"],
        "properties": {
            "uri": {"const": f"S{i}.mp4"},
            "sha256": {"type": "string", "pattern": "^[0-9a-f]{64}$"},
            "validation": {"const": "C"}, "prise": {"const": 1}
        }
    } for i in range(1, 5)}
    screen_enum = list(range(1, 13))
    files["templates/beauty/beauty-t1/schemas/render-job.json"] = dump({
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
    files["templates/beauty/beauty-t1/schemas/template.json"] = dump({
        "type": "object",
        # This schema validates the derived shared-runtime contract, not the
        # source-side web template document (which remains preserved verbatim).
        "required": ["id", "template_id", "version", "schema_version", "scenes", "plans", "raccords", "calques", "audio_profile"]
    })
    files["templates/beauty/beauty-t1/schemas/render-result.json"] = dump({
        "type": "object", "required": ["template_id", "template_version", "output", "sha256"],
        "properties": {"template_id": {"const": "BEAUTE-T1"}, "template_version": {"const": VERSION}}
    })
    files["approvals/validation.json"] = dump({
        "template_id": "BEAUTE-T1", "version": VERSION,
        "decision": "android-audio-adaptation-v1; founder-approved four-track cycle",
        "audio_policy": "Web source remains no_stream; Android adapter activates the isolated FMA music profile",
        "audio_profile": android_audio["audio_profile"],
        "music_ids": [row["id"] for row in audio_tracks],
        "content_id": "non-verifie"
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
        # Keep the complete, hash-verified source masters in the engineering fixture tree,
        # but package only their provenance. They are explicitly not runtime music inputs.
        media_catalog.append({
            "id": track_id, "titre": track["titre"], "auteur": track["auteur"],
            "source": track["source"], "licence": track["licence"],
            "content_id": track["content_id"], "sha256": expected["sha256"],
            "bytes": expected["bytes"],
            "source_file": f"test-fixtures/beauty-t1-source/T1/media/afrobeat/{track_id}.mp4",
            "usage": "reference_only_no_stream", "video_sha256": recipe_row["video_sha256"]
        })
    files["audio/catalogue-reference.json"] = dump({
        "schema": "vitrine.beaute.t1.music-reference/1",
        "template_id": "BEAUTE-T1", "version": VERSION,
        "status": "provenance metadata only; source MP4 masters stay in engineering fixtures; playable FMA audio is declared separately; Content ID remains unverified",
        "rotation_enabled": False, "render_policy": "reference_only_not_a_music_source",
        "media_embedded": False,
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
        files[f"templates/beauty/beauty-t1/assets/fonts/{name}"] = data

    # The runtime contract's font digests must match the archived font payloads.
    for name, expected in runtime_contract["font_hashes"].items():
        font_path = f"templates/beauty/beauty-t1/assets/fonts/{name}"
        assert sha(files[font_path]) == expected, f"Runtime contract font hash mismatch: {name}"

    # Re-hash all official sources after derivation and confirm byte-for-byte copies.
    for relative, expected in SOURCE_SHA256.items():
        original = (SOURCE / relative).read_bytes()
        assert sha(original) == expected, f"Official source SHA-256 changed during conversion: {relative}"
        assert files[relative] == original, f"Official source bytes changed in package: {relative}"
    return files


def write_package(files: dict[str, bytes]) -> None:
    manifest = {
        "template_id": "BEAUTE-T1", "version": VERSION,
        "schema_version": "1.0.0", "package_id": f"BEAUTE-T1-{VERSION}",
        "runtime_bundle": True, "production_only": True,
        "compatible_template_ids": ["BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"],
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
    contract_path = "templates/beauty/beauty-t1/montage/contrat-candidat.json"
    OUT_CONTRACT.parent.mkdir(parents=True, exist_ok=True)
    OUT_CONTRACT.write_bytes(files[contract_path])
    print(f"created {OUT.relative_to(ROOT)} ({OUT.stat().st_size} bytes, {len(files)} verified files)")
    print(f"contract {OUT_CONTRACT.relative_to(ROOT)} ({OUT_CONTRACT.stat().st_size} bytes)")
    print(f"sha256 {sha(OUT.read_bytes())}")

if __name__ == "__main__":
    main()
