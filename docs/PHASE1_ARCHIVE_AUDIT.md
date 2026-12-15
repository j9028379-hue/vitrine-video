# Phase 1 — verification of the official Android mockup archive

**Source of truth:** Google Drive file ID `1382FKaclr1Cci-tWyDbNlC6gwtteP45z` (not selected by filename).

## Archive identity and integrity

| Check | Observed | Expected | Result |
|---|---:|---:|---|
| Drive name | `Maquette-Vitrine-Video-T23-v10.zip` | same | match |
| Drive ID | `1382FKaclr1Cci-tWyDbNlC6gwtteP45z` | same | match |
| Size | 82,102,181 bytes | 82,102,181 bytes | match |
| MD5 | `25600b232cd1fe485f479fe89ce2455b` | same | match |
| SHA-256 | `ba5585e6d36fcd35aa9d25ef3a636f72e363f543afb8fba1e83881be6d908043` | not specified | recorded |
| ZIP integrity | `unzip -tq`: no errors | valid ZIP | pass |
| Root / entry | `vitrine-parcours-interactif/` / `index.html` | same | match |

The downloaded archive is in the ignored `google_drive/` workspace directory and is not staged for the app or Git.

## Inspected contents (not inferred from the delivery reports)

There are 284 files, all under the expected root. Archive totals by type:

| Type | Count | Uncompressed bytes |
|---|---:|---:|
| MP3 | 134 | 36,725,370 |
| WebP | 78 | 6,908,920 |
| MP4 | 52 | 39,983,257 |
| JSON | 7 | — |
| HTML | 5 | — |
| Markdown | 4 | — |
| Python | 3 | — |
| TXT | 1 | — |

The audio tree has 67 French-path files and 67 `audio/en/` files. This is a file count only; speech content, voice identity, language accuracy, loudness and permissions have not been independently attested. In particular, the accompanying voice reports describe synthesis/cloning and processing. Per instruction, no supplied voice has been edited, regenerated, or normalized during this audit.

The HTML has French and English states and the scene-flow data enumerates 17 template/specialty keys with four ordered entries each. The `SCENE_VIDEO` map uses the supplied demonstration clips: HTML sets them to `autoplay muted loop playsinline disablepictureinpicture preload="auto"` with no controls; the renderer removes/pauses the previous guide video when the scene screen is replaced. The ZIP contains 51 physical scene MP4 paths plus one welcome motion clip. Two physical scene paths are not selected by the map (`restauration/T1/S2.mp4` and `restauration/T4/S3.mp4`); each is byte-identical to its mapped S1 counterpart. There are two exact duplicate-video hash pairs in the ZIP. Do not carry duplicate bytes into the app if the paths can safely alias the corresponding mapped file.

A static scan of quoted asset paths in `index.html` resolved all 241 distinct path strings to files in the archive (no missing quoted paths). It found 23 archive assets not referenced by those literal paths: 21 UI images and the two identical/unselected Restauration demo paths. Dynamic construction and CSS references still require a full reference check before any deletion. No existing asset under `vitrine-video-app/src/main/assets` has the same SHA-256 as an asset in this archive, so there is no exact pre-existing file duplicate to substitute on this initial comparison.

The T23 markup includes a `s-payer` screen and payment-oriented controls. They are mockup content only; they are not authorization to wire real payments, confirm real payment, or grant real entitlements. The implementation must replace that behavior with the explicitly labelled local test simulation, not ship real payment behavior.

## Protected-byte baseline

`docs/PHASE1_PROTECTED_SHA256_BEFORE.txt` records a broad 336-file reference baseline (75,259,677 bytes) anchored to base HEAD `223e5e4f54634de645cae9828e5ab7c4498be0be`; it includes UI-adapter files expected to change, so use it as a before/after audit ledger rather than a blanket prohibition. The immutable-core allowlist is separately frozen at `docs/PHASE1_PROTECTED_CORE_SHA256.txt` (306 files), checked by `python3 tools/verify_phase1_protected_core.py`. It covers the entire render engine, all 11 package ZIPs, historic mockup assets/music catalog, CameraX/countdown, validated response/capture contracts, lifecycle manager, template catalogue, guide audio player, final media player, and package hash tooling. Both the immutable-core check and the existing **11 protected active package ZIP** check pass. Never refresh either baseline to hide an unexplained change.

## Audit findings for the next, still-unmodified phase

- Existing `MainActivity` already hosts the historical WebView bridge, CameraX recorder, session manager, render engine, and Media3 player. The archive's `index.html` does not expose the existing `window.__vitrineFlow` or native callback API, while `android-bridge.js` is coupled to the old mockup's DOM IDs. A dedicated adapter or narrow HTML integration is required; the native camera/session/render pipeline should remain the authority.
- The current asset WebView server handles MP3 byte ranges but not MP4 ranges and does not identify `.mp4` as `video/mp4`. Gradle already declares MP4/MP3/WebP `noCompress`, which can permit asset-descriptor range streaming. Verify video serving/seek after a focused response-builder test before relying on embedded demo playback.
- Existing FileProvider allows `filesDir/captures/` and `getExternalFilesDir("vitrine_exports")`; the main render callback currently saves/publishes at render completion, and repository code contains MediaStore/public-Movies publication paths. That conflicts with the requested explicit-only gallery action and needs a narrow app-storage/UI audit before changing it. Do not touch the render engine to solve it.
- `VitrineMediaPlayer` accepts a `File` URI and supports seeking. The current code has no Keystore file encryption. Encrypting the persistent result would require decrypting a complete temporary app-private MP4 for Media3 and external sharing, or changing protected media/engine paths; the consequences for disk exposure, retention, storage and playback need an explicit decision before choosing an approach. This is not evidence of tested encrypted playback.
- `FLAG_SECURE` is not currently set. The manifest has camera/microphone permissions but no `ACCESS_NETWORK_STATE` and no `INTERNET`; there is no local install ID or event queue implementation found in the main Kotlin sources. Those are separate UI/platform changes, not services already present.
- The HTML contains simulation/payment states and apparent state transitions; do not trust those as app behavior. Map their DOM events to current native bridge methods and preserve the session checkpoint instead of silently restarting.
- Archive delivery reports are untrusted summaries and contain claims beyond this inventory. Do not treat their voice counts, tests, or quality numbers as verified evidence.

**Phase 1 result at baseline:** source identity, archive integrity, contents and protected-byte baseline were verified before integration began. At that checkpoint no asset or app code had been changed. The user then selected **un-encrypted MP4 in Android app-private internal storage**, preserving the current Media3 file/seek path; this is not Keystore encryption and not absolute protection.

## Integration work begun after the baseline

- Copied only the 241 distinct, statically referenced archive assets (80,728,334 bytes before optimization) to `vitrine-video-app/src/main/assets/mockup/v10/`; did not copy the ZIP, delivery reports, generator scripts, or statically unreferenced UI assets. The HTML is derived only to export its existing flow state for the Android adapter. Source/archive SHA-256 and source/optimized sizes for all 241 references are recorded in `docs/PHASE1_V10_ASSET_OPTIMIZATION.tsv`; the original video hashes remain in `docs/PHASE1_V10_VIDEO_SHA256.txt`. Optimization details and media comparisons are in `docs/PHASE1_APK_SIZE_OPTIMIZATION.md`.
- Changed the local WebView asset entry path to the v10 page and added MP4 MIME/HTTP byte-range support, with a focused JVM test added. APK no-compression settings already cover MP4/MP3/WebP.
- Began platform/storage safeguards: `FLAG_SECURE`, `ACCESS_NETWORK_STATE`, FileProvider access to private final exports, and internal `filesDir/vitrine_exports` as canonical render location. Removed render-completion gallery publication; a separate explicit Save/Share path is under implementation. `SessionLifecycleManager` itself remains byte-for-byte unchanged: the separate `V10UiCheckpointStore` records v10 visual screen IDs, while the existing session manager receives only its legacy screen contract. Previous `getExternalFilesDir("vitrine_exports")` results are indexed in place without moving or deleting them.
- Added a v10 UI adapter export hook and bridge script for template selection, response persistence, camera handoff, approved-scene replacement, real native montage, no-network recovery, explicit result actions, visible test-only/pass labels and fake-checkout bypass. Native methods now include local test credits/Pass state, validated-network checks, explicit save/share, local random install ID/event queue, and a private latest-result pointer that can surface the previous `getExternalFilesDir("vitrine_exports")` result without moving/deleting it.
- Current wiring remains uncompiled and unvalidated: the local sandbox has no `java` executable/JDK, so Gradle stopped before compilation. Static checks after the latest edits pass for JavaScript syntax, `git diff --check`, all 241 referenced assets byte-identical to the verified archive, the 306-file protected core and all 11 protected packages. Failed output operations now release their reservation defensively and append a generic local failure event; chooser cancellation/unknown outcomes remain explicitly unconfirmed. These checks do not replace compilation or Android 13+ chooser callback, WebView MP4 seeking, camera flow, session recovery and end-to-end device/emulator validation. Do not treat this working tree as a candidate APK.