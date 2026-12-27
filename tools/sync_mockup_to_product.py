#!/usr/bin/env python3
"""Copy the validated mockup runtime into the Android assets (founder decision 2026-12-23).

The mockup is the only visual source. The product keeps five technical differences,
all applied here: no demo script, the MP3 of the renewal voices (their WAV masters
stay in the mockup), explicit index.html path, creationId carried by the result page,
and a responsive result frame.
Usage: sync_mockup_to_product.py [--check]
"""
from __future__ import annotations
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE/MAQUETTE-BILINGUE"
DST = ROOT / "vitrine-video-app/src/main/assets/mockup/v17"
# Hors parcours (vision) : présents dans la maquette de validation du fondateur,
# jamais livrés dans l'APK (aucun bouton, aucune navigation ne les atteint).
SKIP = {"assets/parcours-demo.js", "apercu-secteurs-corrige.png", "resultat/apercu.html", "resultat/apercu.js",
        "suite/exemple-questions-orange.html", "scenes/index.html", "previsualisation/index.html"}
UUID = "/^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/"


def once(text: str, old: str, new: str) -> str:
    if text.count(old) != 1:
        raise SystemExit(f"SYNC_ANCHOR:{text.count(old)}:{old[:80]}")
    return text.replace(old, new)


def result_page(s: str) -> str:
    s = once(s, "current={requestId:null,", "current={requestId:null,creationId:null,")
    s = once(s, "function setRenderResult(", f"function safeCreationId(x){{return typeof x==='string'&&{UUID}.test(x)}}\nfunction setRenderResult(")
    s = once(s, "current={requestId:input.requestId||null,", "current={requestId:input.requestId||null,creationId:input.creationId||current.creationId||null,")
    s = once(s, "input.videoId!==current.videoId||", "input.videoId!==current.videoId||(input.creationId&&input.creationId!==current.creationId)||")
    s = once(s, "if(Object.hasOwn(state,'credits'))", "if(Object.hasOwn(state,'creationId')){if(state.creationId===null||safeCreationId(state.creationId)){current.creationId=state.creationId}else throw Error('Identifiant de création invalide')}if(Object.hasOwn(state,'credits'))")
    s = once(s, "$('video-frame').style.aspectRatio=`${w} / ${h}`;", "")  # keeps the responsive frame
    return once(s, "detail:{action,videoId:", "detail:{action,creationId:current.creationId,videoId:")


def expected() -> dict[str, bytes]:
    out = {}
    for path in sorted(SRC.rglob("*")):
        rel = path.relative_to(SRC).as_posix()
        if not path.is_file() or rel in SKIP or rel.endswith(".md"):
            continue
        if rel.startswith("renouvellement/assets/") and rel.endswith(".wav"):
            if not path.with_suffix(".mp3").is_file():
                raise SystemExit(f"RENEWAL_MP3_MISSING: {rel}")
            continue  # master of the MP3 beside it
        data = path.read_bytes()
        if rel.endswith(".html"):
            data = re.sub(rb'\s*<script src="[^"]*parcours-demo\.js[^"]*"></script>', b"", data)
        elif rel == "renouvellement/app.js":
            data = data.replace(b".wav?", b".mp3?")
        elif rel == "suite/suite.js":
            text = once(data.decode(), "'../pass/?lang='", "'../pass/index.html?lang='")
            text, count = re.subn(r"\n\s*if\(q\.get\('demo'\)==='1'&&q\.get\('simulation'\)==='montage'\)\{.*?\{once:true\}\);\s*\}", "", text, flags=re.S)
            if count != 1:
                raise SystemExit("SYNC_ANCHOR:suite demo block")
            data = text.encode()
        elif rel == "resultat/resultat.js":
            data = result_page(data.decode()).encode()
        out[rel] = data
    return out


def extras(expected_rels: set[str]) -> list[str]:
    """Fichiers présents dans le produit mais absents de la maquette source.

    Un écran orphelin livré dans l'APK sans exister dans la source validée
    (cas inspection/, retiré le 25/12) doit être signalé, jamais livré en silence.
    Les .md sont ignorés comme dans expected().
    """
    found = []
    for path in sorted(DST.rglob("*")):
        if not path.is_file():
            continue
        rel = path.relative_to(DST).as_posix()
        if rel.endswith(".md"):
            continue
        if rel not in expected_rels:
            found.append(rel)
    return found


def main() -> None:
    check = "--check" in sys.argv
    exp = expected()
    drift = []
    for rel, data in exp.items():
        target = DST / rel
        if target.is_file() and target.read_bytes() == data:
            continue
        drift.append(rel)
        if not check:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
    orphans = extras(set(exp))
    if check and drift:
        raise SystemExit("MOCKUP_PRODUCT_DRIFT:\n" + "\n".join(drift))
    if check and orphans:
        raise SystemExit("MOCKUP_PRODUCT_EXTRAS:\n" + "\n".join(orphans))
    if not check and orphans:
        for rel in orphans:
            (DST / rel).unlink()
        print(f"MOCKUP_PRODUCT_IDENTICAL: {len(exp)} files, {len(drift)} updated, {len(orphans)} orphans removed")
        return
    print(f"MOCKUP_PRODUCT_IDENTICAL: {len(exp)} files" + ("" if check else f", {len(drift)} updated"))


if __name__ == "__main__":
    main()
