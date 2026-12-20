# Directive technique exécutable — intégration responsive des maquettes VITRINE VIDÉO V10

**Statut : directive d’intégration et de vérification, à transmettre à l’ingénieur après accord du fondateur**
**Phase actuelle : analyse documentaire uniquement ; aucun code métier, asset, voix, contrat, bridge, serveur ou moteur n’est modifié**
**Date de l’inspection : 25 novembre 2026**
**Branche : `arena/dd66abee-vitrine-video`**
**Commit de référence inspecté : `7d40ea2dd99ee66c4dcbf9935f192aff7920f704` — `Use one scrollable proportional Montre composition`

> Cette directive part de l’application existante. Elle ne demande ni nouveau dépôt, ni réécriture, ni moteur de maquette concurrent. Elle consolide `VX.md`, `VF.md` et la couche adaptive actuelle dans un gestionnaire central de composition. Elle ne transforme pas le bridge de démonstration V10 en moteur métier et ne remplace aucune fonction native réelle par une simulation.

---

## 0. Ordre de lecture et règle d’autorité

L’ingénieur doit lire et appliquer, dans cet ordre :

1. la présente directive ;
2. `docs/engineering/VX.md` pour la composition responsive et les zones sûres ;
3. `docs/engineering/VF.md` pour la provenance et la preuve ;
4. `vitrine-video-app/src/main/assets/mockup/v10/index.html` pour le parcours, les IDs et les ressources de maquette ;
5. `adaptive-v10-ui.js`, `adaptive-v10-ui.css` et `android-v10-bridge.js` pour l’adaptation déjà existante ;
6. les contrats Kotlin, les packages et le moteur natif uniquement pour préserver leurs interfaces, jamais pour résoudre un problème purement visuel.

Les décisions ci-dessous sont **des décisions de lot**, pas des questions à reposer écran par écran. Une divergence doit être signalée avec sa preuve et son impact ; elle ne doit pas être corrigée silencieusement par une nouvelle image, une nouvelle voix, un nouveau crop ou un nouveau contrat.

---

## 1. Mission et périmètre non négociable

### 1.1 Résultat attendu

Intégrer les maquettes V10 dans l’application existante en conservant simultanément :

- les routes et IDs `s-*` de la maquette ;
- les trois secteurs **Commerce général**, **Coiffure & Beauté**, **Restauration** ;
- les quatre modèles Commerce `t1`, `t2`, `t3`, `t4` ;
- les quatre modèles Restauration `r1`, `r2`, `r3`, `r4` ;
- les trois spécialités Beauté **Coiffeur**, **Coiffeuse**, **Esthéticienne** ;
- les trois formats Beauté `b1`, `b2`, `b4` ;
- les associations de packages, les réponses, les scènes, les voix, les musiques, les crédits et les IDs natifs ;
- les présentations Coiffeuse et Esthéticienne déjà appréciées ;
- l’adaptation Coiffeur sans masquer les yeux, sans halo ajouté et sans grande occlusion décorative visible ;
- le ratio, le cadrage et la lisibilité des références choisies ;
- la caméra, les permissions, les prises réelles, la revue, le montage, le rendu, la sauvegarde, le partage, la reprise et les fichiers privés existants ;
- une preuve distincte pour chaque niveau : inspection, capture, navigateur, simulation, émulateur et Android réel.

### 1.2 Interdictions absolues

Ne pas :

- repartir de zéro ou créer un nouveau dépôt ;
- remplacer `VX.md` ou `VF.md` par une architecture concurrente ;
- créer un troisième moteur de composition à côté de `pageFor`, `addAction`, `addCard`, `addTrack` et des paramètres existants ;
- étirer une image, la dupliquer latéralement, la reconstruire silencieusement ou masquer un élément essentiel avec `cover`/`contain` par défaut ;
- transformer un poster aplati en contrôle interactif ;
- annoncer une présence DOM comme une visibilité ;
- utiliser une fin audio simulée comme preuve d’écoute naturelle ;
- inventer une voix, une image, une capture, un crop ou une ressource manquante ;
- modifier un contrat natif pour corriger un placement de bouton ;
- remplacer caméra, permissions, enregistrement, montage, export, partage, sauvegarde ou rendu par un écran simulé ;
- appeler le bridge V10 de démonstration un moteur fonctionnel ;
- confondre les voix de présentation/guide avec la bibliothèque musicale du moteur ;
- modifier Cloudflare, le serveur, `main`, les archives ZIP, les JSON métier ou les audios pendant cette phase ;
- compiler, produire un APK ou revendiquer une preuve Android dans la phase d’instruction.

### 1.3 Décision de méthode

La responsive n’est pas une collection de `@media` indépendants. Le lot doit avoir :

- un registre central de composition ;
- une seule source de vérité pour la géométrie de chaque famille ;
- un seul slot par contrôle audio ;
- une séparation stricte entre maquette, asset, crop, capture et contrôle DOM ;
- un rapport de provenance et de preuve pour chaque écran.

---

## 2. Diagnostic vérifiable de l’architecture actuelle

### 2.1 Couche maquette et parcours

`vitrine-video-app/src/main/assets/mockup/v10/index.html` contient :

- les 29 IDs de `ORDER` ;
- les sections `.screen` et leur ordre historique ;
- les images localisées `data-img-fr` / `data-img-en` ;
- les anciens hotspots `.presentation-hot` et `.res-hot` ;
- les lecteurs `.presentation-track` ;
- les champs de questions ;
- les banques audio de scènes ;
- le tableau `SCENE_VIDEO` ;
- les transitions `go()`, `goTo()`, `selectFormat()`, `renderFlow()` et les callbacks de sortie.

`ORDER` est une route applicative, pas seulement une liste graphique :

```text
s-splash → s-lang → s-intro → s-sector
→ s-presentation-commerce → s-formats-commerce
→ s-presentation-resto → s-formats-resto
→ s-specialty → s-presentation-beaute → s-formats-beaute
→ s-montre → s-questions → s-guide-intro → s-film-intro
→ s-capture → s-loading → s-result
→ s-abonnement → s-pays → s-abo-choix → s-payer
→ s-active-express → s-active-pro → s-echec
→ s-result-express → s-result-pro → s-fin-abo → s-no-network
```

L’ordre physique de certaines sections dans le fichier HTML n’est pas le même que `ORDER`. La directive doit donc utiliser `ORDER` et les événements réels, pas la position physique de la section dans le fichier.

### 2.2 Couche adaptive existante

`adaptive-v10-ui.js` est déjà une couche de composition :

- `oldControls()` récupère les anciens médias et contrôles ;
- `pageFor()` crée la page adaptive et place les médias dans un stash caché ;
- `normalizeAdaptiveControl()` retire les positions historiques ;
- `addAction()` conserve un bouton vivant et son ID ;
- `addCard()` transforme un hotspot en carte accessible ;
- `addTrack()` place un lecteur dans un slot ;
- `refreshBeautyPresentation()` porte les ratios et zones sûres par spécialité ;
- `refreshRestoCoverLayout()` mesure la composition contenue et recalcule les rectangles ;
- `refreshCopy()` résout langue, spécialité, format, alt et sources audio.

Le futur gestionnaire central doit **consolider ces fonctions**, pas les contourner. Il ne doit pas créer une seconde copie visible du même bouton et ne doit pas laisser un ancien hotspot actif dans le stash.

### 2.3 Couche CSS actuelle

`adaptive-v10-ui.css` contient déjà :

- surface tactile sans cadre de téléphone ;
- header, logo, retour et footer ;
- cards de secteurs, spécialités et formats ;
- modes poster ;
- slots audio ;
- règles de surface sûre et d’insets ;
- règles spécifiques Beauté, Restauration, Commerce, Montre et résultat.

Les règles d’extension de bordure existantes ne s’appliquent pas à `s-montre`. Elles ne doivent jamais être réintroduites pour cette composition. Une extension de bordure, quand elle est autorisée pour une autre famille, reste une surface décorative distincte ; elle ne doit pas être décrite comme une duplication de la planche.

### 2.4 Bridge et fonctions natives

`android-v10-bridge.js` conserve notamment :

- `onScreenChanged`, `setLanguage`, `saveUiCheckpoint`, `saveResponses` ;
- `onTemplateSelectionCommitted`, `openSceneCamera`, `recordUiScene` ;
- `launchMontage`, `showFinalResult`, `goToSceneGuide` ;
- `applySystemInsets`, `onEntitlementChanged`, `onOutputResult` ;
- `showCaptureUnavailable`, `resetSessionToBlank`.

`MainActivity.kt` conserve :

- CameraX, permissions et compteur réel ;
- revue et progression des quatre scènes ;
- Media3 et rendu réel ;
- stockage privé, sauvegarde, partage et reprises ;
- passage des insets ;
- restauration de session et de réponses.

Le placement d’un contrôle ne doit jamais amener à modifier ces contrats.

### 2.5 Moteur métier et packages

Le catalogue d’exécution est dans `TemplateCatalogue.kt` et `TemplatePackageRepository.kt`.

Association à préserver :

```text
Commerce t1 → COMMERCE-T1
t2 → COMMERCE-T2
t3 → COMMERCE-T3
t4 → COMMERCE-T4

Restauration r1 → RESTAURATION-T1
r2 → RESTAURATION-T2
r3 → RESTAURATION-T3
r4 → RESTAURATION-T5

Beauté b1 → BEAUTE-{SPECIALITE}-T1
b2 → BEAUTE-{SPECIALITE}-T2
b4 → BEAUTE-{SPECIALITE}-T4
```

Le décalage `r4 → RESTAURATION-T5` est intentionnel et doit rester inchangé. Les IDs internes ne doivent pas apparaître comme noms marchands dans l’interface.

---

## 3. Gestionnaire central de composition adaptive

### 3.1 Positionnement

Créer le gestionnaire central **par consolidation de la couche adaptive existante**, principalement dans `adaptive-v10-ui.js` et `adaptive-v10-ui.css`. Ce n’est pas un nouveau moteur métier, un nouveau bridge ou une nouvelle application.

Nom conceptuel recommandé : `AdaptiveCompositionManager`. Si le code existant impose un autre nom, conserver le nom existant et appliquer le même contrat.

### 3.2 Registre obligatoire

Chaque écran doit avoir un descripteur unique contenant au minimum :

```text
screenId
orderIndex
entryRoute / exitRoutes
mode A | B | C
referenceIds
assetFr / assetEn ou ressource dynamique
naturalWidth / naturalHeight / ratio
protectedZones
liveControls
voiceFr / voiceEn / voiceState
selectionDependencies
nativeAction
currentState
knownDivergences
proofLevel
```

Le registre ne doit pas dupliquer `state`, `ORDER`, `SCENE_VIDEO` ou les contrats natifs. Il les référence.

### 3.3 API comportementale

Le gestionnaire doit centraliser :

- `mount(screenId, context)` : monte une seule composition pour l’écran actif ;
- `unmount(screenId)` : arrête les observers et audios, remet les nœuds au stash sans doublon ;
- `setLanguage(lang)` : change image, texte, alt et source audio au dernier moment ;
- `setSelection({sector, specialty, format})` : recalcule les sources sans inventer de fallback ;
- `syncAudio(controlId, state)` : maintient le couple bouton/lecteur ;
- `measure(screenId)` : produit ratio, frame, zones, visibilité, scroll et hit-test ;
- `report(screenId)` : exporte la provenance, l’état et le niveau de preuve.

La composition adaptive ne doit pas appeler directement une API native nouvelle. Les actions existantes restent les actions existantes.

---

## 4. Trois modes obligatoires : A, B et C

### 4.1 Mode A — composition aplatie

La référence est une composition complète et visuellement indivisible. Le fichier est affiché comme une image unique, proportionnellement, sans reconstitution du personnage, du texte ou du décor.

Règles :

- préserver le ratio naturel ;
- ne pas étirer ;
- ne pas extraire un fragment pour reconstruire silencieusement la planche ;
- ne pas rendre les pixels imprimés interactifs ;
- n’utiliser A seul que lorsqu’aucune partie dynamique ou commande live ne doit être posée dans la composition ;
- si un bouton, un lecteur, un crédit ou un texte dynamique doit être posé dessus, passer en mode C.

A est donc un mode de protection visuelle, pas un raccourci pour fabriquer une interface avec une image et des hotspots transparents.

### 4.2 Mode B — ressources séparées

La référence sert de provenance ou de guide, mais l’écran est composé de ressources séparées : crops approuvés, texte DOM, cards, champs, icônes et contrôles.

Règles :

- chaque crop est déclaré avec son rôle et ses dimensions ;
- `cover` est autorisé uniquement dans le rectangle propre d’une vignette lorsque le crop est prévu pour cela ;
- le nombre d’options, l’ordre et les IDs restent contractuels ;
- les textes FR/EN sont des nœuds live ;
- une image cachée dans le stash n’est pas l’image réellement utilisée ;
- le rapport doit signaler que le poster original est une référence non affichée.

### 4.3 Mode C — composition hybride

Le poster ou la composition protégée reste le visuel principal, tandis que les contrôles et valeurs dynamiques sont des nœuds DOM séparés dans des zones réservées.

Règles :

- un seul poster visible ;
- un seul contrôle live par action ;
- l’ancien pixel imprimé n’est jamais déclaré fonctionnel ;
- le contrôle live recouvre la zone sans déplacer la composition ;
- bouton audio et lecteur occupent exactement le même slot ;
- `Suivant` a son propre slot stable ;
- le scroll porte la composition entière, pas une copie de ses fragments ;
- les masques non interactifs sont facultatifs, documentés et `pointer-events:none`.

C est le mode normal pour une planche approuvée qui contient des actions visibles. Il est obligatoire pour Montre, même si une partie des contrôles est aplatie.

---

## 5. Provenance officielle : ne plus confondre les catégories

### 5.1 Catégories du registre

| Catégorie | Exemple | Interprétation |
|---|---|---|
| Référence Drive choisie | `google_drive/07_ECOUTE_BIEN_REFERENCE_CHOISIE.png` | Validation visuelle du fondateur, pas capture de l’application et pas forcément asset de production |
| Original de maquette | `index.html` + `assets/images/montre.webp` | Source historique du parcours et de l’asset chargé |
| Asset réellement chargé | `assets/images/en/montre-en.webp` | Fichier que le navigateur affiche effectivement |
| Crop technique | `assets/images/adaptive-crops/resto-1.webp` | Sous-image utilisée dans une carte ; ne représente pas la planche complète |
| Capture de preuve | fichier dans `docs/evidence/...` | Preuve d’un état à une taille donnée ; jamais source de production |
| Contrôle live | `#montre-hot`, `#montre-track`, `#montre-next` | Vrai nœud DOM avec événement et état |

Les noms proches et les dimensions proches ne suffisent pas pour déclarer deux fichiers identiques. Les hashes et le rôle de chaque fichier sont conservés.

### 5.2 Références Drive inspectées

| ID | Fichier | Dimensions / ratio | Écran | Statut |
|---|---|---:|---|---|
| REF-01 | `01_ACCUEIL_PRESENTATION_REFERENCE_CHOISIE.png` | `704×1525` / `0,461639` | Accueil | choisie par le fondateur ; distincte de l’asset `831×1891` |
| REF-02 | `02_PRESENTATION_COMMERCE_REFERENCE_CHOISIE.png` | `1440×2912` / `0,494505` | Commerce | choisie ; distincte de l’asset `831×1893` |
| REF-03 | `03_PRESENTATION_RESTAURATION_REFERENCE_CHOISIE.png` | `1376×2981` / `0,461590` | Restauration | choisie ; distincte de l’asset `831×1893` |
| REF-04 | `04_PRESENTATION_COIFFEUR_REFERENCE_CHOISIE.png` | `768×1376` / `0,558140` | Coiffeur | choisie ; correspond aux dimensions de `presentation-references/coiffeur-fr.webp`, hash distinct |
| REF-05 | `05_PRESENTATION_COIFFEUSE_REFERENCE_CHOISIE.png` | `1408×3040` / `0,463158` | Coiffeuse | choisie ; correspond aux dimensions de `coiffeuse-fr.webp`, hash distinct |
| REF-06 | `06_PRESENTATION_ESTHETICIENNE_REFERENCE_CHOISIE.png` | `1408×3040` / `0,463158` | Esthéticienne | choisie ; correspond aux dimensions de `estheticienne-fr.webp`, hash distinct |
| REF-07 | `07_ECOUTE_BIEN_REFERENCE_CHOISIE.png` | `1344×3072` / `0,437500` | Montre | choisie ; distincte de `montre.webp` |
| REF-08 | `08_PARLE_FORT_REFERENCE_CHOISIE.png` | `831×1893` / `0,438986` | Pré-caméra | choisie ; distincte par provenance de l’asset chargé |
| REF-09 | `09_RESULTAT_MAQUETTE_ORIGINALE.webp` | `831×1893` / `0,438986` | Résultat | original ; byte-identique à `assets/images/video-result.webp` selon la comparaison inspectée |

Les références REF-01 à REF-08 ne doivent pas être copiées dans l’APK ou substituées aux assets existants sans instruction distincte. Elles servent à mesurer la divergence, pas à autoriser une régénération.

---

## 6. Registre d’assets naturels

Les chemins ci-dessous sont les chemins exacts de l’application, sans query string de cache.

### 6.1 Posters localisés

| Code asset | FR | EN | Dimensions naturelles / ratio |
|---|---|---|---:|
| A-INTRO | `assets/images/presentation-accueil.webp` | `assets/images/en/presentation-accueil-en.webp` | `831×1891` / `0,439450` |
| A-SECTORS | `assets/images/secteurs.webp` | `assets/images/en/secteurs-en.webp` | `831×1893` / `0,438986` |
| A-COM-PRES | `assets/images/presentation-commerce.webp` | `assets/images/en/presentation-commerce-en.webp` | `831×1893` / `0,438986` |
| A-COM-FMT | `assets/images/formats-commerce.webp` | `assets/images/en/formats-commerce-en.webp` | `841×1870` / `0,449733` |
| A-RESTO-PRES | `assets/images/presentation-resto.webp` | `assets/images/en/presentation-resto-en.webp` | `831×1893` / `0,438986` |
| A-RESTO-FMT | `assets/images/formats-resto.webp` | `assets/images/en/formats-resto-en.webp` | `831×1893` / `0,438986` |
| A-SPECIALTY | `assets/images/choix-secteur-beaute.webp` | `assets/images/en/choix-secteur-beaute-en.webp` | `831×1891` / `0,439450` |
| A-BEAUTY-COIFFEUR-ORIGINAL | `assets/images/presentation-coiffeur.webp` | `assets/images/en/presentation-coiffeur-en.webp` | FR `831×1893`, EN `831×1893` |
| A-BEAUTY-COIFFEUSE-ORIGINAL | `assets/images/presentation-coiffeuse.webp` | `assets/images/en/presentation-coiffeuse-en.webp` | FR/EN `831×1891` |
| A-BEAUTY-ESTH-ORIGINAL | `assets/images/presentation-esth.webp` | `assets/images/en/presentation-esth-en.webp` | FR/EN `831×1893` |
| A-BEAUTY-FMT | `assets/images/formats-coiffeur.webp` | `assets/images/en/formats-coiffeur-en.webp` | FR/EN `830×1894` / `0,438226` |
| A-MONTRE | `assets/images/montre.webp` | `assets/images/en/montre-en.webp` | `831×1893` / `0,438986` |
| A-FILM | `assets/images/scene-film-intro.webp` | `assets/images/en/scene-film-intro-en.webp` | `831×1893` / `0,438986` |
| A-LOADING | `assets/images/video-loading.webp` | `assets/images/en/video-loading-en.webp` | `831×1893` / `0,438986` |
| A-RESULT | `assets/images/video-result.webp` | `assets/images/en/video-result-en.webp` | `831×1893` / `0,438986` |
| A-PASS | `assets/images/abonnement.webp`, `pays.webp`, `abo-choix.webp`, `payer.webp`, `active-express.webp`, `active-pro.webp`, `echec.webp`, `result-express.webp`, `result-pro.webp`, `fin-abo.webp`, `no-network.webp` | même nom sous `assets/images/en/` avec suffixe `-en.webp` | tous `831×1893` / `0,438986` |
| A-LOGO | `assets/images/logo.webp` | même fichier | `928×761` / `1,219448` |

### 6.2 Crops réellement déclarés

| Famille | Fichiers | Dimensions / usage |
|---|---|---:|
| Secteurs | `commerce.webp`, `coiffure.webp`, `resto.webp` | `1000×545`, cards ; `cover` autorisé dans la card uniquement |
| Spécialités | `adaptive-crops/specialty-coiffeur.webp`, `specialty-coiffeuse.webp`, `specialty-esth.webp` | `350×292`, cards |
| Formats Commerce | `commerce-1.webp` à `commerce-4.webp` | `395×260`, cards t1–t4 |
| Formats Restauration | `resto-1.webp` à `resto-4.webp` | `395×260`, crops r1–r4 |
| Formats Beauté Coiffeur | `beauty-1.webp` à `beauty-3.webp` | `395×260`, b1/b2/b4 |
| Formats Beauté Coiffeuse | `hairdresser-work.webp`, `hairdresser-salon.webp`, `hairdresser-tour.webp` | `410×330`, b1/b2/b4 |
| Formats Beauté Esthéticienne | `esthetician-work.webp`, `esthetician-salon.webp`, `esthetician-tour.webp` | `410×330`, b1/b2/b4 |
| Montre crops | `montre-header.webp` `831×190`, `montre-presenter.webp` `470×940` | crops techniques uniquement ; jamais la planche complète |
| Présentation Beauté séparée | `presentation-references/coiffeur-fr.webp` `768×1376`, `coiffeuse-fr.webp` et `estheticienne-fr.webp` `1408×3040` | images de composition choisies ; pas des captures |

---

## 7. Cartographie canonique des 29 écrans

La cartographie suivante est l’unique référence de lot. `Réf.` indique la référence officielle ; `fichier utilisé` indique ce qui est actuellement visible dans la couche adaptive à la branche inspectée, pas seulement ce qui existe dans le stash. `Divergence` est obligatoire même lorsqu’elle est « aucune observée ».

### 7.1 Cartographie principale

| # / ID réel | Route réelle et action de sortie | Réf. officielle | Fichier réellement utilisé, dimensions / ratio | Mode | Voix FR / EN | Contrôles DOM réels et action applicative | État et divergence constatée |
|---|---|---|---|---|---|---|---|
| 1 `s-splash` | démarrage → `s-lang` | écran de chargement inline de `index.html` | `A-LOGO` + SVG inline ; `928×761 / 1,219448` pour le logo | B | aucune | aucun contrôle utilisateur ; transition de démarrage | **Réussi comme shell**. Pas de poster raster de l’écran. |
| 2 `s-lang` | cartes FR/EN, `lang-next` → `s-intro` | composition inline originale ; écran déjà validé | `A-LOGO` + SVG téléphone/drapeaux inline ; pas de poster réellement affiché | B | aucune | `.lang-card[data-lang=fr|en]`, `lang-next` ; écrit `state.lang` puis continue | **Réussi**. Le visuel `secteurs` n’est pas encore présent à cette étape. |
| 3 `s-intro` | `s-lang` → `s-intro` → `s-sector` | REF-01 + original `A-INTRO` | FR `A-INTRO`, EN `A-INTRO` EN ; `831×1891 / 0,439450` | C | `vo-accueil-presentation.mp3` / `assets/audio/en/vo-accueil-presentation.mp3` | `intro-back`, `pres-hot-audio`, `pres-track`, `pres-toggle`, `pres-back`, `pres-seek`, `pres-fwd`, `intro-next` ; écoute réelle puis secteur | **Réussi historiquement en navigateur**. REF-01 et asset ne sont pas identiques ; ne pas les fusionner. |
| 4 `s-sector` | `s-intro` → secteur choisi → Commerce/Resto/Beauté | écran trois secteurs original, validé dans l’application | le poster `A-SECTORS` est déplacé au stash ; visible : `A-LOGO`, `commerce.webp`, `coiffure.webp`, `resto.webp` `1000×545` | B | aucune | `sector-back`, `[data-sec=commerce|beaute|resto]` ; fixe `state.sector` | **Réussi comme composition adaptive validée**. La référence aplatie est conservée pour provenance mais n’est pas l’UI visible. |
| 5 `s-presentation-commerce` | `data-sec=commerce` → formats Commerce | REF-02 + `A-COM-PRES` | FR/EN `A-COM-PRES` ; `831×1893 / 0,438986` | C | `vo-secteur-commerce.mp3` / miroir EN | `com-back`, `com-pres-hot`, `com-track`, `com-toggle`, `com-back10`, `com-seek`, `com-fwd10`, `com-next` ; présentation vocale puis quatre formats | **Réussi dans le parcours browser historique**. Les cartes de présentation configurées dans le JS ne doivent pas créer une seconde UI : le mode actif est le poster C. |
| 6 `s-formats-commerce` | retour présentation → `t1|t2|t3|t4` → `s-montre` | écran `A-COM-FMT`, quatre modèles validés | poster original déplacé ; visible : crops `commerce-1..4.webp` `395×260` | B | aucune sur l’écran ; la voix choisie arrive à Montre | `com-formats-back`, quatre `[data-format=t1..t4]` ; `selectFormat()` conserve le code | **Divergence documentée** : la planche `841×1870` existe mais le mode adaptive visible est la liste de crops. Ne pas réduire à trois options. |
| 7 `s-presentation-resto` | `data-sec=resto` → formats Restauration | REF-03 + `A-RESTO-PRES` | FR/EN `831×1893 / 0,438986` | C | `vo-secteur-resto.mp3` / miroir EN | `resto-back`, `resto-pres-hot`, `resto-track`, `resto-toggle`, `resto-back10`, `resto-seek`, `resto-fwd10`, `resto-next` | **Réussi historiquement** avec poster officiel, lecteur live et `Suivant`. |
| 8 `s-formats-resto` | retour présentation → `r1|r2|r3|r4` → `s-montre` | planche originale `A-RESTO-FMT`, quatre formats validés | FR/EN `831×1893 / 0,438986`, boutons live recalculés en `contain` | C | aucune sur l’écran | `resto-formats-back`, quatre `[data-format=r1..r4]` ; `r4` reste `RESTAURATION-T5` côté natif | **Réussi dans les audits historiques**. La variante à trois cards est interdite. |
| 9 `s-specialty` | `data-sec=beaute` → spécialité → présentation Beauté | écran `A-SPECIALTY`, trois choix validés | poster original déplacé ; visible : `specialty-coiffeur.webp`, `specialty-coiffeuse.webp`, `specialty-esth.webp` `350×292` | B | aucune | `specialty-back`, `[data-specialty=coiffeur|coiffeuse|estheticienne]` ; écrit `state.specialty` | **Réussi**. Les trois choix et leur ordre ne changent pas. |
| 10 `s-presentation-beaute` | spécialité → formats Beauté | REF-04, REF-05 ou REF-06 selon `state.specialty` | visible : `presentation-references/coiffeur-fr.webp` `768×1376`, ou `coiffeuse-fr.webp` / `estheticienne-fr.webp` `1408×3040`; ces mêmes fichiers FR sont actuellement affectés à FR **et EN** | C | Coiffeur : `vo-presentation-coiffeur` / EN ; Coiffeuse : `vo-presentation-coiffeuse` / EN ; Esthéticienne : `vo-presentation-esth` / EN | `beaute-pres-back`, `beaute-pres-hot`, `beaute-pres-track`, `beaute-toggle`, `beaute-back10`, `beaute-seek`, `beaute-fwd10`, `beaute-pres-next` | **Coiffeuse/Esthéticienne à préserver.** Divergence réelle : les posters EN localisés originaux sont cachés ; la référence choisie FR est utilisée pour les deux langues. Ne jamais inventer une référence EN choisie. Coiffeur : conserver yeux/visage, sans halo. |
| 11 `s-formats-beaute` | retour présentation → `b1|b2|b4` → `s-montre` | planche originale `A-BEAUTY-FMT`, trois formats | visible : crops spécialité `beauty-*`, `hairdresser-*`, `esthetician-*`, dimensions ci-dessus ; EN utilise les mêmes crops non localisés | B | bouton audio de format réutilise la voix de présentation de la spécialité, FR/EN | `beaute-fmt-back`, `[data-format=b1|b2|b4]`, `[data-beauty-audio-format]` ; sélection métier inchangée | **Divergence connue** : la planche `830×1894` n’est pas affichée en mode adaptive. Les trois formats et crops doivent rester. |
| 12 `s-montre` | format sélectionné → questions ; retour selon secteur | REF-07 + `A-MONTRE` / EN | FR/EN `831×1893 / 0,438986`, composition unique proportionnelle ; `montre-header` et `montre-presenter` ne sont pas utilisés comme calques | C | `montre-back`, `montre-hot`, `montre-track`, `montre-toggle`, `montre-back10`, `montre-seek`, `montre-fwd10`, `montre-next` ; `state.format` choisit l’audio | t1–t4 : `vo-montre-t1..t4` / EN ; r1–r4 : `vo-montre-r1..r4` / EN ; b1/b2/b4 : voix de spécialité / EN | **Point protégé prioritaire.** Pas d’étirement, duplication, reconstruction fictive, extension latérale ni chevauchement lecteur/`Suivant`. Scroll vertical proportionnel ; le dernier bouton doit être accessible. |
| 13 `s-questions` | Montre → formulaire → `s-guide-intro` | formulaire original DOM ; pas de poster officiel autonome | `A-LOGO` `928×761` ; champs et textes DOM ; aucune planche visible | B | aucune | `questions-back`, `q-nom`, `q-produit`, `q-prix`, `q-accroche`, `q-promo`, `q-fin`, `q-quartier`, `q-whatsapp`, `questions-next` ; valide champs affichés, mémorise réponses | **Fonctionnel dynamique.** Le formulaire dépend de `t1..t4`, `r1..r4`, `b1/b2/b4`; clavier et footer doivent rester accessibles. |
| 14 `s-guide-intro` | questions → `s-capture` | écran DOM original, icône haut-parleur inline | `A-LOGO` + SVG inline ; pas de photo | B | aucune lecture attachée à cet écran | `guide-intro-back`, `guide-intro-next` ; initialise `flow.scene=0`, `flow.stage=guide` | **Réussi comme étape de parcours.** Ne pas l’inverser avec le guide de scène. |
| 15 `s-film-intro` | route legacy / restauration éventuelle ; normalement le guide ouvre CameraX directement | REF-08 + `A-FILM` | FR/EN `831×1893 / 0,438986` | C | aucune | `film-intro-back`, `film-intro-start` ; `startNativeSceneCamera()` | **Divergence de route réelle** : le parcours normal actuel `guide-intro-next → s-capture → flow-start → openSceneCamera()` ne passe pas par cet écran ; `MainActivity` le checkpoint comme `s-capture`. Ne pas le supprimer ni le déclarer parcouru sans preuve. |
| 16 `s-capture` | guide/review quatre scènes → montage ou scène suivante | contrat dynamique `renderFlow()` ; `SCENE_VIDEO` pour les démonstrations | `#capture-root` ; vidéos démo verticales physiques `360×640` ou `480×854` selon le fichier ; captures caméra natives réelles, dimensions après enregistrement | B | banques guide FR/EN par gabarit et spécialité ; `vo-recap-scene1` seulement à la revue scène 1 | guide : `flow-back`, `guide-audio-toggle`, `guide-audio-back`, `guide-audio-seek`, `guide-audio-forward`, `flow-start`; revue : `flow-recap-btn`, `flow-play`, `flow-sound`, `flow-pause`, `flow-redo`, `flow-next`; native `openSceneCamera`, `openSceneReview`, `launchMontage` | **Fonction réelle native à préserver.** Pas de faux enregistrement. `SCENE_VIDEO` réutilise explicitement certains fichiers : Commerce S4→S1 ; Restauration r1 S2→S1, r4 utilise T4 et S3→S1 ; Beauty b2 Coiffeur S3→T1/S3 et b4 réassemble des scènes existantes. |
| 17 `s-loading` | bridge de montage → overlay natif puis résultat | `A-LOADING` original | dans l’adaptive actuel : poster caché au stash ; logo + état dynamique/overlay natif ; `831×1893` seulement la référence | C côté état natif, pas un poster autonome | aucune voix de présentation | pas de pourcentage JS fictif ; progression réelle `MainActivity`/moteur | **Divergence de route** : `launchMontage()` ouvre le rendu natif ; ne pas simuler un timer ou déclarer ce poster comme preuve de rendu. |
| 18 `s-result` | rendu sans Pass → aperçu/sorties/restart | REF-09, original byte-identique à `video-result.webp` | FR/EN `A-RESULT` `831×1893 / 0,438986` + crédit dynamique et contrôles live | C | aucune voix ; vidéo privée réelle après rendu | `result-play`, `result-whatsapp`, `result-save`, `result-restart`, `credit-digit`, toast ; callbacks `onOutputResult` | **Référence protégée.** Le chiffre de crédit ne doit pas rester aplati. Une fenêtre de partage ouverte n’est pas une livraison confirmée. |
| 19 `s-abonnement` | résultat sans crédit → pays ou restart | poster `abonnement.webp` original | poster caché dans l’adaptive actuel ; logo + UI live ; poster source `831×1893` seulement référence | B | `vo-abonnement.mp3` / EN | `abo-back`, `abo-audio`, `abo-track`, `abo-toggle`, `abo-back10`, `abo-seek`, `abo-fwd10`, `abo-next`, `abo-restart` ; Pass local simulé | **Simulation locale explicitement signalée.** Ne pas présenter cette UI comme paiement réel ni supprimer le retour au résultat. |
| 20 `s-pays` | abonnement → pays choisi → `s-abo-choix` | `pays.webp` original | poster caché ; logo + liste DOM de 15 pays, pas de drapeau raster affiché | B | aucune | `pays-back`, `pays-NG`, `pays-GH`, `pays-BJ`, `pays-BF`, `pays-CI`, `pays-NE`, `pays-SN`, `pays-TG`, `pays-ML`, `pays-CM`, `pays-KE`, `pays-RW`, `pays-ZA`, `pays-UG`, `pays-TZ` | **Dynamique.** Le pays change les prix simulés ; ne pas prétendre à une tarification commerciale. |
| 21 `s-abo-choix` | pays → choix Express/Pro → `s-payer` | `abo-choix.webp` original | poster caché ; cartes DOM, prix DOM dynamiques | B | `vo-pass-express.mp3` / EN ; `vo-pass-pro.mp3` / EN | `ac-back`, `ac-audio-express`, `ac-track-express`, `ac-toggle-express`, `ac-back10-express`, `ac-seek-express`, `ac-fwd10-express`, équivalents `-pro`, `ac-choose-express`, `ac-choose-pro` | **Simulation locale.** Conserver Express/Pro, prix et IDs ; aucune transaction. |
| 22 `s-payer` | Pass choisi → `pay-now` vers active, `pay-later` vers échec | `payer.webp` original | poster caché ; UI DOM adaptive | B | aucune | `pay-now`, `pay-later` ; simulation explicitement affichée | **Simulation locale uniquement.** Ne pas ajouter de paiement réel dans ce lot. |
| 23 `s-active-express` | activation test → résultat Express | `active-express.webp` original | poster caché ; UI DOM adaptive | B | aucune | `active-mes-pubs` ; résultat Pass Express | **Simulation.** Conserver l’état et le retour. |
| 24 `s-active-pro` | activation test → résultat Pro | `active-pro.webp` original | poster caché ; UI DOM adaptive | B | aucune | `active-mes-pubs-pro` ; résultat Pass Pro | **Simulation.** Conserver l’état et le retour. |
| 25 `s-echec` | paiement non confirmé → Pass ou résultat gratuit | `echec.webp` original | poster caché ; UI DOM adaptive | B | aucune | `echec-retry`, `echec-video` | **Échec non destructif.** Ne supprimer ni réponses, ni prises, ni données de session. |
| 26 `s-result-express` | résultat Pass Express → aperçu/sorties/fin/restart | `result-express.webp` original | poster caché dans l’adaptive actuel ; logo, preview privée dynamique et cards live | B | aucune voix de présentation | `resx-play`, `fin-abo`, `resx-whatsapp`, `resx-restart` + boutons de sauvegarde natifs ajoutés par bridge | **Sorties réelles côté natif.** Ne pas confondre Pass simulé, aperçu privé et livraison. |
| 27 `s-result-pro` | résultat Pass Pro → mêmes actions | `result-pro.webp` original | poster caché ; UI DOM adaptive et preview privée | B | aucune voix de présentation | `resx-play-pro`, `fin-abo-pro`, `resx-whatsapp-pro`, `resx-restart-pro` + sauvegarde native | **Même règle que Express**, avec entitlement Pro. |
| 28 `s-fin-abo` | fin Pass → partage, sauvegarde, Pass ou restart | `fin-abo.webp` original | poster caché ; UI DOM adaptive | B | aucune | `finabo-whatsapp`, `finabo-abo`, `finabo-save`, `finabo-restart` | **Les vidéos restent privées ; les actions sont volontaires.** Expiration ne doit pas supprimer une sortie déjà déverrouillée. |
| 29 `s-no-network` | erreur réseau → `state.outputReturnScreen` ou résultat | `no-network.webp` original | poster caché ; UI DOM adaptive | B | aucune | `nn-retry` ; conserve session, réponses et prises | **État d’erreur réel.** Ne jamais remplacer une erreur native par un résultat positif ou une livraison fictive. |

### 7.2 Conséquence de la cartographie

- Les écrans qui affichent actuellement un poster complet et des contrôles sont C.
- Les écrans dont l’adaptive masque le poster et reconstruit une UI sont B, même si un poster original reste dans le stash.
- Le stash est une réserve de provenance, pas un deuxième écran visible.
- Toute future conversion de B vers C doit être signalée comme changement de mode et revalidée en FR/EN ; elle ne doit pas être introduite par un correctif local.

---

## 8. Audio : voix de présentation, guides et moteur musical

### 8.1 Comptage vérifié

`assets/audio/` contient :

- 67 fichiers FR à la racine ;
- 67 fichiers EN sous `assets/audio/en/` ;
- 134 fichiers au total.

L’existence d’un fichier ne prouve ni son association correcte ni sa lecture naturelle complète.

### 8.2 Registre des voix de présentation

| Contexte | FR | EN | Résolution |
|---|---|---|---|
| Accueil | `vo-accueil-presentation.mp3` | `en/vo-accueil-presentation.mp3` | `s-intro` |
| Commerce | `vo-secteur-commerce.mp3` | `en/vo-secteur-commerce.mp3` | `s-presentation-commerce` |
| Restauration | `vo-secteur-resto.mp3` | `en/vo-secteur-resto.mp3` | `s-presentation-resto` |
| Coiffeur | `vo-presentation-coiffeur.mp3` | `en/vo-presentation-coiffeur.mp3` | présentation Beauté et previews b1/b2/b4 |
| Coiffeuse | `vo-presentation-coiffeuse.mp3` | `en/vo-presentation-coiffeuse.mp3` | même rôle |
| Esthéticienne | `vo-presentation-esth.mp3` | `en/vo-presentation-esth.mp3` | même rôle |
| Montre Commerce | `vo-montre-t1.mp3` à `t4` | miroirs EN | `state.format=t1..t4` |
| Montre Restauration | `vo-montre-r1.mp3` à `r4` | miroirs EN | `state.format=r1..r4` |
| Montre Beauté | voix de spécialité | miroir EN | `state.format=b1/b2/b4` et `state.specialty` |
| Revue scène 1 | `vo-recap-scene1.mp3` | miroir EN | uniquement `flow.scene=0` en revue |
| Abonnement | `vo-abonnement.mp3` | miroir EN | `s-abonnement` |
| Pass Express | `vo-pass-express.mp3` | miroir EN | `s-abo-choix` |
| Pass Pro | `vo-pass-pro.mp3` | miroir EN | `s-abo-choix` |

`vo-presentation-beaute.mp3` et sa version EN existent dans le catalogue, mais la résolution actuelle des présentations utilise les trois fichiers spécialisés. Ne pas remplacer les voix spécialisées par cette voix générique sans modifier explicitement le registre et la preuve.

### 8.3 Banques de guide scène

Les fichiers suivent la règle suivante, avec miroir sous `assets/audio/en/` :

| Format | Banque actuelle FR | État |
|---|---|---|
| `t1` | `scene1-guide.mp3` à `scene4-guide.mp3` | dédiée |
| `t2` | `t2-scene1-guide.mp3` à `t2-scene4-guide.mp3` | dédiée |
| `t3` | `t3-scene1-guide.mp3` à `t3-scene4-guide.mp3` | dédiée |
| `t4` | `t4-scene1-guide.mp3` à `t4-scene4-guide.mp3` | dédiée |
| `r1` | `r1-scene1-guide.mp3` à `r1-scene4-guide.mp3` | dédiée |
| `r2` | `r2-scene1-guide.mp3` à `r2-scene4-guide.mp3` | dédiée |
| `r3` | `r3-scene1-guide.mp3` à `r3-scene4-guide.mp3` | dédiée |
| `r4` | `r4-scene1-guide.mp3` à `r4-scene4-guide.mp3` | dédiée ; package métier r4 = T5 |
| `b1/coiffeur` | `b1-coiffeur-scene1..4-guide.mp3` | dédiée |
| `b1/coiffeuse` | banque `b1-coiffeur` réutilisée par le code | fallback existant ; pas de banque dédiée |
| `b1/estheticienne` | `b1-estheticienne-scene1..4-guide.mp3` | dédiée |
| `b2/coiffeur` | `b2-coiffeur-scene1..4-guide.mp3` | dédiée |
| `b2/coiffeuse` | banque `b2-coiffeur` réutilisée | fallback existant ; pas de banque dédiée |
| `b2/estheticienne` | banque `b2-coiffeur` réutilisée | fallback existant ; pas de banque dédiée |
| `b4/*` | `b4-commun-scene1..4-guide-v2.mp3` | banque commune explicite |

Les fallbacks `b1/coiffeuse`, `b2/coiffeuse` et `b2/estheticienne` doivent rester identifiés comme fallbacks. Ils ne doivent pas être renommés en « voix dédiées » et aucune voix ne doit être inventée pour combler l’absence.

### 8.4 États audio obligatoires

Pour chaque lecteur :

```text
IDLE     bouton d’écoute visible, track caché
PLAYING  bouton caché, track visible dans le même slot
PAUSED   track visible, reprise possible
ENDED    bouton revenu, position remise à zéro selon le contrat actuel
ERROR    état d’erreur visible, aucune lecture fictive
```

La transition `ENDED` doit provenir de l’élément `Audio` effectivement joué. Interdiction d’utiliser `dispatchEvent('ended')` ou un timer accéléré pour conclure une écoute naturelle.

### 8.5 Séparation stricte avec la musique

Les voix ci-dessus sont des voix d’interface, de présentation ou de guide. Elles ne sont pas les pistes musicales du rendu.

La musique métier est déclarée dans :

- `vitrine-video-app/src/main/assets/music/global-catalog.json` ;
- les `library.json` et coffres des packages ;
- `vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/GlobalMusicCatalog.kt` ;
- `SharedMusicCycle.kt` ;
- `VitrineRenderEngine.kt`.

Aucune voix de présentation ne doit être ajoutée à `global-catalog.json`, et aucune piste de `global-catalog.json` ne doit être affichée comme voix de bouton.

---

## 9. Bibliothèque musicale : constat métier exact

### 9.1 Ce que le code fait réellement

`global-catalog.json` déclare :

```text
catalog_id = vitrine_global_music_v1
song_count = 30
audio_version_count = 31
rotation = 1..N, un rendu réussi consomme une piste
```

Dans `VitrineRenderEngine.kt`, le bloc `if (audioProfile != null)` :

1. charge `GlobalMusicCatalog` ;
2. réserve dans `SharedMusicRotationStore` avec `globalCatalog.tracks.map { it.number }` ;
3. choisit dans la liste globale ;
4. matérialise une version package ou vault ;
5. décode et mixe la piste ;
6. commit la rotation seulement après rendu vérifié.

Il n’existe pas, dans ce bloc, de filtre `templateId` limitant la liste aux quatre pistes du package actif.

### 9.2 Réponse précise à la question « quel gabarit peut utiliser toute la bibliothèque ? »

**Le code actuel ne désigne pas un gabarit unique.** Le comportement « toute la bibliothèque globale » est attaché à la condition `audioProfile != null`, pas à un `templateId` particulier. Tout package chargé avec un profil audio non nul peut donc entrer dans la rotation globale de 30 morceaux.

Les IDs logiques concernés par les packages runtime actuels sont :

```text
COMMERCE-T1, COMMERCE-T2, COMMERCE-T3, COMMERCE-T4,
RESTAURATION-T1, RESTAURATION-T2, RESTAURATION-T3, RESTAURATION-T5,
BEAUTE-T1-ADAPTE, BEAUTE-T2, BEAUTE-T4-ADAPTE
```

Les variantes `BEAUTE-COIFFEUR-*`, `BEAUTE-COIFFEUSE-*` et `BEAUTE-ESTHETICIENNE-*` résolvent vers leurs packages Beauty correspondants.

C’est un constat de code, pas une décision de produit. Si le métier voulait qu’un seul gabarit utilise toute la bibliothèque, cette règle n’est pas codée aujourd’hui et doit être traitée par le propriétaire du moteur audio, hors lot responsive. Ne pas corriger cette ambiguïté en modifiant l’écran ou la voix.

### 9.3 Cas particuliers à ne pas confondre

- `TemplatePackageRepository.kt` crée pour `BEAUTE-T4-ADAPTE` une bibliothèque privée de **quatre** pistes en réutilisant les vaults de `RESTAURATION-T1`. Ce n’est pas la bibliothèque globale de 30 morceaux.
- Beauty T1 réutilise les bytes scellés de `COMMERCE-T2` dans son namespace privé. Ce n’est pas une nouvelle voix ni une nouvelle musique.
- `global-catalog.json` contient une entrée `unconnected_existing` pour `pixabay:328624`, déclarée par Commerce T4 et réutilisant une version Restauration T2. Cette provenance doit rester lisible.
- Le moteur sélectionne des versions existantes et vérifie SHA-256 ; il ne faut ni copier des MP3 en clair ni fabriquer un nouveau fichier audio dans le lot UI.

### 9.4 Vérifications à exiger sans modifier le moteur

Avant toute livraison de l’intégration responsive, vérifier que :

- la sélection musicale reste celle du moteur de rendu réel ;
- la rotation est persistée après succès et non après échec ;
- le crédit correspondant reste attaché au résultat ;
- une voix de guide n’est pas comptée comme piste musicale ;
- un test navigateur de `Audio` ne sert pas de preuve du mixage MP4 ;
- l’absence de test Android est écrite comme absence de preuve.

---

## 10. Spécification particulière de `s-montre`

### 10.1 Sources distinctes

| Source | Dimensions | Rôle obligatoire |
|---|---:|---|
| `assets/images/montre.webp` | `831×1893` | poster FR applicatif actuel |
| `assets/images/en/montre-en.webp` | `831×1893` | poster EN applicatif actuel |
| `assets/images/adaptive-crops/montre-header.webp` | `831×190` | crop de tête, jamais la planche entière |
| `assets/images/adaptive-crops/montre-presenter.webp` | `470×940` | crop personnage, jamais la planche entière |
| `google_drive/07_ECOUTE_BIEN_REFERENCE_CHOISIE.png` | `1344×3072` | référence visuelle choisie, distincte de l’asset |

La référence Drive 07 contient des pixels imprimés : flèche, texte « Écoute bien », flèches d’appel, bouton audio et `Suivant`. Ces pixels ne sont pas des contrôles.

### 10.2 Composition imposée

Le ratio est :

```text
831 / 1893 = 0,4389857369…
```

Implémenter une seule composition :

- largeur de la frame = largeur disponible du poster ;
- hauteur = largeur / ratio naturel ;
- image `object-fit: contain` dans cette frame ;
- aucun étirement ;
- aucun collage de `montre-header` et `montre-presenter` ;
- aucune extension latérale, duplication ou reconstruction de pixels ;
- scroll vertical lorsque la frame dépasse la surface ;
- `montre-hot` et `montre-track` dans le même slot ;
- `montre-next` dans un slot distinct, immobile lorsque le lecteur apparaît.

### 10.3 Mesures historiques à conserver comme repères

Le pilote historique a observé environ :

| Surface | Hauteur de composition | Delta accessible inférieur |
|---|---:|---:|
| `320×640` | `729 px` | `89 px` |
| `360×800` | `820 px` | `20 px` |
| `430×932` | `980 px` | `48 px` |

Ces valeurs sont des repères historiques du navigateur, pas une preuve Android. Le rapport du futur lot doit les recalculer et joindre la capture haute/basse.

### 10.4 États attendus

```text
ARRIVÉE       montre-hot visible ; montre-track caché ; montre-next accessible
LECTURE       montre-hot caché ; montre-track visible dans le même slot ; montre-next inchangé
PAUSE         montre-track visible ; position conservée
FIN NATURELLE montre-hot revenu ; montre-track caché ou réinitialisé selon le contrat existant
ERREUR        état explicite ; pas de lecteur fictif
```

Un lecteur ou un bouton partiellement hors viewport n’est pas « visible ». Si `Suivant` n’est pas dans le viewport initial à `320×640`, il doit être entièrement atteignable après le scroll ; ne pas réduire ou déformer la planche pour éviter ce constat.

---

## 11. Zones sûres, langue, clavier et surfaces

### 11.1 Surface sûre unique

Le calcul doit partir de :

```text
Wv, Hv = viewport de layout/visual réellement disponible
It, Ir, Ib, Il = insets système et découpe
Ik = occlusion clavier effective
Ws = Wv - Il - Ir
Hs = Hv - It - Ib - Ik
```

Mais chaque bord ne doit être retiré qu’une seule fois. Le contrat doit choisir explicitement :

- edge-to-edge + insets Android comme source native ; ou
- viewport déjà ajusté ;
- `visualViewport` comme observation de l’IME ;
- `keyboard` Android comme fallback si `visualViewport` ne reflète pas l’IME.

Ne pas additionner aveuglément `visualViewport`, `keyboard` et `env(safe-area-inset-bottom)`.

### 11.2 Tailles obligatoires

Pour chaque écran critique et chaque langue :

```text
FR × 320×640
EN × 320×640
FR × 360×800
EN × 360×800
FR × 430×932
EN × 430×932
```

Ajouter :

- haut et bas scrollés pour Montre et toute composition plus haute que la surface ;
- clavier ouvert et dernier champ pour `s-questions` ;
- état avant/pendant/après audio pour chaque écran vocal ;
- revue scène 1 avec la vidéo en pause lorsque le conseil audio démarre.

### 11.3 Contrôles tactiles

Le seuil historique d’audit est `42 CSS px`. Viser `44 px` lorsque cela ne change pas la composition, mais ne pas introduire une règle qui déplace ou masque la commande.

Mesurer le nœud qui reçoit réellement l’événement :

- `getBoundingClientRect()` ;
- intersection viewport ;
- z-index et recouvrement ;
- `pointer-events` ;
- focus visible ;
- `aria-label`, `aria-pressed`, `hidden`, `disabled` ;
- écart avec la commande voisine.

Un parent large, une ombre ou une image sous-jacente ne compte pas comme zone tactile.

### 11.4 Texte FR/EN

Après chaque changement de langue :

- choisir le bon poster EN lorsque l’asset existe ;
- choisir la bonne voix EN ;
- recalculer les zones ;
- laisser les titres et cartes grandir ;
- ne jamais couper le libellé EN pour conserver une hauteur fixe ;
- conserver les IDs et le nombre d’options ;
- refaire le test audio après `audioSrc()`.

Pour Beauté, le fait que les images `presentation-references` ne disposent pas de variantes EN dédiées est une divergence connue : on conserve la ressource existante et on l’écrit, on ne fabrique pas de visuel EN.

---

## 12. Capture, inspection, navigateur, simulation, émulateur et Android réel

Ces niveaux doivent être nommés séparément dans tout rapport.

### Niveau 1 — inspection de source

Prouve :

- présence du fichier, chemin, hash, dimensions naturelles ;
- présence du `screenId`, ID de contrôle, route et listener ;
- configuration de mode et provenance.

Ne prouve pas : pixel visible, interaction ou Android.

### Niveau 2 — capture statique

Prouve :

- image capturée à une taille donnée ;
- état visuel au moment de la capture ;
- éventuellement comparaison pixel/reference.

Ne prouve pas : action, audio naturel, caméra ou native bridge.

### Niveau 3 — navigateur Chromium

Prouve :

- DOM, CSS, route navigateur ;
- hit-test navigateur ;
- `Audio.play`, `pause`, `timeupdate`, `ended` naturel si attendu ;
- scroll et clavier du navigateur ;
- erreurs JS/réseau.

Ne prouve pas : WebView Android, insets physiques, permissions, CameraX, Media3 ou partage réel.

### Niveau 4 — simulation technique

Une fixture peut tester une transition, un contrat ou un état d’erreur. Elle doit être nommée `TECHNICAL_FIXTURE` et ne doit jamais être présentée comme une prise réelle, une vidéo finale ou un paiement réel.

### Niveau 5 — émulateur Android

Prouve uniquement ce qui a réellement été exécuté dans l’APK et l’émulateur identifiés : WebView, bridge, insets, permissions simulées par l’émulateur, rendu si exécuté. L’émulateur ne devient pas un téléphone physique.

### Niveau 6 — Android réel

Seule cette preuve permet de revendiquer l’expérience physique : barres système, encoche, clavier réel, autorisations, caméra réelle, audio, Media3, stockage, galerie et partage selon le scénario exécuté.

Aucun niveau supérieur ne doit être déduit d’un niveau inférieur.

---

## 13. Contrôle des fonctions réelles et simulations assumées

### 13.1 Fonctions qui restent réelles

Le lot responsive doit seulement déplacer/adapter leur surface visuelle :

- caméra et permissions ;
- enregistrement des quatre scènes ;
- revue et reprise ;
- montage et rendu Media3 ;
- stockage privé du MP4 ;
- sauvegarde explicite dans le téléphone ;
- partage et retour de feuille Android ;
- crédits et entitlement natifs ;
- restauration des réponses, scènes et écrans ;
- crédits musicaux et fichier `CREDITS.txt` du rendu.

### 13.2 Fonctions explicitement simulées dans la maquette

Les écrans de Pass et de paiement de `index.html` indiquent eux-mêmes une simulation locale. Il faut préserver cette limite :

- aucun paiement réel ;
- aucun droit commercial ;
- aucun choix d’application présenté comme preuve d’envoi ;
- aucun faux MP4 dans l’écran résultat ;
- aucun partage déclaré livré lorsque le bridge retourne `share_opening`, `share_selected` ou `share_unknown`.

---

## 14. Éléments déjà réussis, divergences réelles, ressources manquantes

### 14.1 Éléments déjà réussis ou protégés

Les preuves historiques inspectées indiquent notamment :

- pilote Montre FR/EN aux trois tailles, avec composition unique proportionnelle, scroll et contrôles séparés ;
- audit navigateur historique avec captures et rectangles de contrôles ;
- parcours Restauration avec planches officielles, quatre formats et variantes FR/EN ;
- présentations Coiffeuse et Esthéticienne conservées ;
- adaptation Coiffeur avec suppression du grand masque retour et protection des yeux ;
- trois secteurs, quatre modèles Commerce, quatre modèles Restauration et trois spécialités présents dans le code ;
- tests historiques du canvas, du parcours Restauration et du flux natif passés dans la précédente livraison.

Ces résultats sont des preuves historiques de branche/navigateur. Ils ne sont pas transformés en preuve Android par cette directive.

### 14.2 Divergences réelles à documenter, pas à masquer

1. Les références Drive 01–08 ont des dimensions et hashes différents des assets applicatifs.
2. `s-presentation-beaute` utilise actuellement les références séparées FR pour les deux langues, tandis que les posters EN originaux restent dans le stash.
3. `s-formats-commerce` et `s-formats-beaute` utilisent des crops/cards en mode B au lieu d’afficher leur planche complète.
4. Les écrans Pass, paiement, loading et certains résultats utilisent actuellement une UI adaptive dynamique plutôt que leur poster aplati visible.
5. `s-film-intro` est conservé mais n’est pas la route normale du flux CameraX actuel.
6. `s-loading` est conservé comme ID, mais le rendu réel est piloté par l’overlay natif ; le pourcentage du poster ne doit pas être simulé par JavaScript.
7. Certaines scènes démonstratives sont réutilisées par `SCENE_VIDEO` pour les positions manquantes ou contractuellement partagées.
8. Les banques Beauty dédiées absentes sont remplacées par les fallbacks déclarés, sans voix inventée.
9. Le moteur de musique global ne filtre pas par `templateId` lorsqu’un `audioProfile` est non nul ; il n’existe donc pas de gabarit unique explicitement désigné comme utilisateur de toute la bibliothèque.

### 14.3 Ressources absentes ou ambiguës

- aucune banque dédiée B1 Coiffeuse ;
- aucune banque dédiée B2 Coiffeuse ou Esthéticienne ;
- pas de variante EN des références séparées Beauty choisies dans `presentation-references/` ;
- `vo-presentation-beaute` existe mais son rôle n’est pas la résolution principale actuelle ;
- aucun nouveau visuel ne doit être fabriqué pour combler ces écarts ;
- la présence d’une entrée `SCENE_VIDEO` ne garantit pas que le fichier physique correspondant est unique : vérifier les chemins réutilisés et les doublons déclarés.

---

## 15. Plan d’implémentation par lots

Aucun de ces lots n’est lancé pendant la phase actuelle.

### Lot A — verrouillage du registre

1. copier la cartographie de la section 7 dans un manifeste machine-readable ;
2. calculer hashes et dimensions des assets FR/EN réellement utilisés ;
3. déclarer explicitement les références Drive sans les copier dans le runtime ;
4. déclarer les crops et leur usage ;
5. déclarer les voix et fallbacks ;
6. protéger `ORDER`, IDs, routes, packages et callbacks.

**Stop si** un fichier utilisé n’a pas de rôle ou si une association de voix est ambiguë.

### Lot B — consolidation du gestionnaire

1. centraliser les descripteurs dans la couche adaptive existante ;
2. faire de `pageFor`/stash le seul mécanisme de déplacement des anciens nœuds ;
3. faire de `addAction`, `addCard`, `addTrack` les primitives uniques ;
4. supprimer les doublons DOM visibles, sans supprimer les contrats ;
5. centraliser zones, ratios, scroll et langue ;
6. ne pas créer de bridge ou d’état métier parallèle.

### Lot C — familles visuelles

Traiter ensemble :

1. accueil, langue, secteurs et spécialités ;
2. Commerce présentation + quatre formats ;
3. Restauration présentation + quatre formats ;
4. Beauté trois spécialités + trois formats ;
5. Montre commune aux huit modèles Commerce/Restauration et aux trois formats Beauty ;
6. résultat et écrans de Pass.

Une modification de la primitive poster, du slot audio ou de la surface sûre doit être revalidée sur toutes les familles qui l’utilisent.

### Lot D — formulaires, capture et bridge

1. garder les IDs des huit champs ;
2. garder `applyQuestionTemplate` et les mappages de réponses ;
3. faire fonctionner le clavier sans recouvrir `questions-next` ;
4. garder `renderFlow` et ses états `guide`, `record`, `review` ;
5. appeler uniquement `openSceneCamera` pour une vraie prise ;
6. afficher indisponibilité/erreur sans faux succès ;
7. ne pas altérer la progression ou la reprise native.

### Lot E — vérification

Exécuter les niveaux de preuve dans l’ordre, en conservant les rapports et captures. Une preuve navigateur rouge peut arrêter la suite ; une preuve navigateur verte ne permet pas de sauter l’émulateur ou le téléphone réel.

---

## 16. Plan de preuve et critères d’acceptation

### 16.1 Mesures minimum par écran critique

Enregistrer :

- ID, route d’entrée et route de sortie ;
- langue, viewport et insets ;
- source officielle, fichier utilisé, hash, dimensions naturelles, ratio ;
- mode A/B/C ;
- frame et image rendue ;
- `object-fit`, `object-position`, offsets ;
- rectangles de retour, audio, lecteur, `Suivant`, cards, champs ;
- `scrollHeight`, `clientHeight`, `scrollTop=0`, `scrollTop=max` ;
- `display`, `visibility`, `opacity`, `hidden`, `pointer-events`, z-index ;
- source audio demandée, source audio jouée et état natif ;
- erreurs JS, réseau et bridge ;
- niveau de preuve atteint.

### 16.2 Scénarios obligatoires

#### Parcours Commerce

```text
FR/EN → Commerce → présentation + voix
→ t1, t2, t3, t4 séparément
→ Montre + bonne voix t1..t4
→ questions → guide → capture/revue
```

#### Parcours Restauration

Même parcours pour `r1`, `r2`, `r3`, `r4`, avec vérification de `r4 → RESTAURATION-T5`.

#### Parcours Beauté

Pour chaque spécialité `coiffeur`, `coiffeuse`, `estheticienne`, vérifier `b1`, `b2`, `b4`, les crops spécifiques, la voix de présentation et les fallbacks de guide déclarés.

#### Montre

Pour chaque combinaison pertinente :

```text
arrivée haut / avant audio
arrivée haut / pendant audio
arrivée haut / après audio.ended
bas scrollé / avant audio
bas scrollé / pendant audio
bas scrollé / après audio.ended
```

Vérifier que le lecteur ne recouvre jamais `Suivant` et que le poster n’est ni étiré ni dupliqué.

#### Capture et résultat

- la vidéo de démonstration est distincte d’une prise native ;
- la revue scène 1 met la vidéo en pause lorsque le conseil audio démarre ;
- la caméra réelle ou l’état d’indisponibilité est identifiable ;
- aucun faux MP4 n’est créé par le navigateur ;
- le résultat natif réel et le résultat de maquette ne sont pas confondus ;
- `saved`, `share_opening`, `share_selected`, `share_unknown`, `failed`, `offline` et `no_credit` restent différenciés.

### 16.3 Critères de refus

Refuser la livraison si l’un de ces points arrive :

- un ID historique disparaît ou existe en double dans l’écran actif ;
- une voix FR est jouée après sélection EN, ou inversement ;
- un fallback Beauty est présenté comme une voix dédiée ;
- `Suivant` change de position à l’apparition du lecteur ;
- `s-montre` utilise une extension, duplication ou collage de crops ;
- un contrôle existe dans le DOM mais est hors viewport ou recouvert ;
- le formulaire perd les réponses au changement de langue, clavier ou retour ;
- une simulation est présentée comme paiement, caméra, rendu ou livraison ;
- une réussite Chromium est écrite comme preuve Android ;
- une musique globale est décrite comme appartenant à un seul gabarit alors que le code ne filtre pas par `templateId` ;
- une ressource manquante est remplacée sans provenance.

---

## 17. Conclusion transmissible à l’ingénieur

Ne réécris pas VITRINE VIDÉO. Consolide la couche adaptive existante en un gestionnaire central qui connaît chaque ID, route, mode, asset, crop, voix, contrôle et niveau de preuve.

Utilise :

- **A** pour protéger une composition aplatie réellement statique ;
- **B** pour les ressources séparées, cards, formulaires et états dynamiques ;
- **C** pour une planche conservée avec des contrôles DOM réels et des valeurs dynamiques.

Ne traite pas les pixels imprimés comme des actions. Ne déplace pas les contrats natifs. Ne crée pas de voix. Ne change pas les quatre modèles Commerce, les quatre modèles Restauration, les trois spécialités Beauté ou leurs IDs.

Pour `s-montre`, affiche une seule composition `831×1893`, proportionnelle et scrollable. N’utilise pas `montre-header` ou `montre-presenter` pour reconstruire l’écran. Le bouton et le lecteur occupent le même slot ; `Suivant` possède son propre slot et reste accessible.

Pour l’audio, sépare voix de présentation, guides de scènes et musique de rendu. Le code métier actuel ne désigne pas un gabarit unique autorisé à utiliser toute la bibliothèque musicale : `VitrineRenderEngine` ouvre le catalogue global pour tout `audioProfile` non nul. Documente ce fait sans le corriger dans l’UI.

Enfin, prouve séparément l’inspection, les captures, le navigateur, la simulation, l’émulateur et Android réel. Une maquette visible n’est pas une fonction réelle ; un nœud DOM n’est pas une visibilité ; un test accéléré n’est pas une écoute naturelle ; un APK compilé n’est pas une validation téléphone.

**État de cette mission :** seule cette directive documentaire a été produite. Aucun code applicatif, asset métier, audio, bridge, contrat, serveur, compilation ou APK n’a été modifié ou lancé pendant cette phase.
