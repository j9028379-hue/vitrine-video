#!/usr/bin/env python3
"""Verify the frozen delivery inputs without modifying V17 or the source ZIP."""
from __future__ import annotations

import argparse
import hashlib
import json
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path, PurePosixPath

ENGINE_SHA256 = "ee7799c1e219d93633947cef3472494a959f639613940fd62a8aee7feb30488f"
CAPTURE_SHA256 = "d113af81e8e114f591d6312614363f7c955c89c08f66f22595fb269b6054d61f"
MEDIA_EXTENSIONS = {".mp3", ".mp4", ".webm", ".jpg", ".jpeg", ".png", ".webp", ".svg", ".woff2", ".ttf"}


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def safe_relative(value: str) -> Path:
    pure = PurePosixPath(value)
    if pure.is_absolute() or ".." in pure.parts:
        raise ValueError(f"unsafe relative path: {value}")
    return Path(*pure.parts)


def verify_manifest(delivery: Path, web_root: Path | None = None) -> int:
    manifest = delivery / "SOURCE_MANIFEST.sha256"
    rows = [line.split("  ", 1) for line in manifest.read_text(encoding="utf-8").splitlines() if "  " in line]
    for expected, relative in rows:
        if web_root is not None and relative.startswith("app/"):
            path = web_root / safe_relative(relative[len("app/"):])
        else:
            path = delivery / safe_relative(relative)
        if not path.is_file() or sha256(path) != expected:
            raise ValueError(f"WebView manifest mismatch: {relative}")
    return len(rows)


def verify_runtime(delivery: Path, zip_path: Path | None) -> int:
    runtime = delivery / "android/assets-runtime"
    manifest = delivery / "android/RUNTIME_MANIFEST.sha256"
    rows = [line.split("  ", 1) for line in manifest.read_text(encoding="utf-8").splitlines() if "  " in line]
    outer = zipfile.ZipFile(zip_path) if zip_path else None
    try:
        for expected, relative in rows:
            path = runtime / safe_relative(relative)
            if not path.is_file() or sha256(path) != expected:
                raise ValueError(f"runtime asset mismatch: {relative}")
            if outer is not None:
                member = "LIVRAISON-MOTEUR/assets-runtime/" + relative
                with outer.open(member) as stream:
                    digest = hashlib.sha256()
                    for block in iter(lambda: stream.read(1024 * 1024), b""):
                        digest.update(block)
                if digest.hexdigest() != expected:
                    raise ValueError(f"ZIP/runtime mismatch: {relative}")
    finally:
        if outer is not None:
            outer.close()
    return len(rows)


def verify_contracts(delivery: Path, repo: Path, zip_path: Path | None) -> int:
    contract_path = delivery / "app/pack-contracts.json"
    document = json.loads(contract_path.read_text(encoding="utf-8"))
    templates = document["templates"]
    if len(templates) != 8:
        raise ValueError("expected eight pack contracts")
    runtime = delivery / "android/assets-runtime"
    v17_packages = repo / "vitrine-video-app/src/main/assets/packages"
    outer = zipfile.ZipFile(zip_path) if zip_path else None
    try:
        for format_id, pack in templates.items():
            asset = runtime / safe_relative(pack["asset"])
            if not asset.is_file() or sha256(asset) != pack["packSha256"]:
                raise ValueError(f"pack contract mismatch: {format_id}")
            old = v17_packages / asset.name
            if old.is_file() and sha256(old) == pack["packSha256"]:
                raise ValueError(f"refusing V17 package substitution: {asset.name}")
            if outer is not None:
                member = "LIVRAISON-MOTEUR/assets-runtime/packages/" + asset.name
                if hashlib.sha256(outer.read(member)).hexdigest() != pack["packSha256"]:
                    raise ValueError(f"ZIP pack mismatch: {asset.name}")
    finally:
        if outer is not None:
            outer.close()
    if zip_path:
        # Regenerate in a temporary directory and compare the semantic JSON, not
        # formatting or the generated JavaScript wrapper.
        with tempfile.TemporaryDirectory(prefix="vitrine-contract-") as temporary:
            output = Path(temporary) / "contracts.json"
            subprocess.run([
                sys.executable, str(delivery / "android/tools/generate_pack_contracts.py"),
                "--zip", str(zip_path),
                "--old-questions", str(delivery / "app/suite/questions-v10.js"),
                "--output-json", str(output),
                "--output-js", str(Path(temporary) / "contracts.js"),
            ], check=True, capture_output=True, text=True)
            if json.loads(output.read_text(encoding="utf-8")) != document:
                raise ValueError("pack-contracts.json is stale; regenerate it from the ZIP")
    return len(templates)


def verify_web_media(delivery: Path, repo: Path, web_root: Path | None = None) -> int:
    app = web_root or delivery / "app"
    v17 = repo / "vitrine-video-app/src/main/assets/mockup/v17"
    expected = {
        path.relative_to(v17): path
        for path in v17.rglob("*")
        if path.is_file() and path.suffix.lower() in MEDIA_EXTENSIONS
    }
    actual = {
        path.relative_to(app): path
        for path in app.rglob("*")
        if path.is_file() and path.suffix.lower() in MEDIA_EXTENSIONS
    }
    if set(actual) != set(expected):
        missing = sorted(set(expected) - set(actual))
        extra = sorted(set(actual) - set(expected))
        raise ValueError(f"media set differs from V17 (missing={missing[:3]}, extra={extra[:3]})")
    for relative, path in actual.items():
        if sha256(path) != sha256(expected[relative]):
            raise ValueError(f"media differs from validated V17: {relative}")
    return len(actual)


def verify_native_sources(delivery: Path) -> int:
    root = delivery / "android/webview/app/src/main"
    java = root / "java/com/vitrinevideo/delivery"
    required = {
        "DeliveryMainActivity.java": [
            "DeliverySession.get(this)",
            "NativeBridge",
            "TemplatePackageRepository.INSTANCE.ensureLoaded",
            "sessionManager.buildVerifiedRenderInputs",
            "engine.renderPackage",
            "inputs.getResponses()",
            "inputs.getDescriptors()",
            "inputs.getRejectedPreviousSessionIds()",
            "inputs.getRejectedPreviousCaptureSha256s()",
            "TemplatePackageRepository.INSTANCE.publishFinalVideo",
            "sessionManager.onRenderSucceededAndVerified",
        ],
        "CaptureActivity.java": [
            "DeliverySession.get(this)",
            "CameraXSceneRecorder",
            "RecordingCountdown",
            "startRecording",
            "countdown.isRunning()",
            "VitrineMediaPlayer",
            "sessionManager.currentSessionCaptureDir()",
            "sessionManager.onSceneRecordingCompleted",
            "sessionManager.acceptScene",
            "sessionManager.retakeScene",
        ],
        "DeliverySession.java": [
            "private static SessionLifecycleManager manager",
            "AppExecutionMode.REAL_APPLICATION",
            "manager.initialize()",
        ],
        "PlaybackActivity.java": ["VitrineMediaPlayer", "playFile"],
        "PackContract.java": ["durationSec", "responses", "copyPackage"],
    }
    for name, tokens in required.items():
        path = java / name
        text = path.read_text(encoding="utf-8")
        for token in tokens:
            if token not in text:
                raise ValueError(f"native contract missing {token} in {name}")
    for name in ("DeliveryMainActivity.java", "CaptureActivity.java"):
        text = (java / name).read_text(encoding="utf-8")
        for obsolete in ("CaptureStore", "renderZipPackage", "validatedScenes"):
            if obsolete in text:
                raise ValueError(f"obsolete active native contract {obsolete} in {name}")
    for path in java.glob("*.java"):
        text = path.read_text(encoding="utf-8")
        if "SCENE_DURATIONS" in text:
            raise ValueError(f"hard-coded scene durations in {path.name}")
        if "countdown.getRunning()" in text:
            raise ValueError(f"wrong RecordingCountdown accessor in {path.name}; use isRunning()")
    manifest = (root / "AndroidManifest.xml").read_text(encoding="utf-8")
    for permission in ("android.permission.CAMERA", "android.permission.RECORD_AUDIO", "FileProvider"):
        if permission not in manifest:
            raise ValueError(f"manifest missing {permission}")
    gradle = (delivery / "android/webview/app/build.gradle.kts").read_text(encoding="utf-8")
    for token in ("prepare_webview_assets.py", "verifyDeliveryInputs", "process"):
        if token not in gradle:
            raise ValueError(f"Gradle wiring missing {token}")
    return len(list(java.glob("*.java")))


def verify_tracked_inputs(delivery: Path, repo: Path) -> int:
    """Ensure every input needed by CI is present in the Git index/tree."""
    result = subprocess.run(["git", "ls-files", "-z"], cwd=repo, check=True, capture_output=True)
    tracked = {item for item in result.stdout.decode("utf-8").split("\0") if item}
    delivery_root = delivery.relative_to(repo)
    required: set[str] = set()

    def add(path: Path) -> None:
        required.add(path.as_posix())

    add(delivery_root / "SOURCE_MANIFEST.sha256")
    add(delivery_root / "android/RUNTIME_MANIFEST.sha256")
    for jar in ("vitrine-engine.jar", "vitrine-capture-chain.jar"):
        add(delivery_root / "android/apk-preuve/app/libs" / jar)

    runtime_manifest = delivery / "android/RUNTIME_MANIFEST.sha256"
    for line in runtime_manifest.read_text(encoding="utf-8").splitlines():
        if "  " not in line:
            continue
        _, relative = line.split("  ", 1)
        add(delivery_root / "android/assets-runtime" / safe_relative(relative))

    source_manifest = delivery / "SOURCE_MANIFEST.sha256"
    for line in source_manifest.read_text(encoding="utf-8").splitlines():
        if "  " not in line:
            continue
        _, relative = line.split("  ", 1)
        if relative.startswith("app/"):
            web_relative = relative[len("app/"):]
            if Path(web_relative).suffix.lower() in MEDIA_EXTENSIONS:
                # Media are deliberately supplied by the already tracked V17
                # tree, not duplicated as ignored files in the isolated draft.
                add(Path("vitrine-video-app/src/main/assets/mockup/v17") / safe_relative(web_relative))
            else:
                add(delivery_root / safe_relative(relative))
        else:
            add(delivery_root / safe_relative(relative))

    missing = sorted(required - tracked)
    if missing:
        raise ValueError(f"required files are not tracked by Git: {missing[:8]}")
    return len(required)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--delivery", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--repo", type=Path)
    parser.add_argument("--web-root", type=Path, help="fused app root used by CI; defaults to delivery/app")
    parser.add_argument("--require-tracked", action="store_true", help="require all inputs to be tracked by Git")
    parser.add_argument("--no-zip", action="store_true", help="verify repository inputs without reading the source ZIP")
    parser.add_argument("--zip", type=Path, default=Path("google_drive/LIVRAISON-MOTEUR.zip"))
    args = parser.parse_args()
    delivery = args.delivery.resolve()
    repo = (args.repo or delivery.parents[1]).resolve()
    zip_path = None if args.no_zip else (args.zip.resolve() if args.zip and args.zip.exists() else None)
    if zip_path is not None:
        expected_zip = (delivery / "android/SOURCE_ZIP.sha256").read_text(encoding="utf-8").split()[0]
        if sha256(zip_path) != expected_zip:
            raise ValueError("LIVRAISON-MOTEUR.zip SHA-256 mismatch")

    engine = delivery / "android/apk-preuve/app/libs/vitrine-engine.jar"
    capture = delivery / "android/apk-preuve/app/libs/vitrine-capture-chain.jar"
    if sha256(engine) != ENGINE_SHA256 or sha256(capture) != CAPTURE_SHA256:
        raise ValueError("frozen JAR hash mismatch")
    web_root = args.web_root.resolve() if args.web_root else None
    web_count = verify_manifest(delivery, web_root)
    runtime_count = verify_runtime(delivery, zip_path)
    pack_count = verify_contracts(delivery, repo, zip_path)
    media_count = verify_web_media(delivery, repo, web_root)
    native_count = verify_native_sources(delivery)
    tracked_count = verify_tracked_inputs(delivery, repo) if args.require_tracked else 0
    print(f"PASS entrées figées : 2 JAR, {runtime_count} assets runtime, {pack_count} packs, "
          f"{web_count} fichiers WebView, {media_count} médias V17 identiques, {native_count} sources natives contrôlées.")
    if args.require_tracked:
        print(f"PASS suivi Git : {tracked_count} entrées requises présentes dans git ls-files.")


if __name__ == "__main__":
    try:
        main()
    except Exception as error:
        print(f"FAIL entrées figées : {error}", file=sys.stderr)
        raise SystemExit(1)
