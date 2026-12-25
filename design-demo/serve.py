"""Demo-only static server: opening '/' goes straight to the design demo page
(instead of the repository directory listing). Run from the repository root."""
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer


class Handler(SimpleHTTPRequestHandler):
    def send_head(self):
        if self.path in ("/", ""):
            self.send_response(302)
            self.send_header("Location", "/design-demo/index.html")
            self.end_headers()
            return None
        return super().send_head()


if __name__ == "__main__":
    ThreadingHTTPServer(("0.0.0.0", 8123), Handler).serve_forever()
