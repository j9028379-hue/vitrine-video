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
| **VOIR EN GRAND** | `revFullscreenBtn` (playerFrame) → `toggleReviewFullscreen()` : **agrandissement du conteneur réel** (scroll, body, `revPlayerFrame`, `revTextureView` en MATCH_PARENT, masquage header/footer) ; le TextureView **n'est pas déplacé** — sa surface vidéo reste attachée (voir §6 corrective) ; aucun second lecteur, aucune interruption de lecture |
| **RETOUR** (plein écran) | `hideReviewFullscreen()` : restauration des dimensions et de la visibilité des éléments ; la surface vidéo attachée et la lecture sont conservées (le TextureView n'a jamais été déplacé) |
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

## 5. Correction corrective V17.3.1 (runs #600 → #602)

### 5.1 Erreur exacte identifiée (run #600 — `52618901456`, commit `11817a9`)

- **Erreur de compilation** : `MainActivity.kt:2080` —
  `Unresolved reference 'startMargin'` dans `toggleReviewFullscreen()`, bloc
  `revFullscreenOverlay.addView(revFullscreenBackBtn, FrameLayout.LayoutParams(...)
  .apply { topMargin = dp(14); startMargin = dp(14) })`.
- **Cause** : `startMargin` n'est pas une propriété assignable de
  `FrameLayout.LayoutParams` dans cette version du SDK.
- **Correction retenue** : **pas de contournement par marge gauche** (RTL). La
  construction `revFullscreenOverlay` a été **supprimée** et le fullscreen
  **restructuré** en **agrandissement du conteneur réel**.

### 5.2 Restructuration fullscreen (décision technique §6)

- `VitrineMediaPlayer.onSurfaceTextureDestroyed()` (≈ ligne 92) appelle
  `player?.clearVideoTextureView(textureView)` **sans re-attach automatique**.
  Le **déplacement du `revTextureView` entre parents** aurait détruit la surface
  et interrompu le flux de lecture → **interdit**.
- **Implémentation** : le fullscreen agrandit les conteneurs existants
  (`revScrollView`, `revBody`, `revPlayerFrame`, `revTextureView` en
  `MATCH_PARENT`) et masque header/footer/titre/synthèse/validation ; le retour
  restaure les dimensions. **Même surface attachée, même lecteur, même fichier,
  aucun second lecteur, aucune release, aucune interruption.**
- `VitrineMediaPlayer.kt` **non modifié** (protégé).

### 5.3 Autres erreurs identifiées (run #601 — `52621750173`, commit `8914fea`)

- Le test `v17_3_fullscreen_reusesRealPlayer_noSecondPlayer` conservait **deux
  assertions obsolètes** exigeant le déplacement du TextureView
  (`removeView(revTextureView)` + re-attach). Elles ont été **retirées**
  (implémentation supprimée) et le test vérifie désormais l'**agrandissement**
  et l'absence de déplacement/playFile/release dans le bloc fullscreen.
- **Run #602 — `52622733438`, commit `7101eee` — SUCCESS** : compilation
  réussie (Kotlin app, moteur, Debug, FounderQA, Release), **JVM test suites
  réussis** (22 tests dont les 6 V17.3), 3 APKs produits (Debug/FounderQA/
  Release), 9 artefacts (dont `release-apk-transfer`, `apk-release-evidence`,
  `junit-reports`). Job émulateur **skipped** (`run_emulator:false`, conforme).

### 5.4 Commits de la corrective

| Commit | Contenu |
|---|---|
| `8914fea` | Correction compilation (suppression du bloc `startMargin`) + fullscreen restructuré en agrandissement de conteneur + test adapté |
| `7101eee` | Retrait des assertions obsolètes de reparenting dans le test fullscreen |

## 6. Garanties

- Un **seul** circuit de prévisualisation (natif historique) ; le lecteur HTML
  `previsualisation/vue.html` n'est plus la destination après capture.
- La lecture porte sur **le fichier réel enregistré** (`File(take.filePath)`).
- La validation reste **exclusivement native** (`acceptScene`).
- La confirmation `receiveCapture` (protection §5) est conservée avant navigation.
- `returnToSandboxPreview` est **conservé** (non supprimé) ; ses protections restent en place.
