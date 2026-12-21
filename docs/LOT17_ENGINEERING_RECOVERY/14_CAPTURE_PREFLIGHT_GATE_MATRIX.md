# 14 — Capture and pre-flight gate matrix

## Qualification

This document maps the capture lifecycle from guide availability to `PreFlightReport`. It is based on source inspection at phase-two HEAD `0077b02a52245adbe5fb0f7ddd1d7e7e7b24143b`; no CameraX, MediaExtractor, emulator, or device run was performed.

## Gate order

```text
package guide/plan
  -> package-derived duration policy
  -> permissions/storage and progression eligibility
  -> CameraX finalize
  -> CapturedSceneTake (real source, not accepted)
  -> review + merchant accept
  -> progression/session checkpoint
  -> RealSessionGuard (application route)
  -> TemplateJobAssembler.validateCaptures
  -> GuidedCaptureValidator or PreFlightValidator
  -> deterministic runId
```

The same conceptual capture contract is intentionally checked more than once at different trust boundaries. The checks are not identical: app-level validation knows `CaptureSource` and portrait geometry; engine `CaptureClip` pre-flight knows the actual local file and its probed media metadata.

## Gate matrix

| Stage | Component / source | Input | Checks | Failure examples | Evidence status |
|---|---|---|---|---|---|
| Package readiness | `SessionLifecycleManager.configureForPackage` and `CaptureProgressionStateMachine.configureRequirements` | loaded package and plan | install required duration/frozen-tail policy; demote previously accepted invalid takes | invalid accepted scene returns to recording | source fact |
| Permission/storage before capture | `MainActivity` + `CameraXSceneRecorder` | Android permissions and session directory | camera/microphone permission; recorder storage guard; native camera binding | permission denied, camera error, insufficient storage | runtime unverified |
| Order before opening camera | `CaptureProgressionStateMachine.canOpenSceneCamera` and `MainActivity.processHostCameraRequest` | scene index and accepted takes | S1 is available first; later scene requires previous scene accepted; one active correlated request | `OUT_OF_ORDER_CAPTURE`, unavailable scene, another active request | source fact |
| CameraX finalization | `CameraXSceneRecorder` callback | finalized MP4 | duration watchdog/finalization, extractor metadata, hash, real source tag | recorder/finalization error or unreadable output | runtime unverified |
| Pending take | `CaptureProgressionStateMachine.onRecordingCompleted` | `CapturedSceneTake` | scene index/ID, real source in production mode, previous acceptance; mark pending rather than accepted | `SYNTHETIC_INPUT_FORBIDDEN`, `OUT_OF_ORDER_CAPTURE` | source fact |
| Merchant review | `MainActivity.openSceneReview/onAcceptCurrentScene` | pending take and native review | review uses the real file; accept is explicit; recap audio and video are mutually exclusive | review playback failure; retake | runtime unverified |
| Merchant acceptance | `CaptureProgressionStateMachine.acceptScene` | pending take | package requirement validation; mark `validatedByMerchant`; next scene or render path | duration/geometry/hash/stream error | source fact, no fresh run |
| App session isolation | `SessionLifecycleManager` and `RealSessionGuard` | accepted takes | current UUID, current session directory, real CameraX source, unique canonical paths/hashes, not consumed | `CROSS_SESSION_FILE_OWNERSHIP_VIOLATION`, `OLD_SESSION_HASH_REUSED`, `SYNTHETIC_SCENE_REJECTED` | source fact |
| Job capture validation | `TemplateJobAssembler.validateCaptures` | descriptors and package | expected scene coverage/order, status, template alias, file, descriptor SHA, unique path/hash, duration | `CAPTURES_SCENE_COVERAGE_ERROR`, `CAPTURE_SHA_MISMATCH`, `CAPTURE_TOO_SHORT` | source fact |
| Guided-session validation | `GuidedCaptureValidator.validateAndMap` | `GuidedCaptureSession` | permissions, interrupted status, package/template, session IDs, file/probe, video stream, duration, mapping to `CaptureClip` | `SESSION_INTERRUPTED`, `SCENE_MISSING`, `CORRUPT_FILE`, `INSUFFICIENT_DURATION` | source fact |
| Render pre-flight | `PreFlightValidator.validate` | `RenderRequest`, plan, audio profile, config | storage/RAM, screens, manifest, audio approval, fonts, exact scene order, actual SHA/probe/duration, run identity | `INCOMPLETE_FLOW`, `MANIFEST_HASH_MISMATCH`, `SCENES_MISMATCH`, `CAPTURE_SHA_MISMATCH` | source fact |

## Duration semantics

`CaptureDurationPolicy` is the shared duration source ([`SceneCaptureValidator.kt:7-30`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/capture/SceneCaptureValidator.kt#L7-L30)):

- `sourceInFrame` and `sourceOutFrame` are offsets inside the merchant's scene file, not final-timeline positions;
- if a scene declares `minCaptureDurationUs`, that value wins;
- otherwise the policy uses the union from minimum source frame to maximum source frame across shots;
- `DURATION_TOLERANCE_US` is `150000` microseconds;
- a frozen tail is permitted only when a shot declares `freezeTailFrames > 0`.

Therefore, the four output windows `6 / 8 / 7 / 9 s` are not universally the four camera minimums. Commerce T1 and Beauty T1 demonstrate the distinction in the phase-one package matrix. A short input is not repaired by interpreting output frames as absolute source frames.

## What `SceneCaptureValidator` checks

`SceneCaptureValidator.validate` ([`SceneCaptureValidator.kt:52-139`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/capture/SceneCaptureValidator.kt#L52-L139)) rejects:

1. missing, unreadable, or empty files;
2. `fromRealCamera = false` when provenance is supplied;
3. blank SHA-256;
4. unusable metadata or absent video stream;
5. non-positive duration;
6. geometry below 480 short side / 720 long side, outside the portrait ratio band `0.52..0.60`, invalid rotation, or effective landscape orientation;
7. duration shorter than the package requirement outside the tolerance, unless frozen tail is allowed.

Audio presence is intentionally not required at this gate. Silent capture is valid for packages that permit the merchant not to speak; audio is carried as metadata and is later used by the package audio policy.

## What `PreFlightValidator` independently checks

`PreFlightValidator.validate` ([`PreFlightValidator.kt:40-195`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/PreFlightValidator.kt#L40-L195)) performs the final engine boundary checks:

- reject a session ID already in the closed set;
- require configured free storage (default `150 MiB`), while reporting available RAM/low-RAM state rather than silently changing JSON;
- require the declared screen sequence when `expectedScreenCount` is present;
- match request template ID to plan;
- verify manifest member hashes and safe relative paths;
- require matching audio profile, voice approval, and either technical mix approval or a founder record covering playable tracks;
- verify declared font files and hashes;
- require `request.captures.map(sceneId)` to equal `plan.scenes.map(id)` exactly, including order;
- require every `CaptureClip` to be validated;
- reject cross-session descriptor IDs and session-directory ownership violations;
- require existing/readable/non-empty local files;
- reject duplicate canonical paths, consumed old-session hashes, SHA mismatches, duplicate content hashes;
- probe the actual file with `MediaExtractor` and require a video stream and positive dimensions;
- require package-derived duration unless frozen tail is declared;
- compute a deterministic `runId` from template/version, sorted response keys/values, and ordered scene/hash pairs.

The actual `validateSingleCapture` implementation is [`PreFlightValidator.kt:197-275`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/PreFlightValidator.kt#L197-L275).

## Two trust profiles

### Production application route

`MainActivity` calls `SessionLifecycleManager.buildVerifiedRenderInputs` before `VitrineRenderEngine.renderPackage`. `RealSessionGuard` has access to `CapturedSceneTake.source`, `validatedByMerchant`, canonical session paths, portrait metadata, and consumed hashes. This is the route that enforces the real CameraX/application-mode boundary ([`AppCaptureContract.kt:329-441`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt#L329-L441)).

### Direct engine/technical route

The public `RenderRequest`/`CaptureClip` API does not carry a `CaptureSource` field. Direct pre-flight still checks local file, hash, stream, session, and duration conditions, but it cannot independently establish that a file originated in CameraX or apply the full app-level portrait validator. This is a deliberate distinction between a reusable engine API and the production application guard, not evidence that synthetic media is accepted by the real app flow.

## Acceptance and retake behavior

A take is pending until merchant acceptance. `retakeScene` removes only the target scene and deletes its unreferenced file only inside the current session root ([`SessionLifecycleManager.kt:196-216`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L196-L216)). Other accepted takes, answers, and `creation_id` remain. When the fourth scene is accepted, the host requests render; Beauty capture-only IDs take a terminal capture-complete branch instead of starting the montage.

## Static gaps requiring device evidence

- `AndroidMediaExtractorProbe` and CameraX finalization were not executed here.
- The descriptor's cached duration/geometry and the later probed file can disagree; the later engine probe is the authoritative render boundary.
- The pre-flight gate checks a video track but does not require audio; output audio is a separate post-export requirement.
- No evidence in this phase proves that a real camera generated four files, that microphone audio was captured, or that review playback worked.
- A successful static validator path is not a release or render qualification.
