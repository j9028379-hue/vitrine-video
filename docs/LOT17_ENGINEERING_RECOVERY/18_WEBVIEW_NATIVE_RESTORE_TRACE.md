# 18 — WebView/native restoration and terminal-output trace

## Qualification

This document describes the current V17 bridge, native host, session checkpoint, and private result restoration from static source inspection. It does not claim a fresh WebView, process-death, FileProvider, chooser, or Android result run.

## Startup sequence

```text
MainActivity.onCreate
  -> SessionLifecycleManager.initialize
       -> closed session/hash registry
       -> active checkpoint parse/restore
       -> stale temp sweep
       -> blank UUID if no restorable draft
  -> create WebView with V17 AssetWebViewClient
  -> load official V17 entry
  -> bridge script calls VitrineAndroid.onWebReady
  -> native pushes answers and restore payload
  -> WebView validates/apply route and returns applied checkpoint JSON
  -> native records applied state
  -> native marks restore complete
  -> ordinary UI persistence is enabled
```

`MainActivity` intentionally disables ordinary WebView screen persistence until the asynchronous restore callback has been validated ([`MainActivity.kt:1229-1241,1263-1357`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1229-L1357)). This prevents boot-time page navigation from overwriting a saved in-progress creation.

## Native session checkpoint

`SessionLifecycleManager` creates an isolated UUID and capture directory, stores form answers, accepted capture metadata, UI screen/scene, status, and source/hash metadata, and maintains closed-session IDs and consumed capture hashes ([`SessionLifecycleManager.kt:33-95,335-380`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L33-L95)).

On restore ([`SessionLifecycleManager.kt:383-474`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L383-L474)) it:

1. rejects missing/invalid UUIDs;
2. deletes a checkpoint only when it is already closed/rendered, not when arbitrary parsing fails;
3. validates the saved screen against a finite restorable set;
4. restores answers and session identity;
5. accepts only files owned by the current session directory, non-empty, and tagged `CAMERAX_REAL`;
6. skips consumed capture hashes;
7. restores validated takes through the progression state machine;
8. requires a saved screen if there is progress;
9. wraps a restore failure in `SessionCheckpointRestoreException`, retaining the checkpoint.

`V10UiCheckpointStore` is the current implementation name for the UI-only checkpoint file. It validates UUID/screen grammar, bounds state JSON to 32,768 characters, writes through a temporary file, and scopes reads to the same creation ID ([`V10UiCheckpointStore.kt:6-95`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/V10UiCheckpointStore.kt#L6-L95)). The name is historical; the current host uses it for the V17 UI restoration boundary.

## Native-to-WebView restore payload

`restoreSessionUiInWeb` sends a protocol-versioned object containing:

- saved screen and scene index;
- template identity and answers;
- applied UI state JSON;
- `allScenesValidated`;
- ordered `validatedCaptures` with synthetic request IDs, native video IDs, and private FileProvider URIs;
- when restoring a completed result, private result URI, output video ID, and `renderStatus=ready`.

A review screen is mapped to the corresponding official `s-capture` guide rather than restoring a native review player. A latest private result is restored only when there is no active draft and a readable result file exists. The native URI is generated only after existence/non-empty checks and is granted to the app package ([`MainActivity.kt:1263-1327,2241-2247`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1263-L1327)).

The WebView callback is then checked by `evaluateUiCheckpoint`: native requires a returned screen ID with the allowed grammar, stores the actual applied state, clears the restore-pending gate, and only then enables ordinary persistence ([`MainActivity.kt:1334-1355`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1334-L1355)). On failure, the UI remains hidden, persistence stays disabled, and the checkpoint is retained for retry/support rather than silently resetting the creation.

## JavaScript validation before mutation

`android-v17-bridge.js.restoreSessionUi` validates the whole snapshot before changing live state ([`android-v17-bridge.js:887-958`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js#L887-L958)):

- protocol version equals the current host version;
- native capture records are ordered `1..4`, have safe video IDs, absolute media URIs, and no duplicate scene;
- an optional poster URI is absolute;
- a requested latest result has `videoUrl`, safe video ID, and `renderStatus=ready`;
- result and poster URIs are absolute;
- the screen matches the allowed screen grammar and `RESTORABLE_SCREENS` set;
- template/sector/specialty/format/language/scene state is reconstructed;
- a session-storage marker prevents a second document boot from replaying the wrong initial route;
- the official route is selected by `routeForScreen`, and page state is applied only after validation.

`showFinalResult` applies similar video ID/URI/duration validation and persists a result record before navigating to the official result page ([`android-v17-bridge.js:960-1000`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js#L960-L1000)).

## Capture/review exclusivity

The native review opens the real take and immediately stops guide audio. Scene-one recap is a separate action: it pauses the looping review video before playing the instruction and deliberately does not auto-resume the video when narration pauses/ends ([`MainActivity.kt:1668-1792`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1668-L1792)). The same exclusivity is enforced when toggling review playback. This is a source-level audio/video state rule, not a fresh listening observation.

Retake releases review playback, invalidates only the selected scene in the page controller, and returns to the guide. Accepting scenes updates the native progression and, after scene four, either signals Beauty capture completion or requests render through the V17 controller ([`MainActivity.kt:1822-1865`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1822-L1865)).

## Correlated native protocol

The V17 bridge creates request IDs and emits serialized version-one requests through the one native dispatcher ([`android-v17-bridge.js:72-87`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js#L72-L87)). Native dispatches `camera.open`, `render.prepare`, `share.whatsapp`, `export.save`, and `payment.request` ([`MainActivity.kt:2510-2522`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L2510-L2522)).

Capture correlation:

- native rejects invalid IDs/scenes, conflicting active requests, and progression-ineligible scenes;
- success contains a FileProvider `content://` URI, stable capture video ID, duration, and aspect ratio;
- terminal payloads are cached for bounded replay;
- page-side `receiveCapture` accepts only matching pending request/scene and safe media identity/URI.

Render correlation:

- native requires all four accepted scenes;
- the request's ordered `{scene, videoId}` list must equal `actualCaptureVideoIds()` from the current session;
- progress is clamped to `0..99` and never moves backward;
- ready requires a safe output ID and absolute media URI;
- native clears the active request only at terminal error/ready;
- page-side terminal replay is accepted only for the same request/identity.

The native implementation is [`MainActivity.kt:2295-2425`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L2295-L2425); the page-side state machine is [`android-v17-bridge.js:214-328`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js#L214-L328).

## Private result and explicit actions

A verified render is retained in app-private storage and exposed to WebView via an app-owned URI. It is not automatically inserted into MediaStore. `export.save` copies it to MediaStore on newer Android or a user-selected document on legacy Android, checks copy/read-back size, and only then completes the local test entitlement operation. `share.whatsapp` currently opens a generic Android `ACTION_SEND` chooser; a chosen component proves local hand-off, not WhatsApp delivery ([`MainActivity.kt:2524-2778`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L2524-L2778)).

`payment.request` calls `LocalTestEntitlementStore.activatePass`; it is explicitly a local candidate/test ledger, not a card charge or server entitlement. The protocol label and UI action must not be reported as production payment evidence.

## Restoration matrix

| State at interruption | Native restore target | Page/native guard | Static qualification |
|---|---|---|---|
| form or navigation | saved official screen and answers | UUID/screen/state validation; writes blocked until applied | source fact, no process-death run |
| guide/capture | `s-capture` with scene index | accepted files ordered/owned; no active recorder restoration | source fact, no camera run |
| review overlay | corresponding guide | review is not restored as a live native player | source fact |
| failed render | preserved session and prior progress | `FAILED_PRESERVED`, retry path | source fact, no render run |
| completed private result | official result page with private URI | readable non-empty file; `ready` contract | source fact, no WebView playback run |
| malformed checkpoint | invisible WebView + retry/support dialog | checkpoint retained, no silent reset | source fact, no fault-injection run |
| explicit save/share | no automatic public copy | action-specific local verification/chooser status | source fact, no chooser run |

## Acceptance tasks and limits

The current code contains a coherent restoration/correlation design, but this phase did not verify:

- WebView document loading and route replacement on an Android WebView;
- private `content://` playback through the WebView renderer;
- process death or activity recreation at each checkpoint;
- CameraX review and recap audio on a device;
- MediaStore/document copy or chooser callback;
- remote app delivery or payment.

The next runtime bundle should capture request IDs, native/page terminal payloads, checkpoint files without merchant content, private result hashes, and the exact device/API level. It must preserve the distinction between **handed to chooser**, **saved locally**, **paid/entitled**, and **delivered**.
