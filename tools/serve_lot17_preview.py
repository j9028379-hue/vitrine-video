#!/usr/bin/env python3
"""Serve the Lot 17 inspection as the preview server's root entry point.

The source pages remain under the real V17 checkout. Only the HTTP root is
redirected to inspection/index.html; relative V17 routes and media are served
unchanged from the V17 directory.
"""

from __future__ import annotations

import argparse
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit


class InspectionRootHandler(SimpleHTTPRequestHandler):
    def _redirect_root(self) -> bool:
        if urlsplit(self.path).path not in {"", "/"}:
            return False
        self.send_response(302)
        self.send_header("Location", "/inspection/index.html")
        self.end_headers()
        return True

    def do_GET(self):  # noqa: N802 - stdlib handler API
        if self._redirect_root():
            return
        super().do_GET()

    def do_HEAD(self):  # noqa: N802 - stdlib handler API
        if self._redirect_root():
            return
        super().do_HEAD()


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--bind", default="0.0.0.0")
    parser.add_argument("--port", type=int, default=4186)
    parser.add_argument(
        "--directory",
        type=Path,
        default=Path("vitrine-video-app/src/main/assets/mockup/v17"),
    )
    args = parser.parse_args()
    directory = args.directory.resolve()
    if not directory.is_dir():
        raise SystemExit(f"V17 directory does not exist: {directory}")

    handler = partial(InspectionRootHandler, directory=str(directory))
    server = ThreadingHTTPServer((args.bind, args.port), handler)
    print(f"Lot 17 inspection preview: http://{args.bind}:{args.port}/")
    print(f"Serving V17 source directory: {directory}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
