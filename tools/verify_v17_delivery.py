#!/usr/bin/env python3
"""Audit the V17 delivery surface, in source mode or inside a built APK.

This is deliberately scoped to the eight operational Commerce/Restauration
packages. It does not claim CameraX, Media3, a new MP4 render, or phone execution.
The older assembly/vision diagnostics remain separate historical tools.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
V17 = ASSETS / "mockup/v17"
HOST = ROOT / "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java"
CAPTURE = ROOT / "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/CaptureActivity.java"
MANIFEST = ROOT / "drafts/separation-baseline-781b3b2/baseline-huit-gabarits.json"

REQUIRED_V17 = (
    "etapes/index.html",
    "previsualisation/vue.html",
    "previsualisation/vue.js",
    "resultat/index.html",
    "resultat/resultat.js",
    "pass/index.html",
    "pass/pass.js",
    "suite/questions-v10.js",
    "suite/devise.js",
    "suite/suite.js",
    "scenes/guide.html",
    "scenes/guide.js",
    "scenes/donnees-scenes.js",
)
OLD_SURFACES = (
    "mockup/vitrine-video-maquette.html",
    "mockup/android-bridge.js",
    "mockup/android-host.css",
    "mockup/v10/index.html",
)


def digest(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def require(condition: bool, message: str, errors: list[str]) -> None:
    if not condition:
        errors.append(message)


def source_text(relative: str) -> str:
    return (ROOT / relative).read_text(encoding="utf-8")


def check_sources(errors: list[str]) -> None:
    host = source_text(HOST.relative_to(ROOT).as_posix())
    capture = source_text(CAPTURE.relative_to(ROOT).as_posix())
    transport = source_text("vitrine-video-app/src/main/assets/livraison-moteur-native.js")
    adapter = source_text("vitrine-video-app/src/main/assets/livraison-moteur-adapter.js")

    # Check the actual launcher and the actual injected transport, not the unused
    # historical android-v17-bridge.js facade.
    for needle in (
        'addJavascriptInterface(new NativeBridge(), "__vitrineNative")',
        'webView.loadUrl("file:///android_asset/mockup/v17/etapes/index.html',
        "injectBaselineWebAdapter()",
        "pack-contracts.js",
        "livraison-moteur-native.js",
        "livraison-moteur-adapter.js",
        "window.__vitrineNativeReceive",
        "localMediaResponse",
        "mp4Response",
        '"Film.mp4"',
        "CreditLedger",
        "handleRenderSuccess",
        "startRender",
    ):
        require(needle in host, f"DeliveryMainActivity: symbole/route absent: {needle}", errors)
    require(
        host.index("pack-contracts.js") < host.index("livraison-moteur-native.js")
        < host.index("livraison-moteur-adapter.js"),
        "DeliveryMainActivity: ordre d’injection des contrats/transport/adaptateur incorrect",
        errors,
    )
    for needle in ("window.__vitrineNative", "host.request", "__vitrineNativeReceive"):
        require(needle in transport, f"transport natif: symbole absent: {needle}", errors)
    for needle in (
        "vitrine:livraison-moteur",
        "vitrine:livraison-moteur:entree",
        "vitrine:scene-action",
        "vitrine:review-action",
        "vitrine:result-action",
        "vitrine:pass-action",
        "vitrine:renouvellement-action",
        "setRenderResult",
    ):
        require(needle in adapter, f"adaptateur V17: route/surface absente: {needle}", errors)

    # CameraX and the native four-scene boundary remain in the delivered Java
    # sources; no historical engine source is rewritten by this audit.
    for needle in ("CameraXSceneRecorder", "bindPreview", "onRecordingFinished", "scene < 1 || scene > 4"):
        require(needle in capture, f"CaptureActivity: chaîne CameraX/scène absente: {needle}", errors)
    require((ROOT / "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/CreditLedger.java").is_file(),
            "CreditLedger.java absent", errors)

    for relative in REQUIRED_V17:
        path = V17 / relative
        require(path.is_file() and path.stat().st_size > 0, f"asset V17 absent/vide: {relative}", errors)
    for relative in ("resultat/resultat.js", "pass/pass.js", "previsualisation/vue.js"):
        text = (V17 / relative).read_text(encoding="utf-8")
        require("videoUri" in text or "vitrine:" in text, f"lecteur/écran V17 non câblé: {relative}", errors)
    result = (V17 / "resultat/resultat.js").read_text(encoding="utf-8")
    require("credits" in result and "setRenderResult" in result,
            "écran Résultat: progression/crédits non reliés", errors)

    for relative in OLD_SURFACES:
        require(not (ASSETS / relative).exists(), f"ancien écran encore présent: {relative}", errors)
    package_json = json.loads((ROOT / "package.json").read_text(encoding="utf-8"))
    require("test:v17-operational" in package_json.get("scripts", {}),
            "package.json: test:v17-operational absent", errors)

    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    expected = manifest["templates"]
    require(len(expected) == 8, "la baseline doit contenir huit gabarits", errors)
    actual_packages = {p.name for p in (ASSETS / "packages").glob("*.zip")}
    require(actual_packages == set(expected), f"inventaire ZIP incorrect: {sorted(actual_packages)}", errors)
    contracts = json.loads((ASSETS / "pack-contracts.json").read_text(encoding="utf-8"))
    require(len(contracts.get("templates", {})) == 8, "pack-contracts doit contenir huit formats", errors)
    for name, row in expected.items():
        path = ASSETS / "packages" / name
        data = path.read_bytes() if path.is_file() else b""
        require(bool(data), f"ZIP absent: {name}", errors)
        require(digest(data) == row["sha256"], f"SHA-256 ZIP incorrect: {name}", errors)
        require(len(data) == row["bytes"], f"taille ZIP incorrecte: {name}", errors)
    for pack in contracts.get("templates", {}).values():
        path = ASSETS / pack["asset"]
        require(path.is_file(), f"ZIP du contrat absent: {pack['asset']}", errors)
        if path.is_file():
            require(digest(path.read_bytes()) == pack["packSha256"],
                    f"contrat/hash incohérent: {pack['asset']}", errors)
        require(len(pack.get("durations", [])) == 4, f"quatre durées requises: {pack['asset']}", errors)
        require(all(field.get("id", "").startswith("q-") for field in pack.get("fields", [])),
                f"identifiants de questionnaire V17 incorrects: {pack['asset']}", errors)
    require(not any("BEAUTE" in name.upper() for name in actual_packages),
            "un ZIP Beauté ne doit pas entrer dans la baseline", errors)
    require(not any(p.is_file() and "BEAUTE" in p.parts for p in (ASSETS / "music").rglob("*")),
            "une bibliothèque musicale Beauté ne doit pas entrer dans la baseline", errors)


def check_apk(apk: Path, errors: list[str]) -> None:
    require(apk.is_file() and apk.stat().st_size > 0, f"APK absent/vide: {apk}", errors)
    if not apk.is_file():
        return
    with zipfile.ZipFile(apk) as archive:
        names = set(archive.namelist())
        require(any(name == "classes.dex" or (name.startswith("classes") and name.endswith(".dex"))
                    for name in names), "APK sans DEX", errors)
        for relative in OLD_SURFACES:
            require("assets/" + relative not in names, f"ancien écran dans l’APK: {relative}", errors)
        for relative in REQUIRED_V17:
            member = "assets/mockup/v17/" + relative
            require(member in names, f"asset V17 absent de l’APK: {member}", errors)
        for name in ("pack-contracts.json", "pack-contracts.js", "livraison-moteur-adapter.js",
                     "livraison-moteur-native.js"):
            member = "assets/" + name
            require(member in names, f"adaptateur/contrat absent de l’APK: {member}", errors)
            source = ASSETS / name
            if member in names and source.is_file():
                require(archive.read(member) == source.read_bytes(), f"asset modifié dans l’APK: {member}", errors)
        manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
        for name, row in manifest["templates"].items():
            member = "assets/packages/" + name
            require(member in names, f"ZIP absent de l’APK: {name}", errors)
            if member in names:
                data = archive.read(member)
                require(digest(data) == row["sha256"], f"SHA-256 ZIP incorrect dans l’APK: {name}", errors)
                require(len(data) == row["bytes"], f"taille ZIP incorrecte dans l’APK: {name}", errors)
        require(not any(name.startswith("assets/packages/") and "BEAUTE" in name.upper() for name in names),
                "ZIP Beauté présent dans les assets opérationnels de l’APK", errors)
        require(not any(name.startswith("assets/music/BEAUTE") for name in names),
                "bibliothèque musicale Beauté présente dans l’APK", errors)
        require(not any("test-fixtures" in name or "historical-app-assets" in name for name in names),
                "fixture historique présente dans l’APK", errors)
        # The Sync source set must not silently drop any V17 document.
        v17_files = [p for p in V17.rglob("*") if p.is_file()]
        require(len(v17_files) == 458, f"attendu 458 fichiers V17, obtenu {len(v17_files)}", errors)
        for path in v17_files:
            member = "assets/" + path.relative_to(ASSETS).as_posix()
            require(member in names, f"fichier V17 absent de l’APK: {member}", errors)
            if member in names:
                require(archive.read(member) == path.read_bytes(), f"fichier V17 modifié dans l’APK: {member}", errors)
    print(f"APK audité: {apk} ({apk.stat().st_size} octets), SHA-256 {digest(apk.read_bytes())}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path)
    parser.add_argument("--source", action="store_true", help="audit the checkout without an APK")
    args = parser.parse_args()
    errors: list[str] = []
    try:
        check_sources(errors)
        if args.apk:
            check_apk(args.apk.resolve(), errors)
        elif not args.source:
            parser.error("choose --source or --apk")
    except Exception as error:
        errors.append(f"audit interrupted: {error}")
    if errors:
        for error in errors:
            print("FAIL V17 DELIVERY:", error, file=sys.stderr)
        print(f"RESULT V17_DELIVERY=FAIL errors={len(errors)}")
        return 1
    print("PASS V17 DELIVERY: launcher, native transport, four-scene CameraX boundary, eight exact ZIPs,")
    print("V17 questions/currency/previews/results, Film.mp4/credits and old-screen exclusion.")
    print("NON PROUVÉ par cet audit: CameraX, Media3, nouveau MP4, émulateur ou téléphone.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
