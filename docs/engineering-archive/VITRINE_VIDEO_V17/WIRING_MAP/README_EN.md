# VITRINE VIDÉO V1.7 Wiring Map — documentary closure

## Verdict

**MAPPING_COMPLETE_WITH_OPEN_DECISIONS** — consolidated functional and technical mapping for founder review. This dossier authorizes no application changes, builds, server/API work, or real payments.

- Repository: `j9028379-hue/vitrine-video`
- Pinned product branch: `arena/dd66abee-vitrine-video`
- Product HEAD: `e28933a8bc66c92781b760546ae4f2fa6f5d2a1b`
- Documentation branch: `architecture/v17-wiring-map`
- Write scope: `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/`

## Recommended reading order

1. `00_MASTER_WIRING_MAP.json` — rules and counts.
2. `26_SCREEN_FEATURE_WIRING_MATRIX.json` — screen/control/event/state/handler/bridge/native/error/test matrix.
3. `FORWARD_TRANSITION_PROOF_MATRIX.json` — individual adjudication of all 71 catalogue exits.
4. `01_SCREEN_ROUTE_CATALOG.json` — 29 catalogue screens and two additional runtime states.
5. `03_CONTROL_EVENT_BRIDGE_MATRIX.json` — 156 control records, including 15 inactive historical selectors.
6. `08_ASSET_AUDIO_VIDEO_VOICE_INVENTORY.json` and `ASSET_ASSOCIATION_CLOSURE.json` — all 431 resources and their disposition.
7. `10_OUTPUT_CREDITS_PASS_SHARE_SAVE.json` — commercial contract and Save/Share gaps.
8. `12_ERROR_RECOVERY_MATRIX.json` — 65 errors, technical diagnostics, recovery behavior and FR/EN copy awaiting approval.
9. `15_CONTRADICTIONS_OPEN_DECISIONS.json` — founder decisions and technical blockers.
10. `RUNTIME_AND_DEVICE_VALIDATION_PLAN.json` — validation plan for a separately authorized mission.
11. `MAPPING_COMPLETION_REPORT.json` — verdict and G0–G9 gates.

## Consolidated findings

- **29 screens**, **156 controls**: 141 active controls are source-bound; 15 historical selectors are absent from active DOM and retained as `LEGACY_REMOVE_PENDING`.
- **71 catalogue exits**: 52 source triggers found, 43 exact destinations, 27 destination/alias discrepancies, and one boot alias without an interactive action. This is static evidence, not phone execution.
- **431 assets**: 396 associated by source/convention; 35 historical or alternate resources retained without a proven active V17 consumer. Nothing was deleted.
- Eleven dynamic patterns expanded into 60 references / 54 unique paths with no missing target path.
- 144 archived audio files (142 MP3 + 2 WAV); all 134 current app MP3 files match the archive by SHA-256. The ten extra archive files are eight historical V10 voice assets and two paid-expiry WAVs.
- 136 scene guide combinations (17 configurations × 4 scenes × 2 languages) are resolved in the mapping; 49 MP4/WebM pairs and 49 posters.
- Archive: 655 files, 654 SHA256SUMS entries. The checksum file excludes itself; all 509 extracted members match the manifest. The outer ZIP container was not independently re-hashed.
- 65 error codes: 49 technical French diagnostics found and 16 not found in inspected sources. These are not UX approvals; all 65 merchant-facing FR/EN messages still require approval.
- 8 workflows / 17 jobs; five missing timeouts and no concurrency/cancel-in-progress rule found.

## Two founder decisions remain

1. **OD-007 — Android Back from Result:** exit the app (`EXIT_APP`) or return to sector selection (`RETURN_TO_SECTOR`)?
2. **OD-014 — Pass Boutique:** approve quota, duration and conditions, or keep Boutique out of scope?

## Technical blockers before commercialization

The normal Web journey shows Parle fort, but the native host does not yet block a CameraX opening that bypasses its confirmation. Local Save/Share is still gated by network availability, and entitlement debit occurs too early relative to the actual output result. Paid expiry still lacks its own distinct screen/voice route. Error UX, entitlement rollback, process-death restoration, small-screen/keyboard layouts and audio journeys still require real-device validation.

## Closure limitations

No application source or asset was modified. No APK/AAB build, JVM test, instrumentation test, CI workflow, emulator, phone, audio playback, or final render was executed. The Python validator was updated but its CLI was not run in a local checkout. This dossier closes the documentation map; it does not certify a Play-Store-ready product.

**Next authorized step:** close OD-007 and OD-014, then open a separate integration mission and validate each gate on a physical Android device.
