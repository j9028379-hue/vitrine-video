#!/usr/bin/env python3
"""Sert le simulateur en version légère : la page d'abord, chaque média à la demande.

Usage : python3 serve_simulator.py [port]   (8080 par défaut)
Source unique : ../VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html, relu dès qu'il change.
"""
import base64, gzip, hashlib, http.server, json, os, re, sys, threading

SRC = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html')
TEXT = ('text/css', 'text/javascript', 'text/html')
STATE, LOCK = {}, threading.Lock()


def load():
    with LOCK:
        m = os.path.getmtime(SRC)
        if STATE.get('m') == m:
            return STATE['page'], STATE['files']
        s = open(SRC, encoding='utf-8').read()
        ver = hashlib.sha256(s.encode()).hexdigest()[:12]
        grab = lambda i: json.loads(re.search(r'<script type="application/json" id="%s">(.*?)</script>' % i, s, re.S)[1])
        files, mime = {}, {str(i): t for t, i in grab('vf').values()}

        def media(x):
            payload = base64.b64decode(x[2])
            # Les blocs texte restent dans la page pour vtxt(); les exposer aussi
            # permet aux audits HTTP de vérifier tous les identifiants de vf.
            files['m/' + x[1]] = (mime[x[1]], payload)
            if mime[x[1]] in TEXT:
                return x[0]
            return ''
        for k, v in grab('imgs').items():
            files['i/' + k] = ('image/webp', base64.b64decode(v))
        data = grab('data')
        for k, v in data.pop('avant').items():
            files['a/' + k] = ('image/webp', base64.b64decode(v))
        s = re.sub(r'<script type="application/json" id="imgs">.*?</script>', '', s, flags=re.S)
        s = re.sub(r'<script type="text/plain" id="b(\d+)">([^<]*)</script>', media, s)
        blob = json.dumps(data, ensure_ascii=False, separators=(',', ':')).replace('</', '<\\/')
        s = re.sub(r'(<script type="application/json" id="data">).*?(</script>)', lambda x: x[1] + blob + x[2], s, flags=re.S)
        for d in ('img-src', 'font-src', 'media-src'):
            s = s.replace(d + ' ', d + " 'self' ", 1)
        # Les audits et les appels du simulateur utilisent fetch()/HEAD sur la
        # même origine ; default-src 'none' seul les bloquerait.
        csp_anchor = "default-src 'none';"
        if csp_anchor not in s:
            raise ValueError('SIMULATOR_CSP_DEFAULT_SRC_MISSING')
        s = s.replace(csp_anchor, csp_anchor + " connect-src 'self';", 1)
        s = s.replace('</head>', '<script>window.__NET="/f/%s/"</script></head>' % ver, 1)
        STATE.update(m=m, page=gzip.compress(s.encode(), 9), files=files)
        return STATE['page'], files


class Handler(http.server.BaseHTTPRequestHandler):
    protocol_version = 'HTTP/1.1'

    def reply(self, code, body=b'', **h):
        self.send_response(code)
        for k, v in h.items():
            self.send_header(k.replace('_', '-'), v)
        self.send_header('Content-Length', str(len(body)))
        self.end_headers()
        if self.command != 'HEAD':
            try:
                self.wfile.write(body)
            except (BrokenPipeError, ConnectionResetError):
                # Les lecteurs média annulent leurs Range quand une page est
                # fermée ; ce n'est pas une erreur de ressource ou de serveur.
                pass

    def do_GET(self):
        page, files = load()
        path = self.path.split('?')[0]
        if path in ('/', '/index.html'):
            return self.reply(
                200, page,
                Content_Type='text/html; charset=utf-8', Content_Encoding='gzip',
                Cache_Control='no-store, no-cache, must-revalidate, max-age=0',
                Pragma='no-cache', Expires='0', Clear_Site_Data='"cache"',
            )
        f = files.get(path.split('/', 3)[3]) if path.startswith('/f/') and path.count('/') >= 4 else None
        if not f:
            return self.reply(404)
        mime, b = f
        # Une ancienne page peut encore être conservée par le navigateur ou le
        # proxy de l'aperçu. Ne jamais figer les CSS/JS : la version du document
        # change, mais un rechargement doit aussi récupérer les styles actuels.
        cache = 'no-store' if mime in TEXT else 'public, max-age=31536000, immutable'
        h = dict(Content_Type=mime, Cache_Control=cache, Accept_Ranges='bytes', Access_Control_Allow_Origin='*')
        r = re.fullmatch(r'bytes=(\d*)-(\d*)', self.headers.get('Range', ''))
        if r and (r[1] or r[2]):
            a = int(r[1]) if r[1] else max(0, len(b) - int(r[2]))
            z = min(int(r[2]), len(b) - 1) if r[1] and r[2] else len(b) - 1
            if a > z:
                return self.reply(416, Content_Range='bytes */%d' % len(b))
            return self.reply(206, b[a:z + 1], Content_Range='bytes %d-%d/%d' % (a, z, len(b)), **h)
        self.reply(200, b, **h)

    do_HEAD = do_GET

    def log_message(self, *a):
        pass


if __name__ == '__main__':
    http.server.ThreadingHTTPServer(('0.0.0.0', int(sys.argv[1]) if len(sys.argv) > 1 else 8080), Handler).serve_forever()
