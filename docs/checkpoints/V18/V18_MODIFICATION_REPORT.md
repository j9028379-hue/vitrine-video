# V18 — Rapport de modification : intégration hybride finale

**Dépôt** : `j9028379-hue/vitrine-video` · **Branche** : `integration/sandbox-781b3b2`
**Base** : `1667179` (V17.3.1 validée) · **Référence historique** : `781b3b2667ae`
**Mission** : garder la maquette V17 au début ; l'architecture native historique reprend la main à la caméra jusqu'à la vidéo finale. Migration contrôlée, pas une refonte.

## 1. Parcours avant (V17.3.1) → après (V18)

| Étape | Avant (V17.3.1) | Après (V18) |
|---|---|---|
| Validation scène 4 | `onAcceptCurrentScene()` → `navigateAfterSceneAccepted()` → `triggerSandboxRenderRequest()` | `onAcceptCurrentScene()` → `navigateAfterSceneAccepted()` → **`launchRealMontageRender()`** |
| Écran de progression | Sandbox V17 (chargement) ; pourcentage poussé via `sendRenderReceive` | **Écran natif `OverlayState.RENDERING`** (`rnd*`) ; pourcentage piloté par `RenderListener.onProgress` réel |
| Terminaison réussie | `sendRenderReceive(..., "ready")` → Sandbox `resultat/index.html` | **`showFinalPlayer(result, mp4File, "")`** → `OverlayState.FINAL_PLAYER` → `VitrineMediaPlayer.playFile(finTextureView)` |
| Écran final | `v17/resultat/index.html` (lecteur HTML + offres commerciales) | **Lecteur final natif historique** (partage, enregistrement, nouvelle publicité) |
| Écran de prévisualisation S1..S4 | Design V17 + boutons QUITTER / VOIR EN GRAND | **Design V17 conservé** ; **QUITTER et VOIR EN GRAND supprimés** |
| Nouvelle publicité | `resetSessionToBlank('s-intro')` (accueil) | **`resetSessionToBlank('s-sector')`** (sélection des secteurs) |

## 2. Fonctions historiques réutilisées

- `onAcceptCurrentScene()` → `sessionManager.acceptScene()` (autorité native).
- `navigateAfterSceneAccepted()` — rameau scène 4 → `launchRealMontageRender()`.
- `launchRealMontageRender()` — **conservé avec toutes ses protections**, re-piloté natif :
  - `showOverlay(OverlayState.RENDERING)` + reset UI `rnd*` ;
  - `onProgress` → `rndPercentText` / `rndProgressBar` / `rndStageText = merchantRenderStage(progress)` ;
  - `onCompleted` → vérification SHA-256 + `registerFinalVideo` + `resolveRegisteredFinalVideo(verifyIntegrity=true)` + `onRenderSucceededAndVerified` **conservés** → `showFinalPlayer(result, mp4File, "")` ;
  - `onFailed` → `showRenderError(error.error.message)` ;
  - `rndRetryBtn` → `launchRealMontageRender()` (réessai natif).
- `showFinalPlayer()` → `OverlayState.FINAL_PLAYER` + `VitrineMediaPlayer.playFile(finTextureView)`.
- `startFreshSession()` → nettoyage natif + retour `s-sector`.
- `openSceneCamera()`, `bindCameraPreview()`, `beginCameraRecording()`, `openSceneReview()`, `onRetakeCurrentScene()`, `handleReviewBack()` — inchangés.
- `closeActiveCreationAndExitToTemplates()` — **fonction de fermeture générique conservée** (utilisée par `review.quit` et ailleurs).

## 3. Éléments supprimés (exclusivement associés aux 2 boutons, §5)

| Symbole | Action |
|---|---|
| `revQuitBtn` (field + construction + listener) | **Supprimé** (QUITTER) |
| `onQuitReview()` | **Supprimé** (`closeActiveCreationAndExitToTemplates` **conservé**) |
| `revFullscreenBtn` (field + construction + listener) | **Supprimé** (VOIR EN GRAND) |
| `toggleReviewFullscreen()` | **Supprimé** |
| `hideReviewFullscreen()` | **Supprimé** |
| `revFullscreenActive` | **Supprimé** |
| `revPlayerFrame`, `revScrollView`, `revBody`, `revMediaRow` (fields) | **Supprimés** (variables locales `playerFrame`/`scroll`/`body`/`mediaRow` conservées) |

## 4. Éléments conservés sur l'écran de prévisualisation (§5)

Titre scène, numéro scène/4, identification de la prise, lecteur vidéo, son, lecture/pause, barre de progression, REFAIRE (`onRetakeCurrentScene`), SCÈNE SUIVANTE / PASSER AU MONTAGE (`onAcceptCurrentScene`). Design V17 (couleurs, boutons, disposition) conservé.

## 5. Point d'entrée secteurs (§10)

- **Véritable identifiant** : `s-sector` → `parcours/index.html?ecran=secteurs` (cf. `routeForScreen`/`sectorModelsRoute`).
- `MainActivity.startFreshSession()` → `resetSessionToBlank('s-sector')`.
- Pont `resetSessionToBlank` : ajout du cas `s-sector` → `navigate('parcours/index.html', { ecran: 'secteurs' })`.
- Le MP4 final est préservé ; le solde de crédits n'est pas réinitialisé (`startNewBlankSession` ne touche ni au registre final ni à `markExported`).

## 6. Crédits et offres commerciales (§9)

- **Aucune modification** du circuit de crédits ni du paiement.
- Cartographie du crédit : débit par `markExported` (natif, idempotent, atomique) ; solde porté par le résultat de rendu ; autorité native.
- Les offres (Pass Express/Pro, abonnements, paiement) restent **dans le dépôt** mais **inaccessibles dans le parcours actif** : l'écran final natif remplace `resultat/index.html` (principale surface d'offre) ; le parcours actif (accueil→secteurs→questions→guides) n'a aucun point d'entrée commercial (vérifié). Aucun fichier HTML Pass/abonnement supprimé.

## 7. Fichiers modifiés

| Fichier | Modification |
|---|---|
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | suppression des 2 boutons + code exclusif ; `navigateAfterSceneAccepted` → `launchRealMontageRender()` ; `launchRealMontageRender` re-piloté natif ; `startFreshSession` → `s-sector` ; `rndRetryBtn` → montage natif |
| `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` | `resetSessionToBlank` : cas `s-sector` (sélection des secteurs) |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` | tests V17.3 mis à jour (boutons supprimés, fullscreen retiré) + 6 tests V18 |
| `docs/checkpoints/V18/V18_ARCHITECTURE_TRANSITION.md` | Cartographie (livrable §12) |
| `docs/checkpoints/V18/V18_MODIFICATION_REPORT.md` | Ce rapport |
| `docs/checkpoints/V18/V18_TEST_EVIDENCE.md` | Preuves de tests |

## 8. Fichiers protégés non modifiés (§11)

`CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `SessionLifecycleManager.kt`, `VitrineMediaPlayer.kt`, `vitrine-render-engine/`, `TemplatePackageLoader`, contrats de rendu, packages officiels, bibliothèques musicales, stockage des prises, protections SHA-256, sécurité de session, contrats de validation, workflows GitHub, Gradle. Le pont JavaScript n'est **pas réécrit** (modification ciblée `resetSessionToBlank` uniquement).

## 9. Garanties

- Un **seul** lecteur (`VitrineMediaPlayer`) : review (`revTextureView`) et final (`finTextureView`).
- Un **seul** moteur de rendu (`VitrineRenderEngine`) avec toutes les protections.
- Un **seul** circuit de prévisualisation (natif historique) ; `previsualisation/vue.html` et `resultat/index.html` ne sont plus la destination finale.
- Aucun écran de progression Sandbox ne concurrence l'écran natif ; aucun écran de prévisualisation HTML final ne prend la place du lecteur natif.
- La validation reste **exclusivement native** (`acceptScene`) ; la confirmation `receiveCapture` (protection §5) conservée.
