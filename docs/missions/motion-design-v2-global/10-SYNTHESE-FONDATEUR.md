# 10 — Synthèse fondateur

**Mission accomplie dans son périmètre : recherche, audit et conception du Motion Design global, sans toucher à une seule ligne de production.** Le 30 décembre 2026, sur la base validée `8aca7fd` (branche `arena/6b6bb33a-vitrine-video`), les 9 packages livrés ont été extraits et lus, les 17 événements T3 confrontés au moteur réel, et 8 recherches externes documentées (Media3 officiel, Perfetto/AGI, techniques de montage et de typographie cinétique). Aucun commit, aucun push, aucun build, aucune CI, aucune modification de JSON/ZIP/police/musique/moteur/pipeline/rotation. `main` intact.

## 1. Ce qu'il faut retenir (les constats qui comptent)

1. **Votre patrimoine est sain et lisible.** 9 ZIPs techniques, 17 identités commerciales (dont les 9 Beauté servies par un seul package paramétré par métier), une chaîne de rendu commune unique. Les contrats sont honnêtes : T3 écrit lui-même que ses valeurs numériques sont des décisions moteur candidates, et `transition_timeline_approved=false` est toujours là — **la qualité créative des 17 transitions est la vôtre ; leurs chiffres ne sont pas encore approuvés**, et c'est normal : l'approbation se fera sur des rendus en Phase 4, pas sur des fichiers.
2. **L'écart le plus grave n'est pas dans vos gabarits, il est dans la chaîne :** en RESTAURATION-T2, les 6 transitions déclarées sont ignorées par le rendu (5/6 rendues différemment). Le plan propose le pilote `MDV2-RT2-DECLARE` pour le combler proprement, une transition à la fois, avec un témoin qui prouve l'absence de régression.
3. **La typographie cinétique n'a pas besoin d'invention :** les fenêtres existent (groupes T3 G01–G04 vérifiés au frame près dans le JSON), les mouvements sont nommés dans vos contrats. Le travail sera de les **rendre fidèlement**, avec une règle absolue : un prix et un numéro sont des valeurs intangibles — jamais de révélation qui laisse lire un montant intermédiaire faux, `FCFA` toujours soudé.
4. **E17 reste ce que vous avez exigé :** un assombrissement du fond, jamais un fondu noir intégral, sujet/CTA/WhatsApp pleins à la dernière frame. Le moteur ne sachant pas découper le sujet, nous ne promettrons jamais de fausse segmentation.
5. **La performance se vérifiera sur vos téléphones, pas dans des documents :** les effets sont classés P0/P1/P2 avec des seuils mesurables (rejet au-delà de +20 %), mais aucune mesure physique n'existe encore — « en attente » est dit partout où c'est vrai.

## 2. Ce qui a été perdu et régénéré (transparence)

Le sandbox ayant été réinitialisé entre les sessions, les travaux locaux non poussés des sessions précédentes (ancienne documentation Motion V2, instrumentation de mesure Phase 0 et sa revue) **ont disparu et ne sont pas revendiqués**. Cette mission les a régénérés depuis les sources à `8aca7fd` ; la Phase 0 (mesure) reste donc à réécrire avant tout nouvel effet — c'est la première ligne du plan (doc 08).

## 3. Décisions qui vous reviendront (rien n'est tranché à votre place)

1. **Timeline T3** : approuver ou corriger les valeurs numériques (Phase 4, sur rendus téléphone).
2. **COMMERCE-T2** : livrer des polices embarquées (portabilité) ou assumer le rendu système actuel.
3. **BEAUTE** : fournir Manrope / IBM Plex Mono déclarées mais absentes, ou faire des familles livrées l'identité officielle.
4. **Fins des gabarits sans mécanique de fin déclarée** (T2-R, T5-R, C-T2/C-T3/C-T4, BEAUTE) : fin de scène nue assumée ou stratégie de profil.
5. **Ordre des pilotes** proposés au doc 08 (C-T3 d'abord, puis `MDV2-RT2-DECLARE`), ou un autre gabarit prioritaire selon votre ressenti commercial.

## 4. Index des livrables (dossier `docs/missions/motion-design-v2-global/`)

| Document | Contenu |
|---|---|
| `01-INVENTAIRE-GLOBAL-GABARITS.md` | 9 ZIPs, 17 identités, réconciliation identité→package→plan→moteur→statut, chaîne de rendu commune |
| `02-AUDIT-INDIVIDUEL-TOUS-GABARITS.md` | Audit des 8 packages non-T3 (+ synthèse T3) : structure, palette exacte, polices et licences, fenêtres texte relevées |
| `03-MATRICE-GLOBALE-TRANSITIONS.md` | Les 17 événements T3 face au JSON maître et au moteur, niveaux de preuve 1–8, créatif vs numérique, E17 |
| `04-MATRICE-TYPOGRAPHIE-CINETIQUE.md` | Une animation par rôle dans les fenêtres protégées ; valeurs intangibles (prix/`FCFA`/numéros) ; vérification G01–G04 |
| `05-AUDIT-TIMELINES-ET-FINS.md` | Frame ledgers par gabarit (T1 : 785+115 documenté, non généralisé), fins, synchro A/V honnête |
| `06-ARCHITECTURE-MOTION-DESIGN-CIBLE.md` | Bibliothèque commune + profils par package, `TransitionSpec`, chaîne complète, gouvernance par preuves |
| `07-PERFORMANCE-ET-BUDGETS-ANDROID.md` | Classes P0/P1/P2 mesurables, budgets entrée de gamme, protocole Perfetto/AGI — aucun chiffre inventé |
| `08-PLAN-IMPLEMENTATION-GLOBALE.md` | Phases 0–4, pilotes nommés avec fenêtres, contrôles V1–V7, critères de rejet, risques |
| `09-MANIFESTE-PROTECTION-RESSOURCES.md` | Listes A (modifiable) / B (protégé justifié) + empreintes SHA-256 des 9 ZIPs et des polices |
| `10-SYNTHESE-FONDATEUR.md` | Le présent document |

## 5. Prochaine étape proposée (sur votre autorisation explicite)

Phase 0 (mesure et ledgers, aucun effet nouveau) puis Phase 1 (registre + profils à comportements inchangés), chacune avec revue avant tout rendu. Aucune de ces phases ne modifiera un ZIP, une police, une musique ou la rotation. En attendant votre décision, le dépôt reste exactement sur la base validée `8aca7fd`, et ce dossier documentaire est le seul ajout de la mission.
