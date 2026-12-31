# 06 — Architecture Motion Design cible

**Statut : conception uniquement.** Aucun des composants nouveaux décrits ici n'existe dans le code à `8aca7fd` ; aucun n'a été implémenté pendant cette mission. L'architecture cible réutilise les briques réelles du moteur (noms vérifiés dans le dépôt) et n'ajoute que le minimum nécessaire : un **registre d'effets + des profils par package**, pour obtenir une bibliothèque commune sans jamais copier RESTAURATION-T3 dans les huit autres gabarits.

## 1. Principes

1. **Bibliothèque commune, identité propre.** Les *familles* d'effets (tuiles, panneaux, flash, whip, masques, coupes) sont communes ; les *paramètres* (durées, couleurs, grilles, easings) vivent dans un **profil par package**. Interdit : neuf copies du shader T3.
2. **Rôles réutilisables, valeurs par profil.** Ex. T3 : ruban `#F3D77B`, flash `#F06B2D`, bloom `#FFF5DB`, accent `#F47A24` sont des *rôles* (`ribbon`, `flash`, `bloom`, `accent`) ; chaque package déclare ses propres valeurs dans son profil (BEAUTE : verts `#0B9466`/`#40D6A1` ; C-T4 : `#6C87FF`…). Le moteur ne contient aucune couleur de marque en dur.
3. **Fenêtres protégées.** Un effet ne peut exister que dans une fenêtre déclarée (événement du contrat ou jointure de scènes/plans du `RenderPlan`). Aucun texte n'est déplacé hors de sa fenêtre narrative (doc 04).
4. **Fallback déterministe, jamais de coupe sèche silencieuse.** Effet inconnu ou profil absent → comportement explicite auditable (coupe franche journalisée ou effet de repli nommé), sur le modèle du fail-fast de COMMERCE-T2.
5. **Preuve par niveaux.** Chaque effet porte son niveau de preuve courant (doc 03, niveaux 1–8) dans le registre ; un effet ne peut pas être « livré » au-delà de son niveau démontré.
6. **Contraintes héritées inchangées :** Media3 1.5.1/`RenderPlan`/durées/FPS/proportions/musiques/rotation/ZIP-JSON conservés ; pas de Lottie par défaut, pas de cloud, pas de dépendance lourde injustifiée, pas de bitmaps non bornés, pas de passe GPU sans budget (doc 07).

## 2. Chaîne cible (intégration dans l'existant)

```
Package ZIP (inchangé, protégé — doc 09)
  → TemplatePackageLoader (app, existant)
  → Interpréteurs existants :
      UniversalJsonInterpreter · ContratCandidatParser · PartitionV1Parser
      EvidenceMontageContractParser · BeautyT1PlanParser
  → Modèle (scènes/plans/effets/calques, existant)
  → MotionProfile du package  ★ NOUVEAU (déclaratif, livré avec le code,
      versionné, jamais dans le ZIP commerçant)
      · palette par rôles (valeurs hex du package)
      · mapping familles contrat → familles moteur (vocabulaires « plume/lever/vague »,
        coupes nommées Beauté, effets C-T1…) → TransitionSpec
      · stratégie de fin (gel / assombrissement / fermeture / fin S4)
      · budgets autorisés (classe P0/P1/P2 par effet — doc 07)
  → RenderPlan (TimelineEngine existant : frames, poignées, gels, ledger explicite)
  → Pré-validation (PreFlightValidator existant + contrôle Motion :
      fenêtre ∩ effet ∩ budget ; ledger complet calculé — doc 05)
  → VitrineRenderEngine → Media3RenderPipeline (Media3 1.5.1, existant)
      → VitrineSceneGlEffect (shader de scène existant ; modes 18/19/20 conservés,
         nouveaux modes ajoutés uniquement via TransitionGeometry/TransitionSpec)
      → Overlays temporels existants (VitrineTemporalFrameOverlay) pour voiles/fins
      → VitrineOverlayEffect texte :
          TextFieldResolver → TextMotionEvaluator (masques, cascades, settle — doc 04)
          → TypographyLegibilityPolicy (planchers) → TextOverlapRepair (anti-chevauchement)
  → MP4 (720×1280, 30 fps) → vérification post-rendu → rotation musicale
      (RotationCoordinator/Profiles/StoreV2 + GlobalMusicCatalogue, inchangés :
       commit d'état seulement après succès vérifié)
```

Composants **existants réutilisés tels quels** : `TemplatePackageLoader`, les cinq interpréteurs, `TimelineEngine`, `PreFlightValidator`, `VitrineRenderEngine`, `Media3RenderPipeline`, `VitrineSceneGlEffect`, `TransitionGeometry`, `TextMotionEvaluator`, `TextFieldResolver`, `TypographyLegibilityPolicy`, `TextOverlapRepair`, `VitrineOverlayEffect`, `VitrineTemporalFrameOverlay`, `LowRamEncoderFactory`, `WaveCurveEvaluator` (C-T3), `RotationCoordinator`/`RotationProfiles`/`RotationStoreV2`, `GlobalMusicCatalogue`.

Composant **nouveau unique** : le registre Motion (`MotionDesignRegistry`) + ses profils. Il ne dessine rien ; il **résout** (famille contrat, profil package) → `TransitionSpec` → paramètres shader/overlay, et porte le niveau de preuve et la classe de coût de chaque effet. Tout le reste est de l'existant paramétré.

## 3. TransitionSpec / TransitionGeometry (le vocabulaire commun)

Une `TransitionSpec` = `{ famille, fenêtre frames [début, fin), paramètres nommés, classe de coût, niveau de preuve, repli }`. Familles minimales couvrant les 9 packages relevés (docs 02–03) :

| Famille | Packages concernés | Paramètres de profil (exemples) |
|---|---|---|
| `TILES` (révélation en tuiles échelonnées) | T3 E01/E10, C-T3 pilote | grille cols×rows, ordre (centre/bords/lecture), scaleFrom, stagger (frames) |
| `PANELS` (multi-panneaux) | T3 E11/E15 | nombre, orientation, gap, bordure (couleur de rôle) |
| `FLASH` (flash/bloom de coupe) | T3 E04/E07/E09, C-T1 « éclat coloré » | couleur flash + bloom par rôles, pic exactement sur la coupe |
| `WHIP` (pan rapide + flou directionnel) | T3 E14, T5-R (×3), C-T1 « bande oblique et recul » | direction, ampleur, symétrie entrée/sortie, coupe au pic de flou |
| `MASK_GEOMETRIC` (masques géométriques/rotatifs/diagonaux) | T3 E02/E12/E16, T2-R T01/T04 | forme, angle, couleur de rôle (ruban T3 `#F3D77B`) |
| `ZOOM_RADIAL` / `RADIAL_BLUR` | T3 E03/E13 | centre, amplitude, rayon (budget P2 pour le flou radial) |
| `SELECTIVE_COLOR` | T3 E06, T2-R T06 | couleur de rôle (accent T3 `#F47A24`), désaturation→couleur |
| `SOFT_BLEND` / `VEIL` | T3 E08, R-T1 VEIL×11, C-T1 « voile clair » | opacité, easing |
| `HARD_CUT` / coupes nommées | T5/C-T4/Beauté `cut_geste`, T3 E05 | aucun paramètre (repli universel) |
| `FINALE` (stratégies de fin) | T1-R gel, T3 E17 assombrissement, C-T1 lamelles | type + paramètres par profil (voir §4) |

Le mapping vocabulaire local → famille est **dans le profil du package**, jamais dans le moteur : « plume/lever/vague » (texte), « lamelles/papier oblique » (C-T1), `split_slide/iris_vert` (Beauté) deviennent des entrées de mapping relues à chaque release.

## 4. La fin E17 et les stratégies de fin (honnêteté technique)

- **E17 T3** : assombrissement du fond 885–899, **jamais de noir intégral**, opacités sujet/CTA/WhatsApp = 1,0 à la frame 899. Le moteur n'ayant **pas de segmentation sujet**, l'implémentation fidèle = voile dégradé temporel (`VitrineTemporalFrameOverlay`) + overlays texte dessinés après (donc intacts). Toute promesse de « sujet détaché sur fond noir » est hors contrat et interdite dans les communications du projet.
- **Gel T1-R** : image figée + CTA plein cadre (ledger doc 05) — conservé tel quel par profil.
- **Fermeture C-T1** : effet lamelles final — profil `FINALE.FEERMETURE` à mapper.
- **Fin S4 nue** (autres packages) : aucun effet ajouté sans décision de profil explicite et preuve niveau ≥ 6 sur téléphone.

## 5. Typographie cinétique branchée sur l'existant

Le branchement se fait **dans** `TextMotionEvaluator` (qui évalue déjà les courbes) et `VitrineOverlayEffect` (qui dessine) : masques de ligne, cascades de mots, fondu/échelle de bloc pour prix et numéros (doc 04). Les mouvements déclarés dans les contrats (`left_to_right_mask_plus_soft_rise`, « plume », « lever », « vague », `split_reveal_with_price_settle`, `sequential_identity_contact_lockup`…) deviennent des valeurs de l'énumération de mouvements du profil — jamais de nouvelles fenêtres. `TypographyLegibilityPolicy` et `TextOverlapRepair` restent **postérieurs** à l'animation dans la chaîne : la lisibilité gagne toujours.

## 6. Gouvernance des effets (niveaux de preuve)

Chaque entrée du registre porte : famille, packages profilés, classe de coût (doc 07), niveau de preuve atteint, et **fenêtre de validité** (revue fondateur datée). Règles :

- Un effet passe de niveau 5 (shader) à 6 (pixels) uniquement par captures frame par frame relues par le fondateur sur téléphone.
- Le passage 6→7 exige la mesure physique du doc 07 ; 7→8 exige l'approbation fondateur explicite sur rendu.
- `transition_timeline_approved=false` (T3) reste le statut par défaut de toute timeline numérique tant que le fondateur n'a pas approuvé des rendus : les paramètres sont des **décisions moteur candidates** affichées comme telles dans le registre.

## 7. Recherche externe intégrée (consultée le 30/12/2026)

| Référence | URL | Usage dans cette architecture |
|---|---|---|
| Media3 `GlEffect` / `BaseGlShaderProgram` | https://developer.android.com/reference/androidx/media3/effect/GlEffect | Contrats du shader de scène ; pool de textures borné (doc 07) |
| Media3 `CanvasOverlay` / overlays temps-marqué | https://developer.android.com/reference/androidx/media3/effect/CanvasOverlay | Véhicule des voiles temporels et masques texte |
| Media3 Transformer (progression) | https://developer.android.com/media/media3/transformer/getting-started | Un export à la fois ; mesure par phases (doc 07) |
| Perfetto GPU | https://perfetto.dev/docs/data-sources/gpu | Preuve niveau 7 (durées GPU par passe) |
| Android GPU Inspector | https://developer.android.com/agi/frame-trace/frame-profiler | Analyse framebuffer/shader au niveau 6–7 |

**Limite générale :** la documentation en ligne décrit les versions récentes de Media3 ; le projet est épinglé en **1.5.1** — chaque symbole utilisé doit être vérifié dans l'API 1.5.1 avant implémentation (doc 08, tâche de cadrage). Aucun code tiers, aucun asset propriétaire n'est repris : seuls des principes et des contrats d'API documentés.
