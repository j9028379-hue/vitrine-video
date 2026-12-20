# Lot 17 — preuve Android du jalon phase 1

## Statut

**Jalon exécuté et arrêté avant les scènes. Validation explicite du fondateur encore attendue.**

Cette preuve ne vaut pas livraison finale et ne vaut pas approbation physique sur téléphone.

## Base Founder QA : provenance non remplacée par le candidat CI

La base demandée reste l’APK Founder QA exacte de **97 282 787 octets** :

- run historique : `50554863555` ;
- applicationId rapporté : `com.vitrinevideo.app.founderqa` ;
- SHA-256 rapporté : `3509fa92bad23565aaebc9cabe72d07b66c6ac751c30c7571f15ae7a3175631f` ;
- certificat rapporté : `633b4630a2aec22b36c916da9511db7029cef3caa2b7b206e6fb0abdb4056a7e` ;
- signature rapportée : `fresh-per-run-CI-key`.

Le binaire correspondant n’a pas pu être récupéré localement : l’archive GitHub de l’artefact `17337196509` a échoué au téléchargement sur le blob externe avec `EOF`. Ces valeurs restent donc la preuve historique du run, pas une inspection locale de l’APK. Le candidat CI ci-dessous n’a **pas** été choisi comme base de remplacement et ne doit pas être présenté comme l’APK Founder exacte.

## Candidat utilisé uniquement pour l’instrumentation Android

Le workflow de preuve a compilé un candidat debuggable isolé afin d’installer l’application et de capturer le WebView réel :

- run : `50622436732` — [workflow GitHub](https://github.com/j9028379-hue/vitrine-video/actions/runs/50622436732) ;
- job : `156202873491` ;
- commit testé : `41215e9ce3665b0b0a712371bff2fc8d65c81689` ;
- applicationId : `com.vitrinevideo.app.founderqa` ;
- APK candidate : `129 539 820` octets ;
- SHA-256 APK candidate : `62914b758ee36c25fda6a049c2a0a0f8372c3c2009ff19e9bbed6e7d72a15fa5` ;
- certificat du candidat : `421816975eef13ce32e679387a379f84f8bcf963db554e72442b1803979dd29e` ;
- artefact privé de preuve : `v5-lot17-phase1-android-evidence`, ID `17365110392`, archive `127 925 452` octets, non expirée au moment du run.

Ce candidat de **129 Mo** est volontairement limité à la preuve phase 1. Il est au-dessus de la limite finale de `100 000 000` octets et n’est ni une release ni la base Founder exacte. Aucune APK finale signée n’a été produite.

## Archive Lot 17 et comparaison

- archive : `google_drive/VITRINE-VIDEO-LOT17-ECRANS-ADAPTATIFS-ET-VOIX.zip` ;
- taille : `77 870 297` octets ;
- SHA-256 : `8b4477719c5c9b7d9a726735b9406fd6ff5ff30907b6c8fdd5368c1261f16848` ;
- racine : `vitrine-studio-adaptatif-v17/` ;
- contrôle ZIP : réussi ;
- fichiers dans l’archive : `434` ;
- comparaison complète avec `/tmp/vitrine-lot17/vitrine-studio-adaptatif-v17/` : `434/434` chemins et empreintes identiques, aucune différence ;
- sources V17 suivies dans l’application : `30` fichiers sous `vitrine-video-app/src/main/assets/mockup/v17/`, soit le sous-ensemble phase 1, sans importer les pages `preuves-v17`, `tests`, `demo` ou vidéos de démonstration comme prises caméra.

Le point d’entrée Android reste `assets/mockup/v10/index.html`. `v17-phase1.js` adapte les actions des sources V17 vers les routes V10 et leurs contrats existants ; les scripts autonomes du ZIP ne remplacent pas le moteur natif.

## Captures Android réellement obtenues

La job a réussi l’installation, l’instrumentation Android, la capture par `UiAutomation.takeScreenshot()`, l’export et la validation des six PNG. L’index indique API Android `35`, état `STOPPED_BEFORE_SCENES` et six écrans en `1080 × 1920` pixels :

| Fichier | Route Android | Écran couvert |
|---|---|---|
| `01-langue.png` | `s-lang` | Choix de la langue |
| `02-accueil.png` | `s-intro` | Accueil / écoute de la présentation |
| `03-secteur.png` | `s-sector` | Choix du secteur |
| `04-commerce-presentation.png` | `s-presentation-commerce` | Présentation Commerce général |
| `05-modeles-commerce.png` | `s-formats-commerce` | Choix des modèles Commerce `t1` à `t4` |
| `06-ecoute-t1.png` | `s-montre` | Choix `t1`, écran « Écoute bien » |

La preuve s’arrête après la sélection `commerce` + `t1`. Les assertions ont confirmé que `s-capture`, `s-result` et `s-abonnement` n’étaient pas actifs. Les questions, guides, CameraX, prises réelles, montage, résultat, partage et abonnement n’ont pas été ouverts par ce jalon.

Les PNG et `index.json` sont conservés dans l’artefact privé du run. Leur téléchargement direct dans cet environnement n’est pas nécessaire à la validation CI et reste limité par la redirection GitHub vers le stockage blob externe ; le workflow a toutefois validé leur présence, leurs dimensions et leurs empreintes dans l’artefact.

## Voix et duplication

Les empreintes ont été comparées entre l’archive vérifiée et les ressources déjà présentes :

- `vo-accueil-presentation.mp3` FR : identique, SHA-256 `6ed663bc807851a95fc12b8de910cf0d6af717c369dde07aecf5b407fcf49bbc` ;
- `vo-accueil-presentation.mp3` EN : identique, SHA-256 `634efa568cebb2760467b24863ef38c8134c6c01041fc3d66be7a46e6844d7d1` ;
- voix de présentation Commerce : identique entre `presentations/assets/commerce.mp3` et `assets/audio/vo-secteur-commerce.mp3`, SHA-256 `f883914fa4898cd2385c9097e7feb77bd6ef187d1670554f0453e349d384995f` ;
- voix de montre `t1` à `t4`, FR et EN : `16/16` fichiers identiques entre Lot 17 et `mockup/v10/assets/audio/` ;
- récapitulatif natif FR conservé : `assets/mockup/assets/audio/vo-recap-scene1.mp3`, SHA-256 `71d45cf0008d4ae30ff5dac79b077c0ae06f3b8a600b90fc2ff8e3c8adf94e2e` ;
- récapitulatif natif EN conservé : `assets/mockup/assets/audio/en/vo-recap-scene1.mp3`, SHA-256 `3099a927a9fbc51d9ef2fafb48e0a9948ea20858fcd892d877df2876c147c4d7`.

L’adaptateur arrête l’audio actif à chaque changement de route et n’ajoute pas de seconde copie pour les voix identiques. Le jalon vérifie les chemins et les empreintes ; il ne constitue pas une validation d’écoute exhaustive sur téléphone.

## Tests réellement exécutés

- `npm run test:v17-phase1` : réussi ; smoke test JSDOM des routes, callbacks du bridge et scripts sources ;
- build Android candidat `assembleCandidate` : réussi dans le run ;
- build de l’APK d’instrumentation `assembleCandidateAndroidTest` : réussi dans le run ;
- installation de l’APK candidate et de l’APK de test : réussie ;
- démarrage d’un émulateur Android réel API 35 : réussi ;
- instrumentation `V5Lot17Phase1InstrumentedTest#capturesRealAndroidLot17Phase1CommercePathAndStopsBeforeScenes` : réussie ;
- validation CI des six PNG, de `index.json`, des dimensions, du commit, du statut d’arrêt et du SHA de l’archive : réussie.

Aucun aperçu navigateur, test JSDOM ou hash statique n’est présenté comme capture Android. Aucun développement des scènes ou de la livraison finale ne doit commencer avant le feu vert explicite du fondateur.
