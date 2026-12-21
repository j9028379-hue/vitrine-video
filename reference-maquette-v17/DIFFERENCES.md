# Différence entre la livraison front-end la plus récente et la sauvegarde complète

- Base complète : `MISE-A-JOUR-LOT17-MAQUETTE-COMPLETE.zip` — **431 fichiers V17**.
- Livraison front-end plus récente : `LOT17-TRANSMISSION-FRONTEND-AVEC-RESERVES.zip` — **47 fichiers V17** dans `sources/vitrine-video-app/src/main/assets/mockup/v17/`.
- Fusion publiée : la sauvegarde complète est la base; les 47 chemins de la livraison front-end sont superposés sans supprimer les médias.

## Résumé

| Mesure | Résultat |
|---|---:|
| Fichiers dans la sauvegarde complète | **431** |
| Fichiers fournis par la livraison front-end | **47** |
| Fichiers identiques entre les deux | **43** |
| Fichiers réellement modifiés par la livraison front-end | **4** |
| Fichiers nouveaux dans la livraison front-end | **0** |
| Fichiers de la sauvegarde complète non répétés dans la livraison front-end | **384** |

## Fichiers superposés avec différence

| Chemin | SHA-256 sauvegarde complète | SHA-256 livraison front-end | Lecture de la différence |
|---|---|---|---|
| `android-v17-bridge.js` | `659b7d0ededb218fe2fdf903450cd9bc1c2f0bcb9245c41065c46934acd0ef0d` | `720c17e5dccc8bb5a59b61427956810ce0d6b219743b7b12e1d5caa659247f73` | routage du parcours « guide-intro / parle-fort / scène » et déclenchement de la capture alignés sur la livraison front-end. |
| `avant-tournage/avant-tournage.js` | `dd6c2841b8e50dd04ccabe05211ef1a4a69c514fc4ff155563805584e9a27c74` | `3bd9975e309e2c148250c3c60e4b8bf9c4f9ebb9ea77a9b57789a70d308c24dd` | libellé anglais du bouton de l’écran « Parle fort » passe à « Start filming ». |
| `avant-tournage/parle-fort.html` | `4aab432f55a086d04eee4acc189f914b43813bf4045f2ec86150ce2714e80dd4` | `e5b7b89a0adbb4e24dfc485930d3627e8daf20564ba855a4ff0ad305600c9cfd` | écran HTML anglais de démarrage de tournage mis à jour dans la livraison front-end. |
| `scenes/guide.js` | `2a8b29b1b64ecb50914936952fbe2c3acffac78c6b2367db646a5816469e82c5` | `92449aeeb2248f757c8e87230914b6fc0c7f091e59c014ab914c4a918a644341` | libellé d’action de scène mis à jour en français/anglais (« COMMENCER À FILMER » / « START FILMING »). |

## Fichiers conservés sans overlay

Les **384** chemins absents de la livraison front-end sont conservés depuis la sauvegarde complète, notamment les images, les 134 MP3, les 49 MP4, les 49 WebM, les posters JPG, les polices et les associations dans `scenes/donnees-scenes.js`. La livraison front-end indique elle-même qu’elle ne contient pas tous les médias.

## Intégrité de la fusion

- Aucun chemin de la livraison front-end ne manque dans la base complète.
- Aucun média de la base complète n’a été supprimé par l’overlay.
- Le détail par fichier, taille et SHA-256 est dans `RESOURCE_MANIFEST.json`.
- Le patch original est conservé dans `delivery/latest-frontend/LOT17-PATCH-COMPLET-AVEC-RESERVES.patch`; il est publié comme preuve textuelle, mais n’est pas appliqué au dépôt Android.
