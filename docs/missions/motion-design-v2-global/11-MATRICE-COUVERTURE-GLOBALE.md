# 11 — Matrice de couverture globale (version candidate unique, ordre fondateur §3/§9)

**Version de référence :** branche `arena/6b6bb33a-vitrine-video`, commits Motion Design
`75fb40b` (cœur + profils, run #679) → `dd7e3c5`+`8e76588` (raccordement shader §3, run #682)
→ `b683a0e` (badge par rôles + assemblage masqué, run #683 **success** —
`JUNIT_TOTAL=387 FAILURES=0 ERRORS=0 SKIPPED=0`, Debug/FounderQA/Release APK verts sur le
même commit, émulateur désactivé `run_emulator: false` inchangé, `main` intouché
(`145e85f1`). Aucun ZIP, JSON maître, police, musique ou contrat commercial modifié
(empreintes revérifiées par le job CI « SHA » à chaque run ; préfixes du document 09).

## 1. Chaîne de rendu §3 (déclaré ≠ rendu)

Chaque transition déclarée suit la chaîne complète et déterministe :

`Profil JSON → MotionProfileParser → MotionRegistry (composant nommé + fenêtre validée)
→ MotionPlanRewriter (plan effectif) → VitrineSceneGlEffect(plan, resolvedPlan)
→ modes shader → Media3 → MP4`

`MotionRegistry.SUPPORTED_NOW` ne suffit plus : chaque `ResolvedTransition` enregistre
**famille déclarée, famille effective, fenêtre réellement utilisée** (`plan`,
`profile_joint` validée contre les joints réels du plan — scènes et bornes de transitions,
jamais un simple clamp — ou `none`), **composant réalisateur**
(`gl_source_mode_N`, `gl_plan_type:X`, `gl_motion_mode_*`, `gl_hard_cut`, `none`),
**variante** (`standard`/`light`), **classe de performance**, **repli** et **niveau de preuve**.
`supportedNow=true` uniquement si un composant dessine réellement la famille effective
dans une fenêtre validée. Le matching motif/type est désambiguïsé par la fenêtre déclarée
quand plusieurs transitions du plan partagent le même motif (R-T3 : Q/DIA/PUSH répétés).
Une fenêtre profil en recouvrement d'une transition du plan est rejetée pour le rendu
(aucun effet masqué, aucun doublon) avec note explicite.

### Niveaux de preuve utilisés dans cette matrice

1 déclaré (JSON) · 2 interprété (parser) · 3 raccordé (registre + composant nommé) ·
4 rendu (chemin shader/overlay alimenté par le plan résolu) · 5 testé JVM (CI verte) ·
6 vérifié pixels (capture GPU comparée) · 7 mesuré téléphone (perf réelle) · 8 approuvé.
**Plafond honnête de cette livraison : niveau 5** pour les chemins raccordés.
Les niveaux 6–8 relèvent de la validation du fondateur sur téléphone réel ;
aucun rendu synthétique/Python n'est présenté comme preuve GPU Android.

## 2. Familles avancées (chantier §3 — désormais raccordées)

| Famille | Déclarée par | Composant réel | Perf / variante | Preuve |
|---|---|---|---|---|
| `ZOOM_RADIAL` | C-T2, C-T3*, BEAUTÉ, R-T1, R-T3 (E03) | Mode source 3 (R-T3) ; **mode motion 21** (zoom+streaks radiaux) sur joints CUT/profil (BEAUTÉ 51–144, R-T1 0–18, C-T2) ; *C-T3 : supplantée par le `QUATRE_VOLETS` du plan (voir §3) | P1 ; light = zoom sans streaks | 5 (mapping+rewriter testés) |
| `RADIAL_BLUR` | R-T1, R-T3 (E13) | Mode source 13 (R-T3, 24 taps du contrat) ; **mode motion 23** (bord radial, fenêtre 420–435 R-T1) | P2 déclaré → **light 5 taps** au plafond P1 (même famille, pas de coupe) ; 12 taps en standard | 5 |
| `SELECTIVE_COLOR` | R-T3 (E06) | Mode source 17 (contrat) ; mode motion 24 (désaturation sortante, tons chair préservés, teinte au bord) | P1 | 5 (mapping) ; rendu contrat niveau 5 historique |
| `ROTATING_MASK` | BEAUTÉ*, R-T3 (E12) | Mode source 12 (R-T3) ; mode motion 22 (balayage angulaire) ; *BEAUTÉ : supplanté par l'iris radial du contrat (§3) | P1 | 5 |

Les autres familles (TILES, PANELS, FLASH, SOFT_BLEND, WHIP, DIAGONAL_WIPE, MASK_GEOMETRIC,
VEIL, HARD_CUT, FINALE) sont dessinées par les modes source 2–20 des contrats R-T2/R-T3,
par la géométrie historique des `TransitionType` (lamelles, iris, pushes…), par les overlays
temporels bornés (`VitrineTemporalFrameOverlay`) et l'overlay final déclaratif — inchangés.

## 3. Matrice par package (9 profils, 10 montages, 17 identités)

| Package | Transitions déclarées → composant effectif attesté | Badge prix (§4) | Nom produit | Prix/téléphone (§5) | Fin | Preuve |
|---|---|---|---|---|---|---|
| COMMERCE-T1 | Motifs A–H du contrat → géométries historiques du plan (`gl_plan_type:*`) | Orange `#EE6A26` par rôles résolus | −3° | Assemblage masqué par groupes | `lamelles_fermeture` (effet H) | 5 (non-régression motifs testée) |
| COMMERCE-T2 | Ancres de scène du contrat ; `ct2_arrivee` ZOOM_RADIAL effectif (`supportedNow`, test strict vert) | Orange `#F06B2D` | −3° | Assemblage masqué | `scene_end` | 5 ; **polices : voir §6** |
| COMMERCE-T3 | `ct3_zoom_produit` déclaré ZOOM_RADIAL → **QUATRE_VOLETS du plan** (`gl_plan_type`, épinglé par test) : l'entrée produit approuvée est préservée, la déclaration est supplantée et nommée | Orange `#F06B2D` | −3° | Assemblage masqué | `scene_end` | 5 |
| COMMERCE-T4 | Coupes franches entier/détail du contrat → `gl_plan_type:CUT`/`gl_hard_cut` | Orange `#F06B2D` | −2° | Assemblage masqué | `scene_end` | 5 |
| RESTAURATION-T1 | Plan sans transitions déclarées : `rt1_zooms` 0–18 et `rt1_flou` 420–435 **insérés aux joints de scènes réels** (modes motion 21/23-light) ; `rt1_voiles` (VEIL) déclaré sans fenêtre = non rendu, documenté §5 | Orange `#EE6A26` | −3° | Assemblage masqué | `freeze_cta` (fin gelée historique) | 5 |
| RESTAURATION-T2 | **6/6 effectives** (correction G1) : BANDE_OBLIQUE_RECUL, CASE_VERS_PLEIN_CADRE, ECLAT_COLORE, LAMELLES_OUVERTURE, FENTE_HORIZONTALE, BALAYAGE_DIAGONAL — géométries du plan | Orange `#F06B2D` | −4° | Assemblage masqué | `scene_end` | 5 (test G1 vert) |
| RESTAURATION-T3 | **17/17 épinglés** : E01 `gl_source_mode_18`, E03 mode 3, E06 mode 17, E11 mode 19, E12 mode 12, E13 mode 13… (matching par motif + fenêtre) ; E17 jamais noir intégral (opacités 1,0) | Orange `#F06B2D` | −4° | Assemblage masqué (fenêtres G04 inchangées) | `background_dim_never_black` | 5 ; `transition_timeline_approved=false` **préservé** |
| RESTAURATION-T5 | 3 whip/swipe → `WIPE_DIRECTIONNEL` du plan (fonction slide/whip existante) | Orange `#F06B2D` | 0° (sobriété préservée) | Assemblage masqué | `scene_end` | 5 |
| BEAUTE-T1 (9 identités) | `beaute_zoom_doux` **mode motion 21 inséré 51–144** (fenêtre libre entre split_slide et iris) ; `beaute_iris_vert` déclaré ROTATING_MASK → **iris radial du contrat** (`gl_plan_type:RADIAL_IRIS`, épinglé) ; split_slide et coupes du plan inchangés | **Orange `#EE7623`** (vert réservé à l'identité/fonds/accents, palette `price_green` inchangée) | 0° (élégance) | Assemblage masqué | `scene_end` | 5 ; **Manrope/IBM Plex Mono : voir §6** |

17/17 identités commerciales couvertes par les 9 profils (catalogue inchangé) ;
sans profil applicable, le comportement historique protégé est conservé à l'identique.

## 4. Badge prix par rôles + assemblage masqué (§4/§5) — preuve niveau 5

- **Détection par rôles** (`PriceRoleDetector`, pur, testé) : flags contrat prix
  (`groupNumericPrice`, devise/prefixe déclarés), clés `prix/montant/price/tarif/amount`,
  `textKind == "prix"` (T4), ou texte prix autonome strict (devise + chiffres, ≤3 lettres
  restantes). Garde prioritaire : une ligne téléphonique n'est jamais badgée ; aucun badge
  sans chiffre ; une phrase mentionnant un montant n'est jamais badgée par le motif texte.
  Ruban cisaillé `save()/clipPath-ruban`, prix blanc gras, `FCFA` soudé dans le ruban.
- **Assemblage progressif masqué** (`MaskedReveal`, pur, testé) : groupes entiers seulement
  (séparateur soudé au groupe suivant, devise soudée au dernier groupe), suffixe couvert par
  un masque opaque clipé au ruban (prix) ou barre sombre (téléphone) ; invariant prouvé par
  test sur 1001 progrès : aucun préfixe visible ne coupe un jeton ; valeur finale exacte à
  progrès = 1. Le parser ne préserve que `masked_digit_assembly` ; tout autre mode retombe
  en bloc entier. Les 9 profils déclarent l'assemblage pour prix **et** téléphone.
- BEAUTÉ : badge **orange** partout où un prix est présenté ; le vert `#0B9466` reste
  l'identité (palette, iris, accents).

## 5. RESTAURATION-T1 : inventaire honnête des effets du contrat

- **32 `visual_effects` : interprétés et rendus** — parsés en `VisualEffectSpec` par le
  moteur (`ContratCandidatParser`) et composés en GLSL composite :
  `ZOOM` ×13 (opérations focus_snap, amber_macro_push, portrait_luma_bloom…),
  `VEIL` ×11 (aperture_bloom, gold_rack_focus…), `BLURRED_OVERLAY` ×8.
  Identité « Plat du jour » + fin gelée `freeze_cta` préservées (ledger Phase 0 :
  785 frames live + 115 gelées).
- **13 `source_effect_events` : NI interprétés NI rendus** (aucun parseur ne les lit ;
  absents du `RenderPlan`) — en attente, explicitement **non comptés comme livrés** :
  focus_snap (60), amber_macro_push (120), golden_whip_reveal (180), silk_slide_left (240),
  aperture_bloom (300), gold_rack_focus (360), portrait_luma_bloom (420), editorial_punch_in
  (480), editorial_release (540), architectural_light_sweep (630), gallery_glide_left (690),
  gallery_glide_right (750), luxury_hero_resolve (810).
- `rt1_voiles` (VEIL) du profil Motion : déclaré sans fenêtre = `declared_only`, non rendu
  sur ce plan (les voiles R-T1 effectifs sont ceux des 11 `VEIL` ci-dessus).

## 6. Performance (§8) — mécanismes présents, mesure téléphone en attente

Présent et borné : modes motion `1 passe` (21 : 1–5 échantillons ; 22 : 2 ; 23 : 12 taps
standard / **5 taps light** ; 24 : 2), pools de textures existants inchangés, cache temporel
borné de `VitrineTemporalFrameOverlay` préservé, aucun nouvel overlay pleine frame permanent,
plafond P1 par défaut (`EngineConfig.motionPerformanceCeiling`), gating P2 → variante légère
même famille. Les mesures locales optionnelles (`RenderTimingLog`, `FrameLedger`, désactivées
par défaut) sont en place. **Le seuil « surcoût export ≤ +20 % » n'est affirmé par aucun
chiffre** : il reste à mesurer sur téléphone réel (durée totale, CPU/GPU, mémoire max,
allocations, thermique, stabilité de 2 exports consécutifs, progression Media3, durée MP4,
cadence) — protocole Phase 4 du fondateur. Aucune compatibilité universelle n'est annoncée ;
le choix P0/P1/P2 par capacités détectées n'est pas encore instrumenté au-delà du plafond
configuré (aucune sélection automatique par nom de fabricant).

## 7. Écarts assumés (non masqués)

1. **Deux déclarations supplantées par le plan** (traçabilité complète, composants épinglés
   par test) : BEAUTÉ `iris_vert` (l'iris radial approuvé du contrat prime sur le mode motion
   22) et C-T3 `ct3_zoom_produit` (le `QUATRE_VOLETS` d'entrée produit prime). Le chemin
   motion existe et est utilisé ailleurs ; ces deux joints restent ceux du contrat protégé.
2. **R-T3 E13** : le mode source 13 du contrat (24 taps) est rendu au coût du contrat protégé ;
   le plafond P1 ne le dégrade pas (le gating ne supprime jamais un effet déclaré par le
   contrat). Le palier light ne s'applique qu'aux chemins motion.
3. **COMMERCE-T2 sans police embarquée** (ZIP protégé, 0 police) : résolution déterministe
   par la chaîne existante (famille système déclarée au contrat, sinon typeface par défaut
   de l'overlay) — explicite en code, sans substitution silencieuse d'un fichier absent.
   Embarquer une police de repli libre reste une décision fondateur (assets applicatifs).
4. **BEAUTÉ Manrope / IBM Plex Mono** déclarées mais absentes des assets livrés : les polices
   livrées restent utilisées, aucune substitution silencieuse.
5. **R-T1** : 13 `source_effect_events` non interprétés (§5) ; `rt1_voiles` non rendu.
6. **Preuves niveaux 6–8** (pixels, téléphone, approbation) : au fondateur, sur les APK de
   cette version candidate unique. Aucun rendu synthétique n'est présenté comme preuve GPU.

## 8. Fichiers de la livraison technique

- Moteur : `motion/MotionProfile.kt`, `MotionProfileParser.kt`, `MotionProfileStore.kt`,
  `MotionRegistry.kt`, `MotionShaderMapping.kt`, `MotionPlanRewriter.kt` ;
  `api/VitrineRenderEngine.kt` (plan effectif + `lastResolvedMotionPlan`) ;
  `api/EngineConfig.kt` (plafond) ; `export/Media3RenderPipeline.kt` (transmet le plan résolu) ;
  `video/VitrineSceneGlEffect.kt` (modes 21–24 + uniformes motion) ;
  `graphics/VitrineOverlayEffect.kt` (badge par rôles + masques d'assemblage) ;
  `graphics/PriceRoleDetector.kt`, `graphics/MaskedReveal.kt` ;
  `interpreter/RenderPlan.kt` (champs motion additifs sur `TransitionSpec`) ; Phase 0 préservée.
- Assets additifs : `vitrine-video-app/src/main/assets/motion/profiles/*.json` (9 profils).
- Tests JVM (387 verts) : `MotionProfileParserTest`, `MotionRegistryTest`,
  `MotionPlanRewriterTest`, `PriceRoleDetectorTest`, `MaskedRevealTest` + suites historiques
  (ledgers Phase 0, G1 R-T2, motifs C-T1, BEAUTÉ T1, modes 18/19/20…).
- Ressources protégées : 9 ZIPs, JSON maîtres, polices, musiques, rotation, scènes, CameraX
  et Media3 1.5.1 inchangés ; `main` intact ; aucun merge, aucun déploiement.
