# Livraison moteur — intégration Android

## État réel de cette passe

- La copie WebView de 14 pages et ses styles sont conservés dans `drafts/livraison-moteur-reception/app/`.
- Le pont natif et le module `webview/` sont préparés, mais **aucun APK n’a été construit dans le sandbox local** et **aucun test téléphone n’a été exécuté**.
- Les tests JSDOM du module et les contrôles SHA-256 locaux passent après les dernières modifications de corrélation. Aucun `javac`, Gradle ou `adb` exploitable n’est disponible dans ce sandbox : les sources Java modifiées n’ont pas été compilées dans cette passe, aucun APK n’a été produit et aucun test téléphone n’a été exécuté. Une ancienne mention de compilation ciblée ne doit pas être utilisée comme preuve des sources actuelles.
- Le projet `apk-preuve/` est la copie du projet de preuve fourni par le ZIP. Le nouveau module `webview/` ne modifie pas les sources V17.

## Sources figées

La seule archive source est `google_drive/LIVRAISON-MOTEUR.zip` :

```text
SHA-256  d596b72fc5534ad42834cad96f1cd684b11062e5971dd31087af1de9b7f7a5cb
```

Empreintes des deux JAR repris dans `apk-preuve/app/libs/` :

```text
vitrine-engine.jar           ee7799c1e219d93633947cef3472494a959f639613940fd62a8aee7feb30488f
vitrine-capture-chain.jar    d113af81e8e114f591d6312614363f7c955c89c08f66f22595fb269b6054d61f
```

`android/RUNTIME_MANIFEST.sha256` décrit les 52 fichiers de `assets-runtime/` (huit packs, coffres musicaux, shaders et configuration). `android/SOURCE_ZIP.sha256` conserve l’empreinte de l’archive sans committer le ZIP Drive.

Les huit packs sont ceux du ZIP. Les packs V17 de même nom ne sont pas copiés : le script de vérification refuse leur substitution. Les médias WebView sont comparés octet pour octet à `vitrine-video-app/src/main/assets/mockup/v17/`.

## Architecture

| Fichier | Responsabilité |
|---|---|
| `webview/app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java` | WebView, interface `__vitrineNative`, rendu, progression, exports et callbacks |
| `DeliverySession.java` | singleton process-wide du `SessionLifecycleManager` figé, partagé par le WebView et la capture |
| `CaptureActivity.java` | permissions, aperçu CameraX, compte à rebours, enregistrement et relecture native Refaire/Accepter |
| `PlaybackActivity.java` | lecture native du MP4 via `VitrineMediaPlayer` |
| `PackContract.java` | lecture du contrat généré, mapping des réponses et vérification SHA-256 des entrées |
| `CaptureRecord.java` | métadonnées de prise ; `CaptureStore.java` est conservé comme ancien stockage, plus utilisé par les activités |
| `CreditLedger.java` | registre local de démonstration, trois crédits, un débit par vidéo |
| `app/livraison-moteur-native.js` | transport optionnel entre les événements DOM et `__vitrineNative` ; inerte dans un navigateur |
| `app/pack-contracts.json`, `app/pack-contracts.js` | contrats générés depuis les JSON des huit packs |

Les URI de prévisualisation Web sont des URL HTTPS locales (`appassets.vitrinevideo.local/localmedia/...`) interceptées par le WebView. Elles ne sont pas des URL publiques : les prises sont limitées à la création native courante et le MP4 final au chemin canonique `vitrine_exports/<UUID>/Film.mp4`. Le partage utilise séparément un `FileProvider` privé avec permission de lecture. Le chemin d’un fichier ne vient pas d’une donnée WebView arbitraire : les métadonnées de capture sont contrôlées et le SHA-256 du fichier est revérifié. Le rendu `renderPackage` est appelé sur l’exécuteur de travail avec les `VerifiedSessionRenderInputs` du manager, dans `vitrine_exports/<creationId>`, avec le même fichier de rotation musicale à chaque essai. Après vérification du MP4, le pont publie le fichier via `TemplatePackageRepository.publishFinalVideo`, puis appelle `onRenderSucceededAndVerified` ; la session est donc clôturée seulement après la publication. Le fallback qui retourne le chemin temporaire comme publication est refusé. Pour la lecture et l’export du MP4 final, le pont recalcule aussi l’identifiant déterministe à partir de `creationId` et du SHA-256 du fichier ; un identifiant arbitraire ne permet pas d’exporter une autre vidéo. Les copies MediaStore et legacy sont vérifiées par taille et SHA-256.

Les exports répétés d’une même vidéo restent gratuits, mais effectuent bien l’enregistrement ou le partage demandé. Le registre de crédits est partagé entre les Activities du process et sérialise les demandes ; chaque capture et chaque partage a aussi son propre code de résultat Android pour ignorer les callbacks tardifs. Le callback asynchrone d’enregistrement capture également `requestId`, `videoId` et `creationId` au lancement : après un reset ou une nouvelle sortie, il est ignoré au lieu de compléter la demande courante. Les réservations empêchent de dépenser plusieurs fois le dernier crédit.

### Contrats de packs

Les questions et les durées ne sont pas déduites de `ProofActivity`. Le générateur lit chaque pack du ZIP :

```bash
python3 drafts/livraison-moteur-reception/android/tools/generate_pack_contracts.py \
  --zip google_drive/LIVRAISON-MOTEUR.zip \
  --old-questions drafts/livraison-moteur-reception/app/suite/questions-v10.js \
  --output-json drafts/livraison-moteur-reception/app/pack-contracts.json \
  --output-js drafts/livraison-moteur-reception/app/pack-contracts.js
```

Le champ WebView `fields` reste en `q-*` pour préserver les pages. Le pont reçoit `engineFields`, construit depuis `engineKey` du contrat. Les cas suivants sont couverts par les tests :

- T1 : captures 8/10/9/11 s et parties conservées 6/8/7/9 s ;
- T3 : `demonstration`, prix facultatif ;
- T4 : `commerce`, `habituel`, `promo`, `fin`, `localisation` ; `fin` est facultatif dans l’UI mais reste une clé requise par le schéma ;
- R5 : `offre` et `contenu` ;
- les autres packs : leurs propres questions et durées 6/8/7/9 s.

## Vérifications locales

Depuis la racine du dépôt :

```bash
node drafts/livraison-moteur-reception/tests/contract.test.cjs
node drafts/livraison-moteur-reception/tests/smoke.test.cjs
node drafts/livraison-moteur-reception/tests/pack-contract.test.cjs
python3 drafts/livraison-moteur-reception/android/tools/verify_frozen_inputs.py \
  --zip google_drive/LIVRAISON-MOTEUR.zip
(cd drafts/livraison-moteur-reception && sha256sum -c SOURCE_MANIFEST.sha256)
(cd drafts/livraison-moteur-reception/android/assets-runtime && sha256sum -c ../RUNTIME_MANIFEST.sha256)
```

`verify_frozen_inputs.py` vérifie les deux JAR, l’archive si elle est fournie, les 52 assets runtime, les huit packs, le manifeste WebView et les médias V17. Il contrôle aussi les points d’entrée natifs, les permissions, les signatures sensibles (`countdown.isRunning()`, méthode exposée par le JAR de caméra figé) et l’absence des anciens contrats actifs `CaptureStore`, `renderZipPackage` et `validatedScenes` dans les activités. Ce sont des contrôles statiques ciblés ; la compilation `javac` locale est séparée et ne remplace ni un APK complet ni un test d’exécution Android.

## Build des deux APK

Avec JDK 17, SDK Platform 35 et Build Tools 35 installés :

```bash
./gradlew -p drafts/livraison-moteur-reception/android/apk-preuve assembleDebug assembleRelease --stacktrace --no-daemon
./gradlew -p drafts/livraison-moteur-reception/android/webview assembleDebug assembleRelease --stacktrace --no-daemon
```

Les APK Debug et Release sont produits dans :

```text
drafts/livraison-moteur-reception/android/apk-preuve/app/build/outputs/apk/debug/
drafts/livraison-moteur-reception/android/apk-preuve/app/build/outputs/apk/release/
drafts/livraison-moteur-reception/android/webview/app/build/outputs/apk/debug/
drafts/livraison-moteur-reception/android/webview/app/build/outputs/apk/release/
```

Les artefacts CI contiennent les deux APK Release signés (`proof.apk` et `application.apk`), leurs empreintes SHA-256, les identités `aapt` et les vérifications `apksigner`.

Le module WebView fusionne temporairement, dans `app/build/generated/delivery-web-assets/`, les médias V17 puis la copie isolée. Les fichiers de la copie isolée sont placed à la racine de ce répertoire généré (par exemple `assets/touch.js`, et non `app/assets/touch.js`). Cette fusion est obligatoire pour les clones où les médias de la copie sont ignorés par Git. La tâche `prepareDeliveryWebAssets` utilise `android/tools/prepare_webview_assets.py`; la tâche `verifyDeliveryInputs` contrôle le manifeste de cette fusion avant `process*Assets`. Elle ne modifie ni V17 ni les packs.

Pour tester la fusion sans Gradle :

```bash
python3 drafts/livraison-moteur-reception/android/tools/prepare_webview_assets.py \
  --v17 vitrine-video-app/src/main/assets/mockup/v17 \
  --overlay drafts/livraison-moteur-reception/app \
  --output /tmp/vitrine-webview/build/generated/delivery-web-assets
python3 drafts/livraison-moteur-reception/android/tools/verify_frozen_inputs.py \
  --repo . --web-root /tmp/vitrine-webview/build/generated/delivery-web-assets
```

Le script refuse une destination qui n’est pas un répertoire `delivery-web-assets` sous un chemin `build/`, afin de ne pas supprimer une source.

Le workflow `.github/workflows/delivery-motor.yml` ne lance ni les anciens tests ni l’émulateur. Il vérifie que les entrées sont trackées par Git et contrôle leurs SHA-256, compile Debug et Release pour les deux projets, signe les deux APK Release avec une clé temporaire créée sur le runner, vérifie les signatures et les identifiants d’application, puis publie les artefacts `livraison-moteur-preuve-<run_id>` et `livraison-moteur-application-<run_id>`. La clé temporaire est supprimée dans le step de signature ; aucun secret Actions n’est utilisé.

## Checklist obligatoire sur téléphone

Ces points ne sont pas validés par JSDOM :

1. Refus puis autorisation des permissions caméra/micro ; aucun enregistrement pendant le compte à rebours.
2. Appel entrant ou changement d’application pendant la capture ; reprise sans prise fantôme.
3. Relecture avec son, Refaire, Accepter, et conservation des trois autres scènes.
4. Quitter/reprendre, mort du processus et retour après une erreur de rendu.
5. Lecture des URI privées dans la relecture WebView et dans `PlaybackActivity`.
6. Progression des huit étapes, échec/réessai, MP4 final et SHA-256.
7. Déchiffrement des coffres musicaux dans AndroidKeyStore et rotation sans répétition immédiate.
8. Enregistrement MediaStore, partage, annulation, exports répétés d’une même vidéo, absence de double débit et un seul crédit par `videoId`.

Le registre de crédits est une simulation locale de démonstration, pas un paiement ou une transaction serveur.
