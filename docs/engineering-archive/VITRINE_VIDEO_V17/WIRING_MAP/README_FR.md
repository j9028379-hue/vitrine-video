# Cartographie de câblage VITRINE VIDÉO V1.7 — clôture documentaire

## Verdict

**MAPPING_COMPLETE_WITH_OPEN_DECISIONS** — cartographie fonctionnelle et technique consolidée pour revue du fondateur. Ce dossier n’autorise aucune modification de l’application, aucun build, aucun serveur/API ni paiement réel.

- Dépôt : `j9028379-hue/vitrine-video`
- Branche produit figée : `arena/dd66abee-vitrine-video`
- HEAD produit : `e28933a8bc66c92781b760546ae4f2fa6f5d2a1b`
- Branche documentaire : `architecture/v17-wiring-map`
- Périmètre d’écriture : `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/`

## Lire en premier

1. `00_MASTER_WIRING_MAP.json` — règles et compteurs.
2. `26_SCREEN_FEATURE_WIRING_MATRIX.json` — matrice écran/contrôle/événement/état/handler/bridge/natif/erreur/test.
3. `FORWARD_TRANSITION_PROOF_MATRIX.json` — adjudication individuelle des 71 sorties catalogue.
4. `01_SCREEN_ROUTE_CATALOG.json` — 29 écrans catalogue et deux états runtime supplémentaires.
5. `03_CONTROL_EVENT_BRIDGE_MATRIX.json` — 156 enregistrements, dont 15 sélecteurs historiques explicitement non actifs.
6. `08_ASSET_AUDIO_VIDEO_VOICE_INVENTORY.json` et `ASSET_ASSOCIATION_CLOSURE.json` — 431 ressources et leur disposition.
7. `10_OUTPUT_CREDITS_PASS_SHARE_SAVE.json` — contrat commercial et écarts Save/Share.
8. `12_ERROR_RECOVERY_MATRIX.json` — 65 erreurs, diagnostics techniques, récupération et copies FR/EN à approuver.
9. `15_CONTRADICTIONS_OPEN_DECISIONS.json` — décisions fondateur et blocages techniques.
10. `RUNTIME_AND_DEVICE_VALIDATION_PLAN.json` — plan de validation pour une mission ultérieure autorisée.
11. `MAPPING_COMPLETION_REPORT.json` — verdict et gates G0–G9.

## Résultats consolidés

- **29 écrans**, **156 contrôles** : 141 actifs reliés à leur source; 15 sélecteurs historiques absents du DOM actif et conservés comme `LEGACY_REMOVE_PENDING`.
- **71 sorties catalogue** : 52 déclencheurs retrouvés dans le code, 43 destinations exactes, 27 écarts de destination ou alias, 1 alias de démarrage sans action interactive. Preuve statique, pas des parcours exécutés sur téléphone.
- **431 ressources** : 396 associées par source/convention; 35 fichiers historiques ou alternatifs conservés sans consommateur V17 actuel prouvé. Aucune suppression.
- 11 motifs dynamiques développés en 60 occurrences / 54 chemins uniques, sans chemin absent.
- 144 audios archivés (142 MP3 + 2 WAV); les 134 MP3 de l’application correspondent tous à l’archive par SHA-256. Les dix fichiers supplémentaires sont huit voix historiques V10 et deux voix WAV dédiées à l’expiration payante.
- 136 combinaisons de guides (17 configurations × 4 scènes × 2 langues) résolues dans la cartographie; 49 paires MP4/WebM et 49 posters.
- Archive : 655 fichiers, 654 entrées SHA256SUMS. Le manifeste s’exclut lui-même; les 509 membres extraits correspondent tous au manifeste. Le ZIP conteneur n’a pas été re-haché indépendamment.
- 65 codes d’erreur : 49 diagnostics FR techniques retrouvés, 16 non retrouvés dans les sources inspectées. Aucun de ces constats ne vaut approbation UX; les 65 copies FR/EN restent à approuver.
- 8 workflows / 17 jobs; cinq timeouts manquants et aucune règle de concurrence/cancellation trouvée.

## Deux décisions du fondateur encore nécessaires

1. **OD-007 — Retour Android depuis le résultat :** quitter l’application (`EXIT_APP`) ou revenir au choix du secteur (`RETURN_TO_SECTOR`) ?
2. **OD-014 — Pass Boutique :** approuver un quota, une durée et des conditions, ou garder Boutique hors périmètre ?

## Blocages techniques avant commercialisation

Le parcours Web affiche Parle fort avant CameraX, mais le host natif ne bloque pas encore une ouverture CameraX qui contournerait sa confirmation. Save/Share locaux sont encore soumis à un contrôle réseau et le débit est accepté trop tôt par rapport au résultat réel de l’action. L’expiration payante n’a pas encore son écran/voix distincts. Les erreurs UX, le rollback des crédits, la reprise après fermeture du processus, les petits écrans/clavier et les parcours audio doivent encore être validés sur appareil.

## Limites de cette clôture

Aucun code de l’application ni asset n’a été modifié. Aucun build APK/AAB, test JVM, instrumentation, workflow CI, émulateur, téléphone, lecture audio ou rendu final n’a été exécuté. Le validateur Python a été mis à jour mais sa CLI n’a pas été lancée dans un checkout local. Ce dossier clôt la cartographie documentaire; il ne certifie pas une version commercialisable.

**Suite autorisable :** fermer OD-007 et OD-014, puis ouvrir une mission d’intégration distincte et tester chaque gate sur un téléphone Android réel.
