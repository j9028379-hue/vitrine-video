# Matrice des écarts sémantiques — APK `781b3b2` → adaptateur V17

**Date de l’audit :** 2026-11-25  
**Branche :** `arena/dd66abee-vitrine-video`  
**Baseline de comparaison :** `781b3b2667ae18704f0f1ceaa3ceb06646556b37`  
**APK contrôlée :** `google_drive/VitrineVideo-APK-ORIGINALE-reference.apk`  
**SHA-256 APK :** `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78`

Cette matrice sépare les invariants de la chaîne CameraX/session/moteur des différences nécessaires pour brancher les écrans V17 actuels. Elle ne transforme pas une lecture de source ou un test JSDOM en preuve d’exécution Android.

## Légende de preuve

- **SOURCE_EXACTE** — le fichier courant est identique au fichier de la baseline ou son SHA est contrôlé.
- **SOURCE_ADAPTEE** — la différence est explicite et limitée à la frontière autorisée.
- **CONTRAT_CONTROLE** — l’invariant est vérifié par le code ou les tests hôte.
- **ANDROID_NON_EXECUTE** — aucun nouvel APK, appareil ou émulateur n’a été exécuté dans cette passe.
- **DECISION_REQUISE** — l’écart ne doit pas être masqué par une modification de l’adaptateur.

## 1. Contrat public du bridge de référence

| API de `VitrineJsBridge` de la référence | État courant | Qualification |
|---|---|---|
| `onWebReady`, `onScreenChanged` | Présentes; V17 ajoute une restauration durable avant d’autoriser les écritures d’écran. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| `onTemplateSelected`, `saveResponses`, `getSavedResponsesJson` | Présentes; les réponses passent par `MockupResponseMapper` puis le validateur du package. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| `guideAudioPrepare`, `guideAudioPlay`, `guideAudioPause`, `guideAudioSeekTo`, `guideAudioSeekBy`, `guideAudioStop`, `guideAudioGetStateJson` | Présentes; les chemins audio V17 sont normalisés par `GuideAudioController`. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| `hasValidatedScene`, `isAllScenesValidated` | Présentes et interrogées par le bridge V17; elles restent natives, non déduites d’une simple réponse Web. | `SOURCE_EXACTE` sur l’invariant, `CONTRAT_CONTROLE` |
| `openSceneCamera`, `openSceneReview` | Présentes. Le V10 historique peut encore les appeler directement; le runtime V17 émet `camera.open` et laisse `MainActivity` ouvrir l’overlay natif. | `SOURCE_ADAPTEE` |
| `launchMontage` | Présente pour le contrat historique. Le runtime V17 utilise `render.prepare` corrélé afin de raccorder son écran `s-loading` et son écran résultat existants. | `SOURCE_ADAPTEE` |
| `handleHostRequest`, `saveUiCheckpoint`, entitlements et sorties | Ajouts V17; ils ne remplacent aucune méthode publique de la référence. | `SOURCE_ADAPTEE` |

**Résultat :** les 18 méthodes publiques de la référence sont conservées. La frontière V17 ajoute un protocole plutôt que de supprimer ou renommer une capacité native.

## 2. Invariants conservés de la chaîne CameraX

| Étape | Référence `781b3b2` | Adaptation V17 actuelle | Verdict |
|---|---|---|---|
| Ouverture | `openSceneCamera(index)` vérifie `canOpenSceneCamera`, mémorise la scène et visite le guide. | `camera.open` vérifie `requestId`, `creationId`, scène `1..4`, doublon et progression, puis appelle `openSceneCamera(index - 1)`. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| Capture | `CameraXSceneRecorder` écrit un MP4 privé, avec caméra réelle, audio si permis, seuil de stockage, marge de durée et watchdog. | Même recorder et même `RecordingCountdown`; aucun MP4 Web ou fixture n’est accepté en `REAL_APPLICATION`. | `SOURCE_EXACTE`, `CONTRAT_CONTROLE` |
| Retour capture | La prise finalisée devient disponible pour la revue native, pas directement pour le moteur. | `receiveCapture(success)` crée une prise **provisoire**; elle ne rejoint `captureRecords` qu’après interrogation de `hasValidatedScene`. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| Revue | `openSceneReview` lit la prise avec le lecteur natif; accepter appelle `SessionLifecycleManager.acceptScene`; refaire appelle `retakeScene`. | Même frontière native; `goToSceneGuide` promeut seulement une prise dont le natif confirme l’acceptation et supprime une provisoire abandonnée au retour. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| Séquence | `S1 → S2 → S3 → S4`; la scène suivante exige l’acceptation précédente. | Le dispatcher et le bridge interrogent la machine native; la page n’autorise pas une scène suivante sur la seule présence d’une URI. | `SOURCE_EXACTE` sur la règle, `CONTRAT_CONTROLE` |
| Refaire | Seule la scène ciblée est invalidée; réponses, `creationId` et autres scènes restent. | `invalidateCapture(scene)` est appelé en parallèle du `SessionLifecycleManager.retakeScene(scene)`; l’identité de session ne change pas. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |
| Rendu | `RealSessionGuard` exige quatre prises CameraX réelles, acceptées, lisibles, uniques et compatibles avec le `renderPlan`. | `render.prepare` doit contenir exactement les quatre `videoId` calculés par la session native; `MainActivity` revalide encore les fichiers avant le moteur. | `SOURCE_ADAPTEE`, `CONTRAT_CONTROLE` |

## 3. Différences de frontière autorisées

### 3.1 Routes et écrans

La référence chargeait `mockup/vitrine-video-maquette.html` et affichait ses overlays finaux natifs. Le runtime courant charge uniquement :

```text
https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?ecran=langue&lang=fr
```

Les écrans V17 `suite/index.html`, `resultat/index.html`, guides et parcours ne sont pas remplacés par les overlays de la référence. Le bridge traduit seulement les événements `vitrine:*` vers des routes officielles et vers le protocole host.

### 3.2 Rendu et résultat

La référence pouvait ouvrir un lecteur final natif. Le contrat V17 actuel conserve le résultat dans `vitrine_exports/<creationId>/Film.mp4`, crée une URI `FileProvider`, puis remet `videoId`, `creationId`, URI et métadonnées vérifiées à `resultat/index.html`. Aucun chemin absolu n’est donné à la WebView et aucun second lecteur final natif n’est utilisé.

La différence est visuelle et de frontière; elle ne modifie ni le `RenderRequest`, ni les fenêtres de clipping, ni les effets GL, ni le mixage, ni la post-vérification.

### 3.3 Reprise WebView

La référence ne possédait pas le checkpoint UI V17. Le courant ajoute :

1. blocage des notifications de boot jusqu’à `onWebReady`;
2. application atomique du checkpoint natif;
3. restauration d’un écran de guide pour une revue interrompue, jamais d’un enregistrement actif;
4. persistance séparée des prises acceptées/provisoires et des demandes corrélées;
5. conservation du checkpoint illisible pour permettre une récupération assistée.

Cette extension ne modifie pas la session native: le fichier, le hash, l’acceptation et l’appartenance à la session restent contrôlés par Kotlin.

### 3.4 Save, Share et paiement

Ces opérations n’existaient pas dans la petite API publique de la référence. Elles sont V17 et restent explicitement locales/test-only :

- `export.save` vérifie l’écriture et la taille de la copie;
- `share.whatsapp` ouvre un chooser générique et ne revendique pas une livraison WhatsApp;
- `payment.request` active uniquement le ledger local de candidate build;
- `requestId`, `creationId`, `videoId` et `operationId` sont distincts.

## 4. Différences hors adaptateur à ne pas masquer

| Composant | Écart constaté | Action autorisée |
|---|---|---|
| `CameraXSceneRecorder.kt` | SHA source courant et baseline : `59d06a513d97993dc0c4aa1f4f604e261bb589c74df05e8669dc5d3e475b7b27`. | Ne pas modifier. `SOURCE_EXACTE`. |
| `RecordingCountdown.kt` | Resté identique à la référence lors de la comparaison source. | Ne pas modifier. `SOURCE_EXACTE`. |
| `AppCaptureContract.kt` | Le cœur de la machine est conservé; le mapper ajoute des alias V17/Beauty et `videoId` de capture. | Corriger seulement le mapper si un champ Web ne correspond pas; ne pas affaiblir validation ou provenance. |
| `SessionLifecycleManager.kt` | Ajout des checkpoints UI, de l’isolation stricte et de la conservation d’un checkpoint illisible. | Ne pas remplacer ces contrôles par une restauration Web permissive. |
| `TemplateCatalogue.kt` / `TemplatePackageRepository.kt` | Le HEAD contient les adaptations Beauty postérieures à la référence. | Ne pas présenter ce registre comme le registre exact de l’APK originale. |
| `COMMERCE-T4-1.0.0.zip` | Référence : SHA `7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98`, `2 468 176` octets. Courant : SHA `1ed1f049a6f3a3f21f5c56194199ee0109d736d2ef05d012b707c6be90e27e30`, `2 471 016` octets. | `DECISION_REQUISE`; ne pas corriger par un mapper ni régénérer l’archive sans décision explicite. |
| Moteur `vitrine-render-engine` | Il contient des évolutions postérieures audio/rotation/Beauty; il n’est pas bit à bit le moteur `781b3b2`. | Choix de baseline à documenter; ne pas appeler le HEAD « APK exacte ». |
| `VitrineMediaPlayer` | La revue de scène reste native; le film final est remis à la page V17. | Ne pas réintroduire un overlay final pour cacher l’écart d’écran. |

## 5. Corrections de frontière effectuées dans cette passe

1. Les caches de prises V17 vérifient désormais que chaque `creationId` d’élément est exactement celui du cache avant restauration. Une prise d’une autre création ne peut donc pas devenir une entrée Web acceptée.
2. `restoreSessionUi` refuse un checkpoint dont `uiStateJson.creationId` diffère du `creationId` natif.
3. Le serveur d’assets traite explicitement `/mockup/v17/` comme la racine V17; il ne fabrique plus le chemin invalide `mockup/v17//index.html`.

Ces corrections ne touchent ni les pages officielles, ni CameraX, ni le moteur, ni les ZIP.

## 6. État de preuve et suites

Les tests hôte disponibles restent utiles :

```text
npm run test:v17-phase1       PASS
npm run test:v17-remediation  PASS attendu après cette correction
npm run test:v17-visibility   PASS
npm run test:v10-native-flow  PASS
```

Ils prouvent l’exécution JavaScript/contrat et non CameraX, Media3, `FileProvider`, microphone, MediaStore ou appareil. La compilation Android et le parcours physique restent `ANDROID_NON_EXECUTE`; l’écart de bytes T4 reste `DECISION_REQUISE`.

La règle finale demeure : adapter la frontière WebView/native, conserver les invariants natifs de la référence, et ne jamais fabriquer une prise, un hash, une URI ou une valeur de formulaire pour faire passer un écran.
