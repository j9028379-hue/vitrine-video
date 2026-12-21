# 09 — Test and evidence matrix

## Execution status

This recovery pass **enumerated and inspected tests; it did not execute a Gradle task**. There is therefore no new test result, build result, APK, emulator trace, or device capture to report here.

Current checkout enumeration:

| Source set | Files | `@Test` methods found | What it can establish when executed |
|---|---:|---:|---|
| `vitrine-render-engine/src/test` | 44 | 134 | JVM/Android-compatible contracts for package parsing, forms, timeline, audio math, rotation, capabilities, and error guards |
| `vitrine-render-engine/src/androidTest` | 4 | 5 | device/instrumented engine execution for selected render/package paths |
| `vitrine-video-app/src/test` | 15 | 91 | app-side lifecycle, mapping, entitlement, asset, and flow contracts |
| `vitrine-video-app/src/androidTest` | 6 | 11 | Android Activity/WebView/asset/capture integration tests, if built and run on a compatible device/emulator |

Counts are source enumeration, not pass counts.

## Render-engine JVM contract groups

| Group | Current test classes | Evidence boundary |
|---|---|---|
| Package import/integrity | `TemplatePackageLoaderTest`, `ProductionPackageAuditTest`, `LocalPreviewAndVaultTest` | ZIP traversal, manifest/hash/path rules and package metadata contracts; not APK asset loading or all ZIP exports |
| Universal JSON | `UniversalInterpreterTest`, `LayeredMontageParserTest`, `JsonVisualFidelityTest`, `LayeredTimelineSchedulerTest`, `TimelineAndGeometryTest`, `TextResolverAndWaveTest` | parser selection, canonical plan, geometry, motion, text and layer schedule contracts |
| Forms/jobs | `TemplateFormAndJobTest`, package-specific Commerce/Beauty/Restauration tests | required/optional answers, aliases, scene coverage and job shape; not merchant usability or UI labels |
| Capture contracts | `GuidedCaptureContractTest`, `CaptureDurationContractTest`, `MemoryAndErrorGuardTest` | guide/session/capture validation and guard conditions; not camera optics or sensor encoding |
| Audio/music | `AudioDuckingAndRotationTest`, `SharedMusicCycleTest`, `TrackRotationIsolationTest`, `RotationPolicyEngineTest`, `SilentPcmWavTest`, `LayeredCaptureAudioComposerTest`, `BeautyT1VoiceStemTest`, `FounderAudioRenderPathTest`, `T2AudioAndNonRegressionTest`, `T3SyntheticAudioEvidenceTest`, `T4AudioMixFidelityTest` | rotation state, PCM/mix math, approval/telemetry contracts and synthetic signal fixtures; not phone listening or production music rights |
| Template-specific regression | `BeautyT1ContractTest`, `BeautyT1SharedContractTest`, `BeautyT1CommerceT2AdaptationTest`, `BeautyT2MusicLibraryTest`, `BeautyT2RuntimePackageTest`, `CommerceT1PackageTest`, `CommerceT3GoldenParityTest`, `RestaurationT1PackageTest`, `RestaurationT2PackageTest`, `RestaurationT3ContractFidelityTest`, `RestaurationT5PackageTest`, `T2MusicLibraryTest`, `T2PackageIntegrationTest`, `T4JsonFidelityTest`, `T4PackageIntegrationTest`, `T4GraphicApplicationTest` | current package-specific declarations and selected render plans; “golden/parity/fidelity” names do not by themselves prove a newly observed visual output |
| Capability/server contracts | `CapabilitiesRejectionTest`, `ServerSyncContractTest`, `SourcePlaybackSpeedTest`, `T3AndroidEvaluatorTraceTest` | fail-closed capabilities, sync schema, speed mapping and evaluator trace structure |

The exact file list is in the repository under the source sets named above. The machine inventory is the authoritative ZIP/package record used alongside these tests.

## App JVM contract groups

Current app tests include:

- `AppIntegrationContractTest` and `V10AndroidBindingContractTest` for host/binding assumptions;
- `BeautyCaptureFlowTest`, `CommerceFormatSelectionTest`, `T2AppFlowTest`, and the Restauration T1/T2/T3/T5 app-flow tests for selection/progression mapping;
- `GuideAudioAndAssetTest` for guide media/resource contracts;
- `SessionCheckpointRestoreSafetyTest` for checkpoint retention and safe restore;
- `LatestPrivateVideoStoreTest` for private result indexing/path constraints;
- `LocalTestEntitlementStoreTest` for local-only credits/pass reservation and idempotence;
- `V10UiCheckpointStoreTest` for WebView UI state persistence;
- `T4ResponseContractTest` for response mapping/contract behavior.

These are valuable static/host-side evidence. They do not automatically prove that a real WebView rendered, that a camera produced the expected file, or that a user completed a share.

## Android/instrumentation groups

Render-engine instrumentation files:

- `VitrineEngineInstrumentedTest`;
- `VitrineRestaurationT3InstrumentedTest`;
- `VitrineT1PipelineComparisonInstrumentedTest`;
- `VitrineT4InstrumentedTest`.

App instrumentation files:

- `BeautyScreensInstrumentedTest`;
- `IntegratedAppInstrumentedTest`;
- `ShippedTemplatesInstrumentedTest`;
- `V10CheckpointStartupOrderInstrumentedTest`;
- `V10SpokenAudioPlaybackInstrumentedTest`;
- `V5Lot17Phase1InstrumentedTest`.

Their names indicate intended device coverage, not a result in this audit. The V5/V10-named files are particularly important to label by route/commit when reporting them; they are not interchangeable with current V17 protocol evidence.

## Evidence ladder

| Evidence | Supports | Does not support |
|---|---|---|
| Source file inspected | implementation/declaration exists at current HEAD | execution, output correctness, deployment |
| JVM test source exists | a repeatable contract can be run | that it passed today |
| JVM test pass | contract behavior in that environment | CameraX/WebView/Media3 device behavior |
| Android instrumentation pass | behavior on the tested emulator/device/configuration | all phones, production delivery, rights/payment |
| Real CameraX capture + hash/metadata | one device capture under one package/session | render visual quality or user delivery |
| Verified Media3 MP4 + `controle.json` | one executed render satisfies technical checks | human visual/auditory approval or production operation |
| chooser selected target | local hand-off to an Android app | WhatsApp/server delivery |
| production receipt/log | the specific deployed operation | generalized correctness of all packages |

## Historical test references

Historical reports may quote passing test commands, APK hashes, device names, or render outputs. They are retained for lineage in `10_HISTORICAL_RECONCILIATION.md` and must be labeled `HISTORICAL_REFERENCE` with the commit/run identity. They are not silently reused as current execution results.
