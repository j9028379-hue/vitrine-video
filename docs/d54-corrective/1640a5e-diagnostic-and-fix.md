# Diagnostic de raccordement Android — candidate `1640a5e`

## Référence et portée

La branche locale autorisée a été mise à jour sans reset destructif jusqu'à `1640a5e43e4bd33585b07f39aec2bb5fa770b745` après avoir préservé l'audit APK non suivi (identique au fichier suivi). Le dépôt confirme toujours le moteur natif `VitrineRenderEngine`, CameraX, l'aperçu réel et les packages. Les modifications ci-dessous ne touchent ni moteur, musique/DSP, données ni packages protégés.

Le ZIP source officiel `Maquette-Vitrine-Video-T23-v10.zip` a été vérifié dans Drive : 82 102 181 octets, MD5 `25600b232cd1fe485f479fe89ce2455b`, conforme à l'identifiant fourni. Les ressources v10 déployées sont celles déjà embarquées dans `mockup/v10/`.

## Comparaison des références protégées

Comparaison des blobs Git pour `vitrine-render-engine/`, `assets/packages/` et `assets/music/` :

- `1640a5e` contre la référence moteur/musique `223e5e4` : **0 différence sur 158 chemins protégés**.
- `d26889f` contre `223e5e4` : 6 fichiers différents, uniquement le moteur/catalogue/cycle de musique (`VitrineRenderEngine.kt`, `GlobalMusicCatalog.kt`, `SharedMusicCycle.kt`, `InternalMusicLibrary.kt`, le test du cycle et `global-catalog.json`). Ce constat ne transforme pas la validation téléphone de `d26889f` en validation de tous les parcours.

Ainsi, la candidate conserve exactement les blobs protégés du checkpoint `223e5e4`; les corrections ci-dessous restent dans le bridge/UI Android et un test de contrat.

## Cause constatée du parcours de tournage simulé

Le flux réel n'avait pas été supprimé. `MainActivity.openSceneCamera()` lance le recorder CameraX et passe ensuite par l'aperçu natif; la validation de la quatrième scène lance `VitrineRenderEngine`. Le défaut se trouvait dans la jonction WebView/native : après la première introduction, le gestionnaire v10 de `#flow-start` basculait directement `flow.stage` sur `record`. `renderFlow()` affichait alors un chrono et un bouton d'arrêt entièrement JavaScript, sans prise caméra. La capture native n'était appelée que depuis le bouton d'introduction de tournage; les scènes suivantes pouvaient donc sembler enregistrées alors qu'aucun clip réel n'existait.

Correctif : quand l'introduction optionnelle est déjà passée, le clic `COMMENCER À FILMER` est stoppé en phase capture et appelle exclusivement `openSceneCamera(flow.scene)`. Si le bridge caméra est absent, un message explicite est montré et aucun faux enregistrement n'avance. L'interception de `film-intro-start` synchronise aussi l'indicateur `preRollSeen`, car son gestionnaire maquette est stoppé intentionnellement.

## Cause constatée de l'affichage trop agrandi / rogné

Le HTML v10 applique déjà un ajustement uniforme du canevas 412×892 par `fitDevice()`. La WebView Android activait également `loadWithOverviewMode`, un second mécanisme de mise à l'échelle au niveau du navigateur. En outre, Android envoyait ses insets système via `applySystemInsets(...)`, mais le bridge v10 ne fournissait pas cette fonction : encoche/barres système n'étaient pas prises en compte dans le calcul du canevas. Cela pouvait donner un cadrage agrandi ou rogné selon le téléphone, sans déformation du rapport 412:892.

Correctif : désactivation du zoom overview automatique (le canevas garde son unique mise à l'échelle uniforme), réception/validation des insets, calcul de la zone sûre largeur/hauteur, puis centrage de la maquette dans cette zone. Les événements de redimensionnement continuent de recalculer le cadre.

## Contrôles réalisés et limites

- `node --check` du bridge v10 et `git diff --check` : réussis.
- Vérificateurs protégés : 306 fichiers core et les 11 ZIP protégés inchangés; adaptation beauté T1/T2 conforme.
- GitHub Actions Release `49554633036` sur `acbfe5e` : tests JVM du moteur et de l'application réussis, assemble Release réussi, signature/audits APK réussis. Candidate `VitrineVideo-release.apk` (artefact `16885872814`) : **97 600 834 octets** (<100 000 000), SHA-256 `bd5bab351359fe6b9e72ca38730a6f29fc4afd32f5f32b7f625945a9b91e2e57`, certificat SHA-256 `19c052e66ec9a1d0bf559db9cc9a3842fe11be2c309663da983b983e46fff01b` (clé temporaire CI, pas la clé de production).
- GitHub Actions CI `49554632987` : suites JVM, build APK Release/audit et preuves synthétiques réussis. Le job instrumentation Android **a échoué** dans l'étape `Boot Android emulator with KVM and run instrumentation` (test `rendersRestaurationAndBeautyT1ThroughTheExistingMedia3Pipeline`, assertion JUnit Beauté T1 à `VitrineT1PipelineComparisonInstrumentedTest.kt:140`). Les annotations confirment un `assertTrue` en échec, mais les logs/artefacts détaillant le JSON d'échec n'ont pas pu être récupérés depuis le stockage GitHub Actions (EOF); la cause interne du rendu reste donc non confirmée. Le rapport d'`adb devices` indique `emulator-5554 offline` au diagnostic. Ce job ne valide pas le flux de prise caméra UI.
- Test Gradle local non lancé : aucun `java`/`JAVA_HOME` dans le sandbox. Le test de contrat ajouté a toutefois été exécuté par les deux suites JVM CI.
- Aucun téléphone physique n'a été testé. L'APK Release livrée est signée avec une **clé temporaire CI**; la compatibilité de signature avec l'installation du fondateur n'est pas vérifiée. Ne pas tenter une mise à jour par-dessus sans comparaison des certificats; ne pas désinstaller l'ancienne app sans sauvegarde, car cela risque d'effacer les données locales.

Restent à valider sur téléphone : permissions caméra/micro, décompte réel, prise S1 et aperçu, prise S2 par le chemin corrigé, annulation/échec sans faux succès, scène suivante, rendu réel et affichage sur petits/grands écrans. Le build et les tests JVM verts ne remplacent pas ces vérifications.
