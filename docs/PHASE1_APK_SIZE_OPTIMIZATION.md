# APK size optimization — v10 integration

## Baseline and target

- Baseline release candidate from commit `7357f6fd2e187052eceead03cd9e62d44ccd1634`: **160,775,369 bytes**.
- Delivery hard gate: **100,000,000 bytes**. The branch-specific Release workflow now fails if the candidate exceeds that limit.
- Source-reference baseline: all **241** statically referenced v10 assets were compared byte-for-byte with the verified Drive ZIP before optimization. Their original SHA-256 and sizes are retained in `PHASE1_V10_ASSET_OPTIMIZATION.tsv`; the 50 original video hashes also remain in `PHASE1_V10_VIDEO_SHA256.txt`.

## Changes applied

1. Kept the old mockup sources in Git for historical tests/reference, but added `tools/strip_legacy_apk_assets.py` to remove these runtime-dead payloads from the unsigned Release APK before zip alignment/signing: `mockup/assets/**`, `mockup/vitrine-video-maquette.html`, `mockup/android-bridge.js`, and `mockup/android-host.css`. The sole WebView entry is `mockup/v10/index.html`; its 241 referenced assets remain in the candidate. The legacy native guide path remains in source for compatibility/testing but is not invoked by the v10 page.
2. Re-encoded the 134 v10 spoken-guide/narration MP3s with FFmpeg 9.0.2 / libmp3lame to **40 kbit/s CBR, mono, 24 kHz**, retaining MP3 paths/MIME and playback controls. The original voice recordings were not edited or replaced by new speech.
3. Re-encoded the 50 v10 demonstration MP4s with FFmpeg 9.0.2 / libx264, `-preset slow -crf 30`. 720×1280 clips were downscaled to 480×854; clips originally 360×640 kept their dimensions. Audio tracks were removed because the mockup explicitly uses these videos muted. Frame rates and playback paths remain unchanged.
4. Left all 57 v10 WebP images byte-for-byte unchanged. The 11 protected packages, package JSON, music vaults/rotation, engine, user-capture/render data and session files were not modified.

## Measured media effect

| Assets | Before | After | Saved |
|---|---:|---:|---:|
| 134 MP3 files | 36,725,370 B | 22,878,064 B | 13,847,306 B |
| 50 MP4 files | 38,336,974 B | 15,974,170 B | 22,362,804 B |
| All 241 v10 assets | 80,728,334 B | 44,518,224 B | 36,210,110 B |
| Excluded superseded legacy mockup payload | 27,181,480 B | 0 B in APK | 27,181,480 B |

The video comparison against the source clips at their delivered display size measured **mean SSIM 0.968604**, minimum **0.949029** (all 50 files). Container duration difference was at most 40 ms; the average was 1 ms. MP3 duration differences reported by the decoder were 0 ms at the displayed precision. These measurements are technical checks, not a human listening/viewing assessment.

## Verification controls

- `PHASE1_V10_ASSET_OPTIMIZATION.tsv` records source-archive SHA-256/size and optimized app SHA-256/size for each referenced asset.
- `tools/v10_apk_media_audit.py` checks the exact 241-file source/APK inventory, source and APK hashes, HTML asset references, all 134 MP3/50 MP4 paths, and absence of the old mockup payload and unapproved media.
- Both APK audit workflows invoke this verifier. The Release workflow also enforces the 100,000,000-byte ceiling and publishes APK size, SHA-256 and signer-certificate fingerprint as a GitHub Actions notice.

Final installed APK size is determined by the successful GitHub Actions Release build, not by summing source-file savings. The first rebuild must pass the hard size check before it can upload a candidate.
