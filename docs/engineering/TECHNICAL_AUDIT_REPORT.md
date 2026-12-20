# Audit technique exhaustif — Android, WebView, packages, moteur et serveur

**Date de l’audit :** 2026-11-25
**Branche :** `arena/dd66abee-vitrine-video`
**Commit audité :** `62e90fb` (`Trace each original Lot 17 capture stage`)
**Statut :** audit documentaire et technique terminé ; **pas une approbation de release ni une preuve de déploiement production**.

> Ce rapport distingue systématiquement quatre choses qui ne doivent pas être confondues :
> 1. le code ou le contrat existe dans le dépôt ;
> 2. un test contractuel a été exécuté ;
> 3. un rendu Android réel a été exécuté, éventuellement avec des fixtures ;
> 4. le parcours CameraX, le service Cloudflare ou la livraison utilisateur ont été validés en production.
>
> La conclusion la plus importante est négative : la présence des packages, des parseurs, du pipeline Media3/OpenGL, du Worker et de leurs tests ne constitue pas à elle seule une preuve que tous les profils ont été rendus, que CameraX a produit quatre prises réelles, que l’APK appelle le Worker, ou que le serveur est déployé.

## 1. Verdict exécutif

| Domaine | Code / contrat dans le dépôt | Validation effectivement disponible | Qualification au 25-11-2026 |
|---|---|---|---|
| WebView et serveur d’assets local | Oui : `AssetWebViewClient`, MIME, longueur, ranges MP3/MP4, bridge JavaScript | Le contrat V17 hôte passe ; une preuve Android partielle existe | **Partiel sur Android** : l’URL initiale est V17 et une correction ciblée sert `scene1-guide.mp3` en 200 complet ; cela ne valide pas tout le média WebView |
| Parcours V10 natif | Oui : `android-v10-bridge.js`, `MainActivity`, CameraX, session, rendu, sortie | `npm run test:v10-native-flow` passe ; ce test est JSDOM/contrat, pas un appareil | **Présent et raccordé côté code ; exécution Android complète non démontrée par ce test** |
| Parcours V17 original Lot 17 | Oui : six documents top-level originaux + bridge séparé | Le contrat hôte passe ; le run Android confirmé `50654613658` s’est arrêté après `01-langue.png` | **Non terminé** : aucun PASS Android complet des six écrans dans le nouveau chemin original |
| 11 ZIP embarqués | Oui : packages, manifestes, catalogues, contrats et ressources | Inspectés ; loader et parseurs présents | **Présence vérifiée ; rendu de chaque package non prouvé** |
| Formulaires / guides / partitions | Oui : formats JSON multiples et adaptateurs | Cohérence vérifiée par le loader et les contrats disponibles | **Partiel** : la cohérence d’entrée n’est pas une preuve de fidélité visuelle de sortie |
| CameraX | Oui : caméra réelle, microphone, enregistrement, probe MediaExtractor, SHA-256 et validation | Aucun parcours CameraX réel complet n’est contenu dans la preuve Lot 17 ; les tests instrumentés de rendu utilisent des fixtures | **Code présent ; preuve réelle de mission incomplète** |
| Session / reprise | Oui : `creation_id`, dossiers isolés, checkpoints, registre des sessions fermées, conservation des échecs | Contrats de tests présents ; parcours Android complet non confirmé dans cette passe | **Présent et défensif ; validation appareil partielle** |
| Media3 / OpenGL / audio | Oui : Transformer, effets GL, textes, transitions, mixage PCM/AAC, post-vérification | Des suites Android et JVM existent ; certaines preuves utilisent des captures synthétiques | **Moteur exécutable en principe ; couverture réelle et fidélité de tous les profils non établies** |
| Crédits / Pass / Save / Share | Oui, mais dans `LocalTestEntitlementStore` local et explicitement test-only | Le code et les contrats locaux existent | **Simulation locale ; aucun paiement réel et aucun raccordement Android au Worker confirmé** |
| Cloudflare Worker / D1 / R2 / queue | Oui : auth, catalogue, guides, preview, sessions, crédits, paiements, claim/complete, remboursement | Test Worker local D1/R2 : PASS ; renderer Python : 6 tests PASS | **Contrats locaux validés ; déploiement, secrets, D1/R2 réels et charge production non prouvés** |

### Conclusion courte

L’application est une architecture hybride substantielle : UI WebView, bridges natifs, capture CameraX, sessions privées, packages JSON, moteur Media3/OpenGL/audio, renderer Python et plan de contrôle Cloudflare. Le code raccorde effectivement le parcours V10 aux capacités natives et le parcours V17 original à une phase 1 limitée. En revanche, le statut correct est **« code largement présent, preuves d’exécution hétérogènes, intégration Android Lot 17 incomplète, serveur séparé »**, et non « produit Android/Cloudflare entièrement validé ».

## 2. Périmètre, méthode et vocabulaire de preuve

### 2.1 Périmètre inspecté

- Application Android : `vitrine-video-app/`.
- Moteur : `vitrine-render-engine/`.
- Sources WebView V10 et V17 : `vitrine-video-app/src/main/assets/mockup/`.
- Les 11 archives sous `vitrine-video-app/src/main/assets/packages/`.
- Plan de contrôle : `vitrine-server/cloudflare-worker/` et migrations D1.
- Renderer Python/FFmpeg : `vitrine-server/renderer/`.
- Workflows et instrumentation : `.github/workflows/`, `src/test`, `src/androidTest`.
- Documentation de provenance Lot 17 et audits précédents.

### 2.2 Règles d’interprétation

- **Code présent** : une classe, un bridge, un endpoint, un package ou un test est visible dans le checkout.
- **Contrat validé** : un test a comparé des sources, des hashes, des JSON, des appels ou des états simulés.
- **Rendu Android réel** : une instrumentation a tourné dans WebView/Media3/OpenGL sur Android et a produit ou décodé un fichier ou une capture. Cette catégorie est distincte des tests JSDOM et des fixtures.
- **Capture CameraX réelle** : la vidéo provient de `CameraX VideoCapture` et a été validée comme telle. Un MP4 de fixture n’est pas une prise CameraX.
- **Production** : déploiement du Worker, configuration des secrets, D1/R2/Queues réels, appareil utilisateur et livraison effective. Aucun test local ne suffit à l’établir.

Aucune nouvelle modification du code applicatif, des packages, des ressources ou des configurations n’a été faite pendant la passe d’audit ; ce document est le livrable ajouté à la branche.

## 3. Architecture d’exécution

### 3.1 Application Android

Le module Android cible `compileSdk 35`, `minSdk 23`, `targetSdk 35`, utilise Kotlin 2.0.21/AGP 8.7.3 et dépend notamment de Media3 1.5.1 et CameraX 1.4.0. Le manifeste déclare caméra, microphone, état réseau et un `FileProvider`, tandis que `MainActivity` reste portrait. Références : [`vitrine-video-app/build.gradle.kts`](../../vitrine-video-app/build.gradle.kts#L1-L89) et [`AndroidManifest.xml`](../../vitrine-video-app/src/main/AndroidManifest.xml#L1-L40).

`MainActivity` orchestre :

1. initialisation/reprise de `SessionLifecycleManager` ;
2. store local des crédits de test ;
3. `WebView` et `VitrineJsBridge` ;
4. préchargement du package sélectionné ;
5. overlays natifs pour guide, caméra, revue, rendu et lecteur final ;
6. CameraX ;
7. `VitrineRenderEngine` ;
8. conservation privée du MP4 ;
9. Save vers MediaStore ou document choisi ;
10. Share via `FileProvider` et chooser Android.

La séquence de démarrage et l’attente de restauration avant d’autoriser les écritures WebView sont implémentées dans [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L239-L291) et [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1236-L1309).

### 3.2 Entrée WebView actuelle

Le point important pour lire le checkout actuel est que `AssetWebViewClient.ENTRY_URL` charge directement :

```text
https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?ecran=langue&lang=fr
```

Après `onPageFinished`, Android injecte uniquement `mockup/v17/android-v17-bridge.js?v=1`. Les sources V17 ne sont donc pas remplacées par le routeur V10 ou par `v17-phase1.js` dans ce chemin. Référence : [`AssetWebRequestHandler.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt#L328-L345) et [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L1187-L1221).

Le bridge V10 reste présent et raccorde le parcours historique/adaptatif V10 aux capacités natives ; il ne constitue pas l’URL initiale chargée par `AssetWebViewClient` à ce commit. Cette différence explique pourquoi la preuve du parcours V10 et la preuve du Lot 17 original doivent être conservées séparément.

## 4. WebView, assets et bridges

### 4.1 Serveur d’assets local

`AssetWebViewClient` accepte uniquement le schéma HTTPS et l’hôte `appassets.vitrinevideo.local`. Il refuse la navigation externe dans le WebView et refuse les chemins contenant `..`. `AssetResponseBuilder` :

- déduit les MIME types HTML/CSS/JS/JSON/WebP/PNG/SVG/MP3/MP4 ;
- fournit un `Content-Length` exact lorsque nécessaire ;
- annonce `Accept-Ranges: bytes` pour MP3/MP4 ;
- génère des réponses 206 avec `Content-Range` et un flux borné ;
- renvoie 416 pour une plage invalide.

Référence : [`AssetWebRequestHandler.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt#L55-L176) et [`AssetWebRequestHandler.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt#L179-L263).

### 4.2 Limite média connue

Le clip `scene1-guide.mp3` fait l’objet d’un workaround ciblé : lorsqu’il est demandé avec un range, le client local neutralise le range et sert le fichier complet en 200. Le commentaire du code indique qu’une réponse 206 pourtant valide était rejetée par le pipeline média WebView avant lecture du corps. Des logs de diagnostic comptent les octets livrés. Ce correctif traite ce clip précis ; il ne prouve pas la robustesse générique de toutes les lectures audio/vidéo WebView.

Référence : [`AssetWebRequestHandler.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt#L291-L325) et [`AssetWebRequestHandler.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt#L353-L406).

### 4.3 Bridge V10

`android-v10-bridge.js` déclare explicitement que l’UI reste la source et que CameraX, la validation de session, le rendu, les fichiers privés, la connectivité et les actions de sortie restent natifs ; il précise également qu’aucun paiement ni comportement serveur n’est fourni par ce bridge : [`android-v10-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js#L1-L15).

Le bridge :

- convertit les secteurs/formats en IDs de packages ;
- collecte les réponses selon le format ;
- persiste réponses et checkpoint seulement après restauration native ;
- laisse l’enregistrement simulé de la maquette désactivé ;
- appelle `openSceneCamera`, `openSceneReview` et `launchMontage` sur `VitrineAndroid` ;
- transmet les actions Save/Share au natif ;
- affiche un badge de simulation pour les crédits/Pass ;
- présente explicitement l’incertitude de livraison du Share.

Références : [`android-v10-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js#L25-L97), [`android-v10-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js#L443-L523), [`android-v10-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js#L572-L640).

## 5. Parcours V10 natif

### 5.1 Chemin fonctionnel prévu

Le parcours V10 est le chemin complet raccordé aux overlays et services Android existants. Sa forme fonctionnelle est :

| Étape | État Web/overlay | Raccord natif | Qualification |
|---|---|---|---|
| 1 | `s-lang` | langue et checkpoint | Code présent ; contrat hôte |
| 2 | `s-intro` | audio de présentation, reprise | Code présent ; contrat hôte |
| 3 | `s-sector` | choix Commerce/Restauration/Beauté | Code présent ; contrat hôte |
| 4 | `s-specialty` pour Beauté | spécialité et alias package | Code présent ; les alias ne sont pas tous des ZIP distincts |
| 5 | `s-presentation-*` | audio/présentation | Code présent |
| 6 | `s-formats-*` / `s-montre` | `onTemplateSelected`, préchargement package | Code présent |
| 7 | `s-questions` | `saveResponses` vers la session native | Code présent ; formes de réponses hétérogènes |
| 8 | `s-guide-intro`, puis `s-capture` | `openSceneCamera(sceneIndex)` | Code présent ; CameraX réel en aval |
| 9 | revue de chaque scène | `openSceneReview`, accepter/refaire | Code présent |
| 10 | quatre scènes acceptées | `launchMontage` | Code présent ; garde `isAllScenesValidated()` |
| 11 | overlay rendu | Media3/OpenGL/audio | Code présent ; preuve appareil partielle |
| 12 | `s-result` / lecteur natif | aperçu local, résultat privé | Code présent |
| 13 | Save/Share | MediaStore/FileProvider + store local | Code présent ; test-only, pas serveur |

Les méthodes JavaScript exposées par `VitrineJsBridge` couvrent notamment `onTemplateSelected`, `saveResponses`, `openSceneCamera`, `openSceneReview` et `launchMontage` : [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L2452-L2671).

### 5.2 Ce que prouve le test V10 hôte

`npm run test:v10-native-flow` charge la maquette V10 dans JSDOM avec des stubs de `VitrineAndroid`. Il vérifie notamment : sélection de packages, mapping des réponses, restauration de réponses/checkpoint, appel des callbacks CameraX et absence du faux enregistrement de la maquette. Le script est explicite sur l’absence de timer et d’écran d’enregistrement simulé : [`tools/test_v10_native_flow.js`](../../tools/test_v10_native_flow.js#L31-L64).

Ce test prouve le contrat JavaScript et les appels attendus. Il ne prouve pas :

- qu’un appareil Android a ouvert les permissions ;
- qu’un vrai capteur a produit un MP4 ;
- que quatre prises ont été acceptées ;
- que Media3 a exporté le film ;
- que Save/Share ont livré le fichier.

## 6. Parcours V17 original — Lot 17

### 6.1 Périmètre réellement intégré

Le bridge V17 est séparé des sources et écoute les événements CustomEvent des documents originaux. La route Commerce de phase 1 est :

| Écran | Document top-level | Route attendue | Action bridge |
|---|---|---|---|
| Langue | `mockup/v17/etapes/index.html` | `ecran=langue` | langue puis accueil |
| Accueil | `mockup/v17/etapes/index.html` | `ecran=accueil` | secteur |
| Secteur | `mockup/v17/parcours/index.html` | `ecran=secteurs` | présentation Commerce |
| Présentation Commerce | `mockup/v17/presentations/index.html` | `ecran=commerce` | modèles Commerce |
| Modèles Commerce | `mockup/v17/formats/index.html` | `secteur=commerce` | sélection `t1`–`t4` |
| Écoute bien | `mockup/v17/index.html` | `format=t1` dans la preuve | arrêt de revue |

Le document de provenance décrit les six routes, les 15 fichiers source (HTML/CSS/JS) et leurs empreintes complètes : [`V17_LOT17_ORIGINAL_EXECUTION.md`](V17_LOT17_ORIGINAL_EXECUTION.md#L19-L75). Le test hôte vérifie 15 hashes, 16 dépendances, les six documents et les ressources audio/visuelles effectivement attendues : [`tools/test_v17_phase1.js`](../../tools/test_v17_phase1.js#L19-L55) et [`tools/test_v17_phase1.js`](../../tools/test_v17_phase1.js#L98-L191).

### 6.2 Règles et limites du bridge V17

`android-v17-bridge.js` :

- navigue entre les six documents top-level originaux ;
- conserve langue et format en `sessionStorage` ;
- transmet la sélection Commerce à `onTemplateSelected` ;
- journalise Beauté comme sélection hors périmètre ;
- à `s-montre`, le bouton suivant appelle `onV17ReviewStop` et **n’ouvre pas** les questions, la caméra, la revue, le montage ou la compilation.

Référence : [`android-v17-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js#L60-L189).

La restauration des réponses V17 est volontairement un no-op et les fonctions de restauration/back-navigation ne constituent pas une couverture complète de tous les écrans Restauration : [`android-v17-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js#L213-L282). Ce tronçon V17 est donc une phase de revue de sources, pas le remplacement du parcours V10 natif complet.

### 6.3 Preuve Android Lot 17 disponible

La preuve Android doit être lue avec les documents historiques requalifiés :

- `V17_PHASE1_ANDROID_EVIDENCE.md` indique que les six captures du run historique `50645181737` appartenaient à l’ancien chemin V10/adaptateur et **ne prouvent pas** les six sources originales top-level : [`V17_PHASE1_ANDROID_EVIDENCE.md`](V17_PHASE1_ANDROID_EVIDENCE.md#L1-L7).
- Le nouveau test instrumenté prend réellement des screenshots via `UiAutomation.takeScreenshot()`, injecte des down/up tactiles Android et attend les routes originales : [`V5Lot17Phase1InstrumentedTest.kt`](../../vitrine-video-app/src/androidTest/kotlin/com/vitrinevideo/app/V5Lot17Phase1InstrumentedTest.kt#L86-L186) et [`V5Lot17Phase1InstrumentedTest.kt`](../../vitrine-video-app/src/androidTest/kotlin/com/vitrinevideo/app/V5Lot17Phase1InstrumentedTest.kt#L188-L300).
- Le run confirmé `50654613658` a écrit `01-langue.png`, puis n’a pas terminé l’attente/navigation vers `ecran=accueil`. Il est donc une preuve Android d’un **premier écran seulement**, pas un PASS des six écrans.
- Les tentatives `50653847629` et `50654613658` ont expiré après le tap du bouton original et l’attente de `ecran=accueil`; la cause exacte n’a pas été établie.
- Le run `50657068145` demeure de résultat inconnu. Les récupérations d’artefacts/logs ont régulièrement répondu `EOF` et l’archive locale obtenue était vide ; aucun PASS ne doit être déduit de cette absence de résultat.
- Aucune preuve Android Lot 17 complète et récente ne permet donc d’affirmer les six captures originales, les trois lectures vocales et l’arrêt `STOPPED_BEFORE_SCENES` dans le nouveau chemin.

Le workflow est intentionnellement limité au candidat `applicationId=com.vitrinevideo.app.founderqa`, ne lance pas Release et s’arrête avant questions/scènes : [`.github/workflows/v5-lot17-phase1.yml`](../../.github/workflows/v5-lot17-phase1.yml#L30-L39) et [`.github/workflows/v5-lot17-phase1.yml`](../../.github/workflows/v5-lot17-phase1.yml#L254-L273).

## 7. Catalogue des 11 packages et hétérogénéité JSON

### 7.1 Comptage : 11 ZIP, 19 IDs applicatifs

`TemplateCatalogue.SUPPORTED_IDS` contient 19 IDs : quatre Commerce, quatre Restauration, quatre IDs Beauty T1, quatre IDs Beauty T2 et trois IDs Beauty T4. Le repository ne contient pourtant que 11 ZIP : les alias Beauté résolvent plusieurs IDs vers un même package/adaptation. Références : [`TemplateCatalogue.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplateCatalogue.kt#L3-L69) et [`TemplatePackageRepository.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt#L8-L31).

| ZIP embarqué | Version / ID de contrat | IDs applicatifs résolus | Formes JSON significatives | Qualification d’intégration |
|---|---|---|---|---|
| `COMMERCE-T1-2.0.0.zip` | `COMMERCE-T1@2.0.0` | `COMMERCE-T1` | `contrat-candidat.json`, formulaire objet simple `{nom, produit, prix, ...}`, guides `guide.json`/`flux.json`, profil audio détaillé | Package dédié ; `ota_implemented=false` et `android_verified=false` dans son catalogue |
| `COMMERCE-T2-1.0.0.zip` | `COMMERCE-T2@1.0.0` | `COMMERCE-T2` | contrat pointant vers `reverse-engineering/effets.json`, `capture-guide/ecrans.json` objet `{template_id, article_unique, source_questions, ecrans}`, formulaire objet `{titre,champs,regles}`, renderer Python historique | Package présent ; parser contractuel distinct |
| `COMMERCE-T3-1.0.0.zip` | `COMMERCE-T3@1.0.0` | `COMMERCE-T3` | `montage/partition.json` V1, guide objet `{statut,ecrans}`, formulaire objet `{titre,champs}`, `audio/profil.json` et preuves/golden | Package de référence le plus raccordé aux preuves serveur/locales |
| `COMMERCE-T4-1.0.0.zip` | `COMMERCE-T4@1.0.0` | `COMMERCE-T4` | formulaire **tableau** de 6 entrées, guide **tableau** de 12 entrées, partition V1, clés audio alternatives `mix_valide`/`selection_musicale_validee` | Package présent ; mix final déclaré non validé dans `approvals/validation.json` |
| `RESTAURATION-T1-1.0.0.zip` | `RESTAURATION-T1@1.0.0` | `RESTAURATION-T1` | contrat candidat imbriqué, formulaire `{schema_version,...,champs}`, guide `{template_id,...,ecrans}`, contrats `T1_*` | Package Android/universal déclaré ; rendu réel non prouvé ici |
| `RESTAURATION-T2-1.0.0.zip` | `RESTAURATION-T2@1.0.0` | `RESTAURATION-T2` | `questions_T2.json`, contrats capture/mix/runtime/text, guide avec `transient_states`, contrat candidat imbriqué | Package Android/universal déclaré ; `android_verified=false` dans le catalogue |
| `RESTAURATION-T3-1.0.0.zip` | `RESTAURATION-T3@1.0.0` | `RESTAURATION-T3` | contrat T3 candidat, 17 événements de transition et profils source, guide avec `runtime_rules`, formulaire avec contrat source, schemas T3 | Package Android/universal ; une instrumentation fixture existe, mais fidélité profil par profil non acquise |
| `RESTAURATION-T5-1.0.0.zip` | `RESTAURATION-T5@1.0.0` | `RESTAURATION-T5` | contrats `T5_*`, `T5_MONTAGE_COMPLET`, guide avec règles de continuité, formulaire `{schema_version,...,champs}`, schemas audio/capture/text/render | Package Android/universal déclaré ; preuve appareil complète absente |
| `BEAUTE-T1-ADAPTE-1.0.0.zip` | `BEAUTE-T1-ADAPTE@1.0.0` | package ID + `BEAUTE-COIFFEUR-T1`, `BEAUTE-COIFFEUSE-T1`, `BEAUTE-ESTHETICIENNE-T1` | partition indépendante, guide tableau de 12 écrans, formulaire `{titre,champs}`, bibliothèque musicale propre et `approvals/validation.json` | Adaptation indépendante ; musique liée aux octets Commerce T2, namespace de rotation séparé |
| `BEAUTE-T2-3.0.0.zip` | `BEAUTE-T2@3.0.0` | package ID + `BEAUTE-COIFFEUR-T2`, `BEAUTE-COIFFEUSE-T2`, `BEAUTE-ESTHETICIENNE-T2` | adaptation de Restauration T3, contrats T3 sous `contracts/`, guide/formulaire/contrat sous `templates/beauty/beaute-t2/`, `ota_implemented=false`, `android_verified=false` | Package présent et parser-compatible ; aucune preuve Android complète de ce profil |
| `BEAUTE-T4-ADAPTE-1.0.0.zip` | `BEAUTE-T4-ADAPTE@1.0.0` | `BEAUTE-COIFFEUR-T4`, `BEAUTE-COIFFEUSE-T4`, `BEAUTE-ESTHETICIENNE-T4` | adaptation indépendante, guide/formulaire/contrat imbriqués, profil musical séparé construit depuis le vault Restauration T1 | Le package physique existe ; l’ID physique n’est pas exposé comme choix direct, seuls les trois alias spécialité le sont |

Le tableau est fondé sur l’inventaire ZIP réel sous `vitrine-video-app/src/main/assets/packages/`. Il ne signifie pas que chaque ligne a produit un MP4 Android réel.

### 7.2 Pourquoi les JSON ne sont pas interchangeables

Les packages mélangent notamment :

- `MANIFEST.json` avec tableau `files` ou variante historique `fichiers` ;
- `catalogue/catalogue.json` avec `entries` ou catalogue minimal ;
- formulaires où les champs sont directement des propriétés, où ils sont sous `champs`, ou où le document racine est un tableau ;
- guides où `ecrans` est une liste sous un objet, ou où le document racine est directement une liste ;
- partitions V1 sous `montage/partition.json`, contrats candidats sous un chemin imbriqué, contrats d’effets/reverse-engineering et plans multicouches ;
- profils audio `audio/profil.json`, `audio/catalogue.json` + `audio/voix.json`, ou clés de validation différentes ;
- schemas de job et contrats de source qui ajoutent des règles propres à T1/T2/T3/T5.

`UniversalJsonInterpreter` sélectionne `ContratCandidatParser`, `PartitionV1Parser`, `EngineeringSpecParser` ou `EvidenceMontageContractParser`, puis impose les capacités et l’intégrité structurelle : [`UniversalJsonInterpreter.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt#L7-L29). Cette stratégie permet la coexistence des formats ; elle ne transforme pas leurs différences créatives en parité visuelle automatique.

### 7.3 Ce que garantit réellement le loader

`TemplatePackageLoader` :

1. extrait dans un staging privé ;
2. refuse les entrées ZIP Slip et les chemins absolus/parent ;
3. exige `MANIFEST.json`, catalogue et contrat ;
4. vérifie bytes et SHA-256 de chaque fichier déclaré ;
5. vérifie le lien catalogue → partition/formulaire/guide/schema ;
6. parse les contrats et les capacités ;
7. vérifie la cohérence package/template/version/audio ;
8. vérifie les polices et leurs hashes ;
9. vérifie les pistes audio et leurs hashes ;
10. vérifie que le guide et la partition ont le même nombre et le même ordre de scènes ;
11. matérialise les bibliothèques musicales scellées dans le stockage privé ;
12. installe le package sous `{filesDir}/template_packages/{templateId}/{version}`.

Références : [`TemplatePackageLoader.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L22-L69), [`TemplatePackageLoader.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L72-L143), [`TemplatePackageLoader.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L145-L280) et [`TemplatePackageLoader.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L347-L439).

La sécurité et la cohérence du chargement sont donc fortement couvertes. La couverture ne prouve pas que chaque effet, motion, mix ou branche métier a été effectivement exécuté sur un appareil.

## 8. Capture CameraX, validation et persistance

### 8.1 Capture réelle

`CameraXSceneRecorder` :

- exige `CAMERA` et `RECORD_AUDIO` ;
- choisit la caméra arrière puis la frontale en fallback ;
- utilise `Preview` et `VideoCapture<Recorder>` avec qualité HD et fallback SD ;
- enregistre dans `sessions_tmp/<creation_id>/captures` ;
- applique la durée cible et un watchdog ;
- supprime une prise annulée ou encodée en erreur ;
- sonde le conteneur avec `AndroidMediaExtractorProbe` ;
- prend la durée des timestamps MediaExtractor comme référence ;
- calcule SHA-256 ;
- appelle `SceneCaptureValidator` avec `fromRealCamera=true` ;
- transmet dimensions, rotation, audio, durée et hash à la session.

Références : [`CameraXSceneRecorder.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt#L32-L110), [`CameraXSceneRecorder.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt#L118-L177) et [`CameraXSceneRecorder.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt#L179-L251).

### 8.2 Contrôle avant rendu

Le pré-vol refuse notamment :

- capture non validée par le commerçant ;
- fichier absent, vide ou illisible ;
- capture d’une autre session ;
- chemin appartenant à un autre dossier `sessions_tmp` ;
- hash réutilisé d’une session fermée ;
- fichiers ou hashes dupliqués entre scènes ;
- SHA-256 incohérent ;
- absence de piste vidéo ;
- durée insuffisante selon la scène ;
- conteneur MP4 invalide.

Référence : [`PreFlightValidator.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/PreFlightValidator.kt#L197-L275). Au niveau job, `TemplateJobAssembler` exige exactement les IDs de scènes déclarés par le plan, une session cohérente, des captures terminées et validées, des hashes distincts et les durées requises : [`TemplateJobAssembler.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt#L206-L301).

### 8.3 Session et reprise

`SessionLifecycleManager` isole chaque création par UUID et conserve :

- `sessions_tmp/<creation_id>/captures` ;
- réponses ;
- écran WebView et index de scène ;
- prises validées ;
- hashes ;
- état `DRAFT`, `RECORDING`, `READY_FOR_RENDER`, `RENDERING`, `FAILED_PRESERVED` ou `COMPLETED_CLEANED`.

Une reprise ne réactive jamais un enregistrement en cours : elle revient vers le guide de scène. Un échec de rendu conserve session, réponses et prises. Une réussite Media3 vérifiée et un MP4 privé permanent ferment la session, enregistrent l’ID/hash consommé, suppriment seulement les temporaires et créent un nouvel UUID. Références : [`SessionLifecycleManager.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L33-L95), [`SessionLifecycleManager.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L218-L268) et [`SessionLifecycleManager.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L270-L333).

### 8.4 Limite de preuve

Ces garanties sont des garanties de code et de contrats. La preuve Lot 17 s’arrête avant les scènes. Les instrumentation tests du moteur qui rendent T3 ou comparent des sorties utilisent des fichiers de fixture explicitement marqués comme engineering fixtures ; ils ne doivent pas être décrits comme une captation CameraX d’un commerçant. Référence : [`VitrineRestaurationT3InstrumentedTest.kt`](../../vitrine-render-engine/src/androidTest/kotlin/com/vitrinevideo/engine/VitrineRestaurationT3InstrumentedTest.kt#L26-L40).

## 9. Rendu local Media3/OpenGL et limites de fidélité

### 9.1 Pipeline local

Le chemin `VitrineRenderEngine` est :

1. charger/valider package, plan et audio ;
2. lancer le pré-vol ;
3. réserver une piste dans le cycle musical ;
4. décoder la musique vers PCM stéréo 48 kHz ;
5. construire les `EditedMediaItem` et leurs fenêtres Media3 ;
6. appliquer `VitrineSceneGlEffect` pour crop/zoom/grilles/transitions ;
7. appliquer overlays temporels et textes bitmap ;
8. éventuellement appliquer un plan multicouche avec plusieurs séquences ;
9. mixer voix/captures et musique ;
10. encoder H.264/AAC avec Media3 Transformer ;
11. vérifier le MP4 ;
12. écrire `Film.mp4`, `resultat.json`, `controle.json` et le crédit musical ;
13. ne committer la rotation qu’après réussite vérifiée.

Références : [`VitrineRenderEngine.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L230-L287), [`VitrineRenderEngine.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L289-L363) et [`Media3RenderPipeline.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt#L41-L76).

Le pipeline Media3 installe explicitement les effets vidéo, le `VitrineAudioProcessor`, le Transformer H.264/AAC et un encodeur adapté aux appareils à faible RAM : [`Media3RenderPipeline.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt#L173-L232). Le chemin multicouche crée des séquences parallèles et des remplissages invisibles pour conserver la timeline déclarée : [`Media3RenderPipeline.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt#L279-L386).

### 9.2 Rotation musicale

Deux mécanismes coexistent et ne doivent pas être confondus :

- le moteur Android charge `music/global-catalog.json`, peut matérialiser une source `package_asset` ou un vault scellé, et associe piste, crédit, LUFS, true peak, fade et hash ; [`GlobalMusicCatalog.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/GlobalMusicCatalog.kt#L86-L149) ;
- `SharedMusicRotationStore` utilise SQLite, une réservation unique et un commit après réussite. Une réservation abandonnée est récupérée seulement après disparition de son processus propriétaire ; [`SharedMusicCycle.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/SharedMusicCycle.kt#L28-L103) et [`SharedMusicCycle.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/SharedMusicCycle.kt#L105-L143).

La rotation est donc conçue pour éviter qu’un rendu échoué avance le cycle. Cela prouve une politique de comptabilité locale, pas l’unification automatique avec la rotation D1 du Worker.

### 9.3 Transitions et source T3

Les parseurs conservent `source_family`, `source_variant`, `source_profile`, les fenêtres source et `source_parameters_json`. `T3AndroidEvaluatorTraceTest` évalue 17 événements et quatre groupes de motion sur la JVM, mais écrit explicitement :

- `android_gl_or_mediacodec_pixels_rendered=false` ;
- `source_parameters_consumed_by_transition_geometry=false` ;
- pour les propriétés source, `consumed_by_renderer=false` tant que la consommation profile-specific n’est pas effective.

Référence : [`T3AndroidEvaluatorTraceTest.kt`](../../vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine/T3AndroidEvaluatorTraceTest.kt#L16-L27) et [`T3AndroidEvaluatorTraceTest.kt`](../../vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine/T3AndroidEvaluatorTraceTest.kt#L63-L145).

Le code GL contient des consommateurs ciblés pour certains modes/profils, mais les familles source ne sont pas toutes une implémentation générique de leurs paramètres. Il est donc incorrect de transformer la rétention JSON ou l’évaluation géométrique hôte en preuve de fidélité visuelle complète. `TransitionGeometry` comporte encore des primitives historiques pour plusieurs types : [`TransitionGeometry.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/video/TransitionGeometry.kt#L26-L109). Les limites sont également documentées par l’audit T3 : [`RESTORATION_T3_CORRECTIVE_AUDIT.md`](../restauration_t3/RESTORATION_T3_CORRECTIVE_AUDIT.md#L5-L18).

## 10. Audio, rotations et limites des fixtures

### 10.1 Mixage local

`AudioDuckingEngine` traite du PCM 16 bits stéréo en flux, à 48 kHz, avec mémoire O(1). Il calcule :

- VAD par RMS ;
- maintien de voix ;
- enveloppe d’attaque/release ;
- lit musical ouvert et sous-parole ;
- normalisation LUFS quand les mesures sont disponibles ;
- limiteur soft ;
- télémétrie de peak, ducking, gain musical et rapport voix/musique.

Référence : [`AudioDuckingEngine.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/AudioDuckingEngine.kt#L6-L78) et [`AudioDuckingEngine.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/AudioDuckingEngine.kt#L79-L174).

Les valeurs génériques du parser incluent cible `-16 LUFS`, fond `-3 dB`, sous-parole `-10 dB`, attaque `120 ms` et release `450 ms`, avec variantes déclarées par profil : [`UniversalJsonInterpreter.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt#L68-L119). Une valeur de qualité comme `minimumSpeechToMusicDb` est mesurée comme télémétrie et ne sert pas à appliquer une atténuation adaptative illimitée.

### 10.2 Ce qui est testé et ce qui ne l’est pas

Les tests audio du moteur peuvent utiliser :

- PCM synthétique de parole ;
- voix sinusoïdale ou speech-like ;
- captures MP4 de fixture ;
- profils JSON et pistes locales ;
- assertions de ducking, rotation, limiteur et durée.

Ces tests sont utiles pour les invariants DSP et le câblage, mais ne prouvent pas :

- l’intelligibilité d’une voix réelle captée dans une pièce ;
- le rendu d’un microphone de téléphone particulier ;
- l’écoute physique des AAC finaux ;
- l’absence de pumping ou de coupure syllabique en conditions réelles ;
- la fidélité musicale de tous les 11 packages et de tous les alias Beauty.

L’audit T3 conserve explicitement l’absence de mesure de voix captée, d’écoute physique et de preuve AAC finale : [`RESTORATION_T3_CORRECTIVE_AUDIT.md`](../restauration_t3/RESTORATION_T3_CORRECTIVE_AUDIT.md#L40-L49).

## 11. Crédits, Pass, Save et Share

### 11.1 Store local de test

`LocalTestEntitlementStore` est explicitement un ledger local sans synchronisation serveur :

- 3 crédits cadeaux initiaux ;
- Pass Express : six opérations sur 24 heures simulées ;
- Pass Pro : 30 jours simulés ;
- horloge accélérée par 60 ;
- réservation par vidéo, idempotence et libération sur échec/annulation ;
- fichier privé `local_test/entitlements.properties` ;
- `testOnly=true` exposé au WebView.

Référence : [`LocalTestEntitlementStore.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt#L1-L32), [`LocalTestEntitlementStore.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt#L61-L161) et [`LocalTestEntitlementStore.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt#L192-L220).

### 11.2 Save

Save :

1. vérifie qu’un MP4 privé existe ;
2. réserve une opération locale ;
3. exige un réseau validé ;
4. écrit dans MediaStore sur Android récent, ou dans le document choisi sur Android ancien ;
5. vérifie taille et relecture de la destination ;
6. consomme la réservation uniquement après vérification ;
7. supprime une insertion MediaStore partielle et libère la réservation en cas d’échec.

Référence : [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L2107-L2179).

### 11.3 Share

Share utilise un `FileProvider`, `ACTION_SEND` et le chooser Android. Le callback peut confirmer la cible choisie, mais Android ne confirme pas que l’application cible a effectivement livré le fichier. L’interface dit donc « livraison non confirmée » ; un retour inconnu libère la réservation. Référence : [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L2221-L2300).

### 11.4 Absence de paiement Android réel

Le bridge V10 et le store local n’appellent ni FedaPay, ni Kkiapay, ni CinetPay, ni le Worker. Les écrans de paiement de la maquette sont explicitement neutralisés en mode test. Le fait que le Worker implémente des webhooks ou une autorisation d’export n’ajoute pas automatiquement un paiement réel à l’APK.

## 12. Serveur Cloudflare, D1/R2 et renderer Python

### 12.1 Capacités présentes dans le Worker

Le Worker comporte :

| Couche | Fonction présente |
|---|---|
| Auth | enregistrement `device_id`, token Bearer HMAC, isolation marchand |
| Catalogue | `/v1/catalogue`, guide protégé, descriptor de preview, URLs de package signées |
| Crédits | solde, ledger, bonus, débit atomique, idempotence |
| Paiements | webhooks FedaPay, Kkiapay, CinetPay, vérification, anti-duplication et crédit |
| Rendu | création de session, URLs PUT R2, submit, file prioritaire, claim/complete HMAC, polling |
| Preview | proxy 360×640/15 fps, limites par session/heure, déduplication SHA-256 |
| Export | final 720×1280/30 fps, débit d’un crédit, remboursement automatique en échec |
| Stockage | R2 privé, URLs GET/PUT presignées, suppression des rushes après export final, clés de sortie |
| Protection | contrôle de taille, scope de clé R2, isolation marchand/session, signatures et secrets externes |

Les routes et protections sont visibles dans [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs#L1-L33), [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs#L143-L176), [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs#L178-L216), [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs#L218-L398) et [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs#L698-L941).

### 12.2 Limite majeure : registre serveur incomplet

`TEMPLATE_REGISTRY` du Worker ne contient actuellement que `COMMERCE-T3@1.0.0`, avec quatre scènes et quatre pistes. Il ne contient pas les dix autres ZIP Android, les alias Beauty, ni les versions/contrats Restauration correspondants : [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs#L14-L33).

Il serait donc faux de dire que le Worker est déjà le control plane de l’ensemble des 11 packages APK. Le Worker propose un contrat extensible, mais son registre effectif est limité à T3.

### 12.3 Renderer Python et worker daemon

Le renderer Python :

- interprète plusieurs formes de partitions ;
- prend en charge final et preview ;
- produit une base sans texte, un overlay texte puis le mux audio ;
- utilise FFmpeg/FFprobe, Pillow/OpenCV/NumPy et un cache SHA-256 ;
- vérifie dimensions, frames, audio et hash de sortie.

Références : [`partition_interpreter.py`](../../vitrine-server/renderer/partition_interpreter.py#L1-L24) et [`render_pipeline.py`](../../vitrine-server/renderer/render_pipeline.py#L269-L430).

`worker_daemon.py` peut fonctionner en pull HMAC vers `/internal/worker/claim`/`complete` ou en serveur HTTP push. Il télécharge les URLs R2, appelle `render_job`, pousse `Film.mp4` et `controle.json`. C’est une implémentation de worker, pas un worker déployé : [`worker_daemon.py`](../../vitrine-server/renderer/worker_daemon.py#L103-L174), [`worker_daemon.py`](../../vitrine-server/renderer/worker_daemon.py#L195-L237) et [`worker_daemon.py`](../../vitrine-server/renderer/worker_daemon.py#L240-L304).

### 12.4 Test serveur local ≠ déploiement

Le test Worker utilise un D1 SQLite local, un miroir HTTP R2 local, des secrets de test et des fixtures T3. La chaîne E2E locale appelle ensuite le renderer Python et `ffprobe`. Elle vérifie le flux technique local, pas Cloudflare réel : [`e2e_local_chain.mjs`](../../vitrine-server/e2e_local_chain.mjs#L1-L22), [`e2e_local_chain.mjs`](../../vitrine-server/e2e_local_chain.mjs#L63-L116) et [`e2e_local_chain.mjs`](../../vitrine-server/e2e_local_chain.mjs#L128-L242).

Le fichier `wrangler.toml` garde `database_id = "REPLACE_WITH_D1_DATABASE_ID"`, demande des secrets externes, désactive `workers_dev` et ne contient aucune preuve de déploiement effectif : [`wrangler.toml`](../../vitrine-server/cloudflare-worker/wrangler.toml#L1-L53). La documentation décrit les commandes nécessaires, mais une procédure documentée n’est pas un déploiement : [`vitrine-server/README.md`](../../vitrine-server/README.md#L12-L47).

### 12.5 Android ↔ Worker : contrat sans client

`vitrine-render-engine/.../ServerSyncContract.kt` définit des enums, DTO et builders JSON pour :

- créer une session ;
- soumettre les captures ;
- autoriser un export local ;
- confirmer ou rembourser/fallback ;
- lire le statut ;
- décoder les URLs protégées.

Référence : [`ServerSyncContract.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/server/ServerSyncContract.kt#L1-L35) et [`ServerSyncContract.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/server/ServerSyncContract.kt#L76-L235).

L’audit du code applicatif n’a trouvé aucun client HTTP Android qui instancie `ServerEndpointConfig`, appelle `/v1/auth/device-token`, `/v1/sessions`, `/v1/exports/authorize` ou `/v1/jobs`. Le bridge V10 déclare l’absence de comportement serveur. Conclusion : **le contrat de synchronisation existe, mais le raccordement Android ↔ Worker n’est pas terminé/confirmé**.

## 13. Tests exécutés et portée exacte

### 13.1 Suites hôte réussies

| Commande | Résultat | Ce que cela prouve | Ce que cela ne prouve pas |
|---|---|---|---|
| `npm run test:v17-phase1` | PASS | 15 hashes, 16 dépendances, six documents V17 et exécution JSDOM sans erreur | Pas de WebView Android, pas de touch réel, pas de Media3/CameraX |
| `npm run test:v10-native-flow` | PASS | contrat de navigation V10, sélection package, réponses/checkpoint, callbacks CameraX et absence de faux enregistrement | Pas de caméra, pas d’APK, pas de rendu natif |
| `python3 -m unittest discover -s vitrine-server/renderer/tests -v` | 6 tests PASS | renderer Python, interprétation, cache, audio/preview selon fixtures | Pas de Cloudflare déployé, pas de capture téléphone |
| `cd vitrine-server/cloudflare-worker && npm test` | sous-test PASS | auth, URLs R2, débit, claim/complete, isolation, remboursement dans l’environnement local du test | Pas de D1/R2/Queue/secrets production |

### 13.2 Tests disponibles mais non assimilés à une preuve complète

Les repositories contiennent de nombreuses suites Kotlin JVM et Android : `TemplatePackageLoaderTest`, tests de packages, audio, rotation, `VitrineRestaurationT3InstrumentedTest`, `VitrineT1PipelineComparisonInstrumentedTest`, `VitrineT4InstrumentedTest`, tests WebView/CameraX de l’application, etc. Leur présence est utile pour identifier les contrats et les garanties visées. Elle ne permet pas de transformer automatiquement une fixture ou un test instrumenté non exécuté pendant cette passe en preuve de production.

Aucun JDK/`java` n’était disponible dans la sandbox au moment de l’audit ; aucune nouvelle compilation Gradle ou instrumentation locale n’a été déduite de cette passe. Les preuves Android citées sont celles des runs CI explicitement identifiés, avec leur portée et leurs limites.

### 13.3 Matrice Android Lot 17

| Élément | État de preuve |
|---|---|
| APK candidat instrumenté | Oui dans les workflows CI ciblés, variante `founderqa`, non Release |
| WebView Android réel | Oui dans le test instrumenté ciblé |
| Tap tactile Android | Oui dans le code du test ; le nouveau run confirmé s’est arrêté après le premier écran |
| `01-langue.png` du nouveau chemin | Oui, run `50654613658` |
| `02-accueil.png` à `06-ecoute-t1.png` du nouveau chemin | Non confirmé |
| Six captures historiques | Oui dans `50645181737`, mais ancien chemin V10/adaptateur requalifié, donc non recevable pour le Lot 17 original |
| Voix originales des six sources | Contrat/assets présents ; lecture Android complète du nouveau chemin non confirmée |
| Questions / CameraX / scènes / rendu / abonnement | Explicitement hors périmètre du test Lot 17 |
| `50657068145` | Résultat inconnu, aucune conclusion |

## 14. Matrice exhaustive « présent / validé / partiel / non raccordé »

| Fonctionnalité | Code/ressource présent | Comportement validé | Comportement partiel ou limite | Non raccordé / non terminé |
|---|---:|---|---|---|
| Hôte local des assets | Oui | Contrat MIME/ranges dans le code et tests de sources | workaround 200 ciblé pour un guide | validation générique de tous médias WebView |
| V17 original, six pages | Oui | hashes/dépendances/JSDOM | un seul screenshot Android nouveau confirmé | six écrans Android complets et approbation visuelle |
| V10 navigation native | Oui | JSDOM et callbacks | pas de run appareil complet dans cette passe | — |
| Réponses et checkpoints V10 | Oui | tests de contrat et code de restauration | parcours Android de reprise non exhaustif | — |
| 19 IDs d’application | Oui | mapping catalogue/repository présent | 19 IDs reposent sur 11 ZIP et alias Beauty | ne pas les compter comme 19 packages indépendants |
| 11 ZIP | Oui | inventaire, manifestes, loader | chaque format a son parser/contrat | preuve de rendu de chaque ZIP |
| Formulaires | Oui | validation des clés/requis/conditionnels | règles métier hétérogènes par package | preuve UI/renderer pour tous |
| Guides | Oui | nombre/ordre/durée comparés au plan | guide Android réel non capturé pour tous profils | — |
| Capture CameraX | Oui | logique permissions, enregistrement, probe, hash | tests/fixtures ne sont pas prises réelles | mission quatre scènes réelle non prouvée |
| Revue/acceptation/refaire | Oui | machines d’état et code | pas de preuve Android complète dans la passe | — |
| Isolation session | Oui | protections et transitions codées | dépend d’une exécution Android pour preuve opérationnelle | — |
| Rendu Media3 H.264/AAC | Oui | pipeline et instrumentation disponible | fixtures et couverture profil partielle | validation exhaustive appareil/codec |
| OpenGL/transitions | Oui | primitives et certains paramètres ciblés | T3 source profiles non consommés génériquement | fidélité exacte de tous les profils |
| Audio ducking | Oui | DSP, rotation, télémétrie et tests synthétiques | pas d’écoute de voix captée réelle | preuve LUFS/AAC/phone complète |
| Rotation Android | Oui | réservation/commit SQLite local | distincte du Worker D1 | synchronisation Android/Worker |
| MP4 privé final | Oui | copie privée et post-vérification codées | pas de livraison utilisateur implicite | — |
| Save | Oui | MediaStore/document + vérification locale | nécessite réseau validé selon politique UI | paiement/entitlement serveur |
| Share | Oui | chooser, target selected, incertitude explicitée | livraison cible inconnue par nature | preuve de réception par l’app cible |
| Crédits/Pass | Oui | ledger local et tests locaux | `testOnly`, horloge accélérée | comptes/paiements réels |
| Worker Cloudflare | Oui | test local du flux et signatures | registre T3 seulement | déploiement réel et secrets |
| Renderer Python | Oui | six tests hôte et chemin E2E local disponible | fixtures locales | capacité production/observabilité réelle |
| Contrat ServerSync Android | Oui | DTO/builders JSON | aucun client HTTP applicatif trouvé | Android ↔ Worker |

## 15. Risques et travaux encore nécessaires

### Bloquants pour déclarer le Lot 17 terminé

1. Obtenir un run CI Android complet du nouveau chemin original avec les six captures et le manifeste de ressources.
2. Diagnostiquer le blocage après le tap langue (`ecran=accueil`) au lieu de considérer l’expiration comme un PASS.
3. Comparer visuellement les six captures aux sources originales et obtenir l’approbation explicite prévue par le document Lot 17.
4. Ne pas ouvrir les questions/scènes/caméra/montage au titre de cette phase tant que l’arrêt Lot 17 n’est pas approuvé.

### Bloquants pour une validation produit Android complète

1. Exécuter sur émulateur et, idéalement, téléphone réel : permissions, quatre prises CameraX, revue, refus/refaire, reprise, rendu et lecteur final.
2. Produire une preuve séparée pour les fixtures Android Media3 et une preuve séparée issue de prises CameraX réelles.
3. Mesurer l’audio AAC final avec voix réelle et écouter les transitions, le ducking, les bords de scènes et la fin naturelle.
4. Finir ou qualifier explicitement la consommation profile-specific des paramètres T3 et des autres contrats source.
5. Tester les 11 packages/alias avec leurs formes JSON et leurs profils audio propres, sans conclure à partir de T3 seul.

### Bloquants pour le plan serveur

1. Remplacer le placeholder D1, créer les buckets R2 et la Queue, appliquer les migrations et enregistrer les secrets hors Git.
2. Déployer le Worker et un renderer Python, puis exécuter une chaîne distante contrôlée.
3. Étendre `TEMPLATE_REGISTRY` au périmètre réellement vendu, ou déclarer T3 comme seul package serveur supporté.
4. Implémenter et sécuriser le client Android HTTP basé sur `ServerSyncContract`, notamment auth device, upload, polling, export authorization et fallback.
5. Décider quelle comptabilité est autoritative : store local test-only, Worker D1, ou une intégration explicitement hybride.

## 16. Références principales

- Application et WebView : [`MainActivity.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt), [`AssetWebRequestHandler.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt).
- Bridges : [`android-v10-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js), [`android-v17-bridge.js`](../../vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js).
- Lot 17 : [`V17_LOT17_ORIGINAL_EXECUTION.md`](V17_LOT17_ORIGINAL_EXECUTION.md), [`V17_PHASE1_INTEGRATION_RECORD.md`](V17_PHASE1_INTEGRATION_RECORD.md), [`V17_PHASE1_ANDROID_EVIDENCE.md`](V17_PHASE1_ANDROID_EVIDENCE.md), [`V5Lot17Phase1InstrumentedTest.kt`](../../vitrine-video-app/src/androidTest/kotlin/com/vitrinevideo/app/V5Lot17Phase1InstrumentedTest.kt).
- Catalogue/package : [`TemplateCatalogue.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplateCatalogue.kt), [`TemplatePackageRepository.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt), [`TemplatePackageLoader.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt), [`UniversalJsonInterpreter.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt).
- Capture/session : [`CameraXSceneRecorder.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt), [`SessionLifecycleManager.kt`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt), [`PreFlightValidator.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/PreFlightValidator.kt).
- Rendu/audio : [`VitrineRenderEngine.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt), [`Media3RenderPipeline.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt), [`AudioDuckingEngine.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/AudioDuckingEngine.kt), [`SharedMusicCycle.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/SharedMusicCycle.kt), [`T3AndroidEvaluatorTraceTest.kt`](../../vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine/T3AndroidEvaluatorTraceTest.kt).
- Serveur/renderer : [`worker.mjs`](../../vitrine-server/cloudflare-worker/src/worker.mjs), [`wrangler.toml`](../../vitrine-server/cloudflare-worker/wrangler.toml), [`render_pipeline.py`](../../vitrine-server/renderer/render_pipeline.py), [`worker_daemon.py`](../../vitrine-server/renderer/worker_daemon.py), [`ServerSyncContract.kt`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/server/ServerSyncContract.kt).
- Audits de limites existants : [`RESTORATION_T3_CORRECTIVE_AUDIT.md`](../restauration_t3/RESTORATION_T3_CORRECTIVE_AUDIT.md), [`RENDER_AND_AUDIO_VALIDATION_LIMITS.md`](../restauration_t3/RENDER_AND_AUDIO_VALIDATION_LIMITS.md).

## 17. Conclusion finale

Au commit audité, Vitrine Vidéo dispose d’un socle Android et serveur conséquent et cohérent sur plusieurs axes : WebView local sécurisé, bridges distincts, catalogue de packages, validation de contrats, sessions isolées, CameraX réel, pipeline Media3/OpenGL/audio, sortie privée, Worker signé et renderer Python déterministe.

La qualification honnête reste toutefois :

> **Architecture et code largement présents ; contrats hôte et serveur local validés sur leurs périmètres ; rendu et capture Android seulement partiellement démontrés ; Lot 17 original incomplet ; paiements et Worker non raccordés à l’APK ; aucune preuve de déploiement production.**

Toute communication de release devrait reprendre cette qualification et joindre les preuves par catégorie, plutôt que d’utiliser la simple existence des classes ou des ZIP comme preuve d’exécution.
