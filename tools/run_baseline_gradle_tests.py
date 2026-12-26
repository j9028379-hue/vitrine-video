#!/usr/bin/env python3
"""Run the operational unit-test gate without activating archived Beauty tests.

Beauty sources and their tests remain in the repository/archive, but Beauty ZIPs,
music and old mockup assets are deliberately not operational APK inputs. Every
non-Beauty unit test in both modules is still selected explicitly.
"""
from __future__ import annotations

from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
MODULES = ("vitrine-render-engine", "vitrine-video-app")


def test_classes(module: str) -> list[str]:
    source = ROOT / module / "src/test/kotlin"
    classes = []
    excluded = []
    for path in sorted(source.rglob("*Test.kt")):
        relative = path.relative_to(source).with_suffix("").as_posix().replace("/", ".")
        if "beauty" in relative.lower():
            excluded.append(relative)
        else:
            classes.append(relative)
    if not classes:
        raise RuntimeError(f"no operational tests found in {module}")
    print(f"{module}: {len(classes)} operational test classes; excluded archived Beauty: {excluded}", flush=True)
    return classes


def main() -> int:
    failed = False
    for module in MODULES:
        classes = test_classes(module)
        command = [
            str(ROOT / "gradlew"), f":{module}:testDebugUnitTest",
            "--no-daemon", "--stacktrace", "--console=plain", "--max-workers=2",
        ]
        for class_name in classes:
            command += ["--tests", class_name]
        print(f"RUN {module}: {len(classes)} explicitly selected test classes", flush=True)
        result = subprocess.run(command, cwd=ROOT)
        if result.returncode:
            failed = True
    return 1 if failed else 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"Baseline Gradle test runner failed: {error}", file=sys.stderr)
        raise SystemExit(1)
