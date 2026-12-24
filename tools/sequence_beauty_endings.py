#!/usr/bin/env python3
"""Beauté T2 and T4: in scene 4 the answers follow each other and the contact closes the video.

Founder decision, 2026-12-23. Only times, the contact size and the removed duplicate of the city
change; fonts, colours, movements, answers and every other member of the packages stay identical.
Run it after a package builder. `--check` verifies the shipped packages without writing.
"""
import hashlib
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKAGES = ROOT / "vitrine-video-app/src/main/assets/packages"
CONTACT_SIZE = 66
# layer id -> (group id, start, end, reveal end), frames at 30 per second
ENDINGS = {
    "BEAUTE-T2-3.0.0.zip": ("templates/beauty/beaute-t2/montage/contrat-candidat.json", {
        "T3_S4_nom": ("T3_G04_FINAL_SALON", 630, 690, 642),
        "T3_S4_produit": ("T3_G04_FINAL_VILLE", 690, 750, 702),
        "T3_S4_prix": ("T3_G04_FINAL_PRIX", 750, 810, 762),
        "T3_S4_whatsapp": ("T3_G04_FINAL_CONTACT", 810, 900, 825),
    }),
    "BEAUTE-T4-ADAPTE-1.0.0.zip": ("templates/beauty/beaute-t4/montage/contrat-candidat.json", {
        "B4_BUSINESS": ("B4_BUSINESS", 724, 797, 744),
        "B4_CONTACT": ("B4_CONTACT", 797, 887, 817),
    }),
}
PINS = (
    "docs/BEAUTE_T2_PROTECTED_PACKAGE_SHA256.txt",
    "docs/PHASE1_PROTECTED_CORE_SHA256.txt",
    "docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/05_TEMPLATE_PACKAGE_TARGET_MATRIX.json",
    "docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/VITRINE_VIDEO_V17_TEMPLATE_JSON_CONTRACT.json",
    "vitrine-video-app/src/main/assets/mockup/v17/inspection/resource-inventory.json",
)


def dump(value, like: bytes) -> bytes:
    """Same layout as the source file, so the difference stays readable."""
    indent = None
    if b"\n" in like.strip():
        second = like.split(b"\n")[1]
        indent = len(second) - len(second.lstrip())
    text = json.dumps(value, ensure_ascii=False, indent=indent, separators=None if indent or b'": ' in like else (",", ":"))
    return (text + ("\n" if like.endswith(b"\n") else "")).encode()


def sequence(plan: dict, ending: dict) -> dict:
    plan["calques"] = [x for x in plan["calques"] if x["id"] != "T3_S4_quartier"]
    motion = plan["text_motion_source"]
    old_groups = {g["id"]: g for g in motion["graphics"]}
    moved, old_ids = [], set()
    for layer in plan["calques"]:
        if layer["id"] not in ending:
            continue
        group_id, start, end, reveal = ending[layer["id"]]
        before = layer["motion_group_id"]
        old_ids.add(before)
        group = dict(old_groups[before], id=group_id, start_f=start, reveal_end_f=reveal, end_f_exclusive=end)
        last = end == 900
        if "fields" in group:
            group["fields"] = [layer["texte"].strip("{}")]
        if not last:
            group.pop("hold_through_frame", None)
            group.pop("graphics_opacity_at_frame_899", None)
        moved.append(group)
        scrims = motion.get("legibility", {}).get("scrims", {})
        if before in scrims:
            scrims[group_id] = scrims[before]
        layer.update(images=[start, end], entree=reveal - start, motion_group_id=group_id)
        if "motion_group_start_f" in layer:
            layer.update(motion_group_start_f=start, motion_group_reveal_end_f=reveal, motion_group_end_f_exclusive=end)
            if not last:
                layer.pop("motion_group_hold_through_f", None)
                layer.pop("motion_group_opacity_at_end", None)
        if layer["texte"] == "{contact}":
            layer.update(taille_px=CONTACT_SIZE, largeur_max=580, lignes_max=1)
            phone = motion.get("legibility", {}).get("roles", {}).get("phone")
            if phone:
                phone.update(max_size_px=CONTACT_SIZE, max_width_px=580)
    new_ids = {g["id"] for g in moved}
    motion["graphics"] = [g for g in motion["graphics"] if g["id"] not in old_ids] + moved
    for gone in old_ids - new_ids:
        motion.get("legibility", {}).get("scrims", {}).pop(gone, None)
    return plan


def check(plan: dict, name: str) -> None:
    last = plan["scenes"][-1]["id"]
    closing = [x for x in plan["calques"] if x.get("scene") == last and x.get("texte")]
    for a, b in zip(closing, closing[1:]):
        if a["images"][1] > b["images"][0]:
            raise ValueError(f"{name}: {a['id']} and {b['id']} are on screen together")
    if closing[-1]["texte"] != "{contact}" or sum(x["texte"] == "{contact}" for x in closing) != 1:
        raise ValueError(f"{name}: the contact must close the video, alone")


def main() -> None:
    for name, (member, ending) in ENDINGS.items():
        path = PACKAGES / name
        raw = path.read_bytes()
        with zipfile.ZipFile(path) as z:
            infos = z.infolist()
            files = {i.filename: z.read(i) for i in infos}
        plan = json.loads(files[member])
        if "--check" in sys.argv:
            check(plan, name)
            print("OK", name)
            continue
        layers = {x["id"]: x for x in plan["calques"]}
        if all(layers[i]["images"] == [e[1], e[2]] and layers[i]["motion_group_id"] == e[0] for i, e in ending.items()):
            print("already sequenced", name)
            continue
        files[member] = dump(sequence(plan, ending), files[member])
        check(json.loads(files[member]), name)
        manifest = json.loads(files["MANIFEST.json"])
        row = next(f for f in manifest["files"] if f["path"] == member)
        row.update(bytes=len(files[member]), sha256=hashlib.sha256(files[member]).hexdigest())
        files["MANIFEST.json"] = dump(manifest, files["MANIFEST.json"])
        with zipfile.ZipFile(path, "w") as out:
            for i in infos:
                info = zipfile.ZipInfo(i.filename, i.date_time)
                info.external_attr, info.compress_type = i.external_attr, i.compress_type
                out.writestr(info, files[i.filename], compress_type=i.compress_type, compresslevel=9)
        new = path.read_bytes()
        old_sha, new_sha = hashlib.sha256(raw).hexdigest(), hashlib.sha256(new).hexdigest()
        for pin in PINS:
            text = (ROOT / pin).read_text(encoding="utf-8")
            if old_sha in text:
                (ROOT / pin).write_text(text.replace(old_sha, new_sha).replace(str(len(raw)), str(len(new))), encoding="utf-8")
        print(name, old_sha[:8], len(raw), "->", new_sha, len(new))


if __name__ == "__main__":
    main()
