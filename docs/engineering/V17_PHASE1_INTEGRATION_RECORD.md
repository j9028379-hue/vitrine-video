# Lot 17 — registre d’intégration phase 1

## Archive vérifiée

- Archive persistante : `google_drive/VITRINE-VIDEO-LOT17-ECRANS-ADAPTATIFS-ET-VOIX.zip`
- Racine extraite inspectée : `vitrine-studio-adaptatif-v17/`
- SHA-256 attendu et mesuré : `8b4477719c5c9b7d9a726735b9406fd6ff5ff30907b6c8fdd5368c1261f16848`
- Taille mesurée : `77 870 297` octets
- Contrôle ZIP : `unzip -t` réussi avant toute copie

La copie des sources V17 conservées dans l’APK de test est sous
`vitrine-video-app/src/main/assets/mockup/v17/source/`. Les feuilles CSS V17
exactes utilisées par l’adaptateur sont sous `mockup/v17/phase1/`. Les assets
visuels phase 1 seulement sont sous `mockup/v17/assets/`. Aucun fichier de
scène, guide, prévisualisation, résultat, abonnement, caméra, moteur, package,
musique de montage ou licence n’est remplacé par ce registre.

## Mapping phase 1

| Route Android conservée | Source Lot 17 utilisée | Contract raccordé |
|---|---|---|
| `s-lang` | `etapes/index.html` + `etapes/etapes.js` + `etapes.css` | `vitrine:etapes-action`, état `state.lang`, `VitrineAndroid.setLanguage` |
| `s-intro` | écran `accueil` de `etapes/etapes.js` + `etapes.css` | `vitrine:etapes-action`, audio local, `s-sector` |
| `s-sector` | `parcours/index.html` + `parcours/parcours.js` + `parcours.css` (`secteurs`) | `vitrine:parcours-action`, `state.sector`, routes V10 existantes pour Beauté/Restauration |
| `s-presentation-commerce` | `presentations/index.html` + `presentation.js` + `presentation.css` (`commerce`) | `vitrine:presentation-action`, voix Commerce existante FR/EN, `s-formats-commerce` |
| `s-formats-commerce` | `formats/index.html` + `formats.js` + `formats.css` (`commerce`) | `vitrine:formats-action`, IDs `t1`–`t4`, `onTemplateSelectionCommitted` |
| `s-montre` | `index.html` + `preview.js` + `style.css` | `vitrine:montre-action`, voix V10 locale par modèle, `s-questions` hors tronçon |

`v17-phase1.js` est uniquement l’adaptateur de branchement : il conserve les
IDs de route V10, `window.__vitrineOfficial`, la persistance et le bridge
Android. La source `demo/` n’est pas chargée. Le dossier `v17/source/` est une
copie de provenance, pas un routeur autonome.

## Médias et provenance

Les 15 assets visuels phase 1 copiés depuis le ZIP conservent leur SHA-256
source. Les audios appelés par le parcours sont les fichiers locaux déjà
épinglés dans `mockup/v10/assets/audio/` ; aucun MP3 n’est réenregistré,
substitué ou ajouté. Les captures Android devront comparer chaque route au
couple source HTML/CSS exact correspondant au tableau ci-dessus ; une capture
Chromium ou une image d’asset seule ne constitue pas une preuve Android.

## Vérification locale et périmètre d’arrêt

Le smoke test reproductible `npm run test:v17-phase1` charge les quatre scripts
réellement référencés par `mockup/v10/index.html` dans JSDOM, avec le bridge
Android simulé uniquement pour les callbacks, puis vérifie le parcours
`s-lang → s-intro → s-sector → s-presentation-commerce → s-formats-commerce
→ s-montre → s-questions` et l’absence d’erreur JavaScript. Le remplacement
des scripts dans ce harness utilise une fonction de remplacement afin que les
séquences `$&` présentes dans le code source ne soient pas interprétées par
`String.replace`.

Cette livraison s’arrête après la sélection d’un modèle Commerce général et
l’écran V17 directement associé `s-montre` (Commerce T1 dans le parcours de
preuve). Les questions, guides, scènes, CameraX, prévisualisation, montage,
résultat et abonnement restent les routes natives existantes et ne font pas
partie de cette intégration phase 1. Aucun build Release n’est déclenché par la
validation phase 1.
