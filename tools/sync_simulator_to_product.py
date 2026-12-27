#!/usr/bin/env python3
"""Synchronise les ressources embarquées du simulateur avec le produit V17.

La source runtime est ``sync_mockup_to_product.expected()`` : elle applique les
adaptations techniques validées du produit (MP3 de renouvellement, retrait des
scripts de démonstration, etc.). Les 17 clips ``__final`` et les trois pages de
démonstration déjà présentes dans le simulateur sont conservés explicitement.

Usage :
    python3 tools/sync_simulator_to_product.py --check
    python3 tools/sync_simulator_to_product.py --output /tmp/simulator.html
    python3 tools/sync_simulator_to_product.py

Les blocs JSON ``vf``/``data`` et les blocs binaires ``b<id>`` sont réécrits
uniquement lorsque leur source canonique change. Les miniatures ``imgs``, les
sections dérivées/packages (dont le diff T1) et le code du simulateur restent
intacts. Une divergence de lignes CSV non réconciliable arrête la génération.
"""
from __future__ import annotations

import argparse
import base64
import csv
import hashlib
import json
import os
import re
import sys
import tempfile
from collections import defaultdict
from pathlib import Path

from sync_mockup_to_product import DST, SRC, expected, extras

ROOT = Path(__file__).resolve().parents[1]
WIRING = ROOT / "docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP"
SIMULATOR = WIRING / "VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html"
CONTRACT = WIRING / "VITRINE_VIDEO_V17_INTEGRATION_CONTRACT.json"
CONTROL_CSV = WIRING / "VITRINE_VIDEO_V17_SCREEN_CONTROL_WIRING.csv"
BACKLOG = WIRING / "VITRINE_VIDEO_V17_ANDROID_CORRECTION_BACKLOG.json"
DECISIONS = WIRING / "15_CONTRADICTIONS_OPEN_DECISIONS.json"
SOURCE_PREFIX = "docs/engineering-archive/VITRINE_VIDEO_V17/"

# Ces pages sont volontairement absentes du produit, mais restent des pages de
# démonstration du simulateur. Leur contenu vient de la maquette validée.
ARCHIVE_PAGES = {
    "previsualisation/index.html",
    "scenes/index.html",
    "suite/exemple-questions-orange.html",
}

# Les masters WAV restent dans la maquette, mais le produit et le simulateur
# utilisent les deux MP3 approuvés. Ne pas conserver ces entrées en orphelines.
RETIRED = {
    "renouvellement/assets/voix-renouvellement-en-validee.wav",
    "renouvellement/assets/voix-renouvellement-plus-forte.wav",
}

VF_RE = re.compile(rb'<script type="application/json" id="vf">(.*?)</script>', re.S)
DATA_RE = re.compile(rb'<script type="application/json" id="data">(.*?)</script>', re.S)
BLOB_RE = re.compile(rb'<script type="text/plain" id="b(\d+)">([^<]*)</script>', re.S)

MIME_BY_SUFFIX = {
    ".css": "text/css",
    ".html": "text/html",
    ".js": "text/javascript",
    ".json": "application/json",
    ".txt": "text/plain",
    ".svg": "image/svg+xml",
    ".png": "image/png",
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
    ".webp": "image/webp",
    ".woff": "font/woff",
    ".woff2": "font/woff2",
    ".mp3": "audio/mpeg",
    ".wav": "audio/wav",
    ".mp4": "video/mp4",
    ".webm": "video/webm",
}


class SyncError(RuntimeError):
    pass


def one_match(pattern: re.Pattern[bytes], content: bytes, label: str) -> re.Match[bytes]:
    matches = list(pattern.finditer(content))
    if len(matches) != 1:
        raise SyncError(f"SIMULATOR_{label}_COUNT:{len(matches)}")
    return matches[0]


def mime_for(path: str) -> str:
    suffix = Path(path).suffix.lower()
    if suffix not in MIME_BY_SUFFIX:
        raise SyncError(f"SIMULATOR_UNKNOWN_MIME:{path}")
    return MIME_BY_SUFFIX[suffix]


def content_key(mime: str, data: bytes) -> tuple[str, str]:
    return mime, hashlib.sha256(data).hexdigest()


def read_js_object(path: Path, variable: str) -> dict:
    """Read the JSON literal assigned to a window global without executing JS."""
    text = path.read_text(encoding="utf-8")
    marker = "window." + variable
    at = text.find(marker)
    if at < 0:
        raise SyncError(f"JS_GLOBAL_MISSING:{path}:{variable}")
    equals = text.find("=", at + len(marker))
    if equals < 0:
        raise SyncError(f"JS_ASSIGNMENT_MISSING:{path}:{variable}")
    try:
        value, _ = json.JSONDecoder().raw_decode(text[equals + 1:].lstrip())
    except (ValueError, IndexError) as exc:
        raise SyncError(f"JS_JSON_INVALID:{path}:{variable}:{exc}") from exc
    if not isinstance(value, dict):
        raise SyncError(f"JS_GLOBAL_NOT_OBJECT:{path}:{variable}")
    return value


def product_datasets() -> dict[str, dict]:
    scene_data = read_js_object(DST / "scenes/donnees-scenes.js", "vitrineSceneData")
    questions = read_js_object(DST / "suite/questions-v10.js", "vitrineQuestionsV10")
    return {
        "ms": scene_data["scenes"],
        "mv": scene_data["videos"],
        "ma": scene_data["audios"],
        "mq": questions,
    }


def desired_data(old: dict) -> tuple[dict, list[str]]:
    """Rebuild only data sections with an explicit canonical source.

    ``keys``, ``imgs``, package screenshots and the T1 ``pkgcat``/``pkgs``
    sections are deliberately not part of this function. Existing row hotspot
    metadata (``hs``, ``dom``, ``route2``) is preserved; CSV fields are updated
    in place so those navigation aids cannot be silently discarded.
    """
    contract = json.loads(CONTRACT.read_text(encoding="utf-8"))
    datasets = product_datasets()
    desired = dict(old)
    changed: list[str] = []

    def put(key: str, value) -> None:
        if desired.get(key) != value:
            desired[key] = value
            changed.append(key)

    screen_fields = ("screenId", "screenNameFR", "screenNameEN", "route", "sourcePath", "controlCount", "status")
    screens = []
    for screen in contract["screen_catalog"]:
        item = {key: screen.get(key) for key in screen_fields}
        item["sourcePath"] = item["sourcePath"].replace(SOURCE_PREFIX, "")
        screens.append(item)
    put("screens", screens)
    put("fixed", contract["fixed_product_contract"])
    put("state", contract["state_contract"])
    put("heads", contract["source_heads"])
    put("backlog", json.loads(BACKLOG.read_text(encoding="utf-8"))["items"])
    decision_fields = ("id", "title", "severity", "status", "verified_fact", "contradiction", "required_decision", "impact")
    put("od", [
        {key: decision.get(key) for key in decision_fields}
        for decision in json.loads(DECISIONS.read_text(encoding="utf-8"))["decisions"]
    ])
    for key, value in datasets.items():
        put(key, value)

    # suite.js force input.required=true for every question. If that runtime
    # behavior changes, use the explicit metadata instead of guessing.
    suite = (DST / "suite/suite.js").read_text(encoding="utf-8")
    all_required = re.search(r"\binput\.required\s*=\s*true\s*;", suite) is not None
    required = {
        fmt: {
            question["id"]: True if all_required else question.get("required") is True
            for question in questions
        }
        for fmt, questions in datasets["mq"].items()
    }
    put("req", required)

    with CONTROL_CSV.open(encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        csv_rows = list(reader)
        csv_fields = reader.fieldnames or []
    old_rows = old.get("rows")
    if not isinstance(old_rows, list) or len(old_rows) != len(csv_rows):
        raise SyncError(f"SIMULATOR_CSV_ROW_COUNT:{len(csv_rows)}:{len(old_rows or [])}")
    rows = []
    for line, (csv_row, old_row) in enumerate(zip(csv_rows, old_rows), 2):
        if not isinstance(old_row, dict):
            raise SyncError(f"SIMULATOR_ROW_NOT_OBJECT:{line}")
        row = dict(old_row)
        for field in csv_fields:
            # These three CSV-only fields are intentionally not part of the
            # simulator row schema; all other common fields are synchronized.
            if field not in row:
                continue
            value = csv_row[field]
            if field == "mockupSourcePath":
                value = value.replace(SOURCE_PREFIX, "")
            row[field] = value
        row["line"] = line
        row["legacy"] = "historical selector" in row["positionAndVisibility"]
        rows.append(row)
    put("rows", rows)
    return desired, changed


def desired_resources(old_vf: dict[str, list], old_blobs: dict[int, bytes], data: dict) -> dict[str, tuple[str, bytes]]:
    """Return the complete, reviewed runtime resource set."""
    product = expected()

    # Ne jamais synchroniser sur un produit qui a lui-même dérivé de la source.
    product_drift = [
        rel for rel, data in product.items()
        if not (DST / rel).is_file() or (DST / rel).read_bytes() != data
    ]
    if product_drift:
        raise SyncError("PRODUCT_DRIFT:\n" + "\n".join(product_drift))
    orphans = extras(set(product))
    if orphans:
        raise SyncError("PRODUCT_EXTRAS:\n" + "\n".join(orphans))

    desired: dict[str, tuple[str, bytes]] = {
        rel: (old_vf[rel][0] if rel in old_vf else mime_for(rel), data)
        for rel, data in product.items()
    }
    for rel in sorted(ARCHIVE_PAGES):
        path = SRC / rel
        if not path.is_file():
            raise SyncError(f"ARCHIVE_PAGE_MISSING:{rel}")
        desired[rel] = (old_vf[rel][0] if rel in old_vf else mime_for(rel), path.read_bytes())

    # Les clips finaux sont des ressources propres au simulateur : aucune source
    # produit ne doit les remplacer ou les supprimer silencieusement.
    for rel, (mime, blob_id) in old_vf.items():
        if rel.startswith("__final/"):
            desired[rel] = (mime, old_blobs[blob_id])

    allowed_old = set(product) | ARCHIVE_PAGES | RETIRED
    unknown = sorted(
        rel for rel in old_vf
        if rel not in allowed_old and not rel.startswith("__final/")
    )
    if unknown:
        raise SyncError("SIMULATOR_UNKNOWN_ASSETS_REVIEW_REQUIRED:\n" + "\n".join(unknown))

    # Les références dynamiques du simulateur doivent être résolues avant toute
    # écriture. Cela couvre les MP4, posters, replis WebM, voix et clips finaux.
    required: set[str] = set()
    for paths in data["mv"].values():
        for path in paths:
            required.add("scenes/" + path)
            required.add("scenes/" + path.replace(".mp4", ".jpg"))
            required.add("scenes/" + path.replace(".mp4", ".webm"))
    for scenes in data["ma"].values():
        for languages in scenes.values():
            for path in languages.values():
                required.add("scenes/" + path)
    for key in data["mv"]:
        required.add("__final/" + key.replace("|", ".") + ".mp4")
    missing = sorted(required - set(desired))
    if missing:
        raise SyncError("SIMULATOR_DYNAMIC_RESOURCES_MISSING:\n" + "\n".join(missing))
    return desired


def assign_blob_ids(
    old_vf: dict[str, list],
    old_blobs: dict[int, bytes],
    desired: dict[str, tuple[str, bytes]],
) -> tuple[dict[str, int], dict[int, tuple[str, bytes]]]:
    """Keep existing IDs where possible and allocate new IDs only for new content.

    An existing path keeps its old blob ID when that ID is not needed by an
    unchanged path. Brand-new paths never take over an old blob: this makes the
    resulting HTML easy to audit and ensures retired WAV blocks really disappear.
    """
    keys = {rel: content_key(mime, data) for rel, (mime, data) in desired.items()}
    old_mimes: dict[int, set[str]] = defaultdict(set)
    for mime, blob_id in old_vf.values():
        old_mimes[blob_id].add(mime)
    if any(len(mimes) != 1 for mimes in old_mimes.values()):
        raise SyncError("SIMULATOR_OLD_BLOB_MIME_CONFLICT")

    assignments: dict[str, int] = {}
    used: dict[int, tuple[str, str]] = {}
    used_keys: dict[tuple[str, str], int] = {}
    retired_ids = {old_vf[rel][1] for rel in RETIRED if rel in old_vf}
    next_id = max(old_blobs, default=-1) + 1

    def allocate(key: tuple[str, str]) -> int:
        nonlocal next_id
        while next_id in used or next_id in retired_ids:
            next_id += 1
        blob_id = next_id
        next_id += 1
        used[blob_id] = key
        used_keys[key] = blob_id
        return blob_id

    def assign(rel: str, blob_id: int) -> None:
        key = keys[rel]
        if blob_id in used and used[blob_id] != key:
            raise SyncError(f"SIMULATOR_BLOB_ID_CONFLICT:{blob_id}")
        assignments[rel] = blob_id
        used[blob_id] = key
        used_keys.setdefault(key, blob_id)

    # Conserver d'abord tous les blobs déjà corrects.
    for rel in sorted(desired):
        if rel not in old_vf:
            continue
        old_mime, old_id = old_vf[rel]
        if (old_mime == desired[rel][0] and old_id in old_blobs
                and old_blobs[old_id] == desired[rel][1]):
            assign(rel, old_id)

    # Ensuite les fichiers existants modifiés : leur ancien ID est réutilisé
    # s'il n'est pas nécessaire à un blob inchangé ou retiré.
    for rel in sorted(desired):
        if rel not in old_vf or rel in assignments:
            continue
        key = keys[rel]
        if key in used_keys:
            assign(rel, used_keys[key])
            continue
        old_id = old_vf[rel][1]
        if old_id not in used and old_id not in retired_ids:
            assign(rel, old_id)
        else:
            assign(rel, allocate(key))

    # Enfin les ressources absentes du simulateur. Les contenus identiques sont
    # partagés, mais aucun ancien blob orphelin n'est réutilisé implicitement.
    new_groups: dict[tuple[str, str], list[str]] = defaultdict(list)
    for rel in sorted(desired):
        if rel not in old_vf and rel not in assignments:
            new_groups[keys[rel]].append(rel)
    for key in sorted(new_groups):
        if key in used_keys:
            blob_id = used_keys[key]
        else:
            blob_id = allocate(key)
        for rel in new_groups[key]:
            assign(rel, blob_id)

    for rel, blob_id in assignments.items():
        if used[blob_id] != keys[rel]:
            raise SyncError(f"SIMULATOR_ASSIGNMENT_CONFLICT:{rel}")
    blobs: dict[int, tuple[str, bytes]] = {}
    for rel, blob_id in assignments.items():
        mime, data = desired[rel]
        if blob_id in blobs and blobs[blob_id] != (mime, data):
            raise SyncError(f"SIMULATOR_FINAL_BLOB_CONFLICT:{blob_id}")
        blobs[blob_id] = (mime, data)
    return assignments, blobs


def build_candidate(original: bytes) -> tuple[bytes, dict[str, object]]:
    data_match = one_match(DATA_RE, original, "DATA")
    old_data = json.loads(data_match.group(1))
    if not isinstance(old_data, dict):
        raise SyncError("SIMULATOR_DATA_NOT_OBJECT")
    new_data, data_changed = desired_data(old_data)

    vf_match = one_match(VF_RE, original, "VF")
    old_vf = json.loads(vf_match.group(1))
    if not isinstance(old_vf, dict):
        raise SyncError("SIMULATOR_VF_NOT_OBJECT")
    blob_matches = list(BLOB_RE.finditer(original))
    old_blobs: dict[int, bytes] = {}
    for match in blob_matches:
        blob_id = int(match.group(1))
        if blob_id in old_blobs:
            raise SyncError(f"SIMULATOR_DUPLICATE_BLOB:{blob_id}")
        old_blobs[blob_id] = base64.b64decode(re.sub(rb"\s+", b"", match.group(2)), validate=True)
    for rel, value in old_vf.items():
        if not isinstance(value, list) or len(value) != 2 or not isinstance(value[1], int):
            raise SyncError(f"SIMULATOR_VF_ENTRY_INVALID:{rel}")
        if value[1] not in old_blobs:
            raise SyncError(f"SIMULATOR_VF_BLOB_MISSING:{rel}:{value[1]}")

    desired = desired_resources(old_vf, old_blobs, new_data)
    assignments, new_blobs = assign_blob_ids(old_vf, old_blobs, desired)

    # Conserver l'ordre historique des entrées et ajouter les nouvelles à la fin.
    order = [rel for rel in old_vf if rel in desired]
    order += sorted(rel for rel in desired if rel not in old_vf)
    new_vf = {rel: [desired[rel][0], assignments[rel]] for rel in order}
    encoded_vf = json.dumps(new_vf, ensure_ascii=False, separators=(",", ":")).encode()

    # Les positions changent après chaque remplacement : recalculer les repères
    # évite de corrompre les blocs voisins lorsque data ou vf grandit/rétrécit.
    candidate = original
    if data_changed:
        data_match = one_match(DATA_RE, candidate, "DATA")
        encoded_data = json.dumps(new_data, ensure_ascii=False, separators=(",", ":"))
        encoded_data = encoded_data.replace("</", "<\\/").encode()
        candidate = candidate[:data_match.start(1)] + encoded_data + candidate[data_match.end(1):]
    vf_match = one_match(VF_RE, candidate, "VF")
    candidate = candidate[:vf_match.start(1)] + encoded_vf + candidate[vf_match.end(1):]

    # Réécrire ou supprimer les blocs binaires existants. Les nouveaux IDs sont
    # ajoutés juste avant la fin du document, après tous les blocs existants.
    new_blob_ids = set(new_blobs)
    def replace_blob(match: re.Match[bytes]) -> bytes:
        blob_id = int(match.group(1))
        if blob_id not in new_blob_ids:
            return b""
        mime, data = new_blobs[blob_id]
        if data == old_blobs[blob_id]:
            return match.group(0)
        # Le groupe 2 est la charge utile ; construire à partir des délimiteurs
        # évite toute modification du balisage HTML.
        start = match.start(2) - match.start(0)
        end = match.end(2) - match.start(0)
        return match.group(0)[:start] + base64.b64encode(data) + match.group(0)[end:]

    candidate = BLOB_RE.sub(replace_blob, candidate)
    missing_blocks = sorted(set(new_blobs) - set(old_blobs))
    if missing_blocks:
        additions = b"".join(
            b'<script type="text/plain" id="b' + str(blob_id).encode() + b'">'
            + base64.b64encode(new_blobs[blob_id][1]) + b"</script>"
            for blob_id in missing_blocks
        )
        tail = b"</body></html>"
        if candidate.count(tail) != 1:
            raise SyncError("SIMULATOR_BODY_TAIL_NOT_FOUND")
        candidate = candidate.replace(tail, additions + tail, 1)

    # Contrôles structurels sur le candidat, avant toute écriture.
    check_data = json.loads(one_match(DATA_RE, candidate, "DATA").group(1))
    if check_data != new_data:
        raise SyncError("SIMULATOR_CANDIDATE_DATA_MISMATCH")
    check_vf = json.loads(one_match(VF_RE, candidate, "VF").group(1))
    check_blobs = {
        int(match.group(1)): base64.b64decode(re.sub(rb"\s+", b"", match.group(2)), validate=True)
        for match in BLOB_RE.finditer(candidate)
    }
    if set(check_vf) != set(new_vf):
        raise SyncError("SIMULATOR_CANDIDATE_VF_MISMATCH")
    for rel, (mime, blob_id) in check_vf.items():
        if blob_id not in check_blobs:
            raise SyncError(f"SIMULATOR_CANDIDATE_BLOB_MISSING:{rel}")
        if check_blobs[blob_id] != desired[rel][1]:
            raise SyncError(f"SIMULATOR_CANDIDATE_CONTENT_MISMATCH:{rel}")
    used_ids = {value[1] for value in check_vf.values()}
    if used_ids != set(check_blobs):
        raise SyncError("SIMULATOR_CANDIDATE_ORPHAN_BLOBS")
    return candidate, {
        "old_vf": old_vf,
        "new_vf": new_vf,
        "desired": desired,
        "added": sorted(set(desired) - set(old_vf)),
        "removed": sorted(set(old_vf) - set(desired)),
        "changed": sorted(rel for rel in set(desired) & set(old_vf)
                          if old_blobs[old_vf[rel][1]] != desired[rel][1]),
        "old_blobs": len(old_blobs),
        "new_blobs": len(check_blobs),
        "data_changed": data_changed,
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="ne pas écrire et échouer si le simulateur diffère")
    parser.add_argument("--output", type=Path, help="écrire le candidat ailleurs sans modifier le simulateur")
    args = parser.parse_args()
    if args.check and args.output:
        parser.error("--check et --output sont incompatibles")
    original = SIMULATOR.read_bytes()
    candidate, report = build_candidate(original)
    changed = ["data:" + key for key in report["data_changed"]] + report["changed"] + report["added"] + report["removed"]
    if args.check:
        if candidate != original:
            print("SIMULATOR_PRODUCT_DRIFT:\n" + "\n".join(changed), file=sys.stderr)
            raise SystemExit(1)
        print(f"SIMULATOR_PRODUCT_IDENTICAL: {len(report['new_vf'])} files, {report['new_blobs']} blobs; data=canonical")
        return
    destination = args.output or SIMULATOR
    if args.output:
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_bytes(candidate)
    else:
        # Écriture atomique dans le même dossier pour éviter un HTML partiel.
        fd, temporary = tempfile.mkstemp(prefix=SIMULATOR.name + ".", dir=SIMULATOR.parent)
        try:
            with os.fdopen(fd, "wb") as handle:
                handle.write(candidate)
            # mkstemp crée le fichier en 0600 ; conserver les permissions du
            # livrable existant plutôt que de changer accidentellement son accès.
            os.chmod(temporary, SIMULATOR.stat().st_mode & 0o777)
            os.replace(temporary, SIMULATOR)
        finally:
            if os.path.exists(temporary):
                os.unlink(temporary)
    print(
        f"SIMULATOR_SYNCED: {len(report['new_vf'])} files, {report['new_blobs']} blobs; "
        f"added={len(report['added'])}, changed={len(report['changed'])}, removed={len(report['removed'])}, "
        f"data_changed={len(report['data_changed'])}; output={destination}"
    )


if __name__ == "__main__":
    try:
        main()
    except (SyncError, KeyError, ValueError, OSError) as exc:
        print(f"SIMULATOR_SYNC_ERROR:{exc}", file=sys.stderr)
        raise SystemExit(1)
