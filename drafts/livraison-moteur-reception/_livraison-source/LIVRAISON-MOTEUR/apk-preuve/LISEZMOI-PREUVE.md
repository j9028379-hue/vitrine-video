# LISEZMOI-PREUVE.md — APK de preuve « filme 4 scènes puis rend la vidéo »

## Ce que fait l'app

Une seule activité (`ProofActivity`), UI minimale construite en code :

1. Demande les permissions CAMÉRA + MICRO.
2. Affiche la **preview caméra** via `CameraXSceneRecorder.bindPreview` (HD, portrait, audio [OBS]).
3. Pour chaque scène S1→S4 : bouton **FILMER** → **compte à rebours 3-2-1** (`RecordingCountdown`)
   → enregistrement `CameraXSceneRecorder.startRecording(sceneIndex, sceneId, duréeCible, capturesDir)`
   avec les durées du pack (**6/8/7/9 s** [OBS]) → arrêt auto → `onRecordingFinished(CapturedSceneTake)`
   (hash SHA-256 + sonde + validation DÉJÀ faits par la chaîne livrée).
4. **Relecture** de la prise (`VitrineMediaPlayer` + TextureView) → boutons **ACCEPTER / REFAIRE**.
5. Après 4 scènes acceptées : **MONTER LA VIDÉO** → copie du pack `RESTAURATION-T1-1.0.0.zip`
   (musique **chiffrée**) depuis assets → `engine.renderZipPackage(...)` sur thread de travail avec :
   réponses de démo (clés obligatoires du pack [OBS]), 4 `SceneCaptureDescriptor` mappés depuis les
   takes, `rotationDbFile = filesDir/vitrine_music_rotation.db` [OBS nom], `visitedScreens = 0..3`,
   `EngineConfig()` par défaut [OBS].
6. Affiche la **progression** (8 étapes + %) puis **joue le MP4 final**
   (`RenderResult.getOutputPath()`) — ou l'erreur (`RenderError.getCode/getMessage/getStage`).

## Ce que la preuve valide (et pourquoi RESTAURATION-T1)

- ✅ le jar moteur fonctionne dans une AUTRE application (package/signature différents) ;
- ✅ la chaîne de capture livrée filme et produit des prises conformes (validation intégrée) ;
- ✅ `renderZipPackage` consomme un pack vérifié (MANIFEST SHA-256) ;
- ⚠️ **le déchiffrement des coffres musicaux dans une nouvelle app** — LE point incertain. Si tu vois
  un `RenderError` à l'étape AUDIO_DECODE (`SHA-256 du coffre invalide` ou exception Keystore/HMAC),
  le scénario ❌ du NOTE-DECHIFFREMENT-MUSIQUE.md s'est réalisé : passe aux packs COMMERCE T1/T3/T4
  (musique en clair) ou récupère la procédure de clé d'origine.
- ✅ la lecture du rendu final.

## Comment compiler (obligatoire sur TA machine — le sandbox de préparation n'a pas d'Android SDK)

1. Android Studio (Ladybug ou plus récent — AGP 8.7.3 exige Gradle 8.9+ et **JDK 17**).
2. `File > Open…` → sélectionner le dossier `apk-preuve/` → laisser Gradle synchroniser
   (les versions sont épinglées dans `app/build.gradle.kts`).
3. `Run ▶` sur un appareil réel (**la caméra et MediaCodec ne fonctionnent pas sur la plupart des
   émulateurs** — minSdk 23, cible testée d'origine Android 6→15).
4. Les assets (pack + coffres + shaders + config) sont pris depuis `../assets-runtime/` par
   `sourceSets` — ne déplace pas ce dossier sans ajuster le chemin.

## Ce qui n'est PAS dans la preuve (par choix)

- Pas de WebView ni d'UI maquette (la preuve teste le moteur, pas l'interface).
- Pas de guide audio parlé (l'écran guide du pack est ignoré — on filme directement).
- Pas de `SessionLifecycleManager` (checkpoints, reprises) — la preuve gère ses 4 prises en mémoire ;
  pour une vraie intégration, réutiliser le contrat de session du jar (INTEGRATION.md §5).
- Pas de partage FileProvider (le MP4 reste dans le stockage privé ; chemin affiché).

## Dépannage rapide

| Symptôme | Cause probable |
|---|---|
| `Duplicate class kotlin.*` / `com.google.common.*` au build | tu as déclaré kotlin-stdlib/coroutines/Guava — retire-les (ils sont dans le jar moteur) |
| `RenderError` stage AUDIO_DECODE | déchiffrement du coffre — voir NOTE-DECHIFFREMENT-MUSIQUE.md |
| `UNSUPPORTED` à CAPABILITY_CHECK | encodeur matériel indisponible sur l'appareil de test — essaie un appareil plus récent |
| Problème de version media3 | tout doit être 1.5.1 [OBS] — vérifie la transitive dependency |
