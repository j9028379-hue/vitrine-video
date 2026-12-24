#!/usr/bin/env python3
"""Builds the proposal from the OFFICIAL sector screen (read only) plus support.css and support.js."""
import base64, json, pathlib, re

HERE = pathlib.Path(__file__).resolve().parent
SRC = HERE.parents[2] / "engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE/MAQUETTE-BILINGUE"
MIME = {".webp": "image/webp", ".woff2": "font/woff2", ".svg": "image/svg+xml"}

def data(path):
    return f"data:{MIME[path.suffix]};base64,{base64.b64encode(path.read_bytes()).decode()}"

def css(path):
    return re.sub(r"url\(['\"]?([^)'\"]+)['\"]?\)", lambda m: m[0] if m[1].startswith("data:") else f"url({data((path.parent / m[1].split('?')[0]).resolve())})", path.read_text())

page = (SRC / "parcours/index.html").read_text()
page = re.sub(r"<script>if\(new URL.*?</script>", "", page)
page = re.sub(r'<script src="\.\./assets/touch.*?</script>', "", page)
page = re.sub(r'<link rel="stylesheet" href="([^"?]+)[^"]*">', lambda m: f"<style>{css((SRC / 'parcours' / m[1]).resolve())}</style>", page)
script = (SRC / "parcours/parcours.js").read_text().replace("location.search", "window.PARAMS")
images = {name: data(SRC / f"parcours/assets/{name}") for name in ("commerce.webp", "coiffure.webp", "resto.webp")}
assert "'assets/'+item.img+'?v=crop6'" in script
script = script.replace("'assets/'+item.img+'?v=crop6'", f"{json.dumps(images)}[item.img]")
glyph = (HERE / "whatsapp-path.txt").read_text().strip()
support = (HERE / "support.js").read_text().replace("__WHATSAPP__", glyph)
page = re.sub(r'<script src="parcours\.js.*?</script>', lambda _: f"<script>window.PARAMS='?ecran=secteurs&lang=__LANG__';window.vitrineSupport=__HOST__;</script><script>{script}</script><script>{support}</script><script>__AFTER__</script>", page)
page = page.replace("</head>", f"<style>{(HERE / 'support.css').read_text()}</style></head>")
board = (HERE / "board.html").read_text().replace("__PAGE__", json.dumps(page).replace("</", "<\\/"))
(HERE / "PROPOSITION_SUPPORT_CLIENT.html").write_text(board)
print("built", len(board) // 1024, "KB")
