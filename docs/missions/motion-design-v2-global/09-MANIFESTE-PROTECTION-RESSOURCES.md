# 09 — Manifeste de protection des ressources

**Objet :** figer, au 30/12/2026 (base `8aca7fd`), ce qui pourra changer dans les futures phases d'implémentation Motion Design (liste A) et ce qui ne changera jamais sans décision fondateur explicite et nouvelle mission (liste B). **Pendant cette mission de recherche, rien n'a été modifié** : aucun fichier des listes A ou B n'a été touché. Les empreintes ci-dessous sont les références de contrôle : tout futur changement doit préserver les empreintes B à l'identique, et toute évolution A doit être accompagnée d'un manifeste régénéré (méthode héritée des missions Typographie : tronquer avant le marqueur « APRES MODIFICATION », recalculer, comparer).

## 1. Liste A — Fichiers modifiables dans les futures phases (avec justification)

| Fichier / zone | Évolution autorisée (phases du doc 08) | Justification |
|---|---|---|
| Nouveau registre Motion Design + profils par package (à créer, code applicatif/moteur) | Familles, mappings vocabulaire→famille, palettes par rôles, stratégies de fin, budgets, niveaux de preuve | C'est **le** point d'injection créatif : les paramètres vivent ici, jamais dans les ZIPs commerçants |
| `graphics/TextMotionEvaluator.kt` | Évaluation temporelle des mouvements texte déclarés (masques, cascades, settle bloc entier) | L'évaluateur existe ; la fidélité aux mouvements des contrats est son rôle |
| `graphics/VitrineOverlayEffect.kt` | Dessin des masques/blocs animés ; application des cascades | Seul dessinateur de texte ; doit rester borné (doc 07) |
| `video/VitrineSceneGlEffect.kt` + `video/TransitionGeometry.kt` | Nouveaux modes shader **uniquement** derrière `TransitionSpec` (Phase 2/3) | Les modes 18/19/20 y vivent déjà ; extension paramétrée, jamais de couleur/constante de marque en dur |
| `timeline/TimelineEngine.kt`, `timeline/PreFlightValidator.kt` | Ledger de frames explicite (doc 05), contrôles fenêtre∩effet∩budget | Le ledger doit être calculé, pas recopié du JSON |
| Interpréteurs (`UniversalJsonInterpreter`, `ContratCandidatParser`, `PartitionV1Parser`, `BeautyT1PlanParser`, `EvidenceMontageContractParser`) | Ajouts **additifs** (champs aujourd'hui ignorés : `source_effect_events` R-T1, `transition_moteur` R-T2) sous profil explicite + tests | Combler G1 sans changer le comportement des packages déjà alignés |
| Nouveau journal de durées (`RenderTimingLog` à réécrire, Phase 0) | Horloge monotone locale, désactivé par défaut, aucune donnée commerciale | Sans mesure, pas de preuve niveau 7 — et pas d'affirmation de coût |
| Tests JVM correspondants | Suites de progression, ledgers, valeurs intangibles (prix/téléphone) | Preuve niveau 4 obligatoire avant tout rendu |
| `docs/missions/…` (documentation) | Manifestes SHA-256 régénérés, revues | Traçabilité |

Hors liste A même en implémentation : toute modification qui changerait un rendu **sans** passer par un profil nommé et un niveau de preuve.

## 2. Liste B — Fichiers et zones protégés (justification à chaque ligne)

| Élément protégé | Justification |
|---|---|
| Les **9 ZIPs** de `vitrine-video-app/src/main/assets/packages/` et tout leur contenu (JSON, contrats, `partition.json`, `plan.json`, `effets.json`, configs, dossiers `contracts/`, `templates/`, `docs/assets/`, `ingenierie/`) | Patrimoine fondateur validé ; les montages livrés font foi. Toute « correction » se fait par profil de code, jamais en réécrivant un asset (sinon l'historique de validation est perdu) |
| Les **polices embarquées** et leurs licences (OFL/DejaVu) dans les ZIPs | Identité visuelle des gabarits + conformité de licence ; les doublons `contracts/`↔`templates/` ont des empreintes identiques (doc 02) et doivent le rester |
| Les **musiques** et le catalogue/rotation (`GlobalMusicCatalogue`, `RotationCoordinator`, `RotationProfiles`, `RotationStoreV2`, sémantique « état commité seulement après rendu vérifié réussi ») | Droits, cycle A→B→C→D→A approuvé (ex. T3 #481806…), idempotence des rendus : toucher la rotation = toucher la promesse commerciale |
| **CameraX** et tout le moteur de tournage/capture | Chaîne de capture validée ; le Motion Design est en aval (rendu), jamais en amont |
| Le **pipeline Media3** et la version épinglée **1.5.1** (`vitrine-render-engine/build.gradle.kts`, `vitrine-video-app/build.gradle.kts`) | Toute montée de version = mission séparée avec revalidation complète ; les recommandations du doc 06 se limitent à la surface 1.5.1 |
| Les contrats `RenderPlan`/durées/FPS/proportions (30 s, 30 fps, 900 frames, 720×1280, frontières de scènes) | Ce sont les fenêtres narratives protégées : un texte/effet ne les déplace jamais (doc 04) |
| Les **fenêtres temporelles des textes** (`images`, `entree`, groupes `motion_group_*`) et les valeurs commerçantes résolues (prix, `FCFA`, séparateurs, numéros) | Intangibles du doc 04 : l'animation habite la fenêtre, elle ne la redessine pas |
| La **politique Typographie V2** (`TypographyLegibilityPolicy`, `TextFieldResolver`, `TextOverlapRepair`) et ses planchers | Base validée `8aca7fd` (340 tests) : autorité de lisibilité postérieure à toute animation |
| Les **modes 18/19/20** existants (comportement actuel) | Ils sont la référence rendue des familles tuiles/panneaux/luma ; toute évolution = profil + preuve, jamais de changement silencieux |
| `TemplateCatalogue.kt` identités (17) et `BeautyTemplatePackageBinding` | Le mapping identité→package est un contrat commercial ; le cas Beauté (9 identités, 1 ZIP) ne se « simplifie » pas sans décision fondateur |
| Crédits, paiements, API, Cloudflare, **workflow CI** (`run_emulator: false` obligatoire) | Hors périmètre Motion Design, explicitement interdits par cette mission et les suivantes tant qu'aucune mission dédiée n'est ouverte |
| La branche **`main`** | Jamais touchée ; tout passe par la branche de travail Arena et revue fondateur |

## 3. Empreintes de référence (relevées le 30/12/2026 sur les fichiers livrés)

### ZIPs (`vitrine-video-app/src/main/assets/packages/`)

| ZIP | Octets | SHA-256 |
|---|---|---|
| BEAUTE-T1-1.0.1.zip | 216 988 | `38333a00c3f6591c25fc8a6ffbadf4f41130c69c1bce3fce50b4f6664fab53ca` |
| COMMERCE-T1-2.0.0.zip | 2 696 573 | `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` |
| COMMERCE-T2-1.0.0.zip | 64 342 | `2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e` |
| COMMERCE-T3-1.0.0.zip | 2 768 692 | `8c60f4a4dc3dea3582bafd62a802f0ce242c6c8474adbb9ffc819ce42aaf6871` |
| COMMERCE-T4-1.0.0.zip | 2 468 176 | `7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98` |
| RESTAURATION-T1-1.0.0.zip | 490 351 | `ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76` |
| RESTAURATION-T2-1.0.0.zip | 1 948 598 | `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` |
| RESTAURATION-T3-1.0.0.zip | 472 737 | `b4a257a8888324faa0540610bae8ce04fdbb398cde6e6bee5c46b50689b8fd99` |
| RESTAURATION-T5-1.0.0.zip | 329 868 | `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` |

### Polices uniques embarquées

| Fichier | Octets | SHA-256 |
|---|---|---|
| DMSerifDisplay-Regular.ttf | 76 580 | `8cc3643535edf039aa5d95440a8542735e9197e4f4b8d9303e980fefbf5ab616` |
| PinyonScript-Regular.ttf | 151 412 | `4aab130a6ed27f8b8117738c84a5602edf9300cdcc0651a9a65bf96f451ac29a` |
| PlusJakartaSans-Variable.ttf | 176 288 | `89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8` |
| Montserrat(-Variable).ttf | 744 936 | `0f7b311b2f3279e4eef9b2f968bcdbab6e28f4daeb1f049f4f278a902bcd82f7` |
| DejaVuSans.ttf | 759 720 | `57f73e11f51999432bf7ab22ce55b6f945d5eca1bf824404cfa9ec2e3718c84e` |
| DejaVuSans-Bold.ttf | 708 920 | `a4c5bc453ca281d90ea079e596da7ae0dfeb5777497c29ec254e76d97ff6f890` |
| GreatVibes-Regular.ttf | 457 588 | `8d509802186f1b51572531ecf313e8098f9a5bfdfaca93f0c9b34467f9982d15` |
| DMSerifText-Regular.ttf | 78 376 | `94b5fa7bac0f406cb3149512037f37ea21b55cecd732c3fd3a076260441399cd` |
| PlayfairDisplay[wght].ttf | 300 724 | `c40f2293766a503bc70cce9e512ef844a4ccb7cbcde792fe2ea31d191917d8d6` |

**Règle de régénération future :** avant toute phase d'implémentation, recalculer ces deux tableaux depuis les fichiers livrés ; pendant la phase, tout écart sur la liste B = arrêt et escalade fondateur ; en fin de phase, publier le manifeste « APRÈS » avec la liste des seuls fichiers A modifiés.
