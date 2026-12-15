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

Correctif : le clic `COMMENCER À FILMER` est stoppé en phase capture pour toutes les scènes, y compris la première, puis appelle exclusivement `openSceneCamera(flow.scene)`. Il ne passe plus par le pré-roll ou le chrono JavaScript. Si le bridge caméra est absent, un message explicite est montré et aucun faux enregistrement n'avance. L'ancien bouton `film-intro-start`, utile seulement si un checkpoint restaure cet écran, reste également raccordé à CameraX.

## Cause constatée de l'affichage trop agrandi / rogné

Le HTML v10 applique déjà un ajustement uniforme du canevas 412×892 par `fitDevice()`. La WebView Android activait également `loadWithOverviewMode`, un second mécanisme de mise à l'échelle au niveau du navigateur. En outre, Android envoyait ses insets système via `applySystemInsets(...)`, mais le bridge v10 ne fournissait pas cette fonction : encoche/barres système n'étaient pas prises en compte dans le calcul du canevas. Cela pouvait donner un cadrage agrandi ou rogné selon le téléphone, sans déformation du rapport 412:892.

Correctif : désactivation du zoom overview automatique (le canevas garde son unique mise à l'échelle uniforme), réception/validation des insets, calcul de la zone sûre largeur/hauteur, puis centrage de la maquette dans cette zone. Les événements de redimensionnement continuent de recalculer le cadre. Les guides de scène utilisent `object-fit: contain`; les chemins de vidéos de démonstration sont distincts des clips enregistrés.

Le bouton de récapitulatif audio scène 1 était présent uniquement dans la prévisualisation simulée Web; celle-ci n'est pas affichée en production car la vraie prise est présentée par l'overlay natif. Un bouton correspondant a donc été ajouté à l'aperçu natif réel de S1 et raccordé au lecteur local avec les fichiers FR et EN. Les deux fichiers officiels sont recopiés sans transcodage sous les chemins racine `mockup/assets/audio/` et `mockup/assets/audio/en/` attendus par le lecteur Android natif; leurs SHA-256 correspondent exactement aux originaux dans `mockup/v10/`. L'aperçu réel de la prise est conservé. L'audio est arrêté lors d'une validation, reprise ou navigation de scène.

Audit local des associations v10 : 17 variantes de gabarit/spécialité, 68 emplacements de scène, 49 clips de démonstration distincts (les répétitions du manifeste sont conservées), zéro fichier vidéo manquant; 52 entrées de voix de guide FR/EN avec fichiers présents; vidéo d'accueil et récapitulatif FR/EN présents. Les clips restent des illustrations du guide, jamais des prises utilisateur.

## Contrôles réalisés et limites

- `node --check` du bridge v10 et `git diff --check` : réussis.
- Audit média local : 17 variantes de gabarit/spécialité, 68 emplacements, 49 clips vidéo distincts, 52 configurations de voix guide; tous les fichiers référencés sont présents, tout comme accueil-motion et les deux récapitulatifs FR/EN.
- Tests JVM locaux non lancés : `java -version` échoue avec `/bin/bash: line 1: java: command not found`; les suites et le test du nouveau bouton récapitulatif ont ensuite réussi en CI sur `c576977` (219 tests, 0 échec).
- Vérificateurs protégés : 306 fichiers core et les 11 ZIP protégés inchangés; adaptation beauté T1/T2 conforme.
- GitHub Actions Release `49554633036` sur `acbfe5e` : tests JVM du moteur et de l'application réussis, assemble Release réussi, signature/audits APK réussis. Candidate `VitrineVideo-release.apk` (artefact `16885872814`) : **97 600 834 octets** (<100 000 000), SHA-256 `bd5bab351359fe6b9e72ca38730a6f29fc4afd32f5f32b7f625945a9b91e2e57`, certificat SHA-256 `19c052e66ec9a1d0bf559db9cc9a3842fe11be2c309663da983b983e46fff01b` (clé temporaire CI, pas la clé de production).
- GitHub Actions CI `49554632987` : suites JVM, build APK Release/audit et preuves synthétiques réussis. Le job instrumentation Android **a échoué** dans l'étape `Boot Android emulator with KVM and run instrumentation` (test `rendersRestaurationAndBeautyT1ThroughTheExistingMedia3Pipeline`, assertion JUnit Beauté T1 à `VitrineT1PipelineComparisonInstrumentedTest.kt:140`). Les annotations confirment un `assertTrue` en échec, mais les logs/artefacts détaillant le JSON d'échec n'ont pas pu être récupérés depuis le stockage GitHub Actions (EOF); la cause interne du rendu reste donc non confirmée. Le rapport d'`adb devices` indique `emulator-5554 offline` au diagnostic. Ce job ne valide pas le flux de prise caméra UI.
- Test Gradle local non lancé : aucun `java`/`JAVA_HOME` dans le sandbox. Le test de contrat ajouté a toutefois été exécuté par les deux suites JVM CI.
- Aucun téléphone physique n'a été testé. L'APK Release livrée est signée avec une **clé temporaire CI**; la compatibilité de signature avec l'installation du fondateur n'est pas vérifiée. Ne pas tenter une mise à jour par-dessus sans comparaison des certificats; ne pas désinstaller l'ancienne app sans sauvegarde, car cela risque d'effacer les données locales.

## Résultats du commit `7e4cff2`

- CI GitHub `49571079732` : suites JVM moteur/application réussies (dont le nouveau test v10), contrôles de packages T2/T5 réussis, build Debug/Release et audits APK réussis. L'unique échec est le job d'instrumentation émulateur, étape `Boot Android emulator with KVM and run instrumentation`, pour le pipeline de comparaison rendu Restauration/Beauté T1 et T3; il ne valide pas la caméra. L'échec antérieur sur Beauté T1 reste non diagnostiqué, les logs de détail remontant EOF.
- Livraison Release `49571079670` : toutes les étapes réussies, dont tests JVM moteur/application, `assembleRelease`, signature/audit. APK signé de 97 600 834 octets (sous 100 000 000), SHA-256 `e74873cfdd4a54874feaac53e7757ee1ba86e9fe57a167fb6c98ed560b3734c1`, certificat signataire SHA-256 `d166676047c574ce2ff2373d7526d91de77e440eee80f5d4017e3bca067a7b89`. Il s'agit toujours d'une clé temporaire CI, non d'une signature de production; l'installation en mise à jour doit être précédée d'une comparaison au certificat présent sur le téléphone.
- **Révision après audit de packaging : ne pas utiliser l'artefact de cette livraison comme candidate finale.** Le filtre de Release retirait le répertoire historique `mockup/assets/`, qui contenait aussi les deux copies racine nécessaires au `GuideAudioPlayer` natif. L'APK `49576855011` est bien signé et sous la limite de taille, mais ses fichiers récap S1 n'étaient pas garantis embarqués; la vérification a révélé cette lacune avant toute validation téléphone. Le premier patch du filtre conservait les deux voix, mais l'audit strict `v10_apk_media_audit.py` a alors bloqué la livraison (`Superseded v1 mockup files remain in APK` / allowlist MP3); l'exécution `49578288640` a donc échoué pendant l'étape de signature/audit et n'a produit aucun APK téléchargeable. Le filtre et les audits APK sont maintenant alignés sur une allowlist exacte de ces deux pistes; l'audit compare leurs octets aux fichiers v10 officiels. Tests synthétiques du filtre ZIP et de l'audit média réussis. La Release `49579904281` sur `f7c2faf` a produit une APK, mais le pipeline Android complet a révélé un troisième contrat ancien dans `verify_restauration_t3_apk.py` qui refusait catégoriquement toute entrée sous le chemin audio v1. Ce contrôle a été ajusté pour accepter strictement les deux récapitulatifs S1 approuvés et refuser tout autre fichier audio v1.
- Livraison Release finale `49584328991`, commit `c576977` : tous tests JVM moteur/application, assemblage, signature et contrôles terminés avec succès. APK de 97 814 013 octets (<100 000 000), SHA-256 `3051fa461999bff8a55ccf65ff5d5cba241ab05ced30946c165cc49087437675`, certificat signataire `7b17c2b507e65c3be40a7c874c235331f321428197722e265c7e199f669c2990` (SHA-256, clé temporaire CI). Artefact téléchargeable ID `16901268222`, nom `vitrine-video-beaute-t4-release-candidate`; archive compressée 97 368 768 octets.
- CI complète `49584328928`, commit `c576977` : **219 tests JVM, 0 échec/erreur**, audits T2/T5, assemblage et audit APK réussis (incluant le maintien des deux récapitulatifs natifs et l'exclusion du reste des médias legacy). L'étape d'instrumentation a échoué dans `Boot Android emulator with KVM and run instrumentation`; le détail de l'assertion n'est pas disponible dans les logs accessibles. Cela ne concerne pas la capture caméra et ne constitue pas une validation physique.
- L'archive `49576855011` est conservée dans Actions pour traçabilité uniquement, pas comme build recommandé. L'extraction d'artefacts depuis ce sandbox échoue avec `EOF` sur l'hôte de stockage GitHub; le lien Actions reste accessible à l'utilisateur connecté.

## Vérification de l’affichage et base fonctionnelle — commit `81e8eb1`

L’historique de la branche confirme `git merge-base HEAD 223e5e4...` = `223e5e4...` : la candidate descend de l’application de référence, elle n’a pas été reconstruite sur le moteur de caméra fictif de la maquette. `MainActivity` conserve le parcours natif de référence : `openSceneCamera()` → CameraX → fichier de prise réel → aperçu natif → acceptation/refaire → Media3 au montage. Les vidéos de démonstration restent dans les écrans de guide; elles ne sont jamais des prises.

Précision d’architecture : les écrans visuels v10 sont toujours des ressources HTML/CSS/JS embarquées dans la WebView de l’APK de production; ils ne sont pas tous réécrits en widgets Android natifs. En revanche, le bouton `COMMENCER À FILMER` appelle maintenant directement `VitrineAndroid.openSceneCamera(scene)` depuis son gestionnaire normal, sans interception du clic ni passage par les écrans/chrono simulés. Le pont n’intercepte encore que le dernier `flow-next` pour bloquer le faux rendu et demander le montage natif validé. En navigateur autonome sans pont Android, la maquette conserve son mode démo.

Correction du zoom : le profil natif est posé avant le premier rendu et ne dépend plus de la détection `pointer: coarse`; la page prend la surface WebView sans marges/caption, les insets sont retranchés une seule fois, le canevas 412×892 est centré dans la zone sûre et son facteur est plafonné à `1.0` pour interdire tout agrandissement. La WebView garde `loadWithOverviewMode=false` et le zoom browser désactivé.

Mesure testée par `tools/test_v10_canvas_fit.js`, qui exécute la fonction de dimensionnement réellement utilisée par la page et vérifie les quatre bords avec insets :

| Fenêtre WebView simulée | Zone sûre | Résultat calculé |
|---|---:|---:|
| 360×800, insets haut/bas 24 | 360×752 | échelle 0,8430; canevas 347,3×752 CSS px |
| 393×873, insets 28/24 | 393×821 | 0,9204; canevas 379,2×821 |
| 432×960, cutout horizontal 10, insets 30/28 | 412×902 | 1,0000; canevas 412×892 |
| 360×640, insets 24/24 | 360×592 | 0,6637; canevas 273,4×592 |
| rapport WebView erroné 980×2000 | 980×2000 | plafonné à 1,0000; canevas 412×892 (aucun grossissement) |

Ces contrôles prouvent les bornes géométriques du calcul et le non-agrandissement pour ces dimensions; ils ne sont pas des captures d’écran et **ne prouvent pas le rendu pixel par pixel sur le téléphone du fondateur**.

Validation CI du commit `81e8eb1` :
- Release GitHub Actions `49590731789` réussie (tests JVM, assemble, signature et filtre/audit) : APK **97 814 013 octets**, SHA-256 `32bbc55745c7a02536f8242b5b34a37463046c7fb9d2b0e3facdbba8599391fe`, certificat `4ccd6ed23558f574a5f66254950fb2d32c2c6e3cd9993f9d7581c7d752b870b7` (SHA-256; clé CI temporaire). Artefact `16905322026`, URL de téléchargement : `https://api.github.com/repos/j9028379-hue/vitrine-video/actions/artifacts/16905322026/zip`.
- Suite JVM de la CI complète : **219 tests, 0 échec/erreur**; la nouvelle matrice responsive a réussi.
- La CI complète a quand même un statut global en échec : l’émulateur échoue à l’étape `Boot Android emulator with KVM and run instrumentation`; de plus, son autre job Debug/Release n’a pas pu récupérer Maven Central, avec HTTP **429 Too Many Requests** pour Kotlin stdlib 1.9.24, Gson 2.10.1 et SLF4J 1.7.30. Ce job n’a donc pas atteint son audit APK. La livraison Release dédiée a réussi séparément. Ces événements ne constituent pas un test caméra physique.

Reste à valider sur le téléphone : vérifier visuellement les écrans d’entrée/guide et le cadrage natif, permissions caméra/micro, décompte, prise S1 et aperçu, lecture du récap S1, prise S2, annulation/échec sans faux succès, scène suivante et montage. Aucun test physique n’a été réalisé. Ne pas désinstaller l’ancienne application; comparer d’abord le certificat et sauvegarder les données avant toute décision de remplacement.
