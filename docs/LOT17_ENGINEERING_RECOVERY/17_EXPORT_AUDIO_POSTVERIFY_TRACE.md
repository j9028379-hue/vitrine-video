# 17 — Export, audio reservation, and post-verification trace

## Qualification

This document records the static export contract at phase-two HEAD `0077b02a52245adbe5fb0f7ddd1d7e7e7b24143b`. No Transformer export, codec probe, audio decode, playback, or MP4 inspection was performed in this phase.

## End-to-end engine order

```text
VitrineRenderEngine.renderPackage
  -> TemplateJobAssembler
  -> GuidedCaptureValidator / RenderRequest
  -> UniversalJsonInterpreter or preparsed plan
  -> resolveAudioProfileForRender
  -> PreFlightValidator
  -> reserve shared music track
  -> materialize and SHA-check track
  -> decode music to PCM
  -> Media3RenderPipeline (standard or layered)
  -> PostRenderVerifier
  -> move/copy Film.mp4 and write metadata
  -> commit music rotation
  -> success callback
```

Failure paths write structured error artifacts where possible, preserve the active session through the app callback, and release an uncommitted music reservation in `finally`. The success path does not commit the rotation until technical verification and final metadata placement have completed ([`VitrineRenderEngine.kt:267-363`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L267-L363)).

## Configuration contract

`EngineConfig` defaults ([`EngineConfig.kt:3-16`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/EngineConfig.kt#L3-L16)):

| Setting | Default | Meaning |
|---|---:|---|
| minimum free storage | 150 MiB | pre-flight storage gate |
| low-RAM threshold | 2048 MiB | encoder/runtime telemetry and choice context |
| max simultaneous decoders | 2 | declared engine configuration; layered runtime still needs device evidence |
| prefer hardware encoder | true | encoder preference |
| prefer H.264 Baseline | true | requested profile policy |
| allow software fallback | true | fallback is permitted after encoder selection failure/fallback event |
| audio | 48 kHz, 2 channels, 192 kb/s | requested delivery audio |
| video bitrate | 4 Mb/s | requested video encoder setting |
| duration tolerance | 0.25 s | post-export duration tolerance |

`LowRamEncoderFactory` requests H.264 Baseline Level 3.1, one-second I-frame interval, configured video bitrate, configured AAC bitrate, optional AAC-LC for Beauty T2, and software fallback ([`LowRamEncoderFactory.kt:22-50`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/video/LowRamEncoderFactory.kt#L22-L50)). These are requested settings, not by themselves proof of the resulting codec bitstream.

## Music reservation and source integrity

The global audio path is deliberately outside merchant text:

1. `GlobalMusicCatalog.load` reads the current catalog, verifies song/version counts, finite positive playable durations, and computes a catalogue SHA.
2. `SharedMusicRotationStore.reserve` chooses a track number for `globalRunId = templateId:preFlight.runId`.
3. `GlobalMusicCatalog.materialize` deterministically selects one version by run ID, requires enough playable duration, extracts a package member or decrypts a private-vault source, and recomputes the selected file SHA.
4. `PcmTrackDecoder.decodeTo48kStereoPcm` streams decoder output, converts rate/channels where needed, rejects empty/truncated PCM, and bounds duration.
5. `VitrineAudioProcessor` consumes the PCM without loading an arbitrary full music bed into memory.
6. `SharedMusicRotationStore.commit` runs only after the verified result and metadata finalization; an exception releases the reservation.

Relevant sources are [`GlobalMusicCatalog.kt:86-149`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/GlobalMusicCatalog.kt#L86-L149), [`PcmTrackDecoder.kt:45-152`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/PcmTrackDecoder.kt#L45-L152), and [`VitrineRenderEngine.kt:230-265,332-342`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L230-L265).

A catalog/profile/vault hash establishes byte provenance. It does not establish that the track was audible, legally cleared in production, or accepted by a remote rights system.

## Mix and ducking contract

`AudioDuckingEngine` processes 48 kHz 16-bit stereo chunks with a smooth attack/release envelope, voice VAD/hold settings, profile open-bed and under-voice gains, source loudness/true-peak normalization where declared, and a soft peak limiter ([`AudioDuckingEngine.kt:10-193`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/AudioDuckingEngine.kt#L10-L193)). It records telemetry such as:

- total and active ducking hops;
- maximum/minimum applied music gain;
- measured duck depth and speech-to-music relationship;
- maximum output peak.

The current implementation treats `minimumSpeechToMusicDb` as a diagnostic target rather than an instruction to keep attenuating the bed indefinitely. This is a source-level behavior statement, not an audio listening result.

For Beauty T2, the pipeline requires 48 kHz stereo, composes a separate plan-timed capture voice stem, ensures one audio-owning composition sequence, and writes `audio-mix-telemetry.json` after the post-verifier returns ([`Media3RenderPipeline.kt:389-492`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt#L389-L492); [`VitrineRenderEngine.kt:289-308`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L289-L308)).

## Media3 output hand-off

The standard pipeline uses one sequence and the layered pipeline uses one sequence per compositor lane plus optional audio sequence. Both configure Transformer with H.264/AAC MIME types, portrait encoding when `height > width`, encoder factory, progress callbacks, and a temporary export path. The result of `Media3RenderPipeline.execute` indicates whether the hardware/fallback path was used; it is not a human review signal.

## Post-render gate

`PostRenderVerifier.verifyAndBuildReport` ([`PostRenderVerifier.kt:16-128`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/PostRenderVerifier.kt#L16-L128)) refuses:

1. absent or very small MP4 (`< 1024` bytes);
2. missing video track;
3. missing audio track;
4. audio MIME other than `audio/mp4a-latm`;
5. audio sample rate/channel count different from `EngineConfig`;
6. dimensions different from the `RenderPlan`;
7. duration outside `EngineConfig.durationToleranceSec` when a duration is reported.

It then computes the final MP4 SHA and creates `RenderReport` with template/version, dimensions, fps/frames, duration, codec MIME, source scene hashes/frame windows, active audio scenes, price-display flag, encoder mode, render time, heap estimate, and color-treatment flags.

The post-verifier does **not** currently inspect every requested encoding detail. In particular, Baseline/Level, bitrate, profile metadata, loudness measurement, and human visual/auditory approval are not all rechecked here. If those are acceptance criteria, the Android validation bundle must include independent `MediaFormat`/codec and audio measurement evidence.

## Finalization and session closure

After verification, `VitrineRenderEngine` places `Film.mp4`, writes `resultat.json`, `controle.json`, and optional `CREDITS.txt`, then commits music rotation. `MainActivity` records the private result and calls `SessionLifecycleManager.onRenderSucceededAndVerified` only after the private final file is durable ([`MainActivity.kt:1946-1964`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1946-L1964)).

The session manager then:

- adds the completed creation ID to its closed registry;
- records accepted capture hashes as consumed;
- deletes only temporary scene/checkpoint state;
- retains the private final MP4;
- creates a new blank creation UUID.

A failed render changes the state to `FAILED_PRESERVED` and persists the current answers/captures for retry ([`SessionLifecycleManager.kt:261-310`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L261-L310)).

## Static acceptance matrix

| Claim | Current source supports | Still requires |
|---|---|---|
| reservation is not consumed before verified success | reserve/commit/release orchestration | failure/retry execution |
| selected music bytes are SHA-checked | catalog/materializer source | actual private-vault decode on device |
| mixer uses profile-driven ducking and telemetry | audio source | waveform/loudness/listening evidence |
| MP4 must contain video and AAC audio at configured rate/channels | post-verifier | actual export |
| output dimensions and duration are checked | post-verifier | actual MP4 |
| H.264 Baseline is requested | encoder factory | independent output codec inspection |
| private result survives session cleanup | source/storage contract | device filesystem/readback |
| share or save proves delivery | **not supported** | external app/recipient evidence; chooser only proves hand-off |

## Acceptance tasks

- Run standard and layered exports with real captures on a declared device.
- Retain `Film.mp4`, `resultat.json`, `controle.json`, SHA, codec metadata, and audio telemetry where applicable.
- Inspect AAC MIME/rate/channels and H.264 profile/level/bitrate independently.
- Listen to guide, voice, and music paths and record an intelligibility review.
- Exercise reservation failure, retry, verified success, private result restore, explicit save, and chooser cancellation.
