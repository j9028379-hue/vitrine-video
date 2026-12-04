#!/usr/bin/env python3
"""Fetch the exact FMA originals, verify their pinned SHA-256, and seal Beauty T1 tracks.

The official T1 source intentionally contains only reference MP4s and unrelated
partner MP3 alternatives. This runner-only step resolves each FMA page to its
MP3 download, verifies the original bytes against the approved source hashes,
measures source LUFS, writes only the existing VMP1 sealed-library format, and
removes plaintext downloads when complete.
"""
from __future__ import annotations
import argparse
import base64
import hashlib
import hmac
import html
import json
import re
import shutil
import subprocess
import tempfile
import urllib.parse
import urllib.request
from html.parser import HTMLParser
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "test-fixtures/beauty-t1-source/T1"
ADAPTATION = ROOT / "tools/beauty_t1_android_audio_v1.json"
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
TEMPLATE_ID = "BEAUTE-T1"
VERSION = "1.0.1"
KDF_LABEL = "vitrine-internal-music-v1"
MAGIC = b"VMP1"


class LinkCollector(HTMLParser):
    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.values: list[str] = []

    def handle_starttag(self, tag: str, attrs) -> None:
        for key, value in attrs:
            if value and key.lower() in {"href", "src", "content", "data-src", "data-url", "data-download-url", "data-track-file-url"}:
                self.values.append(value)


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def request_bytes(url: str, limit: int = 120_000_000) -> tuple[bytes, str, str]:
    req = urllib.request.Request(url, headers={
        "User-Agent": "VitrineVideo-BeautyT1-audio-verifier/1.0 (+https://github.com/j9028379-hue/vitrine-video)",
        "Accept": "audio/mpeg,audio/*;q=0.9,text/html;q=0.8,*/*;q=0.5",
    })
    with urllib.request.urlopen(req, timeout=45) as response:
        content_type = response.headers.get("Content-Type", "")
        final_url = response.geturl()
        body = response.read(limit + 1)
    if len(body) > limit:
        raise RuntimeError(f"Fichier distant trop volumineux ({len(body)} bytes): {url}")
    return body, content_type, final_url


def discover_mp3_urls(page_url: str) -> list[str]:
    body, content_type, final_url = request_bytes(page_url, limit=12_000_000)
    if "html" not in content_type.lower() and not body.lstrip().startswith(b"<"):
        raise RuntimeError(f"La page source n'a pas retourné du HTML: {content_type} {final_url}")
    text = html.unescape(body.decode("utf-8", errors="replace"))
    text = text.replace("\\/", "/").replace("\\u0026", "&").replace("\\x26", "&")
    parser = LinkCollector()
    parser.feed(text)
    raw_values = list(parser.values)
    raw_values += re.findall(r"https?:(?:\\?/){2}[^\"'<>\s]+", text)
    raw_values += re.findall(r"//(?:files\.)?freemusicarchive\.org/[^\"'<>\s]+", text)
    candidates: list[str] = []
    for raw in raw_values:
        value = html.unescape(raw).strip().rstrip(",;.)}")
        if not value:
            continue
        if value.startswith("//"):
            value = "https:" + value
        elif value.startswith("/"):
            value = urllib.parse.urljoin(final_url, value)
        value = value.replace("&amp;", "&")
        if not value.lower().startswith("https://"):
            continue
        lower = value.lower()
        if ".mp3" in lower or ("freemusicarchive.org" in lower and "download" in lower):
            if value not in candidates:
                candidates.append(value)
    # Common player/download endpoints are retained only as candidates; content hash
    # verification below is the authority, never the filename or page metadata.
    for suffix in ("?download=1", "download/"):
        candidate = urllib.parse.urljoin(final_url.rstrip("/") + "/", suffix)
        if candidate not in candidates:
            candidates.append(candidate)
    return candidates


def fetch_verified_track(track: dict, temp_dir: Path) -> Path:
    expected = track["sha256"].lower()
    source_url = track["source"]
    failures: list[str] = []
    try:
        candidates = discover_mp3_urls(source_url)
    except Exception as exc:
        candidates = []
        failures.append(f"page discovery: {type(exc).__name__}: {exc}")
    for candidate in candidates:
        try:
            data, content_type, final_url = request_bytes(candidate)
            actual = sha(data)
            if actual != expected:
                failures.append(f"{candidate} -> SHA {actual} (expected {expected})")
                continue
            if not (data.startswith(b"ID3") or (len(data) > 2 and data[0] == 0xFF and data[1] & 0xE0 == 0xE0)):
                failures.append(f"{candidate} -> expected SHA but no MP3 frame signature")
                continue
            dest = temp_dir / track["fichier"]
            dest.write_bytes(data)
            print(f"FMA_VERIFIED {track['id']} sha256={actual} bytes={len(data)} url={final_url} type={content_type}", flush=True)
            return dest
        except Exception as exc:
            failures.append(f"{candidate} -> {type(exc).__name__}: {exc}")
    raise RuntimeError(
        f"{track['id']} inaccessible ou hash différent; source={source_url}; "
        f"expected_sha256={expected}; candidates_tried={len(candidates)}; "
        + " | ".join(failures[-8:])
    )


def measure_source_duration(path: Path) -> float:
    cmd = [
        "ffprobe", "-v", "error", "-show_entries", "format=duration",
        "-of", "default=noprint_wrappers=1:nokey=1", str(path)
    ]
    run = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, check=False)
    if run.returncode != 0:
        raise RuntimeError(f"ffprobe duration measurement failed for {path.name}: {run.stderr[-2000:]}")
    try:
        duration = float(run.stdout.strip())
    except ValueError as exc:
        raise RuntimeError(f"ffprobe returned no valid duration for {path.name}: {run.stdout!r}") from exc
    if not (duration > 0.0 and duration < 24 * 60 * 60):
        raise RuntimeError(f"Implausible source duration for {path.name}: {duration}")
    return duration


def measure_source_lufs(path: Path) -> tuple[float, float]:
    cmd = [
        "ffmpeg", "-hide_banner", "-nostats", "-i", str(path),
        "-af", "loudnorm=I=-20:TP=-2:LRA=11:print_format=json", "-f", "null", "-"
    ]
    run = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, check=False)
    if run.returncode != 0:
        raise RuntimeError(f"ffmpeg loudness measure failed for {path.name}: {run.stderr[-2000:]}")
    matches = re.findall(r"\{\s*\"input_i\"\s*:\s*\"([^\"]+)\"\s*,\s*\"input_tp\"\s*:\s*\"([^\"]+)\"", run.stderr, re.S)
    if not matches:
        raise RuntimeError(f"ffmpeg did not report input_i/input_tp for {path.name}: {run.stderr[-2000:]}")
    lufs, true_peak = map(float, matches[-1])
    if not (-80.0 < lufs < 0.0 and -80.0 < true_peak < 10.0):
        raise RuntimeError(f"Implausible source audio measurement for {path.name}: LUFS={lufs}, TP={true_peak}")
    return lufs, true_peak


def key_for(number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"{KDF_LABEL}|{TEMPLATE_ID}|{VERSION}|{number}|{suffix}".encode()).digest()


def seal(data: bytes, number: int, iv: bytes) -> bytes:
    body = MAGIC + iv
    cipher = bytearray()
    key = key_for(number)
    for offset in range(0, len(data), 32):
        counter = offset // 32
        stream = hmac.new(key, counter.to_bytes(4, "big") + iv, hashlib.sha256).digest()
        cipher.extend(a ^ b for a, b in zip(data[offset:offset + 32], stream))
    body += bytes(cipher)
    return body + hmac.new(key_for(number, "hmac"), body, hashlib.sha256).digest()


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", type=Path, default=ASSETS / "music")
    args = ap.parse_args()
    source_catalogue = json.loads((SOURCE / "ingenierie/afrobeat.json").read_text(encoding="utf-8"))
    recipe = json.loads((SOURCE / "ingenierie/recette-sonore.json").read_text(encoding="utf-8"))
    adaptation = json.loads(ADAPTATION.read_text(encoding="utf-8"))
    source_rows = source_catalogue["pistes"]
    recipe_rows = recipe["pistes"]
    adapted_rows = adaptation["tracks"]
    assert [r["id"] for r in source_rows] == [r["id"] for r in recipe_rows] == [r["id"] for r in adapted_rows]
    if shutil.which("ffmpeg") is None or shutil.which("ffprobe") is None:
        raise SystemExit("ffmpeg and ffprobe are required on the GitHub runner for source duration and LUFS/true-peak measurement")

    with tempfile.TemporaryDirectory(prefix="beauty-t1-fma-") as tmp:
        temp_dir = Path(tmp)
        downloaded: dict[str, Path] = {}
        measurements: dict[str, tuple[float, float]] = {}
        failures: list[str] = []
        for source_row, recipe_row, adapted in zip(source_rows, recipe_rows, adapted_rows):
            try:
                if source_row["sha256"].lower() != adapted["source_sha256"].lower():
                    raise RuntimeError("source hash pin differs from the versioned Android adaptation")
                if source_row["id"] != recipe_row["id"] or source_row["id"] != adapted["id"]:
                    raise RuntimeError("music IDs/order differ between source, recipe, and Android adaptation")
                path = fetch_verified_track(source_row, temp_dir)
                downloaded[source_row["id"]] = path
                source_duration = measure_source_duration(path)
                used_start = float(adapted["source_start_sec"])
                used_duration = float(adapted["duration_sec"])
                used_end = used_start + used_duration
                if used_end > source_duration + 0.050:
                    raise RuntimeError(
                        f"Declared render window exceeds source duration: end={used_end:.6f}s source={source_duration:.6f}s"
                    )
                print(
                    f"::notice::FMA_DURATION id={source_row['id']} source_duration_sec={source_duration:.6f} "
                    f"source_sha256={source_row['sha256']} source_start_sec={used_start:.6f} "
                    f"render_window_sec={used_duration:.3f} render_end_sec={used_end:.6f} "
                    f"unused_tail_sec={max(0.0, source_duration - used_end):.6f}",
                    flush=True
                )
                measurements[source_row["id"]] = measure_source_lufs(path)
                print(f"FMA_MEASURED {source_row['id']} source_lufs_i={measurements[source_row['id']][0]:.2f} source_true_peak_dbtp={measurements[source_row['id']][1]:.2f}", flush=True)
            except Exception as exc:
                failures.append(f"{source_row['id']}: {exc}")
        if failures:
            report = "Beauty T1 FMA resource preparation failed; no substitute tracks used:\n" + "\n".join(failures)
            print(f"::error title=Beauty T1 exact FMA source verification::{report.replace(chr(10), '%0A')}", flush=True)
            summary = Path(__import__("os").environ.get("GITHUB_STEP_SUMMARY", "/dev/null"))
            if str(summary) != "/dev/null":
                with summary.open("a", encoding="utf-8") as stream:
                    stream.write("## Beauty T1 FMA source verification failed\\n\\n```text\\n" + report + "\\n```\\n")
            raise SystemExit(report)

        library_dir = args.out / TEMPLATE_ID / VERSION
        if library_dir.exists():
            shutil.rmtree(library_dir)
        library_dir.mkdir(parents=True, exist_ok=True)
        library_tracks = []
        for source_row, recipe_row, adapted in zip(source_rows, recipe_rows, adapted_rows):
            number = int(adapted["numero"])
            filename = f"{number:02d}.mp3"
            plain = downloaded[source_row["id"]].read_bytes()
            actual = sha(plain)
            if actual != adapted["source_sha256"]:
                raise SystemExit(f"Source hash changed after verification for {source_row['id']}")
            iv = hashlib.sha256(f"{TEMPLATE_ID}|{VERSION}|{filename}|iv".encode()).digest()[:12]
            vault_name = filename + ".vault"
            (library_dir / vault_name).write_bytes(seal(plain, number, iv))
            source_lufs, source_tp = measurements[source_row["id"]]
            library_tracks.append({
                "numero": number, "candidate_id": source_row["id"],
                "resource": f"audio/pistes/{filename}", "vault": vault_name,
                "iv_b64": base64.b64encode(iv).decode("ascii"),
                "sha256": actual, "bytes": len(plain),
                "source_debut_s": adapted["source_start_sec"],
                "duration_s": adapted["duration_sec"],
                "source_lufs_i": source_lufs, "source_true_peak_dbtp": source_tp,
                "target_lufs_i": adapted["target_lufs_i"],
                "target_true_peak_dbtp": adapted["true_peak_dbtp"],
                "titre": source_row["titre"], "artiste": source_row["auteur"],
                "source": source_row["source"], "licence": source_row["licence"],
                "licence_nom": "CC BY 4.0", "content_id": "non-verifie",
                "credit": recipe_row["attribution"]
            })
        manifest = {
            "template_id": TEMPLATE_ID, "version": VERSION,
            "audio_profile": adaptation["audio_profile"],
            "adaptation_version": adaptation["adaptation_version"],
            "cipher": "HMAC_SHA256_CTR_V1",
            "note": "Beauty-only sealed FMA library; no plaintext MP3 is packaged.",
            "rotation": "A-B-C-D-A; commit only after verified successful render",
            "tracks": library_tracks
        }
        (library_dir / "library.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(f"BEAUTY_T1_MUSIC_LIBRARY_READY {library_dir} tracks={len(library_tracks)}")
        for row in library_tracks:
            print(f"SEALED {row['candidate_id']} source_sha256={row['sha256']} bytes={row['bytes']} start={row['source_debut_s']} target_lufs={row['target_lufs_i']} target_dbtp={row['target_true_peak_dbtp']}")


if __name__ == "__main__":
    main()
