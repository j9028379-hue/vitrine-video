# Parcours Restauration corrigé

Date de vérification : 2026-11-25.

Cette série montre le parcours réel, atteint depuis le secteur Restauration, sans composition compacte à trois cartes. Les posters officiels remplissent maintenant le viewport avec `object-fit: cover` et un point focal contrôlé : `center 0%` à partir de `360×800`, `center 18%` pour la présentation à `320×640` et `center 30%` pour la planche des quatre formats à `320×640`. Le rendu conserve la proportion native `831×1893`; le cadrage a été comparé visuellement avant validation et les rectangles live sont recalculés dans le même repère que le crop :

1. présentation officielle `presentation-resto.webp` ou `presentation-resto-en.webp` ;
2. voix existante et contrôle audio live ;
3. `Suivant` vers l'écran des formats ;
4. planche officielle `formats-resto.webp` ou `formats-resto-en.webp` ;
5. quatre contrôles live `r1` à `r4`, avec les crops officiels `resto-1.webp` à `resto-4.webp`.

## Captures

- Français : les séries `fr-320x640-*`, `fr-360x800-*` et `fr-430x932-*` pour présentation, lecture, retour après écoute et formats.
- Anglais : les séries `en-320x640-*`, `en-360x800-*` et `en-430x932-*` pour présentation, lecture, retour après écoute et formats.

Les captures `*-presentation-playing.png` montrent le lecteur live pendant la lecture ; `*-presentation-after.png` montre le retour du bouton d'écoute après la fin native de la voix existante. Le test attend réellement `ended` après lecture complète du MP3, sans pause ni événement synthétique. Le contrôle `Suivant` reste séparé et atteignable ; son rendu et son emplacement restent fixes avant, pendant et après la lecture. À `320×640`, le point focal de la présentation privilégie le logo lisible et le personnage (`18%`), tandis que la planche des formats privilégie la lisibilité complète du quatrième choix (`30%`) ; ces deux arbitrages sont conservés dans les preuves comparatives.

## Audit machine-readable

`restauration-flow-audit.json` est produit par `tools/test_v10_resto_flow.cjs`. Il couvre les deux langues, `320×640`, `360×800` et `430×932`, le chargement des planches officielles, les points focaux `cover`, la voix correspondante, l'absence des anciennes cartes adaptatives, les quatre modèles, les quatre crops non vides et la transition correcte de chaque sélection vers `s-montre` avec le bon `state.format`.

## Limites

La preuve est une vérification Chromium du parcours et des contrôles DOM. Elle ne constitue pas une compilation Android, un APK, une validation sur appareil physique ni une écoute humaine de la voix. Aucune compilation finale n'a été lancée.
