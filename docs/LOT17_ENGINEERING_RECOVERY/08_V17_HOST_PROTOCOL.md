# 08 — Current V17 host protocol

## Status

This document describes the current correlated bridge at `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` and its `MainActivity` dispatcher. It supersedes older phase-one descriptions that stopped at page navigation or described camera/render as placeholders.

The protocol version is `1`. The page emits one serialized request through `VitrineAndroid.handleHostRequest`; native returns only through `window.vitrineParcours` callbacks. DOM `vitrine:host-request` events are observable for a browser harness, but the Android JavaScript interface is the implementation path.

## Request envelope

Every request is:

```json
{
  "version": 1,
  "action": "camera.open | render.prepare | share.whatsapp | export.save | payment.request",
  "payload": { "requestId": "..." }
}
```

The bridge keeps pending operations by category and creates request IDs of the form `lot17-<kind>-...`. Native accepts a stricter alphanumeric/`._:-` request-ID grammar and a maximum length of 256.

## Operation matrix

| Action | Required payload identity | Native operation | Callback | Terminal statuses |
|---|---|---|---|---|
| `camera.open` | `requestId`, `scene` 1–4, page context | CameraX scene overlay, real recording, review/accept | `receiveCapture` | `success`, `error`, `cancelled` |
| `render.prepare` | `requestId`, exactly four ordered `{scene, videoId}` records | native ID/session check, package job assembly, Media3/OpenGL render | `receiveRender` | `ready`, `error`; intermediate `rendering` |
| `share.whatsapp` | `requestId`, rendered `videoId` | local entitlement reserve, network check, FileProvider URI, Android chooser | `receiveAction` | `pending`, `success`, `error` |
| `export.save` | `requestId`, rendered `videoId` | local entitlement reserve, network check, MediaStore/document copy and verification | `receiveAction` | `pending`, `success`, `error` |
| `payment.request` | `requestId`, `pass=express|pro` | local candidate-build entitlement activation | `receivePayment` | `success`, `error`, `cancelled` |

The `share.whatsapp` label describes the product action/chooser route; the current Android code opens a generic `ACTION_SEND` chooser. It does not claim that a WhatsApp package was selected or that a message was delivered.

## Capture request/response

Page request example:

```json
{
  "version": 1,
  "action": "camera.open",
  "payload": {
    "requestId": "lot17-capture-...",
    "sector": "commerce",
    "format": "COMMERCE-T3",
    "specialty": null,
    "scene": 1,
    "answers": {},
    "language": "fr"
  }
}
```

Native verifies request ID, scene range, duplicate/active request state, progression eligibility, and the native session state. Terminal success includes:

```json
{
  "requestId": "...",
  "scene": 1,
  "status": "success",
  "videoId": "capture-...",
  "videoUri": "content://...",
  "duration": 6.2,
  "aspectRatio": "720:1280"
}
```

The page accepts success only with a safe ID and an absolute `http`, `https`, `blob`, or `content` media URI. Native creates the URI through the app FileProvider after confirming the file exists and is non-empty. The native record is tied to the current session and capture hash; the page’s `videoId` alone cannot authorize a foreign file.

## Render request/response

The page builds the payload from its four native capture records, not from arbitrary URLs:

```json
{
  "version": 1,
  "action": "render.prepare",
  "payload": {
    "requestId": "lot17-render-...",
    "format": "COMMERCE-T3",
    "sector": "commerce",
    "specialty": null,
    "scenes": [
      {"scene": 1, "videoId": "capture-..."},
      {"scene": 2, "videoId": "capture-..."},
      {"scene": 3, "videoId": "capture-..."},
      {"scene": 4, "videoId": "capture-..."}
    ],
    "language": "fr"
  }
}
```

Native verifies all four records are present, ordered, and match `actualCaptureVideoIds()` from the current `SessionLifecycleManager`. It rejects an incomplete or foreign scene list before render. Progress is clamped to 0–99 and cannot move backward. A ready response contains a verified private URI, stable output `videoId`, duration, and aspect ratio:

```json
{
  "requestId": "...",
  "renderStatus": "ready",
  "videoId": "<current private result identity>",
  "videoUri": "content://...",
  "duration": 30.0,
  "aspectRatio": "720:1280"
}
```

The page requires an absolute media URI for `ready`, rejects progress `>=100` while still `rendering`, rejects backward progress, and rejects a terminal transition after a terminal state. A duplicate ready with the same request/video identity is accepted as an idempotent replay.

## Save/share action protocol

Page requests contain a rendered `videoId`. Native verifies that the ID equals the current `lastRenderedMp4` identity before opening any chooser or save path. `pending` informs the page that the local operation is in flight. `success` means the local hand-off/copy was verified according to the action:

- save: MediaStore/document write was read back or size-verified;
- share: Android returned a selected chooser component.

Neither status means that a remote application delivered the file to a person. Failures release the local test reservation, and the page text explicitly says no delivery is claimed.

## Payment protocol

The page sends `payment.request` for `express` or `pro`. Native validates the request and uses `LocalTestEntitlementStore`; it returns a terminal status and updates the page’s local entitlement display. The payload includes `country` and `language` for UI context, not a payment instrument or server request. The current implementation is marked `testOnly=true` and has no card processor, server receipt, or production subscription proof.

## Correlation and terminal replay

Both layers maintain bounded terminal caches (native and bridge). For a duplicate request ID:

- an active identical request is ignored rather than opening a second operation;
- an active conflicting request is rejected;
- a known terminal request is replayed only through the same callback and, where relevant, matching scene/action/video identity;
- a stale/unknown callback is rejected by the page or ignored by native.

The bridge’s public surface is:

```text
window.vitrineParcours = {
  requestCapture, requestCaptureRetry, requestRender, requestRenderRetry,
  invalidateCapture, receiveCapture, receiveRender, receiveAction,
  receivePayment, getState
}

window.VitrineNativeCallback = {
  restoreResponses, restoreSessionUi, markNativeRestoreComplete,
  applySystemInsets, onGuideAudioState, onEntitlementChanged,
  onOutputResult, showCaptureUnavailable, showFinalResult,
  goToSceneGuide, setBeautyCaptureComplete, resetSessionToBlank,
  handleAndroidBack
}
```

## Protocol limits and evidence

- The current bridge implements correlation and URI/state validation; this is current source proof.
- A browser harness can observe custom events and exercise page-side state, but that is not CameraX/Media3 evidence.
- A native unit/instrumentation test can exercise dispatcher transitions, but it is not a real delivery receipt.
- No fresh Android/WebView protocol run was executed in this audit; the next acceptance run must record request/response logs and final private/public artifacts without exposing merchant data.
