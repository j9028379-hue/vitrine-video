#!/usr/bin/env python3
"""Check the repository, then the APK, against docs/engineering/assembly-wiring-map.json.

  verify_assembly_map.py                 every link of the map exists in the source, and every gate command passes
  verify_assembly_map.py --links-only    same, without the gate commands
  verify_assembly_map.py --ready test    also fails while a blocker of this delivery is open (test, shop, server)
  verify_assembly_map.py --apk FILE      every asset of the APK is byte for byte the asset of the repository

Reads only. Builds nothing.
"""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import zipfile
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAP = ROOT / "docs/engineering/assembly-wiring-map.json"
APP = ROOT / "vitrine-video-app/src/main/assets"
ENGINE = ROOT / "vitrine-render-engine/src/main/assets"
STAGES = ["test", "shop", "server"]  # each delivery also needs the ones before it
STORED = {".zip", ".mp4", ".mp3", ".ttf", ".webp", ".png", ".jpg", ".jpeg"}
sha = lambda data: hashlib.sha256(data).hexdigest()


def shipped(rules):
    """Asset path in the APK -> file, with the same exclusions as prepareLot17Assets."""
    files = {}
    for root in (APP, ENGINE):
        for path in sorted(p for p in root.rglob("*") if p.is_file()):
            name = path.relative_to(root).as_posix()
            if root == APP and any(re.search(rule, name) for rule in rules):
                continue
            files[name] = path
    return files


def gradle_rules():
    """The exclusions written in prepareLot17Assets, as regular expressions."""
    text = (ROOT / "vitrine-video-app/build.gradle.kts").read_text(encoding="utf-8")
    globs = re.findall(r'^        exclude\("([^"]+)"\)', text, flags=re.M)
    pattern = lambda g: re.escape(g).replace(r"/\*\*/", "/(.*/)?").replace(r"\*\*", ".*").replace(r"\*", "[^/]*")
    return [f"^{pattern(g)}$" for g in globs]


REQUIRED_ASSETS = [
    "mockup/v17/presentations/assets/commerce.webp",
    "mockup/v17/presentations/assets/coiffeur.webp",
    "mockup/v17/presentations/assets/coiffeuse.webp",
    "mockup/v17/presentations/assets/estheticienne.webp",
    "mockup/v17/presentations/assets/restauration.webp",
]


def check_packaging(plan, files):
    """Gradle and this map leave out the same files, and only real screens ship."""
    errors = [f"Gradle and the map disagree on: {n}" for n in sorted(files.keys() ^ shipped(gradle_rules()).keys())]
    allowed = {"mockup/v17/" + s["page"] for s in plan["screens"]}
    allowed |= {"mockup/v17/" + p for p in plan["packaging"]["pages_besides_screens"]}
    pages = {n for n in files if n.endswith((".html", ".htm"))}
    # Screens open these five photos by name (presentation.js): shipping without
    # them leaves a grey broken-image box on the merchant's phone.
    errors += [f"required asset excluded from the APK: {n}" for n in REQUIRED_ASSETS if n not in files]
    return errors + [f"page outside the merchant journey: {n}" for n in sorted(pages - allowed)]


def estimated_size(files, overhead):
    total = overhead
    for path in files.values():
        data = path.read_bytes()
        total += len(data) if path.suffix.lower() in STORED else len(zlib.compress(data, 9))
        total += 120 + 2 * len(path.name)
    return total


def problems_of(link):
    """A link is one file, or several, that must (`has`) or must not (`hasnt`) contain exact texts."""
    found = []
    for check in link["checks"]:
        path = ROOT / check["file"]
        if not path.is_file():
            found.append(f"{check['file']} is missing")
            continue
        text = path.read_text(encoding="utf-8") if check.keys() & {"has", "hasnt"} else ""
        found += [f"{check['file']} lost: {t}" for t in check.get("has", []) if t not in text]
        found += [f"{check['file']} must not contain: {t}" for t in check.get("hasnt", []) if t in text]
        if "not_header" in check and path.read_bytes().startswith(check["not_header"].encode("latin-1")):
            found.append(f"{check['file']} is a {check['not_header']} file")
    return found


def check_sources(plan, files):
    errors = []
    for link in plan["links"]:
        errors += [f"{link['id']} {p}" for p in problems_of(link)]
    workflows = sorted(p.name for p in (ROOT / ".github/workflows").iterdir())
    if workflows != plan["only_workflows"]:
        errors.append(f"active workflows are {workflows}, expected {plan['only_workflows']}")
    for screen in plan["screens"]:
        page = "mockup/v17/" + screen["page"]
        if page not in files:
            errors.append(f"{screen['id']}: {page} is not packaged")
    for template in plan["templates"]:
        name = "packages/" + template["package"]
        if name not in files or sha(files[name].read_bytes()) != template["sha256"]:
            errors.append(f"{template['id']}: {name} is not the approved package")
    maps = json.loads(files["rotation/answer-slot-maps-1.0.0.json"].read_text(encoding="utf-8"))["maps"]
    for template in plan["templates"]:
        rows = [m for m in maps if m["template"] == template["engine_id"]]
        if len(rows) != 10:
            errors.append(f"{template['id']}: {len(rows)} adapted montages instead of 10")
        for row in rows:
            shown = {t["answer"] for t in row["texts"]}
            hidden = set(template["never_shown"])
            if set(row["answers"]) != set(template["answers"]):
                errors.append(f"{template['id']} in {row['montage']}: answers differ")
            if shown & hidden or shown != set(row["answers"]) - hidden:
                errors.append(f"{template['id']} in {row['montage']}: shown answers are {sorted(shown)}")
    return errors


def check_apk(apk, files, limit, abis):
    errors = []
    with zipfile.ZipFile(apk) as archive:
        inside = {n[len("assets/"):] for n in archive.namelist() if n.startswith("assets/") and not n.endswith("/")}
        errors += [f"missing in the APK: {n}" for n in sorted(files.keys() - inside)]
        # AndroidX adds its baseline profile and Media3 the shaders of its video effects; nothing else may appear.
        errors += [f"not in the repository: {n}" for n in sorted(inside - files.keys())
                   if not n.startswith("dexopt/") and not re.fullmatch(r"shaders/\w+\.glsl", n)]
        for name in sorted(files.keys() & inside):
            if sha(archive.read("assets/" + name)) != sha(files[name].read_bytes()):
                errors.append(f"changed in the APK: {name}")
        libraries = {}
        for name in archive.namelist():
            if name.startswith("lib/"):
                _, abi, library = name.split("/", 2)
                libraries.setdefault(abi, set()).add(library)
    # A phone refuses an APK whose native code does not cover its processor.
    if sorted(libraries) != sorted(abis):
        errors.append(f"the APK covers {sorted(libraries)}, expected {sorted(abis)}")
    for abi, names in sorted(libraries.items()):
        absent = set().union(*libraries.values()) - names
        if absent:
            errors.append(f"{abi} lacks {sorted(absent)}")
    size = os.path.getsize(apk)
    if size >= limit:
        errors.append(f"APK is {size} bytes, limit {limit}")
    print(f"APK {size} bytes, {len(files)} expected assets")
    return errors


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--links-only", action="store_true")
    parser.add_argument("--ready", choices=STAGES)
    parser.add_argument("--apk")
    args = parser.parse_args()
    plan = json.loads(MAP.read_text(encoding="utf-8"))
    files = shipped(plan["packaging"]["excluded"])
    limit = plan["packaging"]["max_apk_bytes"]
    errors = check_sources(plan, files) + check_packaging(plan, files)
    print(f"{len(plan['links'])} links, {len(plan['screens'])} screens, {len(plan['templates'])} templates read")

    if not args.links_only:
        for command in plan["gate_commands"]:
            run = subprocess.run(command["run"], cwd=ROOT / command.get("cwd", "."), capture_output=True, text=True)
            print("PASS" if run.returncode == 0 else "FAIL", " ".join(command["run"]))
            if run.returncode:
                errors.append(f"{' '.join(command['run'])}: {(run.stderr or run.stdout).strip()[-400:]}")
    if args.apk:
        errors += check_apk(args.apk, files, limit, plan["packaging"]["abis"])

    size = estimated_size(files, plan["packaging"]["measured_code_overhead_bytes"])
    print(f"Estimated APK size: {size} bytes, limit {limit}")
    opened = []
    for blocker in plan["blockers"]:
        reasons = problems_of(blocker) if "checks" in blocker else []
        if blocker["id"] == "SIZE" and size >= limit:
            reasons.append(f"{size - limit} bytes too many")
        if reasons:
            opened.append(blocker["needed_for"])
            print(f"OPEN {blocker['id']} [{blocker['needed_for']}] {blocker['title']}: {reasons[0]}")
    for error in errors:
        print("ERROR", error)
    if errors and os.environ.get("GITHUB_ACTIONS"):
        print(f"::error::{len(errors)} errors%0A" + "%0A".join(e.replace("%", "%25") for e in errors[:40]))
    print(f"RESULT links={'FAIL' if errors else 'PASS'} open_blockers={len(opened)}")
    waited = STAGES[: STAGES.index(args.ready) + 1] if args.ready else []
    return 1 if errors or set(opened) & set(waited) else 0


if __name__ == "__main__":
    sys.exit(main())
