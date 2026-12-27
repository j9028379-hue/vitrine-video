# INTEGRATION.md — intégrer `vitrine-engine.jar` dans une autre application

**Version 1.0.0 — 26/12/2026.** Ce document est la spécification d'intégration officielle du dossier
`LIVRAISON-MOTEUR`. Le moteur (`vitrine-engine.jar`) est **verrouillé** : aucune classe
`com.vitrinevideo.engine.**` ne doit être modifiée, régénérée ou omise.

Statuts : **[OBS]** observé (javap/unzip/sha256 vérifiés ici) · **[DÉD]** déduit du code (non exécuté) · **[?]** inconnu.

---

## 1. Dépendances Gradle aux versions exactes

Versions **lues dans `META-INF/*.version` de l'APK d'origine** [OBS] :

```kotlin
dependencies {
    implementation(files("libs/vitrine-engine.jar"))          // LE moteur — SHA-256 dans moteur/GEL-SHA256.txt
    implementation(files("libs/vitrine-capture-chain.jar"))   // caméra/countdown/lecteur compilés (30 classes)

    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core:1.13.0")
    implementation("androidx.activity:activity:1.7.0")
    implementation("androidx.exifinterface:exifinterface:1.3.6")   // requis par RecordingCountdown [OBS import]
    implementation("androidx.camera:camera-core:1.4.0")
    implementation("androidx.camera:camera-camera2:1.4.0")
    implementation("androidx.camera:camera-lifecycle:1.4.0")
    implementation("androidx.camera:camera-video:1.4.0")
    implementation("androidx.camera:camera-view:1.4.0")
    // media3 1.5.1 [OBS — chaîne "1.5.1" présente 4× dans classes.dex, aucune autre candidate]
    implementation("androidx.media3:media3-common:1.5.1")
    implementation("androidx.media3:media3-exoplayer:1.5.1")        // lecteur final [OBS import VitrineMediaPlayer]
    implementation("androidx.media3:media3-transformer:1.5.1")     // OBLIGATOIRE : encodeur du moteur [OBS imports LowRamEncoderFactory]
    implementation("androidx.media3:media3-effect:1.5.1")          // effets/shaders du moteur [DÉD]
}
```

⚠️ **NE PAS déclarer** kotlin-stdlib, kotlinx-coroutines ni Guava : leurs classes sont **déjà
embarquées dans `vitrine-engine.jar`** (221 classes moteur + ~1850 classes Guava + stdlib/coroutines
observées dans `classes3.dex` [OBS]) — les redéclarer crée des doublons de classes au dexing.
L'artefact `media3-transformer` était absent des premières hypothèses de build : **cette liste est la
version corrigée et gelée** (AGP 8.7.3 [OBS], compileSdk 35 [OBS], minSdk 23 [OBS], Java 17).

Sous-paquets media3 requis par le jar (observés dans le dex [OBS]) : common, container, database,
datasource, decoder, effect, exoplayer, extractor, muxer, transformer — tous transitifs par
`media3-transformer` + `media3-exoplayer`.

## 2. Manifeste — permissions et composants

Snippet complet : `config-app/MANIFEST-snippet.xml`. Résumé [OBS] :

```xml
<uses-permission android:name="android.permission.CAMERA"/>
<uses-permission android:name="android.permission.RECORD_AUDIO"/>
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28"/>
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>
```
Le moteur lui-même n'exige pas de permission ; **la chaîne de capture oui** (caméra+micro, demandées
au runtime). `WRITE_EXTERNAL_STORAGE` n'est nécessaire que si tu publies le MP4 hors stockage privé.
FileProvider (partage) : authority libre, config `res/xml/file_paths.xml` fournie.

## 3. Assets à embarquer (chemins NON négociables)

Copier `assets-runtime/` **tel quel** dans `src/main/assets/` (ou l'ajouter en sourceSet — voir
`apk-preuve/app/build.gradle.kts`) :

| Chemin | Contenu | Pourquoi ce chemin |
|---|---|---|
| `assets/packages/*.zip` | les **8 packs** (4 COMMERCE + 4 RESTAURATION) | le moteur les charge par ce nom logique ; BEAUTE-T1 existe dans l'APK d'origine mais est exclu de cette livraison (ton choix) |
| `assets/music/<PACK>/<VERSION>/NN.mp3.vault` + `library.json` | **20 coffres chiffrés + 5 catalogues** (COMMERCE-T2, RESTAURATION-T1/T2/T3/T5) | `InternalMusicLibrary` résout les coffres à cet emplacement [DÉD] ; COMMERCE T1/T3/T4 ont leurs MP3 en clair DANS le zip du pack |
| `assets/shaders/` (18 .glsl) | effets GLES du moteur | chargés par nom — ne pas renommer |
| `assets/config/founder-audio-approvals.json` | traçabilité approbations | consommé par le runtime audio [DÉD] |

Polices : incluses DANS chaque pack (`templates/*/assets/fonts/` — DejaVuSans, DMSerifDisplay,
GreatVibes) — rien à ajouter.

## 4. Ordre des appels au moteur (signatures réelles [OBS javap])

```java
// 0. Construction (thread UI)
VitrineRenderEngine engine = new VitrineRenderEngine(context, new EngineConfig());
// 1. (optionnel) sonder l'appareil
CodecProbeSummary codecs = engine.probeDeviceCodecs();
List<Pair<String,String>> caps = engine.supportedCapabilities();
// 2. RENDU — méthode d'intégration sans session (celle de l'APK de preuve)
RenderOutcome outcome = engine.renderZipPackage(
        File templateZip,        // copie du zip du pack dans un File lisible
        File packageStorageRoot, // dossier où le moteur dépaquette les ressources
        String sessionId,
        Map<String,String> responses,
        List<SceneCaptureDescriptor> captures,
        File outputDir,
        File rotationDbFile,     // ex: new File(filesDir, "vitrine_music_rotation.db") [OBS nom dans bytecode]
        List<Integer> visitedScreens,
        RenderListener listener);
//    → BLOQUANT : appeler sur un thread de travail.
// Variante avec package déjà chargé (chargeur du pack = TemplatePackageRepository, côté hôte, dans le jar) :
RenderOutcome outcome2 = engine.renderPackage(LoadedTemplatePackage pkg, String sessionId,
        Map<String,String> responses, List<SceneCaptureDescriptor> captures,
        File outputDir, File rotationDbFile /*, + visitedScreens, listener, rejets — surcharges [OBS] */);
// 3. Annulation
engine.cancel();
// 4. Validation sans rendu
RenderPlan plan = engine.validateOnly(RenderRequest request);            // [? construction RenderRequest hors session]
Pair<RenderPlan,RenderRequest> v = engine.validateGuidedSession(GuidedCaptureSession session);
AssembledTemplateJob j = engine.validatePackageJob(LoadedTemplatePackage pkg, String sessionId,
        Map responses, List captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens);
```

`RenderListener` [OBS] : `onProgress(RenderProgress)`, `onCompleted(RenderOutcome.Success)`,
`onFailed(RenderOutcome.Failure)` — callbacks sur le thread du moteur → poster vers l'UI
(`runOnUiThread`).

**Ordre d'intégration global** [DÉD] : permissions runtime → recorder.bindPreview → (par scène :
countdown → startRecording → callback take → revue → accepter) ×4 → copie zip → renderZipPackage sur
thread IO → onCompleted → jouer `getResult().getOutputPath()`.

## 5. Champs de chaque prise (SceneCaptureDescriptor — 14 paramètres [OBS])

Remplissage depuis `CapturedSceneTake` (retourné par `CameraXSceneRecorder.Callback.onRecordingFinished`) :

| # | Paramètre | Source | Unité/Format |
|---|---|---|---|
| 1 | sessionId | ta session (ex `"preuve-"+UUID`) — format original [?] | String |
| 2 | templateId | id du pack (`RESTAURATION-T1`…) [OBS catalogue] | String |
| 3 | templateVersion | version du pack (`1.0.0`) [OBS catalogue] | String |
| 4 | sceneId | `take.getSceneId()` (`S1`…`S4`) [OBS] | String |
| 5 | localVideoPath | `take.getFilePath()` [OBS] | chemin absolu |
| 6 | durationUs | `take.getDurationUs()` [OBS] | **microsecondes** |
| 7 | width | `take.getWidth()` [OBS] | pixels |
| 8 | height | `take.getHeight()` [OBS] | pixels |
| 9 | rotation | `take.getRotation()` [OBS] | degrés |
| 10 | audioPresent | `take.getAudioPresent()` [OBS] | booléen |
| 11 | sha256 | `take.getSha256()` [OBS] | hex SHA-256 du fichier |
| 12 | recordingStatus | `SceneRecordingStatus.COMPLETED` (enum : NOT_STARTED, RECORDING, COMPLETED, FAILED, INTERRUPTED) [OBS] | |
| 13 | validatedByMerchant | `true` après revue acceptée (contrat `SessionLifecycleManager.acceptScene` [DÉD]) | |
| 14 | recordedAtEpochMs | `take.getRecordedAtEpochMs()` [OBS] | millisecondes époque |

Chaîne de contrôle d'une prise (déjà dans `vitrine-capture-chain.jar`) : hash SHA-256
(`PreFlightValidator.sha256File`) → sonde (`VideoMetadataProbe` : w/h/rotation/audio/durée) →
`SceneCaptureValidator` (durée vs `targetDurationSec`) → `CapturedSceneTake`. **Ne court-circuite
jamais ces étapes** : le moteur revalide à PREFLIGHT et rejette par hash.

## 6. Clés des réponses et durées — par pack [OBS, extraits des JSON]

Format : clés (★ = obligatoire selon le pack) — durées par scène en secondes.

| Pack | Clés des réponses | Durées S1–S4 |
|---|---|---|
| COMMERCE-T1 2.0.0 | `nom`★ `produit`★ `prix`★ `accroche`★ `quartier`★ `whatsapp`★ (schema-v2, additionalProperties:false) | total 30 s ; durées par scène non déclarées [?] |
| COMMERCE-T2 1.0.0 | `nom` `produit` `prix` `accroche` `quartier` `whatsapp` (required non déclaré [?]) | 6/8/7/9 |
| COMMERCE-T3 1.0.0 | `nom`★ `produit`★ `prix` `demonstration`★ `quartier`★ `whatsapp`★ | 6/8/7/9 |
| COMMERCE-T4 1.0.0 | `commerce`★ `produit`★ `habituel`★ `promo`★ `fin` `localisation`★ `whatsapp`★ (7 clés) | 6/8/7/9 |
| RESTAURATION-T1 | `nom`★ `produit`★ `prix`★ `whatsapp`★ `quartier`★ `accroche` | 6/8/7/9 |
| RESTAURATION-T2 | idem T1 | 6/8/7/9 |
| RESTAURATION-T3 | idem T1 | 6/8/7/9 |
| RESTAURATION-T5 | `nom`★ `offre`★ `contenu`★ `prix`★ `whatsapp`★ `quartier`★ (aucun optionnel) | 6/8/7/9 |

Toutes les valeurs sont des chaînes. Source : `form/questions.json` (+ `schema*.json`) de chaque pack.

## 7. Progression, sorties, erreurs — et redirection

- **Progression** `RenderProgress` [OBS] : `getStage()` (8 étapes PREFLIGHT → INTERPRETER →
  CAPABILITY_CHECK → TIMELINE → AUDIO_DECODE → VIDEO_RENDER → POST_VERIFY → FINALIZE),
  `getPercent()` (0–100), `getMessage()`.
- **Succès** `RenderOutcome.Success` → `getResult()` [OBS] : `getStatus/getTemplateId/
  getTemplateVersion/getRunId/getOutputPath/getOutputFileName/getSha256/getMusicId/getMusicCredit`
  (tous [OBS]) + `getReport()` (`RenderReport` : codec, fps, frames, durationSec, height, scenes[],
  renderDurationMs, peakHeapMb, colorMode, activeAudioScenes, addedTintApplied,
  decorativeBorderApplied, priceDisplayed).
- **Échec** `RenderOutcome.Failure` → `getError()` [OBS] : `getCode()`, `getErrorCode()`,
  `getMessage()`, `getStatus()`, `getStage()`, `getCauseClass()`, `getCauseChain()`.
  Codes d'erreur métier : schémas `schemas/render-error.json` de chaque pack.
- **Rediriger une sortie sans toucher au jar** : (1) décorateur sur `RenderListener` (chaque callback
  délègue puis relaie : analytique, copie, webhook) ; (2) après `onCompleted`, copier
  `getOutputPath()` où tu veux ; (3) partager via ton propre FileProvider ; (4) ton `outputDir`
  décide déjà du lieu d'écriture.

## 8. Valeurs de configuration (EngineConfig [OBS])

`new EngineConfig()` = **tous zéros / false** (sentinelles — le moteur résout ses valeurs internes) :
`minFreeStorageBytes=0, lowRamThresholdMb=0, maxSimultaneousDecoders=0, preferHardwareEncoder=false,
preferBaselineH264Profile=false, allowSoftwareFallback=false, audioSampleRateHz=0, audioChannels=0,
audioBitrateBps=0, videoBitrateBps=0, durationToleranceSec=0.0, cleanTempOnStart=false` [OBS
constructeur]. **Recommandation : garder le constructeur vide** (comportement validé). Si tu dois
régler finement, les 12 champs existent en copie constructive — chaque valeur non nulle remplace la
sentinelle [DÉD].

## 9. Rotation des musiques (invariant du moteur)

- Contrats JSON par pack [OBS] : `transition` (1→2→3→4→1 ou A→B→C→D→A), `state_key:
  last_successful_music_id`, `state_update_policy: after_success_only`, `failed_render_state_policy:
  unchanged`, `no_immediate_repeat: true`, `explicit_repeat_policy: reject`,
  `explicit_selection_policy: exact_successor_only`, `first_render_variant_id`.
- Exécution [OBS classes + bytecode] : `StrictMusicRotation` + `CyclicRotationAlgorithm` +
  `AndroidSqliteRotationStore` — SQLite transactionnelle « committed on success » ; fichier passé en
  `rotationDbFile` (nom d'origine : `vitrine_music_rotation.db`).
- **Ne fabrique jamais toi-même le choix de la piste** : passe simplement le même `rotationDbFile` à
  chaque rendu. Échec de rendu = curseur inchangé = même piste au prochain essai [OBS contrat JSON].
- Coffres chiffrés : voir `config-app/NOTE-DECHIFFREMENT-MUSIQUE.md` (classes DANS le jar ; risque
  AndroidKeyStore à tester — c'est le rôle de l'APK de preuve).

## 10. Chaîne de prise de vue livrée

Voir `chaine-capture/NOTES-CAPTURE.md` (réglages caméra observés, compte à rebours, contrôle de
prise, relecture/refaire, sauvegarde des 4 scènes). Les classes compilées sont dans
`vitrine-capture-chain.jar` (30 classes [OBS]) et les sources de référence dans
`chaine-capture/sources/`.

## 11. APK de preuve

`apk-preuve/` — projet Gradle complet : FILME 4 scènes avec la chaîne livrée puis rend la vidéo avec
**RESTAURATION-T1 (musique chiffrée)** et joue le résultat. Mode d'emploi et limites :
`apk-preuve/LISEZMOI-PREUVE.md`.

## 12. Risques connus (résumé honnête)

1. Déchiffrement des coffres dans une nouvelle app : **[?]** jusqu'au test sur appareil (§9).
2. Aucun rendu n'a été exécuté dans le sandbox de préparation (pas d'Android) : tout comportement
   d'exécution est [DÉD] du code.
3. Sources de référence décompilées : 5 stubs jadx (liste dans `adaptateur-reference/LISEZMOI.md`) ;
   les jars, eux, sont complets.
4. Le format exact de `sessionId` d'origine est dans un stub [?] — utilise le tien (le moteur ne l'a
   jamais contraint côté signature publique).
