# 10 — Historical reconciliation

## Reading rule

Every document and run discussed here is labeled **`HISTORICAL_REFERENCE`** unless the current checkout independently verifies the same claim. The current HEAD, `6da325f5d49266e44273851ac4e605f7f96f1f2d2d`, takes precedence over an older report, archive, screenshot, workflow result, or commit.

This is especially important because several historical documents use the same branch name and an audit date close to the current date while describing an earlier commit. A same-day document is not automatically current-source proof.

## Commit sequence relevant to Lot 17

| Commit | Historical meaning | Current treatment |
|---|---|---|
| `2178ca9` | initial/original Lot 17 WebView source execution record | lineage only; current asset tree/bridge wins |
| `8e4542a` | official Lot 17 Android runtime integration | lineage; current WebView host and current bridge must be checked |
| `193b32d` | Candidate asset boundary | current Gradle/source boundary independently inspected and retained |
| `488fcfe` | host protocol and native lifecycle integration | current bridge/MainActivity independently inspected; later than historical audit |
| `a07277f` | capture response JSON correction | current response builder independently inspected |
| `6da325f` | current audited HEAD / Candidate APK publication commit | source identity only; this recovery pass did not rerun its CI/build claims |
| `62e90fb` | commit named by `TECHNICAL_AUDIT_REPORT.md` as its audited commit | historical report, not current HEAD |

`git diff 62e90fb..HEAD` includes the later host protocol/native lifecycle work, asset-boundary changes, test/CI/reporting changes, and media additions/removals. Therefore the older audit must not be quoted as a complete description of current behavior.

## Historical documents and reconciliation

### `docs/engineering/TECHNICAL_AUDIT_REPORT.md`

**Label: `HISTORICAL_REFERENCE` — audited commit `62e90fb`.**

What remains useful:

- its evidence taxonomy distinguishing source code, contract tests, Android render/capture, and production;
- its warning that packages, renderers, Worker code, and tests do not by themselves prove production delivery;
- its earlier package/JSON heterogeneity map;
- its explicit limits around CameraX, Media3/OpenGL, WebView, and Cloudflare deployment.

What current source supersedes or updates:

- its V17 conclusion described an earlier phase-one/partial route; current `AssetWebViewClient.ENTRY_URL`, current V17 tree, and `android-v17-bridge.js` expose the current official route plus correlated capture/render/save/share/payment operations;
- its old counts and asset boundary must be recomputed from the current checkout;
- its claims about a particular test/build/device run retain only the historical commit/run identity;
- current package inventory, form/guide resolution, archive hashes, and audio/private-library labels are in `02_PACKAGE_INVENTORY.json`.

The report’s cautious negative conclusion is compatible with this dossier, but it is not used as proof of current implementation details without current-source verification.

### `docs/engineering/LOT17_ANDROID_INTEGRATION.md`

**Label: `HISTORICAL_REFERENCE` — earlier integration record.**

What remains useful:

- source archive provenance and the rationale for serving V17 under an isolated asset host;
- the distinction between the official V17 page tree and legacy V10/preview material;
- earlier descriptions of private result storage, explicit save/share, and local test entitlement behavior.

Current reconciliation:

- current source confirms the V17 entry and isolated host, but the exact current bridge URL is `android-v17-bridge.js?v=2` and the protocol is broader than the earlier phase-one text;
- current MainActivity has correlated request IDs, native terminal replay, current-session capture IDs, render progress, private result URI, and action callbacks;
- any historical APK size/hash/candidate delivery claim remains historical and was not regenerated in this audit;
- current Gradle asset sync and file boundary are the authority for what an APK build would stage.

### `docs/engineering/V17_LOT17_ORIGINAL_EXECUTION.md`

**Label: `HISTORICAL_REFERENCE` — original-source phase-one execution record.**

What remains useful:

- the six top-level source document identities and their original relative dependencies;
- the earlier requirement to keep the bridge separate from the source pages;
- the explicit stop-before-scenes acceptance rule at that historical phase.

Current reconciliation:

- the current V17 asset tree now contains the later guide, scene, result, pass, and action routes described by current source;
- current `android-v17-bridge.js` includes the full native operation boundary and no longer represents only the earlier six-screen stop point;
- the older six-screenshot/run results are not evidence of a current full Android journey and are not reclassified as one;
- source hashes in that document are historical unless recomputed against current files. The current package/archive hashes in this dossier were recomputed separately.

### `docs/engineering/V17_PHASE1_INTEGRATION_RECORD.md`

**Label: `HISTORICAL_REFERENCE` — phase-one adapter record.**

It describes an earlier V10-adapter/phase-one mapping and an intentional stop before questions, scenes, CameraX, rendering, and result. It is useful for lineage and for explaining why older `s-*` screen labels occur in test names. It is not a description of the current V17 entry route. The current host uses the V17 tree and current correlated protocol inspected in `08_V17_HOST_PROTOCOL.md`.

### `docs/engineering/V17_PHASE1_ANDROID_EVIDENCE.md`

**Label: `HISTORICAL_REFERENCE` — explicitly requalified historical Android evidence.**

The document itself already warns that its old run was V10/adaptor evidence and not proof of the original top-level V17 sources. That warning is preserved. The captured emulator metadata, APK hash, workflow run, six PNGs, and private transfer are historical artifacts; they are not a fresh result of this audit and do not prove current CameraX, full render, save/share, or production delivery.

## Claim reconciliation matrix

| Claim family | Historical reference may show | Current-source evidence shows | Current execution status in this audit |
|---|---|---|---|
| V17 six-screen phase-one run | a prior candidate/emulator path and screenshots | current V17 source/host path exists | not rerun |
| Full V17 native protocol | earlier partial adapter/events | current bridge + MainActivity implement correlated camera/render/action/payment requests | source inspected; not device-run |
| Candidate APK | older build/hash/size | Gradle/candidate configuration and asset boundary remain in source | no new APK build |
| CameraX capture | code or older instrumentation/fixture record | current CameraX recorder, hash/probe, real-source tag and validator exist | no fresh CameraX capture |
| Media3/OpenGL render | historical output/test records | current engine pipeline and post-verifier exist | no fresh render |
| Audio playback/mix | older playback or test record | current guide player, profiles, PCM/mix/telemetry code exists | no fresh listening/output measurement |
| ZIP package integrity | prior report/list | current 11 archive/member hashes and manifest comparisons | recomputed in inventory, not package execution |
| Worker/payment/WhatsApp | historical local/server notes | current local test entitlement and chooser paths explicitly stop short of production | no production validation |

## Historical source and branch cautions

- The current audit date is 2026-11-25, while the repository’s later commit metadata includes 2026-12-21 commits. Those dates are Git metadata; they do not change the audited checkout identity or authorize claims about work not run here.
- A historical source archive hash is not a current file hash unless the current file is recomputed and matches.
- A CI workflow file in the current repository proves that a workflow is described, not that its latest run passed.
- A private Drive/Google Drive instruction or report is provenance data, not an instruction to execute a network operation in this audit.

## Bottom line

Historical records establish how the project arrived at the current architecture and identify earlier validation artifacts. Current source inspection and current hash recomputation establish the present static state. They must remain separate from fresh Android/device, APK, production, payment, or delivery evidence.
