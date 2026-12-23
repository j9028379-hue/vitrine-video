# VITRINE VIDÉO V1.7 Wiring Map

## Purpose

This folder is a mapping-only handoff. It does not authorize implementation. The documentation branch is based on product HEAD `e28933a8bc66c92781b760546ae4f2fa6f5d2a1b`; all new paths are restricted to `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/`.

## Recommended reading order

1. `00_MASTER_WIRING_MAP.json` — scope, invariants and counts.
2. `01_SCREEN_ROUTE_CATALOG.json` — 29 screens and 156 selectors.
3. `02_NAVIGATION_DIRECTED_GRAPH.json` — declared exits and forbidden transitions.
4. `03_CONTROL_EVENT_BRIDGE_MATRIX.json` — event families and native boundary.
5. `15_CONTRADICTIONS_OPEN_DECISIONS.json` — unresolved decisions and contradictions.
6. `16_SOURCE_EVIDENCE_INDEX.json` — GitHub blob SHAs and evidence levels.
7. `14_GITHUB_ACTIONS_PIPELINE_MAP.json` — CI workflow boundaries.

## Evidence legend

- `VERIFIED_SOURCE`: artifact exists at the current HEAD.
- `VERIFIED_STATIC`: symbol, route, manifest, or association verified by static inspection.
- `FOUNDER_APPROVED_SPEC`: requirement from the mandate or approved addendum.
- `VERIFIED_ANDROID_RUNTIME`: on-device proof; none is claimed here.
- `OPEN`: link or decision not proven.
- `BLOCKED`: an actual access prerequisite is unavailable.

A route exit is not proof of its trigger. An asset existing is not proof it plays. A test file existing is not an executed test.

## Local validation

From repository root run:

```bash
python3 docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/tools/validate_wiring_map.py
```

No product build, APK, product test, or device test is run during this mission. The script is provided for offline documentation validation.

## Decisions before implementation

- Separate free-credit exhaustion from paid Pass expiration and wire the approved bilingual renewal voices.
- Remove network checks for local Save/Share and settle debit/idempotency semantics.
- Enforce the « Parle fort » step before every CameraX launch on the native boundary.
- Resolve the generic BEAUTE-T4-ADAPTE ID absent from the live supported set and system-back routes.
- Add explicit timeout-minutes to CI jobs that currently omit it.

Implementation authorization is not granted by this mandate. Work begins only after founder review and explicit approval.
