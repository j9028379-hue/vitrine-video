# Restauration — analyse de lisibilité parallèle

Date : 2026-11-25. Cette analyse est séparée de l'adaptation Coiffeur ; aucune règle Restauration n'a été modifiée dans cette passe.

## Constat

La copie est lisible à `360×800` et `430×932` : pas de débordement horizontal, titre à `23 px`, texte d'aide à `14 px`, texte des cartes à `12 px`, et les six contrôles visibles. Le rendu existant est conservé dans `compact-fr-presentation-resto.png`.

À `320×640`, la copie elle-même reste lisible et le DOM ne présente pas d'erreur JavaScript ni de débordement horizontal, mais le contenu vertical dépasse la zone centrale :

- zone de contenu : `436 px` de haut ;
- contenu défilable : `565 px` ;
- la troisième carte commence vers `y=503` et s'étend jusqu'à `y=606` ;
- le footer fixe commence vers `y=509` ; son bouton d'écoute est vers `y=516–566` et `Suivant` vers `y=575–625` ;
- le footer recouvre donc le début de la troisième carte dans la capture initiale. Le contenu reste atteignable par le scroll vertical, mais ce n'est pas une présentation initiale entièrement dégagée.

La capture de reproduction est `restauration-readability-320x640-fr.png`.

## Cause probable

Il s'agit d'une contrainte de hauteur et de superposition du footer, pas d'un texte absent ou d'une taille de police nulle. Le composant `.adaptive-reference-presentation` garde le footer audio en position superposée tandis que les trois cartes conservent leur hauteur. À `360×800` et au-dessus, l'espace suffit ; à `320×640`, il faut soit faire défiler, soit réserver explicitement la hauteur du footer / réduire l'espacement compact.

## Suite recommandée

Pour une correction dédiée, choisir explicitement entre :

1. une zone centrale défilable avec un padding bas égal à la hauteur du footer et un indice de défilement ; ou
2. une variante `max-width:360px` qui réduit les cartes et leur espacement afin de garder la troisième carte au-dessus du footer.

Cette décision n'a pas été appliquée dans la présente passe afin de maintenir le périmètre de la retouche beauté sur Coiffeur et de ne pas toucher à Coiffeuse/Esthéticienne.
