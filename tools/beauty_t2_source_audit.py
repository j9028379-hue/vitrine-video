#!/usr/bin/env python3
"""Verify the pinned Beauté T2 source and emit a lossless montage-layer matrix.

This is an intake/provenance check, not proof that Android can render the plan.
It intentionally reads the immutable engineering archive and never rewrites it.
"""
from __future__ import annotations

import argparse
import csv
import hashlib
import json
from pathlib import Path, PurePosixPath
import sys
import zipfile

ARCHIVE_SHA256 = "8a9beca158f539e98bb8270ad9ec8d7e15a2e6f06de2a3d95e8fec94196145e6"
PLAN_SHA256 = "a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d"
EXPECTED_AUDIO = {
    "A": ("fma-279239", "fonds/A.m4a", "e6c9f21e2d9dd3b66156197eb491f6a3767e7597f0f49abc38e3662827865c0e"),
    "B": ("fma-277070", "fonds/B.m4a", "6a05fe7670a0f8c32c3aa07e6ea00a13198a1bdeffbfbdbbfc8925a3d6b09fe9"),
    "C": ("fma-228953", "fonds/C.m4a", "592680399f40d785ea70649838612ea4343b6cd24c1dc14ed2051d943a9a7f25"),
    "D": ("fma-224058", "fonds/D.m4a", "92b80ae9456c2d7793abbdf383e584166c9ebaf207c8830fc45c752e617bcdac"),
}
REQUIRED = (
    "T2/config/template.json",
    "T2/ingenierie/plan.json",
    "T2/capture/guide.json",
    "T2/formulaire/questions.json",
    "T2/audio/music/catalogue.json",
    "T2/audio/music/CREDITS.md",
    "T2/musique-commune-partenaire/ETAT-INTEGRATION.md",
)


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def parse_json(archive: zipfile.ZipFile, path: str) -> tuple[dict, bytes]:
    try:
        data = archive.read(path)
    except KeyError as exc:
        raise ValueError(f"Source obligatoire absente: {path}") from exc
    try:
        obj = json.loads(data)
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        raise ValueError(f"JSON source invalide: {path}: {exc}") from exc
    if not isinstance(obj, dict):
        raise ValueError(f"Objet JSON attendu: {path}")
    return obj, data


def audit(source: Path) -> tuple[dict, list[dict]]:
    archive_bytes = source.read_bytes()
    actual_archive_hash = sha256(archive_bytes)
    if actual_archive_hash != ARCHIVE_SHA256:
        raise ValueError(f"SHA-256 archive mismatch: {actual_archive_hash}")
    if len(archive_bytes) != 9_166_267:
        raise ValueError(f"Archive byte length mismatch: {len(archive_bytes)}")

    with zipfile.ZipFile(source) as zf:
        names = set(zf.namelist())
        unsafe = [n for n in names if PurePosixPath(n).is_absolute() or ".." in PurePosixPath(n).parts]
        if unsafe:
            raise ValueError(f"Chemin ZIP non sûr: {unsafe[0]}")
        missing = sorted(set(REQUIRED) - names)
        if missing:
            raise ValueError(f"Entrées sources absentes: {', '.join(missing)}")

        template, _ = parse_json(zf, "T2/config/template.json")
        plan, plan_bytes = parse_json(zf, "T2/ingenierie/plan.json")
        guide, _ = parse_json(zf, "T2/capture/guide.json")
        questions, _ = parse_json(zf, "T2/formulaire/questions.json")
        catalogue, _ = parse_json(zf, "T2/audio/music/catalogue.json")
        declared_plan_hash = template.get("base", {}).get("plan_sha256")
        actual_plan_hash = sha256(plan_bytes)
        if actual_plan_hash != PLAN_SHA256 or declared_plan_hash != PLAN_SHA256:
            raise ValueError(f"Plan hash mismatch: actual={actual_plan_hash}; declared={declared_plan_hash}")
        if template.get("template_id") != "COIFFURE-T2" or template.get("version") != "2.0.4-rc.1":
            raise ValueError("Identité/version source inattendue")
        if plan.get("schema") != "vv.coiffure.plan/3":
            raise ValueError(f"Schéma source inattendu: {plan.get('schema')}")
        if (plan.get("width"), plan.get("height"), plan.get("fps"), plan.get("frames")) != (720, 1280, 30, 900):
            raise ValueError("Format vidéo source inattendu")
        if catalogue.get("audio_profile") != "coiffure-en-etapes" or catalogue.get("version") != "1.0.0":
            raise ValueError("Profil/version du catalogue musical inattendu")

        tracks = {t.get("id"): t for t in catalogue.get("tracks", [])}
        if set(tracks) != set(EXPECTED_AUDIO):
            raise ValueError(f"Pistes actives inattendues: {sorted(tracks)}")
        for track_id, (source_id, relpath, expected_hash) in EXPECTED_AUDIO.items():
            track = tracks[track_id]
            if track.get("track_id") != source_id or track.get("path") != relpath or track.get("sha256") != expected_hash:
                raise ValueError(f"Métadonnées source inattendues pour la piste {track_id}")
            data = zf.read(f"T2/audio/music/{relpath}")
            if len(data) != track.get("bytes") or sha256(data) != expected_hash:
                raise ValueError(f"Ressource audio invalide pour la piste {track_id}")

        shots = plan.get("shots", [])
        layers = [(shot, i, layer) for shot in shots for i, layer in enumerate(shot.get("layers", []))]
        if len(shots) != 18 or len(layers) != 23 or len(plan.get("impacts", [])) != 7:
            raise ValueError(f"Topologie source inattendue: {len(shots)} segments, {len(layers)} couches, {len(plan.get('impacts', []))} impacts")
        if [s.get("id") for s in shots] != [
            "accroche-texture", "accroche-profil", "avant-volume", "avant-separation",
            "geste-ensemble", "geste-doigts", "geste-profil", "geste-en-cadres",
            "detail-plein-cadre", "detail-raies", "detail-pointes", "travail-vers-resultat",
            "resultat-dos", "resultat-profil", "resultat-compare", "resultat-contours",
            "resultat-porte", "resultat-final",
        ]:
            raise ValueError("Ordre/identifiants source des segments modifiés")
        scenes = guide.get("scenes", [])
        if [s.get("id") for s in scenes] != ["S1", "S2", "S3", "S4"]:
            raise ValueError("Le guide doit conserver les quatre scènes source")
        if template.get("capture", {}).get("source_audio") != "review_only":
            raise ValueError("La politique source_audio doit rester review_only")
        field_ids = [f.get("id") for f in questions.get("fields", [])]
        if field_ids != ["salon", "ville", "contact", "prix"]:
            raise ValueError(f"Questions commerciales inattendues: {field_ids}")
        if [f.get("required") for f in questions["fields"]] != [True, True, True, False]:
            raise ValueError("Statuts obligatoire/facultatif du formulaire modifiés")

        matrix = []
        for shot in shots:
            for index, layer in enumerate(shot.get("layers", [])):
                reuse = layer.get("reuse")
                rect = layer.get("rect", [])
                matrix.append({
                    "segment_id": shot["id"],
                    "segment_in_frame": shot["in"],
                    "segment_out_frame_exclusive": shot["out"],
                    "layer_index": index,
                    "source_scene": layer["scene"],
                    "source_from_frame": layer["from"],
                    "source_rate": layer["rate"],
                    "anchor": json.dumps(layer.get("anchor"), separators=(",", ":")),
                    "zoom": json.dumps(layer.get("zoom"), separators=(",", ":")),
                    "conditional_window": json.dumps(layer.get("when"), separators=(",", ":")) if "when" in layer else "",
                    "rect_keyframes": json.dumps(rect, separators=(",", ":")),
                    "reuse_source": json.dumps(reuse, separators=(",", ":"), ensure_ascii=False) if reuse else "",
                    "source_layer_json": json.dumps(layer, separators=(",", ":"), ensure_ascii=False),
                })

    result = {
        "archive_sha256": actual_archive_hash,
        "archive_bytes": len(archive_bytes),
        "source_template_id": template["template_id"],
        "source_version": template["version"],
        "runtime_target_id": "BEAUTE-T2",
        "plan_schema": plan["schema"],
        "plan_sha256": actual_plan_hash,
        "width": plan["width"], "height": plan["height"], "fps": plan["fps"], "frames": plan["frames"],
        "scene_count": len(plan["scenes"]), "segment_count": len(shots), "layer_count": len(layers),
        "impact_count": len(plan["impacts"]),
        "capture_source_audio": template["capture"]["source_audio"],
        "audio_profile": catalogue["audio_profile"], "audio_catalogue_version": catalogue["version"],
        "active_audio_ids": [tracks[k]["track_id"] for k in "ABCD"],
        "question_ids": field_ids,
        "note": "Provenance and lossless source inventory only; this does not assert Android runtime compatibility or rendering.",
    }
    return result, matrix


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path, nargs="?", default=Path("integration-sources/beauty-t2/T2-ingenierie-sans-videos.zip"))
    parser.add_argument("--out", type=Path, help="Directory for deterministic JSON/CSV evidence")
    args = parser.parse_args()
    try:
        summary, matrix = audit(args.source)
        if args.out:
            args.out.mkdir(parents=True, exist_ok=True)
            (args.out / "BEAUTE_T2_SOURCE_AUDIT.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
            with (args.out / "BEAUTE_T2_SOURCE_LAYER_MATRIX.csv").open("w", encoding="utf-8", newline="") as stream:
                writer = csv.DictWriter(stream, fieldnames=list(matrix[0]))
                writer.writeheader(); writer.writerows(matrix)
        print(json.dumps(summary, ensure_ascii=False, indent=2))
    except (OSError, zipfile.BadZipFile, ValueError, KeyError) as exc:
        print(f"BEAUTE-T2 source audit failed: {exc}", file=sys.stderr)
        return 1
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
