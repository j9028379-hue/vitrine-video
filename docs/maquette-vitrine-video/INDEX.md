# VITRINE VIDÉO — Documentation de la maquette interactive

**Statut du livrable :** documentation exhaustive de la **maquette actuelle** (interface de référence). Aucune intégration CameraX / moteur Android / ancien gabarit n'a été commencée ici. L'ancienne application (commit `781b3b2667ae18704f0f1ceaa3ceb06646556b37`, run Actions `47350885412`) fournit plus tard : CameraX, moteur de rendu, gabarits validés. Elle n'est ni recopiée ni reconstruite ici.

**Branche :** `arena/e215e9ae-vitrine-video` — **HEAD :** voir le commit publié avec ce dossier. **Aucun merge n'est effectué.**

## Emplacements

| Élément | Chemin |
|---|---|
| Racine des sources de la maquette | `vitrine-video-app/src/main/assets/mockup/v17/` |
| Point d'entrée | `etapes/index.html?ecran=langue&lang=fr` |
| Documentation (ce dossier) | `docs/maquette-vitrine-video/` |
| Simulateur navigateur (artefact local, **non publié** sur GitHub — trop gros) | `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html` |

## Commandes (vérifiées dans le dépôt)

```bash
# Lancer la maquette en local (serveur statique quelconque, ex.) :
python3 -m http.server 8080 -d vitrine-video-app/src/main/assets/mockup/v17
# puis ouvrir http://127.0.0.1:8080/etapes/index.html?ecran=langue&lang=fr

npm ci                # installe devDependencies (jsdom) — pour les tests de qualité
npm test            # = npm run test:screens-inventory && npm run test:v17-operational
npm run test:v17-phase1   # contrat Lot 17 (empreintes réalignées sur la publication dee688a)
node tools/check_screens_inventory.js   # contrôle déterministe 30+2+5=37
```

## Correspondance livrables → chemins réels (et statut des faits)

| Livrable | Rôle | Sources principales | Statut |
|---|---|---|---|
| INDEX.md | ce document | — | OBSERVÉ |
| SOURCE_MANIFEST.json | manifeste des sources + toolchain | mockup/v17 | OBSERVÉ |
| ASSETS_MANIFEST.json | 463 ressources (sha256/taille/rôle) | mockup/v17 | OBSERVÉ |
| SCREENS_INVENTORY.json | **37 entrées : 30 catalogue + 2 runtime (s-review, s-expire) + 5 overlays inline** | WIRING_MAP/01_SCREEN_ROUTE_CATALOG.json + balayage source | OBSERVÉ — contrôle `tools/check_screens_inventory.js` |
| SCREENS_REFERENCE.md | lecture rapide des écrans | id. | OBSERVÉ |
| USER_FLOWS.mmd | parcours (Mermaid) | WIRING_MAP/18_COMPLETE_USER_JOURNEY.mmd | OBSERVÉ |
| USER_FLOWS.json | graphe machine : 69 transitions + 41 retours | WIRING_MAP/02_NAVIGATION_DIRECTED_GRAPH.json | OBSERVÉ |
| DATA_CONTRACTS.md / .json | questionnaires (10 formats), scènes, contrat résultat | suite/questions-v10.js ; scenes/donnees-scenes.js ; resultat/resultat.js | OBSERVÉ (+déclaré pour TEMPLATE_JSON) |
| CAMERA_SIMULATION.md | caméra simulée vs CameraX futur | scenes/, avant-tournage/, WIRING_MAP/06_CAMERA_SESSION_CAPTURE_FLOW.json | SIMULÉ / DÉDUIT |
| PREVIEW_PROGRESS_EDIT_RESULT.md | résultat/progression/règles | resultat/, suite/, etapes/ | OBSERVÉ (+SIMULÉ) |
| TEMPLATE_RULES.md | règles des 10 gabarits visibles | formats/, 05_TEMPLATE_PACKAGE_TARGET_MATRIX.json | OBSERVÉ (+déclaré) |
| COMMUNICATION_CONTRACTS.md | événements `vitrine:*`, bridge | mockup js, android-v17-bridge.js | OBSERVÉ |
| PASSES_SUBSCRIPTIONS_CREDITS.md | passes/abo/crédits/paiement simulé | pass/, pays/, etapes (abonnement*), renouvellement/ | SIMULÉ + OBSERVÉ |
| SIMULATION_AND_SERVER_BOUNDARY.md | ce qui est local/simulé/futur serveur | vitrine-server/ (non câblé), pass.js | OBSERVÉ + INCONNU |
| RUNBOOK.md | reproduction depuis un clone | package.json, outils du dépôt | OBSERVÉ (partiel) |
| TEST_MATRIX.md | matrice de tests | package.json scripts, WIRING_MAP/13_TEST_TRACEABILITY_MATRIX.json | OBSERVÉ + manuel |
| DATA_CONTRACTS.md | contrats de données détaillés (huit packs, optionnalité UI/packages, b1/b2/b4) | pack-contracts.json, suite/, questions-v10.js | OBSERVÉ (+DÉDUIT) |
| tools/check_screens_inventory.js | contrôle déterministe 30+2+5=37 | SCREENS_INVENTORY.json | LOCAL |
| tools/verify_publication_assets.js | vérification publication : 463 actifs + 8 ZIP + gel SHA-256 | ASSETS_MANIFEST.json, baseline | LOCAL |
| OPEN_QUESTIONS.md | inconnues et limites | WIRING_MAP/15_CONTRADICTIONS_OPEN_DECISIONS.json + observations | OBSERVÉ |

## Limites connues (voir OPEN_QUESTIONS.md)

- Aucune capture réelle (Caméra/WebView) n'est simulée visuellement : la maquette montre des **vidéos d'exemple** ; l'écran « Parle fort » et les scènes guident la prise.
- Paiement = simulation (`openSimulation`, aucun paiement réel) ; crédits/pass = logique locale.
- Aucune recette navigateur/appareil n'a été rejouée dans cette mission ; les preuves archivées sont historiques.
- Le simulateur intégré (131 Mo) est un artefact local, pas un livrable Git.

## Événements et points d'accès fréquents

- Événements : `vitrine:etapes-action`, `vitrine:pays-action`, `vitrine:pass-action`, `vitrine:suite-action`, `vitrine:parcours-action`, `vitrine:formats-action`, `vitrine:presentation-action`, `vitrine:avant-tournage-action`, `vitrine:scene-action`, `vitrine:review-action`, `vitrine:result-action`, `vitrine:renouvellement-action`, `vitrine:host-request`, `vitrine:pass-audio-error` (inventaire détaillé dans COMMUNICATION_CONTRACTS.md).
- Passage de l'état vers le natif : `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` (demande de caméra, render, paiement simulé et EXIT_APP en retour).
