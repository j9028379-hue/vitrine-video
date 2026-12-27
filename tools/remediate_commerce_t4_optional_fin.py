#!/usr/bin/env python3
"""Make Commerce T4's optional promotion end field effective in every contract layer.

This edits only JSON contract members of the checked-in package. No answer, fallback
value, media, or render asset is generated.
"""
from __future__ import annotations

import hashlib
import json
import zipfile
from pathlib import Path

raise SystemExit(
    "RETIRED: every displayed question is now required (founder decision 2026-12-23). "
    "Use tools/enforce_required_questions.py."
)

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = ROOT / "vitrine-video-app/src/main/assets/packages/COMMERCE-T4-1.0.0.zip"


def dump(value: object) -> bytes:
    return (json.dumps(value, ensure_ascii=False, indent=2) + "\n").encode()


def rewrite() -> None:
    with zipfile.ZipFile(PACKAGE) as source:
        files = {name: source.read(name) for name in source.namelist() if name != "MANIFEST.json"}

    job_path = "schemas/render-job.json"
    job = json.loads(files[job_path])
    payload = job["properties"]["reponses"]
    payload["required"] = [key for key in payload["required"] if key != "fin"]
    # Keep fin in properties as an optional merchant-authored string. It is not
    # replaced by a date, condition, or fallback when it is absent.
    files[job_path] = dump(job)

    manifest = json.loads(zipfile.ZipFile(PACKAGE).read("MANIFEST.json"))
    manifest["contract_corrections"] = {
        "optional_response_keys": ["fin"],
        "absent_optional_response_policy": "omit_fin_and_dependent_overlay",
        "synthetic_values": False,
    }
    manifest["files"] = [
        {
            "path": name,
            "bytes": len(data),
            "sha256": hashlib.sha256(data).hexdigest(),
            "role": next((row.get("role", name.split("/", 1)[0]) for row in manifest.get("files", []) if row.get("path") == name), name.split("/", 1)[0]),
        }
        for name, data in sorted(files.items())
    ]

    tmp = PACKAGE.with_suffix(".zip.tmp")
    with zipfile.ZipFile(tmp, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as out:
        for name, data in sorted(files.items()):
            info = zipfile.ZipInfo(name, date_time=(2020, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            out.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=6)
        info = zipfile.ZipInfo("MANIFEST.json", date_time=(2020, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        info.external_attr = 0o100644 << 16
        out.writestr(info, dump(manifest), compress_type=zipfile.ZIP_DEFLATED, compresslevel=6)
    tmp.replace(PACKAGE)
    print(f"updated {PACKAGE} optional=fin required=false")


if __name__ == "__main__":
    from approved_packages import refuse_overwrite
    refuse_overwrite(PACKAGE)
    rewrite()
