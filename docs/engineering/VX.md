# Méthode VX — adaptation responsive des écrans illustrés

**VX** est le nom donné ici à la méthode d'adaptation responsive étudiée sur les compositions validées **Coiffeuse** et **Esthéticienne**, puis appliquée à **Coiffeur**. Elle sert à transformer une référence verticale illustrée en écran utilisable sur plusieurs téléphones sans déformer le personnage, sans ajouter de bande blanche ou floue et sans laisser les commandes aplaties de la référence en concurrence avec les vrais contrôles.

VX est une méthode de composition et de vérification. Ce n'est pas une autorisation de modifier les assets de référence.

## 1. Fichiers de la méthode

| Fichier | Rôle VX |
| --- | --- |
| `vitrine-video-app/src/main/assets/mockup/v10/index.html` | Contient les écrans originaux, les IDs historiques des boutons et lecteurs, l'ordre du parcours et les ressources de la maquette. Il reste la provenance interactive à préserver. |
| `vitrine-video-app/src/main/assets/mockup/v10/adaptive-v10-ui.js` | Construit la couche adaptive, conserve les IDs, déplace les contrôles réels et choisit l'asset selon le secteur ou la spécialité. `refreshBeautyPresentation()` porte les ratios et zones sûres dans `posterLayout`. |
| `vitrine-video-app/src/main/assets/mockup/v10/adaptive-v10-ui.css` | Définit le cadre responsive, `object-fit`, `object-position`, les variables de zones, les masques d'occlusion et les z-index. Les variantes compactes rejetées ne font pas partie de VX. |
| `vitrine-video-app/src/main/assets/mockup/v10/assets/images/presentation-references/` | Contient les images choisies pour les présentations beauté. Elles sont utilisées comme images, jamais réécrites par VX. |
| `vitrine-video-app/src/main/assets/mockup/v10/assets/images/adaptive-crops/` | Contient les crops validés pour les cartes et écrans qui ne nécessitent pas la planche beauté complète. |
| `docs/evidence/v10-presentation-retouch-review/coiffeur-adaptation/` | Conserve les captures, rapports géométriques, rapports audio et audits de non-régression. |

## 2. Procédure VX

### Étape A — partir d'une composition de référence validée

1. Identifier la spécialité et l'écran exact dans le parcours.
2. Vérifier quelle composition a déjà été validée sur les autres spécialités proches.
3. Réutiliser son ingénierie : image séparée, texte live, vrais boutons et zones sûres.
4. Ne pas régénérer l'image, ne pas la retoucher et ne pas la remplacer par une image inventée.

Pour Coiffeur, l'image de travail est `presentation-references/coiffeur-fr.webp`, de taille `768×1376`. Son ratio est `768/1376 = 0,55814`, plus large qu'un téléphone portrait. Le cadre plein écran est donc nécessaire pour éviter les bandes latérales.

### Étape B — préserver les proportions et choisir le cadrage

Le cadre responsive est `.adaptive-beauty-poster-frame` et l'image est `.adaptive-beauty-mascot`.

Pour une image de taille `Iw×Ih` dans un viewport `Vw×Vh`, la couverture suit la logique :

```text
scale = max(Vw / Iw, Vh / Ih)
renderedWidth  = Iw × scale
renderedHeight = Ih × scale
```

L'image utilise `object-fit: cover` uniquement lorsque la référence doit remplir tout le viewport. Le crop autorisé porte sur les marges non essentielles, jamais sur le visage, le torse, les mains, le décor utile, le bandeau ou les contrôles. `object-fit: fill` n'est pas utilisé pour le cover Coiffeur.

Le cadrage Coiffeur est actuellement :

```css
.adaptive-beauty-mascot {
  object-fit: cover;
  object-position: 18% center;
}
```

Le point focal doit toujours être contrôlé visuellement à au moins une petite et une grande largeur. Une modification de `object-position` ne doit pas être acceptée uniquement parce qu'elle cache une forme aplatie.

### Étape C — définir les zones sûres

`refreshBeautyPresentation()` renseigne les variables `--back-*`, `--badge-*`, `--message-*`, `--audio-*` et `--next-*` à partir de `posterLayout`. Les règles de cover Coiffeur appliquent ensuite les positions live nécessaires au cadrage plein écran.

Les valeurs live Coiffeur contrôlées sont :

| Élément | Petit et grand viewport |
| --- | --- |
| Badge `Coiffure` | `left:43%`, `width:51%`, `top:16%`, `height:10%` |
| Zone audio | `left:0`, `width:100%`; le slot reste au niveau `audio` de la référence |
| `Suivant` | `left:13%`, `top:86.5%`, `width:77%`, `height:8.5%` |
| Retour | vrai bouton live, largeur minimale de 44 px ; l'ancienne grande occlusion blanche est masquée pour Coiffeur |

Chaque rectangle doit rester dans le viewport, avec une marge suffisante pour la bordure, l'ombre et la zone tactile. La position visuelle et la position tactile doivent être celles du même élément DOM.

### Étape D — retirer visuellement les contrôles aplatis

Une référence illustrée peut contenir une ancienne forme de bouton ou de lecteur dans ses pixels. VX ne modifie pas l'asset :

- une occlusion CSS non interactive peut couvrir la zone aplatie ;
- elle doit avoir `pointer-events: none` ;
- elle doit être derrière le vrai contrôle live ;
- elle ne doit pas être présentée comme une deuxième commande ;
- le contrôle live doit couvrir la totalité de la forme importante, y compris sa bordure et son ombre ;
- si l'occlusion est plus grande que le bouton live et devient visible comme une forme parasite, elle doit être réduite ou supprimée.

C'est précisément le cas du retour Coiffeur : le masque `data-cover-part="back"` créait une grande forme blanche visible derrière le petit bouton. Le vrai bouton couvre suffisamment la référence ; l'occlusion `back` est donc masquée par la règle Coiffeur. Les masques du badge, de l'audio et de `Suivant` restent nécessaires et sont vérifiés comme non interactifs.

### Étape E — placer les vrais boutons

Les IDs historiques sont conservés :

- `beaute-pres-back` ;
- `beaute-pres-hot` ;
- `beaute-pres-track` ;
- `beaute-pres-next`.

`adaptive-v10-ui.js` les déplace dans la composition live avec `addAction()`, `normalizeAdaptiveControl()` et le slot audio. Les contrôles ne doivent pas être remplacés par un click sur l'image ou par un pseudo-élément CSS.

Les états audio attendus sont :

1. **avant** : `beaute-pres-hot` visible, `beaute-pres-track[hidden]` ;
2. **pendant** : le bouton d'écoute masqué, `beaute-pres-track` visible ;
3. **après** : retour à l'état avant après l'événement natif `audio.ended`.

`Suivant` ne doit pas changer de position lorsque le lecteur apparaît.

### Étape F — traiter les petits écrans sans dégrader les grands

Les règles générales `@media (max-width:390px)` ne doivent pas être utilisées pour dégrader une composition déjà validée sans contrôle comparatif. Une variante compacte de Restauration à trois cartes avait été essayée puis explicitement rejetée : elle n'est ni une référence, ni une règle de production, ni une preuve de fidélité.

Restauration utilise désormais les planches officielles `presentation-resto.webp` et `formats-resto.webp` (avec leurs variantes anglaises), affichées dans leur cadre plein écran. Les quatre modèles restent des contrôles live séparés et utilisent les crops `resto-1.webp` à `resto-4.webp`. Les mêmes principes sont contrôlés à `320×640`, `360×800` et `430×932`; aucune composition compacte à trois cartes n'est validée.

## 3. Contrôles VX obligatoires

Pour chaque adaptation :

- vérifier l'asset et son hash avant/après ;
- vérifier `naturalWidth`, `naturalHeight`, `object-fit` et `object-position` ;
- mesurer le cadre, le visage et les contrôles avec `getBoundingClientRect()` ;
- vérifier qu'aucun élément important ne sort du viewport ;
- vérifier qu'il n'existe qu'une commande visible à chaque emplacement ;
- vérifier `pointer-events`, z-index et couverture des anciennes formes ;
- vérifier les états avant, pendant et après ;
- attendre la fin naturelle de la voix avec `audio.ended`, sans simuler l'événement ;
- contrôler les erreurs JavaScript et les requêtes échouées ;
- refaire un contrôle sur les spécialités qui ne doivent pas changer.

## 4. Exemples déjà testés

Vérifications browser réalisées :

- Coiffeur à `320×640` et `430×932`, avant/pendant/après écoute ;
- voix `vo-presentation-coiffeur.mp3` jusqu'à `audio.ended === true` ;
- Coiffeuse et Esthéticienne à `320×640` et `430×932`, avec absence de la classe `adaptive-beauty-coiffeur-cover` ;
- Présentation Commerce et Restauration avec contrôle de retour ;
- Restauration à `320×640` et `430×932` avec les planches officielles; l'audit de parcours couvre également la langue anglaise et les quatre sélections `r1`–`r4`.
- Coiffeur avec audit DOM/zoom dédié à `320×640` et `430×932`, sans masque `back` résiduel.

Les preuves détaillées sont dans `docs/evidence/v10-presentation-retouch-review/coiffeur-adaptation/` et `docs/evidence/v10-presentation-retouch-review/restauration-flow/`.

## 5. Limites et éléments restant à contrôler

VX a été contrôlée dans Chromium avec les viewports indiqués. Cela ne constitue pas une preuve de compilation Android, de rendu sur appareil physique, de mode paysage, de toutes les tailles avec encoche ou de toutes les configurations de police système.

La fin naturelle a été vérifiée pour la voix Coiffeur. Il ne faut pas en déduire que chaque autre voix ou chaque écran audio a reçu la même preuve dans cette passe. Une future adaptation doit refaire le contrôle complet, surtout si elle change le cadrage ou le slot audio.
