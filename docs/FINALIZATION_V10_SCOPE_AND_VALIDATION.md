# Finalisation ciblée Vitrine Vidéo — V10

## Périmètre et branche

- Branche de travail : `arena/dd66abee-vitrine-video`.
- Référence avant modifications : commit `754314475b313e660058e9bbc4d03534cbd06abd`.
- Maquette officielle consultée : `google_drive/Maquette-Vitrine-Video-T23-v10.zip`, SHA-256 attendu/vérifié `ba5585e6d36fcd35aa9d25ef3a636f72e363f543afb8fba1e83881be6d908043`.
- Pas de changement des moteurs, des ZIP/JSON de modèles, du catalogue audio, des pistes musicales ni du comportement de la caméra/montage.

## Comparaison ciblée avec la maquette

J’ai inspecté le HTML officiel dans le ZIP, pas seulement ses noms de fichiers. Son `index.html` fait 551 054 octets (SHA-256 `3dac930e2683e5295fc9f4ddbcbdba7ae8326e2cfeafb26db35abcb71619d8b6`); l’index embarqué V10 fait 552 382 octets avant l’ajout du rapport (SHA-256 `8df96e79ec5fda9077e8cd11800f536f7c710f17dc9e2dbabf1363cbc9ba3f4f`). Les écrans et boutons structurels contrôlés restent présents des deux côtés : Commerce, présentations/choix Beauté, Restauration, informations, introduction du guide, message « parle fort », capture, progression, résultat et choix de Pass. Exemples de contrôles retrouvés aux deux sources : `com-pres-hot`/`com-next`, `beaute-pres-hot`/`beaute-pres-next`, `resto-pres-hot`/`resto-next`, questions `q-nom` à `q-whatsapp`, guide `guide-intro-next`, film `film-intro-start`, résultat `result-play`/`result-whatsapp`/`result-save` et paiement maquette `pay-now`/`pay-later`. Le pont natif détourne ces derniers vers le choix local de Pass, sans checkout réel. Cette comparaison porte sur la structure/les identifiants et le contenu ciblé, non sur une preuve d’exécution native ou une comparaison exhaustive pixel par pixel.

## Corrections ciblées

1. **Crédit par vidéo, non par clic de sortie.** Le registre local associe les réservations de partage et d’enregistrement à l’identifiant persistant de la vidéo rendue. Les opérations concurrentes sur la même vidéo partagent une réservation; une seule confirmation réussie la débite et marque la vidéo débloquée. Les sorties suivantes de cette vidéo restent gratuites, y compris après expiration du Pass et après redémarrage. Une autre vidéo a un autre identifiant. Les réservations non terminées sont libérées au prochain démarrage.
2. **Signal de partage documenté et limité.** L’ouverture du sélecteur Android ne consomme rien. Le signal retenu est le callback Android qui rapporte la cible choisie par l’utilisateur; il ne prouve ni le démarrage/réception du contenu par cette cible ni sa livraison. Une annulation ou un résultat non signalé avant le choix ne consomme pas de crédit. L’interface annonce seulement l’application sélectionnée et précise que la livraison n’est pas confirmée. Le premier callback de cible sélectionnée est le point de validation comptable pour le crédit, pas une preuve de livraison. Si une application cible annule après sa sélection, Android ne fournit pas toujours de résultat qui permette de le distinguer d’une remise; ce cas reste une limite explicitement non vérifiable. L’API ne donne pas de preuve générale de livraison par l’application cible.
3. **Enregistrement.** Le crédit est validé après publication dans la galerie et relecture de la taille, ou, sur les anciennes versions Android, après écriture et relecture complète du fichier sélectionné. Les échecs et annulations libèrent la réservation.
4. **Candidate de test seulement.** Le build `candidate`, au package séparé `com.vitrinevideo.app.candidate`, autorise les captures d’écran pour l’assurance qualité. Les builds habituels et production gardent `FLAG_SECURE`. Le changement n’est pas une garantie contre un appareil compromis ou une caméra externe.
5. **Paiement simulé.** Le checkpoint ancien de `s-payer` est renvoyé vers les choix de Pass; les deux boutons « Je paie maintenant / Je paierai plus tard » sont interceptés et renvoient vers l’écran de choix au lieu de déclencher le faux checkout. Les Pass restent des simulations locales uniquement.
6. **Sélection tactile.** La sélection de texte et l’appel contextuel accidentels sont désactivés dans la WebView native, mais restent disponibles dans les champs de saisie.
7. **Identité de sortie et d’installation.** L’identifiant vidéo s’appuie sur l’identifiant stable de session de rendu; les anciennes sorties sans identifiant fiable reçoivent une clé locale déterministe dérivée de leur chemin canonique, sans l’afficher dans l’interface. L’identifiant d’installation existant est un UUID aléatoire persistant dans le stockage privé, distinct d’`ANDROID_ID`; les événements sont conservés localement, sans synchronisation. Une désinstallation peut le supprimer et une réinstallation peut en créer un nouveau; ce n’est pas une protection anti-réinstallation. Le stockage privé des MP4 et du registre n’est pas chiffré.

## Intégrité des fichiers protégés

Le manifeste historique `docs/RECONSTRUCTION_PROTECTED_SHA256_BASELINE.txt` répertorie 378 chemins. Chaque chemin a été comparé entre l’arbre propre de référence `7543144` et les fichiers de travail. Les deux SHA-256 par fichier sont consignés dans `docs/FINALIZATION_PROTECTED_SHA256_7543144_TO_WORKING.txt`.

- 378 chemins comparés; aucun manquant.
- 372 empreintes inchangées.
- 6 empreintes modifiées, toutes dans le périmètre autorisé de raccords de sortie/candidate ou de tests :

| Fichier | SHA-256 avant | SHA-256 après |
|---|---|---|
| `vitrine-video-app/src/main/assets/mockup/v10/android-v10-bridge.js` | `b5cc16762b4b7ab82f59618153a1b582fcfb0543d89f37fe29c6386b178cc1f0` | `8bc94846dd9398090e4dfb73ccfcab324e86d330a2d0217f540532dadc43c9ff` |
| `vitrine-video-app/src/main/assets/mockup/v10/index.html` | `3e26097f94c830b95aa6d67c374e86b8e13ef2b80b4c3464e2b19d11c2d1dd46` | `8df96e79ec5fda9077e8cd11800f536f7c710f17dc9e2dbabf1363cbc9ba3f4f` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | `065f9a68102a4379ab51a623c5992497ccaac258c69dcafa9e0947208efe65a7` | `a4f0d48df37796772576a714d4c3b7b3af6ff3530389ea73141fc76ac8521776` |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt` | `b9c379154b39f039952be937eb9dd3d1de965b80cbece18a593d41a694622f29` | `71951d2688841f4f6a92fe599db0c878622c0d95b716cd01007659571e48c1bd` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/LocalTestEntitlementStoreTest.kt` | `2ed14ce3f781d67ddaac98941ddeb417f24ee2b476f91dc6415ea8fc03d4566f` | `0f95c67cb64fc61fe13e21ed721744a878a1794ba32c2e67146164df9af427fe` |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/V10AndroidBindingContractTest.kt` | `e3e8fbe7e92c8ea6afdcf208ea3ab236e6d0d458120b004f744c83219273a105` | `dfd4a49c9f4b8183b77058acb45469bd38495dee0db471cf2a847262dfe30f32` |

Aucun ZIP de modèle, JSON de gabarit, moteur, catalogue ou fichier audio protégé n’a été modifié. Le contrôle spécifique des 11 packages ZIP préexistants a réussi; il ne remplace pas le relevé exhaustif de 378 empreintes ci-dessus.

## Vérifications exécutées dans cette session

- Réussi : `npm run test:v10-native-flow`.
- Réussi : `node tools/test_v10_canvas_fit.js` (5 cas d’ajustement, dont petite fenêtre, encoche et dimensions WebView exagérées).
- Réussi : `node tools/v10_visual_browser_audit.cjs` — 160 captures, 76 contrôles de parcours/mise en page, 0 erreur JavaScript. Ces captures navigateur ont été régénérées pendant l’audit, puis les quatre fichiers de preuve suivis par Git ont été remis à leur état initial pour éviter un bruit non nécessaire.
- Réussi : `python3 tools/test_global_music_catalog.py`, `python3 tools/verify_global_music_catalog.py` et `python3 tools/verify_protected_package_hashes.py`.
- Échec de lancement local du test Gradle : aucun `java`/`JAVA_HOME` n’est disponible dans cet environnement. Le test JVM n’est donc **pas** annoncé comme exécuté localement; la compilation et les tests Android/JVM doivent être lus dans le run GitHub Actions produit par le commit.

## Candidate GitHub Actions

Run Vitrine Video CI : [49836384474](https://github.com/j9028379-hue/vitrine-video/actions/runs/49836384474), commit `57065a3f1b82bb4c92c98210f9f0faf1bcfac842`. La suite JVM a terminé avec `JUNIT_TOTAL=224`, zéro échec/erreur. Le job de build a compilé debug, release et candidate; package candidate vérifié `com.vitrinevideo.app.candidate`, vérification `apksigner` réussie, audits APK protégés et médias réussis.

- Candidate APK : **99 888 100 octets**.
- SHA-256 : `9bb27e99e1a3323c7dd55d02ebe4c69bddf32ce6dc9c5e984c8976994e42ec02`.
- Artefact Actions ID `17019968075`, nom `VitrineVideo-candidate-99888100-9bb27e99e1a3323c7dd55d02ebe4c69bddf32ce6dc9c5e984c8976994e42ec02`, rétention 30 jours. [Ouvrir/télécharger l’artefact](https://github.com/j9028379-hue/vitrine-video/actions/runs/49836384474/artifacts/17019968075).
- L’artefact contient `CANDIDATE_MANIFEST.txt` et `CANDIDATE_SHA256SUMS.txt`, dont l’empreinte SHA-256 du certificat de signature de test et les détails de provenance. La signature a été vérifiée par le job; le bac d’exécution ne peut pas récupérer son ZIP depuis le stockage externe GitHub Actions pour recopier ici l’empreinte du certificat.
- Le package `.candidate` permet l’installation côte à côte, pas une mise à jour de l’application normale. Le certificat de test temporaire CI n’est pas la clé de production; ne pas tenter de remplacer une app existante avec cet APK. Aucun besoin ni demande de désinstallation.

Le run est globalement marqué **failure** uniquement parce que le job Android a échoué à démarrer l’émulateur KVM. Tous les tests JVM/build et le job d’APK candidat ont, eux, réussi. Cette distinction ne transforme pas les tests de compilation en validation physique Android.

## Limites des essais

- Les outils navigateur et le pont natif simulé ne testent ni CameraX réelle, ni lecture Media3 réelle, ni galerie/fournisseur de documents Android, ni partage réel.
- Aucun test fonctionnel n’a abouti sur émulateur ou téléphone physique : l’émulateur CI n’a pas démarré (KVM). Caméra, rendu vidéo, lecture, sauvegarde et partage nécessitent encore une validation sur Android physique. Le job Android raté n’est pas présenté comme un essai réussi.
- Les Pass n’impliquent aucun paiement, serveur ou droit commercial réel. Leur horloge accélérée est une simulation locale de test.
- L’APK candidate est une application distincte signée par une clé CI de test, et non une mise à jour de l’application de production. L’ID de package et la signature APK ont été validés par la CI; l’installation côte à côte n’a pas été essayée sur un téléphone et le certificat existant d’une installation précise n’a pas été comparé. Aucune désinstallation ni instruction de remplacement n’est demandée.

## Addendum — correction V10 et CI après le commit `08935ac`

Cet addendum décrit les corrections de maquette/parcours V10 livrées ensuite; il remplace pour l’état du dernier commit les résultats CI de la section précédente. Il ne prétend pas que l’émulateur ou un téléphone a validé le parcours natif.

### Changements livrés

- Libellés métier des formats Beauté et contrôles de narration désormais explicites et indépendants du format sélectionné.
- Cadrage Commerce adapté au canvas; contrôles restent accessibles sans intercepter l’action « Suivant ».
- Éligibilité et crédit vérifiés avant l’appel réseau, et retours rendus visibles même lorsque le lecteur natif recouvre la WebView.
- Les outils de lecture/commande native et la présentation du résultat restent couverts par les tests de flux V10.

### Vérifications

- Audit navigateur V10 réussi : **160 captures, 76 vérifications, 0 erreur JavaScript**; preuves dans `docs/evidence/v10-adaptive-browser/`.
- Réussi en local : `npm run test:v10-native-flow`, `node tools/test_v10_canvas_fit.js`, `python3 tools/test_global_music_catalog.py`, `python3 tools/verify_global_music_catalog.py`, `python3 tools/verify_protected_package_hashes.py` et `git diff --check`.
- Le run CI général [49854623965](https://github.com/j9028379-hue/vitrine-video/actions/runs/49854623965) a été relancé sur échec. Cette relance a **réussi** `assembleDebug + assembleRelease`, les audits d’APK, les suites JVM, les vérifications de paquets et la publication de l’artefact APK. Le run demeure globalement **failure** uniquement parce que l’étape de démarrage de l’émulateur KVM a échoué; aucun essai Android fonctionnel n’est donc confirmé.
- L’échec de build du premier essai venait du téléchargement de `gradle-8.10.2-bin.zip` depuis `services.gradle.org`, interrompu par `java.net.SocketTimeoutException: Read timed out` après 10 secondes. La compilation a réussi lors de la relance grâce au cache; il ne s’agissait pas d’une erreur de compilation source.
- Les logs/artefacts téléchargés depuis le stockage Azure de GitHub Actions ont répondu `EOF` dans cet environnement. Les métadonnées de run et les annotations API restent consultables; les APK n’ont donc pas été extraits localement.

### Release candidate T4

- Workflow dédié réussi : [run 49854624196](https://github.com/j9028379-hue/vitrine-video/actions/runs/49854624196), commit `08935acfa9c35ad4cb4470c7a9b78a4dfb22751f`.
- Artefact Actions `vitrine-video-beaute-t4-release-candidate`, ID `17027755536`, taille compressée **98 427 773 octets**, rétention jusqu’au 15 janvier 2027. La notice du job indique un APK de **98 861 901 octets**, SHA-256 `73d7c1afbecc02b13fc99f4e107d42a820387ee3e980d66222cb67284967ce60`.
- Signé avec une clé temporaire de vérification CI, **pas** avec une clé de production Google Play. Signature/audits et compilation Release réussis dans le workflow; il ne s’agit ni d’une publication Play Store ni d’une validation sur appareil.
- Un second artefact APK de release est aussi présent dans le run CI général (`apk-release-evidence`, ID `17030410006`); l’artefact principal cité pour les essais Beauté est celui du workflow T4 ci-dessus.

Le code applicatif correspondant est au commit `08935acfa9c35ad4cb4470c7a9b78a4dfb22751f`. Toute validation d’installation, de caméra, de lecteur natif, de partage, de crédit en conditions réelles et de rendu sur appareil reste à faire sur Android réel.
