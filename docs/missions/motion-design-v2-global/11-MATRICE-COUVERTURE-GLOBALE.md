# 11 — Matrice de couverture globale (version candidate unique)

**Version de référence :** branche `arena/6b6bb33a-vitrine-video`, code Motion Design global intégré et vérifié par CI : run `52989774470` **success** — `JUNIT_TOTAL=367 FAILURES=0 ERRORS=0 SKIPPED=0`, jobs Debug/FounderQA/Release APK verts, émulateur désactivé (`run_emulator: false`), `main` intact (`145e85f1`).

Cette matrice est la preuve de couverture demandée : les neuf packages techniques, les dix montages fonctionnels et les dix-sept identités commerciales sont pris en charge **dans une seule version candidate**, par profils Motion JSON indépendants et additifs (`vitrine-video-app/src/main/assets/motion/profiles/<PACKAGE>.json`), résolus contre le `RenderPlan` réel par `MotionRegistry`. Aucun ZIP, JSON maître, police, musique ou contrat n'a été modifié (empreintes des 9 ZIPs inchangées, préfixes identiques au document 09).

Conventions : *déclarées* = transitions du profil ; *supportées* = famille avec chemin de rendu moteur actuel (`MotionRegistry.SUPPORTED_NOW` : TILES, PANELS, FLASH, SOFT_BLEND, HARD_CUT, VEIL, MASK_GEOMETRIC, DIAGONAL_WIPE, WHIP, FINALE) ; les autres familles restent déclarées avec repli déterministe nommé — jamais de rendu inventé.

## 1. Matrice par package

| Package (profil chargé) | Transitions déclarées → supportées | Badge de prix | Titre produit | Contact | Fin | Perf. | Preuve |
|---|---|---|---|---|---|---|---|
| COMMERCE-T1 (`COMMERCE-T1.json`) | 8 effets du contrat (motifs A–H) → 8 supportées (PANELS, FLASH, MASK_GEOMETRIC, SOFT_BLEND, DIAGONAL_WIPE, FINALE) | Orange `#EE6A26`, ruban cisaillé, texte blanc, FCFA soudé, révélation bloc entier | Inclinaison −3° (champ `produit`) | Bloc entier (jamais de numéro partiel lisible) | `lamelles_fermeture` (effet H) | P1 | Niveau 5 (types shader historiques) ; test neuf packages vert |
| COMMERCE-T2 (`COMMERCE-T2.json`) | 4 ancres de scène (trajectoires du contrat) → 2 supportées (WHIP, PANELS) ; ZOOM_RADIAL/MASK déclarés | Orange `#F06B2D` | −3° | Bloc entier | `scene_end` | P1 | Niveau 2–3 ; **polices : aucune embarquée dans le ZIP — non résolu silencieusement (voir §3)** |
| COMMERCE-T3 (`COMMERCE-T3.json`) | 4 candidates (TILES 4×3, PANELS, DIAGONAL_WIPE, ZOOM_RADIAL) → 3 supportées ; fenêtres du rapport validées en bornes contre le plan, preuve niveau 2 | Orange `#F06B2D` | −3° | Bloc entier | `scene_end` | P1 | Niveau 2 (partition à confronter en rendu réel) |
| COMMERCE-T4 (`COMMERCE-T4.json`) | Coupes franches entier/détail → HARD_CUT supportée ; bandes diagonales déclarées | Orange `#F06B2D` | −2° | Bloc entier | `scene_end` | P1 | Niveau 5 coupes / 2 bandes |
| RESTAURATION-T1 (`RESTAURATION-T1.json`) | Kinds des `visual_effects` (ZOOM×13, VEIL×11, BLURRED_OVERLAY×8) → VEIL supportée ; ZOOM_RADIAL/RADIAL_BLUR déclarés (P2 gaté) | Orange `#EE6A26` | −3° | Bloc entier | `freeze_cta` (fin gelée historique préservée) | P1 (P2 gaté) | Niveau 5 (rendu historique) ; **13 `source_effect_events` toujours non activés** |
| RESTAURATION-T2 (`RESTAURATION-T2.json`) | **6/6 transitions déclarées effectives** (correction G1 : BANDE_OBLIQUE_RECUL, CASE_VERS_PLEIN_CADRE, ECLAT_COLORE, LAMELLES_OUVERTURE, FENTE_HORIZONTALE, BALAYAGE_DIAGONAL) | Orange `#F06B2D` | −4° | Bloc entier | `scene_end` | P1 | Niveau 5 (types shader existants) ; test G1 vert ; E (FENTE) inchangée de fait |
| RESTAURATION-T3 (`RESTAURATION-T3.json`) | 17 événements du JSON maître → TILES/PANELS/FLASH/SOFT_BLEND/HARD_CUT/VEIL/WHIP/DIAGONAL_WIPE supportées ; ZOOM_RADIAL, SELECTIVE_COLOR, ROTATING_MASK déclarés ; E13 RADIAL_BLUR **P2 gaté en HARD_CUT au plafond P1** | Orange `#F06B2D` | −4° | Bloc entier (G04 inchangé en fenêtre) | `background_dim_never_black` (E17 : jamais noir intégral, opacités sujet/CTA/WhatsApp = 1,0) | P1 (P2 gaté) | Modes 18/19 niveau 5 ; reste niveau 3 ; `transition_timeline_approved=false` **préservé** |
| RESTAURATION-T5 (`RESTAURATION-T5.json`) | 3 whip/swipe déclarés → 3 supportées (WIPE_DIRECTIONNEL) | Orange `#F06B2D` | 0° (identité sobre préservée) | Bloc entier | `scene_end` | P1 | Niveau 5 |
| BEAUTE-T1 (`BEAUTE-T1.json`, 9 identités) | Coupes nommées du plan : split_slide (PANELS), iris_vert (ROTATING_MASK déclaré), cut_geste (HARD_CUT), zoom doux (ZOOM_RADIAL déclaré) | **Adaptation verte `#0B9466`** (`price_green`, décision fondateur à valider sur rendu) | 0° (élégance portraits) | Bloc entier | `scene_end` | P1 | Niveau 3–5 ; **Manrope/IBM Plex Mono déclarées absentes : non remplacées silencieusement** |

## 2. Identités commerciales (17/17)

Le catalogue applicatif est inchangé : COMMERCE-T1…T4, RESTAURATION-T1/T2/T3/T5 (8) + BEAUTE-COIFFEUR-T1/T2/T4, BEAUTE-COIFFEUSE-T1/T2/T4, BEAUTE-ESTHETICIENNE-T1/T2/T4 (9), servies par le profil unique `BEAUTE-T1` paramétré par les champs métier existants (`salon`, `service`, …). Aucune identité ne retombe sur un ancien fonctionnement « par oubli » : sans profil applicable, le moteur conserve le comportement historique protégé (déterministe, jamais d'effet surprise).

## 3. Écarts assumés et honnêtes (non masqués)

1. **Familles déclarées sans shader dédié à ce jour** — ZOOM_RADIAL, SELECTIVE_COLOR, ROTATING_MASK, RADIAL_BLUR : le registre les marque `supportedNow=false` avec repli nommé (HARD_CUT/SOFT_BLEND). Leur implémentation shader est le chantier suivant, famille par famille, avant toute activation.
2. **P2 gaté par défaut** (`EngineConfig.motionPerformanceCeiling = "P1"`) : aucun effet P2 ne s'active sans mesure physique sur téléphone ; le seuil de surcoût +20 % reste **à mesurer** (aucun chiffre de performance n'est affirmé).
3. **COMMERCE-T2 sans police embarquée** : le rendu dépend des polices système. Résolution proposée (décision fondateur) : embarquer une police de repli libre dans les assets de l'app et la câbler dans le parseur C-T2 — non fait silencieusement dans cette version.
4. **BEAUTÉ Manrope/IBM Plex Mono** déclarées dans `design.fonts` mais absentes des assets livrés : les familles livrées restent utilisées ; aucune substitution silencieuse.
5. **RESTAURATION-T1** : les 13 `source_effect_events` restent non activés (aucun comportement non vérifié introduit) ; les 32 `visual_effects` historiques continuent de rendre.
6. **Preuves visuelles** : badge, inclinaisons et transitions R-T2 sont prouvés au niveau code/tests JVM (CI verte) ; la preuve pixels sur téléphone réel reste **au fondateur** (Phase 4 du plan) — aucun rendu synthétique n'est présenté comme un rendu GPU Android.

## 4. Ce qui change visiblement dans cette version candidate

- **Badge de prix orange incliné** partout où un prix est présenté (texte blanc gras existant conservé, fond ruban cisaillé `#F06B2D`/adapté, ombre douce, valeur entière révélée par bloc — aucun montant partiel lisible, `FCFA` soudé).
- **Noms de produits inclinés** (−2° à −4° selon le profil) sur les champs produit/services principaux, sans déplacement de fenêtre.
- **RESTAURATION-T2** rend enfin ses six transitions déclarées.
- Tout le reste (fenêtres, scènes, durées, musiques, rotation, futures familles déclarées) est **inchangé ou en repli déterministe**.

## 5. Fichiers de la livraison technique

- Moteur : `motion/MotionProfile.kt`, `MotionProfileParser.kt`, `MotionProfileStore.kt`, `MotionRegistry.kt` (nouveaux) ; `ContratCandidatParser.kt` (G1) ; `EngineConfig.kt` (plafond P1) ; `VitrineRenderEngine.kt`, `Media3RenderPipeline.kt`, `VitrineOverlayEffect.kt` (câblage profil/badge) ; Phase 0 préservée (`RenderTimingLog`, `FrameLedger`).
- Assets additifs : `vitrine-video-app/src/main/assets/motion/profiles/*.json` (9 profils).
- Tests : `MotionProfileParserTest`, `MotionRegistryTest` (367 tests JVM verts au total).
- Ressources protégées : 9 ZIPs et polices inchangés (empreintes du document 09 revérifiées après travaux) ; `main` intact ; aucun merge, aucun déploiement.
