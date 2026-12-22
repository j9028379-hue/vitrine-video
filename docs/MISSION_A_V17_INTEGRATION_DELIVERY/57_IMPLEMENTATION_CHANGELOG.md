# 57 — Journal d’implémentation Mission B

**Mission :** Mission B — raccordement V17 WebView ↔ Android candidat  
**Date :** 2026-11-25  
**Branche :** `arena/dd66abee-vitrine-video`  
**Point de départ de l’implémentation :** `826d366` — `feat: connect V17 native capture and web result`  
**Statut de preuve :** `CURRENT_SOURCE_PROOF` / `ANDROID_DEVICE_UNPROVEN`

## Résumé

La chaîne source V17 est maintenant raccordée à la frontière Android existante. Le raccordement reste un **candidat non validé sur appareil** : aucune compilation Kotlin/Gradle, installation APK, permission CameraX, lecture `content://` dans WebView ou montage Media3 n’a été observé dans cet environnement.

Le périmètre conservé est celui de la Mission A :

- le WebView charge les pages officielles V17;
- Android est l’unique propriétaire de CameraX, de la revue native et du montage Media3;
- le résultat final est rendu par `resultat/index.html`, `#video-frame` et `#video`;
- `VitrineMediaPlayer` ne sert qu’à la revue des prises;
- les identités `creationId`, `videoId`, `requestId` et `operationId` ne sont pas interchangeables;
- les réponses, prises et identités sont conservées sur échec de rendu;
- le paiement et les entitlements restent locaux et `TEST_ONLY`.

## Changements réalisés

### 1. Navigation et caméra

Le premier bouton de `scenes/guide.html` ne demande pas la caméra. Il navigue uniquement vers `avant-tournage/parle-fort.html`. Le bouton `#film-intro-start` de Parle fort émet ensuite `camera.open` avec un `requestId` corrélé.

La séquence source est donc :

```text
Guide de scène
  -> Parle fort
  -> android-v17-bridge.requestCapture(scene)
  -> camera.open
  -> MainActivity.processHostCameraRequest
  -> openSceneCamera
  -> CameraXSceneRecorder
```

La caméra réelle, les permissions et les quatre prises restent sous la responsabilité native. Aucune prise simulée ou vidéo d’exemple ne peut être retournée comme prise commerciale.

### 2. Revue et montage

- `PreviewView`/CameraX sont utilisés pour la capture;
- `TextureView` et `VitrineMediaPlayer` restent attachés à l’overlay de revue;
- le montage est lancé après validation séquentielle des quatre prises;
- `VitrineRenderEngine` et `PostRenderVerifier` doivent réussir avant la publication privée;
- un échec appelle `SessionLifecycleManager.onRenderFailed()` et conserve session, réponses et prises;
- une réussite vérifiée clôt la session de capture, conserve le MP4 privé et fournit le `completedCreationId` avant que la session suivante ne soit ouverte.

### 3. Résultat final WebView-only

Le chemin final est :

```text
Media3/PostRenderVerifier
  -> MP4 app-private vérifié
  -> FileProvider content://
  -> MainActivity.showFinalResult
  -> VitrineNativeCallback.showFinalResult
  -> android-v17-bridge.showFinalResult
  -> resultat/resultat.js
  -> #video-frame / #video
```

Le lecteur natif final a été retiré de `MainActivity`. Il ne reste pas de `FINAL_PLAYER`, `finalOverlay`, `finTextureView` ou `buildFinalOverlay`. Le `TextureView` restant est `revTextureView`, exclusivement destiné à la revue.

`resultat.css` garde la géométrie responsive du conteneur et `object-fit: contain`. `resultat.js` vérifie `loadeddata` et les dimensions intrinsèques du média, mais ne remplace pas le ratio CSS de `#video-frame` par le ratio du MP4.

### 4. Séparation des identités

| Identité | Propriétaire / usage | Règle implémentée |
|---|---|---|
| `creationId` | Session de création | UUID de la session. Après Media3 vérifié, le `completedCreationId` est propagé avant le reset vers une nouvelle session. |
| `videoId` | Prise ou résultat final | Pour le résultat final, UUID déterministe dérivé de `outputCreationId(source)` avec le namespace textuel `:final`; il est distinct de `creationId`. Les prises utilisent une identité `capture-...` propre à la création. |
| `requestId` | Tentative de frontière Web ↔ Android | Généré par le bridge pour caméra, rendu, sortie et paiement; il est réémis dans le callback et protégé par un cache terminal borné. |
| `operationId` | Opération de sortie ou simulation commerciale | Généré par Android pour save/share et pour le paiement local de test; il est distinct de `requestId` et de `videoId`. |

Les callbacks `receiveRender`, `receiveAction`, `receivePayment`, les notifications de sortie, la réouverture du résultat et la restauration des prises portent les champs appropriés. La restauration rejette une prise dont `creationId` est invalide ou différent de la création sauvegardée.

### 5. Sorties et paiement

`export.save` et `share.whatsapp` restent des actions explicites. Les réservations du `LocalTestEntitlementStore` sont corrélées à `operationId` et au `videoId` final. Une copie MediaStore est considérée comme réussie uniquement après vérification; un chooser sans composant choisi reste `share_unknown` et ne devient pas un succès.

`payment.request` ne fonctionne que dans le build candidat/debuggable et renvoie `testOnly: true`. Son `operationId` est séparé de celui des sorties et est journalisé localement. Aucun prestataire, entitlement serveur, carte ou paiement production n’est implémenté.

### 6. Formulaire et Commerce T4

Les champs HTML optionnels sont dérivés de `item.required`; un champ optionnel peut donc rester vide. Le mapper Kotlin ne fabrique jamais `COMMERCE-T4.fin`. Le schéma de package ZIP le déclare encore requis : le rendu T4 doit donc rester bloqué tant que le schéma et le formulaire ne convergent pas, ou faire l’objet d’une décision explicite.

## Fichiers principaux

- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt`
- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js`
- `vitrine-video-app/src/main/assets/mockup/v17/resultat/index.html`
- `vitrine-video-app/src/main/assets/mockup/v17/resultat/resultat.js`
- `vitrine-video-app/src/main/assets/mockup/v17/resultat/resultat.css`
- `vitrine-video-app/src/main/assets/mockup/v17/suite/suite.js`
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt`
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/player/VitrineMediaPlayer.kt`
- `tools/test_v17_phase2.js`

## Vérifications exécutées

Les commandes source suivantes ont réussi après le raccordement :

```text
node --check vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js
node tools/test_v17_phase1.js
node tools/test_v17_phase2.js
node tools/test_v10_native_flow.js
node tools/test_lot17_preview_routes.js
./gradlew :vitrine-video-app:testCandidateUnitTest --no-daemon   # échec avant compilation : aucun JDK
 git diff --check
```

Résultats :

- contrat original Lot 17 : PASS;
- contrat Mission B phase 2 : PASS;
- flux natif visible simulé/JSDOM : PASS;
- routes de prévisualisation : PASS 29/29;
- contrôle de diff : PASS;
- Gradle : **non exécuté**, car `JAVA_HOME` et `java` sont absents.

## Limite de preuve

Ce journal décrit le code présent et les tests source/JSDOM. Il ne constitue pas une preuve Android. Le statut reste `ANDROID_DEVICE_UNPROVEN` jusqu’à compilation, installation, parcours CameraX réel, quatre prises, montage Media3, exposition `content://`, lecture WebView de `#video`, mesures de géométrie et observation des callbacks sur un appareil ou émulateur autorisé.
