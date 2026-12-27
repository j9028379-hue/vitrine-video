# adaptateur-reference/ — l'ANCIEN adaptateur (référence de comportement)

Ce dossier contient le code natif d'origine de l'app Vitrine Vidéo (décompilé), pour **consulter**
comment tout était câblé — pas pour être recopié tel quel dans une nouvelle app :

| Élément | Rôle d'origine |
|---|---|
| `java/…/MainActivity.java` (+ `$launchRealMontageRender$1$outcome$1`) | hôte WebView + pont `VitrineAndroid` (18 `@JavascriptInterface` [OBS]) + overlays caméra/revue/rendu/final + `launchRealMontageRender` (thread IO → `renderPackage`) |
| `java/…/bridge/` | serveur d'assets local pour la WebView (`appassets.vitrinevideo.local`, byte-range) — utile SEULEMENT si tu gardes une UI WebView |
| `java/…/audio/` | guide audio parlé des scènes (backend MediaPlayer) |
| `java/…/camera/`, `player/` | doublons de `chaine-capture/` (livrés là en jar compilé) |
| `flow/java/…/flow/` | contrats de session (référence — les classes vivent DANS `vitrine-engine.jar`) |
| `../moteur/vitrine-app-reference.jar` | la version **binaire complète** de tout ceci (121 classes) — sans les stubs |

## ⚠️ 5 stubs de décompilation dans ces sources (jadx n'a pas réussi)

`throw new UnsupportedOperationException(...)` remplace le vrai corps dans :
1. `MainActivity.java` — `launchRealMontageRender$lambda$121` (le lancement de rendu : construction
   sessionId, outputDir, listes de rejet). **Le vrai comportement est dans `vitrine-app-reference.jar`**
   (consultable avec un décompilateur local : javap/CFR/Fernflower).
2. `audio/GuideAudioController.java`
3. `bridge/AssetResponseBuilder.java`
4. `flow/CaptureProgressionStateMachine.java`
5. `flow/MockupResponseMapper.java`

Strings récupérables du bytecode pour la zone 1 [OBS] : tag logcat `VitrineRender`,
db de rotation `vitrine_music_rotation.db`, FileProvider `com.vitrinevideo.app.fileprovider`,
messages d'erreur « Le montage n'a pas pu aboutir. », « RETRY RENDER », « Montage automatique : ».
Le format exact du `sessionId` reste [?].
