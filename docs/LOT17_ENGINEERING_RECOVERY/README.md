# Lot 17 engineering recovery dossier

**Audit date:** 2026-11-25

**Branch:** `arena/dd66abee-vitrine-video`

**Audited checkout:** `7f8710aaacc785c276b3d6709f16c94b1acdb647`

**Branch base:** `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f`

**Scope:** read-only engineering audit; the application, engine, packages, assets, interfaces, and business rules were not changed.

## Purpose

This dossier is the current-source recovery record for Lot 17. It separates facts that can be established from the checkout from claims that would require an Android device, a completed build, a real CameraX capture, an executed render, a deployed service, or a user delivery result.

The current checkout is authoritative for current behavior. Documents under `docs/engineering/` and `google_drive/` are retained as provenance and are explicitly qualified where they describe an earlier commit or an earlier phase-one scope.

## Evidence vocabulary

- **Current checkout fact:** read from the current source tree or recomputed from a current file.
- **Declared contract:** present in a package JSON, manifest, catalogue, or source metadata; it is not automatically proof that the value has been executed.
- **Hash-recomputed:** SHA-256 was recomputed against the current checkout or ZIP member.
- **Contract/test evidence:** a test or validator exists and was inspected. This dossier does not claim a new Gradle or device run unless it says so explicitly.
- **Runtime/device evidence:** an Android/WebView/CameraX/Media3 execution produced the stated artifact.
- **Production evidence:** deployment, credentials, real payment, service operation, or end-user delivery. No such evidence is inferred from local code.

### Explicit levels used by the current-head reconciliation

The six current-head deliverables (`22`–`27`) tag their claims with these exact levels:

- `CURRENT_SOURCE_PROOF` — the named code, asset, registry, or recomputed current file is present in this checkout.
- `CONTRACT_ONLY` — a manifest, package contract, bridge, validator, or test declares the behavior; execution is not implied.
- `ANDROID_DEVICE_UNPROVEN` — WebView, CameraX, rendering, storage, chooser, or native callback execution was not performed on an Android device/emulator in this pass.
- `PRODUCTION_UNPROVEN` — no real payment, server entitlement, deployment, or end-user delivery is proved.

A claim may carry more than one level. In particular, `CURRENT_SOURCE_PROOF` or `CONTRACT_ONLY` never upgrades an Android or production claim.

## Deliverables

The 13 audit files requested for the dossier are:

1. `README.md` — entry point, scope, and evidence rules.
2. `00_AUDIT_SCOPE.md` — method, boundaries, and validation limits.
3. `01_CURRENT_STATE.md` — current architecture and executive findings.
4. `02_PACKAGE_INVENTORY.json` — bounded exact inventory of all 11 shipped ZIPs, their members, hashes, contracts, forms, guides, audio, effects/layers, and declared provenance.
5. `03_PACKAGE_CONTRACT_MATRIX.md` — human-readable package and scene matrix.
6. `04_FORMS_AND_CAPTURE_GUIDES.md` — form mapping, guide schemas, duration rules, and capture gates.
7. `05_AUDIO_AND_ASSET_PROVENANCE.md` — music, voices, private vaults, Lot 17 assets, and provenance qualifications.
8. `06_RENDER_ENGINE_TRACE.md` — parser, pre-flight, audio, timeline, effects, export, and post-verification trace.
9. `07_ANDROID_RUNTIME_AND_SESSION_TRACE.md` — WebView host, CameraX, session lifecycle, render, save/share, and recovery boundaries.
10. `08_V17_HOST_PROTOCOL.md` — current correlated V17 bridge protocol and the native request/response state machine.
11. `09_TEST_EVIDENCE_MATRIX.md` — test inventory and what each class of evidence does and does not prove.
12. `10_HISTORICAL_RECONCILIATION.md` — current-source reconciliation against historical reports and commits.
13. `11_RISKS_AND_RECOVERY_PLAN.md` — qualified gaps, recovery order, and acceptance gates.

`INVENTORY_MANIFEST.json` records hashes for the 13-file core dossier and the six current-head reconciliation deliverables; it excludes itself to avoid a self-referential hash.

## Current-head reconciliation addendum

The current-checkout deliverables are:

- `22_LINE_BY_LINE_CONNECTION_MATRIX.md` — every V10 registry line and its Android/V17 connection;
- `23_V10_V17_ROUTE_MATRIX.md` — route equivalences and non-bijective V17 aliases;
- `24_ID_ZIP_PACKAGE_MATRIX.md` — 19 application IDs resolved to 11 physical ZIPs;
- `25_COMMERCIAL_ENTITLEMENT_MATRIX.md` — local credits/Pass/payment simulation boundary;
- `26_ACCEPTANCE_CATEGORIES_PLAN.md` — A/B/C/D acceptance gates;
- `27_CURRENT_HEAD_RECONCILIATION_REPORT.md` — current HEAD verdict and remaining non-claims.

These six files are deliberately dated to the current checkout and do not retroactively rewrite historical reports or the older machine inventory metadata.

## Read order

Read `01_CURRENT_STATE.md` first for the verdict, then `02_PACKAGE_INVENTORY.json` for exact records. Use `06_RENDER_ENGINE_TRACE.md`, `07_ANDROID_RUNTIME_AND_SESSION_TRACE.md`, and `08_V17_HOST_PROTOCOL.md` to follow a user action through the current code. Use `10_HISTORICAL_RECONCILIATION.md` before quoting any older report.

## Non-claims

No new Gradle build, JVM test task, instrumentation task, emulator run, physical-device run, APK build, Worker deployment, payment, WhatsApp delivery, or production export was executed during this read-only audit. Existing tests and historical evidence are described as source/evidence records, not silently promoted to new execution results.
