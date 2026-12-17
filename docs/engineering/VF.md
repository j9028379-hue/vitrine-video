# Méthode VF — fidélité des références et intégration fonctionnelle

**VF** est le nom donné ici à la méthode suivie pour analyser les références visuelles, retrouver leur place dans le parcours et intégrer fidèlement leur intention dans l'application sans confondre une image de maquette avec une interface interactive.

VF signifie ici **fidélité vérifiable** : une ressemblance visuelle n'est pas considérée comme terminée tant que le chemin, les ressources, les contrôles et les états réels n'ont pas été contrôlés séparément.

## 1. Distinguer les sources avant de modifier

### 1.1 Originaux de la maquette interactive

Les originaux historiques se trouvent principalement dans :

- `vitrine-video-app/src/main/assets/mockup/v10/index.html` ;
- les écrans `.screen` et leurs IDs (`s-presentation-resto`, `s-presentation-beaute`, etc.) ;
- les anciennes images nommées `presentation-*.webp`, `formats-*.webp` et les hotspots `.presentation-hot` ;
- les lecteurs `.presentation-track` et les boutons historiques associés.

Ces éléments sont la provenance de la maquette et du parcours. Une image originale peut contenir du texte, un personnage et des boutons aplatis dans ses pixels. Elle ne doit pas être décrite comme un bouton live simplement parce qu'un hotspot historique existe au-dessus.

### 1.2 Images choisies et validées pour l'adaptation

Les images utilisées comme références séparées sont notamment :

- `assets/images/presentation-references/coiffeur-fr.webp` ;
- `assets/images/presentation-references/coiffeuse-fr.webp` ;
- `assets/images/presentation-references/estheticienne-fr.webp` ;
- les images ciblées de `assets/images/adaptive-crops/`.

Ce sont les assets choisis pour composer l'écran adaptatif. Ils restent des fichiers image : VF ne les régénère pas, ne les étire pas et ne les retouche pas pour effacer un bouton. Si une ancienne forme est présente dans leurs pixels, elle doit être gérée par composition CSS et contrôle live, avec une preuve visuelle et géométrique.

Dans les rapports, toujours écrire explicitement si un fichier est :

- l'original aplati conservé pour provenance ;
- l'image choisie comme référence de composition ;
- un crop validé utilisé dans une carte ;
- un élément DOM live qui porte l'action.

## 2. Retrouver le bon écran et sa place dans le parcours

1. Lire l'ordre `ORDER` dans `index.html` et les transitions `goTo()`.
2. Identifier le secteur, la spécialité, le format et la langue qui déterminent l'écran.
3. Vérifier l'ID de l'écran dans `index.html` et le code qui le reconstruit dans `adaptive-v10-ui.js`.
4. Rejouer le chemin réel depuis le début : secteur, spécialité, présentation, format, puis écran suivant.
5. Ne jamais valider une capture obtenue en affichant directement une URL si elle n'a pas aussi été atteinte par le parcours attendu.

Pour les écrans beauté, la sélection `state.specialty` détermine le fichier dans `refreshBeautyPresentation()`. Pour Commerce et Restauration, les configurations de présentation définissent séparément le texte, les cartes, la voix et l'action suivante.

## 3. Retrouver les ressources et les voix

Chercher les références dans les deux endroits suivants :

- les `src`, `data-img-fr`, `data-img-en` et chemins de crops dans `index.html` / `adaptive-v10-ui.js` ;
- les appels `new Audio()` et `registerSpokenAudio()` dans `index.html`.

Les voix beauté existantes sont actuellement mappées ainsi :

- `coiffeur` → `assets/audio/vo-presentation-coiffeur.mp3` ;
- `coiffeuse` → `assets/audio/vo-presentation-coiffeuse.mp3` ;
- `estheticienne` → `assets/audio/vo-presentation-esth.mp3`.

La présentation Restauration utilise `assets/audio/vo-secteur-resto.mp3`, et la présentation Commerce utilise `assets/audio/vo-secteur-commerce.mp3`.

VF interdit de générer une nouvelle voix pour corriger un problème de layout. Il faut conserver l'asset audio existant, contrôler son chargement et vérifier la transition native `ended` si la demande porte sur la lecture réelle.

## 4. Préserver l'apparence sans recopier un écran aplati

L'intégration suit cette séparation :

- l'image validée illustre la scène ;
- le texte important est rendu dans des éléments accessibles ;
- les boutons et lecteurs sont de vrais éléments DOM ;
- les images originales de la maquette peuvent être conservées dans le package ou le stash pour provenance, mais ne doivent pas recouvrir l'UI live ;
- les formes nécessaires pour cacher un ancien contrôle sont non interactives et ne doivent pas devenir une deuxième commande.

`pageFor()` conserve les IDs et extrait les anciens médias/hotspots. `addCard()`, `addAction()`, `addTrack()` et `normalizeAdaptiveControl()` reconstruisent ensuite l'UI live sans casser les listeners existants.

La fidélité n'est pas seulement le choix des couleurs : il faut préserver le cadrage, l'ordre des blocs, le sens des libellés, le retour, l'action suivante, les états audio et les transitions du parcours.

## 5. Vérifier le fonctionnement réel

Pour chaque écran intégré :

- atteindre l'écran depuis le parcours utilisateur ;
- confirmer la présence de l'image choisie et ses dimensions naturelles ;
- vérifier les textes français et anglais si les deux variantes existent ;
- confirmer que chaque action est un vrai bouton ou champ ;
- cliquer sur écoute et vérifier la demande de la bonne voix ;
- vérifier l'apparition du lecteur, la pause, la reprise et le retour à l'état initial ;
- vérifier que `Suivant` ne bouge pas lorsque le lecteur apparaît ;
- vérifier les limites du viewport et les superpositions ;
- conserver une capture complète et un rapport machine-readable ;
- séparer ce qui est vérifié dans Chromium de ce qui nécessiterait un appareil Android ou une compilation.

Une fin audio simulée avec `dispatchEvent('ended')` ne constitue pas une preuve de lecture naturelle. Pour une preuve naturelle, attendre `audio.ended` sur l'élément audio effectivement joué et enregistrer la durée observée.

## 6. Références de fichiers utiles

- Composition adaptive : `vitrine-video-app/src/main/assets/mockup/v10/adaptive-v10-ui.js`.
- Règles responsive : `vitrine-video-app/src/main/assets/mockup/v10/adaptive-v10-ui.css`.
- Maquette et parcours original : `vitrine-video-app/src/main/assets/mockup/v10/index.html`.
- Références beauté sélectionnées : `vitrine-video-app/src/main/assets/mockup/v10/assets/images/presentation-references/`.
- Références Restauration officielles : `assets/images/presentation-resto.webp`, `assets/images/en/presentation-resto-en.webp`, `assets/images/formats-resto.webp`, `assets/images/en/formats-resto-en.webp`, `assets/images/adaptive-crops/resto-1.webp` à `resto-4.webp`.
- Voix : `vitrine-video-app/src/main/assets/mockup/v10/assets/audio/`.
- Preuves Coiffeur et contrôle du bouton retour : `docs/evidence/v10-presentation-retouch-review/coiffeur-adaptation/`.
- Preuves finales du parcours Restauration : `docs/evidence/v10-presentation-retouch-review/restauration-flow/`.
- Audit browser global historique : `docs/evidence/v10-adaptive-browser/`.

## 7. Ce qui est vérifié et ce qui ne l'est pas

### Vérifié dans la présente branche

- Coiffeur à `320×640` et `430×932`, avant / pendant / après ;
- voix Coiffeur jusqu'à la fin native et retour du bouton d'écoute ;
- absence du grand masque blanc derrière le retour Coiffeur, confirmée par l'audit DOM/zoom (`maskBackCount: 0`) ;
- `Coiffeuse` et `Esthéticienne` conservées après la retouche Coiffeur ;
- parcours Restauration depuis le secteur, avec `presentation-resto.webp` et `presentation-resto-en.webp`, voix existante, audio live, `Suivant`, puis `formats-resto.webp` / version anglaise ;
- quatre modèles Restauration `r1`–`r4`, libellés FR/EN et crops officiels non vides ; chaque sélection atteint `s-montre` avec le bon `state.format` ;
- audit Restauration aux viewports `320×640`, `360×800` et `430×932`, en français et en anglais ;
- variante compacte à trois cartes explicitement rejetée et non revendiquée comme validation.

### Non revendiqué sans contrôle supplémentaire

- validation sur appareil Android physique ;
- compilation finale ou APK produit ;
- mode paysage, toutes les encoches et toutes les densités de police ;
- fin naturelle de toutes les autres voix de l'application ;
- validation visuelle d'écrans qui n'apparaissent pas dans les rapports de cette branche.

Cette distinction doit rester dans les prochains rapports : une capture de référence, un test de route, une preuve d'audio et une compilation ne sont pas interchangeables.
