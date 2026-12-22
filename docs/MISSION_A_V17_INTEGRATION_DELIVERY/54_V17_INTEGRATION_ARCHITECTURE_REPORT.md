# 54 — Rapport d’architecture et d’intégration V17

**Mission :** Mission A — cartographie technique des points d’intégration V17
**Date d’audit :** 2026-11-25
**Branche :** `arena/dd66abee-vitrine-video`
**HEAD audité :** `a80267d` — `fix: open Lot 17 inspection from preview root`
**Base :** `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f`
**Statut :** **ANALYSE DOCUMENTAIRE A.1 — AUCUN RACCORDEMENT COMMENCÉ**

**Révision par rapport à `ed0c240` :** corrections de contrat demandées par le fondateur; les fichiers initiaux restent dans l’historique Git.

## Résumé exécutif

Cette livraison cartographie les 29 routes V17, la frontière WebView/Android, le formulaire, CameraX, la revue Media3, le moteur de montage Media3, la progression, le résultat privé et les parcours commerciaux simulés. Elle propose également un contrat Web ↔ Android et une conception pour insérer le MP4 final dans la zone vidéo existante.

Aucun Kotlin, Java, JavaScript applicatif, HTML/CSS de production, JSON de package, ZIP, média, configuration de production, service Cloudflare ou paiement n’a été modifié pour cette mission. Aucun APK, build Android, émulateur, appareil, CameraX, Media3, lecture `content://`, FileProvider, MediaStore, chooser, paiement réel ou déploiement n’a été exécuté. Une classe ou une méthode trouvée dans le checkout est donc une **preuve de source**, pas une preuve d’intégration.

Les livrables machine-readable sont dans [`docs/MISSION_A_V17_INTEGRATION_DELIVERY/`](./) :

- [`51_V17_INTEGRATION_POINT_MAP.json`](./51_V17_INTEGRATION_POINT_MAP.json) — route map complète et graphe d’appel;
- [`52_V17_WEB_ANDROID_CONTRACT_PROPOSAL.json`](./52_V17_WEB_ANDROID_CONTRACT_PROPOSAL.json) — contrat proposé, idempotence et erreurs;
- [`53_FINAL_VIDEO_VIEWPORT_DESIGN.json`](./53_FINAL_VIDEO_VIEWPORT_DESIGN.json) — insertion MP4 et géométrie du viewport existant;
- [`54_V17_INTEGRATION_ARCHITECTURE_REPORT.md`](./54_V17_INTEGRATION_ARCHITECTURE_REPORT.md) — ce rapport;
- [`55_INTEGRATION_APPROVAL_MATRIX.csv`](./55_INTEGRATION_APPROVAL_MATRIX.csv) — approbations et preuves attendues.
- [`56_MISSION_A_1_REVISION_SUMMARY.md`](./56_MISSION_A_1_REVISION_SUMMARY.md) — résumé des corrections A.1 et des points encore en attente.

## 1. Niveaux de preuve obligatoires

| Marqueur | Interprétation |
|---|---|
| `CURRENT_SOURCE_PROOF` | Fichier, symbole, route ou appel statiquement présent dans le checkout courant. Cela ne signifie pas qu’il a été exécuté. |
| `CONTRACT_ONLY` | Contrat, catalogue ou règle décrite; aucune exécution n’est déduite. |
| `ANDROID_DEVICE_UNPROVEN` / `NOT_VERIFIED` | WebView, CameraX, Media3, insets, URI, stockage ou callback non observé sur appareil. |
| `PRODUCTION_UNPROVEN` | Aucun paiement réel, entitlement serveur, déploiement ou livraison externe n’est démontré. |
| `NOT_FOUND` | La preuve demandée est absente ou inaccessible; elle n’est pas remplacée par une supposition. |
| `UNKNOWN` | La source statique ne permet pas de conclure. |
| `REQUIRES_DESIGN_DECISION` | Une décision du fondateur est requise avant d’implémenter. |

La référence Drive fournie pour les captures, `1ebo97uf4-LiF1xlIH0VofmseIQap-uBZ`, a renvoyé **404 File not found**. Elle est `NOT_FOUND`, n’a pas été consultée et n’est pas utilisée comme preuve visuelle. Le dossier Drive `1DHnScAdsmPoJHd3hDXHQvPlams6CA1Y_` est accessible par métadonnées, mais sa description indique un dossier de travail versionné et non une référence finale approuvée. Le plan officiel v1.7 (`1wrAPrTyWqviQWNuIgfQzwHOpbCcVvfoFapOiZq1RsBE`) est conservé comme référence fonctionnelle de travail, avec ses limites de simulation.

## 1.1 Référence visuelle alternative vérifiée

L’archive PNG alternative fournie par le fondateur est accessible :

- `VITRINE-VIDEO-CAPTURES-STYLE-v1.7.zip`;
- Drive ID `1pvlcOLa3xsO33NlCw0Jz3_3soh3jHkcb`;
- taille `7 639 669` octets;
- 74 PNG, 37 FR et 37 EN;
- URL : `https://drive.google.com/file/d/1pvlcOLa3xsO33NlCw0Jz3_3soh3jHkcb/view?usp=drivesdk`.

Les entrées FR consultées sont `FR/21-avant-tournage-parle-fort.png`, `FR/22-scenes-guide.png` et `FR/32-34-resultat-apercu.png`. Elles confirment trois points documentaires :

1. **Parle fort** est un écran distinct avec son propre bouton « Commencer à filmer »;
2. le **guide de scène** possède un bouton « Commencer à filmer » distinct et affiche une vidéo d’exemple;
3. la composition **Résultat** consultée ne comporte pas de flèche retour visuelle, tout en conservant le lecteur, les crédits et les actions de sortie.

Cette archive est une référence visuelle complémentaire, pas une preuve de lecture Android, de CameraX, de Media3 ou de paiement. Le PDF de captures avec l’ID `1ebo97uf4-LiF1xlIH0VofmseIQap-uBZ` reste `NOT_FOUND` (404) et n’a pas été consulté.

## 2. Les deux entrées à ne pas confondre

### Preview navigateur

`http://127.0.0.1:4186/` redirige vers `/inspection/index.html`. Le test existant passe `29/29` routes et le shell de revue. Cette page charge le catalogue, les inventaires audio/ressources et les pages dans une iframe. Elle peut enregistrer les événements Web, mais elle ne possède ni `VitrineAndroid`, ni CameraX, ni Media3 natif. Elle ne peut donc pas prouver un export, une URI privée ou un paiement.

### Entrée Android WebView

`MainActivity.onCreate` installe le `WebView`, `SessionLifecycleManager`, `CameraXSceneRecorder`, `VitrineMediaPlayer`, les overlays et les stores. `AssetWebViewClient.ENTRY_URL` est :

```text
https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?ecran=langue&lang=fr
```

Le client sert l’arbre `/mockup/v17/**`, injecte `android-v17-bridge.js` après `onPageFinished` et filtre l’hôte/les chemins. `v17/index.html` est une entrée historique audio/directe de la maquette; elle n’est ni le shell d’inspection, ni une preuve de l’entrée Android.

## 3. Les 29 routes et leurs frontières

La matrice complète est dans `51_V17_INTEGRATION_POINT_MAP.json`. Elle conserve pour chaque route l’ID, le chemin, les dimensions, les contrôles, les sorties, les ressources, la qualification de disponibilité, l’événement Web, le boundary natif et le niveau de preuve du catalogue. Les familles sont :

- **Web uniquement :** langue, introduction, secteurs, présentations, formats, spécialités, aperçu du modèle et routes audio;
- **formulaire :** `s-questions`, avec `saveResponses` comme frontière de persistance;
- **caméra/revue :** `s-film-intro` puis `s-capture`;
- **montage :** `s-loading`, rendu réel déclenché après les quatre scènes validées;
- **résultat :** `s-result`, dont les alias Express/Pro réutilisent la même page;
- **commercial test-only :** abonnement, pays, Pass, activation, expiration et paiement local;
- **récupération :** échec et absence de réseau.

Les alias sont importants : `s-splash` est le boot de `s-lang`; `s-abo-choix` et `s-payer` pointent vers la famille Pass; `s-result-express` et `s-result-pro` pointent vers `s-result`; `s-fin-abo` adapte l’écran `expire`. Un alias ne doit pas devenir un second moteur vidéo ou un second contrat natif.

## 4. Graphe d’appel Web ↔ Android

```text
V17 HTML page
  -> CustomEvent vitrine:* / bridge route dispatcher
  -> android-v17-bridge.js
  -> VitrineAndroid.handleHostRequest(JSON, version=1)
  -> MainActivity.processHostRequest
       camera.open     -> openSceneCamera -> CameraXSceneRecorder
       render.prepare  -> verified session -> VitrineRenderEngine.renderPackage
       share.whatsapp  -> explicit share boundary
       export.save     -> explicit save boundary
       payment.request -> LocalTestEntitlementStore (test only)

native terminal callback
  -> window.vitrineParcours.receiveCapture/receiveRender/receiveAction/receivePayment
  -> page state / result page
```

Le formulaire suit une branche complémentaire :

```text
suite/index.html
  -> bridge.persistQuestions / VitrineAndroid.saveResponses(JSON string)
  -> MockupResponseMapper.parseFromWebJson
  -> SessionLifecycleManager.updateResponses
  -> TemplateJobAssembler.validateResponses(package schema)
```

Les libellés et champs HTML ne doivent jamais être traités comme le contrat du package. Le mapper et le schéma doivent converger avant toute Mission B.

## 4.1 Parcours explicite « Guide de scène → Parle fort → CameraX »

La référence visuelle et le contrat A.1 imposent deux boutons distincts. Aucun chemin direct du premier bouton vers `camera.open` ne doit être considéré comme le parcours approuvé :

```text
s-capture / scenes/guide.html
  #flow-start
  -> vitrine:scene-action { action: "start-filming", scene, format, specialty, language }
  -> navigation seule vers s-film-intro

s-film-intro / avant-tournage/parle-fort.html
  #film-intro-start
  -> vitrine:avant-tournage-action { screen: "parle-fort", action: "start", language }
  -> android-v17-bridge.requestCapture(scene)
  -> emitHostRequest("camera.open", payload avec requestId)

MainActivity
  -> VitrineJsBridge.handleHostRequest
  -> processHostCameraRequest
  -> openSceneCamera(scene - 1)
  -> CameraXSceneRecorder.bindPreview / permissions
  -> onCameraActionClick -> beginCameraRecording -> startRecording
```

Les fichiers et méthodes sont donc :

- guide : `vitrine-video-app/src/main/assets/mockup/v17/scenes/guide.html`, `guide.js`, bouton `#flow-start`, événement `vitrine:scene-action`;
- Parle fort : `vitrine-video-app/src/main/assets/mockup/v17/avant-tournage/parle-fort.html`, `avant-tournage.js`, bouton `#film-intro-start`, événement `vitrine:avant-tournage-action`;
- bridge : `android-v17-bridge.js`, branche `dispatchRoute`, `requestCapture`, `emitHostRequest('camera.open')`;
- natif : `MainActivity.processHostCameraRequest`, `openSceneCamera`, `onCameraActionClick`, `beginCameraRecording`;
- capture : `CameraXSceneRecorder.bindPreview/startRecording`.

**Écart de source conservé et signalé :** le checkout actuel traite encore `vitrine:scene-action` `start-filming` dans `dispatchRoute` par un `requestCapture` direct. A.1 ne modifie pas ce code; elle le classe `SOURCE_GAP / REQUIRES_DESIGN_DECISION`. Le premier bouton ne doit donc pas être documenté comme déclenchant CameraX tant que cette correction de parcours n’est pas autorisée et implémentée.

## 5. Capture CameraX et revue de scène

`CameraXSceneRecorder` est l’unique propriétaire de la capture réelle connue. La source expose `bindPreview` et `startRecording`; elle finalise un MP4 dans le dossier privé de la session, vérifie la présence/le format, sonde les métadonnées, calcule un SHA-256 et renvoie un `CapturedSceneTake`. Le chemin est donc cohérent avec une prise réelle, mais la permission, le micro, la finalisation, la rotation, les dimensions portrait et la disponibilité de l’appareil sont `ANDROID_DEVICE_UNPROVEN`.

`SessionLifecycleManager` sépare :

1. une prise enregistrée mais encore pending;
2. l’acceptation explicite de la scène par le commerçant;
3. une scène validée et éligible au montage.

`retakeScene` invalide la seule scène ciblée et préserve les autres prises, les réponses et le `creationId`. Une prise synthétique, un hash déjà consommé, un fichier hors session ou un ID de capture inattendu ne doit pas atteindre le moteur.

`VitrineMediaPlayer.playFile` est le lecteur natif de revue. Il ne doit pas être confondu avec la vidéo pédagogique de `scenes/guide.html`, ni avec le lecteur final de la page `resultat`. La source impose l’exclusivité pratique entre l’audio du guide et la revue; la lecture Android réelle reste à tester.

## 6. Montage Media3 et anneau circulaire

Après la quatrième scène acceptée, le bridge émet `render.prepare` avec quatre `videoId`. `MainActivity.processHostRenderRequest` compare ces IDs à `actualCaptureVideoIds()` et refuse toute divergence. La chaîne source est :

```text
buildVerifiedRenderInputs
  -> RealSessionGuard
  -> TemplateJobAssembler.assemble
  -> UniversalJsonInterpreter / RenderPlan
  -> PreFlightValidator
  -> catalogue musique + réservation de rotation
  -> PCM / audio ducking
  -> Media3RenderPipeline.execute (standard ou layered)
  -> PostRenderVerifier.verifyAndBuildReport
  -> Film.mp4 + resultat.json + controle.json
```

Le moteur ne commit la rotation musicale qu’après la vérification et le placement final. Les plans layered conservent les lanes simultanées; cela ne prouve pas qu’un appareil donné peut décoder la composition. `PostRenderVerifier` doit être la condition de succès, jamais la seule existence d’un fichier.

L’anneau existant est `RenderProgressRingView` dans l’overlay de montage. `RenderListener.onProgress` l’alimente; `-1` représente l’indéterminé et les valeurs visibles sont plafonnées à `99` jusqu’au terminal. Aucun pourcentage JavaScript, de serveur ou d’inspection ne doit être vendu comme progression réelle. Aucun essai Android n’a confirmé la cadence, les valeurs ou l’état indéterminé.

## 7. MP4 final dans la zone vidéo existante

### Principe approuvé

Le lecteur final privilégié est le lecteur HTML existant : `resultat/index.html`, `#video-frame`, `#video`, `resultat.js` et `resultat.css`. Le `TextureView` de `MainActivity.buildFinalOverlay` ne doit pas être activé comme second lecteur final. `VitrineMediaPlayer` reste le lecteur natif de revue des scènes, dans son rôle actuel.

Le chemin source est :

1. succès Media3 + `PostRenderVerifier`;
2. conservation de `filesDir/vitrine_exports/<creationId>/Film.mp4` et du pointeur `LatestPrivateVideoStore`;
3. `MainActivity.showFinalPlayer` crée la référence privée `content://` via `FileProvider` et appelle `VitrineNativeCallback.showFinalResult`;
4. `android-v17-bridge.showFinalResult` valide URI, `videoId` et durée, écrit le résultat en `sessionStorage` puis ouvre `resultat/index.html`;
5. `resultat.js.setState/setRenderResult` transmet l’URI à l’élément existant `#video`;
6. la vidéo devient utilisable après `loadeddata`;
7. les actions crédits/partage/enregistrement/recommencer restent dans la composition approuvée.

Une preuve Android est **obligatoire avant l’approbation finale** : elle doit démontrer que le MP4 privé est réellement lisible dans WebView, que `loadeddata` arrive, que `videoWidth/videoHeight` sont disponibles et que les mêmes `creationId`/`videoId` restent attachés. Cette preuve n’a pas été exécutée dans A.1.

### Géométrie : conteneur versus média

La règle corrigée est stricte :

- **rapport du conteneur `#video-frame` :** déterminé par les règles responsive approuvées de la maquette et par l’état du viewport; il ne doit pas être réécrit par les dimensions intrinsèques du MP4;
- **rapport du MP4 :** fourni par `video.videoWidth/video.videoHeight` après chargement, ou contrôlé par le `RenderReport`; il sert à calculer le rectangle du média à l’intérieur du cadre;
- **ajustement :** `object-fit: contain`, donc letterboxing éventuel dans le cadre, sans étirement, découpe ou remplissage forcé;
- **composition :** crédits, textes, header et boutons ne bougent pas parce qu’une vidéo est chargée;
- **profils :** petit téléphone portrait, grand téléphone portrait, petit paysage et grand paysage restent gouvernés par les media queries/layout rules de `resultat.css`.

Le checkout actuel contient dans `resultat.js` une affectation de `#video-frame.style.aspectRatio` lors de `loadeddata`. Cette mutation est précisément la divergence identifiée par A.1 : elle n’est pas une règle du contrat révisé. Aucun code n’est modifié dans cette mission, mais une future implémentation ne doit pas laisser les dimensions du MP4 redéfinir arbitrairement le cadre validé.

### Flèche retour et retour système

La référence v1.7 consultée ne comporte pas de flèche retour sur Résultat. La flèche `.back[data-action="back"]` actuellement présente dans le HTML du checkout et le mapping `s-result -> secteurs` de `handleAndroidBack` sont donc une **divergence de source non approuvée**, pas une surface à préserver et pas une destination autorisée par A.1.

Le retour système Android est un sujet séparé : il doit respecter la protection de la création et du résultat, préserver `creationId`/`videoId`, ne pas supprimer le MP4 privé et ne pas inventer un retour vers secteurs. Sa destination exacte reste à arbitrer contre v1.7; elle est `REQUIRES_DESIGN_DECISION`.

## 8. Packages, formulaires et inventaires médias

Le catalogue inspecté contient **19 IDs applicatifs** et **11 ZIP physiques**. Les variantes de spécialité Beauty T1/T2/T4 sont des alias vers l’archive de leur famille et ne doivent pas être comptées comme neuf archives supplémentaires. Le repository de packages et les manifestes sont des preuves de source; `ensureLoaded` n’a pas été exécuté dans cette mission.

Inventaire statique retenu : **134 MP3**, **431 fichiers statiques**, **49 MP4 pédagogiques**, **49 WebM pédagogiques**. Les MP4/WebM de guide et d’exemple ne sont jamais des prises commerçant et ne doivent pas alimenter le résultat final. Le build Android candidat exclut déjà les WebM du payload; cela ne constitue pas un test de décodage.

Point bloquant : Commerce T4 présente une divergence entre l’intention du mapper pour `fin` et la requiredness déclarée par le schéma/package. Cette divergence doit être résolue par un test de contrat ou une décision du fondateur; elle ne doit pas être masquée par une valeur vide.

## 9. Identité, persistance et reprise

`SessionLifecycleManager` possède le `creationId`, les réponses, les prises, la progression, les IDs/sha consommés et l’état de reprise. Les checkpoints d’UI ne doivent pas restaurer une caméra en enregistrement ni un lecteur actif : ils restaurent une route/une scène sûre. La restauration complète doit être validée avant de remplacer l’état Web vivant.

Un succès exige un MP4 existant, non vide, vérifié et placé dans un emplacement privé durable. `onRenderSucceededAndVerified` clôture la création, marque les hashes consommés, supprime les prises temporaires et prépare une nouvelle session; il ne doit pas supprimer le MP4 final. Un échec appelle `onRenderFailed`, garde le même `creationId`, les réponses et les prises pour retry.

La règle fonctionnelle à préserver est : **même création, même vidéo, même résultat** pendant le résultat, le pays, le Pass, l’activation, l’échec et le retour. Seul le bouton explicite « recommencer une nouvelle publicité » crée une nouvelle session. Le process death, la rotation, le readback FileProvider, la reprise d’une opération de chooser et la persistance durable d’une opération inconnue restent `NOT_VERIFIED`/`UNKNOWN`.

## 9.1 Identité complète dans chaque échange de la même création

La proposition A.1 distingue trois niveaux : `creationId` identifie la création/session, `videoId` identifie une prise ou le MP4 final à l’intérieur de cette création, et `requestId` identifie une tentative d’opération. Un `videoId` seul ne remplace jamais l’identité complète.

Les échanges documentés dans le contrat 52 portent explicitement ces identifiants :

- succès du montage : `creationId`, `requestId`, `videoId`, URI privée et métadonnées;
- retour du résultat : mêmes identifiants dans `showFinalResult`, `sessionStorage` et `resultat.js`;
- restauration : `creationId`, `videoId`, `requestId`, écran, scène, prises validées et checkpoint;
- abonnement/pays/Pass : `creationId`, `videoId`, `requestId`, sans nouvelle création;
- paiement et activation simulés : mêmes identifiants plus `operationId`, toujours dans le ledger test-only;
- échec/annulation : conservation de la création, nouveau `requestId` seulement pour un retry;
- absence de réseau : conservation de la vidéo privée et de son identité, sans faux succès;
- enregistrement et partage : `creationId`, `videoId`, `requestId`, `operationId`; un résultat de chooser inconnu reste inconnu.

Cette propagation est proposée contractuellement; elle n’a pas été branchée dans le code applicatif en A.1.

## 10. Parcours commerciaux, réseau et idempotence

`payment.request` utilise le `LocalTestEntitlementStore` dans le build candidat. Il n’existe pas ici de preuve d’un prestataire, d’une carte, d’un entitlement serveur ou d’une activation commerciale. Toute activation locale reste `TEST_ONLY` et doit rester séparée d’un futur contrat de paiement réel.

`export.save` et `share.whatsapp` sont des actions explicites corrélées au `videoId`. La validation de réseau et les réservations locales existent dans la source, mais :

- l’ouverture d’un chooser ne prouve pas la livraison WhatsApp;
- une copie MediaStore ne prouve pas une sauvegarde durable tant qu’un readback appareil n’a pas réussi;
- un timeout réseau ou un résultat de chooser inconnu ne doit pas être converti en succès;
- le retry doit conserver `creationId`/`videoId` et éviter un double débit;
- l’exactitude après process death nécessite une décision sur un journal d’opérations durable.

Le bridge et Android maintiennent des slots actifs et un cache borné de terminaux. Cela protège les doubles clics dans le processus courant, mais ne suffit pas à déclarer une garantie exactement-une-fois cross-process.

## 11. Approbations préalables à Mission B

La matrice `55_INTEGRATION_APPROVAL_MATRIX.csv` porte les exigences de preuve pour chaque route et chaque frontière. Les décisions bloquantes sont :

1. approuver le lecteur HTML existant comme lecteur final et conserver `VitrineMediaPlayer` seulement pour la revue de scène;
2. exécuter et réussir le test Android obligatoire de lecture du MP4 privé dans WebView;
3. approuver le cadre responsive fixe : le rapport du MP4 ne réécrit pas le rapport du conteneur;
4. confirmer l’absence de flèche retour visuelle sur Résultat; traiter le retour système séparément, sans destination inventée;
5. approuver le parcours explicite `Guide de scène -> Parle fort -> camera.open -> CameraX` et corriger plus tard l’écart de source direct;
6. approuver `creationId` + `videoId` + `requestId` explicites sur les dix échanges de la proposition;
7. résoudre Commerce T4 et le champ `fin`;
8. définir la reprise après interruption, les résultats de partage inconnus, la perte de processus et la politique offline;
9. maintenir les droits commerciaux et le paiement dans le périmètre test-only tant qu’un contrat production n’est pas approuvé;
10. définir la matrice Android, la tolérance géométrique et les artefacts de preuve.

Les parties indépendantes — cartographie Web, inventaire, rôle du lecteur de revue, règles de session et contrat de résultat — restent documentées et ne sont pas bloquées par les décisions commerciales.

## Conclusion

Le checkout contient une chaîne statique cohérente : entrée WebView filtrée, bridge corrélé, session privée, unique propriétaire CameraX, revue native, moteur de rendu universel Media3, vérification post-rendu, anneau indéterminé/progressif, résultat WebView existant et opérations de sortie explicites. Cette cohérence est une **architecture candidate**, pas une validation de fonctionnement.

La mission A.1 s’arrête volontairement à la cartographie, au contrat et au design corrigés. Aucun raccordement ne doit commencer avant l’approbation des décisions `REQUIRES_DESIGN_DECISION`, la correction du parcours Parle fort et l’exécution du test Android obligatoire qui produira les preuves `NOT_VERIFIED` manquantes.

## Références source principales

- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` — activité, bridge JavaScript, caméra/revue/rendu/sorties;
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt` — `AssetWebViewClient` et URL d’entrée;
- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` — routes, requêtes, callbacks, restauration et résultat;
- `vitrine-video-app/src/main/assets/mockup/v17/resultat/index.html`, `resultat.js`, `resultat.css` — surface vidéo finale existante;
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt` — capture;
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/player/VitrineMediaPlayer.kt` — revue;
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt`, `V10UiCheckpointStore.kt`, `LatestPrivateVideoStore.kt` — identité et reprise;
- `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt`, `Media3RenderPipeline.kt`, `PostRenderVerifier.kt` — montage et vérification;
- `vitrine-video-app/src/main/assets/mockup/v17/inspection/screen-catalog.json` — matrice des 29 routes.
