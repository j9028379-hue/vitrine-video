# 33 — Audit médias, ressources, associations et déclenchements Lot 17

**Date de l’audit :** 2026-11-25
**Inventaire principal :** `vitrine-video-app/src/main/assets/mockup/v17/inspection/resource-inventory.json`
**Inventaire audio :** `vitrine-video-app/src/main/assets/mockup/v17/inspection/audio-inventory.json`
**Checkout :** `de07663069d6a987ed9a4df7dfd45bf8c16c9f3e`

## Règle de lecture des preuves

Chaque ligne sépare quatre états qui ne doivent pas être confondus :

1. **Présence** : le fichier ou membre existe dans le checkout ou l’archive contrôlée.
2. **Lisibilité technique** : une signature, un parseur ou un décodeur statique accepte la structure.
3. **Association déclarée** : un chemin, mapping ou événement du code relie explicitement la ressource à une page/fonction.
4. **Déclenchement réel** : un navigateur ou Android a effectivement chargé, décodé, joué ou exécuté la ressource dans un parcours.

Les trois premiers niveaux sont couverts ci-dessous. Le quatrième reste séparé et est indiqué `non observé` lorsqu’aucun navigateur réel ou appareil n’a été utilisé.

## Synthèse du checkout V17

| Type | Présence | Contrôle statique | Association / déclaration | Déclenchement observé |
|---|---:|---|---|---|
| Fichiers V17 hors inspection | **431** | inventaire, chemins et hashes | références statiques/dynamiques séparées | non conclu par simple présence |
| JPEG | 49 | Pillow : 49/49 décodés | références selon pages V17 | non observé dans un navigateur |
| PNG | 28 | Pillow : 28/28 décodés | références selon pages V17 | non observé dans un navigateur |
| WebP | 52 | Pillow : 52/52 décodés | références selon pages V17 | non observé dans un navigateur |
| SVG | 16 | XML : 16/16 parsés | références selon pages V17 | non observé dans un navigateur |
| MP4 | 49 | signature `ftyp` : 49/49 | 49 références vidéo de scènes | pas de décodage vidéo observé; CameraX/Media3 hors périmètre |
| WebM | 49 | signature EBML : 49/49 | fallback déclaré pour les scènes | pas de lecture vidéo observée |
| MP3 | **134** | trames MP3 : 134/134 | voir la matrice audio ci-dessous | pas d’écoute navigateur clôturée par l’agent |
| WOFF2 | 4 | signature `wOF2` : 4/4 | CSS `@font-face` dans la maquette | chargement de police navigateur non observé |
| CSS | 14 | présents; 4 keyframes dans 2 CSS | styles des pages réelles | animation navigateur non observée |
| JavaScript V17 | 17 | `node --check` : 17/17 | scripts de pages et bridge présents | exécution Android non effectuée |
| JSON libre dans V17 | 0 | aucun fichier `.json` V17 hors inspection | données de scènes déclarées dans JS | non applicable |
| JSON dans les ZIP | **235** membres | `json.loads` : 235/235 | contrats/matrices des packages | non déclenché par la maquette |
| ZIP physiques | **11** | hash et listings contrôlés | contenus conservés; aucun remplacement | non déployés |

Les inventaires de revue sont exclus du total de 431 pour éviter qu’un rapport ne s’audite lui-même.

## Audio : 134 MP3 sans surdéclaration

| État audio | Nombre | Interprétation |
|---|---:|---|
| Fichier présent et hash conforme | 134/134 | présence dans le checkout contrôlé |
| Structure de trames reconnue | 134/134 | lecture technique statique; le parseur ne rend pas un son |
| `present-but-unassociated` | 96 | asset V17 présent, mais aucun déclencheur de page courant n’a été classifié pour ce fichier précis |
| `unclassified` | 38 | fichier présent, association non classifiée par le contrôle |
| association directe `declared-and-file-present` | 0 | aucun mapping littéral de fichier vers écran n’est déclaré comme tel par cet audit |
| écoute HTML5 observée par l’agent | 0 | aucun navigateur de test n’a été piloté pendant l’audit |
| synthèse ou remplacement vocal | 0 | aucun audio V17 n’a été remplacé |

Les 134 entrées contiennent le chemin relatif, SHA-256, taille, durée estimée par les trames, fréquence, canaux, débits rencontrés et qualification. La durée totale estimée est d’environ 2 283,55 secondes ; elle est informative et ne remplace pas `loadedmetadata` dans un navigateur.

Le poste `inspection/index.html` propose un lecteur HTML5 pour chaque MP3. Une demande de lecture dans ce lecteur donnera une preuve **Web de l’événement de lecture demandé** seulement si le fondateur l’observe ; elle ne prouve pas que le fichier est déclenché par le parcours V17 ou par Android.

## Vidéos, images et animations

- Les 49 MP4 ont un en-tête ISO Base Media `ftyp` et les 49 WebM commencent par la signature EBML. `ffprobe` et `ffmpeg` n’étaient pas disponibles dans l’environnement ; aucun résultat de durée, piste, codec ou décodage ne doit donc être inventé.
- Les 129 images raster ont été ouvertes et vérifiées par Pillow : 49 JPEG, 28 PNG et 52 WebP. Les 16 SVG ont été parsés comme XML.
- Les scènes déclarent 49 références vidéo et 96 références audio dans les données/mappings V17. Une déclaration dynamique n’est pas une preuve de déclenchement.
- Quatre keyframes CSS sont déclarées dans deux feuilles : `etapes/etapes.css` (`rise`, `ping`) et `suite/suite.css` (`progress`, `loading-spin`). Leur présence ne prouve pas qu’une animation a été vue dans un navigateur.
- Les boutons audio/vidéo des pages V17 utilisent des éléments HTML et des fallbacks déclarés. Le contrôleur de revue conserve les événements et les erreurs sans fabriquer d’événement de succès.

## Références et écarts

| Contrôle | Résultat |
|---|---:|
| Références statiques analysées | 246 |
| Motifs de références dynamiques conservés | 11 |
| Références statiques manquantes | **2** |
| Référence manquante 1 | `v17/previsualisation/index.html → ../sommaire.html` |
| Référence manquante 2 | `v17/scenes/index.html → ../sommaire.html` |
| Fichiers V17 servis par HTTP local | 431/431 |

Les deux liens `sommaire.html` restent documentés. Aucun fichier fictif n’a été ajouté et aucune source réelle n’a été modifiée pour masquer l’écart.

## 11 ZIP physiques

Les hashes complets et les chemins sont dans `resource-inventory.json`. Les lignes ci-dessous donnent le contrôle lisible ; `membres` est le listing physique vérifié et non le nombre annoncé par un manifeste.

| Archive | Membres | SHA-256 (préfixe de contrôle) |
|---|---:|---|
| `BEAUTE-T1-ADAPTE-1.0.0.zip` | 21 | `79bdaed0b2e3…` |
| `BEAUTE-T2-3.0.0.zip` | 33 | `05f38258ea5c…` |
| `BEAUTE-T4-ADAPTE-1.0.0.zip` | 15 | `620c0cd0b889…` |
| `COMMERCE-T1-2.0.0.zip` | 24 | `e916aabedc76…` |
| `COMMERCE-T2-1.0.0.zip` | 54 | `2701b6de07e9…` |
| `COMMERCE-T3-1.0.0.zip` | 79 | `8c60f4a4dc3d…` |
| `COMMERCE-T4-1.0.0.zip` | 49 | `7cb0971386d9…` |
| `RESTAURATION-T1-1.0.0.zip` | 22 | `ce24c214d3a2…` |
| `RESTAURATION-T2-1.0.0.zip` | 41 | `15d1fbaaf893…` |
| `RESTAURATION-T3-1.0.0.zip` | 32 | `b4a257a88883…` |
| `RESTAURATION-T5-1.0.0.zip` | 33 | `6f3524e06f62…` |

Total vérifié : 403 membres, dont 235 JSON valides. Les archives restent inchangées et aucune ressource de package n’est copiée dans la maquette Web.

## Déclenchement : Web contre Android

| Fonction | Ce que la revue Web peut montrer | Ce qui reste non prouvé |
|---|---|---|
| Audio de présentation/conseil | bouton réel, élément `<audio>`, erreur ou métadonnée si le navigateur répond | association complète du parcours, sortie sonore sur appareil, déclenchement natif |
| Vidéo de scène | élément `<video>` et fallback MP4/WebM présents dans la page | CameraX, prise réelle, codec décodé, montage Media3/OpenGL |
| Loading | surface HTML et état contractuel `chargement` | progression native corrélée, résultat terminal |
| Pass/paiement | cartes et événements de test locaux | Mobile Money, entitlement durable, débit, activation native |
| Résultat | état HTML de résultat et boutons désactivés tant que la vidéo native n’est pas fournie | MP4 final, FileProvider/MediaStore, partage WhatsApp, sauvegarde |
| Animations | déclaration CSS | rendu de frames réellement observé |

## Commandes de recalcul ciblé

Depuis la racine du dépôt :

```bash
node --check vitrine-video-app/src/main/assets/mockup/v17/inspection/inspection.js
python3 -m json.tool vitrine-video-app/src/main/assets/mockup/v17/inspection/screen-catalog.json >/dev/null
python3 -m json.tool vitrine-video-app/src/main/assets/mockup/v17/inspection/audio-inventory.json >/dev/null
python3 -m json.tool vitrine-video-app/src/main/assets/mockup/v17/inspection/resource-inventory.json >/dev/null
```

Le détail fichier par fichier, les hashes et les références sont versionnés dans les trois inventaires ; ce rapport ne remplace pas leur granularité.
