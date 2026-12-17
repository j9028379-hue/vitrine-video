# Coiffeur — adaptation plein écran et contrôles sans superposition

Date de vérification : 2026-11-25.

## Diagnostic et adaptation

Le rendu direct de l'application confirmait que les bandes blanches provenaient du ratio de l'affiche Coiffeur (`768/1376 = 0,55814`), plus large que les ratios des téléphones portrait.

Coiffeur utilise maintenant la composition plein écran validée pour cette référence :

- le cadre occupe le viewport sûr ;
- l'image de référence reste un élément image inchangé, avec `object-fit: cover` et `object-position: 18% center` ;
- le visage, le torse, les mains et le décor central restent visibles aux deux tailles ;
- le bandeau `Coiffure` live est décalé vers la droite et reste entièrement dans le viewport ;
- le bouton d'écoute, le lecteur et `Suivant` ont chacun un seul contrôle live visible selon l'état ;
- les anciennes zones aplaties sont couvertes par des morceaux d'occlusion non interactifs (`pointer-events: none`) ; elles ne créent donc ni seconde commande ni seconde zone cliquable ;
- la grande occlusion blanche du retour a été supprimée : le masque `back` Coiffeur est retiré de la liste des parties créées, car le vrai bouton live couvre déjà l'ancien bouton ; seul le petit bouton live reste visible ;
- les masques audio et `Suivant` contiennent les contrôles live dans les deux viewports et le masque du badge contient le badge live ;
- les boutons de retour des écrans Commerce, Restauration, Coiffeuse et Esthéticienne ont été contrôlés séparément ; ils n'utilisent pas cette grande occlusion Coiffeur ;
- aucun fond blanc ou flou n'est utilisé pour remplir les marges ;
- aucun asset de référence n'a été régénéré ou modifié.

Le compromis géométrique nécessaire pour supprimer les bandes est limité aux marges latérales extérieures de l'affiche, qui sortent légèrement du viewport lors de l'adaptation à la hauteur. Les éléments importants et les commandes fonctionnelles restent dans le viewport.

## Vérification audio naturelle

Le script de capture a utilisé la voix déjà présente `assets/audio/vo-presentation-coiffeur.mp3`, a attendu la lecture native jusqu'à `audio.ended === true`, puis a vérifié le retour du bouton d'écoute. Aucun `dispatchEvent('ended')` n'a été utilisé.

Résultats réels :

- durée native observée : `12.434292 s` ;
- `320×640` : fin naturelle observée, bouton d'écoute revenu, lecteur masqué, `Suivant` sans chevauchement, zéro erreur JavaScript ;
- `430×932` : fin naturelle observée, bouton d'écoute revenu, lecteur masqué, `Suivant` sans chevauchement, zéro erreur JavaScript.

Le détail machine-readable est dans `coiffeur-natural-end-report.json`. Le rapport trois états a été rafraîchi dans `coiffeur-three-states-report.json` pour les états audio ; sa géométrie historique de masque `back` est remplacée par `coiffeur-back-button-zoom-audit.json`, qui fait foi pour le bouton Retour final.

## Six captures complètes

Chaque fichier montre le viewport entier, sans découpe du bas :

- `320x640-coiffeur-cover-before.png`
- `320x640-coiffeur-cover-during.png`
- `320x640-coiffeur-cover-after.png`
- `430x932-coiffeur-cover-before.png`
- `430x932-coiffeur-cover-during.png`
- `430x932-coiffeur-cover-after.png`

Les planches `coiffeur-three-states-small-large.png` et `coiffeur-height-cover-small-large.png` sont des vues de contrôle supplémentaires ; les six fichiers individuels sont la preuve complète.

## Préservation des autres spécialités

Le contrôle multi-spécialités/multi-viewport confirme que `Coiffeuse` et `Esthéticienne` n'ont pas reçu la classe de cover Coiffeur et conservent leurs assets et leur composition indépendante. Voir `beauty-specialties-preservation-check.json`.
