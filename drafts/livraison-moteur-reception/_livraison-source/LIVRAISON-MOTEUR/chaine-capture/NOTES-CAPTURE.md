# NOTES-CAPTURE.md — la chaîne de prise de vue livrée (tout est OBSERVÉ dans le code)

Classes : `vitrine-capture-chain.jar` (compilées) + `sources/` (référence).
Packages d'origine conservés : `com.vitrinevideo.app.camera`, `.player`, `.audio`.

## 1. Réglages caméra (CameraXSceneRecorder.java, lignes 126–137 [OBS])

| Réglage | Valeur observée | Note |
|---|---|---|
| Qualité | `QualitySelector.from(Quality.HD, FallbackStrategy.higherQualityOrLowerThan(Quality.SD))` | cible 720p, retombe à la qualité la plus proche disponible |
| Recorder | `new Recorder.Builder().setQualitySelector(qualitySelectorFrom).build()` | audio ajouté à la prise (voir §2) |
| Rotation cible | `Preview.Builder().setTargetRotation(0)` + `VideoCapture.Builder(rec).setTargetRotation(0)` | l'activité d'origine est **verrouillée portrait** (`screenOrientation="portrait"`) |
| Caméra | `cameraProvider.bindToLifecycle(owner, cameraSelector, preview, videoCapture)` | cameraSelector par défaut (lentille arrière [DÉD]) |
| Audio | `prepareRecording(...).withAudioEnabled()` **si** `RECORD_AUDIO` accordée | sinon vidéo muette |

## 2. Contrôles pré-prise (startRecording, [OBS])

1. `isRecording()` → refuse une prise simultanée.
2. `hasPermissions()` sinon erreur `"PERMISSIONS_MISSING"`.
3. caméra prête sinon `"CAMERA_NOT_READY"`.
4. **Espace disque** via `StatFs` — minimum **40 Mo** (`MIN_STORAGE_BYTES`) sinon
   `"INSUFFICIENT_STORAGE"` avec les Mo libres dans le message.
5. Fichier de prise : `capturesDir/<sceneId>_take_<epochMillis>.mp4`.
6. **Watchdog** d'arrêt automatique à `3500 ms + durée cible` (marge de démarrage).
7. Durée cible = `SceneCaptureGuideSpec.getDurationSec()` du pack (6/8/7/9 s selon scène [OBS]).

## 3. Compte à rebours (RecordingCountdown.java [OBS])

- Étapes de **700 ms** (`STEP_MS`), maintien final **450 ms** (`FINAL_HOLD_MS`), séquence 3-2-1
  **hors prise** (contrat `flux.json` : « 3–2–1 transitoire, hors prise » [OBS]).
- API : `new RecordingCountdown(hostViewGroup, () -> estFrancais())`, `start(onFinished)`,
  `cancel()`, `isRunning()`.

## 4. Contrôle de chaque prise (Callback — 5 méthodes [OBS])

```java
interface Callback {
    void onCameraReady();
    void onCameraError(String code, String message);   // PERMISSIONS_MISSING | CAMERA_NOT_READY | INSUFFICIENT_STORAGE | …
    void onRecordingTick(long elapsedMs, long targetMs);  // UI chrono/barre
    void onRecordingFinished(CapturedSceneTake take);  // prise VALIDÉE (hash+probe+validation faits)
    void onRecordingAborted();                         // annulée / watchdog
}
```

Post-traitement automatique inclus dans la prise [OBS] : `sha256` du fichier
(`PreFlightValidator.sha256File`), sonde `VideoMetadataProbe` (largeur/hauteur/rotation/audio présent),
`SceneCaptureValidator` (durée cible), le tout embarqué dans `CapturedSceneTake` (getters : sceneId,
sceneIndex, filePath, durationUs, width, height, rotation, audioPresent, sha256, validatedByMerchant,
recordedAtEpochMs, source — tous [OBS javap]).

## 5. Relecture et refaire

- Relecture : `VitrineMediaPlayer.playFile(File, TextureView, loop=true, autoPlay, Listener)` ;
  `Listener` = `onProgress(positionMs, durationMs, isPlaying)` + `onPlaybackError(String)` [OBS].
  Autres méthodes : `togglePlayPause()`, `pause()`, `replayWithSound()`, `seekToFraction(float)`,
  `release()` [OBS].
- **Refaire** : relancer `startRecording` pour la même scène — le nouveau take remplace l'ancien
  (contrat `flux.json` : « C:retry → invalider et supprimer la prise précédente » [OBS] ;
  implémentation de session : `SessionLifecycleManager.retakeScene` [DÉD, jar]).
- **Accepter** : `SessionLifecycleManager.acceptScene` / `onSceneRecordingCompleted(take)` [DÉD, jar]
  → checkpoint persistant.

## 6. Sauvegarde des 4 scènes

- Dossier de capture de la session : `SessionLifecycleManager.currentSessionCaptureDir()`
  (`sessions/<creationId>/captures/`) [OBS méthode + champs].
- Checkpoint écrit après chaque pas (`persistActiveCheckpoint`) ; reprise après crash :
  `tryRestoreUnfinishedCheckpoint` [OBS méthodes].
- Passage au moteur : mapper chaque `CapturedSceneTake` → `SceneCaptureDescriptor` (table de
  correspondance complète dans INTEGRATION.md §5).
- Anti-réutilisation : les sessions/hashes déjà consommés partent dans
  `rejectedPreviousSessionIds` / `rejectedPreviousCaptureSha256s` [OBS javap].

## 7. Câblage observé dans l'ancien app (adaptateur-reference/MainActivity.java)

`beginCameraRecording()` : spec de guide de la scène → dossier de capture de la session →
UI (« ● ON FILME », bouton ANNULER LA PRISE) → `startRecording(activeSceneIndex, sceneId, durée,
capturesDir, callback)` ; à `onRecordingFinished` → revue ; acceptation → scène suivante ou
montage [OBS].
