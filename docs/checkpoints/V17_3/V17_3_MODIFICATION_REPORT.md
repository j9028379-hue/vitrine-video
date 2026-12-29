# V17.3 — Rapport de modification

**Dépôt** : `j9028379-hue/vitrine-video` · **Branche** : `integration/sandbox-781b3b2`
**Départ** : `550b597f8b08529edff838970db87445aa4c6bb9`
**Cartographie** : `V17_3_ARCHITECTURE_MAPPING.md`

## 1. Solution retenue

**Rétablir le circuit natif historique de prévisualisation** comme destination normale
après capture, et adapter visuellement l'écran natif au design V17.

- **Capture** (inchangée) : Guide V17 → `camera.open` → `openSceneCamera` →
  `bindCameraPreview` → `beginCameraRecording` → `CameraXSceneRecorder` → MP4 réel →
  `onRecordingFinished(take)` → `sessionManager.onSceneRecordingCompleted(take)`.
- **Bifurcation corrigée** : `onRecordingFinished` → `notifyWebCaptureFinished(take, "success")`
  (confirmation réelle `receiveCapture` **conservée**) → **`openSceneReview(navigateScene)`**
  (circuit natif historique) **au lieu de** `returnToSandboxPreview` (lecteur HTML).
- **Prévisualisation** : `openSceneReview` lit directement `File(take.filePath)` via
  `VitrineMediaPlayer.playFile` (lecture locale, pas de serveur média, pas d'URL).
- **Validation** : autorité native unique (`acceptScene` via `onAcceptCurrentScene`) ;
  le pont ne se déclare jamais validé seul (`nativeCaptureIsAccepted` requête native).

## 2. Éléments visuels V17.3 ajoutés à l'écran natif de review

| Élément | Implémentation |
|---|---|
| **QUITTER** | `revQuitBtn` (header, orange `#D94C00`) → `onQuitReview()` → `closeActiveCreationAndExitToTemplates()` (circuit de fermeture sécurisé existant, abandon vérifié, erreur récupérable) |
| **VOIR EN GRAND** | `revFullscreenBtn` (playerFrame) → `toggleReviewFullscreen()` : reparent le **même** `revTextureView` dans `revFullscreenOverlay` ; aucun second lecteur, aucune interruption de lecture |
| **RETOUR** (plein écran) | `revFullscreenBackBtn` → `hideReviewFullscreen()` : TextureView repasse dans son `revPlayerFrame` d'origine, fichier et lecture conservés |
| **Titre/identification scène** | `revHeaderTitle` (« Scène N / 4 ») + `revSummaryText` (existants) |
| **ÉCOUTE L'AUDIO** | `revSoundBtn` (existant, `mediaPlayer.replayWithSound()`) |
| **Lecteur natif / lecture-pause / son / barre** | `revTextureView` + `VitrineMediaPlayer` + `revCenterPlayBtn`/`revPauseBtn`/`revSeekBar`/`revTimeText` (existants) |
| **REFAIRE LA SCÈNE** | `revRedoBtn` → `onRetakeCurrentScene()` → `retakeScene` + `invalidateWebCapture` (existant) |
| **VALIDER ET CONTINUER** | `revNextBtn` → `onAcceptCurrentScene()` → `acceptScene` (existant, autorité native) |

## 3. Fichiers modifiés

| Fichier | Modification |
|---|---|
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | Champs review V17.3 ; attache `revFullscreenOverlay` ; construction QUITTER/VOIR EN GRAND ; fonctions `onQuitReview`, `toggleReviewFullscreen`, `hideReviewFullscreen` ; réabranchement `onRecordingFinished` (2 occurrences) → `openSceneReview` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` | 6 tests V17.3 (circuit rétabli, lecture réelle, éléments visuels, fullscreen, autorité native, caméra historique) |
| `docs/checkpoints/V17_3/V17_3_ARCHITECTURE_MAPPING.md` | Cartographie (livrable) |
| `docs/checkpoints/V17_3/V17_3_MODIFICATION_REPORT.md` | Ce rapport |
| `docs/checkpoints/V17_3/V17_3_TEST_EVIDENCE.md` | Preuves de tests |

## 4. Fichiers historiques conservés SANS modification

- `CameraXSceneRecorder.kt` — moteur de capture CameraX (Δ=0)
- `RecordingCountdown.kt` — compte à rebours (Δ=0)
- `SessionLifecycleManager.kt` — gestionnaire de session (Δ=0)
- `VitrineMediaPlayer.kt` — lecteur natif historique (Δ=0)
- `vitrine-render-engine/` — moteur de rendu, `TemplatePackageLoader`, `BeautyT1ContractParser`, pipeline (Δ=0)
- `AssetWebRequestHandler.kt` / `MediaTakeResponseBuilder` / `resolveMediaTake` — serveur média (inchangés ; non utilisés par le circuit natif de review)
- Bridge JavaScript `android-v17-bridge.js` — **aucune modification** (synchronisation acceptation via `nativeCaptureIsAccepted` existante)
- Packages officiels et bibliothèques musicales — inchangés
- Gradle, workflows GitHub, règles de sécurité — inchangés

## 5. Garanties

- Un **seul** circuit de prévisualisation (natif historique) ; le lecteur HTML
  `previsualisation/vue.html` n'est plus la destination après capture.
- La lecture porte sur **le fichier réel enregistré** (`File(take.filePath)`).
- La validation reste **exclusivement native** (`acceptScene`).
- La confirmation `receiveCapture` (protection §5) est conservée avant navigation.
- `returnToSandboxPreview` est **conservé** (non supprimé) ; ses protections restent en place.
