# Cartographie de câblage VITRINE VIDÉO V1.7 — revue fondateur

## Verdict

**WIRING_MAP_WITH_OPEN_DECISIONS** — dossier documentaire pour revue fondateur. Il n’autorise ni implémentation, ni compilation, ni serveur, ni paiement réel. Attendre l’approbation explicite.

- Branche : `architecture/v17-wiring-map`
- Base documentaire : `f4a9988f335b8503a00b9a2a0bc7bdef3a1d8cbb`
- HEAD produit de référence : `e28933a8bc66c92781b760546ae4f2fa6f5d2a1b`
- Écritures limitées à `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/`.

## Lire dans cet ordre

1. `00_MASTER_WIRING_MAP.json` — invariants, compteurs, verdict.
2. `26_SCREEN_FEATURE_WIRING_MATRIX.json` — matrice de chaque écran, contrôle, événement/payload, état, handler, bridge, natif, destination, ressources, erreurs, tests et preuves.
3. `01_SCREEN_ROUTE_CATALOG.json` — les 29 écrans.
4. `03_CONTROL_EVENT_BRIDGE_MATRIX.json` — les 156 contrôles individuels.
5. `02_NAVIGATION_DIRECTED_GRAPH.json` — 71 sorties déclarées, 38 retours, 11 transitions natives, 8 interdictions. Les 71 sorties avant restent des déclarations catalogue : aucun déclencheur n’est individuellement prouvé.
6. `10_OUTPUT_CREDITS_PASS_SHARE_SAVE.json` — comportement actuel et contrat cible Save/Share des deux phases.
7. `15_CONTRADICTIONS_OPEN_DECISIONS.json` — politiques résolues, écarts techniques et choix fondateur restants.
8. `16_SOURCE_EVIDENCE_INDEX.json` — preuves EV001 à EV067 et blob SHAs.
9. `MAPPING_COMPLETION_REPORT.json` — compteurs et limites.

## Neuf diagrammes Mermaid

- `17_SYSTEM_CONTEXT_AND_PHASE_BOUNDARIES.mmd`
- `18_COMPLETE_USER_JOURNEY.mmd`
- `19_SCREEN_TO_FEATURE_WIRING.mmd`
- `20_SAVE_SHARE_TWO_PHASE_SEQUENCE.mmd`
- `21_CAMERA_CAPTURE_SEQUENCE.mmd`
- `22_RENDER_MONTAGE_MUSIC_PIPELINE.mmd`
- `23_CREDITS_PASS_AND_EXPIRATION_STATES.mmd`
- `24_ERROR_AND_RECOVERY_GRAPH.mmd`
- `25_GITHUB_ACTIONS_BOUNDED_PIPELINE.mmd`

## Règles fondatrices

**Phase 1 — APK locale TEST_ONLY :** aucun serveur/API/auth cloud/paiement réel et aucun gate Internet pour Save/Share. Save écrit le MP4 localement; Share remet le MP4 à Android Sharesheet. Réserver d’abord puis débiter après écriture vérifiée (Save) ou handoff OS sélectionné (Share); rollback en cas d’échec/annulation. Idempotence par `videoId`. Pas d’upload MP4.

**Phase 2 — serveur futur :** Internet sert à demander l’autorisation au clic. Le serveur vérifie compte/appareil/crédits/Pass et décide de l’état suivant. Android réalise ensuite le Save/Share local. Aucun upload MP4 implicite. Mission serveur/API distincte après validation de l’APK.

## Comptages de preuves

- 29 écrans; 156 contrôles : 141 reliés statiquement, 15 sélecteurs legacy absents du DOM actif, classés `LEGACY_REMOVE_PENDING`.
- 71 sorties forward du catalogue : **0/71 déclencheur source individuellement prouvé**.
- 38 retours UI/système documentés; 11 transitions natives décrites; 8 règles interdites.
- 20 targets checkpoint, 19 IDs live : `BEAUTE-T4-ADAPTE` est le package parent des trois aliases runtime spécialisés, pas un ID générique sélectionnable.
- 431 assets, 194 références statiques uniques, 237 fichiers sans association par fichier prouvée; ne pas les déclarer orphelins.
- 144 audios (142 MP3 +2 WAV), 48 voix, 96 audios de guides; 98 vidéos (49 paires), 136 combinaisons guide.
- 65 conditions d’erreur; 58 copies FR/EN restent à confirmer.
- 8 workflows/17 jobs; 5 sans timeout; aucune règle concurrency/cancel-in-progress relevée.

## Choix fondateur encore nécessaires

1. Android Back depuis le résultat : quitter l’application ou revenir au secteur ?
2. Pass Boutique : valider quota/durée/conditions ou le laisser hors périmètre ?

Le point Beauté T4 générique est résolu par les sources. OD-020 est fusionné dans OD-007.

## Limites

Aucun build APK/AAB, test produit, test Android, émulateur, simulation navigateur, écoute audio, workflow CI, serveur ou paiement n’a été exécuté. Le ZIP officiel n’a pas été re-haché indépendamment. Le validateur Python est inclus mais sa CLI n’a pas été exécutée sur un checkout local.

**La cartographie est prête pour revue du fondateur, pas pour l’intégration.**
