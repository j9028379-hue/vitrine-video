# 11 — Risks, recovery plan, and delivery qualifications

## Decision

The current checkout is suitable for a **source-and-contract recovery dossier**. It is not yet qualified by this audit as a completed Android release or production delivery. The plan below preserves current contracts and closes evidence gaps in order; it does not propose changing business rules or weakening validators.

## Risk register

| ID | Risk / gap | Current evidence | Severity | Recovery / acceptance gate |
|---|---|---|---|---|
| R1 | No fresh end-to-end V17 Android journey at this audit checkpoint | current V17 entry/bridge/native dispatcher inspected; historical phase-one runs separately labeled | High | Build the candidate from the audited checkout, install on a declared emulator/device, drive language → sector/template → form → four guides/captures → review → render → result; retain logs/screens and request IDs. |
| R2 | Real CameraX capture is unproven here | source has CameraX recorder, probe, SHA-256, real-source tag, validator | High | On a declared device, produce four captures for at least one package; record permission, lens, dimensions/rotation, duration, audio presence, hashes, session ID, and merchant accept/retake sequence. |
| R3 | Full Media3/OpenGL export is unproven here | source pipeline, engine gates, and post-verifier inspected | High | Execute at least one full native render from the four real captures; retain `Film.mp4`, `resultat.json`, `controle.json`, telemetry where applicable, and verify playback/dimensions/duration/audio independently. |
| R4 | All 11 packages have not been device-render qualified | static ZIP inventory and package-specific tests exist | High | Run a package matrix with real or declared fixture inputs, then separate fixture render from real CameraX render. Do not use one successful package as proof for the remaining ten. |
| R5 | Visual fidelity across heterogeneous contracts is not proven by parser coverage | four parser families and effect inventories are current source | Medium/High | Human review of representative output for each parser/effect family against its source contract; record frame/timecode observations and package/version. |
| R6 | Audio waveform/ducking/guide playback is not newly observed | audio profiles, hashes, PCM/mix telemetry gates, guide player source | High | On device, listen to guide audio and rendered output; for exports record sample rate/channels/track presence, measured loudness/peaks/ducking, and a human intelligibility review. |
| R7 | WebView asset/range behavior is source-tested but not newly verified on Android | local host/range implementation and targeted guide workaround | Medium/High | Exercise V17 HTML, MP3, MP4/WebM, fonts, FileProvider URIs, and range/full-response paths in the target WebView; collect console/resource/HTTP diagnostics. |
| R8 | Session interruption/restart behavior is not newly exercised | checkpoint/closed-ID/hash guards and app tests exist | High | Interrupt during form, guide, recording, review, rendering, and result; restart each time; confirm no active recording auto-resumes, no foreign capture is accepted, failed work is retained, and verified result remains private. |
| R9 | Save/share is only locally coded and chooser hand-off is not delivery | explicit MediaStore/document copy, FileProvider chooser, local test ledger | Medium | Test both save routes and chooser cancellation/selection on device; verify bytes/readback and idempotent credits. Report selected target only as hand-off; require separate external delivery evidence for any delivery claim. |
| R10 | Payment is explicitly test-only | `LocalTestEntitlementStore`, candidate flag, `payment.request` | Critical for release | Keep production qualification blocked until a real payment provider, server receipt, entitlement sync, refund, and failure policy are independently implemented and validated. Do not call local pass activation payment. |
| R11 | Production/server operation is outside this Android source path | historical Worker/local reports; no current production run in audit | Critical for delivery | Separate release candidate approval from Worker deployment; validate secrets, D1/R2/queue, auth, rate limits, observability, and rollback in a controlled environment. No production claim from local tests. |
| R12 | APK identity/size/signature is not newly produced in this audit | current Gradle/candidate source and historical reports | High | Run the exact candidate/release build from the audited HEAD, record variant, application ID, ABI set, size, SHA-256, signing identity, and installed package identity. |
| R13 | Historical documents can be quoted as current accidentally | older docs explicitly phase-labeled; current source changed after `62e90fb` | Medium | Any report must include commit/run IDs and one of the dossier provenance labels; current source and current hash inventory are the default authority. |
| R14 | ZIP manifest/provenance can drift after source changes | final inventory recomputes archive/member hashes | Medium | Before release, rerun inventory and manifest generation on the exact release commit; compare package hash set and archive count to the approved baseline. |

## Recovery sequence

### Gate A — static reproducibility

- Validate all dossier JSON with `python3 -m json.tool`.
- Validate `INVENTORY_MANIFEST.json` against the 13 dossier files.
- Recompute the 11 archive hashes and package member/manifest comparisons.
- Confirm current Git diff contains only `docs/LOT17_ENGINEERING_RECOVERY/`.

**Pass meaning:** the audit record is internally consistent. It is not a release pass.

### Gate B — build identity

- Build the declared candidate variant from the audited checkout.
- Record Gradle version/JDK/SDK, application ID, APK hash/size, ABI and signing facts.
- Install the exact APK under test; retain build logs.

**Pass meaning:** an identifiable candidate exists. It does not prove capture or render.

### Gate C — native capture

- Use a clean app data slot and a declared physical/emulated device.
- Test permission denial, permission grant, storage guard, one complete four-scene path, retake, and cancellation.
- Preserve only non-sensitive metadata/hashes in the evidence bundle.

**Pass meaning:** the capture boundary worked for the tested device/package/session.

### Gate D — native render and audio

- Feed the accepted real captures through the selected package.
- Retain engine JSON artifacts and final MP4 hash.
- Verify MediaExtractor tracks, dimensions, duration, AAC format, visual output, speech intelligibility, and music rotation commit/release behavior.
- Repeat for representative parser/effect/audio profiles, then expand to all packages.

**Pass meaning:** only the named package/device/profile is qualified.

### Gate E — recovery and output actions

- Kill/restart at each checkpoint boundary.
- Verify result restore, session cleanup, old-session rejection, private URI access, save readback, chooser cancellation, and idempotent credit ledger.

**Pass meaning:** the tested recovery/output state machine is evidenced. Share selection is still not delivery.

### Gate F — production qualification

- Only after the above gates, separately validate backend deployment, real payment, entitlement synchronization, storage, auth, monitoring, and user delivery.
- Record deployment IDs, environment, version, rollback plan, and privacy/retention behavior.

**Pass meaning:** a production release claim may be made for the declared environment. Nothing in this audit reaches Gate F.

## Delivery vocabulary

Use these exact distinctions in future reports:

- **“Implemented”** — current source contains the code path.
- **“Contract-checked”** — a test/validator was run and its scope is named.
- **“Android-tested”** — a declared APK/device/emulator run produced the named evidence.
- **“Render-verified”** — the named MP4 passed post-render technical checks and was reviewed as stated.
- **“Saved locally”** — Android confirmed the named local destination copy/readback.
- **“Handed to share target”** — chooser selection was reported; remote delivery is unknown.
- **“Paid/entitled”** — only after real provider/server evidence; local test pass is not payment.
- **“Production-delivered”** — only after deployment and end-user delivery evidence.

## Current qualification statement

As of the audited checkout and this dossier:

> **The current source, package contracts, archive hashes, forms/guides, bridge protocol, CameraX/session guards, universal renderer, audio rotation, Media3/OpenGL path, tests, and historical provenance have been audited. No new Gradle build, JVM/device test execution, APK build, instrumentation run, deployment, payment, or production delivery was performed in this audit. Android/device and production qualification remain open.**
