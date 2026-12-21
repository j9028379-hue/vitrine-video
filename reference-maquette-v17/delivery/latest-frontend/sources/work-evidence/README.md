# Preuves d'exécution front-end

- `TESTS-FRONT-END-FINAL.log` : sortie complète des commandes de contrôle de la reprise ; relancer les tests après toute modification.
- `regressions-initial.log` : échecs initiaux, avant les corrections ; le script a ensuite été adapté pour simuler l'acceptation native avant de vérifier la conservation.
- `phase1-initial.log`, `phase1-partiel.log`, `pass-initial.log`, `pass-partiel.log` et `regressions-partiel.log` : étapes intermédiaires, pas des résultats finaux.
- `captures-navigateur/*.png` : huit captures Chromium 390×844, insets natifs simulés 24/32 px, pas des captures Android.
- `capture-browser.cjs` : production des captures dans l'environnement de travail.

Le premier essai du test de fin audio a expiré car le serveur Python local répondait HTTP 200 sans prise en charge de `Range` ; le test final utilise un Blob des mêmes octets du fichier référencé pour rechercher la fin. Ceci ne modifie pas les médias ni ne prouve leur lecture Android.

Prérequis : `npm ci` pour jsdom ; pour les trois tests navigateur, installer Playwright/Chromium séparément ou définir `PLAYWRIGHT_MODULE`. Ils utilisent le serveur d'assets local, démarrable par `python3 -m http.server 4246 --bind 127.0.0.1 --directory vitrine-video-app/src/main/assets` à la racine du dépôt. Les méthodes `VitrineAndroid` et callbacks sont des espions/simulations ; ils ne pilotent pas Android.

Aperçu isolé : lancer `node tools/v17_preview_server.cjs` puis accéder à son port 4250 ; `node tools/test_v17_preview.cjs` vérifie l'avertissement et l'absence de faux succès caméra. Ce serveur injecte un hôte d'erreur **uniquement** dans la réponse navigateur ; il ne modifie pas les fichiers HTML du dépôt.
