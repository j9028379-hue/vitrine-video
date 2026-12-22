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
| `BEAUTE-T1-ADAPTE-1.0.0.zip` | `BEAUTE-T1-ADAPTE` | 1.0.0 | `ff2c5474ae7a3d22…` | `montage/partition.json` / `967324c749d8f448…` | 4 | 12 |
| `BEAUTE-T2-3.0.0.zip` | `BEAUTE-T2` | 3.0.0 | `05f38258ea5c483c…` | `templates/beauty/beaute-t2/montage/contrat-candidat.json` / `6fddbf696f054ea4…` | 4 | 12 |
| `BEAUTE-T4-ADAPTE-1.0.0.zip` | `BEAUTE-T4-ADAPTE` | 1.0.0 | `620c0cd0b8890733…` | `templates/beauty/beaute-t4/montage/contrat-candidat.json` / `d44c1b9bf207a56b…` | 4 | 12 |
| `COMMERCE-T1-2.0.0.zip` | `COMMERCE-T1` | 2.0.0 | `e916aabedc76d078…` | `templates/commerce/commerce-t1/montage/contrat-candidat.json` / `57b1a85a11a45415…` | 6 | 4 |
| `COMMERCE-T2-1.0.0.zip` | `COMMERCE-T2` | 1.0.0 | `2701b6de07e9446a…` | `reverse-engineering/effets.json` / `676a237374e425e8…` | 6 | 12 |
| `COMMERCE-T3-1.0.0.zip` | `COMMERCE-T3` | 1.0.0 | `8c60f4a4dc3dea35…` | `montage/partition.json` / `7bb5cf1d82d513eb…` | 6 | 12 |
| `COMMERCE-T4-1.0.0.zip` | `COMMERCE-T4` | 1.0.0 | `1ed1f049a6f3a3f2…` | `montage/partition.json` / `70dde8a1e0bd73d9…` | 7 | 12 |
| `RESTAURATION-T1-1.0.0.zip` | `RESTAURATION-T1` | 1.0.0 | `ce24c214d3a2e3f9…` | `templates/restauration/restauration-t1/montage/contrat-candidat.json` / `3dc206d8ece17962…` | 6 | 12 |
| `RESTAURATION-T2-1.0.0.zip` | `RESTAURATION-T2` | 1.0.0 | `15d1fbaaf8932310…` | `templates/restauration/restauration-t2/montage/contrat-candidat.json` / `3941a03e4b037f92…` | 6 | 12 |
| `RESTAURATION-T3-1.0.0.zip` | `RESTAURATION-T3` | 1.0.0 | `b4a257a8888324fa…` | `templates/restauration/restauration-t3/montage/contrat-candidat.json` / `f59dd7a537e05cb3…` | 6 | 12 |
| `RESTAURATION-T5-1.0.0.zip` | `RESTAURATION-T5` | 1.0.0 | `6f3524e06f6263f3…` | `templates/restauration/restauration-t5/montage/contrat-candidat.json` / `241269da2be0c0e3…` | 6 | 12 |

## Couverture montage

La matrice est maintenant régénérée dans `coverage_matrix.json` et `ROTATION_12_POSITION_STATIC_EVIDENCE.json` : **20 cibles × 12 positions** au niveau du contrat source statique. La position 1 est le `RenderPlan` natif du package cible; les positions 2 à 12 sont les onze positions de la recette engine-only versionnée `INTERNAL-V17-CREATIVE@1.0.0`.

Chaque position interne part du vrai `targetPackage.renderPlan`, modifie uniquement `shotId`, viewport, motion et `viewportKeyframes`, puis conserve les bornes de scènes, fenêtres source/sortie, transitions, effets, overlays, captures et réponses de la cible. Aucun ZIP marchand n’est réécrit, aucune réponse/capture donneuse n’est importée et l’identifiant interne n’est pas un format visible.

| couverture | valeur |
|---|---:|
| cibles visibles | 20 |
| positions planifiées par cible | 12 |
| position native | 1 |
| positions `INTERNAL-V17-CREATIVE` | 11 |
| plans package réels hashés | 11 |
| statut source | `READY` / `STATIC_SOURCE_CONTRACT` |

Le statut `READY` ci-dessus ne vaut pas preuve Android : compilation, tests JVM/Android, décodage PCM réel par Media3, APK, installation et device restent explicitement non exécutés jusqu’au double verrou d’autorisation.

## Musique

Le catalogue partagé est contrôlé en échec fermé à **30 chansons et 31 versions** (`GlobalMusicCatalog.EXPECTED_TRACK_COUNT` / `EXPECTED_AUDIO_VERSION_COUNT`). Les licences, attributions, sources intégrées, hashes et durées jouables sont conservés. Le registre runtime refuse tout pool qui ne contient pas exactement ces 30 identités et 31 versions éligibles; la matérialisation impose ensuite l’intégrité fichier et le gate PCM avant le commit durable.

## Questionnaires

Les comptes et clés par package sont dans `questionnaire_inventory.json`. Les alias Beauty restent séparés dans la matrice visible→package; aucune question donneuse n’est importée. Les conditions sont maintenant évaluées dans `TemplateFormSpec.evaluateVisibility`, dans `TemplateJobAssembler.validateResponses` et dans le bridge WebView (`evaluateNativeFormVisibility`), avec une preuve browser dédiée `tools/test_v17_visibility_contract.js`.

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
- La couverture 12 est prouvée au niveau source statique par la recette engine-only; sa matérialisation Android/Media3 reste à exécuter après autorisation et ne doit pas être confondue avec cette preuve.
