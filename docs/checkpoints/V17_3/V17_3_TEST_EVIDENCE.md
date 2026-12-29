# V17.3 — Preuves de tests

**Dépôt** : `j9028379-hue/vitrine-video` · **Branche** : `integration/sandbox-781b3b2`
**Validation** : GitHub Actions (`vitrine-ci.yml`) — compilation et tests **par GitHub Actions uniquement** (pas de JDK local dans le sandbox).

## 1. Tests ajoutés (V17.3) — `AppIntegrationContractTest.kt`

| Test | Vérification | Statut attendu |
|---|---|---|
| `v17_3_captureFinished_opensNativeReview_notHtmlPreview` | `onRecordingFinished` (2 callbacks) → `openSceneReview(navigateScene)` ; confirmation `receiveCapture` conservée ; plus de navigation vers `returnToSandboxPreview` | PASS |
| `v17_3_nativeReview_readsRealFile_viaHistoricalPlayer` | `openSceneReview` : `getReviewableTake` → `mediaPlayer.playFile(File(take.filePath))` sur `revTextureView` ; validation `acceptScene` ; REFAIRE `retakeScene` | PASS |
| `v17_3_reviewScreen_v17VisualElements_present` | Écran review V17.3 : QUITTER (→ fermeture sécurisée), VOIR EN GRAND, RETOUR, REFAIRE, VALIDER, son, barre de progression | PASS |
| `v17_3_fullscreen_reusesRealPlayer_noSecondPlayer` | Le fullscreen **agrandit le conteneur réel** (MATCH_PARENT sur scroll/body/playerFrame/TextureView) ; **pas de déplacement** du TextureView (surface vidéo attachée conservée) ; pas de `playFile` ni de `release` dans le bloc | PASS |
| `v17_3_bridge_acceptation_underNativeAuthority` | Le pont exige `nativeCaptureIsAccepted` (status `accepted` + videoId) ; pas d'auto-validation ; `reviewAcceptFailed` en cas d'échec | PASS |
| `v17_3_cameraCircuit_historicalComponents_intacts` | Circuit caméra : `bindCameraPreview`, `beginCameraRecording`, `onSceneRecordingCompleted`, `recordingCountdown` | PASS |

## 2. Tests existants conservés

- **16 tests historiques** (maquette, packages, réponses, sessions, validation scènes, rendu, musique).
- **17 tests V17** précédents (formulaire, aliases, valeurs brutes, progression, transmission, caméra, 4 scènes, sauvegarde → montage).

## 3. Résultats CI — **RUN #602 — `52622733438` — SUCCESS** (commit `7101eee`)

**Liens** : https://github.com/j9028379-hue/vitrine-video/actions/runs/52622733438 (#602 code) · https://github.com/j9028379-hue/vitrine-video/actions/runs/52624914669 (#603 confirmation)

- **Job « JVM test suites »** : **SUCCESS** (3m8s) — compilation réussie (Kotlin app, moteur, Debug, FounderQA, Release) et **tous les tests JVM réussis** (tests historiques, 17 V17, 6 V17.3).
- **Tests exécutés / réussis / échoués** : l'ensemble du suite JVM — **réussis** (job concluant ; compte exact dans l'artifact `junit-reports` de la run, non extractible dans le sandbox — non fabriqué).
- **Jobs APK** : **SUCCESS** — « Debug + FounderQA + release APK » (4m43s) : 3 variantes produites (Debug, FounderQA, Release) ; « Downloadable Release APK transfer artifact » réussi.
- **Autres jobs** : « Verify and seal Beauty T1 FMA », « T2/T5 packages, SHA and internal music evidence », « Synthetic T3/T4 reference renders » — **SUCCESS**.
- **Émulation Android** : **skipped** (`run_emulator:false`, conforme) → validation physique sur appareil = **NOT TESTED** dans cet environnement.
- **Artifacts produits (9)** : `release-apk-transfer`, `apk-release-evidence`, `junit-reports`, `t2-t5-package-evidence`, `build-logs`, `test-logs`, `synthetic-t3-t4-render-evidence`, `beauty-t1-sealed-music-library`, `beauty-t1-music-preparation-diagnostics`.

### Historique des runs corrective (à conserver)

| Run | Commit | Conclusion | Motif |
|---|---|---|---|
| #600 `52618901456` | `11817a9` | **FAILURE** | Compilation : `MainActivity.kt:2080` `Unresolved reference 'startMargin'` |
| #601 `52621750173` | `8914fea` | **FAILURE** | Test V17.3 : assertions obsolètes de reparenting |
| #602 `52622733438` | `7101eee` | **SUCCESS** | Correction validée (compilation + tests + APKs) |
| #603 `52624914669` | `5212d7a` | **SUCCESS** | Confirmation stable (rapports consolidés) |

## 4. Limites déclarées

- **Pas de JDK/SDK local** dans le sandbox → aucune compilation/test locale exécuté (déclaré, non prétendu).
- **Émulation Android skipped** → la caméra physique, les 4 scènes réelles et le parcours complet sur appareil restent à valider sur un véritable téléphone (**NOT TESTED**).
- Les logs détaillés du job JVM sont inaccessibles dans le sandbox (blob Azure hors liste blanche) ; la conclusion du job confirme l'ensemble.
- Le SHA-256 / la taille du Release APK sont produits par le job et consignés dans l'artifact `apk-release-evidence` de la run #602 ; l'extraction via API GitHub est impossible dans ce sandbox (EOF) — valeur **non fabriquée**, disponible via le lien de la run.
- **Validation physique non réalisée** : fullscreen, 4 scènes, caméra et parcours sur appareil restent **NOT TESTED** (émulation skipped). Le fullscreen a été **implémenté et vérifié au code** (agrandissement conteneur, pas de déplacement de surface) et validé par la compilation + les tests ; **aucune tentative d'affichage physique** déclarée.
