# Coiffeur — adaptation plein écran responsive

Date de vérification : 2026-11-25.

## Diagnostic

Le rendu direct de l'application confirmait que les bandes blanches existaient dans `s-presentation-beaute` : elles n'étaient pas seulement un effet de la planche comparative. Elles provenaient du ratio de l'affiche Coiffeur (`768/1376 = 0,55814`), plus large que les ratios des téléphones portrait.

## Adaptation appliquée

Coiffeur utilise maintenant la même logique de composition plein écran que les présentations beauté validées :

- le cadre utilise la hauteur sûre disponible du viewport ;
- l'image de référence reste naturelle (`object-fit: cover`, sans déformation) ;
- le point focal responsive conserve le visage, le torse, les mains et le décor central du coiffeur ;
- les commandes DOM réelles remplacent les contrôles aplatis à leur nouvelle position responsive ;
- des masques de composition non interactifs empêchent les anciens textes/boutons aplatis de dépasser autour des contrôles réels ;
- aucune bande blanche ni extension floue n'est utilisée ;
- aucun asset de référence n'a été régénéré ou modifié.

Le compromis géométrique nécessaire pour supprimer les bandes est limité aux marges latérales extérieures de l'affiche, qui sortent légèrement du viewport lorsque l'affiche est adaptée à la hauteur. Les éléments importants et les commandes fonctionnelles restent visibles dans les deux formats contrôlés.

## Preuves après correction

- `320x640-coiffeur-cover-idle.png`
- `320x640-coiffeur-cover-playing.png`
- `430x932-coiffeur-cover-idle.png`
- `430x932-coiffeur-cover-playing.png`
- `coiffeur-height-cover-small-large.png` — comparaison petit/grand téléphone avec la limite exacte du viewport matérialisée en orange.
- `coiffeur-cover-report.json` — mesures DOM et vérifications de géométrie.
- `beauty-specialties-preservation-check.json` — Coiffeuse et Esthéticienne vérifiées sans la classe Coiffeur.
