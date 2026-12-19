# Diagnostic de surface plein écran — V10

Ce document distingue la mesure du navigateur, l’ingénierie CSS de prolongement et la comparaison visuelle. Il ne constitue pas une validation Android.

## Défaut confirmé sur « Écoute bien »

La ressource officielle utilisée par le pilote est `assets/images/montre.webp` en français et `assets/images/en/montre-en.webp` en anglais.

- Dimensions natives : **831 × 1893 px**.
- Ratio uniforme : **831 / 1893 = 0,438986**.
- Cible demandée : **320 × 640 CSS px**.
- Dans l’ancienne stratégie, comme `320 / 640 = 0,5`, un affichage `contain` qui protégeait toute la composition donnait environ `281 × 640 px`, soit environ **19,5 px de chaque côté** avant extension du décor.
- À 320 × 640, la surface utile reste mesurée dans le JSON ; la stratégie corrective fait maintenant atteindre à la composition Montre toute sa largeur utile, avec un gutter latéral calculé à **0 px**. Sa hauteur native proportionnelle dépasse la surface et est exposée par le scroll vertical du viewport.
- Le pilote enregistre la source effective, la surface, le cadre proportionnel, le scroll, les rectangles Retour / Écouter / lecteur / Suivant et la valeur `object-fit: contain` dans `v10-montre-pilot/pilot-audit.json`.

### Origine exacte des anciennes bandes

Le cadre précédent avait `background: #F6F5F1` et ne faisait que la largeur proportionnelle de l’affiche. Les pixels extérieurs n’étaient donc pas une partie de la composition : ils révélaient directement le fond clair du conteneur. Les contrôles étaient eux-mêmes positionnés en pourcentage du cadre étroit, ce qui explique que leur alignement restait correct dans l’affiche mais que les côtés semblaient vides.

### Correction retenue

- **Couche surface :** le viewport adaptatif existant continue à suivre la surface utile ; le chemin `calculateCanvasFit` et la prise en compte des insets ne sont pas remplacés.
- **Couche décor :** pour `montre`, aucun élément `.adaptive-poster-edge-extension` n’est créé. La ressource aplatie ne fournit pas de fond latéral isolable proprement ; il serait incorrect de réutiliser son bord ou de fabriquer une bande. Le viewport expose donc la composition unique à sa largeur native et permet un défilement vertical propre lorsque le ratio dépasse la hauteur du téléphone.
- **Couche composition :** le cadre officiel reste proportionnel à la largeur, sans étirement, sans copie latérale et sans coupe permanente du personnage, du logo, de la bulle, des flèches, des textes ou du pointeur. Le scroll donne accès au bas complet.
- **Couche contrôles :** `montre-back`, `montre-hot`, `montre-track` et `montre-next` restent des éléments DOM séparés, peints et visibles. Leurs positions suivent le cadre de composition ; aucun bouton transparent ni hitbox invisible n’est posé sur l’image. Le même contrat est vérifié par l’audit pour les posters Accueil, Commerce, Restauration, Beauté, tournage et résultat.

Le compromis restant est donc explicite : sur les téléphones plus courts, le bas de l’affiche est atteint par défilement vertical plutôt que par une bande latérale artificielle. Le fichier original n’est pas modifié.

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
| « Écoute bien » `s-montre` | `montre.webp` / `en/montre-en.webp` | 831×1893 | Aucun raccord latéral : composition unique à 100 % de la largeur, ratio natif, défilement vertical propre si nécessaire. |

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

Les divergences restantes sont limitées aux contrôles dynamiques et au compromis de défilement vertical sur les surfaces plus courtes. Aucune caméra, prise, scène, voix, montage, route, donnée, crédit, Pass ou bridge Android n’a été remplacé.
