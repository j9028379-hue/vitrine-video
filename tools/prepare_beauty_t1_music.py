#!/usr/bin/env python3
"""Restore the sealed Beauty T1 library, or fetch it from FMA.

When the five authentic sealed resources are committed to the repository under
``vitrine-video-app/src/main/assets/music/BEAUTE-T1/1.0.1/`` they are verified
and reused as-is (SHA-256, VMP1 headers, IVs, HMAC-SHA256, decrypted MP3
SHA-256, library.json consistency) *before* any network access. If any of the
five is present but incomplete or invalid, the step fails with an explicit
error. If none are present, the historical runner-only path is used: resolve
each FMA page to its MP3 download, verify original bytes, measure LUFS, seal
and produce only the VMP1 sealed-library format, removing plaintext downloads.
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

# The five authentic sealed resources committed to the repository (Diff A).
# All five must be present; each SHA-256 is fail-closed.
SEALED_PINNED = {
    "01.mp3.vault": "a6207f2945be42bbd7b44222db533bd4345ca1f06267e5d1f9894e7e1ade35bf",
    "02.mp3.vault": "ad758790d57352b7888f094d4f57aab76c1b6068d31fa8e86b8606f1c20f337b",
    "03.mp3.vault": "d640c380b4900617040b178c2eaf86befafb41c56edbcedfec72090675c15c4d",
    "04.mp3.vault": "f016329aa11f87685bb232d80793cce90ec7a6f0450d8f3b3f470f7bdcf3bbd2",
    "library.json": "1a950f268bc3561a8b2d2778549e8688dc9ed8b78255a56a11383395e1b4ad08",
}


def _unseal(vault: bytes, number: int, iv: bytes) -> bytes:
    if not vault.startswith(MAGIC):
        raise ValueError("en-tête VMP1 absent")
    body, tag = vault[:-32], vault[-32:]
    if hmac.new(key_for(number, "hmac"), body, hashlib.sha256).digest() != tag:
        raise ValueError("HMAC-SHA256 invalide")
    cipher = body[16:]
    key = key_for(number)
    out = bytearray()
    for offset in range(0, len(cipher), 32):
        counter = offset // 32
        stream = hmac.new(key, counter.to_bytes(4, "big") + iv, hashlib.sha256).digest()
        out.extend(a ^ b for a, b in zip(cipher[offset:offset + 32], stream))
    return bytes(out)


def restore_sealed_library(library_dir: Path) -> bool:
    """Restaure et vérifie la bibliothèque scellée engagée dans le dépôt.

    Retourne True lorsque les cinq ressources sont présentes et vérifiées
    (SHA-256 épinglés, VMP1, IV, HMAC, SHA-256 des MP3 déchiffrés, cohérence
    de library.json). Retourne False lorsque rien n'est présent (une caisse
    d'autre branche/âge retombe sur le chemin FMA historique). Un état partiel
    ou une anomalie quelconque arrête le processus avec une erreur explicite :
    aucune substitution n'est acceptée.
    """
    names = list(SEALED_PINNED)
    present = [n for n in names if (library_dir / n).is_file()]
    if not present:
        return False
    missing = [n for n in names if n not in present]
    if missing:
        raise SystemExit(
            "Bibliothèque scellée incomplète dans "
            f"{library_dir}; manquant(s) : {', '.join(missing)}. "
            "Refus de poursuivre : aucune ressource de substitution n'est acceptée."
        )
    for name, expected in SEALED_PINNED.items():
        actual = sha((library_dir / name).read_bytes())
        if actual != expected:
            raise SystemExit(
                f"Bibliothèque scellée refusée : {name} SHA-256 différent "
                f"(attendu {expected}, obtenu {actual})."
            )
    try:
        library = json.loads((library_dir / "library.json").read_text(encoding="utf-8"))
    except Exception as exc:
        raise SystemExit(f"Bibliothèque scellée refusée : library.json illisible ({exc})")
    if library.get("template_id") != TEMPLATE_ID or library.get("version") != VERSION:
        raise SystemExit("Bibliothèque scellée refusée : template_id/version incohérent dans library.json")
    if library.get("cipher") != "HMAC_SHA256_CTR_V1":
        raise SystemExit("Bibliothèque scellée refusée : cipher incompatible dans library.json")
    tracks = library.get("tracks")
    if not isinstance(tracks, list) or len(tracks) != 4:
        raise SystemExit("Bibliothèque scellée refusée : tracks incomplet dans library.json")
    if sorted(int(t.get("numero", -1)) for t in tracks) != [1, 2, 3, 4]:
        raise SystemExit("Bibliothèque scellée refusée : numérotation des pistes incohérente")
    for track in tracks:
        number = int(track["numero"])
        filename = f"{number:02d}.mp3"
        vault = (library_dir / f"{filename}.vault").read_bytes()
        iv_expected = hashlib.sha256(f"{TEMPLATE_ID}|{VERSION}|{filename}|iv".encode()).digest()[:12]
        if vault[4:16] != iv_expected:
            raise SystemExit(f"Bibliothèque scellée refusée : IV de {filename}.vault invalide")
        try:
            iv_lib = base64.b64decode(track.get("iv_b64", ""), validate=True)
        except Exception:
            raise SystemExit(f"Bibliothèque scellée refusée : iv_b64 invalide pour la piste {number}")
        if iv_lib != iv_expected:
            raise SystemExit(f"Bibliothèque scellée refusée : iv_b64 de library.json incohérent pour {filename}")
        try:
            plain = _unseal(vault, number, iv_expected)
        except ValueError as exc:
            raise SystemExit(f"Bibliothèque scellée refusée : {filename}.vault ({exc})")
        actual = sha(plain)
        if actual != track.get("sha256") or actual != track.get("derived_sha256"):
            raise SystemExit(f"Bibliothèque scellée refusée : SHA-256 du MP3 déchiffré {filename} incohérent")
        if len(plain) != track.get("bytes"):
            raise SystemExit(f"Bibliothèque scellée refusée : taille du MP3 déchiffré {filename} incohérente")
        if track.get("vault") != f"{filename}.vault":
            raise SystemExit(f"Bibliothèque scellée refusée : nom de vault incohérent pour {filename}")
    print("BEAUTY_T1_SEALED_LIBRARY_RESTORED=repository; verified: 5 SHA-256, VMP1 headers, IVs, HMAC-SHA256, decrypted MP3 SHA-256, library.json consistency", flush=True)
    return True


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


def probe_audio_stream(path: Path) -> tuple[int, int]:
    cmd = [
        "ffprobe", "-v", "error", "-select_streams", "a:0", "-show_entries",
        "stream=sample_rate,channels", "-of", "json", str(path)
    ]
    run = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, check=False)
    if run.returncode != 0:
        raise RuntimeError(f"ffprobe stream probe failed for {path.name}: {run.stderr[-2000:]}")
    try:
        stream = json.loads(run.stdout)["streams"][0]
        sample_rate, channels = int(stream["sample_rate"]), int(stream["channels"])
    except (ValueError, KeyError, IndexError, TypeError) as exc:
        raise RuntimeError(f"ffprobe returned invalid audio stream metadata for {path.name}") from exc
    if sample_rate <= 0 or channels not in (1, 2):
        raise RuntimeError(f"Unsupported FMA source audio format: {sample_rate} Hz, {channels} channels")
    return sample_rate, channels


def derive_render_clip(source: Path, target: Path, start_sec: float, duration_sec: float) -> tuple[float, int, int]:
    sample_rate, channels = probe_audio_stream(source)
    cmd = [
        "ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", str(source),
        "-ss", f"{start_sec:.9f}", "-t", f"{duration_sec:.9f}", "-map", "0:a:0", "-vn",
        "-map_metadata", "-1", "-ar", str(sample_rate), "-ac", str(channels),
        "-c:a", "libmp3lame", "-q:a", "0", "-write_xing", "1", str(target)
    ]
    run = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, check=False)
    if run.returncode != 0 or not target.is_file() or target.stat().st_size == 0:
        raise RuntimeError(f"FFmpeg clip derivation failed for {source.name}: {run.stderr[-2000:]}")
    derived_duration = measure_source_duration(target)
    if not (duration_sec - 0.060 <= derived_duration <= duration_sec + 0.120):
        raise RuntimeError(f"Derived clip duration outside MP3 frame tolerance: {derived_duration:.6f}s")
    return derived_duration, sample_rate, channels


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
    # Restauration scellée depuis le dépôt — avant toute tentative de téléchargement FMA.
    if restore_sealed_library(args.out / TEMPLATE_ID / VERSION):
        return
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
        originals: dict[str, Path] = {}
        derived: dict[str, Path] = {}
        measurements: dict[str, tuple[float, float]] = {}
        original_measurements: dict[str, tuple[float, float]] = {}
        source_durations: dict[str, float] = {}
        derived_meta: dict[str, dict] = {}
        failures: list[str] = []
        for source_row, recipe_row, adapted in zip(source_rows, recipe_rows, adapted_rows):
            try:
                if source_row["sha256"].lower() != adapted["source_sha256"].lower():
                    raise RuntimeError("source hash pin differs from the versioned Android adaptation")
                if source_row["id"] != recipe_row["id"] or source_row["id"] != adapted["id"]:
                    raise RuntimeError("music IDs/order differ between source, recipe, and Android adaptation")
                path = fetch_verified_track(source_row, temp_dir)
                track_id = source_row["id"]
                originals[track_id] = path
                source_duration = measure_source_duration(path)
                source_durations[track_id] = source_duration
                used_start = float(adapted["source_start_sec"])
                used_duration = float(adapted["duration_sec"])
                used_end = used_start + used_duration
                if used_end > source_duration + 0.050:
                    raise RuntimeError(
                        f"Declared render window exceeds source duration: end={used_end:.6f}s source={source_duration:.6f}s"
                    )
                original_measurements[track_id] = measure_source_lufs(path)
                clip_path = temp_dir / f"{track_id}-render-window.mp3"
                clip_duration, sample_rate, channels = derive_render_clip(path, clip_path, used_start, used_duration)
                derived[track_id] = clip_path
                measurements[track_id] = measure_source_lufs(clip_path)
                derived_meta[track_id] = {
                    "source_start_sec": used_start,
                    "duration_sec": used_duration,
                    "encoded_duration_sec": clip_duration,
                    "sample_rate_hz": sample_rate,
                    "channels": channels,
                    "codec": "MP3/libmp3lame",
                    "quality_mode": "VBR q=0",
                    "encoder": "ffmpeg -ss after input, -t exact window, -map 0:a:0 -vn -map_metadata -1 -ar source_rate -ac source_channels -c:a libmp3lame -q:a 0",
                }
                used_lufs, used_tp = measurements[track_id]
                print(
                    f"::notice::FMA_DERIVED id={track_id} source_sha256={source_row['sha256']} "
                    f"source_bytes={len(path.read_bytes())} source_duration_sec={source_duration:.6f} "
                    f"source_start_sec={used_start:.6f} used_duration_sec={used_duration:.3f} "
                    f"unused_tail_sec={max(0.0, source_duration - used_end):.6f} "
                    f"derived_sha256={sha(clip_path.read_bytes())} derived_bytes={clip_path.stat().st_size} "
                    f"derived_duration_sec={clip_duration:.6f} sample_rate_hz={sample_rate} channels={channels} "
                    f"source_lufs_i={original_measurements[track_id][0]:.2f} source_tp_dbtp={original_measurements[track_id][1]:.2f} "
                    f"derived_lufs_i={used_lufs:.2f} derived_tp_dbtp={used_tp:.2f}",
                    flush=True
                )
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
            source_id = source_row["id"]
            original = originals[source_id].read_bytes()
            original_sha = sha(original)
            if original_sha != adapted["source_sha256"]:
                raise SystemExit(f"Original source hash changed after verification for {source_id}")
            plain = derived[source_id].read_bytes()
            actual = sha(plain)
            iv = hashlib.sha256(f"{TEMPLATE_ID}|{VERSION}|{filename}|iv".encode()).digest()[:12]
            vault_name = filename + ".vault"
            (library_dir / vault_name).write_bytes(seal(plain, number, iv))
            source_lufs, source_tp = measurements[source_id]
            original_lufs, original_tp = original_measurements[source_id]
            metadata = derived_meta[source_id]
            library_tracks.append({
                "numero": number, "candidate_id": source_id,
                "resource": f"audio/pistes/{filename}", "vault": vault_name,
                "iv_b64": base64.b64encode(iv).decode("ascii"),
                "sha256": actual, "derived_sha256": actual, "bytes": len(plain),
                "source_sha256": original_sha, "source_bytes": len(original),
                "source_duration_s": source_durations[source_id],
                "source_debut_s": adapted["source_start_sec"],
                "resource_debut_s": 0.0,
                "duration_s": adapted["duration_sec"],
                "derived_duration_s": metadata["encoded_duration_sec"],
                "derivation": metadata,
                "source_lufs_i": source_lufs, "source_true_peak_dbtp": source_tp,
                "original_source_lufs_i": original_lufs,
                "original_source_true_peak_dbtp": original_tp,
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
            "note": "Beauty-only sealed FMA render-window clips; original FMA MP3 hashes and full-source measurements are retained as provenance; no plaintext MP3 is packaged.",
            "derivation_policy": "verified FMA original -> exact declared start and 30-second window -> MP3 libmp3lame VBR q=0 at original sample rate/channels -> derived hash and segment loudness/true-peak measurement -> seal derived clip only",
            "rotation": "A-B-C-D-A; commit only after verified successful render",
            "tracks": library_tracks
        }
        (library_dir / "library.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(f"BEAUTY_T1_MUSIC_LIBRARY_READY {library_dir} tracks={len(library_tracks)}")
        for row in library_tracks:
            print(
                f"SEALED {row['candidate_id']} source_sha256={row['source_sha256']} "
                f"derived_sha256={row['sha256']} bytes={row['bytes']} "
                f"source_start={row['source_debut_s']} resource_start={row['resource_debut_s']} "
                f"duration={row['duration_s']} derived_lufs={row['source_lufs_i']} "
                f"target_lufs={row['target_lufs_i']} target_dbtp={row['target_true_peak_dbtp']}"
            )


if __name__ == "__main__":
    main()
