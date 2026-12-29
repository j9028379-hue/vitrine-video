# V17.3 — Cartographie architecture : caméra, prévisualisation et circuits

**Dépôt** : `j9028379-hue/vitrine-video` · **Branche** : `integration/sandbox-781b3b2`
**Références** : historique `781b3b2667ae18704f0f1ceaa3ceb06646556b37` · diagnostic `47be83d039dd9ae7e51d799859426d58698286e6` · V17 actuel `550b597f8b08529edff838970db87445aa4c6bb9`
**Scope** : écrans natifs de caméra et de prévisualisation historiques, circuit actuel V17, point de bifurcation, point d'indisponibilité de la vidéo.

---

## A. Circuit caméra historique (et actuel — inchangé dans son fonctionnement)

**Emplacement** : `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` (écrans **programmatiques** ; il n'existe **aucun layout XML** de caméra/review dans `src/main/res/` — tous les overlays sont construits en code).

### Éléments du circuit

| Élément | Localisation actuelle | Rôle |
|---|---|---|
| Écran natif de caméra | `cameraOverlay` (:84), construit par `buildCameraOverlay()` (:360) | overlay de capture, aperçu CameraX |
| `CameraXSceneRecorder.kt` | `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt` | moteur d'enregistrement CameraX historique — **intact** (Δ=0 depuis la session) |
| `RecordingCountdown.kt` | `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/RecordingCountdown.kt` | compte à rebours de capture — **intact** |
| `openSceneCamera(sceneIndex)` | :1692 | ouverture de l'aperçu CameraX pour la scène (1-based) |
| `bindCameraPreview()` | :1727 | attachement du preview CameraX à `camTextureView` |
| `beginCameraRecording()` | :1803 | démarrage de l'enregistrement via `CameraXSceneRecorder` |
| Callback `onRecordingFinished(take)` | :1765 (capture principale) et :1849 (scène suivante) | finalisation de la prise : `sessionManager.onSceneRecordingCompleted(take)` + `notifyWebCaptureFinished` |
| Création du `CapturedSceneTake` | `CameraXSceneRecorder` → callback | SHA-256, durée, dimensions, source `CAMERAX_REAL` |
| Enregistrement dans `SessionLifecycleManager` | `onSceneRecordingCompleted(take)` | prise provisionnelle dans `progression` (`pendingTakes`) |
| Condition de passage à l'écran suivant | validation native `acceptScene(index)` (:2014) → `navigateAfterSceneAccepted` | seule voie de validation |

### Circuit réel (historique et actuel, identique)

```
Guide V17 → camera.open (bridge JS → @JavascriptInterface openSceneCamera, :2681)
  → openSceneCamera() → bindCameraPreview() → CameraX (aperçu réel)
  → beginCameraRecording() → CameraXSceneRecorder → fichier MP4 réel
  → onRecordingFinished(take: CapturedSceneTake)
  → sessionManager.onSceneRecordingCompleted(take)   [registre natif, prise provisionnelle]
  → notifyWebCaptureFinished(take, "success") { onConfirmed(sceneIndex) }
```

**Invariant** : `CapturedSceneTake` porte `source=CAMERAX_REAL`, `sha256` (SHA-256 du fichier), `filePath` (chemin privé de session). Aucun fichier fictif, aucune prise synthétique.

---

## B. Circuit prévisualisation historique (référence de la mission)

### Éléments du circuit historique (présents à `781b3b2`, encore présents actuellement)

| Élément | Localisation historique (`781b3b2`) | Localisation actuelle | Rôle |
|---|---|---|---|
| `openSceneReview(sceneIndex)` | MainActivity.kt:1223 | MainActivity.kt:1929 | ouvre l'overlay REVIEW natif |
| `sessionManager.progression.getReviewableTake(sceneIndex)` | — | utilisée dans `openSceneReview` (:1930) | retrouve la prise provisionnelle de la scène |
| `VitrineMediaPlayer` | `player/VitrineMediaPlayer.kt` | inchangé | lecteur natif historique |
| `mediaPlayer.playFile(file = File(take.filePath), textureView = revTextureView, ...)` | — | :1966 | **lecture directe du fichier local** |
| `revTextureView` | — | :113, construit :676 | surface de lecture |
| Boutons natifs | — | revHeaderTitle/Badge, revSoundBtn, revPauseBtn, revSeekBar/TimeText, revCenterPlayBtn, revRedoBtn, revNextBtn, backBtn | contrôles du lecteur |
| `onRetakeCurrentScene()` | :1298 | :2007 | `mediaPlayer.release()` → `sessionManager.retakeScene()` → `invalidateWebCapture()` → `returnToSceneGuide()` |
| `onAcceptCurrentScene()` | :1304 | :2014 | `sessionManager.acceptScene(activeSceneIndex)` → `navigateAfterSceneAccepted()` |
| `returnToSceneGuide(sceneIndex)` | :1322 | :2135 | retour au guide de scène |

### Circuit historique (référence)

```
CameraX termine la prise → SessionLifecycleManager conserve le fichier (provisionnel)
  → openSceneReview(sceneIndex)
  → getReviewableTake(sceneIndex) → take réel
  → mediaPlayer.playFile(File(take.filePath), revTextureView)   [lecture locale directe]
  → décision du commerçant :
      · REFAIRE  → onRetakeCurrentScene() → retakeScene() + invalidateWebCapture() + guide
      · VALIDER  → onAcceptCurrentScene() → acceptScene() [autorité native] → scène suivante / montage
```

**C'est ce circuit qui doit servir de référence** : lecture du fichier local réel par le lecteur natif historique, aucune dépendance à une URL média ou à un serveur.

---

## C. Circuit V17 actuel à auditer

### C.1 Pont V17 (`android-v17-bridge.js`)

| Élément | Rôle |
|---|---|
| `receiveCapture(raw)` | réception du payload de fin de capture natif ; validation (requestId, scene 1..4, status, creationId, videoId/URI) ; stocke `provisionalCaptureRecords[scene]` (**provisoire, jamais validé ici**) |
| `requestReviewHostAction(action, scene)` | émet `emitHostRequest(action, {requestId, creationId, scene, language})` vers le natif pour `review.accept` / `review.retake` / `review.quit` |
| `dispatchRoute(event)` | router des événements de la Sandbox |
| `goToScenePreview(sceneIndex)` (:2479) | **navigue vers `previsualisation/vue.html`** (lecteur HTML) — appelé par le natif dans `returnToSandboxPreview` |
| `applyPendingReviewCapture()` (:2050) | lors du chargement de vue.html, fournit la vidéo au lecteur HTML via `vitrineReview.setCapture` (provisoire) |
| `reviewAcceptFailed()` | échec d'acceptation native → message récupérable, prise reste provisionnelle |
| `nativeCaptureIsAccepted(scene, record)` (:251) | **synchronisation autorité native** : demande `nativeSceneState(scene)` ; si `status==='accepted'` et videoId correspond → promotion `captureRecords[key] = {...validated:true}` |
| `onReviewVideoReady()` / `onReviewVideoError()` | callbacks du lecteur HTML (vue.js) → libèrent l'overlay de transition |

### C.2 Natif (`MainActivity.kt`)

| Élément | Rôle |
|---|---|
| `notifyWebCaptureFinished(take, outcome, onConfirmed)` (:1637) | payload de capture → pont `receiveCapture` ; **navigation uniquement si le pont a retourné `true`** (confirmation réelle) |
| `resolveMediaTake(scene1Based, videoId, verifyIntegrity)` (:1597) | résolution de l'URI média : vérifie videoId (SHA-256 64 hex), session, `file.isFile`, `length > 0`, SHA-256 → `ResolvedMediaTake(canonical, length)` |
| `mediaUriForTake()` | construit `https://<host>/vitrine-media/<scene>/<sha>.mp4` (serveur média local 206/Range) |
| `AssetWebRequestHandler.kt` / `MediaTakeResponseBuilder` (:277) | serveur média local servant le MP4 au WebView |
| `returnToSandboxPreview(sceneIndex, take)` (:2023) | **point de bifurcation** : annule le compte à rebours, détache la caméra, cache l'overlay jusqu'à `onReviewVideoReady`/`onReviewVideoError` (timeout borné 20 s), puis `webView.evaluateJavascript("VitrineNativeCallback.goToScenePreview(sceneIndex)")` |
| `handleHostRequest` — `review.accept` (:2812) | validation native via `acceptScene` ; échec → `reviewAcceptFailed()` |
| `handleHostRequest` — `review.retake` (:2858) | invalidation native + réouverture de la caméra |

### C.3 Bifurcation et point d'indisponibilité

**Bifurcation** : dans `onRecordingFinished` (:1765 et :1849), après `notifyWebCaptureFinished` confirmé :

```kotlin
notifyWebCaptureFinished(take, "success") { navigateScene ->
    returnToSandboxPreview(navigateScene, take)   // ← navigation vers lecteur HTML
}
```

La destination est **`returnToSandboxPreview`** (lecteur HTML `previsualisation/vue.html`) alors que le circuit historique ouvrait **`openSceneReview`** (lecteur natif `VitrineMediaPlayer.playFile(File(take.filePath))`). `openSceneReview` et `VitrineMediaPlayer.playFile` restent présents et fonctionnels mais ne sont plus la destination normale après capture.

**Point où le fichier enregistré devient indisponible/illisible dans le circuit HTML** :
- La vidéo est servie au WebView par **l'URI média HTTPS** `https://<host>/vitrine-media/<scene>/<sha>.mp4`, résolue par `resolveMediaTake`.
- Cette chaîne dépend de : (1) le serveur média local, (2) le timeshift de navigation `goToScenePreview` → chargement de vue.html → `applyPendingReviewCapture` → `setCapture`, (3) le décodeur HTML + décodage de la première image, (4) l'overlay de transition masqué jusqu'à `onReviewVideoReady`/`onReviewVideoError`.
- Le fichier réel existe toujours (vérifié par `resolveMediaTake` : existence, taille > 0, SHA-256) ; **ce n'est pas CameraX qui échoue** — c'est la **chaîne de livraison HTTPS + décodage HTML** qui est fragile (timing d'ouverture, dépendance à l'URI, transition d'overlay, timeout de 20 s).
- **Diagnostic** : la vidéo n'apparaît pas car l'affichage dépend d'une URL média résolue après navigation, alors que le circuit historique lit directement le fichier local dès l'ouverture du review natif — sans serveur, sans URI, sans délai de transition.

**Conséquence** : deux circuits de prévisualisation coexistent (natif `openSceneReview` + HTML `previsualisation/vue.html`), avec des comportements différents. La mission V17.3 rétablit **un seul parcours** : le circuit natif historique, adapté visuellement au design V17.

---

## D. Circuit des questions/formulaires (V17 actuel)

```
questions-v10.js (champs q-nom, q-produit, q-prix, q-accroche, q-quartier, q-whatsapp, q-promo, q-fin)
  → suite.js (émission brute input.value ; contrôle vide .trim() sur copie)
  → collectRawAnswers() (valeurs brutes, pas de trim)
  → state.answers → persistQuestions() → saveResponses()
  → VitrineAndroid.saveResponses() (MainActivity :2654)
  → MockupResponseMapper.parseFromWebJson() (aliases, valeurs brutes conservées)
  → SessionLifecycleManager.updateResponses() (:2656, mainHandler.post)
  → buildVerifiedRenderInputs() (consomme la sauvegarde effective)
  → RealSessionGuard / TemplateJobAssembler → VitrineRenderEngine.renderPackage()
```

**Règles vérifiées** : une seule autorité (le natif), `sessionStorage` non-autorité, accents/apostrophes/espaces/WhatsApp/prix conservés, aucune mélange entre gabarits/créations, validations natives conservées.

---

## E. Plan de modification retenu (V17.3)

1. **Rétablir le circuit natif de prévisualisation** : dans `onRecordingFinished` (2 occurrences), `onConfirmed` → `openSceneReview(take.sceneIndex)` au lieu de `returnToSandboxPreview`. La confirmation `receiveCapture` (protection §5) est conservée.
2. **Adapter visuellement l'écran natif de review au design V17** : ajouter **QUITTER** (→ circuit sécurisé `closeActiveCreationAndExitToTemplates`) et **VOIR EN GRAND** (fullscreen du lecteur réel, sans 2e lecteur, sans perte de fichier). Le bouton RETOUR (←) existe déjà (`handleReviewBack`).
3. **Conserver** `returnToSandboxPreview` (non utilisé après réabranchement) et toutes les protections du protocole V17.
4. **Pont** : aucune modification de son autorité — la synchronisation de l'acceptation s'effectue via `nativeCaptureIsAccepted` (autorité native) au moment du montage.
5. **Ne pas toucher** : `CameraXSceneRecorder`, `RecordingCountdown`, `SessionLifecycleManager`, `VitrineMediaPlayer`, moteur de rendu, packages, bibliothèques musicales, Gradle, workflows.

**Résultat attendu** : un seul circuit de prévisualisation (natif historique), lisible immédiatement depuis le fichier réel, pour les 4 scènes et tous les gabarits (Commerce, Restauration, Beauté), avec la validation sous autorité native unique.

---

## F. Corrective V17.3.1 — fullscreen sans rupture de surface (runs #600 → #602)

### F.1 Erreur de compilation identifiée (run #600 — `52618901456`, commit `11817a9`)

`MainActivity.kt:2080` — `Unresolved reference 'startMargin'` dans
`toggleReviewFullscreen()` (bloc `revFullscreenOverlay.addView(...)`).
`startMargin` n'est pas une propriété assignable de `FrameLayout.LayoutParams`
dans cette version du SDK. **Correction** : pas de marge gauche (RTL) ; la
construction `revFullscreenOverlay` a été supprimée.

### F.2 Décision technique — agrandissement du conteneur, pas de déplacement

- `VitrineMediaPlayer.onSurfaceTextureDestroyed()` (≈:92) appelle
  `player?.clearVideoTextureView(textureView)` **sans re-attach automatique**.
- **Déplacer `revTextureView` entre parents** détruit la surface et interrompt
  le flux de lecture → **interdit**.
- **Implémentation retenue** (`toggleReviewFullscreen` / `hideReviewFullscreen`) :
  - **Agrandissement** : `revScrollView`, `revBody`, `revPlayerFrame`,
    `revTextureView` → `MATCH_PARENT` ; masquage de `revHeaderContainer`,
    `revFooterContainer`, titre, synthèse, ligne média, note de validation.
  - **Retour** : restauration des dimensions et de la visibilité.
  - **Même surface attachée, même lecteur, même fichier** ; aucun second
    lecteur, aucune `release`, aucune interruption.
  - `VitrineMediaPlayer.kt` **non modifié** (protégé).

### F.3 Circuit fullscreen (V17.3.1)

```
VOIR EN GRAND (revFullscreenBtn)
  → toggleReviewFullscreen()
      → agrandissement conteneurs + masquage UI
      → image + son + position lecture conservés (surface attachée)
RETOUR (backBtn)
  → hideReviewFullscreen()
      → restauration dimensions + visibilité
```

### F.4 Validation (run #602 — `52622733438`, commit `7101eee` — SUCCESS)

Compilation réussie (Kotlin app, moteur, Debug, FounderQA, Release), **JVM test
suites réussis** (historiques + 17 V17 + 6 V17.3), **3 APKs produits**
(Debug/FounderQA/Release), 9 artefacts. Émulation **skipped**
(`run_emulator:false`) — validation physique sur appareil **NOT TESTED**.

| Run | Commit | Conclusion |
|---|---|---|
| #600 `52618901456` | `11817a9` | FAILURE — `startMargin` |
| #601 `52621750173` | `8914fea` | FAILURE — assertions test reparenting obsolètes |
| #602 `52622733438` | `7101eee` | **SUCCESS** |
