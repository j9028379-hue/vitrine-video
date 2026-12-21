# 16 — Media3 source windows, frame timing, and layered scheduling

## Qualification

This is a static derivation of the timing and layer schedulers. It does not claim that Media3 Transformer or OpenGL rendered a frame in this phase.

## Two clocks and one half-open convention

The canonical plan uses integer frames at `plan.fps`. `TimelineEngine.frameToUs` converts a frame boundary to microseconds by integer division; `usToFrame` floors the inverse and clamps to the plan. Scenes and shots use half-open ranges:

```text
[startFrame, endFrameExcluded)
[sourceInFrame, sourceOutFrame)
[outStartFrame, outEndFrameExcluded)
```

`TimelineEngine.stateAtFrame` resolves a clamped frame to scene, shot, grid order, and active transition ([`TimelineEngine.kt:16-59`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/TimelineEngine.kt#L16-L59)). `computeRunId` is unrelated to presentation timing: it hashes template/version, sorted response keys, and ordered capture hashes ([`TimelineEngine.kt:61-78`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/TimelineEngine.kt#L61-L78)).

## Per-shot Media3 window calculation

`Media3SourceClipWindowCalculator.forShot` returns:

```text
sourceDurationUs
clipStartMs
clipEndMs
plannedOutputDurationUs
```

The implementation is [`Media3SourceClipWindow.kt:14-65`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/Media3SourceClipWindow.kt#L14-L65).

### Normal speed

For `playbackSpeed == 1.0`:

```text
outputDurationUs = frameToUs(outEndFrameExcluded) - frameToUs(outStartFrame)
clipStartMs = max(0, frameToUs(sourceInFrame) / 1000)
clipEndMs = frameToUs(sourceOutFrame) / 1000
```

### Non-unit speed

For a declared speed other than `1.0`:

```text
requiredSourceEnd = requiredSourceOutFrameExclusive()
assert requiredSourceEnd <= sourceOutFrame
clipStartMs = max(0, frameToUs(sourceInFrame) / 1000)
clipEndMs = clipStartMs + ceil(outputDurationUs * playbackSpeed / 1000)
```

The end is capped by `sourceDurationUs / 1000`. The calculator rejects a non-positive source, non-finite/non-positive speed, a start outside the source, an empty result, or an end that exceeds the probed source duration. The upward rounding is intended to preserve the final sample after converting to Media3 millisecond APIs.

The key semantic separation is that an `EditedMediaItem` is given the full probed `sourceDurationUs` while the clipping configuration carries the shot window. This avoids treating the final output duration as the duration of the source item, which would make later source windows and slow-motion mappings inconsistent.

## Pipeline materialization

`Media3RenderPipeline.execute` walks each scene and shot ([`Media3RenderPipeline.kt:67-139`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt#L67-L139)):

1. fetch the pre-flight capture by scene ID;
2. use declared shots or a one-shot scene fallback;
3. calculate source/output window from the actual probed duration;
4. create a `MediaItem` with `Uri.fromFile` and millisecond clipping;
5. add `SpeedChangeEffect` when speed is not one;
6. set the full source duration, plan frame rate, audio-removal policy, and effects;
7. concatenate ordinary items into one `EditedMediaItemSequence`.

A single ordinary sequence is the intended decoder-concurrency strategy. It does not mean that a source clip is read sequentially at its original entire duration: each item still has a contract-defined source window.

## Output-frame mapping and voice stems

The same frame mapping feeds capture voice composers. Beauty T1 and Beauty T2 can generate a plan-timed WAV stem, and the generic composer can place capture audio only over declared shot windows. The voice window must obey the same non-overlap and source-frame rules as video. Audio presence on a capture is not enough to make it audible; the plan and audio composition decide whether it is included.

## Layered schedule

`LayeredTimelineScheduler.schedule` preserves simultaneous layers in separate compositor lanes ([`LayeredTimelineScheduler.kt:9-133`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/LayeredTimelineScheduler.kt#L9-L133)).

For each segment/layer it:

- resolves relative active bounds to absolute output frames;
- optionally replaces S3 source parameters with a declared S3-from-S2 reuse variant;
- computes `sourceEnd = sourceStart + floor((duration - 1) * sourceRate) + 1`;
- checks source start/end against declared source scene frames;
- assigns layer zero to the opaque/base lane;
- places additional layers on the first available non-base lane whose previous end is not later than the new start;
- carries anchors, zoom, pan, rectangle keyframes, conditional flag, and reuse selection;
- rejects two simultaneous layers on one composer lane;
- requires all declared layers and a base layer covering each segment;
- verifies each lane is non-overlapping.

`LayeredTimelineSchedule.maximumConcurrentLayers` is the number of lane lists, not a promise that a device can decode that many sources simultaneously. The Media3 pipeline must still run on the target device and its encoder/decoder limits remain open.

## Layered Media3 composition

`Media3RenderPipeline.executeLayered` ([`Media3RenderPipeline.kt:280-499`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt#L280-L499)):

```text
LayeredMontageSpec
  -> LayeredTimelineScheduler
  -> one EditedMediaItemSequence per lane
       -> hidden filler items for gaps
       -> source clip windows + SpeedChangeEffect
       -> LayeredClipGlEffect transforms/masks
  -> optional plan-timed capture voice sequence
  -> LayeredVideoCompositorSettings
  -> composition effects and VitrineAudioProcessor
  -> H.264/AAC Transformer
```

Every lane is filled to `plan.totalFrames`; filler uses a hidden S4 source path to maintain composition duration. The scheduler does not turn overlaps into a serial cut. Global impact/effect events are applied to each simultaneously composited visual lane where the pipeline requests `applyImpact = true`.

For Beauty T2, visual sequences are made video-only and one separate audio-owning sequence is created. The pipeline asserts that exactly one composition sequence owns capture audio, then requires 48 kHz stereo PCM and records audio telemetry.

## Timing invariants

| Invariant | Enforced by | Static implication |
|---|---|---|
| source speed is finite and positive | interpreter, window calculator | no zero/NaN playback |
| speed mapping stays inside declared source window | `requiredSourceOutFrameExclusive` and calculator | no intentional over-read in plan math |
| clip end is within probed source duration | calculator | source file must actually be long enough |
| scene ranges cover total frames contiguously | interpreter | plan clock has no scene hole |
| simultaneous layers remain distinct | scheduler and compositor lanes | overlap is preserved as composition, not flattened |
| every layered lane covers total frames | pipeline filler/requirement | Transformer composition receives full duration |

## Static discrepancies and evidence limits

- Frame-to-millisecond conversion is integer/truncating at API boundaries; the calculator rounds non-unit speed ends upward but the final exported timestamps still require device inspection.
- The canonical structural validator checks scene continuity and speed bounds; the layered scheduler adds lane/source checks. These are complementary, not one universal proof.
- A `LayeredTimelineSchedule` can be structurally valid while the target device cannot sustain the required decoder/compositor load.
- The current phase did not execute Media3, OpenGL, source seek, speed effect, layer overlap, or final duration behavior.
- A generated plan or scheduler object is not visual parity evidence.

## Acceptance tasks

1. Render one ordinary multi-shot plan with a non-unit speed and inspect source/output timing.
2. Render one layered plan with at least two overlapping lanes and verify overlap visually and by timestamps.
3. Include a low-RAM device/encoder probe and record fallback behavior.
4. Verify voice-stem windows and audio ownership in the exported MP4, not only in the schedule.
