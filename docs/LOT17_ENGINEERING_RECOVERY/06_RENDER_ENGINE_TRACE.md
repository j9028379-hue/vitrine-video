# 06 — Universal render-engine trace

## Entry contracts

The render engine exposes three useful entry shapes:

- `validateOnly(RenderRequest)` — parse the partition and audio profile, then run pre-flight without encoding.
- `validatePackageJob(LoadedTemplatePackage, responses, captures, ...)` — import-derived package, form answers, and scene descriptors are assembled into a canonical job and pre-flighted.
- `renderPackage(...)` / `renderZipPackage(...)` — the same package/job checks followed by Media3 export, post-render verification, private finalization, and rotation commit.

`VitrineRenderEngine` is Android/JVM-compatible source, but the actual Media3 Transformer/OpenGL execution requires an Android runtime. This audit inspected the path; it did not run it.

## Stage-by-stage flow

```text
ZIP import or cached package
  1. TemplatePackageLoader
  2. UniversalJsonInterpreter -> RenderPlan
  3. TemplateJobAssembler -> responses + ordered SceneCaptureDescriptor list
  4. PreFlightValidator
  5. reserve global music / resolve private or package source
  6. decode selected version to 48 kHz stereo PCM
  7. Media3RenderPipeline
       -> EditedMediaItemSequence or layered sequences
       -> source clip windows and speed effects
       -> VitrineSceneGlEffect
       -> temporal/final/text overlays
       -> VitrineAudioProcessor
       -> H.264/AAC Transformer export
  8. PostRenderVerifier
  9. atomically place Film.mp4 + resultat.json + controle.json
 10. commit music rotation only after success
```

Failure at any stage writes `erreur.json` and `erreur_detail.json` where possible. A music reservation is released from the `finally` path unless it has been committed after a verified final result.

## Package import and universal interpretation

`TemplatePackageLoader` imports a ZIP into a staging directory, rejects unsafe extraction paths, resolves the package root, verifies `MANIFEST.json` member hashes, and cross-checks:

- catalogue template ID/version and contract path;
- partition/contract parseability and structural timeline;
- form and guide references, including references nested relative to the contract;
- job/template schema paths;
- audio profile and audio catalogue/voice documents;
- font declarations and hashes;
- layered montage dimensions/fps/frame count/source hash where present;
- private or bundled library metadata.

`UniversalJsonInterpreter` chooses a parser by shape:

| Parser | Recognized shape | Canonical output |
|---|---|---|
| `ContratCandidatParser` | `template_id`, `scenes`, `effets`, `typographie` | scenes/shots, source/output windows, zoom, text/effects |
| `PartitionV1Parser` | `template_id`, `scenes`, `dimensions`, `fps` | V1 scene plan, transitions, overlays, capability set |
| `EngineeringSpecParser` | `gabarit`, `plans`, `units` | movement curves, plans, transitions, text blocks |
| `EvidenceMontageContractParser` | `format_propose`, `scenes`, `effets`, `cadrage` | source-authored effects, timing, text/render script |

The parsers preserve declared package values in a single `RenderPlan`: output geometry, 30 fps timing, scene frame windows, source cut windows, playback speed, motion/easing, transitions, visual effects, text windows, font assets, audio profile ID, and required capabilities. Unknown capabilities fail closed through `EngineCapabilities.assertSupported` rather than becoming an unrecorded creative default.

The effective geometry is package-specific but the current shipped contracts resolve to portrait 720×1280 at 30 fps and 900 frames where declared. Parser defaults exist for legacy shapes; `02_PACKAGE_INVENTORY.json` labels those values as `declared_or_parser_default`, so a fallback is not misrepresented as an explicit package declaration.

## Pre-flight contract

`PreFlightValidator` checks, among other things:

1. output directory and free storage;
2. low-RAM/device information for encoder selection;
3. expected visited-screen sequence when the schema declares it;
4. `request.templateId == plan.templateId`;
5. manifest member SHA-256 values against resource bytes;
6. required audio profile ID, voice approval, mix approval or explicit founder-approved playable selection;
7. declared font paths and SHA-256 values;
8. exact scene ID/order coverage;
9. capture validation, including session ownership, path uniqueness, hash uniqueness, old-session hash rejection, MP4/video-track readability, portrait geometry, and package-specific duration policy;
10. deterministic `runId` derived from template/version, responses, and ordered capture hashes.

Capture source windows are offsets into each merchant video, not absolute frame positions in the final 900-frame timeline. `CaptureDurationPolicy` uses package-declared minimum source duration when available; otherwise it derives required source frames from the union of shot windows. Frozen tails are allowed only for plans that declare them.

## Timeline and visual effects

`TimelineEngine`, `LayeredTimelineScheduler`, and `Media3SourceClipWindowCalculator` translate the canonical plan into source clip windows. Speed changes are represented by `SpeedChangeEffect`; source clip duration is kept separate from the output duration so later windows do not become accidentally overlong or short.

The OpenGL/video path contains:

- `VitrineSceneGlEffect` for aspect-preserving portrait crop, zoom/pan, grid/cell layouts, transitions, freeze/crossfade, veils, glow, blur, and other declared effects;
- `LayeredClipGlEffect` and `LayeredVideoCompositorSettings` for source-authored multi-lane packages;
- `VitrineTemporalFrameOverlay` for frame-bounded overlays/effects;
- `VitrineBitmapTextOverlay`/`VitrineDeclarativeFinalOverlay` for resolved text, scrims, decorative final treatment, and package text windows;
- `EngineTypefaceFactory` and `TrueTypeFontInspector` for declared font selection and validation.

Effect operations are normalized into `EffectKind`/`TransitionType` capabilities. The contract remains the creative source: an effect absent from a package is not silently added by the generic renderer. A plan's static effect count demonstrates declarations and parser coverage, not a watched visual comparison.

## Media3/OpenGL export

`Media3RenderPipeline` builds a single edited sequence for ordinary plans so only one hardware decoder is active at a time. Layered plans create parallel sequences after synchronizing layer dimensions, fps, total frames, and filler capacity. It sets portrait encoding for portrait plans, chooses a low-RAM-aware encoder factory, targets H.264 video and AAC audio, and reports progress through a `Transformer.Listener`/progress ticker.

For Beauty T2, the source path additionally requires 48 kHz stereo PCM, one audio-owning sequence for the separately composed capture voice, measurable ducking activity, and non-empty audio telemetry. For other profiles, the plan's `includeCaptureAudio` controls whether capture audio is retained in the mix. These are code gates, not fresh audio measurements from this audit.

## Audio path

The engine loads `GlobalMusicCatalog`, reserves a rotation number from `SharedMusicRotationStore`, deterministically selects a version for the run ID, materializes a package member or private vault source, verifies its SHA-256, decodes it to 48 kHz stereo PCM, and passes it to `VitrineAudioProcessor`.

`VitrineAudioProcessor` uses streaming buffers rather than loading the entire bed into memory. `AudioDuckingEngine` measures/controls music gain under capture speech and the processor records telemetry such as ducking hops, measured gains, peak, and minimum speech-to-music gap where available. A profile with a missing required playable source, mismatched approval, insufficient duration, or invalid bytes fails closed.

## Post-render verification and finalization

`PostRenderVerifier` opens the exported MP4 with `MediaExtractor` and requires:

- non-empty output;
- video track;
- audio track;
- AAC MIME, configured sample rate, and configured channel count;
- exact plan dimensions;
- duration within configured tolerance;
- output SHA-256.

It produces `RenderReport` scene metadata, source hashes, frame ranges, active audio scenes, codec/dimensions/fps, output hash, encoder mode, render duration, heap estimate, and declared color-treatment flags. `VitrineRenderEngine` then places `Film.mp4`, writes `resultat.json`, `controle.json`, and optional `CREDITS.txt`, and commits the music reservation only after those success steps.

## Evidence qualification

This trace proves that the current source contains a universal render path and its gates. It does not prove:

- a Media3 Transformer invocation completed on a device in this audit;
- every shipped package produced a playable MP4;
- OpenGL output visually matches every source reference;
- audio loudness/ducking was listened to or independently measured on a phone;
- an APK was built, installed, or delivered to a user.
