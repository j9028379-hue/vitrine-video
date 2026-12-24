#!/usr/bin/env python3
"""Live preview of the official mockup, read only. Only the answers of the phone are simulated."""
import http.server, os, pathlib, urllib.parse

HERE = pathlib.Path(__file__).resolve().parent
SRC = HERE.parents[2] / "engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE/MAQUETTE-BILINGUE"

NAV = """<script>(()=>{const lang=new URLSearchParams(location.search).get('lang')==='en'?'en':'fr',root=location.pathname.split('/')[1];
const go=(page,params={},l=lang)=>location.assign('/'+root+'/'+page+'?'+new URLSearchParams({lang:l,...params}));
const on=(name,act)=>document.addEventListener('vitrine:'+name+'-action',e=>{e.preventDefault();act(e.detail||{})});
const sectors=()=>go('parcours/index.html',{ecran:'secteurs'}),home=()=>go('etapes/index.html',{ecran:'accueil'});
on('etapes',d=>{if(d.action==='language')return go('etapes/index.html',{ecran:'langue'},d.selected||d.language);if(d.action==='back')return go('etapes/index.html',{ecran:'langue'});if(d.action==='next')d.screen==='langue'?home():sectors()});
on('parcours',d=>{if(d.action==='back')return d.screen==='secteurs'?home():sectors();if(d.action!=='select')return;
 if(d.screen==='secteurs')d.choice==='beaute'?go('parcours/index.html',{ecran:'specialites'}):go('presentations/index.html',{ecran:d.choice==='resto'?'restauration':'commerce'});
 else if(d.screen==='specialites')go('presentations/index.html',{ecran:d.choice})});
on('presentation',d=>{if(d.action==='back')['commerce','restauration'].includes(d.screen)?sectors():go('parcours/index.html',{ecran:'specialites'});
 else if(['commerce','restauration'].includes(d.screen))go('formats/index.html',{secteur:d.screen});else go('parcours/index.html',{ecran:'formats-beaute',specialite:d.screen})});
on('formats',d=>{if(d.action==='back')history.back()});
})()</script>"""

HOST = """<script>window.vitrineSupport={promise:()=>'',isOnline:()=>localStorage.getItem('support-demo')!=='offline',
contact:()=>new Promise(ok=>setTimeout(()=>{const n=document.createElement('div');n.setAttribute('role','status');n.style.cssText='position:fixed;z-index:60;left:16px;right:16px;top:16px;padding:14px 16px;border-radius:14px;background:#042459;color:#fff;font:600 15px/1.4 sans-serif;box-shadow:0 6px 20px rgba(0,0,0,.3)';
n.textContent=document.documentElement.lang==='en'?'Demo: the WhatsApp conversation opens here.':'Démonstration : la conversation WhatsApp s’ouvre ici.';document.body.append(n);setTimeout(()=>n.remove(),4000);ok('opened')},500))}</script>"""

HOME = """<!doctype html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Maquette officielle</title><style>
*{box-sizing:border-box}body{margin:0;background:#EAF0F8;color:#042459;font:16px/1.45 system-ui,sans-serif}header{display:flex;gap:12px;align-items:center;justify-content:center;padding:12px 16px}b{font-size:18px}
select{font:600 15px system-ui,sans-serif;min-height:44px;padding:8px 12px;border:1.5px solid #042459;border-radius:12px;background:#fff;color:#042459}
iframe{display:block;width:100%;max-width:390px;height:calc(100dvh - 68px);max-height:844px;margin:auto;border:0;background:#fff;box-shadow:0 10px 34px rgba(4,36,89,.2)}
</style></head><body><header><b>Maquette officielle</b><select id="net" aria-label="Internet"><option value="online">Avec Internet</option><option value="offline">Sans Internet</option></select></header>
<iframe title="Maquette officielle" src="/maquette/parcours/index.html?ecran=secteurs&lang=fr"></iframe>
<script>const net=document.querySelector('#net');localStorage.setItem('support-demo','online');net.onchange=()=>localStorage.setItem('support-demo',net.value)</script></body></html>"""


class Handler(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(SRC), **kwargs)

    def do_GET(self):
        url = urllib.parse.urlsplit(self.path)
        if url.path == "/":
            return self.page(HOME)
        version, _, rest = url.path.lstrip("/").partition("/")
        if version != "maquette":
            return self.send_error(404)
        self.path = f"/{rest}" + (f"?{url.query}" if url.query else "")
        file = pathlib.Path(self.translate_path(self.path))
        if file.suffix != ".html" or not file.is_file():
            return super().do_GET()
        extra = NAV
        if rest == "parcours/index.html":
            extra += HOST
        self.page(file.read_text().replace("</body>", extra + "</body>"))

    def page(self, text):
        body = text.encode()
        self.send_response(200)
        self.send_header("Content-Type", "text/html; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)


http.server.ThreadingHTTPServer(("0.0.0.0", int(os.environ.get("PORT", "8090"))), Handler).serve_forever()
