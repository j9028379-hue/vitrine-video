# Pilote — Écoute bien

Statut : prêt pour accord visuel du fondateur. Ce dossier ne modifie pas les autres familles d’écrans.

- Référence exacte : `vitrine-video-app/src/main/assets/mockup/v10/assets/images/montre.webp` et `assets/images/en/montre-en.webp`.
- Diagnostic mesuré : la ressource officielle fait 831×1893 px (ratio 0,438986) ; `pilot-audit.json` enregistre pour chaque cible la surface disponible, le cadre contenu réel, le gutter latéral calculé, les dimensions natives et les rectangles des contrôles.
- Correction plein écran : aucune couche de bord ne réutilise l’image. La composition officielle unique atteint la largeur du téléphone à son ratio natif ; lorsque sa hauteur dépasse la surface, le viewport défile verticalement. Ainsi aucun fragment de flèche, mascotte, bulle, texte ou bouton ne peut être répété sur les côtés.
- Candidate : composition officielle localisée affichée proportionnellement avec de vrais contrôles opaques `montre-hot`, `montre-track` et `montre-next` couvrant les commandes imprimées ; aucun hotspot transparent.
- Deux sources conservées et montrées ci-dessous : `montre.webp` est la référence aplatie actuelle ; l’ancienne candidate choisie/reconstruite s’appuyait sur `adaptive-crops/montre-header.webp` et `adaptive-crops/montre-presenter.webp`. Elles ne sont pas interchangeables, notamment pour le pointeur dessiné.

## Deux sources visuelles à ne pas confondre

| Source | Dimensions | Rôle |
|---|---:|---|
| ![Référence officielle montre.webp](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/montre.webp) `montre.webp` | 831×1893 | Référence aplatie officielle actuelle, avec logo, bulle, flèches et pointeur intégrés |
| ![Ancienne candidate montre-presenter.webp](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/adaptive-crops/montre-presenter.webp) `adaptive-crops/montre-presenter.webp` | 470×940 | Ancienne image isolée utilisée pour la reconstruction ; elle ne porte pas toute la composition ni le même pointeur |

- Modèle sélectionné pour le pilote : Commerce T2.
- Voix existantes utilisées : `vo-montre-t2.mp3` FR/EN, sans génération de ressource.
- États capturés en haut et au bord bas : avant, pendant et après lecture naturelle (`audio.ended`) à vitesse normale (`playbackRate=1`) ; les captures bas vérifient l’accès au contenu complet par scroll.
- Tailles : 320×640, 360×800 et 430×932, FR et EN.
- `pilot-audit.json` contient les durées, rectangles de contrôles, positions de scroll haut/bas et erreurs réseau/JS.
- Les fichiers `*-reference-vs-rendered.png` sont les comparaisons côte à côte référence / reconstruction au repos.
- Limite : preuve Chromium uniquement, aucune compilation ni validation Android.

## Galerie pilote
- fr-320x640 — [référence](./fr-320x640-reference.png) · [côte à côte](./fr-320x640-reference-vs-rendered.png)
  - haut — avant : [PNG](./fr-320x640-before.png) · pendant : [PNG](./fr-320x640-during.png) · après : [PNG](./fr-320x640-after.png)
  - bas scrollé — avant : [PNG](./fr-320x640-before-bottom.png) · pendant : [PNG](./fr-320x640-during-bottom.png) · après : [PNG](./fr-320x640-after-bottom.png)
- en-320x640 — [référence](./en-320x640-reference.png) · [côte à côte](./en-320x640-reference-vs-rendered.png)
  - haut — avant : [PNG](./en-320x640-before.png) · pendant : [PNG](./en-320x640-during.png) · après : [PNG](./en-320x640-after.png)
  - bas scrollé — avant : [PNG](./en-320x640-before-bottom.png) · pendant : [PNG](./en-320x640-during-bottom.png) · après : [PNG](./en-320x640-after-bottom.png)
- fr-360x800 — [référence](./fr-360x800-reference.png) · [côte à côte](./fr-360x800-reference-vs-rendered.png)
  - haut — avant : [PNG](./fr-360x800-before.png) · pendant : [PNG](./fr-360x800-during.png) · après : [PNG](./fr-360x800-after.png)
  - bas scrollé — avant : [PNG](./fr-360x800-before-bottom.png) · pendant : [PNG](./fr-360x800-during-bottom.png) · après : [PNG](./fr-360x800-after-bottom.png)
- en-360x800 — [référence](./en-360x800-reference.png) · [côte à côte](./en-360x800-reference-vs-rendered.png)
  - haut — avant : [PNG](./en-360x800-before.png) · pendant : [PNG](./en-360x800-during.png) · après : [PNG](./en-360x800-after.png)
  - bas scrollé — avant : [PNG](./en-360x800-before-bottom.png) · pendant : [PNG](./en-360x800-during-bottom.png) · après : [PNG](./en-360x800-after-bottom.png)
- fr-430x932 — [référence](./fr-430x932-reference.png) · [côte à côte](./fr-430x932-reference-vs-rendered.png)
  - haut — avant : [PNG](./fr-430x932-before.png) · pendant : [PNG](./fr-430x932-during.png) · après : [PNG](./fr-430x932-after.png)
  - bas scrollé — avant : [PNG](./fr-430x932-before-bottom.png) · pendant : [PNG](./fr-430x932-during-bottom.png) · après : [PNG](./fr-430x932-after-bottom.png)
- en-430x932 — [référence](./en-430x932-reference.png) · [côte à côte](./en-430x932-reference-vs-rendered.png)
  - haut — avant : [PNG](./en-430x932-before.png) · pendant : [PNG](./en-430x932-during.png) · après : [PNG](./en-430x932-after.png)
  - bas scrollé — avant : [PNG](./en-430x932-before-bottom.png) · pendant : [PNG](./en-430x932-during-bottom.png) · après : [PNG](./en-430x932-after-bottom.png)

## Décision attendue
Accord ou divergence visuelle à signaler sur ce pilote uniquement. Le lot complet ne sera pas reconstruit à partir de ce pilote avant cet accord.
