# 15 — Universal JSON interpretation and RenderPlan trace

## Qualification

This is a source-level map of the universal interpreter and its package-loader context. It does not claim that every ZIP was interpreted on Android in this phase or that any resulting frame was visually reviewed.

## Interpreter entry and dispatch

`UniversalJsonInterpreter.parsePartitionJson` parses one JSON object and selects the first compatible parser in this order ([`UniversalJsonInterpreter.kt:7-29`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt#L7-L29)):

```text
ContratCandidatParser
  else PartitionV1Parser
  else EngineeringSpecParser
  else EvidenceMontageContractParser (with render/film.py when supplied)
  else fail: Format JSON de partition non reconnu
```

The selected parser produces one canonical `RenderPlan`. The interpreter then calls `EngineCapabilities.assertSupported` and `validateStructuralIntegrity`. Parser selection is shape-based, not a package-ID switch; the package ID/version remains data in the resulting plan.

| Parser family | Static source shape | Canonical information preserved |
|---|---|---|
| `ContratCandidatParser` | candidate contract with scenes/effects/typography | scene windows, shots, source windows, effects, text, audio ID |
| `PartitionV1Parser` | V1 partition with dimensions/fps/scenes | scenes, transitions, overlays, capabilities |
| `EngineeringSpecParser` | engineering/spec plans and units | movement, plans, transitions, text and timing |
| `EvidenceMontageContractParser` | evidence montage fields and source effects | source-authored effects, timing, text, render-script support |

The exact package-to-parser shape and declared/default geometry are recorded in [`02_PACKAGE_INVENTORY.json`](02_PACKAGE_INVENTORY.json); this trace does not flatten those distinct contracts into one creative schema.

## Canonical `RenderPlan`

`RenderPlan` ([`RenderPlan.kt:484-511`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/RenderPlan.kt#L484-L511)) contains:

- template ID/version, status label, fps, width, height, total frames;
- ordered `SceneSpec` entries;
- transitions and frame-style cuts;
- optional text overlay and color grading;
- audio profile ID;
- required and unknown capabilities;
- visual effects and whether capture audio may be retained;
- source plan JSON for audit/replay.

A scene contains `startFrame`, `endFrameExcluded`, role/raccord metadata, shots, and optional package-declared `minCaptureDurationUs`. A shot contains source/output half-open frames, freeze-tail allowance, playback speed, viewport/motion/grid data, and optional crop keyframes.

The plan is declarative. It does not contain a merchant's local path or a proof that a capture is real; those arrive through `RenderRequest.captures` and the application session guard.

## Structural integrity gates

`validateStructuralIntegrity` ([`UniversalJsonInterpreter.kt:121-162`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt#L121-L162)) rejects:

1. non-positive fps, dimensions, total frames, or empty scene list;
2. a first scene that does not start at frame zero;
3. non-contiguous scene ranges;
4. zero/negative scene duration;
5. non-finite or non-positive playback speed;
6. speed-remapped shots with invalid source/output ranges;
7. a speed mapping whose required source end exceeds the declared source window;
8. transitions outside the total frame range or extending beyond it;
9. a final scene end different from `totalFrames`.

This is an integrity gate rather than a visual-fidelity gate. A structurally valid plan can still need a human review of crop, text, timing, color, and transitions after an actual render.

## Capability gate

Each effect and transition is mapped to a `CapabilityId` through `EffectKind` and `TransitionType` ([`RenderPlan.kt:29-69,156-205`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/RenderPlan.kt#L29-L205)). Unsupported or unknown capabilities fail closed before Media3. The generic renderer does not add a creative default for an effect absent from the contract.

This protects against a common false positive: parser coverage can be green while a newly declared transition is not executable. In the current source, the capability catalog is the gate; the Android run still has to prove that the selected Media3/OpenGL implementation completed on the target device.

## Source/output frame semantics

`CutSegmentSpec.sourceFrameAtOutputFrame` maps one output frame to a source frame ([`RenderPlan.kt:115-143`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/RenderPlan.kt#L115-L143)):

```text
source = sourceInFrame + floor((outputFrame - outStartFrame) * playbackSpeed)
```

The last required source sample is exclusive. This distinction is reused by capture duration, Media3 clipping, voice-stem placement, and layered scheduling. `sourceInFrame/sourceOutFrame` are local to the scene's merchant capture; `outStartFrame/outEndFrameExcluded` are positions in the final plan.

## Audio profile interpretation

`parseAudioProfileJson` ([`UniversalJsonInterpreter.kt:68-119`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt#L68-L119)) reads approved track numbers, playable file paths, licence/credit metadata, and mix values. Entries marked non-redistributable or without a file path remain approval metadata but are omitted from the playable renderer pool. The mix becomes `AudioMixConfig`, including target loudness, open/under-voice gains, attack/release, and optional minimum gap.

`resolveAudioProfileForRender` applies the founder approval record after a preparsed profile or package file is selected ([`UniversalJsonInterpreter.kt:36-65`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt#L36-L65)). This prevents a package-loader fast path from bypassing an explicit approval record. `PreFlightValidator` then requires voice approval and either technical mix approval or an explicit founder selection covering every playable track.

The static contract does not assert that a track was heard, that a licence was independently verified, or that the output mix is intelligible.

## Package-loader relationship

`TemplatePackageLoader` performs interpretation in a wider integrity context ([`TemplatePackageLoader.kt:70-345`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L70-L345):

- safe ZIP staging and root resolution;
- manifest member size/hash checks;
- contract/partition parsing and layered source-plan checks;
- form and guide loading;
- guide scene order and duration comparison against plan;
- template schema required-field checks;
- audio profile/catalogue/private-library loading;
- font and source hash checks;
- cross-file template/version/audio/schema/approval coherence.

The loader may supply a preparsed `RenderPlan` and `AudioProfileSpec` to the job assembler and engine. The engine still retains direct parse paths for raw `RenderRequest` callers.

## Defaults and evidence wording

Some legacy parsers provide defaults when a field is absent. Phase-one inventory labels effective geometry as `declared_or_parser_default`. The correct statement is therefore:

> The current interpreter resolves the named package to a 30 fps portrait plan with the declared or parser-default geometry recorded in the inventory.

It is not correct to turn a parser default into a package-authored creative declaration. Similarly, a parsed effect list is not proof that the effect rendered visibly on a phone.

## Static contract/orchestration observations

| Observation | Consequence | Qualification |
|---|---|---|
| parser dispatch is ordered by shape | overlapping JSON shapes would be resolved by the first compatible parser | current source fact; package tests should cover ambiguous shapes |
| unknown capabilities fail closed | a plan cannot silently degrade to an unimplemented effect | source/contract fact; no device export in this phase |
| structural validation checks scene continuity and speed bounds | later Media3 window math starts from bounded frame ranges | does not prove source file has enough frames until file probe/export |
| audio approval is separate from playable track materialization | a reference-only approved song can be retained as metadata without entering the pool | no listening or rights operation was run |
| `sourcePlanJson` is retained | source-authored contract can be audited/replayed alongside canonical fields | no replay artifact generated here |

## Acceptance tasks

- Execute parser/package tests for all 11 physical ZIPs and their aliases.
- Run representative standard, speed-remapped, effect-rich, and layered plans on Android.
- Compare frame/timecode observations to source contracts; do not call parser success visual parity.
- Verify audio approval, selected file SHA, playable duration, and final listening evidence separately.
