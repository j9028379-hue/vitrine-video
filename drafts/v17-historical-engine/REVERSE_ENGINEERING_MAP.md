# Reverse engineering du moteur historique V17

## Statut et limite de preuve

Cette carte décrit les sources inspectées, pas une validation matérielle. L’archive
`docs/engineering-archive/VITRINE_VIDEO_V17/COMPILATION_RECOVERY/VITRINE_VIDEO_V17_COMPILATION_ENGINEERING_2026-12-14.zip`
contient le snapshot de compilation `223e5e4f…` et ses sources, mais pas d’APK/AAR.
L’identité de cet archive avec l’APK précis validé par l’utilisateur reste à confirmer.

**Aucune réécriture du moteur actif n’a été faite.** Les tests JSDOM du brouillon browser ne
prouvent ni CameraX, ni Media3, ni un téléphone, ni un MP4 produit.

## 1. Capture et synchronisation

`CameraXSceneRecorder.kt` est **byte-for-byte identique** entre l’archive historique et l’actuel :
SHA-256 `59d06a513d97993dc0c4aa1f4f604e261bb589c74df05e8669dc5d3e475b7b27`.

Chaîne actuelle, déjà présente dans le snapshot historique :

1. `MainActivity.bindCameraPreview` ouvre `ProcessCameraProvider`, sélectionne la caméra arrière
   puis frontale, lie un `Preview` et un `VideoCapture<Recorder>` au cycle de vie Android.
2. `RecordingCountdown` exécute `3 → 2 → 1 → ON FILME !`; son callback appelle ensuite
   `CameraXSceneRecorder.startRecording`. Le compte à rebours n’est pas enregistré dans la prise.
3. CameraX enregistre directement un MP4 avec audio. Le statut `VideoRecordEvent.Status` pilote
   le compteur; à la durée cible, avec une marge de warm-up, `Recording.stop()` est appelé.
   Un watchdog ferme aussi une prise bloquée.
4. `VideoRecordEvent.Finalize` vérifie l’erreur, sonde le MP4 avec `AndroidMediaExtractorProbe`,
   calcule son SHA-256 et applique `SceneCaptureValidator`. Seule une prise valide produit
   `CapturedSceneTake`.
5. `SessionLifecycleManager` enregistre la prise, impose l’ordre et la propriété de session.
   L’acceptation marchand passe ensuite par `acceptScene`.

La synchronisation du montage ne se fait donc pas par une horloge JavaScript. Les prises sont
mesurées dans leur conteneur, validées, puis placées dans un plan de frames par
`TemplateJobAssembler`, `GuidedCaptureSession` et `PreFlightValidator`.

## 2. Gabarits, réponses et compteur de rotation

- Le ZIP de gabarit est décompressé dans un répertoire de ressources local.
- `LoadedTemplatePackage` charge le manifest, le formulaire, la partition de montage, le profil
  audio et, le cas échéant, le montage en couches.
- `TemplateJobAssembler` ne fabrique pas les réponses du commerçant : il valide les champs
  requis/visibles et les quatre prises avant de créer `RenderRequest`.
- `PreFlightValidator` vérifie les empreintes, la session, l’ordre des scènes, les flux vidéo,
  les durées et les polices avant export.
- `TimelineEngine` convertit frames et microsecondes selon le FPS du plan. Les segments, effets,
  overlays et transitions sont lus depuis le plan JSON.

Les ajouts actuels ne doivent pas être effacés par une copie de l’archive :

- `RenderRotationCoordinator` réserve un profil de montage et une piste musicale, avec SQLite,
  et ne valide la consommation qu’après un export vérifié.
- `RotationCycle` conserve les consommations et les pistes ignorées; `TrackRotationStore` gère
  aussi les anciens profils.
- `Media3RenderPipeline` accepte actuellement un `RenderProfile` et applique `outputResize`
  pour une sortie adaptée au téléphone.

Ces fonctions sont des adaptations ultérieures au socle historique, pas des preuves que
l’archive les contenait.

## 3. Montage Media3/OpenGL

`Media3RenderPipeline.execute` construit des `EditedMediaItem` à partir des prises validées,
avec fenêtres source, vitesse de lecture et retrait de l’audio lorsque la voix est recompilée.

Le montage utilise :

- un `EditedMediaItemSequence` pour les prises;
- `Composition.Builder` pour les séquences vidéo/audio;
- `VitrineAudioProcessor` pour le PCM stéréo et le ducking voix/musique;
- `VitrineTemporalFrameOverlay`, `VitrineBitmapTextOverlay`,
  `VitrineDeclarativeFinalOverlay` et les effets de composition OpenGL;
- `Transformer` en H.264/AAC, avec `CountDownLatch` et callbacks de progression.

Le chemin `executeLayered` utilise `LayeredTimelineScheduler` et
`LayeredVideoCompositorSettings` pour conserver des couches simultanées sur des voies
indépendantes. Il ne faut pas les transformer en coupes séquentielles.

La musique est extraite depuis les assets du package local, décodée par `PcmTrackDecoder` en
PCM 48 kHz stéréo, puis mixée. Aucun service externe n’est nécessaire à ce chemin.

## 4. Voix, musique et scènes dans l’APK

Le package de gabarit est un ZIP d’asset Android. Le moteur lit ses fichiers décompressés;
les pages WebView lisent les MP3/MP4 via `AssetWebRequestHandler`, qui sert les assets locaux
sous `https://appassets.vitrinevideo.local/`.

Constats de packaging dans la branche actuelle :

- `prepareLot17Assets` exclut notamment
  `mockup/v17/presentations/assets/coiffeu*.mp3`,
  `.../estheticienne.mp3` et
  `.../v10-original/**/vo-presentation-*.mp3`.
- Or `presentations/presentation.js` référence ces voix selon le secteur, la spécialité et la
  langue. Des assets absents du package Gradle ne peuvent pas être lus dans un APK construit
  depuis ce staging.
- Les médias du brouillon browser étaient des liens symboliques vers la source officielle. Une
  copie ou un artefact qui ne matérialise pas ces liens ne contient pas les fichiers.

Le brouillon `drafts/v17-browser-adaptation/` a été corrigé séparément pour être autonome :
383 médias ont été matérialisés, puis les 458 fichiers source ont été vérifiés par SHA-256.
Ce contrôle ne change pas les exclusions Gradle et ne produit pas d’APK.

## 5. Compilation locale et GitHub Actions

Snapshot historique documenté : Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, Java 17,
SDK 35, min SDK 23, CameraX 1.4.0, Media3 1.5.1.

- `settings.gradle.kts` inclut `:vitrine-render-engine` et `:vitrine-video-app`.
- Les workflows historiques `_android-ci.yml` et `beauty-t2-release.yml` préparent les packages,
  installent JDK/SDK/Gradle, exécutent les tests JVM, compilent les APK de test et Release,
  puis vérifient signature, packages et artefacts.
- Dans la branche actuelle, `.github/workflows/assembly.yml` organise les contrôles de map,
  le build/signature de l’APK candidate, le test émulateur et la publication.
- `.github/workflows/draft-historical-adaptation.yml` ne teste pas une copie native fidèle :
  il substitue `adapted-engine` dans le workspace CI. Tant que ce dossier reste une adaptation,
  son succès ne prouve pas le moteur historique.

La commande locale de référence est `./gradlew :vitrine-video-app:assembleDebug`, après JDK 17,
Android SDK 35 et `local.properties`. Aucun build Android n’a été exécuté dans cette passe.

## 6. Copie fidèle recommandée

1. Geler une référence hashée du snapshot qui correspond à l’APK validé.
2. Conserver `CameraXSceneRecorder`, le cycle capture/validation, `TemplateJobAssembler`,
   `PreFlightValidator`, `TimelineEngine`, les plans JSON et `Media3RenderPipeline` comme socle.
3. Différer fichier par fichier les ajouts actuels de rotation, musique, profils et effets;
   ne pas les supprimer globalement.
4. Corréger le staging Gradle pour que chaque média référencé par une page soit réellement
   présent dans l’APK, avec un contrôle des octets dans l’APK.
5. Valider sur téléphone : voix locales, quatre prises CameraX, progression Media3, MP4 final,
   puis seulement comparer les formats/modèles/comptages avec l’original.

## Preuves exécutées dans cette passe

- Comparaisons SHA-256 archive/moteur actuel et inventaire des médias : résultats ci-dessus.
- `materialize-media.py --check` : 458 fichiers, aucun lien symbolique, hashes conformes.
- Tests JSDOM du pont : succès; routes HTTP : 8/8.
- Serveur de brouillon : MP3 avec `Range` → réponse 200 complète identique; MP4 avec `Range` →
  réponse 206 partielle.

Ces résultats ne constituent pas une validation CameraX/Media3/téléphone et ne corrigent pas
les exclusions de l’APK actif.
