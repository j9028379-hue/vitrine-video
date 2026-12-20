# Lot 17 — preuve Android du jalon phase 1

## Statut historique — requalifié le 25 novembre 2026

**Ce compte rendu n’est plus une preuve de l’intégration originale demandée.** Il documente un ancien run V10/adaptateur réalisé avant la vérification des 15 sources originales. Son statut, ses captures et son manifeste Drive sont conservés pour traçabilité, mais ils ne démontrent pas que les six écrans ont été peints par les 15 fichiers Lot 17 exigés.

La preuve courante est décrite dans [`V17_LOT17_ORIGINAL_EXECUTION.md`](V17_LOT17_ORIGINAL_EXECUTION.md). Elle doit encore être confirmée par un nouveau run Android, six captures et l’approbation visuelle explicite du fondateur. Aucun travail des questions, scènes, caméra, revue, montage, résultat, crédits, Pass ou paiement ne doit commencer avant ce feu vert.

## Provenance de l’intégration historique

- branche : `arena/dd66abee-vitrine-video` ;
- commit de l’application testé : `eb1c32cfbbfd1db19825a43d66b63751b314fb83` ;
- archive Lot 17 : `77 870 297` octets ;
- SHA-256 de l’archive : `8b4477719c5c9b7d9a726735b9406fd6ff5ff30907b6c8fdd5368c1261f16848` ;
- point d’entrée Android conservé : `assets/mockup/v10/index.html` ;
- source V17 adaptateur : `mockup/v10/v17-phase1.js` ;
- correctif secteur phase 1 : `parcours.css`, SHA-256 `63a0d7b3cc254523e2b781d9726395bc5fad45957e8a76a29d3de7898cdbe5a3` ;
- le bridge `VitrineAndroid`, `WebViewAssetLoader`, les routes V10, la persistance et les moteurs natifs restent en place.

Les sources V17 suivies dans l’application restent le sous-ensemble phase 1 vérifié, sans importer les pages de démonstration comme prises caméra et sans remplacer CameraX, les sessions, les packages, Media3 ou le moteur de rendu.

## Variante Android ciblée

Le run GitHub Actions `50645181737` ([workflow](https://github.com/j9028379-hue/vitrine-video/actions/runs/50645181737), job `156274071719`) a réussi :

- `assembleCandidate` ;
- `assembleCandidateAndroidTest` ;
- installation de la candidate et de l’APK d’instrumentation ;
- démarrage d’un émulateur Android réel ;
- instrumentation `V5Lot17Phase1InstrumentedTest#capturesRealAndroidLot17Phase1CommercePathAndStopsBeforeScenes` ;
- validation des six PNG et de `index.json`.

Candidate privée, explicitement non officielle :

- applicationId : `com.vitrinevideo.app.founderqa` ;
- taille : `85 906 057` octets, strictement sous `100 000 000` ;
- SHA-256 APK : `ef5b295d6df108589a524b893bcb6e74fda33fc9d37d47d1f92e239eddd303b6` ;
- certificat SHA-256 : `d31182078c9209d57fe8149f1fcc7aeac5fab94b4c803184c12e992a7969de78` ;
- signature : clé CI temporaire, non production ;
- artefact Android : `v5-lot17-phase1-android-evidence`, ID `17374142027`, archive `85 840 977` octets.

La candidate reste limitée au jalon phase 1. Le code source, les packages, la musique et la livraison officielle ne sont pas remplacés ni amputés. Pour respecter la limite de transfert de la candidate ciblée, son APK seulement filtre le payload WebView historique obsolète et les vidéos de guide navigateur qui ne sont pas ouvertes par ce test ; aucune prise caméra ni faux média n’est introduit. Aucun APK n’a été placé dans le dossier privé des captures.

## Métadonnées Android de la preuve

Les six captures proviennent de `UiAutomation.takeScreenshot()` dans le vrai WebView Android, pas d’un navigateur ou d’une prévisualisation :

- état : `STOPPED_BEFORE_SCENES` ;
- affichage : `1080 × 1920` px ;
- densité : `2.625`, soit `420 dpi` ;
- Android : API `35` ;
- WebView : `com.google.android.webview`, version `124.0.6367.219` ;
- URL locale : `https://appassets.vitrinevideo.local/mockup/v10/index.html` ;
- index privé : `index.json`, `4 365` octets, SHA-256 `cced9ce4e9922a3d91d7d1a471828d97118df729c526562ca69a48174e580ebe`.

## Captures Android réellement obtenues

La preuve s’arrête après le choix du secteur Commerce et du modèle `t1`. Les assertions ont confirmé que `s-capture`, `s-result` et `s-abonnement` n’étaient pas actifs. Les questions, guides, CameraX, prises réelles, revue, montage, résultat, partage, crédits et abonnement n’ont pas été ouverts par ce jalon.

| Fichier | Route Android | Écran couvert | Octets | SHA-256 calculé par le workflow |
|---|---|---|---:|---|
| `01-langue.png` | `s-lang` | Choix de la langue | `147 569` | `699c59c7a4882c39a7bf49119d5bd8a95f492f9c850f50cecca508c51e0e7d5c` |
| `02-accueil.png` | `s-intro` | Accueil / présentation | `143 599` | `b0acd1358831f94822acdb72daf4434261b77d75ba9bbeb377b14a1f7b1cf132` |
| `03-secteur.png` | `s-sector` | Choix du secteur | `355 925` | `e9439ef15abfd0058e6baffc89f3e0ccc7ba77cd31396ddace6b83cde252e94d` |
| `04-commerce-presentation.png` | `s-presentation-commerce` | Présentation Commerce général | `14 671` | `4df4a54202973103af21605fc132965f686b93b8edb7c31eabef51c4c646ca4c` |
| `05-modeles-commerce.png` | `s-formats-commerce` | Modèles Commerce `t1` à `t4` | `88 923` | `e991028caed497ed150106a1154a5fe9ad69eeebd171873b00a82e4517d72cd9` |
| `06-ecoute-t1.png` | `s-montre` | Écran « Écoute bien » pour `t1` | `14 670` | `249eff27944251198f0f688864b42b8b8facf78e6c73525651589e59e8f3ecde` |

Le SHA-256 de l’archive source, les routes, les dimensions, la densité, l’API et la version WebView sont également répétés dans l’index JSON privé joint aux captures.

## Transmission privée au fondateur

Les six PNG, `index.json` et un manifeste de provenance ont été transmis dans le dossier Drive privé : **`V17 Lot 17 — captures Android 1080x1920 — eb1c32c — founder review`**.

- export des six PNG : run `50646008763` ;
- export de l’index sans duplication des PNG : run `50646156774` ;
- permissions vérifiées après transfert : dossier, index, manifeste et PNG en `PRIVATE`, propriétaire fondateur uniquement ;
- contenu : six PNG + `index.json` + `FOUNDER_REVIEW.md.txt` ;
- APK : non transférée dans ce dossier.

Le manifeste privé contient les liens Drive individuels, les tailles, les SHA-256 et la provenance de la candidate. Il ne contient aucun secret, jeton, clé ou keystore.

## Voix, duplication et contrats

Les voix de Lot 17 comparées aux ressources existantes restent identiques :

- `vo-accueil-presentation.mp3` FR et EN : empreintes identiques aux sources existantes ;
- voix de présentation Commerce : identique entre la source Lot 17 et `assets/audio/vo-secteur-commerce.mp3` ;
- voix « Écoute bien » `t1` à `t4`, FR et EN : `16/16` fichiers identiques entre Lot 17 et `mockup/v10/assets/audio/` ;
- récapitulatif natif FR/EN conservé dans `assets/mockup/assets/audio/`.

L’adaptateur arrête l’audio actif à chaque changement de route. Le bridge déduplique les initialisations d’écran et de langue, valide les contrats existants et ne crée pas de second moteur métier.

## Tests réellement exécutés

- `npm run test:v17-phase1` : réussi ; routes, callbacks du bridge, déduplication de langue, veto d’action et retours contextuels Commerce/Restauration/Beauté ;
- `npm run test:v10-native-flow` : réussi ; contrats de packages, persistance/restauration, capture native et absence de faux enregistrement caméra ;
- workflow Android `50645181737` : réussi ; build, signature CI de la candidate ciblée, émulateur API 35, instrumentation et six PNG réels ;
- export privé des six PNG : réussi ;
- export privé de l’index : réussi.

Aucun hash statique, aperçu navigateur ou test JSDOM n’est présenté comme capture Android. Aucune APK officielle n’a été produite. Le jalon est en attente du feu vert explicite du fondateur.
