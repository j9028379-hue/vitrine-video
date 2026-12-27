# Règles des gabarits (« templates ») actuellement dans la maquette
**Correspondance avec les identifiants historiques (COMMERCE-T1…) : NON forcé** — la maquette affiche des identifiants courts t1..t4 / r1..r4 / b1,b2,b4 ; l'alignement gabarits ZIP historiques est hors de cette mission (matrice de correspondance ultérieure).
## Identifiants de la maquette (OBSERVÉ — `formats/formats.js`, `suite/questions-v10.js`, `suite/index.html?format=`)

| Identifiant UI (maquette) | Secteur | Questions | Médias | Titre FR (commerce/resto) |
|---|---|---|---|---|
| T1 | Commerce | 6 | images `formats/assets/commerce-1.webp` | Présente tes produits |
| T2 | Commerce | 6 | images `formats/assets/commerce-2.webp` | Montre tes nouveaux articles |
| T3 | Commerce | 6 | images `formats/assets/commerce-3.webp` | Montre comment utiliser ton produit |
| T4 | Commerce | 7 | images `formats/assets/commerce-4.webp` | Mets en avant tes promotions |
| R1 | Restauration | 6 | images `formats/assets/resto-1.webp` | Plat du jour |
| R2 | Restauration | 6 | images `formats/assets/resto-2.webp` | Avant / Après |
| R3 | Restauration | 6 | images `formats/assets/resto-3.webp` | Ton savoir-faire |
| R4 | Restauration | 6 | images `formats/assets/resto-4.webp` | Ta promo |
| B1 | Beauté | 5 | images `formats/assets/beaute-1.webp` | Beauté (salon / coiffure) |
| B2 | Beauté | 4 | images `formats/assets/beaute-2.webp` | Beauté |
| B4 | Beauté | 4 | images `formats/assets/beaute-4.webp` | Beauté |

## Gabarits historiques côté validation (DÉCLARÉ — TEMPLATE_JSON_CONTRACT / 05_TEMPLATE_PACKAGE_TARGET_MATRIX)

- 11 packages physiques (BEAUTE-T1-ADAPTE, BEAUTE-T2, BEAUTE-T4-ADAPTE, COMMERCE-T1..T4, RESTAURATION-T1,T2,T3,T5) — ciblage 20 ids / 19 supportés / 9 alias beauté ; BEAUTE-T4-ADAPTE absent de SUPPORTED_IDS (NE PAS ajouter silencieusement).
- Chaque fiche package (package_file, sha256, size, form.path) : voir WIRING_MAP/05_TEMPLATE_PACKAGE_TARGET_MATRIX.json packages[].
- Ces packages ZIP historiques n'ont pas été publiés sur ce commit (événements Google Drive historiques) ; ils restent une référence future.

## Règles transverses confirmées (OBSERVÉ)

- Tous les champs de questionnaire sont requis (`suite/suite.js` force `input.required=true`) — OBSERVÉ.
- Questionnaires par format : voir DATA_CONTRACTS.json (t1..t4, r1..r4, b1,b2,b4) — pfr/pen = exemples.
- Beauté : routes `etapes` construisent `format=b1|b2|b4` depuis specialty alias ; pas de « b3 ».
- Les quatre commerce affichent h2 `fr[]` ; restauration affiche aussi descFr[]/descEn[] (paragraphe).
- Scènes guidées : 11 scènes / 17 vidéos d'exemple / 12 audios (donnees-scenes.js) ; 4 scènes S1..S4 sont décrites dans le flux caméra ; durée cible par scène dans scenes/donnees-scenes.js.
- Variantes FR/EN complètes pour chaque question (fr/en + pfr/pen).

## Correspondance T ↔ historique (DÉDUIT — à confirmer avant toute intégration)

| Maquette | Historique probable | Statut |
|---|---|---|
| t1..t4 | COMMERCE-T1..T4 (mêmes rangs) | DÉDUIT (à recouper) |
| r1,r2,r3,r4 | RESTAURATION-T1,T2,T3,T5 ? | INCONNU (RESTAURATION-T4 invisible) |
| b1,b2,b4 | BEAUTE-T1-ADAPTE / BEAUTE-T2 / BEAUTE-T4-ADAPTE | DÉDUIT |

