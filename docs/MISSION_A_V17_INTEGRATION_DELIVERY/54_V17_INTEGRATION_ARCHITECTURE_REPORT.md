# 54 — Rapport d’architecture et d’intégration V17

**Mission :** Mission A — cartographie technique des points d’intégration V17
**Date d’audit :** 2026-11-25
**Branche :** `arena/dd66abee-vitrine-video`
**HEAD audité :** `a80267d` — `fix: open Lot 17 inspection from preview root`
**Base :** `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f`
**Statut :** **ANALYSE UNIQUEMENT — AUCUN RACCORDEMENT COMMENCÉ**

## Résumé exécutif

Cette livraison cartographie les 29 routes V17, la frontière WebView/Android, le formulaire, CameraX, la revue Media3, le moteur de montage Media3, la progression, le résultat privé et les parcours commerciaux simulés. Elle propose également un contrat Web ↔ Android et une conception pour insérer le MP4 final dans la zone vidéo existante.

Aucun Kotlin, Java, JavaScript applicatif, HTML/CSS de production, JSON de package, ZIP, média, configuration de production, service Cloudflare ou paiement n’a été modifié pour cette mission. Aucun APK, build Android, émulateur, appareil, CameraX, Media3, lecture `content://`, FileProvider, MediaStore, chooser, paiement réel ou déploiement n’a été exécuté. Une classe ou une méthode trouvée dans le checkout est donc une **preuve de source**, pas une preuve d’intégration.

Les livrables machine-readable sont dans [`docs/MISSION_A_V17_INTEGRATION_DELIVERY/`](./) :

- [`51_V17_INTEGRATION_POINT_MAP.json`](./51_V17_INTEGRATION_POINT_MAP.json) — route map complète et graphe d’appel;
- [`52_V17_WEB_ANDROID_CONTRACT_PROPOSAL.json`](./52_V17_WEB_ANDROID_CONTRACT_PROPOSAL.json) — contrat proposé, idempotence et erreurs;
- [`53_FINAL_VIDEO_VIEWPORT_DESIGN.json`](./53_FINAL_VIDEO_VIEWPORT_DESIGN.json) — insertion MP4 et géométrie du viewport existant;
- [`54_V17_INTEGRATION_ARCHITECTURE_REPORT.md`](./54_V17_INTEGRATION_ARCHITECTURE_REPORT.md) — ce rapport;
- [`55_INTEGRATION_APPROVAL_MATRIX.csv`](./55_INTEGRATION_APPROVAL_MATRIX.csv) — approbations et preuves attendues.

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

La conception détaillée est dans `53_FINAL_VIDEO_VIEWPORT_DESIGN.json`. Le chemin actuellement connecté par le code source est :

1. succès Media3 + `PostRenderVerifier`;
2. conservation de `filesDir/vitrine_exports/<creationId>/Film.mp4` et pointeur `LatestPrivateVideoStore`;
3. `MainActivity.showFinalPlayer` crée un URI `content://` via le `FileProvider` et appelle `VitrineNativeCallback.showFinalResult`;
4. `android-v17-bridge.showFinalResult` valide l’URI, le `videoId` et la durée, écrit le résultat en `sessionStorage` puis ouvre `resultat/index.html`;
5. `resultat.js.setState/setRenderResult` met l’URI sur l’élément HTML existant `#video`;
6. `loadeddata` rend le résultat utilisable, lit `videoWidth/videoHeight` et ajuste le ratio du cadre;
7. le CSS existant garde `object-fit: contain`, le cadre arrondi, le fond, les contrôles, l’en-tête, les crédits et les actions.

**Décision de conception proposée :** ne pas ajouter de deuxième élément `<video>` et ne pas activer le `TextureView` du `finalOverlay` natif comme second lecteur. `MainActivity` construit une surcouche finale, mais `showFinalPlayer` masque les overlays et transmet le résultat à la page Web officielle. Activer les deux lecteurs serait une `REQUIRES_DESIGN_DECISION` et créerait un risque de divergence, de ratio et de contrôle.

Le cadre existant est un viewport responsive : base `aspect-ratio: 9/16`, largeur bornée, hauteur maximale, bordure blanche, rayon, `overflow:hidden`, fond clair; le média est positionné `absolute` et en `contain`. Les profils portrait court, paysage court, grand portrait et tablette sont déjà décrits dans le CSS. Tant que `videoWidth/videoHeight` est inconnu, le placeholder doit rester un état de chargement/erreur, pas une fausse vidéo prête.

Si une surcouche native devait être alignée, la mesure proposée est : `getBoundingClientRect`, largeur/hauteur utiles hors bordure, dimensions intrinsèques, `innerWidth/innerHeight`, `devicePixelRatio`, `visualViewport`, scroll, safe-area et origine écran du WebView. Il faut calculer une échelle mesurée WebView physique / viewport CSS; il est interdit de supposer `1 CSS px = 1 Android px`. Une nouvelle mesure est nécessaire après rotation, clavier ou WindowInsets. La tolérance en pixels et la matrice d’appareils sont `UNKNOWN` et `REQUIRES_DESIGN_DECISION`.

## 8. Packages, formulaires et inventaires médias

Le catalogue inspecté contient **19 IDs applicatifs** et **11 ZIP physiques**. Les variantes de spécialité Beauty T1/T2/T4 sont des alias vers l’archive de leur famille et ne doivent pas être comptées comme neuf archives supplémentaires. Le repository de packages et les manifestes sont des preuves de source; `ensureLoaded` n’a pas été exécuté dans cette mission.

Inventaire statique retenu : **134 MP3**, **431 fichiers statiques**, **49 MP4 pédagogiques**, **49 WebM pédagogiques**. Les MP4/WebM de guide et d’exemple ne sont jamais des prises commerçant et ne doivent pas alimenter le résultat final. Le build Android candidat exclut déjà les WebM du payload; cela ne constitue pas un test de décodage.

Point bloquant : Commerce T4 présente une divergence entre l’intention du mapper pour `fin` et la requiredness déclarée par le schéma/package. Cette divergence doit être résolue par un test de contrat ou une décision du fondateur; elle ne doit pas être masquée par une valeur vide.

## 9. Identité, persistance et reprise

`SessionLifecycleManager` possède le `creationId`, les réponses, les prises, la progression, les IDs/sha consommés et l’état de reprise. Les checkpoints d’UI ne doivent pas restaurer une caméra en enregistrement ni un lecteur actif : ils restaurent une route/une scène sûre. La restauration complète doit être validée avant de remplacer l’état Web vivant.

Un succès exige un MP4 existant, non vide, vérifié et placé dans un emplacement privé durable. `onRenderSucceededAndVerified` clôture la création, marque les hashes consommés, supprime les prises temporaires et prépare une nouvelle session; il ne doit pas supprimer le MP4 final. Un échec appelle `onRenderFailed`, garde le même `creationId`, les réponses et les prises pour retry.

La règle fonctionnelle à préserver est : **même création, même vidéo, même résultat** pendant le résultat, le pays, le Pass, l’activation, l’échec et le retour. Seul le bouton explicite « recommencer une nouvelle publicité » crée une nouvelle session. Le process death, la rotation, le readback FileProvider, la reprise d’une opération de chooser et la persistance durable d’une opération inconnue restent `NOT_VERIFIED`/`UNKNOWN`.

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

1. approuver `#video-frame/#video` comme surface finale;
2. décider par écrit si une surcouche native est réellement nécessaire — la proposition par défaut est non;
3. résoudre `fin` Commerce T4;
4. approuver `creationId` + `videoId` explicites sur les payloads de résultat, commercial et sortie;
5. définir la politique offline et les états inconnus de paiement/chooser;
6. maintenir le paiement local dans un ledger test-only, séparé de tout futur fournisseur;
7. définir la matrice Android, la tolérance géométrique et les artefacts de preuve;
8. obtenir une référence captures accessible si une comparaison visuelle est requise.

## Conclusion

Le checkout contient une chaîne statique cohérente : entrée WebView filtrée, bridge corrélé, session privée, unique propriétaire CameraX, revue native, moteur de rendu universel Media3, vérification post-rendu, anneau indéterminé/progressif, résultat WebView existant et opérations de sortie explicites. Cette cohérence est une **architecture candidate**, pas une validation de fonctionnement.

La mission s’arrête volontairement à la cartographie, au contrat et au design. Aucun raccordement ne doit commencer avant l’approbation des décisions `REQUIRES_DESIGN_DECISION` et l’exécution d’un plan Android qui produira les preuves `NOT_VERIFIED` manquantes.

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
