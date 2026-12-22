# 59 — Matrice de preuves Mission B

**Date :** 2026-11-25  
**Branche :** `arena/dd66abee-vitrine-video`  
**HEAD documentaire de référence :** `826d366` plus les durcissements d’identité décrits dans le journal 57  
**Règle :** une preuve source ou JSDOM ne devient jamais une preuve Android.

## Légende

- `PASS_SOURCE` : invariant présent et vérifié par inspection/test source;
- `PASS_JSDOM` : parcours exercé dans JSDOM, sans appareil;
- `CURRENT_SOURCE_PROOF` : présence statique seulement;
- `ANDROID_DEVICE_UNPROVEN` : aucune observation WebView/CameraX/Media3 sur Android;
- `NOT_RUN` : protocole non exécuté;
- `PRODUCTION_UNPROVEN` : aucune preuve de service ou paiement production.

## Matrice

| ID | Exigence | Preuve disponible | Statut | Ce qui manque |
|---|---|---|---|---|
| B-01 | Guide de scène → Parle fort avant la caméra | `android-v17-bridge.js`, `test_v17_phase2.js` | `PASS_SOURCE` + `PASS_JSDOM` | Trace sur WebView Android |
| B-02 | `Parle fort` est l’entrée `camera.open` | bridge, `MainActivity.processHostCameraRequest` | `PASS_SOURCE` | Permission et ouverture CameraX réelles |
| B-03 | Quatre prises CameraX réelles, dans l’ordre | progression native et garde de session | `CURRENT_SOURCE_PROOF` | Quatre enregistrements observés sur appareil |
| B-04 | Revue native des prises | `revTextureView`, `VitrineMediaPlayer` | `PASS_SOURCE` | Lecture Media3 de quatre fichiers réels |
| B-05 | Validation séquentielle et montage après quatre scènes | `CaptureProgressionStateMachine`, `requestRender` | `CURRENT_SOURCE_PROOF` | Parcours nominal et retry sur appareil |
| B-06 | Echec de rendu conserve session/réponses/prises | `onRenderFailed`, checkpoint et bridge restore | `CURRENT_SOURCE_PROOF` | Injection d’échec puis redémarrage observé |
| B-07 | Media3 + post-vérification avant résultat | `VitrineRenderEngine`, `PostRenderVerifier`, `onRenderSucceededAndVerified` | `CURRENT_SOURCE_PROOF` | Build, codec, hash et rapport observés |
| B-08 | Résultat final uniquement dans HTML officiel | `resultat/index.html`, `#video-frame`, `#video`, suppression du lecteur final natif | `PASS_SOURCE` | Installation et affichage réel |
| B-09 | URI privée `content://` lisible par WebView | `FileProvider`, `showFinalResult`, `video.src` | `CURRENT_SOURCE_PROOF` | `loadeddata`, dimensions et lecture sur Android |
| B-10 | Conteneur responsive indépendant du MP4 | `resultat.css`, absence de mutation `aspectRatio` | `PASS_SOURCE` | Mesures portrait/paysage/insets |
| B-11 | `object-fit: contain` sans déformation | CSS officielle et test phase 2 | `PASS_SOURCE` | Rects CSS et intrinsèques sur appareil |
| B-12 | `creationId` distinct de `videoId` | `completedCreationId`, `outputCreationId`, `outputVideoId`, callbacks | `PASS_SOURCE` + `PASS_JSDOM` | Compilation Kotlin et trace native |
| B-13 | `requestId` corrèle chaque tentative | bridge/native host cache | `PASS_SOURCE` + `PASS_JSDOM` | Duplicats, retry et process death |
| B-14 | `operationId` distinct pour sortie et paiement | réservations output, paiement test-only, callbacks | `PASS_SOURCE` + `PASS_JSDOM` | Chooser, MediaStore et ledger observés |
| B-15 | Restauration rejette une prise d’une autre création | vérification `creationId` dans bridge | `PASS_SOURCE` + `PASS_JSDOM` | Restauration réelle après arrêt du processus |
| B-16 | T4 ne fabrique jamais `fin` | `AppCaptureContract.kt`, assertion phase 2 | `PASS_SOURCE` | Décision/schéma de package cohérent |
| B-17 | Paiement et entitlements `TEST_ONLY` | `LocalTestEntitlementStore`, `testOnly: true` | `PASS_SOURCE` | Aucun paiement production à démontrer dans Mission B |
| B-18 | Share inconnu non converti en succès | `share_unknown`, timeout/chooser callback | `CURRENT_SOURCE_PROOF` | Résultat inconnu testé sur appareil |
| B-19 | Reprise système sur Résultat sans flèche visuelle | page sans bouton retour + callback Android | `PASS_SOURCE` | Comportement système réel et décision UX |
| B-20 | Build/installable candidate | Gradle configuration présente | `NOT_RUN` | JDK, SDK, APK, installation et tests instrumentés |

## Commandes source réussies

```text
node --check vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js
node --check vitrine-video-app/src/main/assets/mockup/v17/resultat/resultat.js
node tools/test_v17_phase1.js
node tools/test_v17_phase2.js
node tools/test_v10_native_flow.js
node tools/test_lot17_preview_routes.js
 git diff --check
```

Les résultats observés sont respectivement : syntaxe PASS, syntaxe PASS, contrat Lot 17 PASS, contrat Mission B PASS, flux JSDOM PASS, routes PASS 29/29 et diff propre.

L’essai Gradle suivant n’a pas atteint la compilation :

```text
./gradlew :vitrine-video-app:testCandidateUnitTest --no-daemon
```

Erreur : `JAVA_HOME is not set and no 'java' command could be found in your PATH`.

## Ce que la matrice n’autorise pas à conclure

Cette livraison ne permet pas de conclure que :

- CameraX a obtenu les permissions ou enregistré une vidéo;
- Media3 a encodé ou vérifié un MP4 sur appareil;
- le renderer WebView a lu une URI `content://`;
- `loadeddata` et les dimensions intrinsèques sont corrects sur un terminal;
- les insets, rotation et clavier conservent la géométrie;
- MediaStore, FileProvider, chooser ou paiement ont fonctionné;
- une reprise après process death est durable;
- le paiement production ou un entitlement serveur existe.

Le verdict global est **`ANDROID_DEVICE_UNPROVEN`**, avec **`PRODUCTION_UNPROVEN`** pour le commerce et le paiement.
