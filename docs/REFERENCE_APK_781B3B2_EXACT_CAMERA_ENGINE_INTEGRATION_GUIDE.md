# APK de référence `781b3b2` — récupération exacte CameraX + moteur Media3

## Objet du document

Ce document verrouille la source à utiliser pour la chirurgie d’intégration demandée : reprendre le code natif qui correspond à l’APK de référence contenant les huit gabarits principaux, puis le raccorder à la maquette actuelle sans réécrire le moteur, ses contrats, ses packages, ses catalogues audio ni ses ressources protégées.

Il ne s’agit pas d’une régénération Python, d’une reconstruction visuelle ou d’une décompilation APK. La source de vérité est le contenu Git exact du commit indiqué ci-dessous.

## 1. Identité immuable de la référence

| Élément | Valeur |
|---|---|
| Dépôt | `j9028379-hue/vitrine-video` |
| Branche de travail | `arena/dd66abee-vitrine-video` |
| Commit qui a produit la candidate | `781b3b2667ae18704f0f1ceaa3ceb06646556b37` |
| Run GitHub Actions | `47350885412` |
| Workflow | `Vitrine Video — reusable Android CI` |
| Job de compilation | `Debug + release APK` |
| Artefact de transfert | `release-apk-transfer` |
| APK interne | `VitrineVideo-release-ci-signed.apk` |
| Nom de transfert | `VitrineVideo-release.apk` |
| SHA-256 APK | `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78` |
| Taille APK | `76 433 869` octets |

Liens permanents :

- commit : <https://github.com/j9028379-hue/vitrine-video/tree/781b3b2667ae18704f0f1ceaa3ceb06646556b37>
- run : <https://github.com/j9028379-hue/vitrine-video/actions/runs/47350885412>
- workflow source : `.github/workflows/_android-ci.yml`

Le nom `VitrineVideo-APK-ORIGINALE-reference.apk` visible dans Drive est un nom de copie de référence. Le nom GitHub opérationnel est `release-apk-transfer`, produit par le job de transfert après le job `Debug + release APK`.

Cette référence ne doit pas être confondue avec :

- `VitrineVideo-D54-Corrective.apk` ;
- le snapshot du 14 décembre `223e5e4f...` ;
- une candidate V1.7/Lot 17 plus récente ;
- la maquette Web V17 seule ;
- les rendus Python/OpenCV/Pillow ;
- une APK recompilée depuis le HEAD courant.

## 2. Les huit gabarits de la référence

Les huit gabarits métier principaux sont les suivants.

### Commerce

```text
COMMERCE-T1
COMMERCE-T2
COMMERCE-T3
COMMERCE-T4
```

### Restauration

```text
RESTAURATION-T1
RESTAURATION-T2
RESTAURATION-T3
RESTAURATION-T5
```

Il n’existe pas de `RESTAURATION-T4` dans cette référence. Le quatrième format restauration est `RESTAURATION-T5`.

Le commit de référence embarquait également un neuvième ZIP physique, `BEAUTE-T1-1.0.1.zip`. Dans cette version, les identifiants Beauté supplémentaires activaient principalement le chemin de capture CameraX ; ils ne constituent pas un neuvième gabarit métier équivalent aux huit gabarits Commerce/Restauration.

Le registre applicatif de la référence est :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplateCatalogue.kt
```

La résolution ID → ZIP est :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt
```

## 3. Empreintes exactes des huit packages de référence

Ces valeurs sont celles des ZIP présents au commit `781b3b2`, pas celles d’une archive reconstruite.

| Package | Octets | SHA-256 |
|---|---:|---|
| `COMMERCE-T1-2.0.0.zip` | 2 696 573 | `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` |
| `COMMERCE-T2-1.0.0.zip` | 64 342 | `2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e` |
| `COMMERCE-T3-1.0.0.zip` | 2 768 692 | `8c60f4a4dc3dea3582bafd62a802f0ce242c6c8474adbb9ffc819ce42aaf6871` |
| `COMMERCE-T4-1.0.0.zip` | 2 468 176 | `7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98` |
| `RESTAURATION-T1-1.0.0.zip` | 490 351 | `ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76` |
| `RESTAURATION-T2-1.0.0.zip` | 1 948 598 | `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` |
| `RESTAURATION-T3-1.0.0.zip` | 472 737 | `b4a257a8888324faa0540610bae8ce04fdbb398cde6e6bee5c46b50689b8fd99` |
| `RESTAURATION-T5-1.0.0.zip` | 329 868 | `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` |

Règle : aucun de ces huit ZIP ne doit être réexporté, réordonné, “nettoyé”, régénéré ou remplacé par une adaptation de la maquette.

## 4. Constat critique : le HEAD courant n’est pas bit à bit la référence

La référence exacte existe dans Git, mais le HEAD courant contient des évolutions ultérieures. Il ne faut donc pas dire que le HEAD courant est le code ayant produit l’APK de référence.

### Fichiers CameraX centraux

Ces deux fichiers sont encore identiques au commit de référence dans le HEAD audité :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/RecordingCountdown.kt
```

SHA-256 source de `CameraXSceneRecorder.kt` :

```text
59d06a513d97993dc0c4aa1f4f604e261bb589c74df05e8669dc5d3e475b7b27
```

C’est une bonne nouvelle : le cœur CameraX n’a pas été réécrit dans le HEAD actuel.

### Fichiers qui ont divergé

Les fichiers suivants ont changé entre `781b3b2` et le HEAD actuel :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplateCatalogue.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/player/VitrineMediaPlayer.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/audio/GuideAudioPlayer.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt
```

Le moteur a reçu de nombreuses évolutions postérieures : le diff `781b3b2..HEAD` touche 44 fichiers du module `vitrine-render-engine`, avec environ 5 755 lignes ajoutées et 833 supprimées. Il contient notamment les contrats de rotation V17, les compositions audio stratifiées et les adaptations Beauté.

### Packages divergents

Les sept packages suivants gardent le même objet Git que la référence :

```text
COMMERCE-T1
COMMERCE-T2
COMMERCE-T3
RESTAURATION-T1
RESTAURATION-T2
RESTAURATION-T3
RESTAURATION-T5
```

En revanche :

- `COMMERCE-T4-1.0.0.zip` a changé après le commit de référence ;
- `BEAUTE-T1-1.0.1.zip` a été renommé/remplacé par `BEAUTE-T1-ADAPTE-1.0.0.zip` ;
- `BEAUTE-T2` et `BEAUTE-T4` ont été ajoutés après la référence.

Donc, pour une implantation revendiquant l’identité exacte de l’APK de référence, le package Commerce T4 doit être repris depuis `781b3b2`, et non depuis le HEAD actuel.

## 5. Chaîne complète CameraX de la référence

La caméra n’est pas une classe isolée. Le parcours complet est une chaîne de contrats.

```text
maquette WebView
  → intention de filmer une scène
  → MainActivity
  → SessionLifecycleManager
  → CameraXSceneRecorder
  → fichier MP4 privé de session
  → MediaExtractor + SHA-256 + SceneCaptureValidator
  → CapturedSceneTake
  → revue ExoPlayer
  → accepter / refaire
  → CaptureProgressionStateMachine
  → quatre prises acceptées
  → RealSessionGuard
  → SceneCaptureDescriptor
  → TemplateJobAssembler
  → RenderRequest / GuidedCaptureSession
  → VitrineRenderEngine
  → Media3 Transformer
  → PostRenderVerifier
  → Film.mp4
  → URI FileProvider / écran résultat
```

### 5.1 Initialisation et permission

`MainActivity` installe :

```kotlin
SessionLifecycleManager(filesDir)
CameraXSceneRecorder(this, this)
VitrineMediaPlayer(this)
GuideAudioPlayer(...)
```

`CameraXSceneRecorder.hasPermissions()` exige à la fois :

```text
android.permission.CAMERA
android.permission.RECORD_AUDIO
```

Aucun fallback vers une vidéo de démonstration n’est autorisé pour une session réelle.

### 5.2 Binding CameraX

`CameraXSceneRecorder.bindPreview()` :

1. vérifie les permissions ;
2. obtient `ProcessCameraProvider` ;
3. choisit la caméra arrière si elle existe, sinon la caméra avant ;
4. crée `Preview` ;
5. crée `Recorder` en qualité HD avec repli SD ;
6. crée `VideoCapture<Recorder>` ;
7. fait `unbindAll()` ;
8. lie le preview et la capture au lifecycle Android ;
9. signale `onCameraReady()`.

Le code exact se trouve dans :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt
```

À ne pas faire : recréer un preview HTML qui prétend être la caméra, utiliser un MP4 de démonstration comme prise utilisateur ou envoyer un chemin arbitraire venant du navigateur.

### 5.3 Enregistrement réel

`startRecording()` :

- travaille dans le répertoire privé de la session ;
- refuse une capture si moins de 40 Mo sont disponibles ;
- active l’audio si la permission microphone est accordée ;
- crée un `FileOutputOptions` vers un vrai MP4 ;
- applique une marge de chauffe de 250 ms ;
- arrête la prise à la durée du guide ;
- possède un watchdog de sécurité à `targetMs + 3500 ms` ;
- supprime le fichier si la prise est annulée ou si CameraX renvoie une erreur.

À la finalisation, le code :

1. inspecte le conteneur avec `AndroidMediaExtractorProbe` ;
2. vérifie la présence d’une piste vidéo et ses dimensions ;
3. prend la durée `MediaExtractor` comme autorité, avec les statistiques CameraX en repli ;
4. calcule le SHA-256 ;
5. appelle `SceneCaptureValidator` ;
6. produit un `CapturedSceneTake` marqué `CaptureSource.CAMERAX_REAL`.

Une prise invalide est supprimée et l’utilisateur reçoit une demande de recommencer.

### 5.4 Contrat de validation d’une scène

`SceneCaptureValidator` est utilisé à plusieurs moments :

- à la finalisation CameraX ;
- à l’acceptation par le commerçant ;
- au pré-vol du moteur ;
- lors de la restauration d’une session.

Il vérifie notamment :

- fichier existant, lisible et non vide ;
- provenance caméra réelle en mode application ;
- SHA-256 présent ;
- piste vidéo exploitable ;
- durée positive ;
- résolution minimale 480 × 720 ;
- orientation portrait effective ;
- rotation multiple de 90 degrés ;
- ratio portrait compris entre 0,52 et 0,60 ;
- durée minimale du gabarit, sauf queue gelée explicitement autorisée.

Le même contrat doit rester utilisé pour les huit gabarits. Il ne faut pas créer huit variantes CameraX.

## 6. Progression séquentielle, revue et refaire

`CaptureProgressionStateMachine` dans `AppCaptureContract.kt` impose :

```text
S1 → acceptation → S2 → acceptation → S3 → acceptation → S4
```

Ses invariants sont :

- S1 peut être ouverte directement ;
- S2 ne peut pas être ouverte avant l’acceptation de S1 ;
- une prise terminée est d’abord `pending`, non acceptée ;
- le montage ne peut utiliser que des prises acceptées ;
- `REFAIRE` supprime uniquement la scène ciblée ;
- les autres scènes validées restent conservées ;
- les réponses du formulaire, le `creationId` et la session restent les mêmes ;
- une prise synthétique est refusée en `REAL_APPLICATION` ;
- une scène restaurée est revalidée avant de redevenir utilisable.

`VitrineMediaPlayer` lit :

- la prise courante dans la revue ;
- le film final dans la prévisualisation finale.

Il utilise ExoPlayer/Media3 sur un `TextureView`, et non un lecteur HTML qui ferait croire que le fichier est validé.

## 7. Isolation de session et reprise

`SessionLifecycleManager` est une partie obligatoire du parcours caméra, pas une simple persistance UI.

Pour chaque création, il crée :

```text
filesDir/sessions_tmp/<creation_id>/captures/
```

Il conserve :

```text
creation_id
s réponses du formulaire
les prises validées
les dimensions et rotations
les SHA-256
le statut de session
```

Les états sont :

```text
DRAFT
RECORDING
READY_FOR_RENDER
RENDERING
FAILED_PRESERVED
COMPLETED_CLEANED
```

En cas d’échec de rendu :

- le `creation_id` reste le même ;
- les quatre prises déjà enregistrées restent disponibles ;
- les réponses restent disponibles ;
- l’utilisateur peut relancer le montage.

Après rendu Media3 réussi, vérification du MP4 et sauvegarde permanente :

- le MP4 final est conservé ;
- les rushes temporaires S1 à S4 sont supprimés ;
- la session est marquée fermée ;
- les hashes consommés sont mémorisés ;
- une nouvelle création reçoit un nouvel UUID.

La reprise ne doit jamais restaurer un chemin extérieur à la session, une session déjà fermée ou un hash consommé.

## 8. Passage exact caméra → moteur

Le pont interne est le suivant.

### 8.1 `CapturedSceneTake`

Produit par CameraX :

```text
sceneIndex
sceneId
filePath
 durationUs
width
height
rotation
audioPresent
sha256
source = CAMERAX_REAL
validatedByMerchant
recordedAtEpochMs
```

### 8.2 `RealSessionGuard`

Avant le moteur, `RealSessionGuard.verifyAndBuildDescriptors()` :

1. valide les réponses contre le formulaire du package ;
2. compare les IDs de scènes du package ;
3. exige exactement les scènes attendues ;
4. refuse toute source différente de `CAMERAX_REAL` ;
5. exige l’acceptation commerçant ;
6. vérifie que les fichiers appartiennent à la session ;
7. refuse les fichiers ou chemins dupliqués ;
8. refuse les SHA-256 absents ou dupliqués ;
9. réexécute `SceneCaptureValidator` ;
10. produit les `SceneCaptureDescriptor` ordonnés selon la partition du package.

### 8.3 `TemplateJobAssembler`

`TemplateJobAssembler.assemble()` reçoit :

```text
LoadedTemplatePackage
sessionId
réponses du commerçant
SceneCaptureDescriptor[]
outputDir
rotationDbFile
visitedScreens
```

Il produit simultanément :

```text
job.json
GuidedCaptureSession
RenderRequest
```

Les réponses ne sont pas inventées et les clés inconnues sont rejetées lorsque le schéma du package l’interdit. Les captures sont converties en `CaptureClip` avec fichier, SHA, validation et session.

## 9. Ce que fait réellement le moteur

Le module exact de référence est :

```text
vitrine-render-engine/
```

Les points d’entrée principaux du commit `781b3b2` sont :

```text
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/RenderRequest.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/PreFlightValidator.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/TimelineEngine.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/PostRenderVerifier.kt
```

### 9.1 Chargement et intégrité du package

`TemplatePackageLoader` importe chaque ZIP dans un stockage versionné :

```text
<filesDir>/template_packages/<templateId>/<version>/
```

Il vérifie notamment :

- `MANIFEST.json` ;
- les tailles ;
- les SHA-256 ;
- la cohérence ID/version ;
- la partition de rendu ;
- le profil audio ;
- le formulaire ;
- le schéma formulaire ;
- le guide de capture ;
- l’égalité entre scènes de la partition et scènes du guide ;
- le schéma de RenderJob ;
- les polices et leurs hashes ;
- les fichiers audio et leurs hashes.

Le moteur n’a donc pas besoin de constantes Commerce T1, T2, T3, T4 ou Restauration codées dans ses algorithmes. Il lit les contrats du package.

### 9.2 Pré-vol

`PreFlightValidator` refuse avant encodage :

- capture non validée ;
- capture appartenant à une autre session ;
- chemin hors répertoire de session ;
- fichier absent ou vide ;
- fichier réutilisé ;
- hash réutilisé ou incohérent ;
- conteneur vidéo invalide ;
- durée insuffisante ;
- espace libre insuffisant ;
- manifeste altéré ;
- chemin de ressource dangereux ;
- capacité codec non disponible.

Le `runId` est calculé à partir du gabarit, de la version, des réponses et des hashes des prises. Cela rend la session traçable sans envoyer les données du commerçant à un service distant.

### 9.3 Construction Media3

`Media3RenderPipeline.execute()` :

1. crée un `EditedMediaItem` pour chaque plan de prise ;
2. lit chaque fichier caméra avec `Uri.fromFile(cap.file)` ;
3. applique les fenêtres de clipping déclarées par la partition ;
4. applique `SpeedChangeEffect` si le plan le demande ;
5. conserve ou retire l’audio de la prise selon le contrat ;
6. assemble un `EditedMediaItemSequence` ;
7. applique les effets GL de scène ;
8. applique les overlays temporels ;
9. applique les textes déclaratifs ;
10. prépare le mixage audio ;
11. lance `Transformer` ;
12. encode en H.264/AAC ;
13. expose une progression de 0 à 99 pendant l’export ;
14. permet l’annulation.

La référence ne rend pas un MP4 à partir de posters ou de captures synthétiques. Les sources du montage sont les quatre fichiers MP4 issus de CameraX et validés au pré-vol.

### 9.4 Sortie et post-vérification

Après l’export temporaire :

```text
.vitrine_work_<uuid>/export_tmp.mp4
```

`PostRenderVerifier` vérifie :

- fichier présent et non vide ;
- piste vidéo ;
- piste audio ;
- AAC à 48 kHz, stéréo ;
- dimensions attendues ;
- durée dans la tolérance ;
- SHA-256 du MP4 final.

Le fichier est ensuite finalisé atomiquement sous :

```text
<outputDir>/Film.mp4
```

Le moteur écrit aussi :

```text
resultat.json
controle.json
CREDITS.txt       (si un crédit musical est présent)
erreur.json       (en cas d’échec)
erreur_detail.json
```

## 10. Adaptation à la maquette actuelle : frontière autorisée

La maquette actuelle possède ses propres écrans de :

- chargement ;
- création du montage ;
- pourcentage/progression ;
- résultat et prévisualisation ;
- partage et sauvegarde.

Ces écrans ne doivent pas être remplacés par les overlays visuels de l’ancienne `MainActivity` de référence.

La frontière autorisée est le bridge V17 actuel :

```text
vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js
```

et son dispatcher natif :

```text
MainActivity.processHostRequest()
MainActivity.processHostCameraRequest()
MainActivity.processHostRenderRequest()
MainActivity.sendHostCaptureResponse()
MainActivity.sendHostRenderProgress()
MainActivity.sendHostRenderReady()
MainActivity.sendHostRenderError()
```

Le protocole actuel est :

```json
{
  "version": 1,
  "action": "camera.open | render.prepare | share.whatsapp | export.save | payment.request",
  "payload": { "requestId": "..." }
}
```

### 10.1 Caméra côté maquette

La maquette émet :

```text
camera.open
```

avec au minimum :

```text
requestId
creationId
scene = 1..4
secteur / format / spécialité
réponses
langue
```

Le native doit rester l’unique autorité pour :

- la session ;
- l’ordre des scènes ;
- les fichiers ;
- les URI ;
- l’acceptation ;
- les hashes ;
- la disponibilité du montage.

La page Web ne doit jamais fournir au moteur une URL vidéo arbitraire.

### 10.2 Progression du montage

Le moteur utilise ses propres étapes techniques. La maquette reçoit uniquement des états métier :

```text
pending
rendering + progress 0..99
ready
error
```

Le texte visible doit rester celui de la maquette. L’adaptateur peut traduire :

```text
PREFLIGHT       → Préparation de tes scènes
AUDIO_DECODE    → Préparation de la bande-son
VIDEO_RENDER    → Création de ta vidéo
POST_VERIFY     → Vérification finale
FINALIZE        → Dernières finitions
```

Les codes techniques, la classe d’exception et la chaîne de cause restent dans Logcat/les rapports, pas dans l’interface commerçant.

### 10.3 Prévisualisation finale

Après `PostRenderVerifier` :

1. le native vérifie encore le fichier ;
2. il crée une URI `content://` via `FileProvider` ;
3. il calcule un identifiant de résultat lié à la session ;
4. il envoie `receiveRender` avec `renderStatus=ready` ;
5. la maquette ouvre son écran de résultat existant ;
6. le lecteur reçoit l’URI autorisée ;
7. les boutons Share/Save réutilisent `share.whatsapp` et `export.save`.

Le callback ne doit pas envoyer un chemin fichier absolu à la WebView et ne doit pas exposer le répertoire privé complet.

## 11. Ce qu’il faut copier intact et ce qui peut être un adaptateur

### À garder intact depuis `781b3b2`

- `CameraXSceneRecorder` ;
- `RecordingCountdown` ;
- les contrats de capture ;
- `SceneCaptureValidator` ;
- `CaptureDurationPolicy` ;
- `CaptureProgressionStateMachine` ;
- `RealSessionGuard` ;
- `SessionLifecycleManager` de la référence si l’objectif est la fidélité exacte ;
- `TemplatePackageLoader` ;
- `TemplateJobAssembler` ;
- `PreFlightValidator` ;
- `VitrineRenderEngine` ;
- `Media3RenderPipeline` ;
- `PostRenderVerifier` ;
- les classes audio, timeline, effets GL et export ;
- les huit ZIP de référence ;
- les manifestes, polices, catalogues et vaults associés.

### À adapter à la maquette

- le mapping de routes Web vers `camera.open` ;
- les IDs de formulaire vers les clés de package, uniquement dans un mapper à la frontière ;
- le mapping de `requestId` et `creationId` ;
- le retour CameraX vers l’écran de revue de la maquette ;
- le retour de progression vers l’écran de chargement actuel ;
- le retour `Film.mp4` vers la prévisualisation actuelle ;
- les boutons Share/Save vers les opérations natives existantes ;
- les libellés commerciaux et l’i18n.

### À ne pas adapter

- la durée contractuelle d’une scène ;
- les fenêtres de clipping ;
- les vitesses ;
- les transitions ;
- les positions de textes ;
- les profils audio ;
- les hashes ;
- les chemins des packages ;
- les règles d’acceptation CameraX ;
- les règles de session ;
- les seuils de pré-vol ;
- le pipeline Media3 ;
- les effets graphiques du moteur.

## 12. Règle de non-mélange des versions

La chirurgie échoue si l’on mélange silencieusement :

```text
moteur 781b3b2
+ packages HEAD
+ MainActivity V17
+ contrats audio postérieurs
+ tests d’une autre génération
```

Le choix doit être explicite :

```text
A. baseline exacte 781b3b2 protégée
   + adaptateur V17 à la frontière
```

ou :

```text
B. moteur HEAD postérieur
   + packages/contrats postérieurs compatibles
```

Mais B ne peut pas être présenté comme le code exact de l’APK originale. Pour la mission demandée, le choix correct est A.

## 13. Procédure de chirurgie recommandée

### Phase 1 — gel de la référence

1. Utiliser `781b3b2667ae18704f0f1ceaa3ceb06646556b37` comme parent de référence.
2. Vérifier les SHA des huit ZIP.
3. Vérifier les SHA des fichiers natifs essentiels.
4. Conserver une liste des fichiers protégés.
5. Ne pas reconstruire les ZIP avec les scripts de génération.

### Phase 2 — gel du moteur

1. Prendre le module moteur exact du commit de référence.
2. Ne pas y ajouter de logique V17.
3. Ne pas y ajouter de logique d’écran.
4. Ne pas modifier les contrats pour accommoder un mauvais mapping Web.
5. Si un champ de la maquette ne correspond pas, corriger uniquement le mapper à la frontière.

### Phase 3 — conservation du chemin caméra

1. Garder `CameraXSceneRecorder` tel quel.
2. Garder `SessionLifecycleManager` et la machine séquentielle de la référence.
3. Garder la revue ExoPlayer et les transitions accepter/refaire.
4. Brancher le bridge V17 sur `openSceneCamera`, `completeHostCapture` et les callbacks corrélés.
5. Interdire tout second chemin de capture dans la WebView.

### Phase 4 — raccordement du formulaire

1. Le bridge collecte les réponses visibles.
2. Un adaptateur les mappe vers les clés du package choisi.
3. `TemplateJobAssembler.validateResponses()` reste l’autorité finale.
4. Une réponse manquante provoque une erreur de contrat, pas une valeur inventée.

### Phase 5 — raccordement du rendu

1. Le bridge émet `render.prepare` après les quatre acceptations natives.
2. `MainActivity` compare les quatre `videoId` à ceux de la session native.
3. Le moteur reçoit des `SceneCaptureDescriptor` issus des fichiers CameraX réels.
4. L’écran de chargement reçoit uniquement la progression traduite.
5. L’écran de résultat reçoit uniquement l’URI `FileProvider`, l’identité vidéo et les métadonnées vérifiées.

### Phase 6 — validation

1. Tests JVM des contrats et packages.
2. Build APK CI avec le commit verrouillé.
3. Test instrumenté CameraX/WebView/Media3.
4. Test de reprise après interruption.
5. Test des quatre scènes pour Commerce et Restauration.
6. Test de `REFAIRE` sur chaque scène.
7. Test de session échouée puis relance.
8. Test du MP4 final avec `MediaExtractor`.
9. Test physique sur appareil réel.

Un test navigateur ou un rendu Python ne remplace aucune des étapes 3 à 9.

## 14. Preuves à produire pour déclarer la mission terminée

### Preuve source

```text
commit exact de référence
hash des fichiers protégés
hash des huit ZIP
liste des fichiers adaptateurs modifiés
```

### Preuve caméra

```text
permissions accordées
CameraX bind réussi
quatre fichiers MP4 distincts
quatre SHA distincts
dimensions et rotations valides
acceptation/reprise/refaire
```

### Preuve moteur

```text
TemplatePackageLoader PASS
TemplateJobAssembler PASS
PreFlightValidator PASS
Media3 Transformer terminé
PostRenderVerifier PASS
Film.mp4 présent
piste vidéo et piste audio valides
dimensions/durée conformes
```

### Preuve maquette

```text
camera.open corrélé
receiveCapture corrélé
render.prepare corrélé
progression monotone 0..99
receiveRender ready
prévisualisation du MP4 réel
share/save avec videoId vérifié
```

### Qualification honnête

Le run `47350885412` a prouvé la compilation, les tests JVM, la signature et les audits. Son job émulateur a échoué. La prochaine intégration doit donc produire une preuve Android instrumentée ou physique distincte avant d’affirmer que le parcours complet fonctionne sur appareil.

## 15. Instruction finale à transmettre à l’ingénieur

> Prends le moteur et le parcours caméra du commit `781b3b2667ae18704f0f1ceaa3ceb06646556b37` comme une baseline protégée. Ne le régénère pas, ne le simplifie pas et ne le réécris pas à partir de la maquette ou de l’APK. Reprends intactes la chaîne CameraX, la session, la validation des captures, le passage `CapturedSceneTake → SceneCaptureDescriptor → RenderRequest`, le chargement des packages, le pré-vol, Media3 Transformer, le mixage audio et la post-vérification MP4. Ne modifie ni le moteur, ni ses contrats, ni les huit packages, ni les catalogues audio, ni les assets protégés. Fais uniquement l’adaptation à la frontière : mapper les intentions de la maquette vers `camera.open` et `render.prepare`, renvoyer les callbacks corrélés, traduire la progression dans nos écrans de chargement/création, puis donner l’URI du MP4 vérifié à notre propre écran de prévisualisation. Aucun faux MP4, aucune vidéo de démonstration comme prise utilisateur, aucune URL Web arbitraire et aucune régénération Python ne sont acceptables. Si un élément de la maquette ne correspond pas au contrat du moteur, on adapte l’adaptateur — on ne casse pas le moteur pour faire passer l’écran.

## 16. État après l’audit et la chirurgie de frontière

La provenance de référence reste inchangée : `781b3b2667ae18704f0f1ceaa3ceb06646556b37` → run `47350885412` → artefact `release-apk-transfer` → SHA-256 APK `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78`.

La seule production modifiée après cet audit est l’adaptateur :

```text
vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js
```

La correction reste à la frontière :

- `receiveCapture` conserve une prise **provisoire** ; elle ne l’ajoute plus aux prises validées ;
- la promotion vers une prise acceptée interroge `hasValidatedScene` / `isAllScenesValidated` du natif ;
- `render.prepare` ne part qu’après quatre validations natives et ne contient que les `videoId` acceptés ;
- les corrélations `creationId`, `scene`, `requestId` et `operationId` sont contrôlées côté callbacks ;
- les prises acceptées/provisoires, les demandes caméra et les demandes de rendu sont conservées entre documents WebView, sans fabriquer de média ;
- la reprise accepte un ensemble natif validé non contigu après une reprise ciblée, tout en gardant l’autorité de session native ;
- les erreurs de rendu exposées au résultat sont commerciales et génériques ; les diagnostics restent natifs.

Les tests Node/jsdom mis à jour sont des contrats de source et des simulations, pas une preuve Android :

```text
node --check vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js     PASS
npm run test:v17-phase1                                                           PASS
npm run test:v17-remediation                                                      PASS
npm run test:v17-visibility                                                       PASS
node tools/test_v17_phase2.js                                                     PASS
```

Aucun build Gradle, APK, CameraX, WebView Android, revue native, Media3, export, partage ou geste Android n’a été exécuté dans cette chirurgie. Le verdict runtime demeure donc `ANDROID_DEVICE_UNPROVEN`; la correction de la fenêtre de coordination native avant le premier JavaScript n’est pas déclarée résolue.
