# V18 — Transition d'architecture hybride : Sandbox V17 (début) → Architecture native historique (caméra → vidéo finale)

**Dépôt** : `j9028379-hue/vitrine-video` · **Branche** : `integration/sandbox-781b3b2`
**Base de travail** : `1667179` (V17.3.1 validée, run #604 `52627040404` SUCCESS)
**Référence historique fonctionnelle** : `781b3b2667ae18704f0f1ceaa3ceb06646556b37`
**Référence diagnostic** : `47be83d039dd9ae7e51d799859426d58698286e6`

## 0. Principe stratégique

Migration contrôlée, **pas une refonte** :

- La **nouvelle maquette V17** garde la **première partie** du parcours (accueil, secteurs, gabarits, spécialités, questions, guides).
- L'**architecture native historique** reprend la main **à l'entrée de la caméra** et conserve toute la partie technique jusqu'à la vidéo finale.

```text
SANDBOX V17 → (transfert à la caméra) → CAMÉRA NATIVE → PRÉVISUALISATIONS NATIVE S1..S4
  → MONTAGE NATIF → PROGRESSION NATIVE → LECTEUR FINAL NATIF → PARTAGE/ENREGISTRE → NOUVELLE PUBLICITÉ → SECTEURS V17
```

Invariants : un seul lecteur, un seul moteur, un seul circuit de montage, aucune duplication, aucun contournement des protections.

---

## A. Parcours historique (référence `781b3b2667ae`)

Le parcours historique était **entièrement natif** après la caméra.

| Étape | Fonction / élément | Rôle |
|---|---|---|
| Validation scène 4 | `onAcceptCurrentScene()` | `sessionManager.acceptScene(activeSceneIndex)` puis `navigateAfterSceneAccepted()` |
| Navigation post-acceptation | `navigateAfterSceneAccepted(sceneIndex)` | pour `sceneIndex < 3` → guide suivant ; pour la scène 4 → lancement du montage natif |
| Lancement montage | `launchRealMontageRender()` | ouverture directe de `showOverlay(OverlayState.RENDERING)` |
| Écran de progression | `showOverlay(OverlayState.RENDERING)` + `rnd*` | `rndTitle`, `rndPercentText`, `rndProgressBar`, `rndStageText`, `rndErrorBox`, `rndRetryBtn`, `rndBackScenesBtn` |
| Progression réelle | `RenderListener.onProgress(progress)` | `rndPercentText.text = "${percent}%"`, `rndProgressBar.progress = percent`, `rndStageText.text = merchantRenderStage(progress)` (callbacks réels, **pas d'animation indépendante**) |
| Terminaison réussie | `RenderListener.onCompleted(result)` | vérification + `showFinalPlayer(result, mp4File, published)` |
| Écran final | `showFinalPlayer()` → `OverlayState.FINAL_PLAYER` | `finTextureView` + `VitrineMediaPlayer.playFile()`, partage, enregistrement, nouvelle publicité |
| Nouvelle création | `startFreshSession()` | nettoyage, `resetSessionToBlank('s-intro')` (historique → accueil) |

---

## B. Parcours actuel (V17.3.1 — `1667179`)

Le parcours actuel a été **redirigé vers la Sandbox V17** après la scène 4.

| Étape | Fonction / élément | Rôle |
|---|---|---|
| Validation scène 4 | `onAcceptCurrentScene()` → `navigateAfterSceneAccepted()` | identique |
| Navigation post-acceptation | `navigateAfterSceneAccepted(sceneIndex)` | scène 4 → **`triggerSandboxRenderRequest()`** (renvoi au pont V17) |
| Demande de rendu | `triggerSandboxRenderRequest()` | `webView.requestRender(true)` → pont V17 affiche son chargement |
| Protocole web → native | `render.prepare` (`handleHostRequest`) | le pont demande le moteur ; Android valide puis `launchRealMontageRender(requestId)` |
| Lancement montage | `launchRealMontageRender(renderRequestId)` | moteur historique **conservé** (protections intactes), mais résultats envoyés au pont via `sendRenderReceive` |
| Retour progression | `sendRenderReceive(...)` | pourcentage poussé vers la Sandbox (`window.vitrineParcours.receiveRender`) ; **l'écran natif `rnd*` n'est pas piloté** |
| Terminaison | `sendRenderReceive(..., "ready", ...)` | la Sandbox affiche `resultat/index.html` |
| Écran final | `resultat/index.html` (Sandbox) | lecteur HTML + offres commerciales (Pass Express/Pro, abonnement) |
| Nouvelle création | circuit V17 (`resetSessionToBlank('s-intro')`) | retour à l'accueil V17 |

**Points à corriger (V18)** :

1. Après la scène 4, le montage doit s'ouvrir **directement nativement** (`showOverlay(RENDERING)`), sans passer par la Sandbox.
2. La progression doit être pilotée par les **callbacks réels** sur l'écran natif `rnd*` (et non poussée vers la Sandbox).
3. La terminaison doit ouvrir **`showFinalPlayer()`** natif, **pas** `resultat/index.html`.
4. Le bouton de nouvelle publicité doit retourner à la **sélection des secteurs** (`s-sector`), pas à l'accueil `s-intro`.
5. Les boutons **VOIR EN GRAND** et **QUITTER** de l'écran de prévisualisation doivent être supprimés (V17.3.1) — ils ne sont plus souhaités sur les 4 prévisualisations.
6. Les offres commerciales (Pass Express/Pro, abonnements, paiement) doivent **rester inaccessibles** dans le parcours de création actif.

---

## C. Nouveau raccordement (V18)

### C.1 Ce qui est conservé (inchangé)

- **Début V17** : `etapes` (accueil/langue), `parcours` (secteurs/spécialités/formats), `presentations`, `suite` (questions), `scenes/guide` (guides), `avant-tournage` (parle-fort). Design V17 (bleu foncé/blanc/orange) conservé.
- **Circuit de questions** : `questions-v10.js → suite.js → collectRawAnswers() → persistQuestions() → VitrineAndroid.saveResponses() → MockupResponseMapper → SessionLifecycleManager.updateResponses()`.
- **Caméra native historique** : `openSceneCamera()`, `bindCameraPreview()`, `beginCameraRecording()`, `CameraXSceneRecorder`, `RecordingCountdown`, `CapturedSceneTake`, `SessionLifecycleManager`.
- **Prévisualisations natives** : `openSceneReview(sceneIndex)` → `getReviewableTake(sceneIndex)` → `VitrineMediaPlayer.playFile(File(take.filePath), revTextureView, ...)`.
- **Moteur de rendu actuel + protections** : `buildVerifiedRenderInputs()`, `RealSessionGuard`, `TemplateJobAssembler`, `VitrineRenderEngine`, vérification des prises, vérification des réponses, `renderInFlightCreationId`, SHA-256, enregistrement sécurisé, gestion des échecs.

### C.2 Ce qui est réutilisé

- `onAcceptCurrentScene()` → `acceptScene` + `navigateAfterSceneAccepted()`.
- `launchRealMontageRender()` — **conservé avec toutes ses protections**, mais **re-piloté** pour l'écran natif :
  - ouverture `showOverlay(OverlayState.RENDERING)` + reset de l'UI `rnd*` ;
  - `onProgress` → mise à jour native des `rnd*` (callbacks réels) ;
  - `onCompleted` → vérification SHA-256 + enregistrement **conservés** → `showFinalPlayer(success, mp4File, "")` ;
  - `onFailed` → `showRenderError(...)` ;
  - `rndRetryBtn` → `launchRealMontageRender()` (réessai natif).
- `showFinalPlayer()` → `OverlayState.FINAL_PLAYER` + `VitrineMediaPlayer.playFile(finTextureView)`.
- `startFreshSession()` → nettoyage natif + retour à `s-sector` (sélection des secteurs V17).
- `closeActiveCreationAndExitToTemplates()` — **fonction de fermeture générique conservée** (utilisée par `review.quit` et ailleurs).
- `handleReviewBack()`, `onRetakeCurrentScene()` (`retakeScene`), `onAcceptCurrentScene()` (`acceptScene`).

### C.3 Ce qui n'est plus utilisé dans le parcours normal

- `triggerSandboxRenderRequest()` — **non appelé** par le parcours actif (le montage s'ouvre nativement). Conservée définie mais hors parcours normal.
- `sendRenderReceive(...)` dans le listener de rendu — **non appelé** par le parcours actif (l'écran natif pilote l'UI). Le handler `render.prepare` et le pont V17 restent **intacts** (intégrité du pont, §11).
- `resultat/index.html` (Sandbox) — **plus la destination finale** (le lecteur natif la remplace).
- Boutons **VOIR EN GRAND** (`revFullscreenBtn`, `toggleReviewFullscreen`, `hideReviewFullscreen`, `revFullscreenActive`) et **QUITTER** (`revQuitBtn`, `onQuitReview`) de l'écran review — **supprimés**.

### C.4 Fonctions supprimées (exclusivement associées aux deux boutons)

| Symbole | Origine | Action |
|---|---|---|
| `revQuitBtn` (field + construction + listener) | V17.3 QUITTER | **Supprimé** |
| `onQuitReview()` | V17.3 QUITTER | **Supprimé** (`closeActiveCreationAndExitToTemplates` **conservé**) |
| `revFullscreenBtn` (field + construction + listener) | V17.3 VOIR EN GRAND | **Supprimé** |
| `toggleReviewFullscreen()` | V17.3 VOIR EN GRAND | **Supprimé** |
| `hideReviewFullscreen()` | V17.3 VOIR EN GRAND | **Supprimé** |
| `revFullscreenActive` | V17.3 VOIR EN GRAND | **Supprimé** |
| `revScrollView`, `revBody`, `revMediaRow` (fields) | V17.3.1 fullscreen (agrandissement) | **Supprimés** (les variables locales `scroll`/`body`/`mediaRow` restent) |

### C.5 Point d'entrée de la sélection des secteurs (§10)

- **Véritable identifiant** : `s-sector` → `parcours/index.html?ecran=secteurs` (cf. `routeForScreen` / `sectorModelsRoute` du pont).
- **Avant (V17.3.1)** : `resetSessionToBlank('s-intro')` → `etapes/index.html?ecran=accueil` (accueil, **pas** secteurs).
- **Après (V18)** : `resetSessionToBlank('s-sector')` → `parcours/index.html?ecran=secteurs` (sélection des secteurs). Le pont `resetSessionToBlank` gère désormais le cas `s-sector`.

### C.6 Cartographie du crédit (§9) — cartographie, pas de modification

| Aspect | Source réelle |
|---|---|
| Initialisation « 3 crédits » | Concept de l'écran Sandbox `resultat` (`mode==='credits' && credits===3` → « En cadeau »). Le solde est porté par le résultat de rendu (`result.credits`). |
| Lecture | `resultat.js` → `setState({credits})` ; pont `applyResultState()` lit `result.credits`. |
| Déduction / idempotence | **Natif** : `markExported(record)` (premier export consomme 1 crédit ; exportations suivantes sur la même vidéo = aucun second débit). Atome + persistance sous `finalVideoLock`. |
| Stockage | Registre natif `vitrine-final-outputs.json` (`RegisteredFinalVideo.exported`). |
| Synchronisation | Le résultat de rendu pousse `credits` au pont ; l'autorité de débit est native (`markExported`). |
| Réinstallation | Le registre persiste ; `loadFinalOutputRegistry()` ne restaure aucun résultat sans vérification d'intégrité. |
| Autorité | **Native** (`markExported`) ; le pont ne déclare jamais un débit. |

**Décision V18** : **pas de modification** du circuit de crédits ni du paiement. Le lecteur final natif ne rend pas le compteur V17 visible (pas de compteur fictif). La déduction par `markExported` est conservée. Les offres commerciales sont rendues **inaccessibles** dans le parcours de création actif (l'écran final natif remplace `resultat/index.html` qui était la principale surface d'offre ; le parcours actif accueil→secteurs→questions→guides n'a aucun point d'entrée commercial vérifié).

### C.7 Masquage des offres commerciales (§9/§13)

- **Conservés dans le dépôt** (non supprimés) : `pass/`, `pays/`, `renouvellement/`, `apercu-gratuit/`, écrans `abonnement`/`actif-express`/`actif-pro`/`expire`.
- **Inaccessibles dans le parcours actif** : ces écrans ne sont atteints que par le flux d'achat / d'expiration, **hors** parcours de création. Le parcours actif (accueil → secteurs → gabarits → questions → guides → caméra) n'émet aucune action commerciale (vérifié : l'accueil n'a qu'« Suivant → »). L'écran final natif ne propose ni Pass ni abonnement.
- **Aucune suppression de fichier HTML** ; modification limitée au pont (`resetSessionToBlank` cas `s-sector`) et à `MainActivity.kt`.

---

## D. Fichiers modifiés (priorité §13)

| Fichier | Modification |
|---|---|
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | suppression des 2 boutons + code exclusif ; `navigateAfterSceneAccepted` → `launchRealMontageRender()` ; `launchRealMontageRender` re-piloté natif ; `startFreshSession` → `s-sector` |
| `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` | `resetSessionToBlank` : ajout du cas `s-sector` (sélection des secteurs) |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` | mise à jour des tests V17.3 (boutons supprimés) + tests V18 |

## E. Fichiers protégés (non modifiés, §11)

`CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `SessionLifecycleManager.kt`, `VitrineMediaPlayer.kt`, `vitrine-render-engine/`, `TemplatePackageLoader`, contrats de rendu, packages officiels, bibliothèques musicales, stockage des prises, protections SHA-256, sécurité de session, contrats de validation, workflows, Gradle. Le pont JavaScript n'est **pas réécrit** (modification ciblée uniquement).
