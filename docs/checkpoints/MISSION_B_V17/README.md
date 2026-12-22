# Mission B V1.7 — inventaires réels calibrés

**Date de calibration : 2026-11-25.** Cette date ne réécrit pas le rapport historique du 2026-11-25.

## Périmètre constaté

- ZIP packages présents : **11**.
- Plans montage hashés : **11** entrées package, **11** empreintes distinctes.
- Catalogue global déclaré : **30** pistes et **31** versions audio.
- Fichiers scellés sous `assets/music` (hors catalogue global) : **30**.

## Packages

| package | templateId | version | zip SHA-256 | plan montage | questions | guide |
|---|---|---:|---|---|---:|---:|
| `BEAUTE-T1-ADAPTE-1.0.0.zip` | `BEAUTE-T1-ADAPTE` | 1.0.0 | `79bdaed0b2e39629…` | `montage/partition.json` / `1ce4c5c3de6f9e2a…` | 5 | 12 |
| `BEAUTE-T2-3.0.0.zip` | `BEAUTE-T2` | 3.0.0 | `05f38258ea5c483c…` | `templates/beauty/beaute-t2/montage/contrat-candidat.json` / `6fddbf696f054ea4…` | 4 | 12 |
| `BEAUTE-T4-ADAPTE-1.0.0.zip` | `BEAUTE-T4-ADAPTE` | 1.0.0 | `620c0cd0b8890733…` | `templates/beauty/beaute-t4/montage/contrat-candidat.json` / `d44c1b9bf207a56b…` | 4 | 12 |
| `COMMERCE-T1-2.0.0.zip` | `COMMERCE-T1` | 2.0.0 | `e916aabedc76d078…` | `templates/commerce/commerce-t1/montage/contrat-candidat.json` / `57b1a85a11a45415…` | 6 | 4 |
| `COMMERCE-T2-1.0.0.zip` | `COMMERCE-T2` | 1.0.0 | `2701b6de07e9446a…` | `reverse-engineering/effets.json` / `676a237374e425e8…` | 6 | 12 |
| `COMMERCE-T3-1.0.0.zip` | `COMMERCE-T3` | 1.0.0 | `8c60f4a4dc3dea35…` | `montage/partition.json` / `7bb5cf1d82d513eb…` | 6 | 12 |
| `COMMERCE-T4-1.0.0.zip` | `COMMERCE-T4` | 1.0.0 | `7cb0971386d9797e…` | `montage/partition.json` / `70dde8a1e0bd73d9…` | 7 | 12 |
| `RESTAURATION-T1-1.0.0.zip` | `RESTAURATION-T1` | 1.0.0 | `ce24c214d3a2e3f9…` | `templates/restauration/restauration-t1/montage/contrat-candidat.json` / `3dc206d8ece17962…` | 6 | 12 |
| `RESTAURATION-T2-1.0.0.zip` | `RESTAURATION-T2` | 1.0.0 | `15d1fbaaf8932310…` | `templates/restauration/restauration-t2/montage/contrat-candidat.json` / `3941a03e4b037f92…` | 6 | 12 |
| `RESTAURATION-T3-1.0.0.zip` | `RESTAURATION-T3` | 1.0.0 | `b4a257a8888324fa…` | `templates/restauration/restauration-t3/montage/contrat-candidat.json` / `f59dd7a537e05cb3…` | 6 | 12 |
| `RESTAURATION-T5-1.0.0.zip` | `RESTAURATION-T5` | 1.0.0 | `6f3524e06f6263f3…` | `templates/restauration/restauration-t5/montage/contrat-candidat.json` / `241269da2be0c0e3…` | 6 | 12 |

## Couverture montage

Le seul profil actuellement prouvé par package est le plan natif extrait et hashé. Aucun profil donneur n’est marqué compatible tant qu’un adaptateur n’a pas validé scènes, réponses, assets, fenêtres, transitions, effets et capacités. Le résultat mesuré est donc `MONTAGE_ROTATION_12_COVERAGE_BLOCKED`, avec la matrice complète dans `coverage_matrix.json`; aucun doublon n’est utilisé pour atteindre 12.

| targetTemplateId | package natif | profils valides prouvés | statut |
|---|---|---:|---|
| `COMMERCE-T1` | `COMMERCE-T1` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `COMMERCE-T2` | `COMMERCE-T2` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `COMMERCE-T3` | `COMMERCE-T3` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `COMMERCE-T4` | `COMMERCE-T4` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `RESTAURATION-T1` | `RESTAURATION-T1` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `RESTAURATION-T2` | `RESTAURATION-T2` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `RESTAURATION-T3` | `RESTAURATION-T3` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `RESTAURATION-T5` | `RESTAURATION-T5` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-T1-ADAPTE` | `BEAUTE-T1-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-T2` | `BEAUTE-T2` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-T4-ADAPTE` | `BEAUTE-T4-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-COIFFEUR-T1` | `BEAUTE-T1-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-COIFFEUSE-T1` | `BEAUTE-T1-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-ESTHETICIENNE-T1` | `BEAUTE-T1-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-COIFFEUR-T2` | `BEAUTE-T2` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-COIFFEUSE-T2` | `BEAUTE-T2` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-ESTHETICIENNE-T2` | `BEAUTE-T2` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-COIFFEUR-T4` | `BEAUTE-T4-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-COIFFEUSE-T4` | `BEAUTE-T4-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |
| `BEAUTE-ESTHETICIENNE-T4` | `BEAUTE-T4-ADAPTE` | 1 | `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` |

## Musique

Le nombre réel du catalogue partagé est conservé dans `music_inventory.json`; il n’est pas hardcodé par le moteur. Les licences déclarées, versions, hashes et sources sont conservés. L’éligibilité par `targetTemplateId` reste déterminée par le registre runtime (licence explicite + compatibilité + fichier vérifié), et un pool vide ou non démontré doit bloquer clairement.

## Questionnaires

Les comptes et clés par package sont dans `questionnaire_inventory.json`. Les alias Beauty restent séparés dans la matrice visible→package; aucune question donneuse n’est importée.

## Livrables d’audit V1.7

Les sept rapports structurés requis par la directive, suivis du rapport de remédiation post-audit, sont les suivants :

- `ENGINEERING_INVENTORY.json`
- `UNIVERSAL_MONTAGE_COMPATIBILITY.json`
- `UNIVERSAL_MUSIC_CATALOGUE_AND_ROTATION.json`
- `QUESTIONNAIRE_ADAPTER_MAP.json`
- `INTERACTIVE_MOCKUP_SURGICAL_INTEGRATION_MAP.json`
- `ROTATION_ASSIGNMENT_AND_RENDER_CONTRACT.json`
- `PREBUILD_ACCEPTANCE_REPORT.json`
- `REMEDIATION_REPORT_AFTER_PREBUILD_AUDIT.json`

Le verdict de référence est `PREBUILD_GATE_INCOMPLETE`, `implementation_ready=false` et `build_authorized=false`. Le rapport de remédiation distingue les corrections source statiques des preuves runtime non exécutées. Le statut historique `PREPARED_FOR_BUILD_2026-11-25.md` est conservé comme trace supersédée.

## Limites de preuve

- Inventaire statique réalisé sans compilation, APK/AAB, installation Android ni workflow de build.
- Les durées décodées/codec réel des fichiers scellés ne sont pas déclarés comme mesurés ici; ils restent à vérifier par le pré-vol/Media3.
- La couverture 12 est bloquée jusqu’à validation d’adaptateurs réels; le code doit refuser de masquer ce manque.
