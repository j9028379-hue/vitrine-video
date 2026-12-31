# 03 — Matrice globale des transitions

**Périmètre :** les 17 événements de RESTAURATION-T3 (référence créative du fondateur), confrontés au JSON maître du package, au parseur, au modèle, à l'évaluateur et au shader/overlay réels du moteur à `8aca7fd`. Les autres packages sont résumés en fin de document (détail individuel : doc 02). Recherche externe consultée le **30/12/2026** (sources en §5) ; aucune ressource propriétaire ni code tiers n'est repris.

## 1. Niveaux de preuve utilisés dans cette matrice (et dans tout le dossier)

| Niveau | Signification | Preuve exigée |
|---|---|---|
| 1 | Déclaré | Présent dans le JSON du package |
| 2 | Parsé | Lu par l'interpréteur dans le modèle |
| 3 | Planifié | Présent dans le `RenderPlan` (frames résolues, poignées/gels appliqués) |
| 4 | Évalué JVM | Progression/aléatoire déterministe testé sur JVM (tests unitaires) |
| 5 | Shader/overlay | Code GPU ou overlay Canvas implémenté dans le moteur |
| 6 | Pixels | Image rendue vérifiée (capture frame par frame sur appareil/émulateur) |
| 7 | Mesuré | Coût temps/mémoire/batterie mesuré sur téléphone réel |
| 8 | Approuvé | Validation explicite du fondateur sur le rendu |

Règle héritée des missions précédentes : **on ne déclare jamais un niveau non démontré**. À ce jour, aucun effet de cette matrice ne dépasse le niveau 5 dans le sandbox (pas d'appareil) ; le niveau 6 est une preuve « fondateur/téléphone ».

## 2. Les 17 événements T3 — relevé exact du JSON maître

Source : `RESTAURATION-T3-1.0.0/contracts/reverse-engineering/T3_TRANSITIONS_30S.json` (schéma `1.1.0-owner-corrected`).

- `approval_state.transition_timeline_approved = false` — **vérifié dans le fichier**. Les références et les questions capture/12 écrans sont approuvées (`references_selected=true`, `questions_capture_and_12_screens_approved=true`), la timeline numérique ne l'est pas.
- `truth_model` du contrat : `OBSERVED` (famille/variante/fenêtre visibles dans les aperçus), `ADAPTED` (placement narratif retenu pour les 4 prises T3), `ENGINE_DECISION` (valeur numérique candidate, « pas une mesure exacte de CapCut »).
- Format : portrait 9:16, 720×1280 contractuel, 30 fps, **900 frames**, frontières de scènes `[0, 180, 420, 630, 900]` (6 s / 8 s / 7 s / 9 s).
- Intervalles stables de prise documentés (ex. S1 : [36,77] et [87,170] ; S2 : [180,223], [226,251], [264,302], [313,343], [354,373], [384,407]…) : les fenêtres d'effets ci-dessous habitent les **jointures**, jamais le cœur stable d'une prise.

| Év. | Transition | Frames (inclusif) | Durée | Scène | Famille moteur candidate | Preuve actuelle | Nature |
|---|---|---|---|---|---|---|---|
| E01 | `R4_TILED_GRID_INTRO` | 0–17 | 18 f | S1 | Mode 18 (tuiles 3×4, stagger 1 f, scale 1.22→1.0) | 1–5 (test JVM de progression) | Créatif fondateur + numérique moteur |
| E02 | `R2_GEOMETRIC_ARROW_MASK` | 18–35 | 18 f | S1 | Masque géométrique (ruban `#F3D77B`) | 1–3 | Numérique non approuvé |
| E03 | `R2_RADIAL_ZOOM` | 78–86 | 9 f | S1 | Zoom radial | 1–3 | Numérique non approuvé |
| E04 | `R4_ORANGE_FLASH` | 171–179 | 9 f | S1→S2 | Flash `#F06B2D` + bloom `#FFF5DB` | 1–3 | Numérique non approuvé |
| E05 | `R2_HARD_ACTION_MATCH_CUT` | 224–225 | 2 f | S2 | Coupe franche sur action | 1–3 (supportée) | Supportée nativement |
| E06 | `R2_SELECTIVE_COLOR_REVEAL` | 252–263 | 12 f | S2 | Révélation couleur sélective (`#F47A24`) | 1–3 | Numérique non approuvé |
| E07 | `R2_FLASH_TRANSITION` | 303–312 | 10 f | S2 | Flash court | 1–3 | Numérique non approuvé |
| E08 | `R4_SOFT_OVERLAY_BLEND` | 344–353 | 10 f | S2 | Fondu doux superposé | 1–3 | Numérique non approuvé |
| E09 | `R2_FLASH_TRANSITION` | 374–383 | 10 f | S2 | Flash court (2ᵉ occurrence) | 1–3 | Numérique non approuvé |
| E10 | `R4_KALEIDOSCOPE_MOSAIC` | 408–419 | 12 f | S2→S3 | Mosaïque kaléidoscopique | 1–3 | Numérique non approuvé |
| E11 | `R2_MULTI_PANEL_SPLIT` | 453–466 | 14 f | S3 | Multi-panneaux | Mode 19 (5 panneaux, gap 6, bordure 3 `#F7E9CF`, f0–13) : 1–5 | **Famille très appréciée du fondateur** |
| E12 | `R4_ROTATING_MASK` | 540–551 | 12 f | S3 | Masque rotatif | 1–3 | Numérique non approuvé |
| E13 | `R4_RADIAL_BLUR` | 617–629 | 13 f | S3→S4 | Flou radial | 1–3 (coût P2, doc 07) | Numérique non approuvé |
| E14 | `R4_WHIP_ZOOM` | 699–710 | 12 f | S4 | Whip + zoom | 1–3 | Numérique non approuvé |
| E15 | `R4_MULTI_PANEL_MATCH_CUT` | 768–781 | 14 f | S4 | Multi-panneaux sur coupe | 1–3 | Numérique non approuvé |
| E16 | `R2_DIAGONAL_ROTATING_WIPE` | 824–840 | 17 f | S4 | Essuie-glace diagonal rotatif | 1–3 | Numérique non approuvé |
| E17 | `R4_BACKGROUND_FADE_TO_BLACK` | 885–899 | 15 f | S4 | **Assombrissement sélectif du fond uniquement** | 1–3 | **Interdiction fondateur : jamais un fondu noir intégral** |

16 familles distinctes pour 17 événements (`R2_FLASH_TRANSITION` apparaît deux fois, E07/E09).

### Contrat de fin de frame (E17) — relevé exact

`final_frame_contract` : frame 899 à 29,9667 s ; `background_may_dim=true` ; **`background_may_be_full_black=false`** ; `hero_subject_opacity=1.0` ; `cta_opacity=1.0` ; `whatsapp_opacity=1.0` ; champs dynamiques requis à la dernière frame : nom, produit, prix, whatsapp, quartier (accroche optionnelle).

**Contrainte technique assumée :** le moteur ne dispose pas de vraie segmentation sujet/premier plan. L'implémentation fidèle d'E17 ne peut donc pas être un « fond noir derrière le sujet » : c'est un **assombrissement global modulé** (voile dégradé + conservation des opacités CTA/WhatsApp/sujet à 1.0 via les overlays texte, qui sont dessinés après l'effet). Toute présentation qui promettrait une découpe du sujet serait fausse ; le doc 06 formalise cette limite et le fallback.

## 3. Qualité créative (fondateur) vs paramètres numériques (non approuvés)

Distinction fondatrice de toute la suite du projet :

- **Choisi par le fondateur** : les *familles* de transitions, leur ordre narratif, leur placement aux jointures de prises, les couleurs signature (ruban `#F3D77B`, flash `#F06B2D`, bloom `#FFF5DB`, accent `#F47A24`), et le refus des traits séparateurs visibles (`visible_separator_lines_rejected=true`).
- **Décisions moteur candidates non approuvées** (`ENGINE_DECISION`) : toutes les valeurs numériques (durées en frames, échelles, seuils de luminance, rayons de flou, nombres de tuiles/panneaux, easings). Le mode 19 illustre la limite : les **rectangles exacts des 5 panneaux ne sont pas déclarés** dans le contrat ; le moteur en a choisi (gap 6 px, bordure 3 px `#F7E9CF`). De même, les **décalages temporels entre tuiles du mode 18** ne sont pas échantillonnés par le contrat (stagger 1 f retenu par le moteur).
- **Mode 20** (luma 1→0,18, blur 0→7, f0–14) : aucune *matte* sujet n'existe dans le contrat ; il ne peut pas prétendre à une isolation du sujet.

Conséquence : la bibliothèque commune (doc 06) doit représenter ces valeurs comme des **paramètres de profil modifiables sans recompilation du moteur**, pour que l'approbation fondateur porte sur des rendus, pas sur du code figé.

## 4. État moteur réel par famille (à `8aca7fd`)

- **Implémentés au niveau shader (5)** : mode 18 (grille de tuiles), mode 19 (multi-panneaux), mode 20 (dégradé luminance/flou) — avec preuve JVM de progression (niveau 4) pour les suites de transitions R3. Hors ces trois modes, le moteur rend les coupes franches et les fondus de base ; les autres familles T3 sont **déclarées au plan (3)** mais sans shader dédié.
- **Écart G1 (RESTAURATION-T2)** : les 6 transitions `transition_moteur` déclarées sont ignorées par le rendu actuel — **5/6 rendues différemment** du contrat. C'est l'écart historique le plus grave du catalogue : il prouve qu'un contrat peut être « présent » sans être « rendu ». Le doc 08 prévoit le pilote `MDV2-RT2-DECLARE` pour combler cet écart sous profil explicite, jamais en correction silencieuse.
- **Garanties honnêtes** (remplaçant l'ancien « zéro noir par construction », retiré) : le moteur ne *crée* pas de noir ; les zones sombres source sont comparées à une référence ; la continuité entrante est assurée frame à frame ; la couverture complète (aucun trou) est prouvée par construction du plan.

## 5. Recherche externe (consultée le 30/12/2026) — constats et application

| Référence | URL exacte | Constat | Application VITRINE VIDÉO | Limite |
|---|---|---|---|---|
| Media3 `GlEffect` / `BaseGlShaderProgram` (Android Developers) | https://developer.android.com/reference/androidx/media3/effect/GlEffect | Interface usine `GlEffect.toGlShaderProgram()` ; effets custom via GLSL + `BaseGlShaderProgram` (pool de textures configurable) | Valide l'architecture actuelle (`VitrineSceneGlEffect`) et le futur registre d'effets (doc 06) | API documentée sur versions récentes : vérifier chaque symbole dans **1.5.1** (notre version épinglée) |
| Media3 `CanvasOverlay` / `BitmapOverlay` / `OverlayEffect` | https://developer.android.com/reference/androidx/media3/effect/CanvasOverlay | Overlays Canvas temps-marqué, FIFO ; `TimestampWrapper` borne les effets dans le temps | Base des fenêtres temporelles d'effets et de la typographie cinétique (doc 04) | Dessin Canvas par frame = coût CPU : bornes strictes (doc 07) |
| Media3 Transformer — `getProgress` / `PROGRESS_STATE_AVAILABLE` | https://developer.android.com/media/media3/transformer/getting-started | Progression interrogée par polling ; annulable ; pas d(exports concurrents sur une instance | Cadre de mesure des budgets (doc 07) : un export à la fois, progression honnête | La progression ne dit rien du coût GPU par effet |
| Android GPU Inspector — frame profiler & compteurs | https://developer.android.com/agi/frame-trace/frame-profiler ; https://developer.android.com/agi/sys-trace/counters | Compteurs Mali/PowerVR/Adreno, vues framebuffer/shader/textures ; profils OpenGL ES traduits via ANGLE | Protocole de preuve niveau 7 (doc 07) | Nécessite un téléphone réel : mesure physique en attente |
| Perfetto — sources GPU | https://perfetto.dev/docs/data-sources/gpu | `gpu.counters` / `gpu.renderstages` avec suffixes vendeur (`gpu.counters.adreno`…) | Corrélation CPU/GPU pendant un rendu complet | Les ID de compteurs sont spécifiques à chaque GPU |
| Whip pan (technique de montage) | https://zooop.ai/glossary/camera/whip-pan ; https://jargon-buster.sivaram.dev/motion-graphics-video/whip-pan-transition/ | Couper **au pic de flou**, même direction et même vitesse des deux côtés, shutter long | Spécification E14 `R4_WHIP_ZOOM` : flou directionnel symétrique, coupe au maximum de flou, jamais de frame nette à la jointure | La technique suppose une caméra réelle ; en synthèse, le flou directionnel doit être simulé (coût P2) |
| Flou radial / sampling radial (GLSL) | http://sunsetlakesoftware.com/2013/10/21/optimizing-gaussian-blurs-mobile-gpu ; https://salivity.github.io/glsl/article/glsl-god-rays-radial-blur-post-processing | Interpolation matérielle, poids pré-calculés, éviter les lectures dépendantes, astuce du downsample 4× (≈16× de pixels en moins) | Classe de coût P2 d'E13 et optimisation obligatoire avant tout pilote (doc 07) | Le downsample dégrade la netteté de chute : compromis créatif à valider |
| Révélation en tuiles échelonnées | https://assetsforwp.com/assets/mosaic-image-reveal/ | Paramètres : grille cols×rows, ordre (centre/bords/aléatoire/lecture), `scaleFrom`, durée par tuile, `stagger` | Paramétrage du mode 18 et d'E10 : ordre et stagger doivent devenir des paramètres de profil | Référence web/GSAP : transposition conceptuelle uniquement |
| Film burn / light leak en overlay | https://www.chipscat.com/en/blog/film-burn-transition/ ; https://adobebasics.com/products/free-film-burn-transitions | Pic de lumière exactement sur la coupe, mode Screen, durées 0,4–12,6 s | E04 (flash orange) et E07/E09 : le pic lumineux doit coïncider avec la coupe, jamais créer de frame blanche isolée | Références commerciales : principes retenus, aucun asset repris |

## 6. Synthèse pour les autres packages

Le détail par package est dans le doc 02 ; la lecture Motion commune est la suivante :

- **RESTAURATION-T5** : 3 transitions de 8 frames (swipe/whip à 176–183, 416–423, 616–623 env.) — cohérent contrat/moteur, candidate naturelle au whip documenté ci-dessus.
- **COMMERCE-T1** : 8 effets nommés en langue naturelle (« lamelles et cercle », « éclat coloré », « papier oblique »…) aux sorties 0–43, 85–97, 174–187, 300–316, 412–436, 513–543, 625–666, 879–899 frames — patrimoine créatif réel, mais vocabulaire non aligné sur les familles moteur : travail de mapping du doc 08.
- **RESTAURATION-T2** : 6 transitions déclarées ignorées (écart G1) — priorité de correction explicite.
- **COMMERCE-T3 / T4** : partitions à raccords/coupes — le Motion Design y est structurel (vague, liaisons, coupes sur image), pas shader.
- **BEAUTE** : coupes nommées du plan technique (`split_slide` 18 f, `iris_vert` 12 f, `cut_geste` 0 f…) — vocabulaire métier sain, à mapper sur les familles communes.
- **RESTAURATION-T1** : `effets=[]` mais 32 `visual_effects` (ZOOM 13, VEIL 11, BLURRED_OVERLAY 8) et 13 `source_effect_events` non parsés — le risque est l'inverse de G1 : du rendu sans déclaration d'événements.

**Règle d'or qui en découle :** toute transition future doit exister aux niveaux 1→5 *avant* d'être montrée au fondateur, et aucun niveau 6/7/8 ne peut être affirmé sans téléphone.
