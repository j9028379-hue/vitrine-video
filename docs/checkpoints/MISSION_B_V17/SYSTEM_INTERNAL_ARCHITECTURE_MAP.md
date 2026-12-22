# Mission B V1.7 — cartographie interne système

> Générée depuis les sources réelles le **2026-12-22**. Commit source observé : `3065845ed1fb6d3c20f55b254861987ee7819418`. État de l’arbre au moment de la génération : `DIRTY`.

## Frontières fondatrices

- **11 packages physiques** et **20 cibles visibles** ; les alias visibles réutilisent un package physique sans créer de ZIP.
- Capture native CameraX uniquement, quatre scènes `S1`, `S2`, `S3`, `S4`; le guide « Parle fort » est présenté avant chaque ouverture caméra.
- Rotation montage : slot natif `1`, recette interne `2..12`; la distinction est calculée par `CreativePlanFingerprint` sémantique, sans dépendre des `shotId`/`sceneId`.
- Rotation musique : 30 `stableTrackId`, 31 versions audio intégrées ; les alternatives d’un même titre ne créent pas de nouveaux slots.
- Aucun backend, authentification distante, PSP ou paiement réel : les crédits/Pass restent TEST_ONLY et locaux.

## Flux runtime

```text
WebView V1.7 → MainActivity/bridge → formulaire cible + quatre captures CameraX
  → TemplateJobAssembler + RenderRotationCoordinator (réservations indépendantes)
  → GlobalMusicCatalog + alternatives matériel/SHA/PCM → Media3RenderPipeline
  → PostRenderVerifier → MP4 privé + crédits/Pass local → résultat HTML final
  → commit SQLite seulement après vérification; échec/retry = release sans avancer.
```

## Tableau des couches

| Couche | Sources | Contrat |
|---|---|---|
| `v17_webview_shell` | `web_shell` | Existing V1.7 routes/IDs/controls retained; native bridge is the only runtime boundary. |
| `native_capture_and_session` | `activity`, `camera`, `camera_test`, `package_loader`, `form_contract`, `job_assembler` | Target-owned answers plus four completed CameraX takes; guide Parle fort precedes each camera opening. |
| `render_orchestrator` | `render_engine`, `interpreter`, `montage_profiles`, `rotation_coordinator`, `rotation_store` | Reserve, preflight, render, verify, then commit; failed/retried attempts release without advancing cursors. |
| `audio_and_media3` | `catalog`, `music_selector`, `pcm_decoder`, `ducking`, `audio_processor`, `media3_pipeline` | Same stableTrackId alternatives cover source/SHA/PCM failure; selected PCM is the only Media3 music input. |
| `post_render_and_delivery` | `post_verify`, `private_video`, `entitlements`, `activity` | Verified private MP4 and local TEST_ONLY output ledger; idempotent by videoId and no real PSP/backend. |

## Points de preuve et limites

- Les chemins de sources, symboles, tailles et SHA-256 sont dans `SYSTEM_INTERNAL_ARCHITECTURE_MAP.json`; ils sont régénérables par `tools/generate_v17_architecture_map.py`.
- Les contrats Node/browser, les tests JVM, la construction Gradle/APK et la disponibilité appareil sont suivis séparément dans le rapport d’exécution final; cette carte ne transforme jamais une preuve statique en preuve runtime.
- Un appareil/émulateur absent est documenté comme indisponible; aucune capture ou installation n’est simulée.

## Sources principales

- `web_shell` — `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` — `74850` octets — `462e0975641937dc10b352e811378c1e700c559665a9056e19aa6f0567fc03a0`
- `activity` — `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` — `140375` octets — `0a39d598642cfb317fd994ae525895a1f2771fba99a3da323f73d766bc2f4a73`
- `camera` — `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt` — `11274` octets — `59d06a513d97993dc0c4aa1f4f604e261bb589c74df05e8669dc5d3e475b7b27`
- `package_loader` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt` — `31700` octets — `734b5b7255ff809aca33dc5c15e71b6ffc9ee3e5391d6e74f72a64125e3b0c3c`
- `form_contract` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateFormContract.kt` — `26315` octets — `c7c70e68aa1e8ad7715bdee23562df012e8ef8cb30f495aff1245240cac56f61`
- `job_assembler` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt` — `15442` octets — `414ce29e92c547068d158d3ef7fdfa176172d191aa3ab7eb3ca43dea03d728b8`
- `interpreter` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt` — `8379` octets — `a3d46b7df9345a681d887baabcb7cc00685a26bfc936d914392e264dee08758d`
- `render_engine` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt` — `36548` octets — `3292a36d7f9ce8f0081404e18d3a7d6bbbc11e0fcf219e4a1129e345a8fd7fa8`
- `media3_pipeline` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt` — `24021` octets — `85d6bea8ff5d46c0aa66b5be71b7f4f56cf3efaea7e605ae6c5b06d796841a42`
- `post_verify` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/PostRenderVerifier.kt` — `5434` octets — `ad2da42ec70b53836336fd6a17242552c180b568e8378c5b292ecc0cdd5ab33f`
- `catalog` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/GlobalMusicCatalog.kt` — `17308` octets — `dfdaa9e12ceca519f5559cf7509be6fdb41995e6c7c2490d1910e1558d25a98e`
- `music_selector` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/MusicAlternativeSelector.kt` — `3961` octets — `b95531d32367d3198597ba8eca5b796fd0a4957d478e6bd027580fc3ecb94535`
- `pcm_decoder` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/PcmTrackDecoder.kt` — `7558` octets — `10ede934330d1d2bd4c3e4d1afc97054b87b5a9921f57e402667e70131f3c4fd`
- `ducking` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/AudioDuckingEngine.kt` — `9511` octets — `de9489ac542b344ecee8aa09c0ee6336a9674182ff199ba5fd3118acb84aac77`
- `audio_processor` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/VitrineAudioProcessor.kt` — `11137` octets — `b4f6c5c0a918a19b0b6e9a3582bc198108ef1f1f0ef1c0b620b6e0397201dc40`
- `montage_profiles` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/MontageProfiles.kt` — `58257` octets — `fd20857227ca6dba38bdec908e51ee57f631b7cb40722236f6cfe0f6f549e012`
- `rotation_coordinator` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/RenderRotationCoordinator.kt` — `9835` octets — `5c939b550b27d205f39c9dd319bd0551c2ed67b59238d1f50ba3b01754de7324`
- `rotation_store` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/RotationStateStore.kt` — `27732` octets — `39e2f77abd1cb32ccbc4d56397c1ff34121897430b27b506d1a3c05949d109a5`
- `entitlements` — `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt` — `11796` octets — `2e61f9dfb366b45047651b27ec204734c3db240e714c3601fa9fc7ec625c3fa9`
- `private_video` — `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LatestPrivateVideoStore.kt` — `5588` octets — `1552ec49b04c98e19b05df5aee004b970e8c60b605e2daadbf8e6e9103285597`
- `camera_test` — `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/capture/SceneCaptureValidator.kt` — `5751` octets — `1523e372690ad596c79cbaa9139acd7d4a79dbe1bfd9978b66199eb260853932`
