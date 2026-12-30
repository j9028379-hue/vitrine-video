# V18.4 — Rapport de correction : cycle annulation → nouvelle prise → prévisualisation

**Mission corrective V18.4** · Branche `integration/sandbox-781b3b2`
Date : 2026-12-30 · Statut : **VALIDÉ — CI run #612 SUCCESS (226/226 JVM)**

## 1. Cause exacte confirmée

**Symptôme** (confirmé par le fondateur sur téléphone) : la caméra fonctionne,
le countdown fonctionne, l'enregistrement normal fonctionne, le bouton supérieur
ne perturbe plus la prise, l'annulation ramène bien l'interface à zéro — mais
**après une annulation suivie d'une nouvelle prise**, la caméra termine son
enregistrement **sans ouvrir la prévisualisation** : l'écran reste bloqué, et
une tentative peut afficher « La caméra n'est pas prête ».

**Cause technique** : dans `MainActivity.kt`, `notifyWebCaptureFinished()`
contient :

```kotlin
val pending = pendingHostCapture ?: return // native-only / legacy path
```

Lorsque `pendingHostCapture` est nul — notamment pour une **nouvelle prise
lancée depuis le parcours natif après une annulation**, où aucune demande Web
capture n'est en attente — la fonction **retourne immédiatement**. Or
l'ouverture de la prévisualisation était placée **dans le callback `onConfirmed`**
transmis à cette fonction. Conséquence : `openSceneReview()` n'était **jamais
appelé**, la prise se terminait sans navigation, et l'écran restait bloqué.

## 2. Fonctions corrigées

| Fonction | Correction |
| --- | --- |
| `notifyWebCaptureFinished()` | **Deux chemins de finalisation distincts** (Chemin A / Chemin B, voir §3) |
| `onRecordingFinished()` (2 callbacks) | Suppression de l'appel anticipé `cameraRecorder.unbind()` : la caméra n'est libérée qu'au moment où le chemin de finalisation prend en charge la navigation |
| `showCaptureDeliveryError()` | Libération de la caméra (`runCatching { cameraRecorder.unbind() }`) après le refus de réception Web |

## 3. Diff complet

### A. `notifyWebCaptureFinished()` — deux chemins de finalisation distincts

```diff
-        val pending = pendingHostCapture ?: return // native-only / legacy path
+        val pending = pendingHostCapture
+        if (pending == null) {
+            // V18.4 — Chemin B : aucune demande Web capture en attente (prise
+            // lancée depuis le parcours natif, ou finalisation sans demande Web).
+            // La finalisation ne doit pas être abandonnée silencieusement : une
+            // prise réelle terminée ouvre directement l'écran natif historique de
+            // prévisualisation (openSceneReview) avec la vraie prise enregistrée.
+            // Aucune confirmation Web ne peut arriver, on ne l'attend pas.
+            if (outcome == "success" && take != null && onConfirmed != null) {
+                onConfirmed(take.sceneIndex)
+            }
+            return
+        }
         pendingHostCapture = null
```

**Chemin A — une demande Web est en attente** (`pending != null`) : le payload
est transmis à `receiveCapture()` ; la navigation vers la prévisualisation
s'effectue **uniquement** si la Sandbox confirme `true` (`accepted`) ; les
refus (`!accepted` → `showCaptureDeliveryError`) et les erreurs de transfert
sont conservés ; aucune capture n'est jamais déclarée acceptée sans
confirmation réelle.

**Chemin B — aucune demande Web n'est en attente** (`pending == null`) : la
finalisation n'est **pas abandonnée silencieusement**. Une prise réelle terminée
(`outcome == "success"`, `take != null`) ouvre **directement** l'écran natif
historique `openSceneReview(sceneIndex)` avec la **vraie prise enregistrée** —
pas de lecteur fictif, pas de confirmation Web attendue (elle ne peut pas
arriver).

**Aucune double navigation** : les deux chemins sont mutuellement exclusifs
(`pending == null` contre `pending != null`), et chaque chemin contient un
seul point d'appel `onConfirmed(...)`.

### B. `onRecordingFinished()` (2 callbacks) — unbind différé

```diff
                 sessionManager.onSceneRecordingCompleted(take)
-                cameraRecorder.unbind()
+                // V18.4 — la caméra n'est libérée qu'au moment où le chemin de
+                // finalisation prend en charge la navigation (openSceneReview),
+                // jamais avant : la capture reste récupérable.
                 val scene1Based = (take.sceneIndex + 1).coerceIn(1, 4)
```

La caméra n'est libérée qu'au moment où la navigation est effectivement
prise en charge (`openSceneReview` appelle `cameraRecorder.unbind()` en son
début) ; la capture reste récupérable entre la fin de l'enregistrement et la
navigation.

### C. `showCaptureDeliveryError()` — libération après refus

```diff
     private fun showCaptureDeliveryError(scene: Int) {
         android.util.Log.w("VitrineTransfer", "CAPTURE_DELIVERY_ERROR scene=$scene — payload refusé, prise conservée")
+        // V18.4 — refus de réception Web : la caméra est libérée après que le
+        // chemin de finalisation a pris en charge le refus (la prise reste
+        // récupérable dans le registre natif).
+        runCatching { cameraRecorder.unbind() }
```

## 4. Cycle d'annulation (§5) — préservé

- L'annulation demande l'arrêt réel de la prise (`cancelActiveRecording()`
  dans `onCameraActionClick`, bouton désactivé jusqu'à la confirmation).
- Le fichier partiel est supprimé selon le mécanisme existant (`discardCurrentRecording`
  dans `CameraXSceneRecorder.kt` — **non modifié**).
- `activeRecording` est libéré uniquement après l'événement natif Finalize
  (composant protégé, intact).
- `onRecordingAborted()` réinitialise les indicateurs, la durée et la
  progression, et réactive le bouton après confirmation réelle.
- Une nouvelle prise est autorisée après cette finalisation
  (`if (isRecordingNow || cameraRecorder.isRecording()) return`), et aucun
  état précédent ne contamine la nouvelle prise (les callbacks réinitialisent
  `isRecordingNow`).

## 5. Liste précise des fichiers modifiés

| Fichier | Modification |
| --- | --- |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` | **Modification fonctionnelle** (diff §3) |
| `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` | **Tests** : 8 tests ciblés A–H ajoutés |

Aucun autre fichier. **`git diff 3f95d60 --stat -- <protégés>` = vide.**

## 6. Preuve que CameraX et le moteur sont restés intacts

**`git diff 3f95d60` (point de départ V18.3)** sur tous les protégés = **vide** :
- `CameraXSceneRecorder.kt` (y compris `startRecording` avec sa règle
  `if (activeRecording != null) return`, `cancelActiveRecording`, watchdog,
  validation SHA-256) — **INTACT**
- `RecordingCountdown.kt` (3-2-1 / ON FILME !) — **INTACT**
- `SessionLifecycleManager.kt`, `VitrineMediaPlayer.kt` — **INTACTS**
- `vitrine-render-engine/`, validateurs de capture, packages/gabarits
  Commerce et Restauration, `android-v17-bridge.js`, bibliothèques musicales,
  `.github/workflows/`, Gradle — **INTACTS**

Les protections V18.3 (bouton supérieur ignorant, annulation sécurisée,
vérification double de démarrage) sont **préservées** (tests G et C).

## 7. Résultats de tous les tests

### Tests V18.4 A–H ajoutés (analyse de source ciblée, pas de mocks)

| Test | Vérification | Résultat |
| --- | --- | --- |
| A `v18_4_testA_finishedWithPendingWebRequest_waitsWebConfirmation` | Prise avec `pendingHostCapture` : confirmation Web via `receiveCapture()`, navigation uniquement si `true` | **PASS** |
| B `v18_4_testB_finishedWithoutPendingWebRequest_opensReviewDirectly` | Prise sans demande Web : navigation native directe via `onConfirmed`, pas d'attente Web | **PASS** |
| C `v18_4_testC_cancelThenNewTake_finalizesNormally` | Annulation + nouvelle prise : arrêt réel CameraX, désactivation/réactivation du bouton, double vérification de démarrage | **PASS** |
| D `v18_4_testD_cancelNeverCausesDoubleNavigation` | Annulation ne navigue jamais ; chemins A/B exclusifs | **PASS** |
| E `v18_4_testE_normalTake_unchanged` | Prise normale sans annulation : identique à V18.3 | **PASS** |
| F `v18_4_testF_webRefusal_notReportedAsAccepted` | Refus Web : signalé comme refus, prise conservée, pas de navigation | **PASS** |
| G `v18_4_testG_topButtonProtections_intacts` | Protections V18.3 du bouton supérieur préservées | **PASS** |
| H `v18_4_testH_commerceRestauration_templatesIntacts` | Gabarits Commerce/Restauration, pont JS, CameraX, RecordingCountdown intacts | **PASS** |

**Simulation pré-CI** des assertions : **31/31 PASS**.
**Non-régression** des tests V17.3 / V18 / V18.3 existants : **12/12 PASS**.

### Résultat complet des tests JVM — run #612

**Run #612 — databaseId `52694776031` — SUCCESS**

| Job | Résultat |
| --- | --- |
| Verify and seal the four approved Beauty T1 FMA tracks | ✓ 24 s |
| T2/T5 packages, SHA and internal music evidence | ✓ 26 s |
| **JVM test suites** | **✓ 3m01s — 226 tests, FAILURES=0 ERRORS=0 SKIPPED=0** |
| Debug + FounderQA + release APK | ✓ 5m56s (APK signés + SHA-256 vérifiés) |
| Synthetic T3/T4 reference renders and evidence | ✓ 1m32s |
| Downloadable Release APK transfer artifact | ✓ 13 s |
| Android emulator T3 | — non déclenché (conditionnel) |

**JUNIT_TOTAL=226 FAILURES=0 ERRORS=0 SKIPPED=0** (218 → 226 : les 8 tests
V18.4 s'ajoutent aux 218 tests existants).

## 8. Identification du commit, du run et de l'APK

| Élément | Valeur |
| --- | --- |
| **Commit correctif** | **`fbf1485`** (97bd74c → fbf1485 : correction d'échappement Kotlin dans le test A) |
| Commit fonctionnel | `97bd74c` (implantation V18.4) |
| **Run GitHub Actions** | **#612 — https://github.com/j9028379-hue/vitrine-video/actions/runs/52694776031** |
| Statut | **SUCCESS** |
| **APK Release** | `ci-artifacts/VitrineVideo-release-ci-signed.apk` |
| **SHA-256 APK Release** | **`c5f3d84a0c19144401638b7d1ed301a6360345fd2e93eb26f7d66c249d534ca8`** |
| Taille APK Release | 163 560 230 bytes |
| SHA-256 APK Debug | `5773c48bdf78032f77d2fdc54653b8d8ad3a3b1855c8f57fa52d2a707d35c7bd` |
| SHA-256 APK FounderQA | `8f25a23fcc12f9cbeedb0aa2aec9385a6784079521ed9b73ffbce6fe311713e6` |
| Artifacts | apk-release-evidence (ID `18218870330`), junit-reports, test-logs, APK transfer |

## 9. Échec précédent et correction

- **Run #611** (`97bd74c`) : FAILURE — erreur de compilation Kotlin dans le
  test A (`AppIntegrationContractTest.kt:1601:95 Unresolved reference 'json'`) :
  le littéral `receiveCapture($json)` était interprété comme une interpolation
  Kotlin. Corrigé par échappement (`\$json`) dans `fbf1485`. Le code
  fonctionnel n'était pas en cause.

## 10. Limite déclarée — validation physique

**Aucun test sur téléphone réel n'a été effectué.** La validation est
**GitHub Actions uniquement** (pas de JDK/SDK local). Le parcours physique
(boutons réels, annulation réelle, nouvelle prise réelle, prévisualisation
visible) reste **NOT TESTED** ; les tests A–H sont des vérifications de
code/contrat. L'émulateur n'a pas été déclenché (job conditionnel).

## 11. Objectif final atteint

**ANNULER → RECOMMENCER → ENREGISTRER → PRÉVISUALISATION** : le cycle est
restauré par les deux chemins de finalisation, sans blocage, sans
redémarrage d'application et sans dégradation de la version V18.3 validée par
le fondateur. La correction est limitée à la rupture de navigation
identifiée ; l'ingénierie fonctionnelle (moteurs, composants, gabarits) est
préservée intégralement.
