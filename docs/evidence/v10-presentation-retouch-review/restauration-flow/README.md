# Parcours Restauration — poster officiel interactif

Date de vérification : 2026-11-25.

Cette série vérifie le parcours réel depuis le secteur Restauration, en français et en anglais, à `320×640`, `360×800` et `430×932`. Le contrat retenu est celui de la référence officielle : la présentation et la planche des formats restent des surfaces poster responsives, tandis que les actions sont portées par de vrais contrôles HTML superposés.

## Contrat vérifié

1. **Présentation** : `presentation-resto.webp` ou `presentation-resto-en.webp` reste visible dans `.adaptive-resto-poster-frame`. Aucun doublon `.adaptive-showcase-card` n'est ajouté.
2. **Audio** : la voix existante `vo-secteur-resto.mp3` ou `assets/audio/en/vo-secteur-resto.mp3` est demandée par le bouton Écouter ; le lecteur réel et le bouton Suivant restent à des emplacements stables.
3. **Formats** : `formats-resto.webp` ou `formats-resto-en.webp` reste la composition visuelle officielle. Quatre boutons réels `r1` à `r4` couvrent les boutons imprimés avec des labels/flèches visibles et accessibles ; aucun hit target transparent n'est utilisé.
4. **Cadrage compact** : à `320×640`, le cadrage conserve l'en-tête et les quatre choix ; la marge décorative basse peut sortir du cadre, sans masquer un format ni son hit target.
5. **Sélection** : chaque hit target mène à `s-montre` avec le bon `state.format` (`r1`, `r2`, `r3`, `r4`).
6. **Écoute bien** : l'écran `s-montre` conserve maintenant la composition officielle localisée `montre.webp` / `montre-en.webp` avec un facteur proportionnel ; les contrôles audio, lecteur et Suivant sont des éléments DOM opaques alignés sur les commandes imprimées.
7. **Masques** : aucun masque de pointeur ni bouton visuel de remplacement n'est ajouté sur la planche Restauration ; les pointeurs et CTA imprimés restent ceux de la référence officielle.

## Captures

Les preuves de cette passe sont préfixées `poster-` :

- Français : `poster-fr-320x640-*`, `poster-fr-360x800-*`, `poster-fr-430x932-*`.
- Anglais : `poster-en-320x640-*`, `poster-en-360x800-*`, `poster-en-430x932-*`.

Chaque viewport contient une capture de présentation, une capture après l'état audio et une capture de la planche des quatre formats.

## Audit machine-readable

`restauration-flow-audit.json` est produit par `tools/test_v10_resto_flow.cjs`. Il couvre les deux langues, les trois viewports, le poster localisé, les quatre hit targets, la géométrie, la demande de voix, la stabilité de Suivant et la sélection individuelle des quatre modèles.

## Limites

La preuve est une vérification Chromium du parcours et des contrôles DOM. La fin audio utilisée dans ce test vérifie le chemin d'état `ended`, mais ne constitue pas une écoute humaine ni une preuve de fin naturelle sur appareil. Cela ne constitue pas une compilation Android, un APK ni une validation sur appareil physique.
