# V18.5 — RAPPORT DE CORRECTION : SYNCHRONISATION DE L'ÉTAT DE PRISE (CHEMIN B)

**Mission** : MISSION CORRECTIVE V18.5 — réparation du passage **scène 1 → scène 2 après annulation et nouvelle prise**.
**Dépôt** : `j9028379-hue/vitrine-video` — **branche `integration/sandbox-781b3b2`**.
**Référence fonctionnelle** : commit `fbf14857c4b0340d3b30ef3910cae4d4ea2495ce` — **run #612 SUCCESS** (V18.4, JVM 226/226).
**Périmètre** : **uniquement** la continuité et la synchronisation de l'état de prise entre Android natif et le parcours JS. **Pas** de refonte du système de caméra, **pas** de modification du moteur vidéo.

## 1. Symptôme

Guide scène 1 → caméra → prise → **annulation/reprise** → **nouvelle prise** → prévisualisation OK → validation scène 1 OK → guide scène 2 → « Commencer à filmer » **ne déclenche rien** : CameraX ne s'ouvre pas.

## 2. Cause racine

Le **chemin B** de `MainActivity.notifyWebCaptureFinished()` (branche `if (pending == null)`, V18.4) exécutait `onConfirmed(take.sceneIndex)` — ouverture directe de la prévisualisation native **sans transmettre la prise au JavaScript**.

Conséquences en cascade :

1. `window.vitrineParcours.receiveCapture(...)` n'est **jamais appelé** pour la prise réellement finalisée.
2. Côté Web, `provisionalCaptureRecords[1]` / `captureRecords[1]` restent **vides**.
3. `nativeAcceptedScene(1)` retourne **false** (aucun enregistrement Web + état natif non synchronisé).
4. `requestCapture(2)` refuse avec « Accepte d'abord la scène précédente ».
5. **`camera.open` n'est pas émis** pour la scène 2 → caméra ne s'ouvre pas.

**C'est une lacune de synchronisation de l'état de prise**, pas un défaut de caméra, ni de moteur vidéo, ni de validation.

## 3. Chaîne avant / après

### Avant (V18.4 — défectueux)

```
finalisation CameraX (pendingHostCapture == null)
  → notifyWebCaptureFinished → onConfirmed(scene)
  → openSceneReview()  (prévisualisation native)
  → (JS) aucun receiveCapture → registres Web vides
  → validation native scène 1
  → (JS) nativeAcceptedScene(1) = false
  → (JS) requestCapture(2) → refus « Accepte d'abord la scène précédente »
  → camera.open NON émis → scène 2 bloquée
```

### Après (V18.5 — corrigé)

```
finalisation CameraX (pendingHostCapture == null)
  → notifyWebCaptureFinished (chemin B)
  → CAPTURE_PENDING (pending=null)
  → transmission receiveCapture(requestId lot17-sync, creationId, scene, videoId SHA-256, videoUri authentique, duration)
  → (JS) vérification identité native stricte → provisionalCaptureRecords[scene] (provisional, validated=false)
  → CAPTURE_RECEIVED / CAPTURE_SYNCHRONIZED
  → confirmation acceptée → onConfirmed(scene) → openSceneReview() (navigation unique)
  → validation native scène 1
  → (JS) nativeAcceptedScene(1) = true
  → (JS) requestCapture(2) → camera.open émis → caméra scène 2 s'ouvre
```

## 4. Corrections (fonctions / lignes)

### `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` — `notifyWebCaptureFinished()` (~1641)

- **Chemin B** (`if (pending == null)`) : **transmet la vraie prise au JS via le protocole existant `receiveCapture`** :
  - `requestId` de synchronisation `lot17-sync-<creationId>-<scene>` ;
  - `creationId` de la session native (`sessionManager.creationId`) ;
  - `scene` native ;
  - `videoId` = SHA-256 **réel** de la prise (`take.sha256`) ;
  - `videoUri` = **URI média authentique** (`mediaUriForTake`) ;
  - `duration` réelle.
- **Navigation** : `onConfirmed(take.sceneIndex)` **unique**, uniquement après confirmation acceptée (`accepted == true`) ; refus Web → `showCaptureDeliveryError` (erreur récupérable, pas de navigation).
- **Annulation/erreur** : pas de transmission, navigation native historique conservée (`CAPTURE_SYNC_NATIVE_COMPLETED`).
- **Traces §7** : `CAPTURE_PENDING`, `CAPTURE_RECEIVED`, `CAPTURE_SYNCHRONIZED`, `CAPTURE_REJECTED` (raisons techniques), `CAPTURE_SYNC_NATIVE_COMPLETED`.

### `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` — `receiveCapture()` (~692)

- Accepte une **prise confirmée nativement** (synchronisation) **sans** demande Web en attente, avec **vérification stricte** :
  - état natif de la scène (`nativeSceneState`) : `hasPendingScene`/`hasValidatedScene` + identifiant vidéo natif ;
  - identité de création native (`state.creationId === creationId`) ;
  - correspondance de l'identifiant vidéo (`nativeVideo === '' || nativeVideo === videoId`).
- **Aucune prise inventée, aucune acceptation prématurée** : l'enregistrement reste `provisional` (`validated: false`) jusqu'à la validation native.
- **Réponse non corrélée** : refus + `completedResponse` (réponse terminale) + trace `CAPTURE_REJECTED`.
- Trace `CAPTURE_SYNCHRONIZED` après enregistrement.
- **Aucun second protocole, aucun second dispatcher** : réutilisation stricte de `receiveCapture`, `persistCaptureState`, `rememberTerminal`.

## 5. Fichiers modifiés

- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` (chemin B de `notifyWebCaptureFinished`).
- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` (`receiveCapture`).
- `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` (tests V18.5 A-F).
- `docs/checkpoints/V18/V18_5_CORRECTION_REPORT.md` (ce rapport).

## 6. Protégés intacts (vérification §8)

`git diff fbf1485 --stat` sur **vide** pour : `CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `SessionLifecycleManager.kt`, `VitrineMediaPlayer.kt`, `vitrine-render-engine/`, workflows, Gradle. **Aucun fichier hors périmètre modifié.**

## 7. Tests V18.5 (A-F)

| Test | Vérification | Statut |
|------|--------------|--------|
| A | Parcours normal (scène 1→2) : chemin A intact, transmission + confirmation Web | **EN COURS (CI)** |
| B (prioritaire) | Annulation → nouvelle prise → prévisualisation → validation → guide scène 2 → `camera.open` émis (transmission avant navigation, identité réelle, provisionnel ≠ accepté, protection `nativeAcceptedScene` conservée) | **EN COURS (CI)** |
| C | Identité/synchronisation strictes (creationId identique, scène identique, videoId identique, autre création refusée, réponse ancienne refusée) | **EN COURS (CI)** |
| D | REFAIRE invalide **seule** la scène en cours | **EN COURS (CI)** |
| E | 4 scènes complètes (scènes 1..4 synchronisées) | **EN COURS (CI)** |
| F | Non-régression (ouverture initiale, prévisualisation, validation, annulation, REFAIRE, retour guide, navigation, conservation prises, protection validation prématurée, montage, protégés) | **EN COURS (CI)** |

## 8. Validation

- **Compilation / tests** : **GitHub Actions uniquement** (pas de JDK/SDK local).
- **APK** : produits par le workflow existant.
- **Run** : voir §9.

## 9. Run / APK / SHA

- **Run** : (à compléter après validation CI).
- **APK** : (liens workflow).
- **Commit** : (SHA après commit/push).

## 10. Condition finale

Scène 1 → prise annulée → nouvelle prise → prévisualisation → validation → guide scène 2 → « Commencer à filmer » → **ouverture réelle CameraX** + parcours normal intact. **Non déclarée atteinte avant validation réelle du parcours complet.**
