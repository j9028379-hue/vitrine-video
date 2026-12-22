# MISSION_B_V17_FULL_PRODUCT_VISION_ALIGNMENT

**Référence :** Vitrine Vidéo — Mission B — V1.7
**Branche :** `arena/dd66abee-vitrine-video`
**HEAD inspecté :** `ae3b6ed`
**Date de calibration :** 2026-11-25
**Phase :** calibration de vision et préparation d'intégration — aucune compilation, aucun APK ni test Android n'ont été exécutés pour ce livrable.

## Statut global de preuve

- **Raccordement source WebView ↔ Android :** présent et inspecté.
- **Contrats JavaScript/JSDOM :** exercices déjà réussis sur la branche.
- **Compilation Kotlin/Gradle :** non prouvée ; l'environnement ne contient pas de JDK.
- **Parcours Android CameraX/Media3/WebView `content://` :** non observé.
- **Paiement et droits commerciaux de production :** non implémentés dans cette mission ; `TEST_ONLY` local uniquement.
- **Verdict de calibration après intégration de la directive fondatrice :** `VISION_NOT_YET_ALIGNED` ; les divergences restantes sont listées et localisées ci-dessous.
- **Preuve Android :** `ANDROID_DEVICE_UNPROVEN`.

La directive fondatrice du 2026-11-25 est intégrée dans les règles cibles, la matrice commerciale, le registre des divergences et la section `FOUNDER_RULES_ACCEPTANCE`. Les modifications préparatoires sont limitées aux identités de rotation, au registre réel, à la persistance target-scoped et au débit TEST_ONLY ; elles ne valent pas preuve de build ou d'appareil.

La pièce jointe `VITRINE_VIDEO_V17_REFERENCE_ULTIME.json` est également intégrée comme référence de système produit et technique. Ses règles marquées `FOUNDER_LOCKED` sont traitées comme prioritaires sur le comportement actuel du code. Sa politique de date est respectée : la date de ce rapport reste la date réelle de cette calibration, `2026-11-25`, et aucune date future ou ancienne n'est recopiée comme date d'exécution.

Les preuves utilisées dans ce rapport sont distinguées ainsi :

- `PROUVÉ_CODE` : comportement lisible et cohérent dans les sources inspectées ;
- `EXERCÉ_SOURCE_JSDOM` : contrat effectivement exercé par les tests Node/JSDOM déjà passés ;
- `NON_VÉRIFIÉ_ANDROID` : raccordement source présent mais aucun appareil n'a exécuté le parcours ;
- `DIVERGENCE_À_CORRIGER` : comportement actuel contraire à la continuité ou à la référence demandée ;
- `INCONNU` : la source ne permet pas de conclure sans test ou décision ;
- `PRODUCTION_UNPROVEN` : aucune preuve de paiement ou entitlement de production.

---

# LIVRABLE 1 — Compréhension du produit

## 1.1 Promesse produit

Vitrine Vidéo doit être perçue comme **un studio publicitaire continu dans le smartphone du commerçant**.

Le commerçant ne doit pas assembler lui-même un tournage, un montage, un export et un paiement. Il choisit une langue, une activité et un type de publicité ; l'application lui demande uniquement les informations nécessaires, lui explique quoi filmer, enregistre ses quatre scènes réelles, les transforme en une publicité selon le package choisi, vérifie le MP4 puis l'affiche dans le résultat officiel de la maquette.

La continuité est le produit :

```text
choix → réponses → guide → Parle fort → CameraX → revue → validation
→ montage réel → MP4 vérifié → résultat HTML → sauvegarde/partage
→ offre commerciale éventuelle → retour à la même vidéo
```

Une navigation commerciale ne doit jamais être ressentie comme un changement d'application. Elle ne doit ni créer silencieusement une nouvelle création, ni renvoyer au début, ni demander de refaire les scènes, ni perdre le MP4.

## 1.2 Responsabilités des couches

### WebView

Responsabilité réelle prévue :

- afficher la maquette V1.7 et ses 29 états de référence ;
- présenter les textes, illustrations, audios de la maquette et boutons ;
- recueillir la langue, le secteur, la spécialité, le format et les réponses ;
- émettre des intentions `vitrine:*` ;
- afficher les états renvoyés par Android ;
- afficher le MP4 final dans `resultat/index.html`, `#video-frame` et `#video`.

Fichiers principaux :

```text
vitrine-video-app/src/main/assets/mockup/v17/
  etapes/
  parcours/
  presentations/
  formats/
  suite/
  avant-tournage/
  scenes/
  resultat/
  pays/
  pass/
```

Le WebView ne doit pas appeler directement CameraX, Media3, MediaStore, FileProvider ou un chooser Android.

### Bridge JavaScript ↔ Android

Fichier principal :

```text
vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js
```

Responsabilités :

- transformer les événements de page en routes et requêtes host ;
- créer et transporter `requestId` ;
- transporter `creationId`, `videoId` et `operationId` ;
- bloquer les réponses d'une autre session ;
- mémoriser les réponses terminales dans le processus ;
- recevoir `capture`, `render`, `action`, `payment` ;
- appliquer les états au résultat officiel ;
- restaurer l'état Web contrôlé par le natif.

Le bridge ne doit pas simuler une caméra, un rendu, un paiement ou une sauvegarde. Dans le navigateur d'inspection, une frontière Android peut être signalée ; cela n'est pas une preuve d'exécution native.

### Android natif

Fichier d'orchestration :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt
```

Responsabilités :

- permissions caméra/microphone ;
- CameraX et fichiers de prises ;
- countdown et états d'enregistrement ;
- revue native des prises ;
- validation native de la progression ;
- préparation du job et lancement du moteur ;
- Media3 et post-vérification ;
- stockage privé et URI FileProvider ;
- MediaStore/document picker et partage ;
- restauration et identité de session ;
- ledger local `TEST_ONLY`.

## 1.3 Vérification de l'utilisation des moteurs existants

| Composant | Utilisation réelle observée | Fichier / preuve | Statut |
|---|---|---|---|
| `MainActivity` | Orchestration WebView, CameraX, revue, rendu, résultat, sorties et paiement | `MainActivity.kt` | `PROUVÉ_CODE` |
| `VitrineJsBridge` | Réception de `handleHostRequest`, restauration, réponses, navigation, audio | classe interne de `MainActivity.kt` | `PROUVÉ_CODE` |
| `SessionLifecycleManager` | Identité, checkpoint, prises, réponses, clôture et nouvelle session | `flow/SessionLifecycleManager.kt` | `PROUVÉ_CODE` |
| `CameraXSceneRecorder` | Preview et enregistrement réel des scènes | `camera/CameraXSceneRecorder.kt`, `openSceneCamera`, `beginCameraRecording` | `NON_VÉRIFIÉ_ANDROID` |
| `RecordingCountdown` | Séquence avant le démarrage CameraX | `MainActivity.kt`, `camera/RecordingCountdown.kt` | `PROUVÉ_CODE` |
| `TemplateCatalogue` | Liste des IDs et mapping secteur/format/spécialité | `flow/TemplateCatalogue.kt` | `PROUVÉ_CODE` |
| `TemplatePackageRepository` | Résolution asset ZIP, cache privé et compatibilités | `flow/TemplatePackageRepository.kt` | `PROUVÉ_CODE` |
| `TemplatePackageLoader` | Import et validation du package chargé par le repository | `engine/pkg/TemplatePackageLoader.kt` | `PROUVÉ_CODE` |
| `UniversalJsonInterpreter` | Lecture de la partition, profil audio et plan | `engine/api/VitrineRenderEngine.kt`, loader | `PROUVÉ_CODE` |
| `VitrineRenderEngine` | Préflight, assemblage, pipeline Media3, vérification et résultat | `engine/api/VitrineRenderEngine.kt` | `NON_VÉRIFIÉ_ANDROID` |
| `Media3RenderPipeline` | Transformer Media3, plans, effets et audio | `engine/export/Media3RenderPipeline.kt` | `NON_VÉRIFIÉ_ANDROID` |
| `VitrineMediaPlayer` | Revue native d'une prise, pas résultat final | `app/player/VitrineMediaPlayer.kt`, `openSceneReview` | `NON_VÉRIFIÉ_ANDROID` |
| `AudioDuckingEngine` | Ducking voix/musique à l'intérieur de `VitrineAudioProcessor` | `engine/audio/VitrineAudioProcessor.kt` | `PROUVÉ_CODE` |
| `GuideAudioPlayer` | Audio guide/consigne dans la partie native et revue | `app/audio/GuideAudioPlayer.kt`, `MainActivity.kt` | `NON_VÉRIFIÉ_ANDROID` |
| `RenderProgressRingView` | Anneau de progression de l'overlay natif de rendu | `MainActivity.kt`, `RenderProgressRingView.kt` | `NON_VÉRIFIÉ_ANDROID` |
| `LocalTestEntitlementStore` | Crédits, Pass locaux, réservations de sorties | `flow/LocalTestEntitlementStore.kt` | `PROUVÉ_CODE`, `TEST_ONLY` |
| `TemplateJobAssembler` | Validation des réponses et des captures, construction `RenderJob` | `engine/form/TemplateJobAssembler.kt` | `PROUVÉ_CODE` |
| `TemplateFormContract` | Le fichier existe ; le contrat est porté par `TemplateFormParser`, `TemplateFormSpec` et `TemplateFormValidationException` | `engine/form/TemplateFormContract.kt` | `PROUVÉ_CODE` |
| `RenderPlan` | Partition du template, scènes, shots et timeline | `engine/interpreter/RenderPlan.kt` | `PROUVÉ_CODE` |
| `PreFlightValidator` | Contrôle des entrées avant Media3 | `engine/timeline/PreFlightValidator.kt` | `NON_VÉRIFIÉ_ANDROID` |
| `CaptureProgressionStateMachine` | Ordre S1→S4, pending/validated, retake et readiness | `app/flow/AppCaptureContract.kt` | `PROUVÉ_CODE` |
| `PostRenderVerifier` | MP4, pistes, dimensions, durée, hash et rapport | `engine/export/PostRenderVerifier.kt` | `NON_VÉRIFIÉ_ANDROID` |
| `LatestPrivateVideoStore` | Pointeur privé vers le dernier résultat | `app/flow/LatestPrivateVideoStore.kt` | `PROUVÉ_CODE` mais restauration Android non observée |
| `FileProvider` | URI privée des prises et du MP4 final | `MainActivity.privateContentUri` | `NON_VÉRIFIÉ_ANDROID` |
| `MediaStore` | Sauvegarde explicite après résultat | `MainActivity.saveVideoToMediaStore` | `NON_VÉRIFIÉ_ANDROID` |

---

## 1.4 Référence ultime consolidée

La référence jointe `VITRINE_VIDEO_V17_REFERENCE_ULTIME.json` confirme et complète ce rapport. Elle ne remplace pas l'inspection du dépôt : elle verrouille la vision cible et les critères d'acceptation.

| Élément de la référence ultime | Intégration dans ce rapport | Statut actuel |
|---|---|---|
| `FOUNDER_LOCKED` | Règle produit prioritaire sur le comportement source contradictoire | `PROUVÉ_CODE` pour la règle documentaire ; implémentation parfois `DIVERGENCE_À_CORRIGER` |
| Parcours canonique | Création → quatre scènes → rendu → résultat HTML → Share/Save → commerce éventuel → même vidéo | `PROUVÉ_CODE` partiel, Android non vérifié |
| Opérations gratuites | Sélection, questionnaire, tournage, revue, refaire, validation, rendu, vérification, prévisualisation | Aucun débit observé avant Share/Save ; runtime Android non prouvé |
| Opérations conditionnées | Première action Share ou Save acceptée pour un `videoId` final | Ledger par vidéo présent ; frontière de débit à corriger |
| Résultat final | `resultat/index.html`, `#video-frame`, `#video`, URI `content://`, `loadeddata` | Chemin source présent ; lecture Android non vérifiée |
| Audio et musique | Package/audio-profile réels, ducking existant, aucun catalogue ou titre inventé | Catalogue complet et choix musical utilisateur `UNKNOWN` |
| Livraison | APK mesuré à `<= 100000000` octets décimaux, hash et artefact rapportés | Aucun APK construit ou mesuré |
| CI | Après autorisation, l'agent orchestre le workflow et récupère logs/artefacts | Aucun workflow lancé dans cette phase |

La référence ultime impose aussi de ne pas créer une nouvelle interface pour une capacité technique absente de la maquette. Une sélection musicale ne peut devenir un écran visible que si un contrôle V1.7 approuvé existe ou si une autorisation visuelle distincte est donnée. Les pistes, licences, durées, noms et chemins doivent provenir des manifests/packages réels ; les exemples illustratifs ne sont pas des assets.

# LIVRABLE 2 — Parcours complet

## 2.1 Diagramme de bout en bout

```mermaid
flowchart TD
  A[s-splash conceptuel / boot] --> B[s-lang]
  B --> C[s-intro]
  C --> D[s-sector]
  D --> E[s-presentation-commerce]
  D --> F[s-presentation-resto]
  D --> G[s-specialty]
  G --> H[s-presentation-beaute]
  E --> I[s-formats-commerce]
  F --> J[s-formats-resto]
  H --> K[s-formats-beaute]
  I --> L[s-montre]
  J --> L
  K --> L
  L --> M[s-questions]
  M --> N[s-guide-intro]
  N --> O[s-capture guide S1]
  O --> P[s-film-intro Parle fort]
  P --> Q[CameraX prise réelle]
  Q --> R[Revue native S1]
  R --> O2[s-capture guide S2]
  O2 --> P2[s-film-intro S2]
  P2 --> Q2[CameraX prise S2]
  Q2 --> R2[Revue native S2]
  R2 --> O3[s-capture guide S3]
  O3 --> P3[s-film-intro S3]
  P3 --> Q3[CameraX prise S3]
  Q3 --> R3[Revue native S3]
  R3 --> O4[s-capture guide S4]
  O4 --> P4[s-film-intro S4]
  P4 --> Q4[CameraX prise S4]
  Q4 --> R4[Revue native S4]
  R4 --> S[s-loading / overlay rendu]
  S --> T[Media3 + PostRenderVerifier]
  T --> U[s-result resultat/index.html]
  U --> V[Share / Save]
  V --> GATE{Crédit ou droit disponible ?}
  GATE -->|oui| OUT[Opération autorisée, même videoId]
  GATE -->|non| W[Parcours commercial]
  OUT --> U
  W --> X[s-abonnement]
  X --> Y[s-pays]
  Y --> Z[s-abo-choix]
  Z --> AA[s-payer TEST_ONLY]
  AA --> AB[s-active-express]
  AA --> AC[s-active-pro]
  AA --> AD[s-echec en cas de refus/annulation]
  AB --> U
  AC --> U
  AD --> U
  V --> U
  U --> AE[s-no-network si opération réseau impossible]
```

Le diagramme exprime la vision cible. La création, le tournage, le montage et la prévisualisation sont gratuits et ne passent pas par le ledger des crédits. Le ledger est consulté uniquement lors de la première action Partager ou Enregistrer d'un `videoId` final. Le code actuel contient plusieurs ruptures identifiées plus loin : le débit est finalisé trop tard, `no_credit` saute actuellement vers `s-pays`, le paiement ne possède pas encore son écran de simulation distinct, les écrans d'activation reviennent au secteur, les erreurs de paiement ne routent pas automatiquement vers `s-echec`, et la progression candidate reste dans l'overlay natif plutôt que dans la route Web active `s-loading`.

## 2.2 Les 29 routes de référence, identifiants et état actuel

| N° | Route de référence | Rôle produit | Route/paramètre réel actuel | Bridge ID / état |
|---:|---|---|---|---|
| 1 | `s-splash` | Démarrage et restauration | Pas de document distinct ; `ENTRY_URL` charge `etapes/index.html?ecran=langue&lang=fr` | Alias de boot ; `s-splash` n'est pas une page V17 distincte |
| 2 | `s-lang` | Choix français/anglais | `etapes/index.html?ecran=langue` | `s-lang` |
| 3 | `s-intro` | Présentation initiale | `etapes/index.html?ecran=accueil` | `s-intro` |
| 4 | `s-sector` | Choix du secteur | `parcours/index.html?ecran=secteurs` | `s-sector` |
| 5 | `s-presentation-commerce` | Présentation Commerce | `presentations/index.html?ecran=commerce` | `s-presentation-commerce` |
| 6 | `s-formats-commerce` | Formats Commerce | `formats/index.html?secteur=commerce` | `s-formats-commerce` |
| 7 | `s-presentation-resto` | Présentation Restauration | `presentations/index.html?ecran=restauration` | `s-presentation-resto` |
| 8 | `s-formats-resto` | Formats Restauration | `formats/index.html?secteur=restauration` | `s-formats-resto` |
| 9 | `s-specialty` | Spécialité Beauté | `parcours/index.html?ecran=specialites` | `s-specialty` |
| 10 | `s-presentation-beaute` | Présentation métier Beauté | `presentations/index.html?ecran=coiffeur/coiffeuse/estheticienne` | `s-presentation-beaute` |
| 11 | `s-formats-beaute` | Formats Beauté | `parcours/index.html?ecran=formats-beaute&specialite=...` | `s-formats-beaute` |
| 12 | `s-montre` | Présentation du format | `index.html?format=...` | `s-montre` |
| 13 | `s-questions` | Questions commerciales | `suite/index.html?ecran=questions&format=...` | `s-questions` |
| 14 | `s-guide-intro` | Introduction tournage | `avant-tournage/guide-intro.html` | `s-guide-intro` |
| 15 | `s-film-intro` | Écran Parle fort | `avant-tournage/parle-fort.html` | `s-film-intro` |
| 16 | `s-capture` | Guide de scène | `scenes/guide.html?scene=1..4` | `s-capture` |
| 17 | `s-loading` | Montage/progression | `suite/index.html?ecran=chargement` existe en Web | `s-loading`, mais le rendu candidat reste dans l'overlay natif |
| 18 | `s-result` | Résultat vidéo | `resultat/index.html` | `s-result` |
| 19 | `s-abonnement` | Présentation des Pass | `etapes/index.html?ecran=abonnement` | `s-abonnement` |
| 20 | `s-pays` | Pays et monnaie de test | `pays/index.html?country=...` | `s-pays` |
| 21 | `s-abo-choix` | Choix Express/Pro | `pass/index.html?country=...` | Alias technique `s-pass` |
| 22 | `s-payer` | Simulation paiement TEST_ONLY | Même `pass/index.html` | Alias technique `s-pass`, pas de page distincte |
| 23 | `s-active-express` | Activation Express | `etapes/index.html?ecran=actif-express` | `s-active-express` |
| 24 | `s-active-pro` | Activation Pro | `etapes/index.html?ecran=actif-pro` | `s-active-pro` |
| 25 | `s-echec` | Paiement non confirmé | `suite/index.html?ecran=echec` | `s-echec`, mais pas destination automatique actuelle |
| 26 | `s-result-express` | Résultat avec Pass Express | `resultat/index.html?mode=express` | Alias `s-result` |
| 27 | `s-result-pro` | Résultat avec Pass Pro | `resultat/index.html?mode=pro` | Alias `s-result` |
| 28 | `s-fin-abo` | Fin d'abonnement | `etapes/index.html?ecran=expire` | Alias `s-expire` |
| 29 | `s-no-network` | Absence de réseau | `etapes/index.html?ecran=hors-ligne` | `s-no-network` |

## 2.3 Secteurs et formats réellement installés

La correspondance `r4 → RESTAURATION-T5` est vérifiée contre les assets, et n'est pas une invention de la fonction de mapping :

```text
V17 visible       Package natif réellement installé
r1                RESTAURATION-T1-1.0.0.zip
r2                RESTAURATION-T2-1.0.0.zip
r3                RESTAURATION-T3-1.0.0.zip
r4                RESTAURATION-T5-1.0.0.zip
```

Constats source :

- `android-v17-bridge.js` mappe `r4` vers `RESTAURATION-T5` ;
- `TemplateCatalogue` expose `RESTAURATION_T5` et non `RESTAURATION_T4` ;
- `TemplatePackageRepository` charge `packages/RESTAURATION-T5-1.0.0.zip` ;
- le `MANIFEST.json` du ZIP déclare `template_id: RESTAURATION-T5` ;
- le formulaire T5 exige `nom`, `offre`, `contenu`, `prix`, `whatsapp`, `quartier` ;
- le mapping Web `r4` transforme `q-produit`, `q-accroche`, `q-prix`, `q-whatsapp`, `q-quartier` vers les clés T5 attendues ;
- aucun package `RESTAURATION-T4` n'est présent.

Conclusion : **R4 est le nom visible V1.7 ; T5 est l'identifiant technique du package réellement fourni.** Cette correspondance doit rester documentée à part et ne doit pas être remplacée par un identifiant `RESTAURATION-T4` fabriqué.

Formats exposés :

```text
Commerce      : t1, t2, t3, t4
Restauration  : r1, r2, r3, r4
Beauté        : b1, b2, b4
```

Aucun B3 n'est exposé par le code V17 ni par `TemplateCatalogue`.

---

# LIVRABLE 3 — Machine à états des quatre scènes

## 3.1 États logiques

Pour chaque scène `S1..S4`, il faut distinguer :

```text
GUIDE
  → FILM_INTRO
  → CAMERA_READY
  → COUNTDOWN
  → RECORDING
  → TAKE_PENDING_REVIEW
  → REVIEW
  → RETAKE ou VALIDATED
```

La machine native est `CaptureProgressionStateMachine`.

Elle conserve deux collections distinctes :

```kotlin
takes        // prises validées par le commerçant
pendingTakes // prise terminée mais pas encore validée
```

## 3.2 Accès strict

`canOpenSceneCamera(sceneIndex)` applique :

- S1 accessible sans scène précédente ;
- S2 seulement si S1 est validée ;
- S3 seulement si S2 est validée ;
- S4 seulement si S3 est validée.

Une réponse CameraX hors ordre est rejetée par `onRecordingCompleted`.

La machine refuse aussi une source autre que `CAMERAX_REAL` en mode application réelle.

## 3.3 Déroulement d'une scène

### Guide

`scenes/guide.js` affiche la ressource de démonstration, l'audio du conseil, le titre et les instructions. Le bouton `#flow-start` émet `vitrine:scene-action` avec `action: start-filming`.

La vidéo affichée ici est une **vidéo de démonstration**. Elle ne peut jamais devenir la prise du commerçant.

### Parle fort

`avant-tournage/avant-tournage.js` affiche un écran séparé. Le bouton `#film-intro-start` émet `vitrine:avant-tournage-action` avec `action: start`.

Le bridge crée alors un nouveau `requestId` et appelle `camera.open`.

### CameraX

`processHostCameraRequest` vérifie :

- `requestId` valide ;
- `scene` entre 1 et 4 ;
- `creationId` cohérent ;
- absence de requête concurrente ;
- scène précédente validée.

`openSceneCamera` :

- active la scène native ;
- enregistre `s-capture` et l'index de scène ;
- arrête l'audio du guide ;
- prépare l'overlay caméra ;
- demande caméra et microphone ;
- attache `CameraXSceneRecorder`.

`onCameraActionClick` lance `RecordingCountdown`. `beginCameraRecording` démarre ensuite l'enregistrement avec la durée du guide et le dossier privé de `creationId`.

### Prise

`onRecordingFinished` :

1. marque l'enregistrement terminé ;
2. envoie la prise à `SessionLifecycleManager.onSceneRecordingCompleted` ;
3. la place en `pendingTakes` ;
4. répond au bridge avec le `videoId` de prise et une URI privée ;
5. ouvre la revue native.

Le succès `receiveCapture` signifie donc que le fichier de prise existe et est lisible ; la validation commerciale de la prise intervient ensuite dans `acceptScene`.

### Revue native

`openSceneReview` utilise :

```text
VitrineMediaPlayer
revTextureView
```

Les contrôles de revue native sont :

- lecture/pause ;
- recherche temporelle ;
- revoir avec le son ;
- lire la consigne de S1 ;
- `REFAIRE` ;
- `SCÈNE SUIVANTE`, `PASSER AU MONTAGE` ou `TERMINER LES 4 SCÈNES`.

Le fichier `previsualisation/vue.html` existe comme aperçu Web et contrat visuel, mais le parcours Android candidat utilise la revue native. Il ne faut pas confondre ce document Web avec la revue réellement fournie par `MainActivity`.

### Refaire

`onRetakeCurrentScene` :

- libère le lecteur natif ;
- appelle `sessionManager.retakeScene(activeSceneIndex)` ;
- supprime la prise ciblée si elle n'est plus référencée ;
- appelle `invalidateCapture(scene)` dans le bridge ;
- revient au guide de la même scène.

Les réponses, le format, le secteur, la spécialité, `creationId` et les autres prises validées restent conservés.

### Valider

`onAcceptCurrentScene` appelle `sessionManager.acceptScene(activeSceneIndex)`.

`acceptScene` :

- récupère la prise pending ;
- vérifie le fichier, sa durée, sa vidéo, son audio et les contraintes du package ;
- la déplace dans `takes` comme prise validée ;
- persiste le checkpoint ;
- marque la session `RECORDING` ou `READY_FOR_RENDER`.

Destinations :

```text
S1 validée → guide S2
S2 validée → guide S3
S3 validée → guide S4
S4 validée → requestRender()
```

## 3.4 Déclenchement unique du montage

Après S4, le Web construit un payload avec quatre `videoId` de prise. Le natif exige en plus que ces IDs correspondent exactement aux prises validées de la session native.

`processHostRenderRequest` refuse :

- un tableau incomplet ;
- un ordre incorrect ;
- un `videoId` d'une autre prise ;
- une scène non validée ;
- un second rendu concurrent.

Le rendu n'est donc pas autorisé par un simple compteur JavaScript.

### Divergence sémantique à corriger

Le bridge nomme actuellement `captures.filter(item => item.videoId)` comme `validatedScenes`, alors que `receiveCapture(success)` arrive dès la fin CameraX, avant `acceptScene`. La garde native empêche néanmoins le rendu trop tôt. Le modèle Web doit être clarifié en distinguant `capturedScenes` et `validatedScenes` pour éviter qu'une UI ou une restauration interprète une prise revue comme déjà validée.

---

# LIVRABLE 4 — Cycle de vie de la vidéo

## 4.1 Chaîne complète

```text
CameraX
  → sessions_tmp/<creationId>/captures/Sn_timestamp.mp4
  → CapturedSceneTake
  → pendingTakes
  → revue native
  → acceptScene
  → takes validées
  → VerifiedSessionRenderInputs
  → TemplateJobAssembler
  → RenderJob / RenderPlan
  → PreFlightValidator
  → Media3RenderPipeline
  → export_tmp.mp4
  → PostRenderVerifier
  → vitrine_exports/<completedCreationId>/Film.mp4
  → LatestPrivateVideoStore
  → FileProvider content://
  → VitrineNativeCallback.showFinalResult
  → resultat/index.html
  → #video-frame / #video
```

## 4.2 Frontière CameraX → session

Contrôles :

- source `CAMERAX_REAL` obligatoire en application réelle ;
- fichier dans le dossier de session ;
- fichier non vide et lisible ;
- durée et dimensions ;
- présence de piste audio selon le contrat ;
- SHA-256 ;
- scène et `sceneId` cohérents ;
- refus d'un hash consommé par une session clôturée.

Erreur : la prise ne doit pas devenir validée et ne doit pas permettre le rendu.

## 4.3 Frontière session → job

`SessionLifecycleManager.buildVerifiedRenderInputs` :

- refuse une session déjà clôturée ;
- vérifie les réponses contre le package ;
- transforme les prises en descripteurs ;
- vérifie que les fichiers appartiennent au dossier de `creationId` ;
- exclut les sessions et hashes déjà consommés.

`TemplateJobAssembler` :

- valide les clés de réponses ;
- exige les champs requis du formulaire et du schéma de render job ;
- valide les scènes attendues ;
- construit le payload du job ;
- ne fabrique pas de valeur commerçant.

## 4.4 Frontière job → Media3

`VitrineRenderEngine.renderPackage` :

1. écrit `job.json` ;
2. assemble la session guidée ;
3. interprète `partition.json` et le profil audio ;
4. exécute le préflight ;
5. sélectionne/décode la musique ;
6. appelle `Media3RenderPipeline.execute` ;
7. expose la progression ;
8. produit le MP4 temporaire.

Le plan n'est pas une simple concaténation des quatre fichiers. Les shots, fenêtres, effets, overlays, texte, audio et dimensions proviennent du package.

## 4.5 Frontière Media3 → MP4 vérifié

`PostRenderVerifier` vérifie :

- taille minimale ;
- piste vidéo ;
- piste audio ;
- codec et format audio ;
- dimensions du plan ;
- durée dans la tolérance ;
- SHA-256 ;
- rapport des scènes et du mix.

Un échec appelle `onRenderFailed`, conserve la création et les prises, et ne doit pas envoyer `renderStatus: ready`.

## 4.6 Frontière MP4 privé → WebView

`MainActivity.showFinalResult` :

- crée l'URI `FileProvider` ;
- garde le fichier dans le stockage privé ;
- transmet `creationId`, `videoId`, `requestId`, durée, ratio et URI ;
- masque l'overlay de rendu ;
- appelle `VitrineNativeCallback.showFinalResult`.

`resultat.js` :

- vérifie l'UUID de création ;
- vérifie l'identifiant vidéo ;
- accepte `content:`, `http:`, `https:` et `blob:` au niveau de la validation syntaxique ;
- affecte l'URI à `#video` ;
- attend `loadeddata` ;
- mesure `videoWidth` et `videoHeight` ;
- ne déclare `usable=true` qu'après chargement réel ;
- désactive Share/Save avant ce moment ;
- utilise `object-fit: contain` dans la CSS officielle.

**Non prouvé :** aucune WebView Android n'a encore chargé une URI `content://`, généré `loadeddata` et lu le MP4 réel.

## 4.7 Pas de lecteur final natif parallèle

`VitrineMediaPlayer` ne doit rester utilisé que pour la revue native. Le résultat final officiel est le `<video id="video">` de `resultat/index.html`.

La présence d'un MP4 privé ou d'une URI FileProvider ne justifie pas la création d'un second lecteur final.

---

## 4.8 Système audio et musique

Le rendu audio doit rester package-driven et utiliser les composants existants. Il ne faut pas créer un deuxième moteur audio.

### Sources audio à distinguer

- **Audio CameraX du commerçant :** voix et ambiance réellement enregistrées, selon la politique du package ;
- **Musique du package :** piste déclarée par le manifest, le profil audio ou le catalogue local approuvé ;
- **Audio de guide :** instruction de préparation/revue, qui ne devient pas automatiquement la bande-son finale ;
- **Voix off facultative :** uniquement si le contrat du template la déclare déjà ; aucun nouveau workflow d'enregistrement ne doit être inventé.

### Composants existants

| Capacité | Preuve source | Statut |
|---|---|---|
| Profil audio package | `UniversalJsonInterpreter`, `audioProfile` | `PROUVÉ_CODE` |
| Sélection/décodage musique par le moteur | `VitrineRenderEngine` | `PROUVÉ_CODE`, Android non vérifié |
| Ducking voix/musique | `AudioDuckingEngine` dans `VitrineAudioProcessor` | `PROUVÉ_CODE` |
| Audio guide | `GuideAudioPlayer` | `PROUVÉ_CODE`, Android non vérifié |
| Catalogue complet des bandes-son installées | Non énuméré par le rapport actuel | `INCONNU` |
| Écran V1.7 de choix musical | Aucun contrôle approuvé identifié dans le rapport | `INCONNU` |

### Règles verrouillées

- Lire les pistes réellement déclarées par le package ou le catalogue approuvé ;
- n'exposer que les pistes compatibles avec le template et dont les droits d'utilisation sont vérifiés ;
- ne jamais inventer titre, artiste, genre, durée, chemin, licence, nombre de pistes ou fallback distant ;
- une piste choisie doit être représentée dans le RenderJob et les métadonnées déterministes du rendu ;
- changer une piste approuvée doit relancer le rendu avec les mêmes prises validées, sans refaire le tournage et sans consommer de crédit Share/Save ;
- utiliser `AudioDuckingEngine` / `VitrineAudioProcessor`, pas un moteur parallèle ;
- respecter le `RenderPlan` pour la durée, les fondus et le bouclage ;
- une piste manquante ou une licence inconnue doit provoquer un échec de préflight ou utiliser uniquement un fallback explicitement déclaré par le package ;
- si la maquette ne possède pas de sélecteur musical approuvé, signaler le gap et attendre une décision visuelle plutôt que créer un écran.

### Vérifications futures

- énumérer les pistes des manifests et comparer aux fichiers réels ;
- vérifier décodage Android, durée et format d'échantillon ;
- vérifier la propagation du `trackId` jusque dans le RenderJob/RenderPlan ;
- vérifier synchronisation, ducking sur de vraies voix CameraX et absence d'audio de guide dans le film final ;
- vérifier qu'une musique manquante ne produit jamais un faux succès ;
- vérifier qu'un changement de musique ne débite aucun crédit commercial.

# LIVRABLE 5 — Parcours commercial

## 5.1 Principe commercial verrouillé

Le produit distingue strictement trois usages :

```text
création + tournage + montage + prévisualisation = gratuits
première utilisation commerciale d'un videoId = un droit/crédit
utilisations suivantes du même videoId = aucun deuxième débit
```

Une publicité créée reste consultable gratuitement dans le lecteur HTML officiel. La création d'une session, les quatre prises CameraX, le rendu Media3, `PostRenderVerifier` et la lecture du résultat ne consomment aucun des trois crédits gratuits.

Le contrôle intervient quand l'utilisateur déclenche `Partager` ou `Enregistrer`. L'action commerciale est associée au `videoId` final, jamais au nombre de clics, au nombre de `requestId`, au nombre d'`operationId` ou au nombre de créations regardées.

Une navigation commerciale conserve toujours :

```text
completedCreationId / creationId terminé
videoId final
MP4 privé vérifié
URI privée récupérable
contexte d'entrée commercial
pays
Pass choisi éventuel
operationId en attente éventuel
```

Elle ne crée pas une nouvelle session. Le seul déclencheur produit d'une nouvelle publicité est le bouton explicite `Recommencer une nouvelle publicité` de `s-result`.

## 5.2 Les trois crédits gratuits

Le solde initial local `TEST_ONLY` est de trois crédits. Il ne doit pas être réinitialisé lors d'une nouvelle publicité.

| Vidéo finale | Première action Partager/Enregistrer | Actions suivantes sur cette même vidéo |
|---|---:|---:|
| Vidéo 1 | 1 crédit | 0 crédit supplémentaire |
| Vidéo 2 | 1 crédit | 0 crédit supplémentaire |
| Vidéo 3 | 1 crédit | 0 crédit supplémentaire |
| Vidéo 4, solde nul | aucune autorisation gratuite | ouverture de `s-abonnement` |

Scénario obligatoire :

```text
solde initial = 3
Vidéo 1 : Partager accepté → 2 crédits ; Enregistrer ensuite → 2 crédits
Vidéo 2 : Enregistrer accepté → 1 crédit ; Partager ensuite → 1 crédit
Vidéo 3 : Partager ou Enregistrer accepté → 0 crédit
Vidéo 4 : action commerciale → s-abonnement, sans perdre la vidéo
```

La décision est atomique et idempotente par `videoId` :

```text
si videoId est déjà dans debitedVideoIds / unlockedVideos :
    ne rien débiter
    autoriser l'action selon les droits courants
sinon :
    si un Pass local valide autorise l'action :
        enregistrer videoId comme consommé par ce Pass
        autoriser l'action
    sinon si creditsRemaining > 0 :
        décrémenter exactement une fois
        enregistrer videoId comme déjà débité
        autoriser l'action
    sinon :
        ne pas lancer l'opération commerciale
        ouvrir s-abonnement avec le même résultat
```

Le crédit est consommé lorsque l'application accepte la première action commerciale. Il ne dépend pas de la confirmation de livraison par WhatsApp, du choix final du chooser, de la réception par un tiers ou de la copie finale dans une galerie externe.

Une annulation ultérieure ne doit pas créer un second débit ni rendre le ledger incohérent. Un échec avant l'acceptation commerciale, par exemple une vidéo introuvable ou une permission impossible avant le démarrage, ne doit pas consommer de crédit ; cette frontière d'acceptation doit être explicite dans l'implémentation finale.

`requestId` et `operationId` restent propres à la tentative. Ils ne déterminent jamais si un `videoId` a déjà consommé un crédit.

### État réel du ledger actuel

`LocalTestEntitlementStore` contient déjà une base utile et vérifiable :

- `credits` est initialisé à `3` et persiste dans le fichier local ;
- `videoReservations` associe un `videoId` à `gift`, `express` ou `pro` ;
- `unlockedVideos` mémorise les `videoId` déjà déverrouillés ;
- `pending` associe un `operationId` à un `videoId` ;
- `completed` rend certaines terminaisons idempotentes ;
- les méthodes sont `@Synchronized` dans le processus ;
- les crédits ne sont pas touchés par la création ou le rendu.

Cette structure a été complétée dans la préparation d'intégration : `acceptOutput(operationId, videoId)` accepte et débite la première action avant l'ouverture du chooser ou la livraison, puis marque immédiatement le `videoId` comme déverrouillé. Les callbacks `finishOperation(...)` sont désormais idempotents et ne remboursent ni ne redébitent une action déjà acceptée. Le code reste `NON_VÉRIFIÉ_ANDROID` tant que le build et le parcours appareil ne sont pas exécutés.

## 5.3 Déclenchement après épuisement

La chaîne imposée est :

```text
s-result
  ↓ clic Partager ou Enregistrer
contrôle atomique du videoId
  ↓ solde nul et aucun droit
s-abonnement
  ↓ Continuer vers les offres
s-pays
  ↓ pays choisi
s-abo-choix
  ↓ Express ou Pro
s-payer — simulation TEST_ONLY distincte
  ↓ confirmé
s-active-express ou s-active-pro
  ↓ Continuer mes publicités
s-result-express ou s-result-pro
  ↓ même création terminée, même videoId, même MP4
```

Le passage à `s-abonnement` doit laisser la vidéo disponible en prévisualisation. Il ne doit ni supprimer le MP4, ni effacer les réponses, ni invalider les quatre prises, ni revenir au secteur, ni demander un nouveau tournage.

## 5.4 États commerciaux obligatoires

### `s-result`

C'est le résultat réel. Il conserve le lecteur HTML officiel `#video-frame` / `#video` et les commandes prévues : lecture, pause, recherche, son, Partager, Enregistrer et Recommencer une nouvelle publicité.

Aucun bouton commercial supplémentaire ne doit être ajouté sans décision du fondateur. Le contrôle du solde peut intervenir au clic de Partager ou Enregistrer. Si l'action est acceptée, elle utilise le ledger et le même `videoId`. Si le solde est nul, elle ouvre `s-abonnement` avec le résultat courant.

### `s-abonnement`

Il présente les offres et mémorise l'entrée depuis un résultat existant.

- `Continuer vers les offres` → `s-pays` ;
- `Retour` → même prévisualisation vidéo ;
- `Continuer gratuitement` / revenir à ma vidéo → même prévisualisation vidéo.

Le libellé actuellement rendu `Recommencer une vidéo gratuitement` est contradictoire avec cette règle lorsqu'il est utilisé depuis un résultat existant. Il doit être distingué du bouton de nouvelle publicité du résultat.

### `s-pays`

- pays sélectionné → `s-abo-choix` ;
- Retour → `s-abonnement`.

Le pays, la création terminée, le `videoId` et le résultat restent conservés.

### `s-abo-choix`

- Express → `s-payer` en mode Express ;
- Pro → `s-payer` en mode Pro ;
- Retour → `s-pays` ;
- Continuer gratuitement → même résultat vidéo.

Le choix du Pass ne crée pas de session et n'active aucun droit par lui-même.

### `s-payer`

C'est une étape fonctionnelle distincte du choix des Pass, même si une implémentation peut partager des composants visuels. Elle est exclusivement `TEST_ONLY` et doit proposer trois issues explicites :

1. simulation confirmée → activation correspondante ;
2. simulation refusée → `s-echec` ;
3. simulation annulée → `s-echec`.

Le bouton Retour revient à `s-abo-choix`. Aucun fournisseur, Mobile Money, carte ou backend de production n'est appelé.

### `s-active-express`

L'écran confirme uniquement l'activation locale simulée. `Continuer mes publicités` → `s-result-express` avec :

- le même `creationId` terminé ;
- le même `videoId` final ;
- le même MP4 privé ;
- le même lecteur HTML ;
- l'état Express `TEST_ONLY`.

Il ne doit jamais conduire au secteur.

### `s-active-pro`

Même règle, avec `Continuer mes publicités` → `s-result-pro` et le même MP4.

### `s-result-express` / `s-result-pro`

Ces écrans peuvent réutiliser `resultat/index.html`, mais le mode commercial doit être préservé dans l'URL, l'état de restauration et l'affichage. Les actions utilisent le même `videoId` et les droits Express/Pro appropriés.

### `s-echec`

Il apparaît après refus ou annulation de la simulation. Aucun Pass n'est activé.

- Réessayer → `s-pays` puis reprise du choix ;
- Continuer gratuitement → même prévisualisation vidéo ;
- Retour système → étape commerciale précédente, sans perte de `creationId` ni `videoId`.

Il ne doit jamais demander de refaire les scènes.

### `s-fin-abo`

Il apparaît uniquement lorsqu'une expiration est effectivement déterminée par le modèle de droits. Une navigation ordinaire ne doit pas fabriquer une expiration.

- Voir les abonnements → `s-abonnement` ;
- Continuer gratuitement / revenir à ma vidéo → même résultat ;
- Retour système → résultat ou étape commerciale précédente selon le contexte mémorisé.

### `s-no-network`

Il n'est utilisé que pour une opération qui dépend réellement d'une connexion et qui ne peut pas s'exécuter. Une sauvegarde locale doit être analysée séparément d'un partage ou d'un service externe.

- Réessayer vérifie la connexion, retrouve l'`operationId` en attente et reprend l'opération si possible ; sinon restitue le même résultat ;
- Retour → même résultat ;
- aucune nouvelle `creationId` ;
- aucun nouveau tournage ;
- aucun rendu relancé sans raison.

## 5.5 Comparaison avec le code actuel

Le code actuel contient les briques d'identité et de stockage nécessaires, mais les transitions ne sont pas encore verrouillées selon cette directive :

- `MainActivity.processHostActionRequest` lance `beginOutput()` pour Share/Save ;
- `LocalTestEntitlementStore.finishOperation(true)` ne débite qu'après succès technique de Save ou sélection d'une cible Share ;
- `finishOperation(false)` libère la réservation après annulation/échec ;
- `MainActivity` renvoie `no_credit` au bridge ;
- `android-v17-bridge.js` route actuellement `no_credit` vers `pays/index.html`, donc `s-pays`, et non vers `s-abonnement` ;
- `dispatchRoute` ramène actuellement `s-abonnement`, les activations et plusieurs boutons commerciaux vers `s-sector` ;
- `receivePayment` ne route pas les statuts `error` et `cancelled` vers `s-echec` ;
- `payment.request` active directement le Pass local candidat, sans écran `s-payer` interactif permettant de simuler trois issues ;
- `s-no-network.retry` revient actuellement à `s-intro` ;
- la sauvegarde et le partage sont tous deux précédés par `hasValidatedNetwork()`, ce qui doit être revu opération par opération.

Ces points ne sont pas des interprétations : ils sont repris dans les lignes D-07 à D-16 et D-26 à D-31 du registre.

## 5.6 Règles TEST_ONLY

`LocalTestEntitlementStore` est local et candidat/debug :

- `testOnly: true` dans les payloads ;
- le solde initial de trois crédits persiste localement ;
- Express et Pro sont des activations simulées ;
- Express est actuellement modélisé comme six opérations sur 24 heures simulées ;
- Pro est actuellement modélisé comme illimité pendant 30 jours simulés ;
- aucune activation serveur ;
- aucun fournisseur de paiement réel ;
- aucune attribution de droits de production.

Ces six opérations Express sont un modèle local existant du Pass, pas la règle des trois crédits gratuits. Les crédits gratuits et les droits Express/Pro sont deux comptabilités distinctes.

Le résultat local ne doit jamais être présenté comme une preuve de paiement Mobile Money, carte bancaire, entitlement serveur ou production.

# LIVRABLE 6 — Matrice exhaustive de traçabilité

Les sélecteurs ci-dessous sont ceux du code V17 actuel. Le `screen-catalog.json` contient plusieurs sélecteurs historiques qui ne correspondent plus aux IDs réels ; cette divergence est enregistrée dans le registre au livrable 8.

## 6.1 Entrée, choix et questions

| Écran | Bouton / contrôle | Action attendue | Action actuelle | Destination attendue | Identifiants | Fichier / fonction | Écart |
|---|---|---|---|---|---|---|---|
| `s-splash` | Aucun bouton distinct | Restaurer ou démarrer `s-lang` | `ENTRY_URL` charge directement `s-lang` | `s-lang` | Session native restaurée ensuite | `AssetWebRequestHandler.ENTRY_URL`, `onWebReady` | `DIVERGENCE_À_CORRIGER` — pas de splash distinct |
| `s-lang` | `.language[data-lang=fr/en]` | Choisir la langue de création | Met `lang`, ré-render, émet `language`, appelle `setLanguage` via bridge | Même écran | `language`, `creationId` inchangé | `etapes.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-lang` | `[data-action=next]` | Continuer | `navigate('etapes/index.html',{ecran:'accueil'})` | `s-intro` | `creationId` conservé | `dispatchRoute` | `EXERCÉ_SOURCE_JSDOM` |
| `s-lang` | `#back` | Retour | Caché sur langue | Aucun | — | `etapes.js` | `PROUVÉ_CODE` |
| `s-intro` | `#listen` | Écouter la présentation | Affiche et lit `#audio` | Même écran | Aucun opération native | `etapes.js.setupAudio` | `PROUVÉ_CODE` |
| `s-intro` | Contrôles audio HTML | Pause, reprise, erreur | Gérés par `<audio>` | Même écran | Aucun | `etapes.js` | `PROUVÉ_CODE` |
| `s-intro` | `[data-action=next]` | Aller aux secteurs | `navigate('parcours/index.html',{ecran:'secteurs'})` | `s-sector` | `language` conservée | `dispatchRoute` | `EXERCÉ_SOURCE_JSDOM` |
| `s-intro` | `#back` | Revenir à la langue | `navigate(...ecran=langue)` | `s-lang` | Session inchangée | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-sector` | `#back` | Retour | `navigate(...ecran=accueil)` | `s-intro` | Réponses conservées | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-sector` | `[data-choice=commerce]` | Choisir Commerce | Définit `sector=commerce` | `s-presentation-commerce` | `sector`, `creationId` | `parcours.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-sector` | `[data-choice=resto]` | Choisir Restauration | Définit `sector=restauration` | `s-presentation-resto` | `sector`, `creationId` | `parcours.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-sector` | `[data-choice=beaute]` | Choisir Beauté | Définit `sector=beaute` | `s-specialty` | `sector`, `creationId` | `parcours.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-specialty` | `#back` | Retour secteur | Navigation | `s-sector` | `sector` conservé | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-specialty` | `[data-choice=coiffeur/coiffeuse/estheticienne]` | Choisir spécialité | Définit `specialty` | `s-presentation-beaute` | `sector=beaute`, `specialty` | `parcours.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-presentation-commerce` | `#presentation-listen` | Écouter narration Commerce | Lit audio Commerce | Même écran | Langue | `presentation.js` | `PROUVÉ_CODE` |
| `s-presentation-commerce` | `#presentation-back` | Retour | Navigation | `s-sector` | Choix conservés | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-presentation-commerce` | `#presentation-next` | Continuer | Navigation | `s-formats-commerce` | `sector=commerce` | `dispatchRoute` | `EXERCÉ_SOURCE_JSDOM` |
| `s-presentation-resto` | `#presentation-listen` | Écouter narration Restauration | Lit fichier Restauration FR/EN | Même écran | Langue | `presentation.js` | `PROUVÉ_CODE` |
| `s-presentation-resto` | `#presentation-back` | Retour | Navigation | `s-sector` | Choix conservés | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-presentation-resto` | `#presentation-next` | Continuer | Navigation | `s-formats-resto` | `sector=restauration` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-presentation-beaute` | `#presentation-listen` | Écouter narration métier | Choisit le fichier selon `coiffeur/coiffeuse/estheticienne` et langue | Même écran | `specialty`, `language` | `presentation.js` | `PROUVÉ_CODE` |
| `s-presentation-beaute` | `#presentation-back` | Retour | Navigation | `s-specialty` | Spécialité conservée | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-presentation-beaute` | `#presentation-next` | Continuer | Navigation | `s-formats-beaute` | `sector=beaute`, `specialty` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-formats-commerce` | `#back` | Retour | Navigation | `s-presentation-commerce` | `sector` | `formats.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-formats-commerce` | `.vv-choose[data-format=t1/t2/t3/t4]` | Choisir format | Définit `state.format`, appelle `onTemplateSelected` | `s-montre` | `format`, `templateId`, `creationId` éventuellement renouvelé par changement de template | `formats.js`, `dispatchRoute`, `selectTemplate` | `NON_VÉRIFIÉ_ANDROID` |
| `s-formats-resto` | `#back` | Retour | Navigation | `s-presentation-resto` | `sector=restauration` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-formats-resto` | `.vv-choose[data-format=r1/r2/r3/r4]` | Choisir format | `r4` mappe vers package `RESTAURATION-T5` | `s-montre` | `format`, `templateId` | `android-v17-bridge.js`, `TemplatePackageRepository` | `PROUVÉ_CODE`, package vérifié |
| `s-formats-beaute` | `#back` | Retour | Navigation | `s-presentation-beaute` | `specialty` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-formats-beaute` | `.choose[data-choice=b1/b2/b4]` | Choisir format | Mappe vers package beauté compatible | `s-montre` | `specialty`, `format`, `templateId` | `parcours.js`, `TemplateCatalogue` | `NON_VÉRIFIÉ_ANDROID` |
| `s-montre` | `#back` | Retour aux formats | Navigation selon secteur | `s-formats-*` | `sector`, `format`, `specialty` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-montre` | `#listen` / `#audio` | Écouter présentation du format | Charge `vo-montre-*` selon langue/format | Même écran | `format`, `language` | `index.html`, `preview.js` | `PROUVÉ_CODE` |
| `s-montre` | `[data-action=next]` | Continuer vers questions | Navigation | `s-questions` | `format`, `creationId` | `dispatchRoute` | `EXERCÉ_SOURCE_JSDOM` |
| `s-questions` | `#questions-submit` | Valider les réponses | Vérifie les champs `required`, appelle `persistQuestions` | `s-guide-intro` | `answers`, `creationId`, `format` | `suite.js`, `persistQuestions` | `T4` en divergence |
| `s-questions` | `#back` | Retour | Navigation | `s-montre` | Réponses en `sessionStorage` et checkpoint | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-questions` | Inputs `#q-*` | Saisir réponses | Stockage session Web puis `saveResponses` natif | Même écran | `answers`, `creationId` | `suite.js`, `saveResponses` | `T4.fin` non aligné |

## 6.2 Tournage, montage et résultat

| Écran | Bouton / contrôle | Action attendue | Action actuelle | Destination attendue | Identifiants | Fichier / fonction | Écart |
|---|---|---|---|---|---|---|---|
| `s-guide-intro` | `#guide-intro-back` | Retour aux questions | Navigation | `s-questions` | `creationId` conservé | `avant-tournage.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-guide-intro` | `#guide-intro-next` | Ouvrir le premier guide | Navigation sans caméra | `s-capture` scène courante | `scene=1`, `format` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-film-intro` | `#film-intro-back` | Retour au guide | Navigation | `s-capture` même scène | `scene`, `creationId` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-film-intro` | `#film-intro-start` | Demander capture native | Crée `requestId`, envoie `camera.open` | Overlay CameraX | `creationId`, `requestId`, `scene` | `requestCapture`, `processHostCameraRequest` | `NON_VÉRIFIÉ_ANDROID` |
| `s-capture` | `#flow-back` | Retour guide précédent | Navigation Web | `s-guide-intro` ou scène précédente | `scene` | `dispatchRoute` | `PROUVÉ_CODE` |
| `s-capture` | `#guide-audio-toggle` | Écouter/pause conseil | Contrôle `<audio>` | Même écran | Aucun native request | `scenes/guide.js` | `PROUVÉ_CODE` |
| `s-capture` | `#guide-audio-back` | Reculer audio 10 s | Change `audio.currentTime` | Même écran | Aucun | `scenes/guide.js` | `PROUVÉ_CODE` |
| `s-capture` | `#guide-audio-forward` | Avancer audio 10 s | Change `audio.currentTime` | Même écran | Aucun | `scenes/guide.js` | `PROUVÉ_CODE` |
| `s-capture` | `#guide-audio-seek` | Chercher dans le conseil | Change position audio | Même écran | Aucun | `scenes/guide.js` | `PROUVÉ_CODE` |
| `s-capture` | `#flow-start` | Passer à Parle fort | Émet `start-filming`, ne lance pas caméra directement | `s-film-intro` | `scene`, `format`, `specialty` | `guide.js`, `dispatchRoute` | `EXERCÉ_SOURCE_JSDOM` |
| `s-capture` | Vidéo de démonstration | Lire/pause guide | Ressource V17 statique | Même écran | Aucun `videoId` réel | `guide.js`, `donnees-scenes.js` | `PROUVÉ_CODE` |
| Caméra native | Bouton démarrer | Compte à rebours puis CameraX | `RecordingCountdown` puis `startRecording` | Revue native | `requestId`, `creationId`, scène | `MainActivity.onCameraActionClick`, `beginCameraRecording` | `NON_VÉRIFIÉ_ANDROID` |
| Caméra native | Bouton annuler | Annuler la tentative | `cancelActiveRecording`, réponse `cancelled` | Caméra prête/guide | `requestId` terminal | `CameraXSceneRecorder.Callback` | `NON_VÉRIFIÉ_ANDROID` |
| Caméra native | Retour | Annuler countdown/prise ou guide | `handleCameraBackClick` | Guide même scène | `creationId` inchangé | `MainActivity` | `NON_VÉRIFIÉ_ANDROID` |
| Revue native S1–S4 | `REFAIRE` | Remplacer seulement la prise ciblée | `retakeScene`, `invalidateCapture`, guide même scène | `s-capture` même scène | même `creationId`, nouveau `requestId` à la reprise | `onRetakeCurrentScene` | `NON_VÉRIFIÉ_ANDROID` |
| Revue native S1–S3 | `SCÈNE SUIVANTE` | Valider la prise puis progresser | `acceptScene`, guide suivant | S2, S3 ou S4 | prises validées | `onAcceptCurrentScene` | `NON_VÉRIFIÉ_ANDROID` |
| Revue native S4 | `PASSER AU MONTAGE` | Valider S4 et demander rendu | `requestRender` | `s-loading` visuel / overlay rendu | nouveau `render requestId`, quatre `videoId` | `requestRender`, `processHostRenderRequest` | `s-loading` Web non affiché comme étape native |
| `s-loading` Web | Aucun bouton dynamique visible dans `suite.js` | Afficher progression réelle | Page statique disponible | Résultat ou erreur | `renderStatus`, progression | `suite.js` / `vitrineLoading` | `DIVERGENCE_À_CORRIGER` — rendu actuel dans overlay natif |
| Overlay rendu natif | Retry rendu | Reprendre sans refaire prises | `requestRenderRetry` ou nouveau rendu natif | Même création | nouveau `requestId` | `onRenderRetryClick`, bridge | `NON_VÉRIFIÉ_ANDROID` |
| `s-result` | `#render-retry` | Retry d'un rendu en erreur | `resultat.js` émet `vitrine:result-action` `render-retry`, mais `dispatchRoute` ne le traite pas | Relancer même rendu | `render requestId` attendu | `resultat.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-result` | HTML `<video controls>` | Lire/pause/recherche/son | Contrôles natifs HTML après `loadeddata` | Même écran | `videoId`, `creationId` | `resultat.js`, `#video` | `NON_VÉRIFIÉ_ANDROID` |
| `s-result` | `data-action=share` | Contrôler le droit par `videoId`, puis partager | `share.whatsapp`, chooser et ledger | Même résultat ou `s-abonnement` si solde nul | `requestId`, `operationId`, `creationId`, `videoId` | `requestOutputAction`, `requestVideoShareForHost`, `LocalTestEntitlementStore` | Débit actuel après sélection, pas à l'acceptation |
| `s-result` | `data-action=save` | Contrôler le droit par `videoId`, puis sauvegarder | MediaStore ou document picker et ledger | Même résultat ou `s-abonnement` si solde nul | `requestId`, `operationId`, `creationId`, `videoId` | `requestVideoSaveForHost`, `LocalTestEntitlementStore` | Débit actuel après copie vérifiée, pas à l'acceptation |
| `s-result` | `data-action=restart` | Nouvelle publicité explicite | `startNewSessionFromUi` | `s-sector` après reset | nouveau `creationId` pour nouvelle création | `startFreshSession`, `resetSessionToBlank` | `PROUVÉ_CODE`, UX à observer |
| `s-result` | Aucun bouton abonnement ajouté | Contrôler les droits au clic Share/Save sans modifier la maquette | Aucun CTA commercial supplémentaire, ce qui est conforme à la directive | `s-abonnement` seulement après `no_credit` | `resultat/index.html`, `resultat.js`, bridge | Le contrôle `no_credit` saute actuellement vers `s-pays` au lieu de `s-abonnement` |

## 6.3 Commerce et réseau

| Écran | Bouton / contrôle | Action attendue | Action actuelle | Destination attendue | Identifiants | Fichier / fonction | Écart |
|---|---|---|---|---|---|---|---|
| `s-result` | `data-action=share` | Contrôler le droit par `videoId`, débiter au premier accept et partager | `requestOutputAction` → `share.whatsapp`, puis ledger natif | Chooser ou `s-abonnement` si solde nul | `creationId`, `videoId`, nouveau `requestId` et `operationId` | `resultat.js`, `android-v17-bridge.js`, `MainActivity.processHostActionRequest` | Débit actuel finalisé après sélection du chooser |
| `s-result` | `data-action=save` | Contrôler le droit par `videoId`, débiter au premier accept et enregistrer | `requestOutputAction` → `export.save`, puis MediaStore/document picker | Sauvegarde ou `s-abonnement` si solde nul | `creationId`, `videoId`, nouveau `requestId` et `operationId` | `resultat.js`, `MainActivity.requestVideoSaveForHost` | Débit actuel finalisé après copie vérifiée |
| `s-result` | `data-action=restart` | Créer explicitement une nouvelle publicité | Appelle `startNewSessionFromUi` | Nouveau `creationId`, secteur | ancien `videoId` conservé selon rétention | `resultat.js`, `android-v17-bridge.js`, `MainActivity` | Chemin conforme en intention |
| `s-result` | Retour système Android | Conserver le résultat selon le contrat sans flèche visuelle | Contrat `EXIT_APP`, non observé Android | Résultat conservé / sortie selon décision validée | `creationId`, `videoId` | `setupBackNavigation` | `NON_VÉRIFIÉ_ANDROID` |
| `s-abonnement` | `#back` | Revenir à la même prévisualisation | `dispatchRoute` revient actuellement au secteur | Même résultat vidéo | `creationId`, `videoId`, contexte d'entrée | `etapes.js`, `android-v17-bridge.js` | `DIVERGENCE_À_CORRIGER` |
| `s-abonnement` | `[data-action=next]` | Continuer vers les offres | Navigation vers `pays/index.html` | `s-pays` | création et résultat conservés | `etapes.js`, `dispatchRoute` | `PROUVÉ_CODE`, continuité à vérifier |
| `s-abonnement` | `[data-action=restart]` affiché comme gratuit | Revenir gratuitement à la vidéo, pas créer | Navigation actuelle vers le secteur | Même résultat vidéo | mêmes identités | `etapes.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` : libellé et destination contradictoires |
| `s-pays` | Bouton pays | Choisir le pays | Émet `vitrine:pays-action`, navigue vers `pass/index.html` | `s-abo-choix` | `country`, `creationId`, `videoId` | `pays.js`, `dispatchRoute` | Alias technique à qualifier |
| `s-pays` | `#back` | Retour | Retour vers `s-abonnement` | `s-abonnement` | contexte conservé | `pays.js` | `PROUVÉ_CODE` |
| `s-abo-choix` | `#choose-express` | Choisir Express seulement | Envoie directement `payment.request` | `s-payer` Express | `pass`, `country`, `creationId`, `videoId`, `requestId` | `pass.js`, `requestPayment` | `DIVERGENCE_À_CORRIGER` : s-payer absent |
| `s-abo-choix` | `#choose-pro` | Choisir Pro seulement | Envoie directement `payment.request` | `s-payer` Pro | mêmes identifiants | `pass.js`, `requestPayment` | `DIVERGENCE_À_CORRIGER` : s-payer absent |
| `s-abo-choix` | `#back` | Revenir au pays | Navigation | `s-pays` | résultat conservé | `pass.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-abo-choix` | `#restart` | Revenir gratuitement à la vidéo | Navigation actuelle vers le secteur | Même résultat vidéo | mêmes identités | `pass.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-payer` | Simulation confirmée | Confirmer localement sans fournisseur | Aucun écran distinct ni contrôle de résultat | `s-active-express` ou `s-active-pro` | `requestId`, `operationId`, Pass, création | route/DOM absent ; `processHostPaymentRequest` active directement | `DIVERGENCE_À_CORRIGER` |
| `s-payer` | Simulation refusée | Ne pas activer, afficher échec | Aucun contrôle utilisateur ; le natif répond surtout succès/erreur | `s-echec` | `requestId`, `operationId`, création, vidéo | `receivePayment`, `processHostPaymentRequest` | `DIVERGENCE_À_CORRIGER` |
| `s-payer` | Simulation annulée | Ne pas activer, afficher échec | Le bridge accepte `cancelled`, mais aucun écran ne le produit | `s-echec` | mêmes identifiants | `android-v17-bridge.js` | `DIVERGENCE_À_CORRIGER` |
| `s-payer` | Retour | Revenir au choix du Pass | Pas de route distincte | `s-abo-choix` | contexte conservé | code à créer après validation | `DIVERGENCE_À_CORRIGER` |
| `s-active-express` | `Continuer mes publicités` | Revenir à la même vidéo | Revient actuellement à `s-sector` | `s-result-express` | même `creationId` terminé, même `videoId`, même MP4 | `etapes.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-active-pro` | `Continuer mes publicités` | Revenir à la même vidéo | Revient actuellement à `s-sector` | `s-result-pro` | mêmes identités | `etapes.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-active-express/pro` | Retour système/visuel si présent | Retour au résultat commercial sans perte | Branche dédiée non démontrée | Même résultat Express/Pro | mêmes identités | `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-echec` | `[data-action=retry]` | Reprendre le parcours commercial | Va à `s-pays` | `s-pays` | même création et vidéo | `suite.js`, `dispatchRoute` | `PROUVÉ_CODE`, entrée automatique absente |
| `s-echec` | `[data-action=restart]` rendu comme gratuit | Continuer gratuitement sur la même vidéo | Va actuellement à `s-sector` | Même résultat vidéo | mêmes identités | `suite.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-echec` | Retour système | Étape commerciale précédente | Branche dédiée non démontrée | `s-payer` ou `s-abo-choix` selon entrée | contexte commercial | `suite.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-result-express` | Share/Save/lecture/restart | Réutiliser le résultat avec droits Express | Même DOM `resultat.js`, mode query seulement | Même vidéo | `creationId`, `videoId`, Pass | `screenForLocation`, `resultat.js` | Mode et retour non garantis |
| `s-result-pro` | Share/Save/lecture/restart | Réutiliser le résultat avec droits Pro | Même DOM, mode query seulement | Même vidéo | mêmes identités | `screenForLocation`, `resultat.js` | Mode et retour non garantis |
| `s-fin-abo` | `[data-action=plans]` | Revoir les offres | Va à `s-abonnement` | `s-abonnement` | résultat conservé | `etapes.js`, `dispatchRoute` | `PROUVÉ_CODE` |
| `s-fin-abo` | `[data-action=restart]` | Revenir gratuitement à la vidéo | Va actuellement à `s-sector` | Même résultat vidéo | mêmes identités | `etapes.js`, `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-fin-abo` | Retour système | Résultat ou étape commerciale précédente | Branche dédiée non démontrée | Selon contexte d'entrée | contexte conservé | `dispatchRoute` | `DIVERGENCE_À_CORRIGER` |
| `s-no-network` | `[data-action=retry]` | Reprendre l'`operationId` ou restituer le résultat | Va actuellement à `s-intro` | Même opération ou même résultat | même `creationId`, `videoId`, `operationId` | `etapes.js`, bridge, `MainActivity.onOutputResult` | `DIVERGENCE_À_CORRIGER` |
| `s-no-network` | `#back` / retour système | Retourner au résultat | Le bouton visuel est caché par `etapes.js` | Même résultat | identités conservées | `etapes.js` | `DIVERGENCE_À_CORRIGER` |
| `s-no-network` | sauvegarde locale | Ne pas exiger arbitrairement le réseau | `hasValidatedNetwork()` précède actuellement Save et Share | Décision séparée selon l'opération | `operationId` | `MainActivity.requestVideoSaveForHost`, `requestVideoShareForHost` | `DIVERGENCE_À_CORRIGER` |

---

## 6.4 Contrat d'intégration de la maquette

Chaque capacité visible doit être reliée à un écran V1.7 existant, un contrôle réellement présent, une donnée corrélée et un comportement bridge/natif explicite.

| Surface | Contrôles et données | Contrat attendu |
|---|---|---|
| `s-lang` | FR/EN, `language` | `setLanguage`, puis `s-intro` |
| `s-sector` / `s-specialty` | secteur, spécialité | Persister le choix et aller à la présentation correspondante |
| `s-formats-*` | format, `templateId` | Résoudre le package réel et conserver le contexte visible |
| `s-montre` | listen, next, back | Audio de présentation approuvé puis questions |
| `s-questions` | champs, submit, back, `answers` | Valider contre le vrai `TemplateFormSpec` et checkpoint natif |
| `s-guide-intro` | back, next | Ouvrir le guide sans ouvrir CameraX |
| `s-capture` | audio guide, démonstration, start filming, back | `start-filming` → `s-film-intro`; la démonstration n'est jamais une prise |
| `s-film-intro` | back, start, scène, `requestId` | `start` → requête CameraX native |
| Caméra/revue native | record, cancel, play/pause, retake, validate | CameraX → pending review → `acceptScene` ou `retakeScene` |
| `s-loading` | progression réelle, retry après erreur | Événements natifs réels, sans pourcentage inventé |
| `s-result` | lecteur HTML, Share, Save, nouvelle publicité | `loadeddata` gate, ledger par `videoId`, nouvelle session uniquement sur restart |
| Commerce | résultat, pays, Pass, paiement, activation, échec | Tous les retours préservent `completedCreationId`, `videoId`, MP4 et contexte |
| `s-no-network` | retry, back, `operationId` | Reprendre l'opération ou restituer le même résultat, jamais `s-intro` |

La maquette n'est donc pas une simple illustration décorative. Les boutons activés doivent fonctionner selon le contrat ; une capacité technique qui n'a pas de contrôle V1.7 approuvé doit rester documentée comme gap et ne doit pas provoquer une refonte silencieuse.

# LIVRABLE 7 — Matrice des états et identifiants

## 7.1 Identités

| Élément | Création | Prise | Rendu | Sortie / commerce | Persistance actuelle | Statut |
|---|---|---|---|---|---|---|
| `creationId` | UUID de `SessionLifecycleManager` | même UUID pour S1–S4 | ID de création de capture au début du rendu | ID terminé transmis au résultat ; session native peut ensuite tourner vers un nouvel UUID vierge | checkpoint natif, `sessionStorage`, `RESULT_KEY` | `PROUVÉ_CODE` |
| `videoId` | aucun au début | `capture-<creationId>-<scene>-<hash>` | UUID dérivé `${outputCreationId}:final` | même vidéo pour Save/Share/Pass | `RESULT_KEY`, pointeur privé | `PROUVÉ_CODE` |
| `requestId` | aucun | nouveau pour chaque tentative CameraX | nouveau pour chaque rendu/retry | nouveau pour Save, Share, Payment | caches mémoire Web/natif | `EXERCÉ_SOURCE_JSDOM`, durable non prouvé |
| `operationId` | aucun | aucun | aucun | nouveau Save/Share/Payment | ledger local pour sorties/Pass ; pending non entièrement durable | `PROUVÉ_CODE`, Android non prouvé |

## 7.2 État des prises

| État | Contenu | Source de vérité | Transition |
|---|---|---|---|
| `guide` | aucune prise | Web + `lastSceneIndex` | `start-filming` |
| `recording` | CameraX actif, fichier en cours | `CameraXSceneRecorder` | finish/cancel/error |
| `pending review` | prise terminée mais pas validée | `pendingTakes` | review |
| `validated` | prise contrôlée par `acceptScene` | `takes` | scène suivante ou render |
| `retake` | prise ciblée invalidée/supprimée | `retakeScene` + bridge invalidation | nouveau capture request |
| `ready for render` | S1–S4 validées et conformes | `isAllScenesValidated()` | `requestRender` |

## 7.3 État du rendu

```text
pending → rendering → ready
pending → rendering → error → retry avec nouveau requestId
```

Contrôles :

- progression monotone côté bridge ;
- pas de `ready` sans `videoId` et URI valide ;
- pas de rendu concurrent ;
- terminal mémorisé par `requestId` dans le processus.

## 7.4 État du résultat

Le résultat contient :

```text
requestId       : requestId du rendu
creationId      : création qui a produit le MP4
videoId         : identité finale distincte
videoUri        : URI privée content://
renderStatus    : ready/error/pending/rendering
duration        : rapport validé
aspectRatio     : rapport/mesure du MP4
credits         : snapshot local TEST_ONLY
```

`resultat.js` ajoute l'état `usable` seulement après `loadeddata`.

## 7.5 Réponses, MP4 et opérations pendantes

- Réponses Web : `state.answers`, `sessionStorage`, `saveResponses`, checkpoint UI.
- Réponses natives : `SessionLifecycleManager.responses`, checkpoint JSON.
- Prises : fichiers privés par `creationId`, métadonnées dans checkpoint.
- MP4 : `vitrine_exports/<creationId>/Film.mp4`, `LatestPrivateVideoStore`, `RESULT_KEY`.
- Opération Save : `pendingSaveOperationId`, réservation locale, puis MediaStore/document picker.
- Opération Share : `pendingShareOperationId`, chooser et callback de composant choisi.
- Paiement : `hostPaymentRequestId`, `hostPaymentOperationId`, Pass local.
- Réponses terminales : caches Web/natif limités à 96 entrées en mémoire.

## 7.6 Limite process death

Le checkpoint de session est durable pour les réponses, les prises validées et l'écran. Le résultat privé possède un pointeur durable.

En revanche, les requêtes host pendantes et les caches de réponses terminales sont en mémoire. `LocalTestEntitlementStore.releaseAllPending()` libère les réservations incomplètes au démarrage, ce qui évite un débit fantôme mais ne constitue pas une reprise exactement-une-fois d'une opération Save/Share/Payment.

**Statut :** `INCONNU` après destruction réelle du processus.

---

## 7.7 Ledger des trois crédits gratuits

| Élément | Règle fondatrice | État source actuel | Statut |
|---|---|---|---|
| Solde initial | 3 crédits par utilisateur local | `Stored.credits = 3`, fichier local persistant | `PROUVÉ_CODE` |
| Déclencheur | uniquement première action Share/Save acceptée pour un résultat | aucune consommation à la création ou au rendu ; `acceptOutput` est appelé au Share/Save avant chooser/livraison | `PROUVÉ_CODE`, Android non vérifié |
| Clé de déduplication | `videoId` final | `videoReservations` et `unlockedVideos` sont indexés par `videoId` | `PROUVÉ_CODE` |
| Deuxième action même vidéo | 0 débit supplémentaire | `unlockedVideos` renvoie `free` après acceptation | `PROUVÉ_CODE`, Android non vérifié |
| Nouvelle vidéo | peut consommer un crédit distinct | nouveau `videoId` de sortie et acceptation distincte | `PROUVÉ_CODE`, Android non vérifié |
| Débit atomique | consommer au moment où l'app accepte l'action | `acceptOutput` décrémente et persiste `unlockedVideos` sous `@Synchronized` avant transport | `PROUVÉ_CODE`, Android non vérifié |
| Annulation chooser | pas de second débit ni incohérence ; le premier accept reste tracé | `finishOperation(false)` est idempotent après `acceptOutput` et ne rembourse pas | `PROUVÉ_CODE`, chooser réel non vérifié |
| Solde nul | ouvrir `s-abonnement` en conservant le résultat | `notifyWebOutputResult('no_credit')` puis `navigate('pays/index.html')` | `DIVERGENCE_À_CORRIGER` |
| Réinitialisation | ne jamais réinitialiser au changement de création | `resetGiftCredits()` existe comme outil de test explicite ; pas de reset normal documenté | `PROUVÉ_CODE`, accès TEST_ONLY à surveiller |
| Pass | comptabilité distincte des crédits gratuits | `expressUsed`, `pass`, expiration simulée | `PROUVÉ_CODE` |

### Invariants à tester après autorisation

```text
create/render/preview(video A)        → credits = 3
first Share(video A) accepted         → credits = 2, A ∈ debitedVideoIds
Save(video A)                         → credits = 2
Share(video A) again                  → credits = 2
first Save(video B) accepted          → credits = 1
first Share(video C) accepted         → credits = 0
first Save(video D)                   → s-abonnement, D ∉ debitedVideoIds
new creation                          → credits remains 0
commercial back/retry/offline        → creationId and videoId unchanged
```

## 7.8 Intégrité, confidentialité et livraison

### Intégrité des données

- prises et MP4 restent en stockage privé jusqu'à une action explicite de sortie ;
- les URI `content://` FileProvider sont limitées au flux prévu et les grants sont vérifiés ;
- package ID, réponses requises, ordre des scènes, ownership de création, lisibilité, durée et pistes média sont validés ;
- les prises, hashes, `videoId` et callbacks d'une autre session sont rejetés ;
- les transitions commerciales et crédits utilisent des clés stables et persistantes, pas seulement des caches mémoire ;
- aucun succès caméra, rendu, `loadeddata`, Save, Share ou paiement n'est déclaré sans preuve native correspondante ;
- les logs ne doivent pas exposer le contenu vidéo privé ni des données personnelles inutiles.

### Contrainte APK verrouillée

La taille de l'APK final livré doit être **inférieure ou égale à `100000000` octets décimaux**, soit 100 MB décimaux. Un AAB éventuel doit être rapporté séparément et ne remplace pas la mesure de l'APK.

Aucune conformité de taille n'est actuellement prouvée : aucun APK n'a été construit ou mesuré dans cette phase. Après autorisation et build, il faudra fournir :

```text
APK artifact
APK exact byte size
APK SHA-256
AAB details separately if produced
```

Si l'APK dépasse la limite, il faudra inspecter sa composition, supprimer seulement les ressources réellement inutilisées ou dupliquées, activer les optimisations sûres, optimiser les assets et reconstruire. Il est interdit de supprimer arbitrairement templates, musiques licenciées, dépendances runtime ou assets requis pour passer sous la limite.

# LIVRABLE 8 — Registre des divergences

| ID | Comportement actuellement observé | Comportement officiellement attendu | Cause technique supposée ou prouvée | Fichiers concernés | Correction nécessaire | Dépendances | Test démontrant la correction |
|---|---|---|---|---|---|---|---|
| D-01 | `s-splash` n'est pas un document distinct ; `ENTRY_URL` ouvre `s-lang` | Démarrage/restauration identifié comme route 1 | Le catalogue qualifie lui-même `s-splash` d'alias boot | `AssetWebRequestHandler.kt`, `screen-catalog.json`, bridge | Décider si l'alias suffit ou ajouter un état splash réel sans casser restauration | UX V1.7, restore | Test cold start, restore et sortie splash |
| D-02 | Les sélecteurs du catalogue ne correspondent pas partout aux DOM réels | Matrice et tests doivent viser les boutons réellement visibles | Catalogues historiques non synchronisés avec scripts V17 actuels | `inspection/screen-catalog.json`, `etapes.js`, `resultat/index.html`, `pass/index.html` | Régénérer/aligner le catalogue sans changer la maquette | Audit de toutes les routes | Test sélecteur par route, 29/29 |
| D-03 | `s-loading` existe mais le rendu natif reste dans l'overlay Android ; la page Web n'est pas la progression active | L'état `s-loading` doit représenter le vrai montage/progress | `launchRealMontageRender` affiche `OverlayState.RENDERING` | `MainActivity.kt`, `suite.js`, `android-v17-bridge.js` | Faire de `s-loading` la surface V17 active ou documenter/approuver l'overlay comme équivalent sans duplication | Résultat HTML-only, design V1.7 | Progression réelle visible dans `s-loading`, retry et restore |
| D-04 | Le Web preview `previsualisation/vue.html` existe, mais Android utilise la revue native et enregistre `s-capture` | Les quatre revues natives doivent rester cohérentes avec la référence, sans confusion d'écran | Le native review est volontairement hors WebView pour la prise | `MainActivity.openSceneReview`, `previsualisation/vue.js`, bridge | Vérifier que la séparation native review/Web final est approuvée et documentée | CameraX réel | Quatre revues CameraX observées |
| D-05 | `r4` visible mappe vers package `RESTAURATION-T5` | R4 visible doit utiliser le package réellement installé | Le catalogue et les assets n'ont pas de T4 restauration | `TemplateCatalogue.kt`, `TemplatePackageRepository.kt`, bridge, ZIP T5 | Conserver le mapping et documenter l'alias visible/technique ; ne pas fabriquer T4 | Validation package T5 | Test package ID, form, capture guides, render plan |
| D-06 | T4 Web affiche `q-fin` facultatif alors que le schéma `COMMERCE-T4` le requiert | Le formulaire et le package doivent avoir le même contrat | `questions-v10.js` et schema package divergent | `suite/questions-v10.js`, `AppCaptureContract.kt`, `COMMERCE-T4` ZIP | Décision : rendre `fin` requis, modifier schéma approuvé ou exclure T4 | Décision fondateur/package | Test réponse vide et RenderJob T4 |
| D-07 | Après activation Express/Pro, `continue` mène au secteur | Retour direct à la même vidéo et au même résultat sans nouvelle session | `dispatchRoute` traite actuellement `continue` par `navigate('parcours/index.html')` | `etapes.js`, `android-v17-bridge.js` | Router vers `s-result-express` ou `s-result-pro` en restaurant le même `creationId` terminé, `videoId` et MP4 | Résultat privé, contexte commercial, entitlement | Paiement simulé → activation → même `#video` |
| D-08 | `receivePayment(error/cancelled)` mémorise puis retourne sans écran d'échec | Refus et annulation doivent afficher `s-echec` sans activation | Les statuts sont acceptés au protocole mais aucune navigation n'est faite | `android-v17-bridge.js`, `MainActivity.kt` | Router vers `suite/index.html?ecran=echec` en conservant la création, la vidéo et le contexte commercial | Écran `s-payer` distinct | Tests confirmed/refused/cancelled |
| D-09 | `s-payer` réutilise `pass/index.html` et aucun contrôle de simulation n'existe | Choix du Pass et simulation doivent être deux étapes fonctionnelles distinctes | `pass.js` envoie directement `payment.request` et `processHostPaymentRequest` active le Pass candidat | `screen-catalog.json`, `pass/index.html`, `pass.js`, `android-v17-bridge.js`, `MainActivity.kt` | Ajouter l'état distinct `s-payer` avec confirmé/refusé/annulé, toujours `TEST_ONLY` | Décision UX déjà imposée par cette directive | Express/Pro → payer → trois issues |
| D-10 | Les activations ne reviennent pas vers `s-result-express/pro` et les alias peuvent perdre le mode | Même vidéo avec le contexte Express ou Pro | `screenForLocation` réutilise le résultat, mais `dispatchRoute` revient au secteur | `android-v17-bridge.js`, `resultat.js`, `etapes.js` | Restaurer le même résultat, transmettre le mode et garder `videoId`/MP4 | D-07, entitlements | Résultat Express et Pro avec même URI et mode |
| D-11 | `s-result` n'a pas de bouton visible vers les abonnements | Le contrôle commercial se fait au clic Share/Save ; aucun nouveau CTA ne doit être ajouté sans décision | Le DOM contient seulement les boutons de maquette, ce qui est conforme | `resultat/index.html`, `resultat.js`, bridge | Corriger seulement la destination `no_credit` vers `s-abonnement`, sans ajouter de bouton | D-26 | Share/Save à solde nul → `s-abonnement` |
| D-12 | `render-retry` émet une action qui n'est pas traitée par `dispatchRoute` | Retry du rendu en erreur doit reprendre la même création et les mêmes prises | Aucun branchement `render-retry` observé dans le routeur | `resultat.js`, `android-v17-bridge.js` | Raccorder le retry au natif avec un nouveau `requestId`, sans nouvelle session | Rendu erreur | Échec injecté → retry → même prises |
| D-13 | Les boutons commerciaux nommés `restart` naviguent vers le secteur et celui d'abonnement ne revient pas au résultat | `Continuer gratuitement` doit revenir à la même vidéo ; seul le bouton Nouvelle publicité du résultat crée une session | `etapes.js`, `pass.js` et `suite.js` traitent `restart` par navigation secteur | `etapes.js`, `pass.js`, `suite.js`, bridge | Séparer `continue existing` et `start new`; n'appeler `startNewSessionFromUi` que depuis `s-result` | D-07, résultat privé | Vérifier IDs avant/après chaque bouton |
| D-14 | `s-no-network.retry` revient à `s-intro` | Reprendre la même opération ou restituer le même résultat | Branche `action === retry` dans `dispatchRoute` navigue vers `ecran=accueil` | `etapes.js`, bridge, `MainActivity.onOutputResult` | Persister et restaurer l'`operationId`, tester la connexion, reprendre ou revenir au résultat | Ledger opérationnel | Offline → retry → même vidéo/opération |
| D-15 | Des boutons Retour commerciaux n'ont pas tous une branche complète | Chaque Retour doit suivre la table fondatrice et ne jamais aller arbitrairement au secteur | `dispatchRoute` ne mémorise pas partout le contexte d'entrée | `etapes.js`, `suite.js`, bridge | Ajouter les destinations selon abonnement→résultat, pays→abonnement, payer→choix, échec→étape précédente, offline→résultat | Décision de contexte | Test de chaque Retour visuel et système |
| D-16 | `expiredPass` est exposé, mais aucune expiration automatique vers `s-fin-abo` n'est démontrée | `s-fin-abo` doit apparaître seulement après une expiration réelle du modèle de droits | `entitlementFrom` expose un état ; aucune transition complète n'est observée | `android-v17-bridge.js`, `LocalTestEntitlementStore` | Définir le déclencheur d'expiration et préserver le même résultat | Horloge simulée, contexte d'entrée | Expiration simulée → `s-fin-abo` → même vidéo |
| D-17 | Capture Web est appelée `validatedScenes` dès `receiveCapture(success)` avant `acceptScene` | Seule une prise revue/validée doit être `validated` | `parcoursState` filtre sur `videoId`, sans état pending | `android-v17-bridge.js` | Introduire `captured`, `reviewing`, `validated`; garder la garde native | Protocole bridge | Capture terminée sans validation → pas validated |
| D-18 | Cache terminal et pending host en mémoire | Reprise exactement-une-fois après process death | `hostTerminalResponses`, `hostPending`, IDs de pending Activity | bridge, `MainActivity`, `LocalTestEntitlementStore` | Ajouter journal durable d'opérations ou accepter explicitement une reprise compensée | Architecture persistence | Kill pendant Save/Share/Payment puis replay |
| D-19 | URI `content://` est construite et validée par le code mais jamais lue par WebView Android | Le MP4 réel doit arriver à `loadeddata` dans `#video` | Aucun appareil/JDK/APK observé | `FileProvider`, `showFinalResult`, `resultat.js` | Exécuter protocole Android et corriger permissions/paths si nécessaire | JDK, APK, appareil | `loadeddata`, dimensions, lecture |
| D-20 | Media3/PostRenderVerifier sont présents mais non exécutés sur appareil | MP4 réellement produit et contrôlé | Gradle bloqué avant compilation | `VitrineRenderEngine`, `Media3RenderPipeline`, `PostRenderVerifier` | Compiler, installer, exécuter avec quatre prises réelles | D-19 et package validé | logs, `controle.json`, hash |
| D-21 | Save/Share refusent sans réseau validé, même si le MP4 est local | Distinguer sauvegarde locale, partage externe et service réseau | `hasValidatedNetwork()` placé avant les deux opérations | `MainActivity.requestVideoSaveForHost`, `requestVideoShareForHost` | Décider opération par opération la dépendance réseau | Règles commerciales | Offline Save/Share séparément |
| D-22 | Le paiement local peut répondre succès en build candidat sans fournisseur réel | La simulation doit être explicitement `TEST_ONLY` et ne jamais produire de droit de production | `isCandidateTestBuild`, `LocalTestEntitlementStore`, payload `testOnly=true` | `MainActivity`, `pass.js` | Garder l'isolation locale et les libellés TEST_ONLY ; aucun backend de production à cette étape | Hors périmètre production | Test absence de fournisseur réel |
| D-23 | Le rendu clôt la session de capture et crée un nouvel état courant tandis que le résultat conserve la création terminée | Les opérations commerciales doivent rester attachées à la création terminée et ne jamais utiliser silencieusement la session vierge | `onRenderSucceededAndVerified` tourne la session après publication | `SessionLifecycleManager`, `showFinalResult`, restore | Persister explicitement `completedCreationId`/`currentCreationId` et utiliser le premier pour le commerce | D-07, restauration | Render → résultat → activation → restore |
| D-24 | Le retour système du résultat est `EXIT_APP` mais n'est pas observé Android | Respecter le contrat sans flèche visuelle, conserver le résultat selon le parcours | Contrat source volontaire mais appareil non testé | bridge, `setupBackNavigation` | Exécuter le test Android et confirmer la conservation de la vidéo | APK et WebView | Back système après résultat |
| D-25 | Tous les packages/formulaires sont présents dans les assets, mais aucun parcours Android complet n'est exécuté pour chacun | Chaque format doit être réellement compatible de bout en bout | Absence d'APK/appareil et T4 bloqué | packages, `TemplateCatalogue`, form/scene data | Matrice package × questions × capture × render | D-06, D-20 | Smoke test de chaque template |
| D-26 | À solde nul, `onOutputResult('no_credit')` navigue vers `pays/index.html` | Le résultat doit ouvrir `s-abonnement`, puis conserver la même vidéo pendant le parcours | `android-v17-bridge.js` branche `no_credit` sur `pays/index.html` | `android-v17-bridge.js`, `MainActivity.onOutputResult` | Router vers `etapes/index.html?ecran=abonnement` avec le résultat et le contexte d'entrée conservés | Ledger et navigation commerciale | Vidéo 4 → Share/Save → `s-abonnement` |
| D-27 | **Préparé :** le débit passait auparavant dans `finishOperation(true)` après Save/Share | Le crédit est maintenant consommé dès l'acceptation de la première action, avant le chooser ou la livraison | `LocalTestEntitlementStore.acceptOutput` débite et déverrouille ; `MainActivity` l'appelle avant les opérations externes | `LocalTestEntitlementStore.kt`, `MainActivity.kt` | Exécuter le build et le parcours Android ; aucune preuve appareil n'est encore déclarée | `AUTORISATION_COMPILATION`, appareil | Share accepté puis chooser annulé → vidéo toujours déverrouillée |
| D-28 | **Préparé :** l'annulation appelait encore une libération métier | L'annulation ne doit pas rembourser l'acceptation initiale | `finishOperation(false)` retourne idempotemment après `acceptOutput`; `failOutputOperation` ne peut plus retirer le crédit | `MainActivity.kt`, `LocalTestEntitlementStore.kt` | Vérifier le comportement chooser réel sur appareil | D-27, APK | Cancel chooser puis Save même vidéo → aucun second crédit |
| D-29 | **Préparé :** la déduplication était observée après réussite | La décision doit être idempotente au moment de l'acceptation, y compris après process interruption | `unlockedVideos`/`completed` sont écrits dans le même état local avant la livraison | `LocalTestEntitlementStore.kt`, `MainActivity.kt` | Tester reprise/process death Android et documenter l'évidence | D-27, appareil | Replay et nouvelle action → aucun nouveau débit |
| D-30 | Save et Share passent tous deux par `hasValidatedNetwork()` avant l'opération | Une sauvegarde locale ne doit pas être bloquée arbitrairement par l'absence de réseau ; les dépendances doivent être distinguées | `requestVideoSaveForHost`, `requestVideoShareForHost` | `MainActivity.kt` | Définir la dépendance réelle de chaque action et router seulement les opérations réseau vers `s-no-network` | Politique de sortie | Offline Save local / Share externe séparément |
| D-31 | La création et la prévisualisation affichent des crédits mais le contrat ne documente pas la séparation avec la sortie commerciale | Création, montage et lecture doivent rester gratuits ; seul Share/Save doit appeler le ledger | `resultat.js` affiche `credits`, bridge et natif exposent l'entitlement ; aucun débit au render observé | `resultat.js`, bridge, `MainActivity.kt` | Ajouter les invariants et tests de non-débit du rendu et de la lecture | D-27 | Création de quatre vidéos sans Share/Save → solde inchangé |
| D-32 | **Inventaire préparé :** les sources ZIP réelles sont maintenant comptées, mais la validation runtime audio reste absente | Le catalogue doit venir des manifests/assets réels ; aucun titre ou écran musical ne doit être inventé | `docs/checkpoints/MISSION_B_V17/music_inventory.json` recense 30 pistes / 31 versions et les fichiers scellés ; l'éligibilité runtime reste à exercer | packages, manifests, audio profiles, `MusicCatalogueRegistry`, `AudioDuckingEngine` | Exécuter le build et le pré-vol après autorisation ; ne rien ajouter sans autorisation visuelle | Référence ultime, catalogue réel, droits | Matrice package × piste × licence × RenderJob |
| D-33 | Aucun APK n'a été construit ou mesuré | APK final `<= 100000000` octets décimaux avec taille et SHA-256 rapportés | Environnement sans JDK et aucune livraison Android observée | Gradle, workflows, artefact APK | Construire après validation, analyser la taille, optimiser sans retirer les fonctionnalités requises, mesurer puis rapporter | JDK, Android SDK, CI | APK installé, taille exacte et hash |
| D-34 | GitHub Actions et récupération d'artefacts n'ont pas été exercés | L'agent doit orchestrer le workflow après autorisation et fournir URL, branche, SHA complet, tâches Gradle, APK, taille, hash et tests | Aucun workflow lancé dans la phase de verrouillage | workflows, GitHub Actions, artefacts | Exécuter seulement après validation du rapport ; documenter tout blocage réel de signature sans demander au fondateur de piloter la procédure | Autorisation fondatrice, secrets disponibles | Run URL et artefacts vérifiés |
| D-35 | Les exigences d'intégrité et de non-faux-succès sont dispersées | Toute réussite doit être appuyée par l'évidence native réelle et les données doivent rester privées | Les contrôles existent par endroits, mais l'évidence Android n'est pas observée | FileProvider, callbacks, logs, ledger, opérations | Ajouter les tests et journaux minimaux de preuve sans journaliser de contenu sensible | APK, appareil, test de restauration | Matrice preuve → événement → état final |

---

# LIVRABLE 9 — Plan de fermeture de Mission B

Le plan ci-dessous est l'ordre de travail futur. Il ne constitue pas une autorisation d'exécuter maintenant. Aucune étape technique de ce plan ne doit commencer avant la validation explicite du fondateur.

## 1. Verrouiller le contrat de continuité et les identités

Objectif : conserver une seule publicité du premier résultat à toute sortie commerciale.

Actions :

- nommer explicitement `completedCreationId` pour le résultat rendu ;
- conserver `creationId`, `videoId`, MP4 privé, URI et mode Express/Pro ;
- distinguer `currentCreationId` vierge d'une création terminée ;
- faire en sorte que navigation commerciale, Retour, échec et réseau ne créent jamais de session ;
- réserver la création d'une nouvelle session au bouton `Recommencer une nouvelle publicité` de `s-result`.

Dépendances : résultat HTML, `SessionLifecycleManager`, restauration, D-07, D-13, D-23.

## 2. Implémenter le ledger des trois crédits par `videoId`

Actions :

- conserver le solde initial à trois crédits sur tout le cycle de vie local ;
- séparer création/prévisualisation gratuites des actions Share/Save ;
- ajouter une transition atomique et persistante d'acceptation commerciale par `videoId` ;
- débiter une seule fois au premier Share ou Save accepté ;
- faire partager le même état entre Share et Save ;
- rendre les retries et les doubles clics idempotents par `videoId`, sans confondre `requestId` et `operationId` ;
- ne pas annuler le débit parce qu'un chooser est fermé après acceptation ;
- ouvrir `s-abonnement` directement au solde nul ;
- tester trois vidéos distinctes puis une quatrième sans crédit ;
- vérifier qu'une nouvelle création ne réinitialise pas le solde.

Dépendances : D-26 à D-31, stockage local `TEST_ONLY`, décision précise de frontière « action acceptée ».

## 3. Corriger les routes commerciales et les boutons Retour

Actions :

- `s-result` Share/Save à solde nul → `s-abonnement` ;
- `s-abonnement` Retour et Continuer gratuitement → même résultat ;
- `s-pays` Retour → `s-abonnement` ;
- `s-abo-choix` Retour → `s-pays` et gratuit → même résultat ;
- créer l'état distinct `s-payer` ;
- `s-payer` confirmé → activation correspondante ; refus/annulation → `s-echec` ; Retour → choix du Pass ;
- activation Express → `s-result-express` ; activation Pro → `s-result-pro` ;
- `s-echec` retry → pays, gratuit → même résultat, Retour → étape précédente ;
- `s-fin-abo` et `s-no-network` doivent préserver le contexte d'entrée ;
- supprimer toute navigation commerciale arbitraire vers `s-sector`.

Dépendances : D-07 à D-16, D-26, résultat privé et contexte d'entrée.

## 4. Clarifier et tester les 29 routes

Actions :

- conserver les 29 identifiants et les écrans distincts ;
- distinguer les alias techniques de `s-abo-choix`, `s-payer`, `s-result-express`, `s-result-pro` et `s-fin-abo` ;
- aligner les sélecteurs du catalogue avec les DOM réellement visibles ;
- vérifier que chaque bouton Retour a une destination ;
- ne pas ajouter de CTA commercial absent de la maquette ;
- ne pas transformer les boutons « Continuer gratuitement » en boutons de nouvelle publicité.

Dépendances : décision visuelle déjà verrouillée, inspection source/JSDOM.

## 5. Stabiliser les quatre scènes

Actions :

- distinguer `captured`, `pending review` et `validated` dans le bridge ;
- conserver strictement l'ordre S1→S4 ;
- faire précéder chaque CameraX de l'écran Parle fort ;
- tester permission caméra/microphone, annulation et erreur ;
- tester Refaire sur chaque scène sans perte des précédentes ;
- empêcher tout montage avant quatre validations natives ;
- vérifier l'unicité du déclenchement de `requestRender`.

Dépendances : APK, appareil, `AppCaptureContract`, CameraX.

## 6. Rendre le cycle Media3 et le résultat vérifiables

Actions :

- vérifier chaque package et chaque `RenderPlan` ;
- résoudre le conflit T4 `fin` avant toute déclaration de compatibilité ;
- vérifier `r4` contre le package T5, le formulaire, les scènes, les ressources audio et le plan ;
- exécuter `TemplateJobAssembler`, `PreFlightValidator`, Media3 et `PostRenderVerifier` sur de vraies prises ;
- afficher la progression réelle dans la surface approuvée sans pourcentage inventé ;
- conserver les prises en cas d'échec et raccorder `render-retry` ;
- exposer uniquement le MP4 privé vérifié à `resultat/index.html`.

Dépendances : étape 5, JDK, package decision T4, résultat HTML-only.

## 7. Valider `content://` et la lecture HTML

Actions :

- compiler et installer ;
- observer FileProvider et l'autorisation WebView ;
- charger le MP4 réel dans `#video` ;
- observer `loadeddata`, dimensions intrinsèques, durée et ratio ;
- vérifier lecture, pause, recherche et son ;
- vérifier `object-fit: contain` ;
- confirmer l'absence de lecteur final natif parallèle.

Dépendances : étape 6 réussie.

## 8. Valider les sorties et la reprise réseau

Actions :

- séparer sauvegarde locale, partage externe et dépendances réseau ;
- tester le premier Share et le premier Save sur la même vidéo ;
- tester chooser annulé après acceptation ;
- tester no credit et retour à `s-abonnement` ;
- persister le contexte `operationId`, `videoId`, `creationId` ;
- faire de `s-no-network.retry` une reprise de l'opération ou une restitution du résultat ;
- tester l'absence de double crédit après retry et process death.

Dépendances : étapes 2, 3 et 7.

## 9. Valider la simulation de paiement TEST_ONLY

Actions :

- ajouter le vrai état fonctionnel `s-payer` sans fournisseur externe ;
- simuler confirmé, refusé et annulé ;
- vérifier qu'un refus/annulation n'active aucun Pass ;
- vérifier Express → même `s-result-express` ;
- vérifier Pro → même `s-result-pro` ;
- vérifier le même `videoId`, MP4 et création terminée ;
- vérifier l'absence de chemin de production.

Dépendances : étape 3, `LocalTestEntitlementStore`, labels TEST_ONLY.

## 10. Restauration et process death

Actions :

- interruption pendant formulaire, CameraX, revue et rendu ;
- arrêt après rendu avant résultat ;
- restauration du MP4 privé et du résultat commercial ;
- kill pendant acceptation d'un crédit ;
- replay du même `requestId` et nouvelle opération sur le même `videoId` ;
- vérifier qu'un hash ou une prise d'une autre création est rejeté ;
- vérifier le double état création terminée/session vierge.

Dépendances : étapes 1, 2, 5, 7, 8 et persistance durable.

## 11. Contrôles de non-régression source

À exécuter après les corrections autorisées :

```text
node --check android-v17-bridge.js
node --check resultat.js
node tools/test_v17_phase1.js
node tools/test_v17_phase2.js
node tools/test_v10_native_flow.js
node tools/test_lot17_preview_routes.js
git diff --check
```

À ajouter avant clôture :

- tests des trois crédits et de la déduplication par `videoId` ;
- tests de création/prévisualisation sans débit ;
- tests Share puis Save sur une vidéo ;
- tests quatrième vidéo à solde nul ;
- tests confirmed/refused/cancelled de `s-payer` ;
- tests des transitions Retour ;
- tests `render-retry` ;
- tests pending/validated ;
- tests T4 selon décision ;
- tests de restauration et opérations pendantes.

## 12. Livraison APK, taille et orchestration CI

Cette étape reste future et interdite avant validation explicite du rapport.

Actions :

- confirmer JDK 17, Android SDK, branche et SHA complet ;
- après corrections et tests source, orchestrer le workflow GitHub Actions depuis l'agent ;
- récupérer URL du run, logs Gradle, artefact APK, taille exacte, SHA-256 et résumés de tests ;
- mesurer l'APK final et vérifier `size <= 100000000` octets décimaux ;
- si la limite est dépassée, utiliser l'ordre d'optimisation de la référence ultime sans supprimer une fonctionnalité requise ;
- rapporter séparément tout AAB ;
- ne jamais appeler un build vert ou la création du workflow une livraison complète ;
- si la signature release nécessite des secrets indisponibles, produire seulement l'artefact autorisé et documenter le blocage précis sans exposer de secret.

Dépendances : corrections D-01 à D-35, validation fondatrice, JDK/SDK et accès workflow.

## 13. Validation Android finale

Préconditions :

- JDK 17 ;
- Android SDK ;
- build candidate ;
- installation ;
- appareil ou émulateur autorisé ;
- caméra, microphone et WebView disponibles ;
- validation préalable du rapport par le fondateur.

Preuves attendues :

- APK et hash ;
- logs CameraX/Media3/WebView ;
- quatre fichiers de prises réelles ;
- rapport `controle.json` ;
- observation `loadeddata` ;
- dimensions et géométrie ;
- Save/Share ;
- ledger de trois crédits ;
- paiement `TEST_ONLY` confirmé/refusé/annulé ;
- reprise réseau ;
- process death ;
- verdict explicite `PASS`, `FAIL` ou `BLOCKED`.

# LIVRABLE 10 — Déclaration de compréhension

## Quelle est la promesse du produit ?

**Réponse :** donner à un commerçant sans compétence de montage un studio publicitaire continu : créer une publicité, filmer quatre scènes réelles, produire un MP4 vérifié, le consulter gratuitement, puis utiliser ses droits commerciaux sans jamais perdre cette même vidéo.

La création, le tournage, le montage et la prévisualisation sont gratuits. Les trois crédits gratuits concernent la première utilisation commerciale d'un `videoId` final, pas la création de la publicité.

**Statut :** `PROUVÉ_CODE` pour l'architecture de création/rendu et le stockage local du ledger ; expérience complète `NON_VÉRIFIÉ_ANDROID`.

## Quelle est la différence entre scène, prise et plan ?

**Réponse :** une scène est une étape guidée S1–S4 ; une prise est un fichier CameraX réel associé à une scène, éventuellement remplacé par `REFAIRE` ; un plan/shot est une unité de `RenderPlan` utilisée par Media3 pour composer le film final. Quatre scènes ne signifient pas nécessairement quatre shots dans le montage.

**Statut :** `PROUVÉ_CODE`.

## Pourquoi Parle fort doit-il précéder CameraX ?

**Réponse :** Parle fort prépare le commerçant à parler clairement avant l'ouverture technique de la caméra. Son bouton émet l'intention `camera.open`; il sépare l'explication métier de la permission et de l'enregistrement natif. Le guide de scène précédent ne doit jamais ouvrir CameraX directement.

**Statut :** événement `EXERCÉ_SOURCE_JSDOM` ; ouverture réelle `NON_VÉRIFIÉ_ANDROID`.

## Quand le montage doit-il commencer ?

**Réponse :** uniquement après revue et validation native de S1, S2, S3 et S4. Le natif doit confirmer `isAllScenesValidated()` et la correspondance exacte des quatre `videoId` de prises avant `Media3`.

**Statut :** `PROUVÉ_CODE`, exécution Android non observée.

## Où le MP4 final doit-il être affiché ?

**Réponse :** exclusivement dans `resultat/index.html`, dans `#video-frame` et `#video`, après une URI privée FileProvider et un `loadeddata` réel. `VitrineMediaPlayer` ne sert qu'à la revue des prises.

**Statut :** chemin source `PROUVÉ_CODE` ; lecture `content://` `NON_VÉRIFIÉ_ANDROID`.

## Comment les trois crédits fonctionnent-ils ?

**Réponse :** le solde initial est de trois. La création, le rendu et la prévisualisation ne débitent rien. La première action Share ou Save acceptée pour un `videoId` débite exactement un crédit, puis ce `videoId` est marqué comme déjà débité. Share puis Save sur la même vidéo ne débitent donc qu'une fois. Une nouvelle vidéo possède un nouveau `videoId` et peut consommer un nouveau crédit. Au solde nul, l'action ouvre `s-abonnement` sans supprimer le résultat.

**Statut :** structure de ledger par vidéo `PROUVÉ_CODE` ; moment du débit et destination `no_credit` `DIVERGENCE_À_CORRIGER`.

## Comment un utilisateur retrouve-t-il la même vidéo après activation Express ou Pro ?

**Réponse cible :** l'activation locale conserve `creationId` terminé, `videoId`, `lastRenderedMp4`, URI privée et contexte commercial. `Continuer mes publicités` revient à `s-result-express` ou `s-result-pro` avec le même lecteur et le même MP4.

**Réponse actuelle :** les identités sont conservées dans le stockage source, mais `dispatchRoute` renvoie actuellement vers `s-sector`.

**Statut :** `DIVERGENCE_À_CORRIGER` dans `etapes.js` / `android-v17-bridge.js`.

## Que se passe-t-il après paiement refusé ou annulé ?

**Réponse cible :** aucune activation, conservation de la même vidéo et de la même création, affichage de `s-echec`, puis retry commercial ou retour à la même prévisualisation.

**Réponse actuelle :** le protocole accepte `error` et `cancelled`, mais le paiement candidat active directement le Pass en cas de requête et aucun écran `s-payer` distinct ne produit les trois issues. `receivePayment` ne route pas automatiquement les échecs vers `s-echec`.

**Statut :** `DIVERGENCE_À_CORRIGER`.

## Que doit faire Réessayer après une absence de réseau ?

**Réponse cible :** vérifier la connexion, reprendre la même opération si possible ou restituer le résultat existant, sans retour au début et sans nouveau tournage.

**Réponse actuelle :** `s-no-network.retry` navigue vers `s-intro` et le contexte d'opération n'est pas repris par cette branche.

**Statut :** `DIVERGENCE_À_CORRIGER` dans `dispatchRoute`.

## Quelles actions créent une nouvelle session ?

**Réponse cible :** uniquement le bouton explicite `Recommencer une nouvelle publicité` de `s-result` doit créer une nouvelle session, un nouveau `creationId` et revenir au secteur. Les parcours commerciaux, les Retours, les erreurs de paiement et la reprise réseau conservent la création existante.

**Réponse actuelle :** le résultat appelle `startNewSessionFromUi`, mais les sélections de template peuvent aussi appeler `startNewBlankSession` dans `SessionLifecycleManager.selectTemplate`, et les boutons commerciaux nommés `restart` naviguent au secteur sans implémenter la continuité vidéo.

**Statut :** `DIVERGENCE_À_CORRIGER` pour l'alignement strict de la règle unique.

## Que signifie TEST_ONLY ?

**Réponse :** le ledger local, les crédits, Express, Pro, les confirmations, refus et annulations simulés ne sont pas des paiements réels ni des droits de production. Aucun fournisseur externe ni backend de production ne doit être appelé pendant cette étape.

**Statut :** séparation locale source `PROUVÉ_CODE` ; simulation interactive distincte `NON_VÉRIFIÉE`.

## Quels sont les éléments encore non prouvés ?

**Réponse :**

- compilation Kotlin et dépendances ;
- APK installable ;
- permissions CameraX et microphone ;
- quatre enregistrements réels ;
- revue native Media3 ;
- rendu Media3 et `PostRenderVerifier` sur appareil ;
- lecture WebView de `content://` ;
- `loadeddata`, dimensions intrinsèques et géométrie ;
- MediaStore/document picker ;
- chooser de partage et annulation après acceptation du crédit ;
- ledger atomique après process death ;
- simulation distincte `s-payer` ;
- refus/annulation observés ;
- expiration réelle du Pass ;
- résolution approuvée de T4 `fin` ;
- correspondance Android de chaque format de bout en bout ;
- inventaire exhaustif des musiques, licences, durées et contrôle de choix approuvé ;
- APK final sous la limite de 100000000 octets et SHA-256 ;
- workflow GitHub Actions et artefacts récupérés après autorisation.

**Statut :** `NON_VÉRIFIÉ_ANDROID` ou `INCONNU` selon l'élément.

## Quels risques pourraient encore rompre le parcours complet ?

**Réponse :**

1. Le débit est maintenant fixé par `acceptOutput` à l'acceptation dans le code préparé ; le timing réel reste `NON_VÉRIFIÉ_ANDROID`.
2. L'annulation du chooser ne doit plus rembourser une action acceptée ; le chooser réel et la reprise process death restent à exercer.
3. `no_credit` contourne actuellement `s-abonnement`.
4. Les boutons commerciaux renvoient actuellement au secteur.
5. `s-payer` n'est pas encore une étape interactive distincte.
6. Refus et annulation ne sont pas routés vers `s-echec`.
7. Le retry hors ligne renvoie à l'introduction.
8. Le contexte Express/Pro peut être perdu entre activation et résultat.
9. Le champ T4 `fin` oppose encore formulaire facultatif et schéma requis.
10. `s-loading` Web n'est pas la surface active du rendu natif candidat.
11. Le cache d'opérations et certaines réponses terminales restent en mémoire.
12. La lecture réelle de `content://` et `loadeddata` ne sont pas prouvées.
13. La sauvegarde locale et la dépendance réseau sont encore traitées par une garde commune.
14. Les sélections de template peuvent démarrer une session indépendamment du bouton de résultat.
15. Des boutons Retour commerciaux n'ont pas encore toutes leurs destinations fonctionnelles.
16. Un paiement local pourrait être mal présenté comme une activation de production si les labels `TEST_ONLY` disparaissaient.
17. Une piste musicale non inventoriée ou non licenciée pourrait être présentée comme disponible si l'inventaire réel n'est pas établi.
18. Un APK pourrait être livré sans mesure de taille alors que la limite 100 MB est verrouillée.

**Statut :** risques identifiés par le code ; leur résolution exige les corrections autorisées puis les tests Android.

## FOUNDER_RULES_ACCEPTANCE

Cette section compare chaque règle imposée à l'état source de la branche. Un `OUI` signifie que la règle est garantie par le code inspecté. Un `NON` signifie qu'elle est seulement visée ou partiellement préparée et qu'une divergence précise reste à corriger.

| Règle fondatrice | Réponse | Mécanisme ou divergence exacte |
|---|---|---|
| Une publicité créée ne consomme pas automatiquement de crédit. | **OUI** | Aucun appel au ledger n'est observé lors de la création, du tournage, du rendu ou de la lecture. `LocalTestEntitlementStore.beginOutput()` est appelé depuis les opérations Share/Save dans `MainActivity`. La non-consommation Android reste `NON_VÉRIFIÉE` sur appareil. |
| La première action Partager ou Enregistrer d'une vidéo consomme un crédit. | **OUI (code préparé, Android non vérifié)** | `LocalTestEntitlementStore.acceptOutput(operationId, videoId)` débite et persiste `unlockedVideos` avant l'ouverture du chooser ou la livraison. `MainActivity` appelle cette transition pour Save et Share. |
| Partager puis Enregistrer la même vidéo ne consomme qu'un seul crédit au total. | **OUI (code préparé, Android non vérifié)** | Le premier `acceptOutput` déverrouille le `videoId`; toute action ultérieure retourne `accepted/free`, et les callbacks ne redébitent pas. |
| Trois vidéos distinctes peuvent consommer trois crédits gratuits. | **OUI (code préparé, Android non vérifié)** | Le solde initial `3` est débité atomiquement par trois `videoId` distincts ; une quatrième action retourne `no_credit` sans nouvelle consommation. `LocalTestEntitlementStore.kt`. |
| Une quatrième vidéo ne peut pas être exportée gratuitement lorsque le solde est nul. | **NON** | `acceptOutput()` renvoie `no_credit`, mais `onOutputResult('no_credit')` navigue actuellement vers `pays/index.html` au lieu de `s-abonnement`. La vidéo est refusée, mais la destination imposée n'est pas respectée. Divergence D-26. |
| Le passage commercial conserve toujours la même vidéo. | **NON** | Les identités et le MP4 privé sont stockés, mais plusieurs routes commerciales, notamment abonnement et activation, reviennent actuellement à `s-sector`. Divergences D-07, D-10, D-13. |
| Continuer après activation Express retourne au même résultat. | **NON** | `s-active-express` émet `continue`, mais `dispatchRoute` navigue actuellement vers `parcours/index.html?ecran=secteurs` au lieu de `s-result-express`. D-07. |
| Continuer après activation Pro retourne au même résultat. | **NON** | Même divergence pour `s-active-pro` : `continue` revient au secteur au lieu de `s-result-pro`. D-07. |
| Refus et annulation ne déclenchent jamais une activation. | **NON** | Le protocole accepte les statuts, mais l'écran `s-payer` distinct n'existe pas et `processHostPaymentRequest` active directement le Pass candidat pour une requête. `receivePayment` ne route pas vers `s-echec`. D-08 et D-09. |
| Continuer gratuitement après un échec retourne à la même vidéo. | **NON** | `suite.js` rend un bouton `restart` et `dispatchRoute` le dirige vers `s-sector`. Il doit restituer le résultat courant sans nouvelle session. D-13. |
| Réessayer après absence de réseau ne ramène jamais à l'introduction. | **NON** | La branche `action === 'retry'` de `dispatchRoute` navigue vers `etapes/index.html?ecran=accueil`. D-14. |
| Seul le bouton Nouvelle publicité du résultat crée une nouvelle session. | **NON** | `s-result` appelle bien `startNewSessionFromUi`, mais `SessionLifecycleManager.selectTemplate()` peut appeler `startNewBlankSession()` et les routes commerciales utilisent des actions `restart` incohérentes. D-13 et D-23. |
| Le paiement actuel est uniquement une simulation. | **OUI** | `processHostPaymentRequest` est protégé par `isCandidateTestBuild()`, appelle `LocalTestEntitlementStore`, transmet `testOnly=true` et n'appelle aucun fournisseur externe. La simulation interactive confirmé/refusé/annulé reste à créer. |
| Le futur backend de production est hors périmètre de cette étape. | **OUI** | Aucun backend de production ni fournisseur de paiement n'est appelé par le code inspecté. Le stockage est local `TEST_ONLY`; le raccordement futur doit rester une étape séparée autorisée par le fondateur. |
| Aucune piste, licence, bouton musical, template ou quota ne doit être inventé comme existant. | **OUI** | Cette règle est verrouillée : `music_inventory.json` recense les 30 pistes / 31 versions et les fichiers scellés réels ; aucune piste ou UI fictive n'est ajoutée. L'éligibilité runtime reste à vérifier. |
| Une nouvelle sélection musicale, si elle devient autorisée, doit réutiliser le moteur existant et rerendre les mêmes prises sans débit Share/Save. | **NON** | Le catalogue réel est inventorié et le moteur possède `MusicCatalogueRegistry`, mais l'intersection d'éligibilité et le rerender Android n'ont pas encore été exercés. Gap D-32. |
| L'APK livré doit faire au maximum `100000000` octets décimaux. | **NON** | Aucun APK n'a été construit ou mesuré. Le critère, l'artefact, la taille exacte et le SHA-256 restent à produire. Gap D-33. |
| Après autorisation, l'agent doit orchestrer GitHub Actions et récupérer les logs/artefacts sans transférer cette charge au fondateur. | **OUI** | Le plan de fermeture impose URL du workflow, branche, SHA complet, tâches Gradle, APK, taille, SHA-256 et tests. Aucun workflow n'est lancé pendant cette phase verrouillée. |

## Verdict de calibration

`VISION_NOT_YET_ALIGNED`

La vision produit et la référence ultime jointe sont comprises et intégrées dans ce document, y compris la distinction création/prévisualisation/sortie commerciale, les trois crédits gratuits par `videoId`, la continuité commerciale, les étapes distinctes, les Retours, la simulation `TEST_ONLY`, la reprise réseau et la règle de nouvelle session unique.

Le verdict reste `VISION_NOT_YET_ALIGNED` parce que les divergences D-07 à D-16, D-26 et D-30 à D-31 sont encore présentes dans le code : `no_credit` ne passe pas par `s-abonnement`, les transitions commerciales reviennent au secteur, `s-payer` n'est pas distinct, les refus/annulations ne routent pas vers `s-echec`, le retry réseau revient à l'introduction et le parcours Android réel n'est pas encore prouvé. D-27 à D-29 sont préparées dans le code mais restent à vérifier sur appareil.

Aucune compilation, génération d'APK, installation Android ni action GitHub Actions n'a été exécutée. La phase de build reste bloquée jusqu'à disponibilité du JDK et à l'autorisation explicite `AUTORISATION_COMPILATION`.

---

# Déclaration finale

La mission est comprise comme une exigence de **continuité fonctionnelle vérifiable**, et non comme une juxtaposition de routes ou de classes :

```text
la maquette guide,
le bridge corrèle,
Android exécute,
le moteur assemble,
le MP4 est vérifié,
le WebView affiche,
le ledger protège les droits,
le commerce conserve,
la restauration protège.
```

Le travail existant de Mission B est conservé et constitue la base. La branche ne doit pas être reconstruite. Après validation explicite de ce rapport, les corrections devront suivre l'ordre du Livrable 9, conserver les 29 routes, les quatre scènes CameraX, le résultat HTML-only, les identités séparées et le périmètre de paiement `TEST_ONLY`.

**Décision de phase :** la vision et les corrections préparatoires sont documentées ; aucune compilation, génération APK, installation Android ou pilotage CI ne doit commencer avant l'accord explicite du fondateur `AUTORISATION_COMPILATION` et l'activation de `run_android_build=true` dans le workflow.
