# Coiffeur — adaptation plein écran et contrôles sans superposition

Date de vérification : 2026-11-25.

## Diagnostic

Le rendu direct de l'application confirmait que les bandes blanches existaient dans `s-presentation-beaute` : elles n'étaient pas seulement un effet de la planche comparative. Elles provenaient du ratio de l'affiche Coiffeur (`768/1376 = 0,55814`), plus large que les ratios des téléphones portrait.

## Adaptation appliquée

Coiffeur utilise la même logique de composition plein écran que les présentations beauté validées :

- le cadre utilise la hauteur sûre disponible du viewport ;
- l'image de référence reste naturelle (`object-fit: cover`, sans déformation) ;
- le point focal responsive conserve le visage, le torse, les mains et le décor central du coiffeur ;
- le bandeau `Coiffure` live couvre l'ancien bandeau aplati et son bord droit est nettoyé avec un fragment du même asset existant ;
- `Suivant` utilise une seule composition live bleue/orange qui couvre l'ancien bouton aplati ;
- le bouton d'écoute et le lecteur de lecture couvrent eux aussi leur état aplati, sans bord rouge/orange parasite ;
- les contrôles restent de vrais éléments DOM, cliquables et séparés de l'image ;
- aucune bande blanche ou extension floue n'est utilisée ;
- aucun asset de référence n'a été régénéré ou modifié.

Le compromis géométrique nécessaire pour supprimer les bandes est limité aux marges latérales extérieures de l'affiche, qui sortent légèrement du viewport lorsque l'affiche est adaptée à la hauteur. Les éléments importants et les commandes fonctionnelles restent visibles dans les deux formats contrôlés.

## États avant / pendant / après écoute

Pour chaque téléphone, trois captures ont été produites :

- `320x640-coiffeur-cover-before.png`
- `320x640-coiffeur-cover-during.png`
- `320x640-coiffeur-cover-after.png`
- `430x932-coiffeur-cover-before.png`
- `430x932-coiffeur-cover-during.png`
- `430x932-coiffeur-cover-after.png`

Le rapport `coiffeur-three-states-report.json` confirme l'absence de chevauchement lecteur / `Suivant`, le retour du bouton d'écoute après l'événement `ended` et zéro erreur JavaScript.

La comparaison petit/grand au repos est dans `coiffeur-height-cover-small-large.png`. La planche principale avec les six états est `coiffeur-three-states-small-large.png`.
