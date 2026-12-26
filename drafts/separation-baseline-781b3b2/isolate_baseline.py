#!/usr/bin/env python3
"""Preserve the pre-separation sources, then restore the 781b3b2 operational baseline.

V17 is deliberately never an input to the deletion/restoration phase.  The script is
kept with the provenance manifests so the operation can be audited and repeated only
after a new explicit decision.
"""
from __future__ import annotations

import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
REF = "781b3b2667ae18704f0f1ceaa3ceb06646556b37"
OUT = ROOT / "drafts/separation-baseline-781b3b2"
MODULES = [ROOT / "vitrine-render-engine", ROOT / "vitrine-video-app"]
V17 = ROOT / "vitrine-video-app/src/main/assets/mockup/v17"
EIGHT = {
    "COMMERCE-T1-2.0.0.zip", "COMMERCE-T2-1.0.0.zip",
    "COMMERCE-T3-1.0.0.zip", "COMMERCE-T4-1.0.0.zip",
    "RESTAURATION-T1-1.0.0.zip", "RESTAURATION-T2-1.0.0.zip",
    "RESTAURATION-T3-1.0.0.zip", "RESTAURATION-T5-1.0.0.zip",
}

def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()

def git_bytes(path: str) -> bytes:
    return subprocess.check_output(["git", "show", f"{REF}:{path}"], cwd=ROOT)

def git_paths(prefix: str) -> list[str]:
    return subprocess.check_output(
        ["git", "ls-tree", "-r", "--name-only", REF, prefix], cwd=ROOT, text=True
    ).splitlines()

def module_files() -> list[Path]:
    result = []
    for module in MODULES:
        for path in module.rglob("*"):
            if not path.is_file() or "build" in path.relative_to(module).parts:
                continue
            if path.is_relative_to(V17):
                continue
            result.append(path)
    for name in ("settings.gradle.kts", "build.gradle.kts",
                 "vitrine-render-engine/build.gradle.kts", "vitrine-video-app/build.gradle.kts"):
        path = ROOT / name
        if path.is_file():
            result.append(path)
    return sorted(set(result))

def preserve() -> None:
    files = module_files()
    archive = OUT / "post-781b3b2-sources.zip"
    manifest = {"reference_commit": REF, "archive": archive.name,
                "v17_untouched": True, "files": {}}
    with zipfile.ZipFile(archive, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6, allowZip64=True) as z:
        for path in files:
            rel = path.relative_to(ROOT).as_posix()
            data = path.read_bytes()
            z.writestr("current/" + rel, data)
            manifest["files"][rel] = {"sha256": sha(data), "bytes": len(data)}
    v17_rows = []
    for path in sorted(V17.rglob("*")):
        if path.is_file():
            data = path.read_bytes()
            v17_rows.append(f"{sha(data)}  {path.relative_to(ROOT).as_posix()}")
    (OUT / "v17-avant-separation.sha256").write_text("\n".join(v17_rows) + "\n")
    (OUT / "archive-manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n")
    print(f"Preserved {len(files)} files; V17: {len(v17_rows)} files unchanged on disk")

def restore_tree(prefix: str) -> None:
    root = ROOT / prefix
    if root.exists():
        for path in sorted(root.rglob("*"), reverse=True):
            if path.is_file() or path.is_symlink():
                path.unlink()
    for name in git_paths(prefix):
        target = ROOT / name
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(git_bytes(name))
    print(f"Restored {len(git_paths(prefix))} reference files under {prefix}")

def restore_packages_and_music() -> None:
    for prefix in ("vitrine-video-app/src/main/assets/packages",
                   "vitrine-video-app/src/main/assets/music",
                   "vitrine-render-engine/src/main/assets"):
        root = ROOT / prefix
        if root.exists():
            for path in sorted(root.rglob("*"), reverse=True):
                if path.is_file() or path.is_symlink():
                    path.unlink()
    for name in git_paths("vitrine-video-app/src/main/assets/packages"):
        if Path(name).name not in EIGHT:
            continue
        target = ROOT / name
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(git_bytes(name))
    for prefix in ("vitrine-video-app/src/main/assets/music", "vitrine-render-engine/src/main/assets"):
        for name in git_paths(prefix):
            target = ROOT / name
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(git_bytes(name))
    # The historical Beauty source ZIP is evidence only, never an APK asset.
    historical = OUT / "archives-historiques/BEAUTE-T1-1.0.1.zip"
    historical.parent.mkdir(parents=True, exist_ok=True)
    historical.write_bytes(git_bytes("vitrine-video-app/src/main/assets/packages/BEAUTE-T1-1.0.1.zip"))
    print("Restored eight operational ZIPs and historical music; Beauty ZIP kept outside assets")

def main() -> None:
    preserve()
    for prefix in (
        "vitrine-render-engine/src/main/kotlin",
        "vitrine-render-engine/src/test",
        "vitrine-render-engine/src/androidTest",
        "vitrine-video-app/src/main/kotlin",
        "vitrine-video-app/src/test",
        "vitrine-video-app/src/androidTest",
        "vitrine-video-app/src/main/res",
    ):
        restore_tree(prefix)
    restore_packages_and_music()
    # Remove post-baseline operational configuration/assets, already archived above.
    for prefix in ("vitrine-video-app/src/main/assets/config", "vitrine-video-app/src/main/assets/fonts"):
        root = ROOT / prefix
        if root.exists():
            shutil.rmtree(root)
    print("Baseline restoration complete; V17 and non-V17 mockup source trees were not restored or deleted")

if __name__ == "__main__":
    main()
