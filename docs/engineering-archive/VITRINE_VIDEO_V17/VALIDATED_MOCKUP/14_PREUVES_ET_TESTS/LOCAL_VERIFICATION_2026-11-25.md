# Vérification locale du transfert — 2026-11-25

Cette note distingue le transfert des fichiers, la prévisualisation web et la validation produit Android. Elle ne remplace pas les preuves Drive originales.

## Contrôles passés

- ZIP prioritaire : 509 membres, 99 480 234 octets décompressés, SHA-256 `f7f6bd92d5e253210c1537ac6deffb172adf7869f78e3c8e54ed2e183992636f`.
- Extraction membre par membre : tailles et CRC-32 concordants pour les 509 membres.
- JSON de l’extraction primaire : 13 fichiers lisibles par Python.
- Syntaxe Node : 32 fichiers `.js`/`.cjs` vérifiés par `node --check`.
- Guides : 136 combinaisons FR/EN vérifiées dans la cartographie ; 145 références média uniques de guides résolues dans le clone.
- Serveur d’aperçu : `/sommaire?lang=fr`, `/sommaire?lang=en`, les écrans de parcours FR/EN, le renouvellement et un guide répondent HTTP 200.
- Média : une requête Range sur un WebM répond HTTP 206 avec `Content-Range` et 32 octets demandés.
- Archives et annexes historiques : tailles, MD5 et SHA-256 consignés dans `00_MANIFESTE/DRIVE_SOURCES.json`.

## Réserve de référence statique

`06_ECRANS_ET_CAPTURES/RESOURCE_PATH_CHECK.json` sépare les routes `/sommaire` valides du serveur d’une référence historique réellement non résolue : `MAQUETTE-BILINGUE/scenes/index.html` pointe vers `../sommaire.html`, alors que le serveur expose `/sommaire`. Le fichier source officiel n’a pas été réécrit pendant le transfert. Les autres références statiques contrôlées sont résolues ou documentées comme routes dynamiques.

## Contrôles non exécutables dans cet environnement

Les scripts Playwright fournis ont été inspectés et leur syntaxe est valide, mais leur exécution n’a pas pu démarrer : le module de projet et l’exécutable Chromium attendus ne sont pas disponibles dans l’environnement courant. Aucun faux résultat n’est ajouté aux preuves. Il n’y a pas eu de test Android, WebView, CameraX, Media3, permission, stockage durable, paiement, partage ou export réel.

## Conséquence

Le statut de transfert est `TRANSFERRED_AND_VERIFIED`. Le statut de validation produit reste `BLOCKED`, conformément à la cartographie et aux rapports source.
