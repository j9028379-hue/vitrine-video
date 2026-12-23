# VITRINE VIDÉO V1.7 Wiring Map — founder review

## Verdict

**WIRING_MAP_WITH_OPEN_DECISIONS** — documentation for founder review only. It does not authorize implementation, builds, server work, or real payments. Wait for explicit approval.

- Branch: `architecture/v17-wiring-map`
- Documentary base: `f4a9988f335b8503a00b9a2a0bc7bdef3a1d8cbb`
- Product reference HEAD: `e28933a8bc66c92781b760546ae4f2fa6f5d2a1b`
- Writes are restricted to `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/`.

## Reading order

1. `00_MASTER_WIRING_MAP.json` — invariants, counts and verdict.
2. `26_SCREEN_FEATURE_WIRING_MATRIX.json` — each screen, control, event/payload, state, handler, bridge, native action, destination, resources, errors, tests and evidence.
3. `01_SCREEN_ROUTE_CATALOG.json` — 29 screens.
4. `03_CONTROL_EVENT_BRIDGE_MATRIX.json` — 156 individual controls.
5. `02_NAVIGATION_DIRECTED_GRAPH.json` — 71 declared exits, 38 Back routes, 11 native transitions, 8 forbidden rules. The 71 forward exits remain catalogue declarations; no individual source trigger is proven.
6. `10_OUTPUT_CREDITS_PASS_SHARE_SAVE.json` — as-built behaviour and the target Save/Share contract for both phases.
7. `15_CONTRADICTIONS_OPEN_DECISIONS.json` — resolved policies, technical gaps and remaining founder choices.
8. `16_SOURCE_EVIDENCE_INDEX.json` — EV001-EV067 and Git blob SHAs.
9. `MAPPING_COMPLETION_REPORT.json` — counts and limitations.

## Nine Mermaid diagrams

- `17_SYSTEM_CONTEXT_AND_PHASE_BOUNDARIES.mmd`
- `18_COMPLETE_USER_JOURNEY.mmd`
- `19_SCREEN_TO_FEATURE_WIRING.mmd`
- `20_SAVE_SHARE_TWO_PHASE_SEQUENCE.mmd`
- `21_CAMERA_CAPTURE_SEQUENCE.mmd`
- `22_RENDER_MONTAGE_MUSIC_PIPELINE.mmd`
- `23_CREDITS_PASS_AND_EXPIRATION_STATES.mmd`
- `24_ERROR_AND_RECOVERY_GRAPH.mmd`
- `25_GITHUB_ACTIONS_BOUNDED_PIPELINE.mmd`

## Founder-confirmed rules

**Phase 1 — local TEST_ONLY APK:** no server/API/cloud authentication/real payment, and no Internet gate for Save/Share. Save writes the MP4 locally; Share hands the MP4 to Android Sharesheet. Reserve first, then debit after verified file write (Save) or selected OS handoff (Share); rollback on cancellation/failure. Idempotency is by `videoId`. No MP4 upload.

**Phase 2 — future server:** Internet is required to request authorization at click time. The server checks account/device/credits/Pass and chooses the next state. Android then performs local Save/Share. No implicit MP4 upload. A separate server/API mission follows APK validation.

## Evidence counts

- 29 screens; 156 controls: 141 statically bound, 15 legacy selectors absent from active DOMs and classified `LEGACY_REMOVE_PENDING`.
- 71 forward catalogue exits: **0/71 individually source-proven triggers**.
- 38 UI/system Back routes documented; 11 native lifecycle routes described; 8 forbidden rules.
- 20 checkpoint targets, 19 live IDs: generic `BEAUTE-T4-ADAPTE` is the parent package for three specialized runtime aliases, not a selectable generic ID.
- 431 assets, 194 unique literal static references, 237 files still lacking per-file mapping; do not call them orphaned.
- 144 audio assets (142 MP3 +2 WAV), 48 voice-over, 96 guide audio; 98 video files (49 pairs), 136 guide combinations.
- 65 error conditions; 58 FR/EN copy messages remain to be confirmed.
- 8 workflows/17 jobs; 5 jobs lack timeouts; no concurrency/cancel-in-progress found.

## Remaining founder choices

1. Android Back from the result: exit the app or return to sector selection?
2. Pass Boutique: approve quota/duration/conditions or keep it out of scope?

The generic Beauty T4 ID is resolved from source evidence. OD-020 is merged into OD-007.

## Limitations

No APK/AAB build, product test, Android test, emulator, browser simulation, audio listening, CI workflow, server, or payment was executed. The official ZIP was not independently re-hashed. The Python validator is included but its CLI was not run in a local checkout.

**The map is ready for founder review, not implementation.**
