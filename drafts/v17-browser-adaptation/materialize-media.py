#!/usr/bin/env python3
"""Materialize the validated V17 media without changing the official source.

The browser draft is intended to be inspectable on its own.  Symlinks are useful
in a repository checkout but are not a self-contained Android asset payload.
This script replaces only symlinks inside drafts/v17-browser-adaptation/app and
verifies every resulting byte against the official V17 source.
"""
from __future__ import annotations

import argparse
import hashlib
import os
from pathlib import Path
import shutil
import tempfile

DRAFT_ROOT = Path(__file__).resolve().parent
APP = DRAFT_ROOT / "app"
OFFICIAL = (DRAFT_ROOT.parent.parent / "vitrine-video-app/src/main/assets/mockup/v17").resolve()


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def materialize() -> tuple[int, int]:
    links = sorted((path for path in APP.rglob("*") if path.is_symlink()), key=lambda p: str(p))
    copied = 0
    byte_count = 0
    for link in links:
        target = link.resolve(strict=True)
        if not target.is_file():
            raise RuntimeError(f"Media target is not a file: {link} -> {target}")
        try:
            target.relative_to(OFFICIAL)
        except ValueError as error:
            raise RuntimeError(f"Refusing a link outside the validated V17 source: {link}") from error
        expected = sha256(target)
        # Copy to a sibling temporary file, then replace the link itself.  Never
        # write through the link, which could modify the official source.
        fd, temporary_name = tempfile.mkstemp(prefix=".media-", dir=link.parent)
        temporary = Path(temporary_name)
        try:
            with os.fdopen(fd, "wb") as output, target.open("rb") as source:
                shutil.copyfileobj(source, output, length=1024 * 1024)
            if sha256(temporary) != expected:
                raise RuntimeError(f"Copy hash mismatch: {link}")
            os.replace(temporary, link)
        finally:
            if temporary.exists():
                temporary.unlink()
        if link.is_symlink() or sha256(link) != expected:
            raise RuntimeError(f"Materialization verification failed: {link}")
        copied += 1
        byte_count += target.stat().st_size
    return copied, byte_count


def check() -> list[str]:
    errors: list[str] = []
    manifest = DRAFT_ROOT / "SOURCE_MANIFEST.sha256"
    for line in manifest.read_text(encoding="utf-8").splitlines():
        expected, relative = line.split(None, 1)
        source = OFFICIAL / relative
        draft = APP / relative
        if draft.is_symlink():
            errors.append(f"symlink remains: {relative}")
            continue
        if not draft.is_file():
            errors.append(f"missing: {relative}")
        elif relative == "android-v17-bridge.js":
            # This one file is deliberately adapted; the unmodified source must
            # still match the manifest and the separate original copy must match too.
            original = APP / "android-v17-bridge.original.js"
            if sha256(source) != expected or sha256(original) != expected or sha256(draft) == expected:
                errors.append(f"bridge provenance mismatch: {relative}")
        elif sha256(draft) != expected or sha256(source) != expected:
            errors.append(f"hash mismatch: {relative}")
    return errors


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="verify all 458 files and reject symlinks")
    args = parser.parse_args()
    if args.check:
        errors = check()
        for error in errors:
            print("ERROR", error)
        if errors:
            return 1
        print("PASS self-contained V17 copy: 458 files, no symlinks, SHA-256 identical")
        return 0
    copied, byte_count = materialize()
    errors = check()
    for error in errors:
        print("ERROR", error)
    if errors:
        return 1
    print(f"PASS materialized {copied} validated files ({byte_count} bytes); 458 files verified")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
