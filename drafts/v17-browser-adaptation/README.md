# Brouillon d’adaptation browser V17 — pont Android

## Périmètre

Ce dossier est un brouillon isolé, **non intégré** à l’application active. La source confirmée est :

`vitrine-video-app/src/main/assets/mockup/v17/` (`app_v17`).

Les originaux `vitrine-render-engine/`, `reference-maquette-v17/` et les fichiers validés sous `vitrine-video-app/src/main/assets/mockup/` ne sont pas réécrits par ce travail. Les diffs locaux de `assets/touch.css` et `assets/touch.js` sont copiés tels quels dans le brouillon.

## Contenu

- `app/` : les 458 fichiers de la source V17 sont présents en fichiers autonomes, plus la copie du pont officiel.
  - 75 fichiers texte source sont copiés ;
  - 383 médias validés sont matérialisés (144 MP3, 49 MP4 et 49 WebM, environ 86,7 Mo), sans lien symbolique ;
  - `materialize-media.py` reproduit cette copie et `--check` vérifie les 458 empreintes.
- `app/android-v17-bridge.original.js` : copie byte-for-byte du pont officiel.
- `app/android-v17-bridge.js` : pont adapté uniquement dans ce brouillon.
- `SOURCE_MANIFEST.sha256` : empreintes SHA-256 des 458 fichiers source.
- `tests/bridge.test.cjs` : tests JSDOM du pont et vérification du manifeste.
- `tests/routes-smoke.cjs` : smoke test HTTP de huit routes principales.
- `VALIDATION.md` : résultats, régressions rejouées et limites explicitement documentées.
- `serve-preview.cjs` : inspection HTTP locale des documents, sans moteur natif.

La copie est désormais autonome : les médias ne sont plus des liens symboliques. Pour la
reproduire depuis la source validée, lancer `python3 drafts/v17-browser-adaptation/materialize-media.py`;
pour contrôler le résultat sans écriture, lancer la même commande avec `--check`. Le pont adapté
darandra seul exception au manifeste ; sa copie originale reste vérifiée.

Le serveur de preview applique le même contrat que le handler Android pour les MP3 embarqués :
une requête `Range` reçoit le clip complet en réponse 200. Les MP4/WebM conservent les réponses
206. Cela vérifie le transport HTTP local, pas la lecture audio sur un téléphone.

## Adaptation du pont

Le pont conserve le contrat existant `render.prepare` et le pont WebView/Android. CameraX et Media3 restent côté Android ; le navigateur ne fournit ni caméra ni export Media3.

Changements limités au brouillon :

1. conserver la charge utile de la demande de rendu avec son `requestId` ;
2. après un rechargement WebView, demander à Android de rejouer la réponse terminale corrélée au même `requestId`, au lieu de perdre une réponse arrivée pendant la navigation ;
3. conserver les réponses, les références des quatre prises et la charge utile après une erreur ;
4. après 45 secondes sans réponse native, afficher une invitation à vérifier la requête, sans déclarer un échec Media3 et sans annuler le rendu ;
5. sur erreur confirmée, proposer un nouvel essai ou un retour à la scène 4, sans effacer la création.

Le détail technique d’erreur n’est pas affiché au commerçant. Un résultat n’est affiché que sur une réponse `ready` validée par le pont ; le test JSDOM utilise des callbacks factices et ne prouve pas la production d’un MP4. Le délai browser ne diagnostique pas le blocage Android affiché à 100 % et ne remplace pas l’overlay natif ; les `latch.await()` du code officiel restent inchangés et leur cause n’est pas établie.

## Tests

Depuis la racine du dépôt :

```sh
node drafts/v17-browser-adaptation/tests/bridge.test.cjs
```

Le test vérifie :

- les 458 empreintes source et la copie du pont officiel ;
- la présence du rejeu natif avant le contrôle du rendu actif dans `MainActivity.kt` ;
- le délai visible, le même `requestId` lors d’une vérification, une erreur conservée, un nouvel essai et un résultat simulé ;
- la reprise après rechargement WebView avec les quatre prises ;
- la restauration d’une erreur et le retour à la scène 4 sans effacement.

Le smoke test des routes nécessite le serveur ci-dessous et se lance avec :

```sh
node drafts/v17-browser-adaptation/tests/routes-smoke.cjs
```

Il charge huit documents principaux, vérifie l’avertissement et l’injection du pont, avec des stubs JSDOM pour les API absentes de JSDOM.

Résultat obtenu dans cet environnement : contrôle des 458 fichiers et aucun lien symbolique, tous les contrôles JSDOM et les huit routes passent. Le transport d’un MP3 avec en-tête `Range` renvoie bien le clip complet en 200 et identique aux octets source; un MP4 conserve une réponse 206. **Limites** : doublures JSDOM et transport HTTP uniquement ; aucun CameraX, Media3, build Gradle/Android, téléphone ou lecture audio/vidéo réelle n’est validé par ces tests.

## Inspection navigateur

```sh
node drafts/v17-browser-adaptation/serve-preview.cjs
```

Le serveur écoute sur `0.0.0.0:4187` et sert le brouillon sous `/mockup/v17/`. Un bandeau d’inspection indique que CameraX et Media3 ne sont pas exécutés. L’hôte de preview est inert : il enregistre les demandes dans `window.__vitrinePreviewRequests` mais ne simule ni prise, ni montage, ni paiement, ni export.

## Intégration future — non effectuée

Ne pas intégrer ce brouillon au moteur actif avant un test positif de l’utilisateur. Une intégration ultérieure devrait servir `app/` à la place de la source V17 et injecter `app/android-v17-bridge.js` à la place de l’URL actuelle du pont, puis faire compiler et tester l’application Android. Ce changement d’URL n’est pas fait ici.

Le chantier du moteur historique (`drafts/v17-historical-engine/`) reste distinct et non abouti. Les contrats courants, notamment la rotation des montages et de la musique, ne sont pas portés par ce brouillon browser et ne constituent pas une façade finale.

Aucun APK de remplacement, aucune preuve de production GitHub Actions et aucune validation téléphone/MP4 complet ne sont affirmés. Les contraintes D54 et l’absence de GraalVM restent inchangées.
