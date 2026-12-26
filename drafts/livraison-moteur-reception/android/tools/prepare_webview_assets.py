#!/usr/bin/env python3
"""Create a disposable, deterministic WebView asset tree for Android packaging.

V17 is the base because its media are tracked despite the repository ignore
rules. The isolated delivery copy is overlaid second, so its reviewed HTML/JS
wins. No source directory is modified and no pack is copied from V17.
"""
from __future__ import annotations

import argparse
import os
import shutil
from pathlib import Path


def copy_tree(source: Path, destination: Path) -> int:
    count = 0
    for path in sorted(source.rglob("*")):
        if not path.is_file():
            continue
        relative = path.relative_to(source)
        target = destination / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        # copy2 follows the ordinary files used by the mockup. The isolated
        # copy's contract test separately rejects symbolic links.
        shutil.copy2(path, target)
        count += 1
    return count


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--v17", type=Path, required=True)
    parser.add_argument("--overlay", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    v17 = args.v17.resolve()
    overlay = args.overlay.resolve()
    output = args.output.resolve()
    if not v17.is_dir() or not overlay.is_dir():
        raise SystemExit("V17 and isolated app directories are required")
    if output in {v17, overlay} or output == Path(output.anchor):
        raise SystemExit("unsafe asset output path")
    if output.name != "delivery-web-assets" or "build" not in output.parts:
        raise SystemExit("output must be a generated delivery-web-assets directory under build/")

    # The output is always a Gradle build directory supplied by the caller.
    # Remove only that generated tree, never a source or repository root.
    temporary = output.with_name(output.name + ".tmp")
    if temporary.exists():
        shutil.rmtree(temporary)
    temporary.mkdir(parents=True)
    try:
        base_count = copy_tree(v17, temporary)
        overlay_count = copy_tree(overlay, temporary)
        if output.exists():
            shutil.rmtree(output)
        os.replace(temporary, output)
    finally:
        if temporary.exists():
            shutil.rmtree(temporary)
    print(f"Prepared WebView assets: {base_count} V17 files + {overlay_count} isolated files -> {output}")


if __name__ == "__main__":
    main()
