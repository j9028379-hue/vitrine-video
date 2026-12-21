# 00 — Audit scope and method

## Mandate

This was a read-only engineering recovery pass over the current branch. The requested outcome is an evidence-backed dossier, not a refactor or release approval. The pass did not edit Kotlin, JavaScript, HTML/CSS, Gradle, manifests, ZIPs, audio vaults, or existing historical documents.

The only intended additions are the 13 files in this directory plus the generated `INVENTORY_MANIFEST.json`. The working tree was clean before dossier generation at HEAD `6da325f5d49266e44273851ac4e605f7f96f1f2d2d`.

## Snapshot identity

| Field | Value |
|---|---|
| Branch | `arena/dd66abee-vitrine-video` |
| Base / merge-base with `main` | `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f` |
| Audited HEAD | `6da325f5d49266e44273851ac4e605f7f96f1f2d2d` |
| Audit date | `2026-11-25` |
| Current source of truth | checkout at the audited HEAD |
| Package source | `vitrine-video-app/src/main/assets/packages/` |
| Music source | `vitrine-video-app/src/main/assets/music/` and package members |
| Lot 17 source | `vitrine-video-app/src/main/assets/mockup/v17/` |

Git commit author dates in the repository include dates later than the audit date. They are recorded as repository metadata only; the audit date above is the date requested for this recovery record.

## Inspection method

1. Confirmed branch, HEAD, merge-base, status, and relevant Git history.
2. Enumerated all ZIPs with bounded per-archive Python extraction rather than relying on a truncated broad command.
3. Recomputed archive and member SHA-256 values, byte counts, manifest coverage, catalogue identity, and declared source links.
4. Parsed each package's current contract, scene timeline, form, capture guide, audio documents, font declarations, effects/layers, and private/bundled library references.
5. Traced the current Kotlin boundaries from WebView and CameraX through session validation, package loading, form/job assembly, universal interpretation, Media3/OpenGL/audio, post-render verification, private retention, and explicit save/share.
6. Read current V17 bridge and native host handling, including request correlation, terminal replay, URI validation, restoration, and the payment simulation boundary.
7. Reconciled historical Lot 17 documents and the older technical audit against current source and Git commit identity.
8. Enumerated JVM, app, and Android instrumentation test classes and inspected targeted contracts. No new Gradle or device execution was claimed.

The exact machine-readable result is `02_PACKAGE_INVENTORY.json`. Its evidence level is deliberately `SOURCE_INSPECTION_AND_HASH_RECOMPUTATION_ONLY`.

## Evidence levels used in the dossier

| Level | Meaning | Example |
|---|---|---|
| `SOURCE` | A current source or asset declares/implements it. | `MainActivity` dispatches `render.prepare`. |
| `HASHED_SOURCE` | The current file/member hash was recomputed. | An embedded ZIP member matches its manifest SHA-256. |
| `CONTRACT_PRESENT` | A validator or test contract exists in the checkout. | `TemplatePackageLoaderTest` rejects ZIP Slip. |
| `HISTORICAL_EVIDENCE` | An older report or recorded run says it happened. | A prior CI run is cited with its commit/run ID. |
| `RUNTIME_UNPROVEN` | The current code path exists but this pass has no fresh device/run proof. | A real CameraX capture or Media3 export. |
| `PRODUCTION_UNPROVEN` | Nothing in this checkout proves deployment, payment, or end-user delivery. | Cloudflare production or WhatsApp receipt. |

## Explicit limitations

- No new JDK/Gradle build or test task was run.
- No Android emulator or physical phone was used in this pass.
- No WebView system behavior, `content://` playback, CameraX sensor, microphone, Media3 Transformer export, OpenGL frame output, or post-render MP4 was newly observed.
- No Cloudflare Worker, D1, R2, queue, payment provider, or WhatsApp target was contacted.
- A synthetic or fixture-based test is not reclassified as a real merchant capture.
- A package manifest, JSON contract, or declared source hash is not reclassified as visual or audio parity proof.
- Historical documents may contain correct facts about their own commit while being stale for current HEAD; `10_HISTORICAL_RECONCILIATION.md` identifies those cases.

## Reproduction checks for the dossier

From the repository root:

```bash
python3 -m json.tool docs/LOT17_ENGINEERING_RECOVERY/02_PACKAGE_INVENTORY.json
python3 -m json.tool docs/LOT17_ENGINEERING_RECOVERY/INVENTORY_MANIFEST.json
find docs/LOT17_ENGINEERING_RECOVERY -maxdepth 1 -type f -print | sort
```

The manifest is generated only after all 13 requested files exist. Its recorded hashes are hashes of the final dossier files at generation time.
