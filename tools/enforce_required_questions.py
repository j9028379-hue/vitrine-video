#!/usr/bin/env python3
"""Apply the founder rule of 2026-12-23 to the packages: every displayed question is required.

* no question of a merchant form stays optional (form, JSON schemas, montage contract, docs);
* BEAUTE-T1-ADAPTE also carries the "prestation" question that the approved mockup asks;
* MANIFEST.json rows (bytes, SHA-256) are recomputed.

Only text contract files change. Media, timing, layers, music and capture guides are never
touched, and speech while filming stays free ("Parler est facultatif" is not a question).
The script is idempotent and deterministic. The Beauty builders call it after writing a ZIP.

Usage: enforce_required_questions.py [--check] [PACKAGE.zip ...]
"""
from __future__ import annotations

import hashlib
import json
import re
import sys
import zipfile
from pathlib import Path

PACKAGES = Path(__file__).resolve().parents[1] / "vitrine-video-app/src/main/assets/packages"
TARGETS = (
    "RESTAURATION-T1-1.0.0", "RESTAURATION-T2-1.0.0", "RESTAURATION-T3-1.0.0",
    "COMMERCE-T3-1.0.0", "COMMERCE-T4-1.0.0",
    "BEAUTE-T1-ADAPTE-1.0.0", "BEAUTE-T2-3.0.0", "BEAUTE-T4-ADAPTE-1.0.0",
)
KEYS = {"nom", "produit", "prix", "whatsapp", "quartier", "accroche", "demonstration",
        "commerce", "habituel", "promo", "fin", "localisation", "salon", "ville", "contact", "prestation"}
SERVICE = {"cle": "prestation", "question": "Quelle prestation veux-tu présenter dans ta vidéo ?",
           "exemple": "Coupe homme", "obligatoire": True, "type": "texte"}
LABELS = {"Accroche facultative": "Que veux-tu dire aux clients ?",
          "Veux-tu ajouter une petite phrase ?": "Que veux-tu dire aux clients ?"}
TEXTS = {
    "le prix reste facultatif": "toutes les réponses sont obligatoires",
    "Écris seulement une phrase vraie. Si tu n'en veux pas, laisse le champ vide.": "Écris seulement une phrase vraie.",
}
RULE = {"date": "2026-12-23", "authority": "founder", "rule": "ALL_DISPLAYED_QUESTIONS_REQUIRED", "optional_response_keys": []}


def clean(text: str) -> str:
    text = LABELS.get(text, text)
    for old, new in TEXTS.items():
        text = text.replace(old, new)
    return re.sub(r"\s*\(facultatif\)$", "", text)


def fix(node, beauty_t1: bool):
    """Recursively turn merchant fields into required fields; returns the corrected node."""
    if isinstance(node, list):
        return [fix(x, beauty_t1) for x in node]
    if not isinstance(node, dict):
        return clean(node) if isinstance(node, str) else node
    node = {k: fix(v, beauty_t1) for k, v in node.items()}
    key = node.get("cle") or node.get("id")
    if isinstance(key, str) and key in KEYS:
        for flag in ("obligatoire", "required"):
            if node.get(flag) is False:
                node[flag] = True
        if node.get("minLength") == 0:
            node["minLength"] = 1
    champs = node.get("champs")
    if beauty_t1 and isinstance(champs, list) and champs and champs[0].get("cle") == "salon" \
            and all(c.get("cle") != "prestation" for c in champs):
        champs.insert(1, dict(SERVICE))
    props = node.get("properties")
    if isinstance(props, dict) and props and set(props) <= KEYS:
        if beauty_t1 and "prestation" not in props:
            props = {k: v for key in props for k, v in ([(key, props[key])] + ([("prestation", {"type": "string"})] if key == "salon" else []))}
            node["properties"] = props
        if isinstance(node.get("required"), list):
            if set(node["required"]) != set(props):
                node["required"] = list(props)
        for value in props.values():
            if isinstance(value, dict) and value.get("minLength") == 0:
                value["minLength"] = 1
        if isinstance(node.get("optional"), list):
            node["optional"] = []
    for required, optional in (("champs_requis", "champs_optionnels"), ("required_fields", "optional_fields"),
                               ("same_required_fields", "optional_field")):
        names = node.get(required)
        extra = node.get(optional) or []
        extra = [extra] if isinstance(extra, str) else extra
        if isinstance(names, list) and all(n in KEYS for n in names):
            missing = extra or ([] if required != "champs_requis" else
                                ["prix"] if names == ["salon", "ville", "contact"] else
                                ["accroche"] if set(names) == {"nom", "produit", "prix", "whatsapp", "quartier"} else [])
            node[required] = names + [m for m in missing if m not in names]
            if beauty_t1 and required == "champs_requis" and "prestation" not in names:
                node[required].insert(1, "prestation")
        if isinstance(node.get(optional), list) and set(extra) <= KEYS:
            node[optional] = []
        elif required in node and optional in node:
            node[optional] = None
    if node.get("optional_merchant_fields") == 1:
        node["optional_merchant_fields"] = 0
        node["required_merchant_fields"] = node["merchant_fields"]
    if beauty_t1 and node.get("question_keys") == ["salon", "ville", "contact", "prix"]:
        node["question_keys"] = ["salon", "prestation", "ville", "contact", "prix"]
        node["question_count"] = 5
    return node


def in_scope(name: str) -> bool:
    if name.startswith(("golden/", "qc/", "approvals/", "provenance/", "music/", "audio/")):
        return False
    return name.endswith(".json") and bool(re.search(
        r"(^|/)(form|schemas|specs|config)/|contrat-candidat\.json$|montage/partition\.json$", name))


def dump(value, before: bytes) -> bytes:
    compact = before.count(b"\n") < 3
    text = json.dumps(value, ensure_ascii=False, indent=None if compact else 2)
    return (text + ("\n" if before.endswith(b"\n") else "")).encode()


def rewrite(path: Path, check: bool) -> bool:
    beauty_t1 = path.name.startswith("BEAUTE-T1-ADAPTE")
    with zipfile.ZipFile(path) as z:
        infos = z.infolist()
        files = {i.filename: z.read(i) for i in infos}
    changed = []
    for name, data in list(files.items()):
        new = data
        if in_scope(name):
            value = json.loads(data)
            fixed = fix(value, beauty_t1)
            if fixed != value:
                new = dump(fixed, data)
        elif name.startswith("docs/") and name.endswith(".js"):
            text = data.decode()
            text = text.replace('"obligatoire": false', '"obligatoire": true').replace(" (facultatif)\"", "\"")
            new = text.replace("${q.obligatoire?'':'(facultatif)'}", "").encode()
        elif name == "README.md":
            new = data.decode().replace("sept valeurs dont la fin facultative", "sept valeurs, toutes obligatoires").encode()
        if new != data:
            files[name] = new
            changed.append(name)
    manifest = fix(json.loads(files["MANIFEST.json"]), beauty_t1)
    manifest["contract_corrections"] = RULE
    for row in manifest["files"]:
        data = files[row["path"]]
        row["bytes"], row["sha256"] = len(data), hashlib.sha256(data).hexdigest()
    if not changed and manifest == json.loads(files["MANIFEST.json"]):
        return False
    if check:
        return True
    files["MANIFEST.json"] = dump(manifest, files["MANIFEST.json"])
    tmp = path.with_suffix(".zip.tmp")
    with zipfile.ZipFile(tmp, "w") as out:
        for info in infos:
            clone = zipfile.ZipInfo(info.filename, date_time=info.date_time)
            clone.compress_type, clone.external_attr = info.compress_type, info.external_attr
            out.writestr(clone, files[info.filename])
    tmp.replace(path)
    print(f"{path.name}: {', '.join(changed)}")
    return True


def main(argv: list[str]) -> int:
    check = "--check" in argv
    names = [Path(a) for a in argv if a != "--check"] or [PACKAGES / f"{t}.zip" for t in TARGETS]
    stale = [p.name for p in names if rewrite(p, check)]
    if check and stale:
        print("optional question left in: " + ", ".join(stale), file=sys.stderr)
        return 1
    print(f"ALL_DISPLAYED_QUESTIONS_REQUIRED: {len(names)} packages")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
