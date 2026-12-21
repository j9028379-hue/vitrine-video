# Transmission Lot 17 — frontière web / Android

## Statut

Correction front-end du parcours livrée pour intégration ; **Retour système avant initialisation non corrigé ni validé**. Aucune compilation Gradle, génération d’APK, modification Kotlin ni test Android réalisés dans cette étape. Aucune validation sur appareil réel. L’archive est une livraison de code et patch front-end, pas une application complète.

## Constat et cause précise

Dans `MainActivity.kt`, `setupBackNavigation()` donne d’abord la priorité aux overlays. Quand aucun overlay n’est actif, le code évalue `window.VitrineNativeCallback ? window.VitrineNativeCallback.handleAndroidBack() : 'EXIT_APP'` et appelle `finish()` si le résultat contient `EXIT_APP`. Tant que le callback web n’est pas installé, son absence signifie « pas encore disponible », pas nécessairement « l’utilisateur veut quitter ». Ainsi un Retour pendant cette fenêtre peut faire terminer l’activité. Le test Chromium `tools/test_v17_back_boot_window.cjs` reproduit cet état en retardant le chargement du bridge ; il ne constitue pas une preuve sur appareil.

Le point bloquant n’est pas une absence prouvée de `VitrineAndroid` : l’interface Android est enregistrée dans `setupWebView()` avant le chargement, alors que le callback exposé par la page `window.VitrineNativeCallback` est installé plus tard par le bridge JavaScript. Il faut distinguer ces deux sens de communication. `onWebReady` existe côté hôte, mais sa réception seule n’est pas une preuve que toute restauration asynchrone est terminée.

## Contrat existant à préserver

- JS → hôte : intention `vitrine:host-request`, puis `VitrineAndroid.handleHostRequest(JSON)` avec enveloppe `{version:1, action, payload}`. Pour `camera.open`, conserver notamment `requestId`, `scene` de 1 à 4, format, secteur, spécialité, réponses et langue ; ne pas interpréter l’envoi comme une prise réussie.
- Hôte → JS : `window.vitrineParcours.receiveCapture(...)` corrèle la réponse à la demande ; les retours de progression utilisent le callback existant `window.VitrineNativeCallback.goToSceneGuide(sceneIndex)`. L’acceptation effective de la prise et la session native restent l’autorité. Conserver les demandes et réponses uniques/corrélées, ainsi que les états d’annulation et d’erreur.
- Retour web après disponibilité : `window.VitrineNativeCallback.handleAndroidBack()` retourne notamment `HANDLED` ou `EXIT_APP`. Un résultat de sortie ne doit être pris pour une intention de quitter que s’il provient du bon document actif et de l’état pertinent ; l’absence du callback n’est pas ce résultat.
- La restauration native doit être validée avant l’activation des écritures de checkpoint. Les opérations et chemins/URI natifs ne doivent pas être montrés bruts dans l’interface.

## Exigences à traiter par l’intégration Android

Sans présumer de l’implémentation finale : rendre explicite l’état de disponibilité du document et de restauration ; traiter un Retour trop tôt sans fermer l’activité par défaut ; éviter double consommation et rejeu d’un événement sur un autre document ou une WebView détruite ; recontrôler la priorité des overlays à l’exécution ; conserver un comportement intentionnel de sortie sur l’écran racine ; définir les cas de chargement en échec, de navigation et de restauration. Maintenir les appels vers la WebView sur le thread approprié et ne pas déduire un succès natif d’un simple envoi JS. La solution et sa validation Android appartiennent à l’intégration générale ; elles ne sont pas incluses ici.

## Ordre corrigé côté web

Questions → introduction aux consignes → exemple de scène et bouton d’écoute → « Commencer à filmer » → écran Parle fort → « Commencer à filmer » → demande `camera.open` pour la scène courante. L’implémentation applique cet écran à chacune des quatre scènes. Les médias et associations de voix ne sont pas modifiés par ce correctif. Le navigateur de prévisualisation ne simule pas une caméra réussie.

## Références et conservation

- Référence demandée : commit `786b330579c6037301cdcb5538766dee56b15110`. Les rapports précédents enregistrent les commits locaux ultérieurs `7f15a9b` et `d449315`. Attention : `.git` est absent de la copie courante du workspace ; ces identifiants proviennent des preuves et des patches sauvegardés et ne peuvent pas être reverifiés ici par Git.
- La copie courante ne contient plus tous les médias et ne constitue pas un dépôt complet. Ne pas l’utiliser comme remplacement intégral. Maquette complète antérieure, avant le dernier ajustement de parcours : [source Google Drive non publiée]
- Archive antérieure des patches, documents et preuves du parcours corrigé : [source Google Drive non publiée]
- `LOT17-PATCH-APRES-786b330-AVEC-RESERVES.patch` contient les corrections ultérieures à appliquer à la référence appropriée ; son application inverse a été contrôlée sur les fichiers actuels disponibles. `LOT17-PATCH-COMPLET-AVEC-RESERVES.patch` couvre la base initiale documentée dans les patches. Contrôler la base avant application ; ne pas appliquer les deux patches sur le même état sans vérifier.
- Tests actuels et antérieurs : `LOT17-TRANSMISSION-TESTS-FRONTEND.log` et `work-evidence/TESTS-PARCOURS-COMMENCER-FILMER.log`. Les essais navigateur précédents datent de l’environnement précédent ; ils ne sont pas renouvelés sur Android ni présentés comme tels.
