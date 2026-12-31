# 01 — Inventaire global des gabarits

**Mission :** Motion Design global VITRINE VIDÉO — recherche, audit et conception (aucune modification de production).
**Date :** 30 décembre 2026. **Branche de travail :** `arena/6b6bb33a-vitrine-video`, base vérifiée `8aca7fd` (« docs: manifeste SHA-256 APRES stabilisation typographie V2 », antérieurement validée : 340 tests JVM, run CI de référence `52960497556`).
**Statut de cette mission :** documents uniquement. Aucun JSON, ZIP, police, musique, code moteur, pipeline, rotation ou workflow n'a été modifié. Aucun commit, aucun push, aucun build, aucune CI déclenchée.

---

## 0. Constat d'état réel du dépôt (vérifié par commandes, pas supposé)

1. Le sandbox a été réinitialisé entre les sessions : les commits locaux non poussés des sessions précédentes (documentation Motion Design V2 antérieure, instrumentation Phase 0 `RenderTimingLog`, revue Phase 0) **ne sont plus présents** ni dans le sandbox ni sur la branche distante. La seule source de vérité distante est `8aca7fd`.
2. Le présent dossier documentaire régénère l'inventaire **depuis les sources** (les 9 ZIPs d'assets et le code à `8aca7fd`), extraites localement le 30/12/2026 (`/tmp/motion-audit/unzip`, hors dépôt).
3. Versions réelles vérifiées dans les `build.gradle.kts` : **Media3 1.5.1** (moteur `vitrine-render-engine` et app `vitrine-video-app`). Toute recommandation d'API de cette architecture vise donc la surface **1.5.1** ; les pages de documentation actuelles décrivent souvent des versions plus récentes (ex. 1.11.x) — les écarts sont signalés là où ils comptent (voir 06 et 07).
4. `main` n'a jamais été touché. Aucun travail local antérieur n'est revendiqué comme présent.

## 1. Les 9 packages techniques (ZIPs livrés dans l'app)

Empreintes calculées le 30/12/2026 sur les fichiers de `vitrine-video-app/src/main/assets/packages/` (détail complet dans le document 09).

| # | ZIP | Taille (octets) | SHA-256 (16 premiers hex) | Plan technique interne | Format contractuel |
|---|---|---|---|---|---|
| 1 | `BEAUTE-T1-1.0.1.zip` | 216 988 | `38333a00c3f6591c` | `config/t1-beaute.json` + `ingenierie/plan.json` (schéma `vv.coiffure.plan/1.0`, `template_id` interne « T2 ») | 720×1280, 30 fps, 900 frames, 30 s |
| 2 | `COMMERCE-T1-2.0.0.zip` | 2 696 573 | `e916aabedc76d078` | `templates/commerce/commerce-t1/montage/contrat-candidat.json` | 30 s, 4 scènes |
| 3 | `COMMERCE-T2-1.0.0.zip` | 64 342 | `2701b6de07e9446a` | `reverse-engineering/effets.json` | 900 frames, 4 scènes |
| 4 | `COMMERCE-T3-1.0.0.zip` | 2 768 692 | `8c60f4a4dc3dea35` | `montage/partition.json` | 30 fps, 4 scènes 0/180/420/630/900 |
| 5 | `COMMERCE-T4-1.0.0.zip` | 2 468 176 | `7cb0971386d9797e` | `montage/partition.json` | 30 fps, 4 scènes |
| 6 | `RESTAURATION-T1-1.0.0.zip` | 490 351 | `ce24c214d3a2e3f9` | `templates/restauration/restauration-t1/montage/contrat-candidat.json` + spec d'ingénierie V1.2 | 30 s, 14 plans |
| 7 | `RESTAURATION-T2-1.0.0.zip` | 1 948 598 | `15d1fbaaf8932310` | `templates/restauration/restauration-t2/montage/contrat-candidat.json` | 30 s, 4 scènes |
| 8 | `RESTAURATION-T3-1.0.0.zip` | 472 737 | `b4a257a8888324fa` | `templates/restauration/restauration-t3/montage/contrat-candidat.json` + contrat transitions `T3_TRANSITIONS_30S.json` | 720×1280, 30 fps, 900 frames, 4 scènes (6 s/8 s/7 s/9 s) |
| 9 | `RESTAURATION-T5-1.0.0.zip` | 329 868 | `6f3524e06f6263f3` | `templates/restauration/restauration-t5/montage/contrat-candidat.json` | 30 s, 4 scènes |

## 2. Réconciliation : identité commerciale → package → version → plan JSON → moteur partagé → statut

Le catalogue applicatif (`TemplateCatalogue.kt`) expose **17 identités supportées**. Les 9 identités Beauté (3 métiers × variantes T1/T2/T4) sont servies par le **seul package technique** `BEAUTE-T1-1.0.1.zip` via la liaison `BeautyTemplatePackageBinding` et les champs `binding_fields` de sa configuration (`salon`, `service`, `ville`, `contact`, `prix`, `geste`, `detail`, `resultat`, `cta`). C'est le cas « coiffeur / coiffeuse / esthéticienne » : **trois métiers commerciaux, un seul patrimoine technique** — toute évolution Motion Design Beauté doit donc être paramétrée par identité (champs métier) sans dupliquer le ZIP.

| Identité commerciale (catalogue) | Package technique | Version | Plan JSON interprété | Moteur partagé | Statut avéré (audit) |
|---|---|---|---|---|---|
| COMMERCE-T1 « Présentation de mon commerce » | `COMMERCE-T1-2.0.0.zip` | 2.0.0 | contrat-candidat (4 scènes, 8 effets, 8 calques) | `UniversalJsonInterpreter` → `RenderPlan` | Aligné contrat/moteur (référence de cohérence) |
| COMMERCE-T2 « Nouvel arrivage » | `COMMERCE-T2-1.0.0.zip` | 1.0.0 | `effets.json` (13 effets, trajectoires de zoom) | interpréteur dédié, fail-fast si opération inconnue | Contrat riche, rendu conditionnel au parseur |
| COMMERCE-T3 « Démonstration » | `COMMERCE-T3-1.0.0.zip` | 1.0.0 | `partition.json` (raccords, liaisons, vague) | `PartitionV1Parser` | Cohérent ; pilote Motion Design proposé (doc 08) |
| COMMERCE-T4 « Promotion » | `COMMERCE-T4-1.0.0.zip` | 1.0.0 | `partition.json` (coupes franches détaillées) | `PartitionV1Parser` | Cohérent (coupes = opérations supportées) |
| RESTAURATION-T1 « Plat du jour » | `RESTAURATION-T1-1.0.0.zip` | 1.0.0 | contrat-candidat (`effets=[]`) + `visual_effects` (32) + spec V1.2 | `ContratCandidatParser` | `source_effect_events` (13) **non parsés** : le rendu suit `visual_effects`, pas les événements source |
| RESTAURATION-T2 « Avant / Après » | `RESTAURATION-T2-1.0.0.zip` | 1.0.0 | contrat-candidat (6 transitions `transition_moteur`) | `ContratCandidatParser` | **Écart G1 prouvé** : transitions déclarées ignorées du rendu, **5/6 rendues différemment** du contrat |
| RESTAURATION-T3 « Coulisses de préparation » | `RESTAURATION-T3-1.0.0.zip` | 1.0.0 | contrat-candidat (17 effets) + `T3_TRANSITIONS_30S.json` (17 événements) | modes 18/19/20 du shader de scène + overlays temporels | `transition_timeline_approved=false` : qualité créative validée par le fondateur, **paramètres numériques non approuvés** (doc 03) |
| RESTAURATION-T5 « Formule, combo et offre » | `RESTAURATION-T5-1.0.0.zip` | 1.0.0 | contrat-candidat (3 transitions whip/swipe) | `ContratCandidatParser` | Cohérent contrat/moteur |
| BEAUTE-COIFFEUR-T1/T2/T4, BEAUTE-COIFFEUSE-T1/T2/T4, BEAUTE-ESTHETICIENNE-T1/T2/T4 (9 identités) | `BEAUTE-T1-1.0.1.zip` (unique) | 1.0.1 | `ingenierie/plan.json` (12 plans, coupes nommées) + `config/t1-beaute.json` | `BeautyT1PlanParser` + liaison métier | Un package, neuf habillages commerciaux |

**Écart fondateur assumé :** 9 ZIPs techniques, 17 identités supportées dans le catalogue, **10 montages fonctionnels** selon le fondateur (les variantes métier Beauté partagent les mêmes montages techniques). Aucune de ces trois lectures n'est « corrigée » dans cette mission : l'architecture cible (doc 06) retient le trio **identité → package → profil Motion** pour absorber l'écart sans casser le catalogue.

## 3. Chaîne de rendu commune (état réel à `8aca7fd`)

Tous les packages convergent vers la même chaîne, ce qui est la fondation de la bibliothèque Motion Design commune proposée (doc 06) :

```
ZIP livré → TemplatePackageLoader (app)
  → interpréteur dédié (UniversalJsonInterpreter | ContratCandidatParser /
    PartitionV1Parser | BeautyT1PlanParser | EvidenceMontageContractParser)
  → modèle (MasterTemplate / scènes / plans / effets / calques)
  → RenderPlan (TimelineEngine : frames, poignées, gels)
  → PreFlightValidator
  → VitrineRenderEngine → Media3RenderPipeline (Transformer Media3 1.5.1)
      → VitrineSceneGlEffect (transitions shader : modes 18/19/20 + coupes)
      → VitrineOverlayEffect (texte : TextFieldResolver, TypographyLegibilityPolicy,
        TextOverlapRepair, TextMotionEvaluator)
  → MP4 (720×1280, 30 fps, H.264/AAC) + rotation musicale (GlobalMusicCatalogue,
    RotationCoordinator/StoreV2 — commit seulement après rendu vérifié réussi)
```

Conséquence pour le Motion Design : **un seul point d'injection créatif** (le `RenderPlan` + l'évaluateur de texte + le shader de scène) peut servir les 9 packages, à condition que chaque effet soit **déclaré dans le profil du package** et non codé en dur par gabarit (doc 06).

## 4. Musique (point de vigilance Motion)

Chaque package déclare un `audio_profile` et le catalogue musical global (`GlobalMusicCatalogue`, moteur) applique une rotation stricte **après succès vérifié seulement** (état inchangé en cas d'échec). Exemple vérifié T3 : profil `restauration_T3_afrobeat_music_v1_0_0`, cycle A→B→C→D→A entre `t3_music_481806` (LASER — DMSOUNDWORKS — Pixabay #481806, premier rendu), `t3_music_360659`, `t3_music_485507`, `t3_music_245452`. Le Motion Design ne doit **jamais** décaler une fenêtre narrative pour « tomber sur un temps » musical supposé : les fenêtres temporelles des packages sont protégées (docs 04 et 09).

## 5. Ce que cet inventaire ne prétend pas

- Aucune mesure physique sur téléphone n'a été faite pendant cette mission (aucun appareil dans le sandbox) : toute performance annoncée est un **budget à vérifier**, jamais un résultat (doc 07).
- Les rendus pixels des effets GPU restent une preuve « fondateur/téléphone » : le code shader existe, l'image livrée doit être jugée par le fondateur sur appareil (doc 03, niveaux de preuve).
- `transition_timeline_approved=false` (T3) est relevé **dans le fichier du package** : la timeline des 17 événements est une proposition d'ingénierie dérivée de l'observation (`status: implemented_owner_corrected_no_visible_transition_guides`, schéma `1.1.0-owner-corrected`), pas une mesure CapCut ni une approbation du fondateur sur les valeurs numériques.
