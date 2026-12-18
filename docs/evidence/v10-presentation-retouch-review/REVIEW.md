# Revue des retouches — présentations beauté et Restauration

**État de cette branche :** les présentations beauté précédemment acceptées sont conservées ; le correctif Coiffeur retire la partie d'occlusion `back` et a reçu un audit DOM/zoom dédié. Le parcours Restauration est restauré avec les planches officielles, sans composition compacte à trois cartes.

Cette revue ne constitue ni une écoute humaine des MP3, ni une vérification Android réelle, ni une autorisation de compilation finale.

## Comparaison beauté

- `three-specialties-small-large-reference-before-during.png` : Coiffeur, Coiffeuse et Esthéticienne ensemble, en 320×640 et 430×932, avec référence, avant, pendant et après lecture.
- `comparisons/comparison-320x640-coiffeuse.png` et `comparisons/comparison-430x932-estheticienne.png` : vérification détaillée des deux scènes concernées.
- `message-overlap-risk-before-compromise.png` : contrôle de la zone à risque avant le compromis.

## Correction Coiffeur

Le rendu utilise l'image de référence inchangée, en plein écran. Le masque imprimé `data-cover-part="back"` n'est plus créé pour Coiffeur : il ne reste donc pas d'ellipse blanche, de ligne ou de trace bleue imprimée derrière le vrai bouton Retour. Le bouton live reste un contrôle DOM accessible, avec un cercle blanc, une ombre et une flèche.

L'audit ciblé est dans `coiffeur-adaptation/coiffeur-back-button-zoom-audit.json` et ses sources visuelles zoomées :

- `coiffeur-adaptation/320x640-coiffeur-back-zoom-source.png` ;
- `coiffeur-adaptation/430x932-coiffeur-back-zoom-source.png`.

Le rapport mesure un bouton de `44×44` aux deux viewports, `maskBackCount: 0`, aucun message JavaScript et un pseudo-élément blanc visible. Les captures montrent visuellement le bouton et son arrow sans résidu imprimé derrière.

## Parcours Restauration corrigé

Le parcours à utiliser est `restauration-flow/` :

1. secteur Restauration ;
2. `presentation-resto.webp` / `presentation-resto-en.webp` en plein écran ;
3. voix existante (`vo-secteur-resto.mp3` et version anglaise), audio live séparé et `Suivant` ;
4. `formats-resto.webp` / `formats-resto-en.webp` ;
5. quatre formats existants `Plat du jour`, `Avant / Après`, `Ton savoir-faire`, `Ta promo` — et leurs libellés anglais — avec les crops `resto-1.webp` à `resto-4.webp`.

L'audit `restauration-flow/restauration-flow-audit.json`, produit par `tools/test_v10_resto_flow.cjs`, couvre français et anglais aux viewports `320×640`, `360×800` et `430×932`. Il vérifie l'absence de cartes adaptatives dans la présentation, le plein écran proportionnel des planches officielles (`object-fit: cover` avec points focaux contrôlés `0%`, `18%` et `30%` selon l'écran et la taille), la voix existante jusqu'à sa fin native, le remplacement du bouton d'écoute par le lecteur, le retour après `ended`, l'identité et la stabilité de `Suivant`, les quatre choix et la transition vers `s-montre` avec le bon `state.format`. Les captures de comparaison `_cover-*.png`, `_cover320-*.png` et `_formats-cover320-*.png` documentent le compromis de cadrage avant le choix final.

La variante compacte à trois cartes est **explicitement rejetée**. L'ancien audit `coiffeur-adaptation/restauration-readability-audit.*` est désormais marqué historique/invalide et ne doit pas être cité comme validation.

## Vérifications exécutées

- Présentations beauté : états avant, pendant et après lecture à `320×640` et `430×932` ;
- voix Coiffeur jusqu'à la fin native et retour du bouton d'écoute ;
- audit DOM/zoom du Retour Coiffeur, sans partie `back` ;
- parcours Restauration depuis le secteur, en français et en anglais, à `320×640` et `430×932` ;
- chargement des quatre crops et sélection correcte de `r1` à `r4` ;
- aucun `pageErrors` dans les audits concernés ;
- aucune image régénérée et aucune image officielle modifiée.

Aucune compilation Android, APK ou validation physique n'a été effectuée. La correspondance humaine du contenu des voix reste séparée et n'est pas déclarée par ces captures.
