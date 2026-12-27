# Contrats de données (maquette + huit packs historiques)

Statuts : **OBSERVÉ** (lu dans les sources/tests) · **DÉCLARÉ** (contrat WIRING_MAP/05) · **DÉDUIT** (signalé, à confirmer) · **INCONNU**.

## 1. Questionnaires (maquette) — OBSERVÉ

Source : `vitrine-video-app/src/main/assets/mockup/v17/suite/questions-v10.js` — `window.vitrineQuestionsV10` : 11 formats visibles au choix utilisateur : **t1, t2, t3, t4, r1, r2, r3, r4, b1, b2, b4**.

Format d'une question : `{id: q-*, fr, en, pfr, pen}` (pfr/pen = exemples FR/EN). `suite/suite.js` force `input.required=true` **au rendu** ; l'adapter de baseline (`livraison-moteur-adapter.js`) adapte ensuite **uniquement** l'attribut `required` aux flags du pack — **sans réécrire questionnaire ni devise**. La validation de soumission suit `required` adapté (valeur vide → blocage, focus sur le premier champ requis manquant).

Exemples (voir `DATA_CONTRACTS.json` pour l'intégralité) : `q-nom`, `q-produit`, `q-prix`, `q-accroche` (commerce), `q-promo`, `q-fin` (t4), `q-quartier`, `q-whatsapp` (tel).

## 2. Contrat des packs historiques (huit ZIP) — OBSERVÉ + DÉCLARÉ

Mapping **conservé et testé** (`tools/test_baseline_v17.js` — ne pas casser, ne pas complèter RESTAURATION-T4) :

| UI (maquette) | Pack historique | Fichier pack (SHA-256) |
|---|---|---|
| t1 | COMMERCE-T1 | `packages/COMMERCE-T1-2.0.0.zip` — `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` |
| t2 | COMMERCE-T2 | `packages/COMMERCE-T2-1.0.0.zip` — `2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e` |
| t3 | COMMERCE-T3 | `packages/COMMERCE-T3-1.0.0.zip` — `8c60f4a4dc3dea3582bafd62a802f0ce242c6c8474adbb9ffc819ce42aaf6871` |
| t4 | COMMERCE-T4 | `packages/COMMERCE-T4-1.0.0.zip` — `7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98` |
| r1 | RESTAURATION-T1 | `packages/RESTAURATION-T1-1.0.0.zip` — `ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76` |
| r2 | RESTAURATION-T2 | `packages/RESTAURATION-T2-1.0.0.zip` — `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` |
| r3 | RESTAURATION-T3 | `packages/RESTAURATION-T3-1.0.0.zip` — `b4a257a8888324faa0540610bae8ce04fdbb398cde6e6bee5c46b50689b8fd99` |
| r4 | RESTAURATION-T5 | `packages/RESTAURATION-T5-1.0.0.zip` — `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` |

**Aucun** `RESTAURATION-T4` n'existe ni dans le dépôt ni dans les huit. Les huit sont en `vitrine-video-app/src/main/assets/packages/` (octet-exact contre le commit de référence `781b3b2667ae18704f0f1ceaa3ceb06646556b37`, vérifié par `test_baseline_v17.js`). Le pack Beauté `BEAUTE-T1-1.0.1.zip` est conservé **hors** assets (`drafts/separation-baseline-781b3b2/archives-historiques/`, hash SHA-256 égal au blob Git `781b3b2`, vérifié par le test).

Champs par format (ordre canonique, `pack-contracts.json`) :
`t1/t2/t3` = q-nom, q-produit, q-prix, q-accroche, q-quartier, q-whatsapp ;
`t4` = q-nom, q-produit, q-prix, q-promo, q-fin, q-quartier, q-whatsapp ;
`r1/r2/r3` = q-nom, q-produit, q-prix, q-whatsapp, q-quartier, q-accroche ;
`r4 (=RESTAURATION-T5)` = q-nom, q-produit, q-accroche, q-prix, q-whatsapp, q-quartier.

## 3. Divergences d'optionalité UI ↔ packages (constatées, NON résolues en inventant)

`suite/suite.js` force `required=true` au rendu ; l'adapter baseline ajuste ensuite les attributs `required` selon le pack (lignes ~757-782 de `livraison-moteur-adapter.js`). Les divergences **documentées, non corrigées** (aucune valeur inventée, les ZIP ne sont pas modifiés) :

| Format.champ | UI (rendu) | Pack (`required`) | Pack (`requiredKey`) | Conséquence |
|---|---|---|---|---|
| t3.q-prix | requis au rendu, **relâché par l'adapter** | `false` | `false` | champ réellement facultatif |
| t4.q-fin | requis au rendu, relâché par l'adapter | `false` | **`true`** | facultatif côté UI mais clé `fin` toujours envoyée (même vide) au moteur — voir `test_baseline_v17.js` (`engineFields.fin === ''`) |
| r1.q-accroche | requis au rendu, relâché | `false` | `false` | champ réellement facultatif |
| r2.q-accroche | idem (placeholder pfr vide) | `false` | `false` | idem |
| r3.q-accroche | idem | `false` | `false` | idem |

Tous les autres champs présents dans les huit packs sont requis. Ces divergences sont des **faits constatés** ; les résoudre touche le moteur, pas la maquette.

## 4. Beauté (b1 / b2 / b4) — OBSERVÉ / DÉDUIT

| Format | Rendu maquette | Rendu par 781b3b2 | Pack historique |
|---|---|---|---|
| b1 | ✔ écran + 5 questions | ✔ écran de la maquette uniquement — **aucune opération de capture/montage** (garde-fou : `requestFilming/requestMontage` refusés, vérifié `test_baseline_v17.js`) | `BEAUTE-T1-1.0.1.zip` conservé hors APK (preuve) ; mapping « historique partiel » — non opérationnel |
| b2 | ✔ écran + 4 questions | ✘ **non rendu par 781b3b2** | aucun pack opérationnel ; « Beauty T2 » (BEAUTE-T2-3.0.0.zip) existe dans les sources historiques de validation WIRING_MAP/05, pas dans la baseline |
| b4 | ✔ écran + 4 questions | ✘ **non rendu par 781b3b2** | idem (BEAUTE-T4-ADAPTE-1.0.0.zip hors baseline) |

Ces formats **ne doivent pas être détournés vers un autre package**. Aucun `RESTAURATION-T4` ne doit être créé.

## 5. Scènes, audio, résultat — OBSERVÉ

- Scènes : `scenes/donnees-scenes.js` — `window.vitrineSceneData` : 11 scènes, 17 vidéos d'exemple, 12 audios ; consommé par `scenes/guide.html`.
- Résultat : `resultat/resultat.js` — état entrée `{requestId, creationId, videoId, progress, mode ∈ credits|express|pro|expire, credits, lang}` ; refus de progression décroissante (`Error('Progression du montage décroissante')`).
- Montage/progression : aucune page autonome ; rendue **dans** la page résultat. Progression attendue comme fixture/hôte (natif ou simulateur), jamais générée par un serveur.
- Crédits : `credits === 3 && mode === 'credits'` → « 3 crédits en cadeau » ; Express → « 1 crédit par vidéo » ; PRO → « illimité » ; `expire` → fin d'abonnement.

## 6. Schémas JSON (extraits, complets dans DATA_CONTRACTS.json)

```json
Question   : {"id": "^q-[a-z0-9-]+$", "fr": str, "en": str, "pfr"?: str, "pen"?: str} required [id,fr,en]
ResultState: {"requestId", "creationId", "videoId", "progress", "mode": "credits|express|pro|expire", "credits": int>=0|null, "language": "fr|en"}
SceneData  : {"source", "scenes[11]", "videos[17]", "audios[12]"}
```

Fixtures : **fictionnelles** (Boutique Élégance, 8 000 FCFA…) ; aucune donnée réelle.

## 7. Ce qui N'est PAS dans ce contrat

- Aucun appel HTTP sortant (voir SIMULATION_AND_SERVER_BOUNDARY.md).
- Aucune persistance cross-session côté maquette (sessionStorage `vv-scroll*` uniquement) ; le natif persiste hors JS.
- Aucune preuve runtime/device — ce document décrit des contrats, pas des exécutions.
