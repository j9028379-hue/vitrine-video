#!/usr/bin/env python3
"""Verify that the delivery application contains verbatim Git reference sources."""
from __future__ import annotations

import argparse
import hashlib
import re
import subprocess
import sys
from pathlib import Path, PurePosixPath

REFERENCE_COMMIT = "781b3b2667ae18704f0f1ceaa3ceb06646556b37"
EXPECTED_SOURCES = 61
ROW = re.compile(r"^([0-9a-f]{64})  (.+)$")


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def safe_relative(value: str) -> Path:
    pure = PurePosixPath(value)
    if pure.is_absolute() or ".." in pure.parts or not pure.parts:
        raise ValueError(f"unsafe source path: {value}")
    return Path(*pure.parts)


def reference_path(relative: Path) -> str:
    value = relative.as_posix()
    if value.startswith("com/vitrinevideo/engine/"):
        return "vitrine-render-engine/src/main/kotlin/" + value
    if value.startswith("com/vitrinevideo/app/"):
        return "vitrine-video-app/src/main/kotlin/" + value
    raise ValueError(f"source is outside the reference engine/app packages: {value}")


def git_show(repo: Path, commit: str, path: str) -> bytes:
    result = subprocess.run(
        ["git", "show", f"{commit}:{path}"],
        cwd=repo,
        check=True,
        capture_output=True,
    )
    return result.stdout


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo", type=Path, default=Path.cwd())
    parser.add_argument("--require-tracked", action="store_true")
    args = parser.parse_args()
    repo = args.repo.resolve()
    delivery = repo / "drafts/livraison-moteur-reception"
    android = delivery / "android"
    kotlin_root = android / "webview/app/src/main/kotlin"
    manifest = android / "SOURCE_EXACT_781B3B2.sha256"
    rows: list[tuple[str, Path]] = []
    for line in manifest.read_text(encoding="utf-8").splitlines():
        match = ROW.fullmatch(line)
        if not match:
            raise ValueError(f"invalid manifest row: {line!r}")
        rows.append((match.group(1), safe_relative(match.group(2))))
    if len(rows) != EXPECTED_SOURCES:
        raise ValueError(f"expected {EXPECTED_SOURCES} sources, found {len(rows)}")
    if len({relative for _, relative in rows}) != len(rows):
        raise ValueError("duplicate source path in manifest")

    actual = {
        path.relative_to(kotlin_root)
        for path in kotlin_root.rglob("*.kt")
        if path.is_file()
    }
    expected = {relative for _, relative in rows}
    if actual != expected:
        raise ValueError(
            f"source set differs from manifest: missing={sorted(expected - actual)}, "
            f"extra={sorted(actual - expected)}"
        )

    tracked: set[str] | None = None
    if args.require_tracked:
        result = subprocess.run(
            ["git", "ls-files", "-z"], cwd=repo, check=True, capture_output=True
        )
        tracked = {item for item in result.stdout.decode("utf-8").split("\0") if item}

    for expected_hash, relative in rows:
        destination = kotlin_root / relative
        if destination.is_symlink() or not destination.is_file():
            raise ValueError(f"missing or non-regular source: {destination}")
        data = destination.read_bytes()
        if sha256(data) != expected_hash:
            raise ValueError(f"manifest hash mismatch: {relative}")
        original = reference_path(relative)
        git_data = git_show(repo, REFERENCE_COMMIT, original)
        if data != git_data:
            raise ValueError(f"not a verbatim Git blob: {original}")
        if tracked is not None:
            required = {
                destination.relative_to(repo).as_posix(),
                manifest.relative_to(repo).as_posix(),
            }
            missing = required - tracked
            if missing:
                raise ValueError(f"required files are not tracked by Git: {sorted(missing)}")

    gradle = (android / "webview/app/build.gradle.kts").read_text(encoding="utf-8")
    for binary in ("vitrine-engine.jar", "vitrine-capture-chain.jar"):
        if binary in gradle:
            raise ValueError(f"delivery application still references binary {binary}")
    if 'id("org.jetbrains.kotlin.android")' not in gradle:
        raise ValueError("delivery application is not configured for Kotlin sources")

    print(
        f"PASS sources exact Git {REFERENCE_COMMIT[:7]} : {len(rows)} fichiers, "
        "SHA-256 et blobs Git identiques ; aucun JAR moteur/capture dans delivery."
    )
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"FAIL sources exact Git : {error}", file=sys.stderr)
        raise SystemExit(1)
