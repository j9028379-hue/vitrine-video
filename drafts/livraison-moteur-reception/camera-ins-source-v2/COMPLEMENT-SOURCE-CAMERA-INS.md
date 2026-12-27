# COMPLÉMENT — piocher la caméra INS directement à la source (liens + carte complète)

**Complète :** INSTRUCTION-LOT-3 (§A). **Pour :** l'agent qui greffe. **Date :** 26/12/2026.
Tout ce qui suit est OBSERVÉ dans le code de l'APK originale. Le moteur reste gelé (SHA `ee7799c1…30488f`).

---

## 1. LES SOURCES — trois façons d'y accéder (de la plus rapide à la plus complète)

| Source | Accès | Remarque |
|---|---|---|
| **1. Sources déjà dans ta possession** | `LIVRAISON-MOTEUR.zip` → `moteur/sources-reference/com/vitrinevideo/app/MainActivity.java` (3549 lignes, déjà décompilé) | ⚠️ 2 méthodes y sont des STUBS jadx : `getSceneGuideSpec` (l.1698) et `startFreshSession` (l.2835) — pour celles-là, utilise la source 3 (API moteur) — voir §4 |
| **2. L'APK originale — lien public Drive** | **https://drive.google.com/file/d/1-7c25Y99R_qOba-gJme2b5Nb3aymGH8N/view?usp=drivesdk** (actif, vérifié ; direct : `https://drive.google.com/uc?id=1-7c25Y99R_qOba-gJme2b5Nb3aymGH8N&export=download`) — MD5 `2d795e0527c7612fd9aeb7b08d525b2c` | décompilation : `JAVA_OPTS="-Xmx1200m" ./bin/jadx -d src-originale VitrineVideo-APK-ORIGINALE-reference.apk` — les n° de lignes peuvent différer de ±20 selon la version jadx : **utilise les RACCOURCIS GREP du §3, pas seulement les n°** |
| **3. La référence binaire complète** | `LIVRAISON-MOTEUR.zip` → `moteur/vitrine-app-reference.jar` (121 classes, bytecode complet) | pour VÉRIFIER tout ce que les sources ont de douteux : `javap -c -p -cp vitrine-app-reference.jar com.vitrinevideo.app.MainActivity` |

## 2. L'ARCHITECTURE — comment l'écran caméra s'insère dans l'app originale

```
MainActivity (ancienne app)
 └─ rootContainer (FrameLayout)
     ├─ webView            ← la maquette (comme la nouvelle app)
     └─ OVERLAYS natifs superposés, un seul visible à la fois (machine à états) :
         CAMERA  → REVIEW  → RENDERING  → FINAL_PLAYER
```

Flux exact : `openSceneCamera(index)` → `showOverlay(CAMERA)` → `bindCameraPreview()` → clic bouton
`onCameraActionClick()` → `beginCameraRecording()` (countdown 3-2-1 → startRecording) →
`onRecordingFinished` → `openSceneReview(index)` → écran REVIEW (relecture, son, ⏸/▶) →
`onAcceptCurrentScene` / `onRetakeCurrentScene` → scène suivante ou montage.

**Ton intégration** : garde ton shell `CaptureActivity` + ton backend (`CaptureStore`,
`PackContract`, `CreditLedger`, `finishWithTake`) et COPIE LES MÉTHODES ORIGINALES (§3) dedans.
Ne copie PAS le lanceur de rendu original (`launchRealMontageRender`) : ton `startRender` déjà
vérifié reste le chemin vers le moteur.

## 3. LA CARTE COMPLÈTE — méthodes à copier (raccourcis grep valables quel que soit jadx)

```bash
# Dans MainActivity.java décompilé :
grep -n 'CAMÉRA PRÊTE\|buildCameraOverlay\|beginCameraRecording\|Micro ouvert\|OverlayState\|showOverlay\|pillDrawable' src-originale/.../MainActivity.java
```

| Méthode | Ligne (référence) | Rôle | Action |
|---|---|---|---|
| `enum OverlayState` | 206–211 | NONE/CAMERA/REVIEW/RENDERING/FINAL_PLAYER | **PRENDRE** |
| `buildCameraOverlay()` | 590 → ~850 | tout l'écran caméra : fond `#050505`, bouton `←`, badge « Scène x / 4 », pill « CAMÉRA PRÊTE » `#2D3347`, consigne (texte DU PACK), cadre preview pill `#0B0B10` bordure `#33FFFFFF` r18, chip « 9:16 · Micro ouvert » pill `#80000000`, chrono « 00:00 / 00:0X », **bouton orange `#FF5F00`**, + **panneau permissions intégré** (`camPermissionPanel/Msg/AllowBtn/BackBtn` avec le texte original « Les autorisations caméra et microphone sont obligatoires pour filmer tes 4 scènes. Aucune vidéo simulée ne sera utilisée. ») | **PRENDRE** + les champs `cam*` |
| `buildReviewOverlay()` | 851 → ~1697 | écran de relecture : `rev*` (TextureView, SeekBar, temps, 🔊 son, ⏸/▶, note de validation, REFAIRE, SUIVANT) | **PRENDRE** + les champs `rev*` |
| `dp(int)` | 386 | helper | **PRENDRE** |
| `pillDrawable(fill, stroke, radius)` | 406 | helper des pills | **PRENDRE** |
| `fr()` | 382 | FR/EN | **PRENDRE** (ou brancher sur ta langue) |
| `responsivePlayerDimensions()` | ~387-405 | dimensions du cadre selon écran | **PRENDRE** |
| `showOverlay(target)` | 1706 | afficher/masquer les overlays | **PRENDRE/ADAPTER** |
| `openSceneCamera(int)` | 1738 | entrée caméra + initialisation des textes | **PRENDRE** |
| `bindCameraPreview()` | 1861 | badge scène, chrono init (durée du pack), « CAMÉRA PRÊTE », lancement du bind | **PRENDRE** |
| `onCameraActionClick()` | 2006 | le bouton : permission ? countdown ? enregistrer ? | **PRENDRE** |
| `beginCameraRecording()` | 2067 | « ● ON FILME / ● FILMING », « ANNULER LA PRISE / CANCEL TAKE », startRecording + callback | **PRENDRE** |
| `handleCameraBackClick()` | 2223 | retour caméra propre (annule prise en cours) | **PRENDRE** |
| `showPermissionError(String)` | 2286 | panneau permissions | **PRENDRE** |
| `showCameraFailurePanel(String)` | 2338 | panneau d'échec caméra dans l'écran | **PRENDRE** |
| `openSceneReview(int)` | 2406 | passage à la relecture | **PRENDRE** |
| `toggleReviewPlayPause()` / `handleReviewBack()` / `onRetakeCurrentScene()` / `onAcceptCurrentScene()` / `returnToSceneGuide(int)` | 2415 / 2425 / 2436 / 2455 / 2507 | le flux de revue | **PRENDRE** |
| `launchRealMontageRender`, `merchantRenderStage`, `showRenderError`, `showFinalPlayer`, `shareFinalMp4`, `buildRenderOverlay`, `buildFinalOverlay` | — | écrans rendu/final NATIFS | **LAISSER** — dans la nouvelle app, chargement + résultat = écrans WEB (`vitrineLoading.setProgress`, `vitrineResultat.setRenderResult`) |
| `setupWebView`, `preloadTemplatePackage`, `pushSavedResponsesToWeb`, `setupBackNavigation`, `pushGuideAudioStateToWeb`, `startFreshSession`, `VitrineJsBridge` | — | couche WebView de l'ancienne app | **LAISSER** (ton backend delivery l'a remplacée) |

Champs `cam*`/`rev*` à reporter tels quels (liste extraite de l'APK) :
`camRootCol, camPreviewView, camSceneBadge, camPromptText, camTimerText, camProgressBar,
camRecIndicator, camActionBtn, camBackBtn, camPermissionPanel, camPermissionMsg,
camPermissionAllowBtn, camPermissionBackBtn, revHeaderTitle, revHeaderBadge, revMainTitle,
revSummaryText, revTextureView, revCenterPlayBtn, revSeekBar, revTimeText, revSoundBtn,
revPauseBtn, revValidationNote, revRedoBtn, revNextBtn`.

## 4. LA SOURCE DES TEXTES — le pack fournit TOUT via l'API moteur (n'invente rien, n'installe rien en dur)

L'écran original affiche les textes **du pack**, lus par l'API publique du jar moteur. Tu appelles
le même API (classe du jar `vitrine-engine.jar`, déjà dans ta build) :

```java
// Charger le pack (une fois par gabarit) :
LoadedTemplatePackage pkg = TemplatePackageLoader.INSTANCE.importZip(
        fichierZipDuPack, dossierExtraction, dossierCache);            // [OBS javap]
// Les 4 guides de scène :
List<SceneCaptureGuideSpec> guides = pkg.getCaptureGuides();          // [OBS javap]
SceneCaptureGuideSpec s = guides.get(index);                          // index 0..3
```

| Ce que l'écran affiche | Le getter exact du jar [OBS] |
|---|---|
| Titre de consigne (« FILME TON PRODUIT ») | `s.getTitle()` / `s.getFilmingInstruction()` / `s.getOnScreenPrompt()` |
| Chip « 9:16 · **Micro ouvert** » | Badge local fixe dans `buildCameraOverlay()` ; il n'est ni conditionné à `getMicrophoneActive()` ni traduit selon le pack dans la référence |
| Chrono « 00:00 / 00:0X » + durée d'arrêt auto | `s.getDurationSec()` |
| Bouton de revue + consigne de revue | `s.getReviewButtonLabel()` / `s.getReviewInstruction()` |
| Contenu du guide (si tu veux l'afficher) | `s.getWhatToFilm()`, `s.getThingsToFilm()`, `s.getThingsToAvoid()`, `s.getExampleSpeech()`, `s.getSpokenGuidance()` |
| Numéro de scène | `s.getSceneNumber()` / `s.getSceneId()` |

Ainsi le libellé change automatiquement selon le pack (commerce/resto, scène 1..4) — exactement
comme l'original. C'est aussi LA réponse au stub `getSceneGuideSpec` : **ne copie pas le stub,**
appelle `pkg.getCaptureGuides()`.

## 5. Si un détail te manque

Ouvre la référence binaire (source 3) : `javap -c -p -cp vitrine-app-reference.jar
com.vitrinevideo.app.MainActivity` — chaque méthode y est complète (notamment `getSceneGuideSpec`
et `startFreshSession`, seuls stubs des sources). Rien d'autre ne peut manquer : la liste des
méthodes et champs de l'overlay est complète dans ce document (extraite de l'annotation de l'APK).

**En une ligne : source 1 pour lire, source 2 si tu veux décompiler toi-même, source 3 pour
vérifier ; copie les méthodes du tableau §3, branche les textes via `pkg.getCaptureGuides()`
(§4), laisse la couche WebView et le lanceur de rendu — ton backend delivery ne change pas.**
