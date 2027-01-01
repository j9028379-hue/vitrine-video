# Rapport d'audit P0 — Beauté (C1), Navigation (C2), Saisie instantanée (C3), Persistance durable (C4)

- **Branche** : `arena/6b6bb33a-vitrine-video`
- **HEAD de départ** : `6b91d0b5efa9c28a98cdd94dcb01b3be8f8e21f8` (vérifié identique au distant par `ls-remote` ; `main` distant intact `145e85f…`)
- **Méthode** : lecture du code réel (JS des écrans, bridge `android-v17-bridge.js`, `MainActivity.kt`, `SessionLifecycleManager.kt`, contrats Beauté), greps ciblés. Aucun appareil ni JVM/SDK dans le sandbox : les mesures « avant/après » sont **statiques et/ou micro-benchmarks Node sur le JS livré** ; le p95 sur entrée de gamme reste à confirmer sur téléphone réel par le fondateur (émulateur CI désactivé par procédure).
- **Hors périmètre respecté** : moteur de rendu, CameraX, les 4 scènes et leurs durations, JSON master/packages, fichiers audio/vidéo, voix et lecteur validés (mission audio précédente), transitions sensibles `PendingTransitionGuard`.

## Synthèse des causes prouvées

| # | Constat prouvé | Preuve |
|---|---|---|
| C1 | b2/b4 affichent une question de prestation/offre alors que les cartes promettent un salon / une visite | `questions-v10.js` b2:460, b4:507 (`q-produit`) vs cartes `parcours.js:12` |
| C2 | Le contenu devient lisible jusqu'à ~0,70 s après l'ouverture d'un écran | `.content>*{animation:rise .45s}` + délais en escalier `.05s→.25s` (`etapes.css:47-52`) : le dernier élément finit à 0,25+0,45 = 0,70 s, en partant d'`opacity:0` |
| C2 | Chaque navigation recharge un document complet + injecte le bridge en asynchrone | `navigate()` → `location.replace()` (bridge ~1305) ; `touch.js` injecte `android-v17-bridge.js?v=10` via `createElement('script')` |
| C2 | Aucun délai de tap parasite | `tap-guide.js` : `pointerdown`/`touchstart` immédiats, aucun `setTimeout` sur le clic ; `touch.js` : seuls des verrous d'ajustement post-chargement |
| C3 | À chaque caractère : réévaluation DOM complète + écritures `hidden` répétées | listener `input` du bridge (~2838) → `evaluateNativeFormVisibility()` (~1377) écrit `hidden`/`aria-hidden`/`dataset`/`required`/`disabled` sur chaque champ, même si la visibilité ne change pas ; ces écritures déclenchent en cascade le `MutationObserver` de `touch.js` (mesure de layout à +30 ms) |
| C3 | La restauration peut écraser un champ en cours de frappe | boucle `restoredUi.inputs` de `applyAnswerMap` (~2048) : `input.value = String(value)` **inconditionnel** (contrairement à `put()` qui garde les champs non vides) |
| C3 | Sauvegarde synchrone par touche côté page questions | `suite.js` : `sessionStorage.setItem(JSON.stringify(tous les champs))` à chaque `input` |
| C3 | `devise.js` est sain pendant la frappe | le setter `value` redéfini n'est pas invoqué par la saisie native (slot interne) ; `absorb` seulement sur `change` ; sélection de devise = chemin utilisateur explicite |
| C4 | Tout l'état qui survit à la navigation vit en `sessionStorage` | `writeJson`/`readJson` du bridge = `sessionStorage` (lignes 902-914) → perdu à la mort du processus |
| C4 | Le checkpoint UI JS→natif part dans le vide | `persistUiCheckpoint()` appelle `callNative('saveUiCheckpoint', …)` ; **aucune méthode `saveUiCheckpoint` n'existe côté Kotlin** (grep vide) |
| C4 | La restauration d'écran JS est un code mort | `restoreSessionUi()` (bridge ~2192) n'est **jamais poussée** par le natif (grep Kotlin vide) ; seul `markNativeRestoreComplete()` est appelé (`MainActivity.kt:2957`, dans `onWebReady`) |
| C4 | Le checkpoint de session natif existe mais n'est ni atomique ni UI | `SessionLifecycleManager.persistActiveCheckpoint()` écrit `active_session.json` en `writeText` direct ; aucun écran/scroll/champ UI dedans |
| C4 | Le résultat final n'a aucun registre durable | `registeredFinalVideos` est une `linkedMap` en mémoire (`MainActivity.kt:237`), vidée à chaque nouvelle session |

## C1 — Beauté : correspondance réelle et source d'affichage

Cartes (`parcours.js:12`) : **b1 = « Ton travail »**, **b2 = « Présente ton salon »**, **b4 = « Visite guidée du salon »** (inchangées).

Le texte affiché dans l'écran questions vient **uniquement** de `window.vitrineQuestionsV10[format]`, rendu par `suite.js` (label = `fr`/`en`, placeholder = `pfr`/`pen`). Le contrat natif (`getTemplateFormJson()`, `TemplateFormSpec`) ne pilote que la **visibilité** des champs (`evaluateNativeFormVisibility`) — jamais le texte des questions (aucune écriture `.prompt` dans le bridge ni `suite.js`). Les champs `hint`/`hen` ne sont consommés par aucun rendu actuel ; ils seront alignés par cohérence.

| Format | Clé | Actuel | Requis |
|---|---|---|---|
| b2 | `q-produit` | « Quelle prestation ou quel service veux-tu présenter ? » / « Tresses africaines et pose de perruque » | **« Qu'est-ce qui rend ton salon unique ? » / « Salon propre, accueil chaleureux et travail soigné »** |
| b4 | `q-produit` | « Quelle offre ou quel service de prestation veux-tu promouvoir ? » / « Formule coupe + tresses » | **« Que veux-tu faire découvrir pendant la visite ? » / « Salon propre, espace climatisé et coins coiffure »** |
| b1 | `q-produit` | « Quelle prestation veux-tu présenter dans ta vidéo ? » | inchangé (correct) |

Traductions EN à appliquer : b2 « What makes your salon unique? » / « Clean salon, warm welcome and careful work » ; b4 « What do you want to show off during the tour? » / « Clean salon, air-conditioned space and styling stations ». La clé métier `q-produit`, les autres champs, l'ordre des questions, les scènes/durations et le JSON master ne bougent pas. `?v=11` → `?v=12` dans `suite/index.html` pour que le nouveau texte soit effectivement servi.

## C2 — Navigation : chaîne toucher → premier affichage utile

1. **Toucher → handler** : immédiat (`tap-guide.js` ne retient aucun clic ; `touch.js` idem). Innocentés.
2. **Handler** : `navigate()` = `persistState()` (sérialisation synchrone petite) + sauvegarde scroll + `location.replace(url)` — nouveau document à chaque écran (architecture existante, hors refonte). Aucun `setTimeout` de navigation parasite (le seul différé est 0 ms pour la surface de chargement).
3. **Chargement du document** : HTML/CSS/JS lus depuis les assets APK (rapide) ; le bridge (~2 900 lignes) est injecté en asynchrone par `touch.js` (+ injecteur natif `onPageFinished` en repli). Aucun préchargement de document n'existe ; le cache WebView ne sert pas les réponses interceptées.
4. **Premier contenu utile** : c'est le maillon lent prouvé — `rise .45s` avec escalier de délais jusqu'à `.25s` partant d'`opacity:0` : le contenu est visuellement absent puis monte pendant ~0,70 s. C'est l'essentiel du « ~300 ms » perçu (le tap répond, mais l'écran semble arriver en retard).
5. Timers inventoriés sans rapport avec la navigation ordinaire : métadonnées formulaire (retry 400 ms, hors paint), badge test/résumé ressources (0 ms), attente support (15 s, hors parcours), retry livraison résultat (120 ms × 30, écrans résultat uniquement). `PendingTransitionGuard` (couverture des transitions guide/capture validées, flash #689/écran noir #690) : **inchangé**.

Correction retenue (additive, réversible) : raccourcir `rise` (0,45 s → 0,22 s, escalier .05→.025 s) en gardant keyframes et identité visuelle ; sauter les écritures DOM redondantes de `evaluateNativeFormVisibility` (signature de visibilité inchangée) ; **pas** de préchargement de documents/vidéos (risque RAM/double navigation sans bénéfice prouvé ici ; documenté).

## C3 — Saisie : ce qui casse ou ralentit la frappe

- `suite.js` reconstruit **une seule fois** le formulaire au chargement (pas de rebuild par caractère) et restaure les valeurs une fois. Sain sur ce point.
- Coupable n°1 : `evaluateNativeFormVisibility()` à chaque touche — calcul complet + écritures DOM systématiques, y compris `hidden` (déclenche le `MutationObserver` fit-lock de `touch.js` → mesure `scrollHeight` à +30 ms en pleine frappe). Correction : signature de visibilité ; écritures DOM seulement si elle change (l'audit retourné reste identique).
- Coupable n°2 : boucle `restoredUi.inputs` de `applyAnswerMap` qui écrase `input.value` sans condition — peut interrompre la composition IME (accents) et déplacer le curseur si elle tourne pendant la frappe. Correction : ne remplir que les champs vides et non focussés (même garde que `put()`, étendue au champ focus).
- Coupable n°3 (mineur) : écriture `sessionStorage` JSON complète à chaque touche dans `suite.js`. Correction : sauvegarde différée 100 ms + flush `pagehide` ; l'affichage ne dépend jamais de la sauvegarde (le DOM est la source pendant la frappe ; le submit lit le DOM).
- `devise.js` : analysé, aucun changement (setter contourné par la frappe native ; `absorb` au `change` seulement). Le champ prix reste restauré via le getter composé existant.

## C4 — Persistance : état des lieux et plan

**Durable aujourd'hui (natif)** : `checkpoints/active_session.json` — creationId, templateId, statut, réponses, prises validées (chemin, sha256, métadonnées) ; restauré par `SessionLifecycleManager.initialize()` avec vérification d'appartenance au répertoire de session et d'intégrité fichier. Écriture **non atomique** (`writeText` direct) : une mort en pleine écriture corrompt le checkpoint (le parse échoue → session perdue silencieusement).

**Volatile aujourd'hui** : tout le reste — écran exact + paramètres, langue/secteur/spécialité/format côté UI, champs en cours de frappe (`sessionStorage`), scroll (`sessionStorage`, script inline `vv-scroll-restore`), état de génération (`sessionStorage` + reprise sur `markNativeRestoreComplete`), résultat final (registre mémoire natif + `sessionStorage` JS).

**Code mort prouvé** : le protocole de restauration complet existe en JS (`restoreSessionUi`, `routeForScreen`, `RESTORABLE_SCREENS`, validation stricte des prises contre l'autorité native) mais le natif ne pousse jamais le payload et n'implémente pas `saveUiCheckpoint`. Le point d'accroche prévu est `onWebReady` (qui appelle déjà `markNativeRestoreComplete` après les pushes réponses/création).

**Plan additif** :
1. `SessionLifecycleManager` : stockage durable versionné et **atomique** du checkpoint UI (`ui_checkpoint.json`, enveloppe `{version, saved_at_epoch_ms, ui_state}`, borne 128 Ko, validation JSON, tmp+rename, corruption → ignoré+supprimé) ; effacement quand la session est clôturée (`COMPLETED_CLEANED`) ou remplacée (`startNewBlankSession` réussie) ; `persistActiveCheckpoint()` rendu atomique de la même façon (contenu inchangé).
2. `MainActivity` : `@JavascriptInterface saveUiCheckpoint(String)` (IO sur `ioExec`, `synchronized(sessionManager)`) ; démarrage sans flash — si un checkpoint UI valide correspond à la session restaurée, l'URL initiale est construite directement (miroir Kotlin de `routeForScreen`, mêmes paramètres dans le même ordre) au lieu de `ENTRY_URL` ; dans `onWebReady`, pousser `restoreSessionUi(payload)` **avant** `markNativeRestoreComplete()` (payload : réponses natives + `validatedCaptures` construits depuis les prises validées et `mediaUriForTake()` — le JS revérifie chaque prise contre l'autorité native, donc aucune prise non validée ne peut être restaurée comme validée).
3. Bridge JS : `scrollY` ajouté au checkpoint et restauré à la reprise ; flush du checkpoint sur `visibilitychange→hidden`, `pagehide`, et dans `navigate()` avant `location.replace` (les déclencheurs existants — chaque écran, sélection modèle — passent déjà par `schedulePersistCheckpoint`).
4. **Limites honnêtes** : les écrans résultat (`s-result*`, `s-free-preview`) sont exclus de la reprise après mort du processus (aucun registre natif durable du résultat final ; les scènes validées et réponses sont conservées, l'utilisateur peut relancer la génération — aucun travail perdu, mais pas de retour direct sur la vidéo). La caméra n'est jamais « reprise » en arrière-plan (une prise interrompue non validée est à refaire, les scènes précédentes restent). Cible « <150 ms p95 » et reprise sur entrée de gamme : à prouver sur appareils réels, pas de promesse sans mesure.

## Directive voix permanente (inscrite dans la documentation)

Les voix actuelles, les fichiers audio, le lecteur personnalisé et le système de lecture/reprise validés sont la **référence permanente** : aucun changement de timbre, style ou identité. Toute future voix off reprend cette même identité générique. Règle transcrite dans `docs/audio-inventaire-complet.md` (section « Contrat de conception des voix off »). Cette mission ne touche **aucun** fichier audio ni le lecteur.

## Plan de fichiers (justification par dépendance directe C1–C4)

| Fichier | Changement | Justification |
|---|---|---|
| `suite/questions-v10.js` | textes `q-produit` b2/b4 (+hint cohérent) | C1 |
| `suite/index.html` | `questions-v10.js?v=12`, `suite.js` nouveau `?v=` | C1/C3 (cache) |
| `suite/suite.js` | sauvegarde différée + flush `pagehide` | C3 |
| `android-v17-bridge.js` | gardes `applyAnswerMap`, signature visibilité, `scrollY`, flushs checkpoint | C2/C3/C4 |
| `assets/touch.js` | `android-v17-bridge.js?v=10` → `?v=11` | C2/C4 (cache du bridge modifié) |
| `etapes/etapes.css` | `rise` .45s→.22s, escalier réduit | C2 |
| `flow/SessionLifecycleManager.kt` | checkpoint UI atomique/versionné + `persistActiveCheckpoint` atomique | C4 |
| `MainActivity.kt` | `saveUiCheckpoint`, URL initiale de reprise, push `restoreSessionUi` dans `onWebReady` | C4 |
| tests JVM (nouveaux) | checkpoint UI, contrat questions b1/b2/b4, contrat bridge | C1/C3/C4 |
| `docs/audio-inventaire-complet.md` | section contrat des voix off | directive permanente |

Aucun autre fichier partagé n'est modifié. En particulier : aucun fichier audio, ni `tap-guide.js`/`touch.js` au-delà du numéro de version du bridge, ni le moteur, ni CameraX, ni `PendingTransitionGuard`.

---

# Résultats de la correction

## Fichiers modifiés (liste exacte)

1. `vitrine-video-app/src/main/assets/mockup/v17/suite/questions-v10.js` — C1 : question/exemple `q-produit` de b2 et b4 (+ `hint`/`hen` alignés), rien d'autre.
2. `vitrine-video-app/src/main/assets/mockup/v17/suite/index.html` — versions de cache `questions-v10.js?v=12`, `suite.js?v=devise2`.
3. `vitrine-video-app/src/main/assets/mockup/v17/suite/suite.js` — C3 : sauvegarde `sessionStorage` différée (120 ms) + flush `pagehide` ; ni le rendu (passage unique) ni le submit (lecture DOM) ne changent.
4. `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` — C2/C3/C4 : écritures DOM de visibilité seulement si la signature change (avec garde anti-course sur le marquage des champs) ; `applyAnswerMap` ne remplit que les champs vides non focussés (`put()` + boucle `restoredUi.inputs`) ; `scrollY` dans le checkpoint ; flush du checkpoint sur `visibilitychange→hidden`, `pagehide` et dans `navigate()` ; restauration du scroll dans `applyRestoredPageState()`.
5. `vitrine-video-app/src/main/assets/mockup/v17/etapes/etapes.css` — C2 : `rise` .45s→.22s, escalier .05s→.025s (keyframes inchangés).
6. `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt` — C4 : checkpoint UI durable versionné/atomique/borné (`ui_checkpoint.json`, enveloppe v1, 128 Ko max, refus d'une autre création), `persistActiveCheckpoint()` rendu atomique (tmp+rename+fsync, contenu inchangé), reprise d'identité depuis le checkpoint UI dans `initialize()`, effacement du checkpoint UI sur nouvelle création réussie et sur session clôturée.
7. `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` — C4 : `@JavascriptInterface saveUiCheckpoint` ; URL initiale de reprise (miroir de `routeForScreen`, paramètres dans le même ordre) au lieu de `ENTRY_URL` quand un checkpoint valide correspond à la session ; push de `restoreSessionUi(payload)` dans `onWebReady` **avant** `markNativeRestoreComplete()` (payload : réponses natives complétées par les réponses du checkpoint, prises validées via `mediaUriForTake()` — le pont revérifie chaque prise contre l'autorité native).
8. `docs/audio-inventaire-complet.md` — directive voix permanente (contrat de conception des voix off futures).
9. Tests JVM nouveaux : `UiCheckpointPersistenceTest.kt`, `BeautyQuestionsV10ContractTest.kt`, `BridgeCheckpointContractTest.kt`.
10. `docs/rapport-audit-p0-ux-c1-c4.md` — le présent rapport.

Aucun autre fichier n'est modifié. En particulier : aucun fichier audio, ni lecteur, ni `tap-guide.js`, ni le moteur, ni CameraX, ni `PendingTransitionGuard`, ni les scènes/durations, ni le JSON master/packages, ni les correspondances de binding Beauté.

## Tests automatisés ajoutés (25)

- `UiCheckpointPersistenceTest` (11) : aller-retour du checkpoint UI ; atomicité (enveloppe v1, aucun `.tmp` résiduel) ; refus d'une création étrangère ; payload surdimensionné ignoré ; fichier corrompu et version inconnue supprimés et ignorés ; `clearUiCheckpoint` ; `initialize()` restaure l'identité depuis le seul checkpoint UI ; démarrage vierge sans checkpoint ; `startNewBlankSession` efface le checkpoint UI précédent ; écriture atomique du checkpoint de session (contenu complet).
- `BeautyQuestionsV10ContractTest` (5) : textes b2/b4 FR+EN et exemples exacts ; b1 inchangé ; ordre des clés b2/b4 préservé (`q-nom,q-produit,q-quartier,q-whatsapp,q-prix`) ; autres questions Beauté inchangées.
- `BridgeCheckpointContractTest` (9) : `saveUiCheckpoint` câblé JS→natif ; `scrollY` au checkpoint ; flushs `visibilitychange`/`pagehide`/`navigate` ; gardes champ focussé/rempli dans les deux chemins de restauration ; écritures DOM conditionnées à la signature ; ordre `restoreSessionUi` avant `markNativeRestoreComplete` dans `onWebReady` ; URL initiale de reprise ; atomicité côté `SessionLifecycleManager` ; sauvegarde différée + flush dans `suite.js` ; pas de reconstruction de formulaire ; `rise` raccourci sans perte de l'effet.

Non-régression attendue : suite historique complète (428 tests au départ) + 25 nouveaux, aucun test désactivé ni affaibli. Résultat du run CI : voir le run lié au commit de cette correction (section compilation ci-dessous complétée après exécution).

## Mesures de fluidité avant/après

Mesures effectuées dans le sandbox (Node sur le code livré + analyse statique du CSS) — **pas** de mesure appareil : le p95 <150 ms sur entrée de gamme reste à confirmer par le fondateur sur téléphone réel, selon le protocole en fin de section.

| Maillon | Avant | Après | Source |
|---|---|---|---|
| Écritures DOM par frappe (formulaire natif, visibilité stable) | 7 400 / 200 frappes (37,0/frappe) | 272 / 200 frappes (1,4/frappe), soit **−96 %** ; les 272 restants = première application + 1 bascule de visibilité + pose du dataset d'audit | harnais Node exécutant la fonction exacte extraite du bridge (HEAD vs correction), audits retournés **identiques** avant/après et bascule `promo` toujours appliquée |
| Reste de la frappe | `sessionStorage` JSON complet à chaque touche | 0 écriture synchrone pendant la frappe ; 1 sauvegarde différée (120 ms) ou au `pagehide` | lecture du code `suite.js` |
| Animation d'entrée `rise` (premier élément) | visible à 450 ms | visible à 220 ms | CSS statique : durée + délais |
| Animation d'entrée `rise` (6ᵉ élément .content) | visible à 700 ms | visible à 345 ms | idem (0,25+0,45 → 0,125+0,22) |
| Taille d'un checkpoint UI typique (b4 rempli) | — (jamais persisté) | 626 caractères (≈0,62 Ko) pour une borne native de 128 Ko | sérialisation d'un objet identique à `currentUiCheckpoint()` |

Protocole de confirmation appareil (fondateur) : sur téléphone réel, enchaîner ~20 navigations ordinaires (accueil → secteur → spécialité → formats → questions → retour), chronométrer toucher→contenu lisible ; objectif p95 <150 ms hors écrans caméra/montage. Aucune instrumentation nouvelle n'est ajoutée au produit pour cette mesure.

## Scénarios de reprise après destruction de processus

| Scénario | Comportement après correction | Couverture |
|---|---|---|
| Mort sur langue/secteur/spécialité/format (aucune réponse ni prise) | `initialize()` adopte l'identité du checkpoint UI (création + gabarit) ; l'URL initiale charge directement l'écran exact ; le pont restaure langue/secteur/spécialité/format/scroll | test `initializeRestoresIdentityFromUiCheckpointAlone` + contrat d'URL |
| Mort sur l'écran questions, formulaire commencé non soumis | champs restaurés depuis `inputs` du checkpoint (champs vides/focus uniquement), réponses natives complétées par celles du checkpoint ; le scroll est restauré | test aller-retour + contrat bridge |
| Mort pendant une prise non encore validée | la prise n'existe pas côté natif : retour au guide de la scène courante pour la refaire ; les scènes validées précédentes sont restaurées et revérifiées contre l'autorité native (`nativeCaptureSnapshot`) — jamais restaurées comme validées à tort | payload via `mediaUriForTake()` + validation JS existante |
| Mort sur revue/guide après scènes validées | les prises validées natives sont re-proposées avec leurs URIs de session ; intégrité SHA-256 revérifiée à la construction du payload | idem |
| Mort pendant le montage (`s-loading`) | écran de chargement restauré ; la reprise de montage existante (`resumePendingRenderIfNeeded` sur `markNativeRestoreComplete`) reprend son cours ou déclare l'échec sans perdre les scènes | flux existant inchangé |
| Mort sur l'écran résultat | **limite documentée** : aucun registre durable du résultat final ; retour à l'accueil avec session restaurée (scènes + réponses conservées), génération relançable, aucun travail perdu | écrans `s-result*` exclus du miroir natif |
| Nouveau choix de modèle après reprise | `startNewBlankSession` réussie efface le checkpoint UI : jamais les champs/écran d'une autre création | test `newBlankSessionClearsPreviousUiCheckpoint` |
| Checkpoint corrompu / tronqué / version inconnue / autre création | ignoré et supprimé ; démarrage normal sur l'accueil, session native restaurée par son propre checkpoint | tests corruption/version/étranger |
| Mort pendant l'écriture d'un checkpoint | tmp+rename : soit l'ancien fichier intact, soit le nouveau complet — jamais de JSON tronqué | tests d'atomicité |

## Compatibilité des modèles Beauté

- Les textes vivent dans `questions-v10.js`, indexés par **format** (b1/b2/b4) uniquement : ils s'appliquent donc identiquement aux trois spécialités (coiffeur, coiffeuse, esthéticienne), sans aucun branchement par spécialité.
- b1 inchangée (question de prestation correcte), b2 = unicité du salon, b4 = découverte pendant la visite ; clé métier `q-produit` conservée partout, ordre des champs inchangé, `required` inchangé.
- Aucune touche aux scènes, consignes, durations, packages sources ni au binding (`BEAUTE-COIFFEUR-T1/T2/T4` → packages sources) : la correspondance b1/b2/b4→T1/T2/T4 auditée en amont reste celle d'origine ; seul le libellé affiché de `q-produit` change en b2/b4.
- La reprise C4 préserve `templateId` natif et les prises validées : un parcours Beauté repris après mort du processus retrouve le même format et les mêmes scènes validées.

## Compilation et APK de test

- **Run CI** : [53147084217](https://github.com/j9028379-hue/vitrine-video/actions/runs/53147084217) — `completed/success` sur le commit de correction `ca8c29a990b81376f35186528664dfde1816c18b`.
- **Tests JVM** : `JUNIT_TOTAL=453 FAILURES=0 ERRORS=0 SKIPPED=0` (428 historiques + 25 nouveaux, aucun test désactivé ni affaibli). Job émulateur `skipped` par procédure (validation téléphone réel par le fondateur).
- **APK Release (test)** : SHA-256 `53a600d3ad7d1beff0d04dd97216f25fc8b419d8fc30a993941a81be859b09fb` ; artefact `release-apk-transfer` (160 670 951 o, expire le 2027-01-31T13:56:50Z). Signature CI temporaire normale — signature officielle Play Store inchangée.
- **Reste à prouver sur téléphone réel** : les textes b2/b4 à l'écran (coiffeur/coiffeuse/esthéticienne), le p95 de navigation ordinaire, la frappe rapide/IME, et les scénarios de reprise après destruction de processus (y compris la limite documentée sur l'écran résultat).
