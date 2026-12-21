# 01 — Current state and executive findings

## Verdict

The checkout contains a substantial hybrid Android application: an official Lot 17 WebView surface, a native host bridge, real CameraX recording code, private session/checkpoint handling, verified template ZIPs, a universal JSON interpreter, Media3/OpenGL rendering, audio mixing, and local test entitlements. The correct recovery status is:

> **Current code and contracts are present across the main path; package integrity and contract coverage are strong; fresh end-to-end Android/device and production evidence is not established by this audit.**

This is not a release approval and not a claim that every package has produced a real-phone MP4.

## Current checkout facts

| Area | Current fact | Qualification |
|---|---|---|
| Android modules | `:vitrine-render-engine` and `:vitrine-video-app` | Source fact; no new build run |
| Android boundary | `prepareLot17Assets` stages only the Lot 17 tree, packages, and music; excludes historical V10 assets and selected preview-only files from the generated asset tree | Source fact; APK output not rebuilt in this pass |
| Runtime build types | Release plus debuggable `candidate` with `.founderqa` suffix; `testBuildType = candidate` | Source fact; not a new APK proof |
| Physical template ZIPs | 11 under `vitrine-video-app/src/main/assets/packages/` | Hashes and exact members are in `02_PACKAGE_INVENTORY.json` |
| App template IDs | 19 IDs in `TemplateCatalogue`; multiple Beauty IDs resolve to shared package archives | Source fact; see package matrix |
| Music vaults | 6 private versioned libraries, 24 `.vault` files, 7 library/catalogue JSON files in the app music tree | Source fact; global catalogue separately has 30 songs and 31 versions |
| Global rotation | `global-catalog.json` declares 30 rotation entries and 31 audio versions; SHA-256 `def2158270823ac7d26891a2818c9c90e58c09c674e6b538df80c027a6f9e7fe` | Do not call 31 versions 31 distinct songs |
| V17 entry | `AssetWebViewClient.ENTRY_URL` is the official `/mockup/v17/etapes/index.html?ecran=langue&lang=fr` route | Current source fact |
| V17 protocol | Current bridge supports correlated `camera.open`, `render.prepare`, `share.whatsapp`, `export.save`, and `payment.request` requests | Current source fact; older phase-one reports are stale for this point |
| CameraX | Real `VideoCapture<Recorder>` path with camera/microphone permission checks, storage guard, duration watchdog, MediaExtractor probe, SHA-256, and real-source tagging | Code present; no fresh device capture in this audit |
| Render | `VitrineRenderEngine.renderPackage` performs package/job/pre-flight checks, global music reservation, PCM decode, Media3/OpenGL pipeline, post-render verification, private final placement, and success-only rotation commit | Code present; no fresh device export in this audit |
| Payment | `LocalTestEntitlementStore` plus V17 `payment.request` is a local test simulation | Not a payment integration |
| Save/share | Explicit Android MediaStore/document save and chooser share paths exist, with idempotent local credit reservation and delivery uncertainty messaging | Code present; no end-user delivery proof |

## Architecture in one trace

```text
Official V17 HTML/CSS/JS
  -> android-v17-bridge.js
  -> VitrineAndroid.handleHostRequest(JSON)
  -> MainActivity request dispatcher
  -> SessionLifecycleManager / TemplatePackageRepository
  -> CameraXSceneRecorder + native review
  -> TemplateJobAssembler / RealSessionGuard
  -> VitrineRenderEngine
  -> TemplatePackageLoader / UniversalJsonInterpreter
  -> PreFlightValidator
  -> GlobalMusicCatalog + SharedMusicRotationStore + PCM decoder
  -> Media3RenderPipeline + OpenGL effects/overlays + audio composer
  -> PostRenderVerifier
  -> private Film.mp4 + result callback
  -> explicit save/share action
```

The page is not allowed to call a camera, renderer, gallery, share sheet, or payment provider directly. The bridge emits one host request boundary and accepts only validated native callbacks.

## Current Lot 17 asset boundary

The current V17 checkout contains 431 files and 80,844,961 bytes. The type counts are:

| Type | Count |
|---|---:|
| HTML | 16 |
| CSS | 14 |
| JavaScript | 17 |
| MP3 | 134 |
| MP4 | 49 |
| WebM | 49 (excluded by the generated Android asset sync) |
| JPG | 49 |
| PNG | 28 |
| WebP | 52 |
| SVG | 16 |
| WOFF2 | 4 |
| Markdown/TXT | 3 |

The checkout retains historical V10 assets for provenance, but `vitrine-video-app/build.gradle.kts` excludes `/mockup/v10/**` and other historical/mockup paths from the generated Lot 17 Android asset tree. The current bridge and `AssetWebViewClient` only accept the official V17 host/path boundary.

## Package/alias interpretation

The 11 physical archives are not the same as the 19 selectable IDs. Four Commerce IDs and four Restauration IDs are physical package identities. Beauty T1 has a package ID plus three specialty aliases; Beauty T2 has a package ID plus three aliases; Beauty T4 has three specialty aliases to `BEAUTE-T4-ADAPTE`. Shared physical packages are not silently counted as independent archive copies.

The current repository mapping is source-backed by:

- `TemplateCatalogue.kt` — supported IDs, display names, Beauty families, and no Restauration T4 choice.
- `TemplatePackageRepository.kt` — ZIP path/version mapping, package cache, private music staging, and Beauty T4 library namespace.
- `TemplatePackageLoader.kt` — manifest, catalogue, path, scene, font, audio, and cross-file checks.

## Strongest current guarantees

1. ZIP Slip and unsafe relative paths are rejected by the package loader.
2. Declared manifest member bytes and SHA-256 values are checked on import.
3. Catalogue, partition, package version, template ID, audio, form, guide, schema, font, and approval metadata are cross-checked where the package provides them.
4. Form/job assembly preserves merchant text and rejects missing/unknown responses according to the package contract; it does not invent a product, price, contact, or caption.
5. Real application mode rejects synthetic captures and requires CameraX-origin metadata.
6. Capture validation checks session ownership, unique paths, unique hashes, readable MP4/video streams, durations, permissions, and merchant acceptance.
7. Failed renders preserve the session for retry; verified success closes only temporary capture state and retains the final private MP4.
8. Global music reservation is committed only after a verified render result; failed work releases the reservation.
9. V17 callback handling validates request IDs, state transitions, video IDs, media URIs, monotonic progress, and terminal replay identity.

## What remains unproven

- A newly run full Android/WebView V17 journey on a device.
- Four real CameraX captures for each package or even one fresh capture in this audit.
- A newly run Media3/OpenGL render for every shipped archive and every source-specific effect family.
- Fresh audio listening or signal measurement on a phone for all guide/music/voice combinations.
- A newly built APK and its final size/hash.
- Worker deployment, real payment, WhatsApp delivery, or production user data flow.

These are validation gaps, not invitations to weaken the current contracts. The recovery order in `11_RISKS_AND_RECOVERY_PLAN.md` keeps them separate.
