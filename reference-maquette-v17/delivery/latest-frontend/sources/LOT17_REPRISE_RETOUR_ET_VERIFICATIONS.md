# Lot 17 — reprise ciblée : vérifications et blocage du Retour très précoce

## État honnête

La correction demandée n'est **pas terminée** : le Retour système avant le premier JavaScript ne peut pas être garanti par une modification du seul contenu web. Aucun changement de code applicatif n'a été appliqué pour masquer ce défaut. Le commit `786b330579c6037301cdcb5538766dee56b15110` est conservé. Les overlays, moteurs et classes natives ne sont pas modifiés.

`MainActivity.kt`, `setupBackNavigation()`, traite d'abord les overlays natifs, puis évalue côté WebView `window.VitrineNativeCallback ? window.VitrineNativeCallback.handleAndroidBack() : 'EXIT_APP'`. Si le document n'a pas encore exécuté le code d'installation du callback — notamment avant son premier script — l'expression renvoie `EXIT_APP` et le callback natif peut fermer l'activité. Aucun script présent dans un fichier web ne peut intercepter une action qui survient avant son exécution. Une rustine déposant un callback précoce mais rejouant aveuglément plus tard ne garantit pas la priorité des overlays, la restauration de session ni l'absence de double navigation.

Une garantie de bout en bout nécessite un traitement natif de la phase non prête : ne pas déduire `EXIT_APP` de l'absence momentanée du callback, conserver/corréler un retour en attente et ne le traiter qu'après disponibilité et restauration confirmées, en réexaminant d'abord l'overlay actif, avec une stratégie explicite pour la page racine, les changements de document et les échecs de chargement. C'est une indication d'interface au responsable Android, pas un changement natif effectué ici. La conception exacte et sa validation sur appareil restent ouvertes.

Le nouveau test `tools/test_v17_back_boot_window.cjs` retarde artificiellement le chargement du bridge et exécute l'expression réellement utilisée par l'hôte. Il reproduit `EXIT_APP` sur l'accueil et le guide scène 1 avant l'installation, puis `HANDLED` après installation. Ce test confirme un **échec d'acceptation** ; sa sortie réussie signifie seulement que le défaut a bien été reproduit.

## Vérifications refaites

Journal exact : `work-evidence/TESTS-REPRISE-RETOUR-FINAL.log`.

- `node tools/test_v17_capture_continuity.cjs` : quatre identifiants de capture simulés transmis dans l'ordre au rendu ; changements de document, reprise de scène 2, retour revue, restauration lacunaire ou incorrecte et isolation de session. Android reste autorité ; pas de capture CameraX réelle.
- `node tools/test_v17_browser.cjs` : 42 contrôles dont retours visibles/système simulés, quatre boutons de scène de géométrie identique à quatre tailles de viewport, absence des chaînes de chemin privé testées et insets simulés. Aucun geste Android réel.
- `node tools/test_v17_audio_browser.cjs` : bouton d'écoute de scène 1 et lecture, pause, reprise, fin et nouvelle lecture pour quatre ressources en Chromium headless. Aucun changement ni réapprobation des voix.
- `node tools/test_v17_result.cjs` : erreurs et réessai simulés, absence des chemins/URI bruts dans les cas couverts. Cela ne prouve pas l'absence universelle de fuite dans l'interface native.
- `npm run test:v17-phase1` : 15 empreintes et 16 dépendances sources contrôlées.
- `git diff --check` : succès au moment des tests.

La présentation, les médias, les enregistrements et les associations audio du commit `786b330` sont conservés. Le compteur des overlays natifs et l'origine éventuelle du texte `,N` ne sont pas modifiés. Le commit reste local, non poussé. Aucun APK, WebView Android, CameraX, Media3, export ni partage réel n'ont été testés.

## Sauvegardes

- Archive front-end précédente vérifiée sur Drive : [source Google Drive non publiée]
- Maquette complète avec médias, correspondant à l'état `786b330` : [source Google Drive non publiée]
- Un dépôt Git complet a été préparé en quatre parties pour alléger le workspace, mais l'envoi a été limité après trois parties. La quatrième n'est pas sur Drive ; ces trois parties ne constituent pas une sauvegarde complète. Le dépôt local complet a donc été conservé.
