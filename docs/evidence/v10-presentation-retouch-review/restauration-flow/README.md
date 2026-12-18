# Parcours Restauration live

Date de vérification : 2026-11-25.

Cette série vérifie le parcours réel depuis le secteur Restauration, sans planche plein écran ni zones de clic transparentes. La présentation et le choix de format utilisent des composants responsives en flux normal : trois cartes d'exemple, un lecteur audio réel, quatre cartes de modèle avec leurs crops et les boutons de navigation d'origine.

## Contrat vérifié

1. Présentation FR/EN : trois cartes d'exemple distinctes et lisibles à `320×640`, `360×800` et `430×932`.
2. Audio : la voix existante `vo-secteur-resto.mp3` ou `assets/audio/en/vo-secteur-resto.mp3` est demandée par le bouton Écouter ; le lecteur et le bouton Suivant restent séparés.
3. Formats : quatre cartes live `r1` à `r4`, avec les libellés localisés et les crops `resto-1.webp` à `resto-4.webp`.
4. Compact : à `320×640`, la liste devient scrollable plutôt que de compresser ou de masquer le quatrième modèle.
5. Sélection : chaque carte mène à `s-montre` avec le bon `state.format`.
6. Ancienne surface rejetée : aucune image `adaptive-resto-poster-*`, planche `adaptive-resto-formats-*`, zone `.adaptive-resto-format-hit` ou masque de pointeur n'est rendue dans la page live.

## Captures

Les nouvelles preuves sont préfixées `live-` :

- Français : `live-fr-320x640-*`, `live-fr-360x800-*`, `live-fr-430x932-*`.
- Anglais : `live-en-320x640-*`, `live-en-360x800-*`, `live-en-430x932-*`.

Chaque viewport contient une capture de présentation, une capture après la fin du lecteur et une capture de la liste des quatre formats. Les anciennes captures sans préfixe restent dans le dossier comme historique du rendu poster et ne décrivent pas le contrat live actuel.

## Audit machine-readable

`restauration-flow-audit.json` est produit par `tools/test_v10_resto_flow.cjs`. Il couvre les deux langues, les trois viewports, l'absence de l'ancienne surface poster, la géométrie des cartes, la demande de voix, le scroll compact et la sélection individuelle des quatre modèles.

## Limites

La preuve est une vérification Chromium du parcours et des contrôles DOM. Elle ne constitue pas une compilation Android, un APK, une validation sur appareil physique ni une écoute humaine. Aucune compilation finale n'a été lancée.
