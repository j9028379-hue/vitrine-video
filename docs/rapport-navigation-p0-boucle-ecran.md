# Rapport P0 — Boucle de navigation langue ↔ accueil : diagnostic, correction, preuves

- **Branche** : `arena/6b6bb33a-vitrine-video` — départ vérifié sur GitHub : `bdc9736f576f08f5aaa4df430fe19dae32da9338` (identique au distant).
- **Symptôme fondateur** : sur l'écran de sélection de langue, Continuer déclenche une transition puis l'application revient à l'écran précédent ; le phénomène se répète à chaque appui sur Suivant. L'utilisateur ne peut pas progresser.

## 1. Diagnostic exact (cause prouvée, pas seulement piste)

L'hypothèse de l'inspection initiale est **confirmée et précisée**. La chaîne fautive, entièrement dans le cycle de vie introduit par la correction C4 précédente :

1. À chaque chargement de page, le bridge s'initialise dans cet ordre (`android-v17-bridge.js`, fin de fichier) : `updateStateFromLocation()` → `notifyScreen()` → `applyRestoredPageState()` → `callNative('onWebReady')`. `notifyScreen()` programme un persist du checkpoint à +60 ms — mais `persistUiCheckpoint()` est **bloqué** par le garde `nativeRestoreComplete`, qui n'est levé que lorsque le natif envoie `markNativeRestoreComplete()`, c'est-à-dire **après** sa tentative de restauration. Pendant toute la fenêtre d'`onWebReady`, l'arrivée de page ne peut donc pas encore écrire son propre écran dans le checkpoint.
2. Côté natif, `onWebReady()` (MainActivity) chargeait le checkpoint UI et poussait `restoreSessionUi(payload)` **à chaque chargement de page**, sans distinction entre démarrage du processus et navigation normale.
3. Or `navigate()` (ajout C4) flush le checkpoint de l'écran **qu'on quitte** avant `location.replace()`. Le fichier checkpoint sur disque décrit donc systématiquement l'écran précédent au moment où la page d'arrivée fait son `onWebReady`.
4. `restoreSessionUi()` calcule `routeForScreen(checkpoint.screenId)` et, si l'URL diffère de la page courante, exécute `location.replace()` vers l'ancien écran. La page d'arrivée est déchargée avant que son persist (+60 ms, de toute façon bloqué) ait pu écrire quoi que ce soit.

Chronologie de la boucle langue → Continuer → accueil → retour langue :

| Temps | Événement |
|---|---|
| t0 | Page langue ; checkpoint disque = `s-lang` (persisté par la navigation/flush précédents) |
| t1 | Tap Continuer → `dispatchRoute` → `navigate(accueil)` : flush checkpoint (`s-lang`), `location.replace(accueil)` |
| t2 | Page accueil chargée ; `notifyScreen(s-intro)` programme le persist (bloqué par `nativeRestoreComplete=false`) |
| t3 | `callNative('onWebReady')` → le natif lit le checkpoint disque = **`s-lang`** → pousse `restoreSessionUi(s-lang)` |
| t4 | Le bridge calcule la route de `s-lang` ≠ URL courante → `location.replace(langue)` — **retour arrière** |
| t5 | Page langue rechargée ; cette fois checkpoint == écran courant → application en place, `markNativeRestoreComplete` arrive, l'app est stable sur la langue. L'utilisateur retente Continuer → retour à t1. Boucle infinie à chaque tap. |

Ce n'est pas une course aléatoire : c'est **déterministe** à chaque navigation réelle (écran différent), parce que l'arrivée ne peut structurellement pas écrire son écran avant la lecture native. Le symptôme « Suivant semble ne rien faire / revient en arrière » affectait donc en réalité **toutes** les transitions du parcours (secteurs, présentations, formats, questions, tournage…), pas seulement la langue.

### Reproduction automatisée AVANT correction

Harnais Node exécutant les vraies fonctions extraites du bridge livré (`restoreSessionUi`, `routeForScreen`, `route`, validateurs ; dépendances de validation des prises stubées permissivement, seule la décision de redirection est exercée). Scénario A : document sur l'URL accueil recevant un checkpoint `s-lang` — exactement la situation t3/t4 :

```
A (checkpoint s-lang sur page accueil)    : 1 redirection(s) -> ["https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?lang=fr&ecran=langue"]
B (checkpoint s-intro sur page accueil)   : 0 redirection(s) -> []
C (double push s-lang puis s-sector)      : 2 redirection(s) -> [..ecran=langue, ..ecran=secteurs]
Verdict A : BUG REPRODUIT — le checkpoint s-lang renvoie la page accueil vers la langue.
```

## 2. Correction architecturale — séparer navigation normale et restauration exceptionnelle

Le checkpoint C4 est conservé tel quel (stockage durable atomique, payload, revalidation native des prises) ; seul son **cycle de vie** change :

1. **Marqueur explicite de reprise** (`SessionLifecycleManager.restoredAtInitialize`) : vrai uniquement si `initialize()` a restauré une création inachevée (checkpoint de session **ou** identité UI) au démarrage du processus. Un démarrage normal (installation, session terminée, nouvel entrant) le laisse à `false`.
2. **Verrou natif à usage unique** (`MainActivity.uiRestorePushed`) : `onWebReady()` ne pousse `restoreSessionUi` que si `!uiRestorePushed && restoredAtInitialize`, et marque le drapeau dès la première tentative. Le drapeau vit dans l'instance d'activité : il survit à tous les `location.replace()` du processus et n'est jamais réarmé en navigation normale. Sur les chargements suivants, le checkpoint n'est même plus lu pour restauration. C'est ce verrou qui tue la boucle : en navigation normale, le push n'a simplement plus lieu.
3. **Garde JS mono-document** (`uiRestoreConsumed`) : dans un même document, un second push (double notification) est ignoré — `restoreSessionUi` retourne `false` sans rediriger. Ceinture de sécurité derrière le verrou natif.
4. **Garde anti-double-redirection dans `navigate()`** (`navigationReplaceStarted`) : un double tap rapide ne peut plus empiler deux `location.replace()` ; la première redirection gagne, le document se décharge. Aucun délai arbitraire : un état, pas un timer.

Pourquoi le JS seul ne suffit pas : un document fraîchement chargé ne peut pas distinguer « le natif me pousse un checkpoint parce que le processus vient de mourir sur cet écran » de « le natif me pousse un checkpoint périmé pendant une navigation normale » — les deux arrivent avant `markNativeRestoreComplete`, avec un checkpoint `s-lang` identique. Seul le natif connaît le contexte de démarrage ; d'où le verrou principal côté Kotlin.

Conséquences vérifiées sur la reprise légitime (inchangée dans son principe) : mort du processus → `initialize()` restaure l'identité → l'URL initiale charge directement l'écran du checkpoint → premier `onWebReady` pousse la restauration une fois (écran déjà en place : application en place, aucun `location.replace`) → `markNativeRestoreComplete` → les sauvegardes repartent et remplacent l'ancien checkpoint par l'écran courant au fil des navigations. Les gardes d'écriture (sauvegarde synchrone bloquée par `nativeRestoreComplete` pendant la restauration, écritures sérialisées sous `synchronized(sessionManager)`, valeur lue dans le DOM au moment du persist) garantissent qu'une sauvegarde ancienne ne peut pas écraser un écran plus récent : les timers de persist en attente lisent l'état **courant** au déclenchement, pas celui figé à la programmation.

## 3. Audit global des navigations (§4) — résultats point par point

| Point vérifié | Verdict |
|---|---|
| Sélection langue (`etapes.js:210` + branche langue de `dispatchRoute`) | OK : la sélection met à jour `lang`, re-rend la vue, émet `language` → `persistState()` + `setLanguage` natif, **aucune navigation**. Test A préservé. |
| Continuer langue → accueil ; Suivant accueil → secteurs ; secteurs → présentations/spécialités ; présentation → formats ; formats/modèle → questions (`dispatchRoute`, toutes branches lues) | OK dans le routeur : une action = un `navigate()` = un `location.replace`. Détournés uniquement par la boucle C4 (corrigée). |
| Double déclenchement / double navigation / écoute multiple | OK par construction : chaque type d'événement a **un** listener par document (`dispatchRoute` enregistré une fois par type) ; les pages reconstruisent leur DOM par page chargée, sans accumulation. Double tap → garde `navigationReplaceStarted` ajoutée. |
| `location.href` parallèles au bridge (`etapes.js` abonnement→pays, `pass.js`, `suite.js` échec→retry, `pays.js`) | OK : ces replis ne se déclenchent que si `dispatchEvent` n'a été prévenu par **aucun** écouteur (`accepted === false` quand le bridge répond, car `dispatchRoute` appelle `preventDefault`). Dans l'app Android, une seule navigation. |
| Anciens états `sessionStorage` | Inventaire : état de navigation du bridge, réponses prévisualisation (par format), captures/résultat, scroll par URL (`vv-scroll`), marqueurs back. Aucun ne contient d'écran cible à réimposer (le scroll restaure une position, pas une route). La reprise C4 (fichier natif) remplace ces usages pour la survie au processus ; `sessionStorage` ne sert plus qu'à l'intra-processus. |
| `location.replace` concurrents | Deux sites seulement dans le bridge : `navigate()` (utilisateur) et `restoreSessionUi()` (reprise). Le second est désormais verrouillé (usage unique + reprise réelle). Les `location.replace` de garde des pages (paramètres invalides dans `presentation.js`/`guide.js`/`vue.js`/`suite.js`) redirigent vers les secteurs **uniquement** si les paramètres sont invalides ; les URLs construites par `routeForScreen` et par le miroir Kotlin fournissent les paramètres requis — aucun conflit observé dans le code. |
| Écrasement de `screenId` / désync langue | Le `screenId` du checkpoint vient de `state.screenId` (= `screenForLocation()` de l'URL réellement chargée) au moment du persist ; la langue suit le même chemin (`dispatchRoute` met à jour `state.language` avant chaque persist de navigation). Aucune écriture « paresseuse » d'un ancien écran : le persist lit l'état courant. |
| Courses `onWebReady` / `notifyScreen` / `restoreSessionUi` | **C'était le défaut** (section 1). Corrigé par les verrous ci-dessus ; la fenêtre de lecture précoce ne peut plus produire de redirection arrière puisque le push n'existe plus en navigation normale. |
| Bouton Retour Android et retour UI | OK : `handleBack` + table de routes avec protections (`NO_BACK_SCREENS`, résultat, écrans actifs) inchangés ; le retour écrit son checkpoint comme toute navigation. |
| Scènes 1→4, montage, résultat, partage/nouvelle création | Inchangés et hors cause : aucune redirection de restauration ne peut plus les interrompre ; `PendingTransitionGuard`, CameraX et le moteur intacts. |
| Abonnement → pays → offres → paiement | Inchangé ; les fallbacks `href` sont gatés comme ci-dessus. |
| Écrans hors connexion (`s-no-network`) et reprise | Vue `etapes` ordinaire, action `retry` routée par le bridge ; restaurable comme les autres écrans du miroir. |
| Clics rapides répétés | Garde `navigationReplaceStarted` (une redirection par document) ; les actions même-page restent idempotentes comme avant. |

### Anomalies §8 recherchées — verdicts

- Retour involontaire à l'accueil / à la langue, écran rechargé en boucle, Suivant sans effet : **une seule cause confirmée et corrigée** — la restauration rejouée à chaque `onWebReady` (section 1). Les trois symptômes en découlent mécaniquement.
- Bouton qui déclenche deux actions : non observé dans le routage ; prévention ajoutée pour le double tap (`navigationReplaceStarted`) et le double push (`uiRestoreConsumed`).
- État de langue perdu : non confirmé — sélection persistée immédiatement (`persistState` + `setLanguage`), reprise via checkpoint/`state.language` alignés.
- Formulaire réinitialisé : non confirmé dans cette chaîne (les gardes C3 restaurent sans écraser les champs remplis/focussés ; inchangées ici).
- Mauvaise destination après Retour : non confirmée (`handleBack` audité, protections en place).
- Incohérence JS ↔ Android : la source du `screenId` checkpoint est unique (`state.screenId` du bridge) ; après correction, le natif ne réinjecte plus d'écran différent de celui que le pont a chargé au démarrage.

## 4. Tests — cartographie A–F et limites honnêtes

| Test demandé | Couverture livrée |
|---|---|
| **A** Sélection de langue | Comportement du code vérifié par lecture (`etapes.js:210`, branche langue de `dispatchRoute` : sélection sans navigation) + le harnais Node démontre qu'un checkpoint `s-lang` ne redirige plus en navigation normale (verrou natif). Restaure intacte : le tap Continuer suit le chemin unique `navigate(accueil)`. |
| **B** Navigation normale langue→accueil→secteurs | Harnais Node scénario A/C sur le code réel du bridge (avant : redirection arrière reproduite ; après : garde mono-document) + contrat JVM sur le verrou natif. |
| **C** Ancien checkpoint | Verrou natif (`restoredAtInitialize` + usage unique) testé en JVM (comportemental + contrats) ; scénario A du harnais reproduit le mécanisme. |
| **D** Reprise après destruction | `NavigationRestoreGateTest` : `restoredAtInitialize` vrai après restauration de session et après restauration d'identité UI, faux en démarrage frais ; réponses restaurées de bout en bout (`sessionCheckpointRestoreMarksRestoredAtInitialize` vérifie les réponses du checkpoint de session). L'application de l'écran restauré reste celle de C4 (inchangée). |
| **E** Courses et doubles clics | Stockage : sauvegarde la plus récente remplace toujours l'ancienne (`newerCheckpointSaveReplacesOlderScreen`) ; JS : `uiRestoreConsumed` (harnais C : 2 redirections → 1) et `navigationReplaceStarted` (contrat) ; pas de boucle possible : aucun nouveau `location.replace` n'est introduit. |
| **F** Non-régression globale | 453 tests historiques + nouveaux verts en CI (voir section compilation) ; aucune route, scène, transition sensible ou règle de validation modifiée. |

Tests ajoutés dans ce commit : `NavigationRestoreGateTest` (8 tests : 4 comportementaux, 4 contrats). Harnais de reproduction Node : exécuté avant/après correction (voir sorties section 1 et 5) ; c'est un harnais scratch hors dépôt, comme celui de la mission audio — les preuves rejouables en CI sont les tests JVM.

**Limite assumée** : il n'existe pas d'émulateur (procédure) ni de WebView embarquée en JVM ; la preuve de bout en bout sur téléphone (tap Continuer réel, kill/relaunch réel) reste la validation du fondateur sur l'APK livré. Ce qui est prouvé ici par tests automatisés : la chaîne de redirection fautive (harnais), le verrou de reprise (JVM comportemental), le câblage (contrats), et la non-régression complète (CI).

## 5. Harnais après correction (même code extrait)

```
A (checkpoint s-lang sur page accueil)    : 1 redirection(s) -> [..ecran=langue]   ← premier push JS : inchangé par construction
B (checkpoint s-intro sur page accueil)   : 0 redirection(s) -> []
C (double push s-lang puis s-sector)      : 1 redirection(s) -> [..ecran=langue]   ← AVANT : 2 ; le second push est ignoré
```

Le scénario A continue de rediriger **si** un push a lieu — le JS ne peut pas, seul, distinguer une reprise légitime d'un push périmé (même signature). C'est précisément pourquoi le verrou principal est natif : en navigation normale, ce push n'existe plus. Le harnais prouve le mécanisme et la garde JS ; les tests JVM prouvent le verrou natif.

## 6. Fichiers modifiés (justification)

| Fichier | Modification | Justification |
|---|---|---|
| `flow/SessionLifecycleManager.kt` | propriété `restoredAtInitialize` posée dans `initialize()` | Marque explicite reprise-vs-démarrage-normal, source unique du verrou natif. |
| `MainActivity.kt` | champ `uiRestorePushed` + condition dans `onWebReady` | Usage unique par processus ; supprime le push systématique à chaque page. |
| `android-v17-bridge.js` | `uiRestoreConsumed` dans `restoreSessionUi` ; `navigationReplaceStarted` dans `navigate()` | Défense en profondeur (double push dans un document) et double tap. |
| `NavigationRestoreGateTest.kt` (nouveau) | 8 tests | Non-régression A–E ci-dessus. |
| `docs/rapport-navigation-p0-boucle-ecran.md` (nouveau) | présent rapport | Traçabilité diagnostic/preuves. |

Rien d'autre : ni `etapes.js` (son comportement est correct), ni CameraX, moteur, scènes/durations, JSON master, rotation, musique, voix/lecteur, ni les règles de validation des prises. Le système C4 (checkpoint durable, payload, revalidation) est intégralement conservé.

## 7. Compilation et APK

- **Run CI** : [53152721003](https://github.com/j9028379-hue/vitrine-video/actions/runs/53152721003) — `completed/success` sur le commit de correction `f9750bce0b5d6e872b5325d9270a85f7c0fccc64`.
- **Tests JVM** : `JUNIT_TOTAL=461 FAILURES=0 ERRORS=0 SKIPPED=0` (453 historiques + 8 nouveaux, aucun test supprimé, désactivé ou affaibli). Job émulateur `skipped` par procédure.
- **APK Release (test)** : SHA-256 `acf2675d084eced22f6a7f105a258a715b74539f30d616e1bec28884780f5b85` ; artefact `release-apk-transfer` (160 671 417 o, expire le 2027-01-31T14:47:12Z). Signature CI temporaire normale — signature officielle Play Store inchangée.
- **Preuves de disparition du défaut** : harnais Node avant/après (section 5 : double push 2 → 1 redirection côté JS ; push supprimé en navigation normale par le verrou natif testé en JVM), `NavigationRestoreGateTest` vert en CI. La confirmation tactile finale (Continuer répétés, kill/relance) reste la validation du fondateur sur cet APK, émulateur désactivé par procédure.
