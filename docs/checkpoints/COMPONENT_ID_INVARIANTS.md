# INVENTARRE DES IDENTIFICATEURS ET CONTRATS — INVARIANTS DE VITRINE VIDÉO

**Mission** : V18.5.1 — protection absolue des identifiants, réparation du chemin B et prévention des régressions.
**Référence initiale** : commit V18.4 `fbf14857c4b0340d3b30ef3910cae4d4ea2495ce` (run #612 SUCCESS).
**Branche** : `integration/sandbox-781b3b2`.

Ce document inventorie les identifiants et les contrats qui sont **gelés**. Toute modification doit être refusée sans autorisation explicite du fondateur.

## 1. RÈGLES ABSOLUES

- Ne jamais renommer un ID existant.
- Ne jamais supprimer un ID utilisé par un autre composant.
- Ne jamais remplacer un ID par un nouvel identifiant.
- Ne jamais réattribuer un ID existant à une autre fonctionnalité.
- Ne jamais modifier un nom de fonction exposé par le bridge.
- Ne jamais modifier un nom d'action existant.
- Ne jamais modifier un nom d'événement existant.
- Ne jamais modifier les noms des callbacks existants.
- Ne jamais modifier les clés des payloads JSON existants.
- Ne jamais modifier les correspondances entre WebView et Android natif.
- Ne jamais modifier la convention d'indexation des scènes (1..4).
- Ne jamais modifier les contrats d'identité des créations, prises et vidéos.

## 2. IDENTIFIANTS HTML (mockup v17 — `vitrine-video-app/src/main/assets/mockup/v17/`)

Inventaire des IDs HTML présents dans les pages du parcours v17 (extrait représentatif ; tous sont invariants) :

- `action-status`, `audio`, `audio-error`, `audio-icon`, `back`, `badge`, `balance-title`, `balance-value`, `banner`, `cards`, `category-icon`, `category-name`, `choose-express`, `choose-pro`, `close-full`, `close-full-label`, `content`, `credit-note`, `duration`, `elapsed`, `express-info`, `film-copy`, `film-eyebrow`, `film-footer-note`, `film-intro-back`, `film-intro-start`, `film-screen`, `film-start-label`, `film-title-first`, `film-title-strong`, `flag-icons-*` (`bf`, `bj`, `ci`, `cm`, `gh`, `ke`), `bj-a`, `blue`, `cm-a`, `cm-b`, …

**Aucun ID HTML n'est renommé, supprimé, déplacé ou réattribué par la mission V18.5.1.**

## 3. ACTIONS DU BRIDGE (invariants)

Actions envoyées par le parcours JS au natif (`handleHostRequest`) :

- `camera.open`
- `review.accept`
- `review.retake`
- `back`, `choose`, `continue`, `decline`, `editing`, `language`, `next` (actions de navigation historiques)

**Aucune action n'est renommée.**

## 4. FONCTIONS EXPOSÉES PAR LE BRIDGE (invariants)

Fonctions exposées via `window.vitrineParcours` et appelées par le natif :

- `receiveCapture` — réception d'une prise finalisée (protocole unique de synchronisation)
- `requestCapture` — demande d'ouverture de la caméra d'une scène
- `nativeAcceptedScene` — reconnaissance de la scène précédente acceptée
- `nativeSceneState` — état natif réel d'une scène : `{ status: 'pending'|'accepted'|'missing'|'unknown', videoId }`
- `reconcileNativeCaptures` — réconciliation des prises natives
- `reconcileNativeGuideReturn` — réconciliation au retour du guide
- `requestReviewHostAction` — action de revue (accept/retake)
- `invalidateCapture` — invalidation ciblée d'une scène (REFAIRE)
- `goToScenePreview`, `goToSceneGuide` — navigation
- `persistCaptureState`, `restoreStoredCaptureState` — persistance de l'état

**Aucun nom de fonction exposé n'est modifié.**

## 5. CLÉS DE PAYLOADS JSON (invariants)

Clés du payload `receiveCapture` et du registre des prises :

- `requestId` — identifiant de requête (format `lot17-…`)
- `creationId` — identité de création (UUID)
- `scene` — numéro de scène 1..4
- `status` — `success` | `error` | `cancelled`
- `videoId` — identifiant vidéo SHA-256
- `videoUri` — URI média absolue
- `duration` — durée en secondes
- `posterUri` — URI d'affiche (optionnel)

**Aucune clé n'est renommée.** La mission V18.5.1 génère des `requestId` uniques (UUID) **sans** changer le nom du champ ni le contrat.

## 6. IDENTIFIANTS DE CRÉATION, DE SCÈNE, DE REQUÊTE ET DE VIDÉO

- **Création** : `sessionManager.creationId` (UUID) — identité de la création en cours ; invariante.
- **Scène** : indexation **1..4** (1 basé) ; convention invariante côté JS et natif.
- **Requête** : `pendingHostCapture = PendingHostCapture(requestId, scene)` ; `requestId` côté JS `nextRequestId(kind)` (format `lot17-<kind>-…`) ; le chemin B génère `lot17-sync-<creationId>-<UUID>` (unicité par prise).
- **Vidéo** : `videoId` = SHA-256 de la prise (`take.sha256`) ; invariant.
- **URI média** : `mediaUriForTake(scene, take)` — URI authentique ; invariante.

## 7. CONTRATS DES COMPOSANTS PROTÉGÉS (inchangés)

- `CameraXSceneRecorder.kt` — enregistrement CameraX historique (protégé)
- `RecordingCountdown.kt` — compte à rebours 3-2-1 (protégé)
- `SessionLifecycleManager.kt` — autorité de validation (`acceptScene`, `retakeScene`, `verifyTakeIntegrity`, `hasValidatedScene`, `getValidatedSceneVideoId`, `hasPendingScene`, `getReviewableSceneVideoId`) (protégé)
- `VitrineMediaPlayer.kt` — lecteur média (protégé)
- `vitrine-render-engine/` — moteur vidéo (protégé)
- Templates Commerce / Restauration / Beauté, packages officiels, bibliothèques musicales (protégés)
- Workflows GitHub Actions, Gradle (protégés)

## 8. VÉRIFICATION V18.5.1

- Diff vs référence `fbf1485` : seuls `MainActivity.kt`, `android-v17-bridge.js`, `AppIntegrationContractTest.kt` et les documents sont modifiés.
- Tous les IDs, actions, fonctions, clés et contrats ci-dessus sont **identiques** avant/après.
- Le test G V18.5.1 vérifie cet inventaire dans le lot de tests.
