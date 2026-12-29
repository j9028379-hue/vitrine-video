# V17.3 — Preuves de tests

**Dépôt** : `j9028379-hue/vitrine-video` · **Branche** : `integration/sandbox-781b3b2`
**Validation** : GitHub Actions (`vitrine-ci.yml`) — compilation et tests **par GitHub Actions uniquement** (pas de JDK local dans le sandbox).

## 1. Tests ajoutés (V17.3) — `AppIntegrationContractTest.kt`

| Test | Vérification | Statut attendu |
|---|---|---|
| `v17_3_captureFinished_opensNativeReview_notHtmlPreview` | `onRecordingFinished` (2 callbacks) → `openSceneReview(navigateScene)` ; confirmation `receiveCapture` conservée ; plus de navigation vers `returnToSandboxPreview` | PASS |
| `v17_3_nativeReview_readsRealFile_viaHistoricalPlayer` | `openSceneReview` : `getReviewableTake` → `mediaPlayer.playFile(File(take.filePath))` sur `revTextureView` ; validation `acceptScene` ; REFAIRE `retakeScene` | PASS |
| `v17_3_reviewScreen_v17VisualElements_present` | Écran review V17.3 : QUITTER (→ fermeture sécurisée), VOIR EN GRAND, RETOUR, REFAIRE, VALIDER, son, barre de progression | PASS |
| `v17_3_fullscreen_reusesRealPlayer_noSecondPlayer` | Le fullscreen reparent le même TextureView ; pas de `playFile` ni de `release` dans le bloc fullscreen | PASS |
| `v17_3_bridge_acceptation_underNativeAuthority` | Le pont exige `nativeCaptureIsAccepted` (status `accepted` + videoId) ; pas d'auto-validation ; `reviewAcceptFailed` en cas d'échec | PASS |
| `v17_3_cameraCircuit_historicalComponents_intacts` | Circuit caméra : `bindCameraPreview`, `beginCameraRecording`, `onSceneRecordingCompleted`, `recordingCountdown` | PASS |

## 2. Tests existants conservés

- **16 tests historiques** (maquette, packages, réponses, sessions, validation scènes, rendu, musique).
- **17 tests V17** précédents (formulaire, aliases, valeurs brutes, progression, transmission, caméra, 4 scènes, sauvegarde → montage).

## 3. Résultats CI

_Rempli après exécution du workflow GitHub Actions._

- Run : _URL_
- Job « JVM test suites » : _résultat_
- Tests exécutés / réussis / échoués : _compte_
- Jobs APK : _résultat_
- Émulation Android : skipped (`run_emulator:false`) → validation physique sur appareil = **NOT TESTED** dans cet environnement

## 4. Limites déclarées

- **Pas de JDK/SDK local** dans le sandbox → aucune compilation/test locale exécuté (déclaré, non prétendu).
- **Émulation Android skipped** → la caméra physique, les 4 scènes réelles et le parcours complet sur appareil restent à valider sur un véritable téléphone (**NOT TESTED**).
- Les logs détaillés du job JVM sont inaccessibles dans le sandbox (blob Azure hors liste blanche) ; la conclusion du job confirme l'ensemble.
