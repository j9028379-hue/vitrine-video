# Réconciliation Lot 3 — référence caméra, revue et défilement

## Objet et limites

Cette note corrige la reconstruction de `openSceneReview` présente dans
`drafts/livraison-moteur-reception/camera-ins-source-v2/STUBS-ET-RECONSTRUCTION.md`.
La source de vérité est le `MainActivity.kt` du commit Git
`781b3b2667ae18704f0f1ceaa3ceb06646556b37`, dont le SHA-256 est
`d935d01f3f7dcec51b9b4ce039413e2d8455e06a6f35a9e0fbd09bf3725ef4f2`.
Le bytecode local `/tmp/vitrine-analysis/original-bytecode/` confirme notamment
`playFile(..., true, true, listener)`.

Le stub jadx de `openSceneReview` dans `MainActivity-ORIGINALE-source.java` est un
échec de décompilation, pas une méthode absente de la référence. La reconstruction
proposée dans la note (titres de revue du pack, dimensions et durée entières dans le
résumé) ne doit pas être utilisée : la méthode Kotlin complète est la référence.

## Comparaison méthode par méthode

| Méthode | Référence exacte | État de `CaptureActivity` delivery |
|---|---|---|
| `OverlayState` | `NONE`, `CAMERA`, `REVIEW`, `RENDERING`, `FINAL_PLAYER` | Les quatre états sont présents. |
| `buildCameraOverlay` | Badge de ratio local, texte fixe `9:16 · Micro ouvert` | Corrigé : `ratioBadge` est local et toujours visible ; le champ `camRatioBadge` et son conditionnement à `getMicrophoneActive()` ont été retirés. |
| `buildReviewOverlay` | TextureView, SeekBar, son, pause, REFAIRE et SUIVANT | Structure reprise ; les gardes de nullité delivery sont conservées. |
| `openSceneCamera` | Entrée CameraX et textes du guide | Les gardes de session/retake delivery restent nécessaires au protocole WebView. |
| `bindCameraPreview` | Callback CameraX direct | Les callbacks passent par les helpers delivery et le `Handler` principal ; ce n'est pas une copie littérale du corps Kotlin. |
| `onCameraActionClick` / `beginCameraRecording` | Countdown puis `startRecording` avec libellés ON FILME / ANNULER | Ordre et libellés repris ; le contrôle du dossier et les catches delivery restent. |
| `onRecordingFinished` | `onSceneRecordingCompleted` → `unbind` → `openSceneReview` | Ordre repris dans le callback principal, avec gardes de cycle de vie et gestion d'erreur delivery. Aucun crash n'est déclaré corrigé sans exécution Android. |
| `openSceneReview` | Prise relue, `guideAudioPlayer.stopAndReset()`, `unbind`, REVIEW, puis `playFile(loop=true, autoPlay=true)` | Les paramètres de lecture et les libellés de la référence sont présents. `currentTake` et le retour `finishWithTake` sont des adaptations du protocole delivery ; l'audio de guide n'est pas dupliqué dans cette activité. |
| `handleReviewBack`, `onRetakeCurrentScene`, `onAcceptCurrentScene` | Retour au guide, refaire, accepter | Le protocole de résultat delivery est conservé ; il ne faut pas les remplacer par les appels `MainActivity` sans adapter le pont Web. |

La source Kotlin du projet principal (`MainActivity.kt`) et les activités du projet
WebView delivery ne sont pas interchangeables : le workflow `delivery-motor.yml`
compile `CaptureActivity.java`, `DeliveryMainActivity.java` et le manifeste sous
`drafts/livraison-moteur-reception/android/webview/`.

## Décision sur `.vv-scroll` / `.vv-scrolling`

L'affirmation « aucune règle CSS n'utilise `.vv-scrolling` » est fausse dans l'arbre
actuel. La règle existe dans `assets/touch.css` et supprime ombres/filtres et met les
animations en pause pendant le défilement. Le toggle du bridge et cette règle sont
donc un couple actif, pas un toggle sans effet.

La décision de cette passe est de conserver ce couple au lieu de supprimer une
optimisation existante. Cela ne prouve pas T3 : les balayages sur téléphone restent
à tester. En outre, le delivery charge `livraison-moteur-adapter.js` et
`livraison-moteur-native.js`, pas le bridge V17 ; modifier uniquement ce bridge ne
valide pas le défilement du WebView delivery.

## Dimensions réservées

Les attributs/Propriétés ont été ajoutés dans les copies delivery, V17 et archive :

- welcome : `1420×1007` ; portrait abonnement : `302×410` ;
- cartes formats : `760×428` ; en-têtes formats : `841×198` commerce, `831×201` restauration ;
- hero : `900×620` ; secteurs : `900×450` ; spécialités/photographies beautés : `900×520` ;
- présentations : `800×533` ; en-tête pass : `841×198` ; logo SVG : `580×290`.

Les images déjà déclarées dans `pays/pays.js` (`36×27`) sont inchangées. Les
empreintes des huit fichiers HTML/JS delivery modifiés ont été recalculées dans
`SOURCE_MANIFEST.sha256`.

## Preuves et statut

Contrôles statiques possibles sans appareil : syntaxe JavaScript, présence des
dimensions, cohérence des trois copies, fusion des assets et `verify_frozen_inputs.py`.
Aucun APK, émulateur, `adb` ou téléphone n'a été utilisé dans cette passe. T1 à T6
restent donc non validés, notamment l'absence de crash, le défilement et les débits.
