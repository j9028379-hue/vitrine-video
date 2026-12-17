# Retour et superpositions — audit ciblé

Date : 2026-11-25.

Le défaut observé sur Coiffeur venait de l'élément d'occlusion `data-cover-part="back"` : sa grande ellipse blanche restait visible derrière le vrai petit bouton. Le masque est maintenant `display:none` pour Coiffeur uniquement ; le bouton live conserve son cercle, son ombre et sa flèche.

Les écrans contrôlés à `320×640`, `360×800` et `430×932` sont :

- Présentation Commerce ;
- Présentation Restauration ;
- Présentation beauté Coiffeur ;
- Présentation beauté Coiffeuse ;
- Présentation beauté Esthéticienne.

Résultat :

- Coiffeur : occlusion `back` absente visuellement, bouton live seul ;
- Coiffeuse et Esthéticienne : pas de masque Coiffeur, apparence validée conservée ;
- Commerce et Restauration : bouton `adaptive-back` standard, sans masque Coiffeur ;
- zéro erreur JavaScript sur les trois tailles.

Les géométries et états sont conservés dans `back-button-and-resto-audit.json`.
