# Lot 17 — exécution des 15 sources originales

## Statut

Cette branche intègre désormais les six documents du Lot 17 comme documents top-level du WebView. Le bridge Android est séparé des sources et ne compose aucun écran. La preuve Android et les six captures restent à obtenir sur l’émulateur avant toute validation visuelle du fondateur.

Le périmètre est strictement arrêté après Commerce, modèle `t1`, écran « Écoute bien ». Questions, scènes, caméra, revue, montage, résultat, Pass, paiement et compilation ne sont pas ouverts.

## Provenance et empreintes

- archive complète privée : `COPIE-EXACTE-MAQUETTE-VALIDEE-LOT17-COMPLETE.zip` ;
- archive complète : `77 870 297` octets ; SHA-256 `8b4477719c5c9b7d9a726735b9406fd6ff5ff30907b6c8fdd5368c1261f16848` ;
- extraction privée des 15 sources : `CODES-EXACTS-6-ECRANS-LOT17.zip` ; MD5 `92ab8440114298dd3c0344d602d51767` ;
- les 15 fichiers actifs sont sous `vitrine-video-app/src/main/assets/mockup/v17/` ;
- les sources actives ont été copiées depuis l’archive complète et leurs dépendances relatives depuis cette même archive ;
- le test host `npm run test:v17-phase1` vérifie les 15 SHA-256 et exécute chaque document avec son JavaScript original dans JSDOM ;
- le test Android `V5Lot17Phase1InstrumentedTest` vérifie à nouveau les 15 SHA-256 dans le manifeste de preuve et relève les ressources réellement demandées par `performance.getEntriesByType('resource')`.

| Écran | HTML original | CSS original | JavaScript original | SHA-256 HTML | SHA-256 CSS | SHA-256 JS |
|---|---|---|---|---|---|---|
| Langue | `etapes/index.html` | `etapes/etapes.css` | `etapes/etapes.js` | `8be5a6cf…e286` | `f4816175…616a` | `ea253698…17d3` |
| Accueil | `etapes/index.html` | `etapes/etapes.css` | `etapes/etapes.js` | identique | identique | identique |
| Secteur | `parcours/index.html` | `parcours/parcours.css` | `parcours/parcours.js` | `94bf7044…7943` | `0027a8c7…ea74` | `6cff6b58…81ca` |
| Présentation Commerce | `presentations/index.html` | `presentations/presentation.css` | `presentations/presentation.js` | `804cc539…6cf6` | `364c8a10…5ce8a` | `fb9fa5c1…ffb9b` |
| Modèles Commerce | `formats/index.html` | `formats/formats.css` | `formats/formats.js` | `27809a8a…57f3` | `d471fbfb…bf00e` | `291fa977…e936` |
| Écoute bien | `index.html` | `style.css` | `preview.js` | `7cfa82c5…c512` | `e909b47b…04f0e` | `cca64ff1…e0d5` |

Manifest complet des 15 valeurs attendues :

```text
etapes/index.html                    8be5a6cf6067ceed953f7e318bed0ffc0da1be85d99aac4d65eefbbbd393e286
etapes/etapes.css                    f4816175dab6cfd63a7c9e58c7bcb9bf4a461cf03b6bb3cd3e0905d67959616a
etapes/etapes.js                     ea25369815307d4fb0de05f72ddcca15af683f0d227e4850ecaa58baed6174d3
parcours/index.html                  94bf704424360a85a9dfc4dae70662dc58ea4c232affe9f11ad574a455df7943
parcours/parcours.css                0027a8c7cd7de9f60bc141764adbbd6cca7fc5f8203b28933f27cc360032ea74
parcours/parcours.js                 6cff6b580071354fa3e42b676efeb65075e209109300d81e9201f196ec8181ca
presentations/index.html             804cc539ad70857a459ad1351f76557b1809fe079846528256f4b3118d226cf6
presentations/presentation.css       364c8a10136ae3c95af0eef549af8c99958de8db99960c210a9f3235aad5ce8a
presentations/presentation.js        fb9fa5c1c881ab2df5af31868b5aed76cd198f28edeb62c8d3a0a77ae61ffb9b
formats/index.html                   27809a8dba41b90163169f90db0c35653492f4ad63274a39167d7de36357f3
formats/formats.css                 d471fbfb862f00ad47a2b5b0588ce77dda9dc8dc299d495ed6cb2a2abaebf00e
formats/formats.js                  291fa977121fd90e971191afc26ad64a557bee2c2b4504c3133f32a501c7e936
index.html                           7cfa82c52a42786c570f1323760c8c1f5c0943d8d94a77dcffa5e306e868c512
style.css                            e909b47bcd5a1dfda444f823225d17782bb66bf04e7bf8b5bf446e502a804f0e
preview.js                           cca64ff11d9069b4b7888ad4e7026fdb988d6f6d7c5717db0a149ad1e1de5e0d
```

Le test et l’`index.json` Android utilisent les mêmes valeurs complètes.

## Chemin réellement chargé

`MainActivity` charge :

```text
https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?ecran=langue&lang=fr
```

`AssetWebViewClient` sert le chemin demandé depuis `assets/` avec le MIME type, la longueur et les plages audio appropriés. Après `onPageFinished`, Android injecte uniquement le fichier séparé :

```text
/mockup/v17/android-v17-bridge.js
```

Le bridge écoute les `CustomEvent` déjà émis par les sources et navigue vers les documents originaux suivants :

```text
etapes/index.html?ecran=langue&lang=fr
etapes/index.html?ecran=accueil&lang=fr
parcours/index.html?ecran=secteurs&lang=fr
presentations/index.html?ecran=commerce&lang=fr
formats/index.html?secteur=commerce&lang=fr
index.html?format=t1&lang=fr
```

Aucun `v17-phase1.js`, aucun HTML V10 et aucune CSS globale de l’hôte ne participe au rendu de ces six documents actifs. Les styles de chaque document restent ses propres feuilles originales ; les insets sont laissés aux règles `viewport-fit`/`env(safe-area-inset-*)` du Lot 17, sans second padding Android.

## Dépendances et voix de la route Commerce

Les dépendances relatives sont conservées à leur emplacement de l’archive complète :

- `assets/logo-vectoriel.svg` ;
- `etapes/assets/portrait.webp`, `etapes/assets/vo-accueil-presentation.mp3` ;
- `parcours/assets/commerce.webp`, `coiffure.webp`, `resto.webp` ;
- `presentations/assets/commerce-header-sans-logo.png`, `commerce.webp`, `commerce.mp3` ;
- `formats/assets/commerce-header-fr-sans-fleche-sans-logo.png`, `commerce-1.webp` à `commerce-4.webp` ;
- `assets/illustration.webp` ;
- `assets/audio/fr/vo-montre-t1.mp3`.

Les pages originales portent elles-mêmes les `src`/`audio.src`. Le bridge ne remplace pas leur lecteur HTMLAudioElement par un autre contenu et ne fabrique aucune voix. Le manifeste Android doit contenir les chemins réellement demandés, y compris les trois voix jouées par le test tactile : accueil, présentation Commerce et `t1`.

## Preuve Android attendue

Le workflow ciblé `.github/workflows/v5-lot17-phase1.yml` doit produire, depuis la candidate de QA uniquement :

- six captures `01-langue.png`, `02-accueil.png`, `03-secteur.png`, `04-commerce-presentation.png`, `05-modeles-commerce.png`, `06-ecoute-t1.png` ;
- des taps Android injectés comme événements tactiles sur les boutons originaux ;
- lecture/pause des trois voix originales ;
- route, triplet HTML/CSS/JS, version WebView, API, taille et densité ;
- ressources WebView effectivement demandées et absence de ressource hors `/mockup/v17/` ;
- statut `STOPPED_BEFORE_SCENES`.

Une preuve JSDOM, un hash, un clic JavaScript ou les anciennes captures du run `50645181737` ne vaut pas preuve tactile/visuelle du nouveau chemin. L’ancien compte rendu `V17_PHASE1_ANDROID_EVIDENCE.md` et le manifeste `ci-artifacts/V17_PHASE1_FOUNDER_REVIEW.txt` sont historiques : leur URL V10 et leur adaptateur ne doivent pas être présentés comme preuve de cette intégration originale.

## Arrêt obligatoire

Après stabilisation des six captures et comparaison visuelle aux maquettes, s’arrêter et demander l’approbation explicite du fondateur. Aucun développement ultérieur ne doit commencer avant ce feu vert.
