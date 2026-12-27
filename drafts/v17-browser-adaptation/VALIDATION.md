# Validation du brouillon V17

## Ce qui a été examiné

- `MainActivity.kt` : `processHostRenderRequest` appelle `replayHostTerminal(requestId, "receiveRender")` avant de vérifier `hostRenderRequestId`. Le pont du brouillon réutilise donc le contrat existant pour rejouer une réponse terminale avec le même `requestId`.
- `launchRealMontageRender` et les callbacks CameraX/Media3 restent côté Android. Le JavaScript du brouillon ne contient pas de moteur de rendu Web.
- `AssetWebRequestHandler.kt` expose actuellement le pont officiel à l’URL V17 active. Aucune URL active n’a été changée.
- Les 458 fichiers de `vitrine-video-app/src/main/assets/mockup/v17/` ont été comparés par SHA-256 avant/après : aucun octet de la source active n’a été modifié pendant cette adaptation.

## Tests exécutés avec succès

Commandes depuis la racine du dépôt :

```sh
node drafts/v17-browser-adaptation/tests/bridge.test.cjs
node drafts/v17-browser-adaptation/tests/routes-smoke.cjs
```

- `bridge.test.cjs` : intégrité des 458 sources, copie du pont officiel, rejeu du `requestId`, délai visible, erreur conservée, nouvel essai, résultat simulé, rechargement WebView et retour à la scène 4.
- `routes-smoke.cjs` : 8/8 routes principales chargées avec le pont et l’avertissement de preview.
- `materialize-media.py --check` : 458 fichiers, aucun lien symbolique, empreintes sources conformes; le pont adapté reste l’unique exception volontairement distincte.
- Transport HTTP après correction du serveur de preview : MP3 avec `Range: bytes=0-99` → 200 avec les 224 516 octets du clip complet, identiques à la source; MP4 avec le même type de requête → 206 et 100 octets.
- Les contrats existants `test_v17_phase1.js`, `test_v17_remediation_contract.js`, `test_v17_resume_and_scenes.js`, `test_v17_answers_reach_engine.js`, `test_v17_phase2.js` et `test_v17_visibility_contract.js` ont été rejoués contre le pont du brouillon dans une arborescence temporaire : tous passent.
- `test_v17_restart_and_display.js` passe également après avoir retiré, uniquement dans la copie temporaire du test, son assertion d’identité entre le pont officiel et le pont adapté. Les 24 redémarrages et 34 choix de modèle testés passent.

## Échec connu, non introduit par ce brouillon

`test_v17_capture_continuity.cjs` échoue à l’assertion `callback before acceptance must not validate` avec **l’original et le brouillon dans le même harnais**. Ce résultat n’est donc pas une régression de cette adaptation et n’est pas compté comme un test réussi. Il reste à examiner séparément.

## Limites obligatoires

Les callbacks Android dans les tests sont des doublures JSDOM. Ces tests ne prouvent ni CameraX, ni Media3, ni un build Gradle/Android, ni un parcours téléphone, ni un MP4 réel. Aucun APK de remplacement n’a été produit ou validé. Le délai browser ne diagnostique pas le blocage Android affiché à 100 % et ne remplace pas l’overlay natif ; les `latch.await()` du code officiel restent inchangés et leur cause n’est pas établie.

Le brouillon n’est pas intégré au moteur actif. Le chantier du moteur historique reste distinct et non abouti ; la rotation des montages et de la musique n’a pas été portée ici. Une validation utilisateur positive sur téléphone reste nécessaire avant toute intégration.
