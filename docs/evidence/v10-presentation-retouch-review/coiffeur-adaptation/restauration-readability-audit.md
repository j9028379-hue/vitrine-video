# Restauration — analyse et correction compacte

Date : 2026-11-25.

## Constat initial

À `320×640`, le contenu Restauration dépassait la zone centrale : la troisième carte commençait sous le footer audio fixe et apparaissait presque cachée. À `360×800` et `430×932`, la composition initiale était déjà lisible et ne devait pas être redessinée.

## Correction appliquée

Une règle CSS dédiée à `max-width:330px` compacte uniquement Restauration sur le très petit viewport :

- cartes réduites à environ `78 px` de haut ;
- images de cartes à `90×62 px` ;
- espacements, marges et CTA réduits sans supprimer de texte ;
- titre et texte d'aide restent présents et lisibles ;
- le footer audio et `Suivant` restent inchangés ;
- aucun changement n'est appliqué à `360×800` ou `430×932`.

Résultat vérifié à `320×640` : les trois cartes sont entièrement dans la zone centrale, avec le bas de la troisième carte vers `y=476`, avant le footer qui commence vers `y=509`. Le scroll vertical n'est plus nécessaire pour découvrir la troisième carte au repos.

La capture de reproduction corrigée est `restauration-readability-320x640-fr.png`. Le contrôle multi-viewport est dans `back-button-and-resto-audit.json`.

## Contrôles de non-régression

- `320×640` : trois cartes visibles, aucun débordement horizontal, zéro erreur JavaScript ;
- `360×800` : règles compactes non appliquées, composition validée conservée ;
- `430×932` : composition validée conservée ;
- français et anglais : texte présent et boutons visibles.
