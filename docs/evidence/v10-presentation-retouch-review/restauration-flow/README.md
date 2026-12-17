# Parcours Restauration corrigé

Date de vérification : 2026-11-25.

Cette série montre le parcours réel, atteint depuis le secteur Restauration, sans composition compacte à trois cartes. Les posters officiels sont centrés avec leur ratio natif `831×1893` ; les éventuelles bandes blanches latérales sont intentionnelles et évitent toute déformation ou découpe :

1. présentation officielle `presentation-resto.webp` ou `presentation-resto-en.webp` ;
2. voix existante et contrôle audio live ;
3. `Suivant` vers l'écran des formats ;
4. planche officielle `formats-resto.webp` ou `formats-resto-en.webp` ;
5. quatre contrôles live `r1` à `r4`, avec les crops officiels `resto-1.webp` à `resto-4.webp`.

## Captures

- Français : les séries `fr-320x640-*`, `fr-360x800-*` et `fr-430x932-*` pour présentation, lecture, retour après écoute et formats.
- Anglais : les séries `en-320x640-*`, `en-360x800-*` et `en-430x932-*` pour présentation, lecture, retour après écoute et formats.

Les captures `*-presentation-playing.png` montrent le lecteur live pendant la lecture ; `*-presentation-after.png` montre le retour du bouton d'écoute après la fin native de la voix existante. Le test attend réellement `ended` après lecture complète du MP3, sans pause ni événement synthétique. Le contrôle `Suivant` reste séparé et atteignable ; son rendu et son emplacement restent fixes avant, pendant et après la lecture.

## Audit machine-readable

`restauration-flow-audit.json` est produit par `tools/test_v10_resto_flow.cjs`. Il couvre les deux langues, `320×640` et `430×932`, le chargement des planches officielles, la voix correspondante, l'absence des anciennes cartes adaptatives, les quatre modèles, les quatre crops non vides et la transition correcte de chaque sélection vers `s-montre` avec le bon `state.format`.

## Limites

La preuve est une vérification Chromium du parcours et des contrôles DOM. Elle ne constitue pas une compilation Android, un APK, une validation sur appareil physique ni une écoute humaine de la voix. Aucune compilation finale n'a été lancée.
