# Correctifs V10 — état et preuves

Branche de travail : `arena/dd66abee-vitrine-video` (base `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f`). Le correctif est présent jusqu’au commit `5a43fe42488ef690fa01a13a01bf56c0c8e10594` (`Exercise every displayed field and Beauty voice mapping`). La note « aucun commit » de la première version concernait uniquement son tour initial et est remplacée par le suivi ci-dessous.

## Suivi des Actions — reprise du 25 novembre 2026

- Le run CI `49884552528`, puis sa relance des jobs échoués, passe les suites JVM (**226 tests, 0 échec, 0 erreur, 0 ignoré**) et les vérifications de packages T2/T5. Les deux tentatives Android échouent toutefois dans `rendersRestaurationAndBeautyT1ThroughTheExistingMedia3Pipeline`, à l’assertion du rendu Beauté T1 (`VitrineT1PipelineComparisonInstrumentedTest.kt:140`). KVM était disponible; l’émulateur apparaît `offline` dans les diagnostics de fin. Il s’agit bien d’une exécution d’instrumentation Android, mais pas d’une validation Android complète. La cause interne du statut de rendu Beauté T1 n’est pas établie par les annotations disponibles.
- Le job Debug/Release de ces deux tentatives échoue avant l’assemblage : Maven Central renvoie HTTP **429 Too Many Requests** pour plusieurs dépendances. Aucun échec de compilation source n’est démontré par ce résultat.
- Le run de livraison ciblée `49884552183` réussit les tests JVM, l’assemblage Release, la vérification de signature et l’audit APK, et a téléversé l’artefact `vitrine-video-beaute-t4-release-candidate`. Métadonnées rapportées par CI : **98 865 997 octets**, SHA-256 `b90a499926283c9fc9b97d09faf38b9ead3c9dc6b891288a912789aee2dc96ec`, certificat signataire SHA-256 `ca30ee28e648a502b3f0c14808ebcfdec778fac16c3b38ae73bf445627b686b1`. La clé est explicitement une clé temporaire de vérification CI, **pas** une signature de production Play Store. Bien que le titre du run mentionne T2, son job et son artefact sont T4.
- Le payload de tests Android de l’application a été compilé, mais aucun résultat positif de l’instrumentation de l’application (lecture des voix jusqu’à la fin, reprise après relancement, validation des champs) n’est établi. Les résultats jsdom restent distincts des tests instrumentés.
- Aucune capture candidate Android n’est revendiquée : les vérifications d’écran et la lecture vocale complète sur Android restent à confirmer. Aucun APK n’a été publié sur le Play Store.


## Raisons et périmètre

- La lecture vocale est désormais suivie avec des états média (`playing`, `paused`, `ended`, erreur et source), et les écrans ne l’arrêtent qu’à une vraie sortie d’écran. Une interruption Android met les voix WebView en pause sans lecture automatique à la reprise.
- La restauration UI conserve l’écran, la langue, la sélection modèle/spécialité/format et les saisies; le checkpoint natif garde l’état JSON. En cas de vidéo privée déjà finalisée, le retour vise le dernier écran de résultat connu, sans relancer le rendu.
- Les tests navigateur couvrent la sélection/voix Beauté, la validation des champs visibles, les saisies partiellement remplies et la restauration jusqu’au résultat.
- Un test instrumenté Android a été ajouté : il décode les 134 ressources MP3 via les métadonnées Android puis vérifie la fin naturelle de lectures représentatives dans une vraie WebView Android (familles accueil, secteurs, Beauté, guide de scène, récapitulatif et Pass). Le payload Android a été compilé par CI; l’exécution effective de ce test vocal précis n’est pas encore confirmée (voir le suivi Actions ci-dessus).

Aucun écran protégé ni archive ZIP/JSON de gabarit n’a été modifié. `verify_protected_package_hashes.py` confirme les 11 archives de référence inchangées. `verify_phase1_protected_core.py` confirme les 306 fichiers du noyau protégé inchangés. Les tests/audits du catalogue musical passent : 30 morceaux, 31 variantes audio, offsets/durées testés; aucun fichier musique, moteur, rotation ou mixage n’est modifié par ce changement.

### Réconciliation de l’empreinte historique (378 chemins)

Le manifeste historique `RECONSTRUCTION_PROTECTED_SHA256_BASELINE.txt` couvre 378 chemins (baseline du commit `96275fc`). La comparaison du contenu actuel au SHA de cette baseline trouve 10 différences, et non 8 : 3 étaient déjà explicitement consignées dans `RECONSTRUCTION_PROTECTED_SHA256_AFTER.txt` (CSS adaptatif, JS adaptatif, HTML V10); 7 autres sont des évolutions UI/liaison natives documentées dans l’historique Git ou les changements de ce correctif. Aucune ne touche le noyau moteur/musique ou les packages protégés. Les empreintes avant/après sont relevées ici :

| Chemin | SHA-256 baseline 378 | SHA-256 actuel |
|---|---|---|
| `vitrine-video-app/src/main/assets/mockup/v10/adaptive-v10-ui.css` | `d494422108eac6bc6e295d5f285b367e05205bd1095a4d60faead35ac109a1ab` | `2b169297bb6dc9b4a4ba36c477a77fe804e736c1e7fc5e7423299449f57a4afb` |
| `vitrine-video-app/src/main/assets/mockup/v10/adaptive-v10-ui.js` | `dbf694ea2f692777df3cb403913a72c4cac52d6e2e3b846b22df9f083009721a` | `3183a54c5de111eefbb7b8ad08fb9f4a337c4d0adf71a37b89bc9da234c0aacb` |
| `vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js` | `c43a0a1781592b96b4dd7044a16ab63acf43208fcadedcbcae4fad7d040c4bac` | `16bd422cdc4b9d8e904076f51af3b943b08375be35d05157835e4eb76a978d9d` |
| `vitrine-video-app/src/main/assets/mockup/v10/index.html` | `050139f142670c7120ffea6762a8537cb47fad50769ce0c9b17c12d9a33e3bdb` | `3f9425d911e30ca548f81d2f12e6087829caa9032bf1b6a4039b142752d808b1` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | `3cb3ee9d8b89db182aa061fd1003359f89e7304903687edc9997be4c4dc7ad3e` | `f7a6213fa24fed014148b8e469c039fb709400af0eb0d2d582042ee63c378847` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt` | `b9c379154b39f039952be937eb9dd3d1de965b80cbece18a593d41a694622f29` | `71951d2688841f4f6a92fe599db0c878622c0d95b716cd01007659571e48c1bd` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/V10UiCheckpointStore.kt` | `1bc12cdab1209e5a49bd6526d74fd3edb2e1d1c7356d529fd8d8956405d8ea49` | `6e099c72b50342a71fb20a3a7883d8525ec5aa6169474e50de98ea6ba230c93d` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/LocalTestEntitlementStoreTest.kt` | `2ed14ce3f781d67ddaac98941ddeb417f24ee2b476f91dc6415ea8fc03d4566f` | `3752d5187f90f6a7577576f6c6f8e06984dae435156de1624b246f72744e1025` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/V10AndroidBindingContractTest.kt` | `e3e8fbe7e92c8ea6afdcf208ea3ab236e6d0d458120b004f744c83219273a105` | `dfd4a49c9f4b8183b77058acb45469bd38495dee0db471cf2a847262dfe30f32` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/V10UiCheckpointStoreTest.kt` | `bfe9b71a138053b0bb4948fa0443e5d10e4a5b5a7b252d4742e956121b7dd16e` | `28b23420cfebf09c580799a07138ab0d936772865890826f21130fd621b94e8c` |

Les changements déjà présents dans l’historique viennent notamment des commits `08935ac`, `954ed10`, `57065a3` et `5c8ea43`; les nouveaux fichiers de test/outils de ce correctif ne figuraient pas dans les 378 chemins historiques.

## Vérifications effectuées

| Vérification | Résultat | Portée |
|---|---|---|
| `node tools/test_v10_native_flow.js` | PASS | jsdom/parcours simulé; pas Android |
| `python3 tools/verify_v10_voice_assets.py` | PASS — `referenced=134 checked=134 duration_seconds=4572.504 failures=0` | Ressources et durées; ne prouve pas la lecture effective |
| `node tools/test_v10_canvas_fit.js` | PASS — 5 configurations | Calcul responsive simulé |
| `python3 tools/verify_protected_package_hashes.py` | PASS — 11 packages inchangés | Empreintes ZIP protégées |
| `python3 tools/verify_phase1_protected_core.py` | PASS — 306 fichiers inchangés | Noyau protégé hors UI |
| `python3 tools/test_global_music_catalog.py` + `python3 tools/verify_global_music_catalog.py` | PASS — 30 morceaux, 31 variantes, trois tests sources | Catalogue/offsets; aucun moteur ou son modifié |
| `git diff --check` et `python3 -m py_compile tools/verify_v10_voice_assets.py` | PASS | Contrôle syntaxique/espaces |
| `./gradlew :vitrine-video-app:testDebugUnitTest --no-daemon` | NON EXÉCUTÉ — échec environnemental | Aucun `java`/`JAVA_HOME` disponible |
| Build Android local / lecture complète réelle des voix | NON EXÉCUTÉS localement | Aucun Java/ADB dans l’environnement de développement; CI distant a compilé le payload, mais l’instrumentation Android globale a échoué au rendu Beauté T1 |

Aucune écoute humaine n’a été réalisée. L’audit permet d’affirmer que les MP3 référencés sont présents et ont des durées détectables, pas qu’une personne les a entendus jusqu’au bout. Les sons disponibles ne montrent pas de ressource dédiée explicitement nommée « parle fort »; sans lecture/écoute et transcription des voix existantes, la présence ou l’absence de cette phrase dans un autre enregistrement reste **non vérifiée**. Aucun contenu vocal n’a été inventé.

Le run `49884552183` fournit une APK Release candidate T4 signée et auditée avec provenance dans son artefact GitHub Actions (métadonnées ci-dessus). Cette signature CI temporaire n’est pas une signature de production. Aucune capture Android utilisable n’est revendiquée tant que l’instrumentation d’écran et de voix n’a pas réussi.

## SHA-256 de référence historique

Ces empreintes ont été relevées lors de la première version du rapport et ne sont pas un manifeste de l’état courant : plusieurs tests ont été étendus dans des commits ultérieurs. Elles n’identifient pas un commit; recalculer avant toute comparaison actuelle.

| Fichier | SHA-256 |
|---|---|
| `tools/test_v10_native_flow.js` | `fca7108537342cf0ae1b49bed30cad575af6b3de55c3f8af46e8bb351bbb924d` |
| `tools/verify_v10_voice_assets.py` | `534da70cf1f5c6d386b524177ad39c872b376ab3f0543b68440175cf7bc4d5e9` |
| `vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js` | `16bd422cdc4b9d8e904076f51af3b943b08375be35d05157835e4eb76a978d9d` |
| `vitrine-video-app/src/main/assets/mockup/v10/index.html` | `3f9425d911e30ca548f81d2f12e6087829caa9032bf1b6a4039b142752d808b1` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | `f7a6213fa24fed014148b8e469c039fb709400af0eb0d2d582042ee63c378847` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/V10UiCheckpointStore.kt` | `6e099c72b50342a71fb20a3a7883d8525ec5aa6169474e50de98ea6ba230c93d` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/V10UiCheckpointStoreTest.kt` | `28b23420cfebf09c580799a07138ab0d936772865890826f21130fd621b94e8c` |
| `vitrine-video-app/src/androidTest/kotlin/com/vitrinevideo/app/V10SpokenAudioPlaybackInstrumentedTest.kt` | `875c24bd7903864c050b9ef957f9b24a87ff3ffe8b2b24f82bea55e36a72650b` |
