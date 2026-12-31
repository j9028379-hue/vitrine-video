# 08 — Plan d'implémentation globale

**Ce plan est un document de conception.** Il ne déclenche rien : aucun code n'est écrit, aucun commit/push, aucun build, aucun workflow pendant cette mission. Toute exécution future suivra les règles héritées : une variable à la fois, `run_emulator: false` pour les compilations, jamais de push pour contourner une absence d'environnement, jamais de test déclaré PASS sans exécution réelle.

## 1. Phases

### Phase 0 — Mesure (préalable à tout effet)

- Réécrire et relire le journal de durées par phases perdu dans le reset du sandbox (désactivé par défaut, `System.nanoTime` local, aucune donnée commerciale journalisée, neutralité stricte mode désactivé prouvée par revue) — périmètre : point d'entrée unique du rendu + pipeline + shader de scène.
- Figer le **ledger de frames** calculé (doc 05) dans le `RenderPlan` pour les 9 packages : totaux, sources, gels, poignées lues/non exportées, non lues, débuts CTA/gel/fondu, dernière frame.
- **Porte de sortie :** ledger reproductible sur les 9 packages en JVM ; aucun rendu modifié.

### Phase 1 — Registre + profils (sans aucun nouvel effet visuel)

- Introduire `MotionDesignRegistry` + `MotionProfile` par package (doc 06), mappings vocabulaires relevés au doc 02 (T2-R « plume/lever/vague », C-T1 noms d'effets, Beauté coupes nommées, T5 swipe/whip), palettes par rôles.
- Brancher les effets **déjà rendus** (modes 18/19/20, coupes, fondus, voiles, zooms) derrière le registre, à comportement identique, avec jumeau de test avant/après.
- Combler les trous documentaires signalés : C-T2 polices embarquées (décision fondateur : livrer ou assumer le système), écart polices BEAUTE (Manrope/IBM Plex Mono déclarées absentes), chemins `docs/assets/` de C-T3/C-T4.
- **Porte de sortie :** suite existante verte (340 tests de référence à maintenir), rendus inchangés (comparaison de captures sur téléphone), registre portant pour chaque effet classe de coût + niveau de preuve honnêtes.

### Phase 2 — Pilotes (un gabarit, une famille, un effet à la fois)

Pilotes préparés par l'audit (specs existantes des missions antérieures, fenêtres relevées) :

| Pilote | Gabarit | Effet | Fenêtre | Contrôles clés |
|---|---|---|---|---|
| `MDV2-CT3-MOSAIC` | COMMERCE-T3 | Grille 4×3 en tuiles échelonnées | 420–436 (16 f) | Ordre/stagger paramétrés ; coût P1 ; jamais sur le cœur stable |
| `MDV2-CT3-RUBAN` | COMMERCE-T3 | Ruban clair traversant | 630–644 (15 f) | Couleur par rôle de profil (`#F06B2D` relevé), pas de couleur moteur en dur |
| `MDV2-CT3-ZOOM` | COMMERCE-T3 | Zoom produit | 180–197 (18 f) | Ancre produit ; trajectoire bornée |
| `MDV2-CT3-TYPO` | COMMERCE-T3 | Typographie cinétique prix | Fenêtre prix existante | **Valeur intangible** : bloc complet, `FCFA` soudé, aucun préfixe trompeur (doc 04) |
| `MDV2-RT2-DECLARE` | RESTAURATION-T2 | Transitions déclarées rendues fidèlement (écart G1) | A 0–12, B 174–185, C 294–305, D 414–425, E 519–530, F 624–635 (fenêtres de jointure) ; **E = témoin : rendu inchangé** | Un seul des six à la fois ; comparaison déclarée vs rendue frame par frame ; E prouve l'absence de régression parasite |

Chaque pilote : preuve niveau 4 (JVM) → niveau 5 (shader) → **captures niveau 6 relues par le fondateur sur téléphone** → mesure niveau 7 (doc 07) → approbation 8 ou rejet. Aucun pilote ne se généralise sans les niveaux 6+7.

### Phase 3 — Généralisation par familles

Ordre proposé (du moins risqué au plus coûteux) : `HARD_CUT`/coupes nommées (Beauté, C-T4) → `SOFT_BLEND`/`VEIL` → texte cinétique rôle par rôle (doc 04 : prix/téléphone globaux d'abord, cascades ensuite) → `FLASH` → `PANELS` (mode 19 existant, profils) → `TILES` → `MASK_GEOMETRIC` → `WHIP` → `ZOOM_RADIAL` → `SELECTIVE_COLOR` → `RADIAL_BLUR` (P2, downsample obligatoire) → stratégies `FINALE` (gel T1 conservé ; E17 assombrissement ; fermeture C-T1). Chaque famille : un package d'abord (celui dont le contrat la déclare le mieux), preuve complète, puis profilage des autres.

### Phase 4 — Approbation des timelines

- Présenter au fondateur des **rendus** (pas des chiffres) des fenêtres T3 E01–E17 concernées par les pilotes, pour obtenir enfin `transition_timeline_approved=true` — ou des valeurs corrigées, inscrites alors dans le profil T3 (jamais dans le ZIP).
- Décider les fins non déclarées (T2-R, T5-R, C-T2/C-T3/C-T4, BEAUTE) : fin S4 nue assumée ou stratégie de profil explicite.
- Décider le sort de l'écart G1 résiduel et des `source_effect_events` R-T1 (lecture future sous profil, ou abandon documenté).

## 2. Contrôles qualité (V) — répétés à chaque pilote

| Contrôle | Vérifie | Échec = |
|---|---|---|
| V1 Per-split | L'effet n'existe que dans sa fenêtre déclarée (aucune fuite ±1 frame) | Rejet |
| V2 Continuité | Aucune frame noire/cassée créée ; couverture complète prouvée | Rejet |
| V3 Zéro flash parasite | Aucun pic isolé hors coupe ; seuils W3C 2.3.1 respectés | Rejet |
| V4 Lisibilité | Planchers V2 appliqués, aucun chevauchement résiduel (`UNRESOLVED_OVERLAP`/`CANVAS_OVERFLOW` = 0), texte jamais hors fenêtre | Rejet |
| V5 Valeurs intangibles | Prix/téléphone : aucune valeur intermédiaire lisible différente ; `FCFA` soudé ; séparateurs exacts | Rejet immédiat |
| V6 Budget | Surcoût ≤ seuil de classe (doc 07) ; au-delà de +20 % total : rejet ou repli nommé | Rejet/repli |
| V7 Témoin | Le témoin du pilote (ex. E de `MDV2-RT2-DECLARE`) est pixel-identique avant/après | Blocage global |

## 3. Règles d'exécution héritées (rappel contraignant)

- `run_emulator: false` sur toute compilation future ; builds uniquement via la CI du dépôt, jamais de push pour « faire passer » faute d'environnement local.
- Une variable à la fois : un pilote = un gabarit × une famille × un effet ; tout écart de périmètre = nouveau pilote.
- Les 9 ZIPs, JSON, polices, musiques et le catalogue restent intacts (doc 09) : tout paramètre créatif nouveau vit dans les **profils de code**, pas dans les assets livrés.
- Aucune donnée commerciale journalisée ; les mesures sont locales, techniques, désactivées par défaut.
- État « mesure physique en attente » tant qu'aucun téléphone n'a produit les niveaux 6–7 : les communications au fondateur distinguent toujours *déclaré / évalué / rendu / mesuré / approuvé*.

## 4. Risques principaux et parades

| Risque | Parade prévue au plan |
|---|---|
| Écart G1 répété (déclaré ≠ rendu) sur d'autres familles | Registre avec niveau de preuve par effet ; V7 témoin ; fail-fast façon C-T2 |
| Dérive des polices variables (poids rendu ≠ déclaré) | Contrôle pixels des graisses en Phase 1 ; rôles sensibles portés par fichiers dédiés quand ils existent |
| Coût P2 sur téléphone modeste + chaleur | Classes bornées, downsample, A/B thermique, repli nommé (doc 07) |
| « Améliorer » un gabarit contre son identité (ex. T5 sobre) | Profils par package ; toute famille non déclarée dans un contrat/package exige une décision de profil explicite |
| Timeline T3 figée par habitude sans approbation | Phase 4 : approbation sur rendus, valeurs dans le profil, `transition_timeline_approved` mis à jour seulement alors |
