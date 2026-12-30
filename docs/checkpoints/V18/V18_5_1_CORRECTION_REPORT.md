# V18.5.1 — RAPPORT DE CORRECTION CONSOLIDÉE : SYNCHRONISATION DES PRISES

**Mission** : correction consolidée de la synchronisation des prises, protection absolue des identifiants, réparation du chemin B et prévention des régressions.
**Dépôt** : `j9028379-hue/vitrine-video` — **branche `integration/sandbox-781b3b2`**.
**Référence fonctionnelle** : commit `fbf14857c4b0340d3b30ef3910cae4d4ea2495ce` — **run #612 SUCCESS**.
**Périmètre** : `MainActivity.kt`, `android-v17-bridge.js`, `AppIntegrationContractTest.kt`, documentation. **Aucun composant protégé modifié.**

## 1. Cause racine des erreurs #614 à #618

**Erreur de compilation Kotlin** (runs #614–#618, job « JVM test suites » en échec) :

```text
MainActivity.kt:1659:83   Unresolved reference: requestId
MainActivity.kt:1696:97   Unresolved reference: requestId
```

**Explication** : la fonction `notifyWebCaptureFinished(take: CapturedSceneTake?, outcome: String, onConfirmed: ((sceneIndex: Int) -> Unit)? = null)` **n'a pas de paramètre `requestId`**. Les journaux du chemin B utilisaient `$requestId`, identifiant indéfini dans cette portée → **compilation impossible**.

**Seconde défaut identifié (JS)** : la correction V18.5 utilisait des propriétés `hasPendingScene` / `hasValidatedScene` / `getReviewableSceneVideoId` / `getValidatedSceneVideoId` qui **n'existent pas** dans le vrai contrat de `nativeSceneState()`.

## 2. Correction Kotlin (`MainActivity.kt` — `notifyWebCaptureFinished()`)

- **Identifiant de synchronisation unique** : `val syncRequestId = "lot17-sync-" + sessionManager.creationId + "-" + java.util.UUID.randomUUID()` — déclaré **avant** tout journal qui l'utilise ; **unicité par prise**, y compris pour les reprises d'une même scène.
- **Portée propre** : tous les journaux et le payload de la branche utilisent **uniquement** `syncRequestId` ; **aucune référence** à un identifiant d'une autre portée.
- **Annulation/erreur** : journal `CAPTURE_SYNC_NATIVE_COMPLETED requestId=none` — **aucune fausse demande de capture**, **aucun** `requestId` inventé.
- **Champ transmis inchangé** : `requestId` (nom du champ conservé).

## 3. Correction JavaScript (`android-v17-bridge.js` — `receiveCapture()`)

Restructuration selon le **vrai contrat** de `nativeSceneState(scene)` :

```javascript
{ status: 'pending' | 'accepted' | 'missing' | 'unknown', videoId: string | null }
```

- **Validations de structure avant synchronisation** : vidéo, URI média, durée.
- **Chemin A** (pending présent) : `pendingMatches = !!pending && pending.requestId === input.requestId && pending.scene === scene`.
- **Chemin B** (pending === null) : `nativeSyncMatches = pending === null && input.status === 'success' && !!state.creationId && state.creationId === input.creationId && !!nativeState && nativeState.status === 'pending' && nativeState.videoId === input.videoId`.
- **Refus strict** : un pending présent mais non correspondant est refusé (le chemin B ne contourne jamais un pending existant mais incorrect).
- **Variables** : uniquement `input.creationId`, `input.videoId`, `input.requestId`, `input.scene`, `input.videoUri` — **aucune variable libre** `creationId`/`videoId`.
- **Enregistrement provisoire** : `status: 'provisional'`, `validated: false` — **aucune acceptation prématurée**.
- **Doublons** : `completedResponse()` / `rememberTerminal()` / `hostTerminalResponses` conservés ; une nouvelle prise de la même scène reçoit un nouveau `requestId`.

## 4. Vérification du véritable contrat `nativeSceneState()`

```javascript
function nativeSceneState(scene) {
  // ... états possibles :
  // validated → { status: 'accepted', videoId: acceptedId }
  // pending   → { status: 'pending',   videoId: reviewableId }
  // sinon     → { status: 'missing',   videoId: null }
  // interface incomplète → { status: 'unknown', videoId: null }
}
```

**Les propriétés `status` et `videoId` sont les seules utilisées** — aucune invention.

## 5. Stratégie d'unicité des `requestId`

- Chemin A : `requestId` de la demande Web (`lot17-…` généré JS/natif) — inchangé.
- Chemin B : `lot17-sync-<creationId>-<UUID>` — **unique par prise**, même pour la même scène refaite.
- Chaque synchronisation reçoit un identifiant distinct ; **deux prises différentes ne sont jamais une même opération**.

## 6. Fichiers modifiés

- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt`
- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js`
- `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt`
- `docs/checkpoints/COMPONENT_ID_INVARIANTS.md` (nouveau — inventaire des invariants)
- `docs/checkpoints/V18/V18_5_1_CORRECTION_REPORT.md` (ce rapport)

## 7. Comparaison des identifiants avant/après

**Aucun changement** : IDs HTML du mockup v17, actions du bridge (`camera.open`, `review.accept`, `review.retake`, navigations), fonctions exposées (`receiveCapture`, `requestCapture`, `nativeAcceptedScene`, `nativeSceneState`, `reconcileNativeCaptures`, `reconcileNativeGuideReturn`, `requestReviewHostAction`, `invalidateCapture`, `goToScenePreview`, `goToSceneGuide`, `persistCaptureState`, `restoreStoredCaptureState`), clés JSON (`requestId`, `creationId`, `scene`, `status`, `videoId`, `videoUri`, `duration`, `posterUri`), convention de scènes 1..4, identité de création (`sessionManager.creationId`), identité vidéo (SHA-256). **Voir `docs/checkpoints/COMPONENT_ID_INVARIANTS.md`.**

## 8. Composants protégés intacts

`git diff fbf1485 --stat` vide pour : `CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `SessionLifecycleManager.kt`, `VitrineMediaPlayer.kt`, `vitrine-render-engine/`, templates Commerce/Restauration/Beauté, packages officiels, bibliothèques musicales, layouts, workflows, Gradle.

## 9. Tests A à G

| Test | Vérification | Statut |
|------|--------------|--------|
| A | Chemin normal avec pending — corrélation exacte, enregistrement provisoire, callback attend `true` | **EN COURS (CI)** |
| B | Chemin B sans pending — état natif `pending` + videoId réel, acceptation, enregistrement provisoire unique, non validé, confirmation autorise la prévisualisation | **EN COURS (CI)** |
| C | Acceptation et scène suivante — `nativeAcceptedScene(1)` vrai, `requestCapture(2)` émet `camera.open` | **EN COURS (CI)** |
| D | Identité incorrecte refusée (création, vidéo, scène, URI, état missing/unknown, pending non correspondant, rejouée) | **EN COURS (CI)** |
| E | Reprises successives — requestId unique par prise, seconde prise non rejetée comme répétition | **EN COURS (CI)** |
| F | Parcours complet 4 scènes — synchronisation → validation → scène suivante → montage | **EN COURS (CI)** |
| G | Invariants — inventaire ID/contrats inchangé, UUID unique, `requestId=none` | **EN COURS (CI)** |

**Tests physiques (appareil réel / émulateur) : non réalisés** (le workflow de cette branche ne déclenche pas l'émulateur ; appareil réel NOT TESTED).

## 10. Commit / Run / Résultat

- **Commit** : (SHA après push)
- **Run** : (numéro après déclenchement)
- **Résultat GitHub Actions** : (à compléter)
- **APK** : (liens + SHA-256 si le build aboutit)

## 11. Critère final d'acceptation

- Les deux erreurs Kotlin `requestId` ont disparu.
- Aucune variable JS libre ; vraies propriétés `status`/`videoId` utilisées.
- Chemin A fonctionnellement inchangé ; chemin B synchronise la vraie prise.
- Identifiant de synchronisation unique par prise.
- Enregistrement Web provisoire avant acceptation ; validation native obligatoire.
- Scène 2 s'ouvre après validation de la scène 1 ; reprises successives fonctionnent.
- Identifiants des composants strictement identiques ; protections natives en place.
- Tests complets passent ; APK produit par le nouveau run.
