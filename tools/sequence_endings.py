#!/usr/bin/env python3
"""Every template, own montage: in scene 4 the answers follow each other and the contact closes.

Founder decision, 2026-12-23. Only the times, the size of texts that are now alone on screen and
answers written twice in scene 4 change; fonts, colours, movements, answers and every other member
of the packages stay identical. A fixed call ("COMMANDER MAINTENANT") stays with the contact.
Run it after a package builder. `--check` verifies the eleven shipped packages without writing.
"""
import hashlib
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKAGES = ROOT / "vitrine-video-app/src/main/assets/packages"
CONTACTS = ("{contact}", "{whatsapp}")
CONTACT_SIZE = 66
ALONE_SIZE = 44
PLAN = "templates/{}/montage/contrat-candidat.json"
# layer id -> (group id, start, end, reveal end, other changed values), frames at 30 per second
ENDINGS = {
    "BEAUTE-T2-3.0.0.zip": (PLAN.format("beauty/beaute-t2"), ("T3_S4_quartier",), {
        "T3_S4_nom": ("T3_G04_FINAL_SALON", 630, 690, 642, {"taille_px": ALONE_SIZE}),
        "T3_S4_produit": ("T3_G04_FINAL_VILLE", 690, 750, 702, {}),
        "T3_S4_prix": ("T3_G04_FINAL_PRIX", 750, 810, 762, {}),
        "T3_S4_whatsapp": ("T3_G04_FINAL_CONTACT", 810, 900, 825, {}),
    }),
    "BEAUTE-T4-ADAPTE-1.0.0.zip": (PLAN.format("beauty/beaute-t4"), (), {
        "B4_BUSINESS": ("B4_BUSINESS", 724, 797, 744, {}),
        "B4_CONTACT": ("B4_CONTACT", 797, 887, 817, {}),
    }),
    # Founder decision, 2026-12-23: no name and no product at the end of Restauration T1, T2 and T3.
    "RESTAURATION-T1-1.0.0.zip": (PLAN.format("restauration/restauration-t1"), ("T1_G05_NAME", "T1_G04_NOM", "T1_G05_PRODUCT"), {
        "T1_G05_PRICE": ("G05_CTA_PRIX", 634, 708, 646, {"taille_px": 58, "taille_min_px": 26}),
        "T1_G04_QUARTIER": ("G04_LOCATION_QUARTIER", 708, 782, 720, {"taille_px": ALONE_SIZE, "taille_min_px": 24}),
        "T1_G05_FIXED_CTA": ("G05_CTA", 782, 900, 796, {}),
        "T1_G05_PHONE": ("G05_CTA", 782, 900, 796, {"taille_min_px": 34}),
    }),
    "RESTAURATION-T2-1.0.0.zip": (PLAN.format("restauration/restauration-t2"), ("T2_G04_FINAL_nom", "T2_G04_FINAL_produit"), {
        "T2_G04_FINAL_prix": ("", 630, 706, 642, {}),
        "T2_G04_FINAL_quartier": ("", 706, 782, 718, {}),
        "T2_G04_FINAL_whatsapp": ("", 782, 900, 796, {}),
    }),
    "RESTAURATION-T3-1.0.0.zip": (PLAN.format("restauration/restauration-t3"), ("T3_S4_nom", "T3_S4_produit"), {
        "T3_S4_prix": ("T3_G04_FINAL_PRIX", 630, 706, 642, {}),
        "T3_S4_quartier": ("T3_G04_FINAL_QUARTIER", 706, 782, 718, {"taille_px": ALONE_SIZE}),
        "T3_S4_cta": ("T3_G04_FINAL", 782, 900, 796, {}),
        "T3_S4_whatsapp": ("T3_G04_FINAL", 782, 900, 796, {}),
    }),
    # Shown to merchants as "Restauration T4".
    "RESTAURATION-T5-1.0.0.zip": (PLAN.format("restauration/restauration-t5"), (), {
        "T5_S4_nom": ("", 642, 702, 645, {}),
        "T5_S4_quartier": ("", 704, 764, 707, {"centre": [360.0, 880.0]}),
        "T5_S4_whatsapp": ("", 766, 900, 769, {}),
    }),
    "COMMERCE-T1-2.0.0.zip": (PLAN.format("commerce/commerce-t1"), (), {
        "enseigne": ("", 640, 702, 656, {}),
        "lieu": ("", 702, 763, 715, {}),
    }),
}
# Founder decision, 2026-12-23: the name left the ending of Restauration T1, so its opening line is made readable.
OPENINGS = {"T1_G01_MICRO": {"taille_px": 56, "taille_min_px": 34, "largeur_max": 620}}
# Packages whose texts are written in their reference render script: exact line changes.
SCRIPTS = {
    "BEAUTE-T1-ADAPTE-1.0.0.zip": (
        (" if phase==0:text(46,884,ans['salon'],49,'Serif');text(47,959,ans['ville'],31,'Sans',warm)\n",
         " if phase==0:text(46,884,ans['salon'],49,'Serif')\n elif phase==1:text(47,959,ans['ville'],44,'Sans',warm)\n"),
        ("[(643,750),(755,878)]", "[(643,699),(699,755),(755,878)]"),
    ),
    "COMMERCE-T2-1.0.0.zip": (
        ("  if phase==0:text(46,884,ans['nom'],49,'Serif');text(47,959,ans['quartier'],31,'Sans',warm)\n",
         "  if phase==0:text(46,884,ans['nom'],49,'Serif')\n  elif phase==1:text(47,959,ans['quartier'],44,'Sans',warm)\n"),
        ("for p in [0,1]}", "for p in [0,1,2]}"),
        ("phase=int((j==1 and i>=294) or (j==3 and i>=755))",
         "phase=int(i>=699)+int(i>=755) if j==3 else int(j==1 and i>=294)"),
        ("[(643,750),(755,878)]", "[(643,699),(699,755),(755,878)]"),
    ),
}
# Packages with a `montage/partition.json`: the text windows of scene 4.
PARTITIONS = {
    "COMMERCE-T3-1.0.0.zip": ([
        {"debut": 635, "fin_exclue": 693, "champ": "prix", "entree": "vague"},
        {"debut": 693, "fin_exclue": 748, "champ": "nom", "entree": "vague"},
        {"debut": 748, "fin_exclue": 803, "champ": "quartier", "entree": "vague"},
        {"debut": 803, "fin_exclue": 900, "champ": "contact", "entree": "vague"},
    ], {"nom": ["nom"], "produit": ["produit"], "demonstration": ["demonstration"], "prix": ["prix"],
        "quartier": ["quartier"], "contact": ["whatsapp"]}),
    "COMMERCE-T4-1.0.0.zip": ([
        {"debut": 630, "fin": 693, "type": "adresse", "blanc": "{commerce}", "accent": ""},
        {"debut": 693, "fin": 756, "type": "adresse", "blanc": "", "accent": "{localisation}"},
        {"debut": 756, "fin": 900, "type": "contact", "blanc": "WHATSAPP", "accent": "{whatsapp}"},
    ], None),
}
PINS = (
    "docs/BEAUTE_T2_PROTECTED_PACKAGE_SHA256.txt",
    "docs/PHASE1_PROTECTED_CORE_SHA256.txt",
    "docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/05_TEMPLATE_PACKAGE_TARGET_MATRIX.json",
    "docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/VITRINE_VIDEO_V17_TEMPLATE_JSON_CONTRACT.json",
    "vitrine-video-app/src/main/assets/mockup/v17/inspection/resource-inventory.json",
    "tools/verify_beaute_t4_adaptation.py",
    "tools/verify_beauty_t2_t3_adaptation.py",
    ".github/workflows/_android-ci.yml",
)


def dump(value, like: bytes) -> bytes:
    """Same layout as the source file, so the difference stays readable."""
    indent = None
    if b"\n" in like.strip():
        second = like.split(b"\n")[1]
        indent = len(second) - len(second.lstrip())
    text = json.dumps(value, ensure_ascii=False, indent=indent, separators=None if indent or b'": ' in like else (",", ":"))
    return (text + ("\n" if like.endswith(b"\n") else "")).encode()


def sequence(plan: dict, removed: tuple, ending: dict) -> dict:
    left = {x.get("motion_group_id") for x in plan["calques"] if x["id"] in removed}
    plan["calques"] = [x for x in plan["calques"] if x["id"] not in removed]
    motion = plan.get("text_motion_source", {})
    scrims = motion.get("legibility", {}).get("scrims", {})
    old_groups = {g["id"]: g for g in motion.get("graphics", [])}
    moved, old_ids = {}, set()
    for layer in plan["calques"]:
        layer.update(OPENINGS.get(layer["id"], {}))
        if layer["id"] not in ending:
            continue
        group_id, start, end, reveal, values = ending[layer["id"]]
        last = end == 900
        layer.update(images=[start, end], entree=reveal - start)
        layer.update(values)
        if group_id:
            before = layer["motion_group_id"]
            old_ids.add(before)
            group = moved.setdefault(group_id, dict(
                old_groups[before], id=group_id, start_f=start, reveal_end_f=reveal, end_f_exclusive=end))
            if "fields" in group:
                known = group["fields"] if group["fields"] is not old_groups[before]["fields"] else []
                group["fields"] = known + ([layer["texte"].strip("{}")] if layer["texte"].startswith("{") else [])
            if not last:
                for key in ("hold_through_frame", "graphics_opacity_at_frame_899", "fixed_text"):
                    group.pop(key, None)
            if before in scrims:
                scrims[group_id] = scrims[before]
            layer["motion_group_id"] = group_id
            if "motion_group_start_f" in layer:
                layer.update(motion_group_start_f=start, motion_group_reveal_end_f=reveal, motion_group_end_f_exclusive=end)
                if not last:
                    layer.pop("motion_group_hold_through_f", None)
                    layer.pop("motion_group_opacity_at_end", None)
        if layer["texte"] in CONTACTS and layer["taille_px"] < CONTACT_SIZE:
            layer.update(taille_px=CONTACT_SIZE, largeur_max=max(580, layer["largeur_max"]), lignes_max=1)
            phone = motion.get("legibility", {}).get("roles", {}).get("phone")
            if phone:
                phone.update(max_size_px=CONTACT_SIZE, max_width_px=layer["largeur_max"])
    if moved:
        motion["graphics"] = [g for g in motion["graphics"] if g["id"] not in old_ids | set(moved)] + sorted(moved.values(), key=lambda g: g["start_f"])
        for gone in old_ids - set(moved):
            scrims.pop(gone, None)
        for gone in left - {x.get("motion_group_id") for x in plan["calques"]}:
            motion["graphics"] = [g for g in motion["graphics"] if g["id"] != gone]
            scrims.pop(gone, None)
    return plan


def sequence_partition(plan: dict, windows: list, bindings) -> dict:
    texte = plan["texte"]
    texte["fenetres"] = [w for w in texte["fenetres"] if w["debut"] < 630] + windows
    if bindings:
        texte["liaison_champs"] = bindings
    return plan


def closing_texts(files: dict) -> list:
    """(answer or fixed words, start, end) of scene 4, read from the package itself."""
    if "montage/partition.json" in files and "texte" in json.loads(files["montage/partition.json"]):
        texte = json.loads(files["montage/partition.json"])["texte"]
        result = []
        for w in texte["fenetres"]:
            keys = re.findall(r"\{(\w+)\}", w.get("blanc", "") + w.get("accent", "")) or texte.get("liaison_champs", {}).get(w.get("champ"), [])
            if w["debut"] >= 630:
                result += [("{%s}" % key, w["debut"], w.get("fin_exclue", w.get("fin"))) for key in keys]
        return result
    script = files.get("render/film.py")
    if script and b"a,b=" in script:
        text = script.decode()
        part = text[text.index("elif j==3"):]
        phases = [re.findall(r"text\(\d+,\d+,(ans\['(\w+)'\]|'[^']+')", line) for line in part.splitlines()]
        phases = [calls for calls in phases if calls]
        pairs = re.findall(r"\((\d+),(\d+)\)", text[text.index("a,b=("):].splitlines()[0].split(")[phase]")[0])
        pairs = [(int(a), int(b)) for a, b in pairs][-len(phases):]
        return [("{%s}" % field if field else raw, *pair) for calls, pair in zip(phases, pairs) for raw, field in calls]
    found = [json.loads(v) for k, v in files.items() if k.endswith("montage/contrat-candidat.json")]
    if not found:
        return []
    last = found[0]["scenes"][-1]["id"]
    return [(x["texte"], *x["images"]) for x in found[0]["calques"] if x.get("scene") == last and x.get("texte")]


def check(files: dict, name: str) -> None:
    texts = closing_texts(files)
    if not texts:
        raise ValueError(f"{name}: no text read in scene 4")
    answers = sorted((t for t in texts if t[0].startswith("{")), key=lambda t: t[1])
    for a, b in zip(answers, answers[1:]):
        if a[2] > b[1]:
            raise ValueError(f"{name}: {a[0]} and {b[0]} are on screen together")
    if len({a[0] for a in answers}) != len(answers):
        raise ValueError(f"{name}: an answer is written twice in scene 4")
    if answers[-1][0] not in CONTACTS or answers[-1][2] - answers[-1][1] < 75:
        raise ValueError(f"{name}: the contact must close the video")
    for words, start, end in texts:
        if not words.startswith("{") and any(start < a[2] and a[1] < end for a in answers[:-1]):
            raise ValueError(f"{name}: fixed words must stay with the contact")


def main() -> None:
    for path in sorted(PACKAGES.glob("*.zip")):
        name = path.name
        raw = path.read_bytes()
        with zipfile.ZipFile(path) as z:
            infos = z.infolist()
            files = {i.filename: z.read(i) for i in infos}
        if "--check" in sys.argv:
            check(files, name)
            print("OK", name)
            continue
        if name in ENDINGS:
            member, removed, ending = ENDINGS[name]
            before = json.loads(files[member])
            after = sequence(json.loads(files[member]), removed, ending)
            new = files[member] if after == before else dump(after, files[member])
        elif name in SCRIPTS:
            member = "render/film.py"
            text = files[member].decode()
            for old, value in SCRIPTS[name]:
                if value in text:
                    continue
                if text.count(old) != 1:
                    raise ValueError(f"{name}: unexpected render script")
                text = text.replace(old, value)
            new = text.encode()
        else:
            member = "montage/partition.json"
            before = json.loads(files[member])
            after = sequence_partition(json.loads(files[member]), *PARTITIONS[name])
            new = files[member] if after == before else dump(after, files[member])
        if new == files[member]:
            print("already sequenced", name)
            continue
        replaced = [(files[member], new)]
        files[member] = new
        check(files, name)
        manifest = json.loads(files["MANIFEST.json"])
        entries = manifest["files"] if isinstance(manifest, dict) else manifest
        row = next(f for f in entries if f["path"] == member)
        old_row = dict(row)
        for key in row:
            if row[key] == len(replaced[0][0]):
                row[key] = len(new)
            elif row[key] == hashlib.sha256(replaced[0][0]).hexdigest():
                row[key] = hashlib.sha256(new).hexdigest()
        if len([k for k in row if row[k] != old_row[k]]) < 1:
            raise ValueError(f"{name}: MANIFEST.json row not understood: {old_row}")
        files["MANIFEST.json"] = dump(manifest, files["MANIFEST.json"])
        with zipfile.ZipFile(path, "w") as out:
            for i in infos:
                info = zipfile.ZipInfo(i.filename, i.date_time)
                info.external_attr, info.compress_type = i.external_attr, i.compress_type
                out.writestr(info, files[i.filename], compress_type=i.compress_type, compresslevel=9)
        packed = path.read_bytes()
        replaced.append((raw, packed))
        for pin in PINS:
            text = source = (ROOT / pin).read_text(encoding="utf-8")
            for old, value in replaced:
                old_sha = hashlib.sha256(old).hexdigest()
                if old_sha in text:
                    text = text.replace(old_sha, hashlib.sha256(value).hexdigest())
                    text = re.sub(rf"(?<!\d){len(old)}(?!\d)", str(len(value)), text)
            if text != source:
                (ROOT / pin).write_text(text, encoding="utf-8")
        print(name, len(raw), "->", hashlib.sha256(packed).hexdigest(), len(packed))


if __name__ == "__main__":
    main()
