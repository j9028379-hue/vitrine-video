# Diagnostic de surface plein écran — V10

Ce document distingue la mesure du navigateur, l’ingénierie CSS de prolongement et la comparaison visuelle. Il ne constitue pas une validation Android.

## Défaut confirmé sur « Écoute bien »

La ressource officielle utilisée par le pilote est `assets/images/montre.webp` en français et `assets/images/en/montre-en.webp` en anglais.

- Dimensions natives : **831 × 1893 px**.
- Ratio uniforme : **831 / 1893 = 0,438986**.
- Cible demandée : **320 × 640 CSS px**.
- Comme `320 / 640 = 0,5`, un affichage `contain` qui protège toute la composition donne environ `281 × 640 px`, soit environ **19,5 px de chaque côté** avant extension du décor.
- Mesure réelle du pilote Chromium courant à la cible 320 × 640 : surface `.adaptive-template-poster-viewport` **318,42 × 636,84 px**, cadre de composition **279,55 × 636,84 px**, gutter mesuré **19,43 px par côté**. Cette légère différence avec 320 × 640 provient de la mise à l’échelle du téléphone de prévisualisation desktop (`calculateCanvasFit`), pas d’un redimensionnement non uniforme de l’affiche.
- Le pilote enregistre également la source effective, les rectangles Retour / Écouter / lecteur / Suivant et la valeur `object-fit: contain` dans `v10-montre-pilot/pilot-audit.json`.

### Origine exacte des anciennes bandes

Le cadre précédent avait `background: #F6F5F1` et ne faisait que la largeur proportionnelle de l’affiche. Les pixels extérieurs n’étaient donc pas une partie de la composition : ils révélaient directement le fond clair du conteneur. Les contrôles étaient eux-mêmes positionnés en pourcentage du cadre étroit, ce qui explique que leur alignement restait correct dans l’affiche mais que les côtés semblaient vides.

### Correction retenue

- **Couche surface :** le viewport adaptatif existant continue à suivre la surface utile ; le chemin `calculateCanvasFit` et la prise en compte des insets ne sont pas remplacés.
- **Couche décor :** un élément non interactif `.adaptive-poster-edge-extension` occupe la surface derrière le cadre. Pour `montre`, le bord gauche décoratif de la ressource localisée est repris à la même échelle verticale. Le bord droit de `montre.webp` contient la bulle et le pointeur aplatis : il n’est volontairement pas copié ; il est prolongé par un dégradé CSS échantillonné dans les couleurs de la même ressource.
- **Couche composition :** le cadre officiel reste proportionnel, `object-fit: contain`, sans étirement ni coupe du personnage, du logo, de la bulle, des flèches, des textes ou du pointeur.
- **Couche contrôles :** `montre-back`, `montre-hot`, `montre-track` et `montre-next` restent des éléments DOM séparés, peints et visibles. Leurs positions suivent le cadre de composition ; aucun bouton transparent ni hitbox invisible n’est posé sur l’image. Le même contrat est maintenant vérifié par l’audit pour les posters Accueil, Commerce, Restauration, Beauté, tournage et résultat.

Le compromis restant est donc explicite : le très petit gutter droit de « Écoute bien » est un prolongement colorimétrique discret, et non une fausse répétition de la bulle ou du pointeur. Le fichier original n’est pas modifié.

## Politique appliquée aux autres familles

Les ressources portrait ne partagent pas toutes le même ratio et ne reçoivent pas un `cover` global :

| Écran / famille | Ressource principale FR (EN correspondante) | Dimensions FR | Traitement des côtés |
|---|---|---:|---|
| Accueil `s-intro` | `presentation-accueil.webp` / `en/presentation-accueil-en.webp` | 831×1891 | Dégradé décoratif bleu, blanc et vagues orange/bleu ; aucun bord de poster copié car ses pixels extérieurs portent des vignettes/textes. |
| Présentation Commerce | `presentation-commerce.webp` / `en/presentation-commerce-en.webp` | 831×1893 | Dégradé clair et vagues existantes ; image contenue, commandes live séparées. |
| Présentation Restauration | `presentation-resto.webp` / `en/presentation-resto-en.webp` | 831×1893 | Dégradé photo sombre/clair puis vagues orange dérivé de l’affiche ; image contenue, commandes audio séparées. |
| Formats Restauration | `formats-resto.webp` / `en/formats-resto-en.webp` | 831×1893 | Dégradé blanc/orange ; la planche complète reste contenue et les quatre boutons sont peints comme vrais contrôles. |
| Préparation caméra `s-film-intro` | `scene-film-intro.webp` / `en/scene-film-intro-en.webp` | 831×1893 | Dégradé photo bleu/beige puis vagues de marque ; pas de répétition du visage, du mégaphone ou du CTA. |
| Présentations Beauté | `presentation-references/coiffeur-fr.webp`, `coiffeuse-fr.webp`, `estheticienne-fr.webp` | 768×1376 ou 1408×3040 | Coiffeur conserve son cadrage `cover` explicite déjà validé, avec le point focal contrôlé ; Coiffeuse/Esthéticienne conservent leur ratio et utilisent un champ latéral sans répéter la personne. |
| Résultat `s-result` | `video-result.webp` / `en/video-result-en.webp` | 831×1893 | Dégradé clair et vagues de bas de page ; le digit 3/2/1/0 reste dynamique, les actions restent celles du code existant. |
| « Écoute bien » `s-montre` | `montre.webp` / `en/montre-en.webp` | 831×1893 | Bord gauche décoratif contrôlé + gradient droit spécifique, sans doublon de bulle/pointeur. |

Les écrans qui utilisent déjà une composition live non aplatie, une liste défilable ou une image `cover` pleine surface n’ont pas reçu de moteur concurrent ni de recadrage global.

## Deux sources « Écoute bien »

La référence actuelle et l’ancienne candidate ne sont pas le même fichier :

- Référence officielle aplatie actuelle : [`montre.webp`](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/montre.webp), 831×1893, avec logo, bulle, flèches et pointeur intégrés.
- Ancienne candidate isolée : [`adaptive-crops/montre-presenter.webp`](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/adaptive-crops/montre-presenter.webp), 470×940 ; [`montre-header.webp`](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/adaptive-crops/montre-header.webp), 831×190. Ces crops sont conservés pour provenance et comparaison historique, mais ne remplacent pas silencieusement l’affiche officielle.

Les captures du pilote avant / pendant / après et les comparaisons côte à côte sont dans [`../v10-montre-pilot/`](../v10-montre-pilot/). Les captures globales FR/EN aux trois tailles sont listées dans [`README.md`](./README.md).

## Contrôle visuel groupé effectué

Les captures finales ont été inspectées pour les cas représentatifs suivants :

- 320 × 640 : Accueil, Restauration quatre choix, préparation caméra, résultat, Beauté et « Écoute bien » ;
- FR et EN dans l’audit global ;
- 360 × 800 et 430 × 932 dans le même audit ;
- avant / pendant / après audio pour « Écoute bien » dans les six combinaisons FR/EN × viewport ;
- stabilité verticale de « Suivant » pendant la lecture et séparation des zones tactiles.

Les divergences restantes sont limitées aux contrôles dynamiques et au gradient latéral droit de « Écoute bien », qui est documenté ci-dessus. Aucune caméra, prise, scène, voix, montage, route, donnée, crédit, Pass ou bridge Android n’a été remplacé.
