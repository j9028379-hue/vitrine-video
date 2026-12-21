# 07 — Android runtime, CameraX, and session trace

## Runtime layers

```text
Android Activity / lifecycle
  ├─ official Lot 17 WebView (V17 documents unchanged)
  ├─ AssetWebViewClient + https app-assets host
  ├─ CameraX native overlay + review overlay
  ├─ guide audio / native preview player
  ├─ TemplatePackageRepository / package cache
  ├─ SessionLifecycleManager / checkpoint files
  └─ VitrineRenderEngine / private result / explicit save-share
```

`MainActivity` owns the Android side of the boundary. The official page does not receive arbitrary local paths and does not invoke CameraX, Media3, MediaStore, or the Android chooser directly.

## WebView asset host

`AssetWebViewClient` serves only:

```text
https://appassets.vitrinevideo.local/mockup/v17/...
```

The entry document is:

```text
/mockup/v17/etapes/index.html?ecran=langue&lang=fr
```

The V17 bridge is loaded separately at `/mockup/v17/android-v17-bridge.js?v=2`. URL overrides reject non-official documents, and intercepted requests reject traversal. The response builder supplies MIME types, exact lengths where possible, `Content-Encoding` null for binary media, and HTTP byte ranges for MP3/MP4/WebM. A known WebView issue for the small scene-one guide is handled by serving the full clip rather than a range; this is an implementation workaround, not proof of device audio success.

The current Gradle asset-sync task stages the V17 source tree, shipped ZIPs, and music. It excludes V10 from the generated Lot 17 Android assets and excludes selected historical/development media. The repository still contains V10 for historical/other UI evidence.

## WebView and native restoration boundary

At startup:

1. `SessionLifecycleManager.initialize()` loads closed-session IDs and consumed capture hashes, retains a valid unfinished checkpoint, and sweeps stale temporary sessions.
2. `MainActivity` opens the WebView with ordinary screen persistence disabled.
3. `onWebReady` pushes saved responses and asks `VitrineNativeCallback.restoreSessionUi(...)` to apply the durable state.
4. Native validates the returned screen ID, records the applied checkpoint, marks restoration complete, then enables ordinary screen/checkpoint writes.
5. A review screen is restored as the corresponding scene guide rather than as a live review player. A malformed checkpoint is retained and surfaces a recovery error; it is not silently discarded.
6. A completed private result can be restored to the result screen with an app-owned `content://` URI, but it is not automatically exported to MediaStore.

This prevents boot-time `s-intro` events from overwriting a user’s in-progress form/capture state.

## Native CameraX path

`CameraXSceneRecorder` is the real capture boundary:

1. Verify CAMERA and RECORD_AUDIO permissions.
2. Select the back camera, falling back to front only if no back camera exists.
3. Bind Preview and `VideoCapture<Recorder>` to the Activity lifecycle with HD quality and lower-than-SD fallback.
4. Refuse to begin below the 40 MiB free-space threshold.
5. Write a uniquely named scene MP4 under `sessions_tmp/<creation_id>/captures/`.
6. Enable microphone audio when permission is present.
7. Stop at the target plus warm-up headroom, with a watchdog fallback.
8. Probe the finalized file with `MediaExtractor`.
9. Compute SHA-256 and apply `SceneCaptureValidator` with `fromRealCamera=true`.
10. Emit a `CapturedSceneTake` tagged `CAMERAX_REAL`, not merchant-accepted yet.

The validator requires a readable non-empty file, hash, usable video stream/timestamps, portrait geometry, minimum resolution/ratio, valid rotation, and the target duration except where the plan declares a frozen tail. The code can report a real failure; this audit did not generate a new device capture.

## Review and acceptance

The WebView asks for a scene; Android opens the native camera overlay. After recording, the native review overlay plays the take and offers retake or accept. Accepting one scene updates the progression state machine and persists the session. Retaking invalidates only that scene, deletes its unreferenced temporary file within the current session root, and preserves the other scenes and form answers.

When all four scenes are accepted, the V17 controller requests `render.prepare`; Android independently checks the scene list and native video IDs before launching the render. The page cannot mark a missing or foreign capture as ready merely by sending a JSON record.

## Session isolation and recovery

`SessionLifecycleManager` creates a UUID `creation_id` and private temp root for each creation. Its status state is:

```text
DRAFT -> RECORDING -> READY_FOR_RENDER -> RENDERING
                              └──────────────> FAILED_PRESERVED
verified render + private retention -> COMPLETED_CLEANED -> fresh UUID DRAFT
```

The checkpoint contains session/template identity, UI screen/scene, merchant responses, capture paths and metadata, source tag, validation state, and hashes. Restore accepts only valid UUIDs, known screens, current-session paths, real-camera source tags, readable files, and unconsumed hashes. A checkpoint parse failure is retained so the user’s data is not erased by an attempted recovery.

A failed render preserves the current session and answers for retry. A verified render plus durable private final MP4 closes the session, records closed IDs and consumed capture hashes, deletes only temporary scene/work state, and creates a new blank session. The final private MP4 and any public copy are not deleted by session cleanup.

## Package loading and private result

`TemplatePackageRepository.ensureLoaded()` maps the selected application ID to the appropriate physical ZIP, stages private music libraries, handles Beauty aliases, and caches a verified versioned package directory. Beauty T1 and Beauty T4 have separate rotation identities while reusing already-shipped private vault bytes through explicit library metadata; this is not an archive duplication claim.

Successful render output remains in app-private `vitrine_exports/<creation_id>/Film.mp4`, is indexed by `LatestPrivateVideoStore`, and is made available to the WebView through a FileProvider URI. The browser-facing code sees a URI, not a filesystem path.

## Save/share and payment boundary

- `export.save` / native save reserve a local test entitlement, require a validated network status, copy to MediaStore or a user-selected document, read back or query size, and finish the reservation only after verification.
- `share.whatsapp` / native share creates an app-owned read URI, launches the Android chooser, and completes the local test operation when Android reports the selected target. The chooser callback proves hand-off/selection only, not delivery by WhatsApp or any target.
- `payment.request` calls `LocalTestEntitlementStore.activatePass`. This is an explicit local candidate-build/test ledger, not a card payment, server entitlement, or production subscription.

No production payment, cloud export, WhatsApp delivery, or deployed service is evidenced by this audit.

## Runtime evidence qualification

The source has explicit runtime gates and recovery behavior. The audit did not run an APK, emulator, physical phone, camera sensor, microphone, WebView media playback, MediaStore copy, chooser, payment screen, or production endpoint. Those remain acceptance tasks in `11_RISKS_AND_RECOVERY_PLAN.md`.
