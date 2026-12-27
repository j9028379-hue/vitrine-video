# Inventaire du moteur historique V1.7

**Statut : inventaire source terminé — aucune adaptation, compilation ou test Android exécuté.**

Date de référence : 2026-12-23 UTC.

## Provenance vérifiée

- Archive : `docs/engineering-archive/VITRINE_VIDEO_V17/COMPILATION_RECOVERY/VITRINE_VIDEO_V17_COMPILATION_ENGINEERING_2026-12-14.zip`
- Taille : **83211432 octets**
- SHA-256 : `0c81892fcd5f4247e1d8844651722999caf1497a9403235358642e5fbf751b0e`
- Snapshot source : `223e5e4f54634de645cae9828e5ab7c4498be0be`
- Le commit de publication `8e0ed3cd3f2f07ccb8019224f7c593acaecbc33f` fourni dans le message n’est pas un objet local et n’a pas été vérifié ici.

L’archive exacte a été retrouvée dans `/tmp` puis copiée à l’emplacement demandé. Le manifeste et la recette livrés avec l’archive sont conservés à côté.

## Contenu récupéré

- Projet Gradle complet avec les modules `:vitrine-render-engine` et `:vitrine-video-app`.
- Sources Kotlin/Java, manifestes, ressources, tests, outils et workflows historiques.
- 11 packages de gabarits historiques et catalogues/coffres audio.
- L’archive exclut les APK/AAR générés, les sorties de rendu et les fixtures brutes de test ; elle n’est pas une décompilation d’APK.

## Moteur historique

- **116 fichiers**, dont **61 fichiers Kotlin de production**.
- Le détail octet par octet, les catégories et le SHA-256 de chaque fichier sont dans `HISTORICAL_ENGINE_INVENTORY.json`.

| Package | Fichiers |
|---|---:|
| `api` | 4 |
| `assets_and_build` | 5 |
| `audio` | 11 |
| `capabilities` | 1 |
| `capture` | 2 |
| `export` | 3 |
| `form` | 2 |
| `graphics` | 10 |
| `interpreter` | 11 |
| `pkg` | 3 |
| `preview` | 1 |
| `root` | 50 |
| `security` | 2 |
| `server` | 1 |
| `timeline` | 4 |
| `video` | 6 |
### Chaîne CameraX → moteur

1. `CameraXSceneRecorder` sélectionne la caméra arrière, avec repli frontal.
2. CameraX `Preview` + `VideoCapture<Recorder>` enregistrent en HD avec repli SD et audio si autorisé.
3. La durée cible est surveillée avec marge de démarrage et watchdog.
4. `AndroidMediaExtractorProbe` contrôle le conteneur, la vidéo, les dimensions et la durée.
5. `PreFlightValidator.sha256File` et `SceneCaptureValidator` valident la prise.
6. `CapturedSceneTake` porte `CAMERAX_REAL`, puis `TemplateJobAssembler` et `VitrineRenderEngine` construisent et exécutent le `RenderJob`.

- Le fichier CameraX historique et actuel est identique : `59d06a513d97993dc0c4aa1f4f604e261bb589c74df05e8669dc5d3e475b7b27`.
- La capture CameraX ne doit donc pas être réécrite pour cette reprise.

## Comparaison avec le moteur actuel à préserver

- Moteur actuel : **156 fichiers**.
- Communs : **116**, dont **77 identiques** et **39 différents**.
- Historiques absents de l’actuel : **0**.
- Ajouts actuels absents de l’historique : **40**.
- Ces ajouts comprennent notamment les contrats de rotation, les montages empruntés, les effets et les profils de rendu.
- L’adaptation devra être sélective dans une copie isolée ; aucune suppression du moteur actuel n’est autorisée.

## Packages et musique

| Package | Octets | SHA-256 |
|---|---:|---|
| `BEAUTE-T1-ADAPTE-1.0.0.zip` | 210629 | `79bdaed0b2e39629f7d6444343080f59fe5e1a97a46d49b50682bbc31895a427` |
| `BEAUTE-T2-3.0.0.zip` | 468874 | `05f38258ea5c483cc1be9e9ec671056ccb42ac2576ef069f1fbc945772ea557c` |
| `BEAUTE-T4-ADAPTE-1.0.0.zip` | 432895 | `620c0cd0b88907335ff8bfec744861ea7d4e9018f1c752ec91af24465ff1c030` |
| `COMMERCE-T1-2.0.0.zip` | 2696573 | `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` |
| `COMMERCE-T2-1.0.0.zip` | 64342 | `2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e` |
| `COMMERCE-T3-1.0.0.zip` | 2768692 | `8c60f4a4dc3dea3582bafd62a802f0ce242c6c8474adbb9ffc819ce42aaf6871` |
| `COMMERCE-T4-1.0.0.zip` | 2468176 | `7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98` |
| `RESTAURATION-T1-1.0.0.zip` | 490351 | `ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76` |
| `RESTAURATION-T2-1.0.0.zip` | 1948598 | `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` |
| `RESTAURATION-T3-1.0.0.zip` | 472737 | `b4a257a8888324faa0540610bae8ce04fdbb398cde6e6bee5c46b50689b8fd99` |
| `RESTAURATION-T5-1.0.0.zip` | 329868 | `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` |

- Catalogue global : `vitrine-video-app/src/main/assets/music/global-catalog.json`
- Nombre déclaré : 30 pistes / 31 versions audio.
- Les 11 empreintes de packages ont été recalculées et comparées au manifeste de l’archive.

## Recette de compilation historique conservée

```bash
python3 tools/build_global_music_catalog.py
python3 tools/test_global_music_catalog.py
python3 tools/verify_global_music_catalog.py
python3 tools/verify_protected_package_hashes.py
./gradlew --version
./gradlew :vitrine-render-engine:testDebugUnitTest --stacktrace
./gradlew :vitrine-render-engine:assembleDebugAndroidTest --stacktrace
./gradlew :vitrine-video-app:testDebugUnitTest --stacktrace
./gradlew :vitrine-video-app:assembleDebug :vitrine-video-app:assembleDebugAndroidTest --stacktrace
```

Toolchain déclarée : Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, Java 17, compile/target SDK 35, min SDK 23, Media3 1.5.1, CameraX 1.4.0.

## Limites et garde-fous

- Aucun APK, aucune compilation, aucun émulateur et aucun test sur téléphone n’ont été produits par cet inventaire.
- Les rapports historiques ne sont pas une preuve de build ou de rendu du checkout actuel.
- Le défaut du bouton de présentation français signalé dans l’ancien design n’est pas corrigé ici : la maquette validée reste intacte.
- Le moteur actuel, ses 12 positions de rotation et ses contrats de comptage seront conservés dans le brouillon avant toute adaptation sélective.
