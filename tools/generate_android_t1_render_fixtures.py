#!/usr/bin/env python3
"""Generate CI-only portrait H.264/AAC inputs for full Restauration/Beauty T1 Android renders.

Beauty picture comes from the licensed T1 source sample rushes; Restauration picture uses
FFmpeg test patterns. Both receive a synthetic tone solely to exercise the captured-audio
mix path. Outputs are generated under ci-artifacts and are never packaged into the APK.
"""
from __future__ import annotations
import json
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "ci-artifacts/android-t1/t1_render_fixture"
BEAUTY_SOURCE = ROOT / "test-fixtures/beauty-t1-source/T1/media"


def run(command: list[str]) -> None:
    subprocess.run(command, check=True, stdout=subprocess.DEVNULL, stderr=subprocess.PIPE, text=True)


def render(output: Path, duration: float, scene_number: int, source: Path | None = None) -> None:
    output.parent.mkdir(parents=True, exist_ok=True)
    tone_hz = 440 + scene_number * 73
    if source:
        inputs = ["-i", str(source), "-f", "lavfi", "-i",
                  f"sine=frequency={tone_hz}:sample_rate=48000:duration={duration:.3f}"]
        video_filter = "scale=720:1280:force_original_aspect_ratio=increase,crop=720:1280,fps=30,setsar=1"
        mapping = ["-map", "0:v:0", "-map", "1:a:0"]
    else:
        inputs = ["-f", "lavfi", "-i",
                  f"testsrc2=size=720x1280:rate=30:duration={duration:.3f}",
                  "-f", "lavfi", "-i",
                  f"sine=frequency={tone_hz}:sample_rate=48000:duration={duration:.3f}"]
        video_filter = "fps=30,setsar=1"
        mapping = ["-map", "0:v:0", "-map", "1:a:0"]
    run([
        "ffmpeg", "-hide_banner", "-loglevel", "error", "-y", *inputs,
        *mapping, "-map_metadata", "-1", "-vf", video_filter, "-t", f"{duration:.3f}",
        "-c:v", "libx264", "-preset", "ultrafast", "-crf", "27",
        "-profile:v", "baseline", "-level:v", "3.1", "-pix_fmt", "yuv420p",
        "-r", "30", "-vsync", "cfr", "-c:a", "aac", "-b:a", "64k",
        "-ar", "48000", "-ac", "1", "-movflags", "+faststart", str(output)
    ])
    probe = json.loads(subprocess.check_output([
        "ffprobe", "-v", "error", "-show_streams", "-show_format", "-of", "json", str(output)
    ], text=True))
    videos = [s for s in probe["streams"] if s["codec_type"] == "video"]
    audios = [s for s in probe["streams"] if s["codec_type"] == "audio"]
    assert len(videos) == 1 and len(audios) == 1, output
    v = videos[0]
    assert (v["width"], v["height"], v["codec_name"]) == (720, 1280, "h264"), (output, v)
    assert v.get("avg_frame_rate") == "30/1", (output, v.get("avg_frame_rate"))
    assert float(probe["format"]["duration"]) >= duration - 0.05, (output, probe["format"].get("duration"))


def main() -> None:
    beauty_durations = {"S1": 6, "S2": 7, "S3": 7, "S4": 7}
    beauty_t2_durations = {"S1": 6, "S2": 8, "S3": 7, "S4": 9}
    restoration_durations = {"S1": 6, "S2": 8, "S3": 7, "S4": 9}
    manifest = {"evidence_kind": "ci_only_camera_compatible_t1_t2_inputs",
                "camera_claim": False, "audio": "synthetic tone for mix-path exercise",
                "beauty_picture": "official T1 source sample rushes, cropped/re-encoded for the capture contract",
                "restauration_picture": "FFmpeg test patterns; not Restauration production media",
                "scenes": {}}
    for index, (scene, duration) in enumerate(restoration_durations.items(), start=1):
        output = OUT / "captures/ci-restauration-t1" / f"{scene}.mp4"
        render(output, duration + 0.30, index)
        manifest["scenes"][f"restauration/{scene}"] = {"expected_min_duration_s": duration,
            "fixture_duration_s": duration + 0.30, "video_sha256": __import__("hashlib").sha256(output.read_bytes()).hexdigest()}
    for index, (scene, duration) in enumerate(beauty_durations.items(), start=1):
        source = BEAUTY_SOURCE / f"{scene}.mp4"
        assert source.is_file(), f"Official Beauty source fixture missing: {source}"
        output = OUT / "captures/ci-beaute-t1" / f"{scene}.mp4"
        render(output, duration + 0.30, index, source)
        manifest["scenes"][f"beauty/{scene}"] = {"expected_min_duration_s": duration,
            "fixture_duration_s": duration + 0.30, "source": f"test-fixtures/beauty-t1-source/T1/media/{scene}.mp4",
            "video_sha256": __import__("hashlib").sha256(output.read_bytes()).hexdigest()}
    for index, (scene, duration) in enumerate(beauty_t2_durations.items(), start=1):
        source = BEAUTY_SOURCE / f"{scene}.mp4"
        assert source.is_file(), f"Official Beauty source fixture missing: {source}"
        output = OUT / "captures/ci-beaute-t2" / f"{scene}.mp4"
        render(output, duration + 0.30, index + 4, source)
        manifest["scenes"][f"beauty_t2/{scene}"] = {"expected_min_duration_s": duration,
            "fixture_duration_s": duration + 0.30, "source": f"test-fixtures/beauty-t1-source/T1/media/{scene}.mp4",
            "video_sha256": __import__("hashlib").sha256(output.read_bytes()).hexdigest()}
    (OUT / "fixture-manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n")
    print(f"Generated 12 portrait H.264/AAC 30 fps CameraX-compatible T1/T2 test MP4s at {OUT}")


if __name__ == "__main__":
    main()
