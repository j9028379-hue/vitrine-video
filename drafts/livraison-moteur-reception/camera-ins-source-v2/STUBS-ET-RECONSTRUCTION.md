# STUBS de MainActivity-ORIGINALE-source.java — les 5 exceptions et quoi faire de chacune

La source livrée est une décompilation jadx fidèle. **5 méthodes** y sont des stubs
(`UnsupportedOperationException`). Voici exactement comment les traiter — rien d'autre n'est stub,
tout le reste du fichier est du code complet et copiable.

| # | Méthode (ligne) | Traitement |
|---|---|---|
| 1 | `permissionLauncher$lambda$1` (l.304) | **NE PAS COPIER** — remplace par ton flux de permissions delivery existant (déjà validé). Le panneau visuel `showPermissionError`/`showCameraFailurePanel` est, lui, complet et copiable. |
| 2 | `getSceneGuideSpec(int)` (l.1703) | **NE PAS COPIER** — appelle l'API du jar : `loadedPackage.getCaptureGuides().get(sceneIndex)` (voir COMPLEMENT §4). |
| 3 | **`openSceneReview(int)` (l.2411)** | **STUB jadx, pas méthode absente de la référence.** Utiliser le `MainActivity.kt` complet du commit Git `781b3b2…` et le bytecode ; ne pas utiliser l'ancienne reconstruction. |
| 4 | `launchRealMontageRender$lambda$121` (l.2632) | **NE PAS COPIER** — le lancement de rendu reste TON `startRender` delivery (déjà vérifié conforme). |
| 5 | `startFreshSession()` (l.2895) | **NE PAS COPIER** — l'équivalent delivery est `resetCreation()` (déjà vérifié conforme). |

## Correction de `openSceneReview(int)` — source exacte

Le stub jadx ci-dessus est un échec de décompilation. La méthode complète existe dans
`vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` au commit Git
`781b3b2667ae18704f0f1ceaa3ceb06646556b37` (SHA-256 de la source
`d935d01f3f7dcec51b9b4ce039413e2d8455e06a6f35a9e0fbd09bf3725ef4f2`).

La référence fait notamment : prise relue depuis `sessionManager.progression`,
`guideAudioPlayer.stopAndReset()`, `cameraRecorder.unbind()`, `showOverlay(REVIEW)`,
puis `mediaPlayer.playFile(..., loop = true, autoPlay = true, listener = ...)`. Le
résumé utilise le titre du guide et la durée réelle avec un format à une décimale ;
il ne contient pas la reconstruction « Prise validée / dimensions / audio » de
l'ancienne note. Le bytecode confirme les deux booléens `true`.

La note de réconciliation suivi Git est
`docs/engineering/LOT3_REFERENCE_RECONCILIATION.md`. Les adaptations de résultat et
de cycle de vie propres au WebView delivery doivent être comparées séparément ; elles
ne doivent pas être présentées comme une copie littérale de `MainActivity`.

## Rappel des éléments NON-stub et essentiels pour la greffe

`buildCameraOverlay` (590), `buildReviewOverlay` (851), `showOverlay` (1706), `openSceneCamera`
(1738), `bindCameraPreview` (1861), `onCameraActionClick` (2006), `beginCameraRecording` (2067),
`handleCameraBackClick` (2223), `returnToGuideFromCamera` (2275), `showPermissionError` (2286),
`showCameraFailurePanel` (2338), `toggleReviewPlayPause` (2415), `handleReviewBack` (2425),
`onRetakeCurrentScene` (2436), `onAcceptCurrentScene` (2455), `returnToSceneGuide` (2507),
helpers `fr` (382) / `dp` (386) / `pillDrawable` (406) / `responsivePlayerDimensions` (~387-405),
enum `OverlayState` (206), tous les champs `cam*`/`rev*`. **Tous complets — copie directe.**
