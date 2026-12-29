# V18 — Preuves de test (TEST EVIDENCE)

**Mission V18 — Intégration hybride finale** · Branche `integration/sandbox-781b3b2`
Date : 2026-12-29 · Statut final : **CI VALIdé (RUN #607 SUCCESS)**

---

## 1. Statut global

| Élément | Valeur |
| --- | --- |
| Branche | `integration/sandbox-781b3b2` |
| Base V17.3.1 validée | `1667179` |
| Commit V18 (implantation) | `2341a92` |
| Commits correctifs échappement Kotlin | `30e89a4`, `a670248` |
| **Commit final** | **`a670248`** |
| **CI run final** | **#607 — databaseId `52636326722` — SUCCESS** |
| **Tests JVM** | **212 / 212 — FAILURES=0 ERRORS=0 SKIPPED=0** |

> La validation est **GitHub Actions uniquement** (pas de JDK/SDK local dans l'environnement).
> **Aucun test physique sur appareil réel n'a été exécuté ni prétendu** : le job
> « Android emulator T3 render and Beauty screen evidence » est conditionnel et n'a pas
> été déclenché lors de cette run. Statut appareil réel : **NOT TESTED**.

## 2. Enchaînement des runs CI

| Run | Commit | Conclusion | Rôle |
| --- | --- | --- | --- |
| #604 | `1667179` | SUCCESS | Base V17.3.1 avant V18 (référence) |
| #605 | `2341a92` | FAILURE | Première implantation V18 — échec compilation tests (échappement) |
| #606 | `30e89a4` | FAILURE | 1er correctif échappement — 1 guillemet restant non échappé |
| **#607** | **`a670248`** | **SUCCESS** | **Correctif complet — validation finale** |

**Cause racine des échecs #605/#606** : littéraux Kotlin dans `AppIntegrationContractTest.kt`
contenant des guillemets internes non échappés → fermeture prématurée des chaînes
(erreurs 1354:62-67, 1366:58-59). Corrigé par échappement complet (`\"0%\"` et
`\"${progress.percent}%\"`). **Code applicatif (`MainActivity.kt`, pont JS) jamais en cause** —
simulation Python des assertions : 31/31 PASS.

## 3. Jobs de la run #607

| Job | Résultat |
| --- | --- |
| Verify and seal the four approved Beauty T1 FMA tracks | ✓ 34 s |
| T2/T5 packages, SHA and internal music evidence | ✓ 22 s |
| **JVM test suites** | **✓ 3m57s — 212 tests, 0 échec** |
| Debug + FounderQA + release APK | ✓ 5m43s |
| Synthetic T3/T4 reference renders and evidence | ✓ 1m30s |
| Downloadable Release APK transfer artifact | ✓ 13 s |
| Android emulator T3 render and Beauty screen evidence | — non déclenché (conditionnel) |

## 4. Tests V18 ajoutés (`AppIntegrationContractTest.kt`)

| Test | Vérification |
| --- | --- |
| `v18_montage_opensNativeRendering_afterScene4` | Scène 4 → `launchRealMontageRender()` (pas `triggerSandboxRenderRequest`) ; overlay `RENDERING` ; init `rndPercentText`/`rndProgressBar` |
| `v18_renderProgress_drivenByRealCallbacks` | `onProgress` pilote `rndPercentText`/`rndProgressBar`/`rndStageText` réels ; plus de push `renderStatus` vers la Sandbox |
| `v18_renderCompleted_opensNativeFinalPlayer` | `onCompleted` → `showFinalPlayer(result, mp4File, "")` ; protections SHA-256 / `registerFinalVideo` / `resolveRegisteredFinalVideo(verifyIntegrity = true)` conservées ; plus de push `ready` |
| `v18_renderFailed_showsNativeError` | `onFailed` → `showRenderError` ; plus de push `error` vers la Sandbox |
| `v18_newVideo_returnsToSectorSelection` | `startFreshSession` → `resetSessionToBlank('s-sector')` ; pont → `parcours/index.html` + `{ecran:'secteurs'}` ; plus de retour `s-intro` |
| `v18_protections_intacts` | Verrou `renderInFlightCreationId`, `buildVerifiedRenderInputs`, `onRenderSucceededAndVerified`, lecteur natif (`mediaPlayer.playFile` / `finTextureView`) |

**Tests V17.3 adaptés** : test visuel inversé (boutons QUITTER/VOIR EN GRAND supprimés) ;
test fullscreen retiré. **Non-régression** : tests V17.3, `sessionReset_*`,
`v17_saveCompleted`, `v17_fourRealScenes`, `bundledAssets` intacts → inclus dans les 212 tests.

## 5. Simulation Python des assertions V18 (pré-CI)

Avant chaque push, les assertions des 6 tests V18 ont été rejouées par simulation
contre `MainActivity.kt` + `android-v17-bridge.js` : **31/31 PASS**.
Le code applicatif et le pont JS sont conformes ; les échecs #605/#606 étaient
purement syntaxiques (test), confirmés par les annotations de la run #606.

## 6. Files modifiées (V18) et protégées

**Modifiés (4)** :
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt`
- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` (cas `s-sector`)
- `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt`
- `docs/checkpoints/V18/V18_ARCHITECTURE_TRANSITION.md` (+ `V18_MODIFICATION_REPORT.md`, ce fichier)

**Protégés — `git diff --stat` vide (non modifiés)** :
`CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `SessionLifecycleManager.kt`,
`VitrineMediaPlayer.kt`, `VitrineRenderEngine`, `vitrine-render-engine/`,
`TemplatePackageLoader`, packages officiels, bibliothèques musicales, stockage prises,
protections SHA-256, mécanismes sécurité session, `.github/workflows/`, Gradle.

## 7. Preuves complémentaires

- **Artifacts run #607** : « build and test logs », « JUnit reports », « apk-release-evidence »,
  « Downloadable Release APK transfer artifact ».
- **Artifacts runs précédents** : run #606 artifact `junit-reports` (ID `18189754852`).
- **Rapports** : `docs/checkpoints/V18/V18_ARCHITECTURE_TRANSITION.md` (cartographie §12-§13),
  `docs/checkpoints/V18/V18_MODIFICATION_REPORT.md` (§15, parcours avant/après, fonctions réutilisées).

## 8. Limites déclarées

- **Pas de validation sur appareil réel** : statut **NOT TESTED** pour le parcours physique ;
  la preuve de validation est la suite JVM CI (compilation + tests JVM + APK release).
- **Pas de JDK/SDK local** : toute compilation/test est effectué par GitHub Actions.
- Le job émulateur conditionnel n'a pas été déclenché : aucun écran réel ni rendu d'émulateur
  n'est affirmé comme validé.
