# Source du manifeste v17-avant-separation.sha256

**État courant :** 463 entrées, régénérées le 2026-12-27 depuis l'arbre de travail synchronisé sur le commit publié **`bfa5515e78cc8d1ecf837ec0eff84684de0c6518`** (parent du commit de publication `dee688a`), notamment `mockup/v17/android-v17-bridge.js` (SHA-256 `1db7cb9993c36f1086950975dc5e15b109be0eb4d45483793fcff9993c926bee`).

**Historique :** le fichier avait été généré le 2026-12-26 (commit aa96f44 « Intégrer la baseline historique et V17 », script `isolate_baseline.py`) — 458 entrées, empreintes obsolètes (la validation `npm run test:baseline-v17` échouait en conséquence de la passe de corrections du 2026-12-27 : bridge réécrit + 5 nouveaux fichiers tap-guide/apercu-gratuit/PNGs + index.html Show…).

**Choix retenu (mission clôture publication) :** la paire de références est maintenant cohérente avec le parent annoncé de la publication : le contenu maquette de `bfa5515` est identique au contenu de `dee688a` (commit documentation). Le format `sha256<space><space>path` est conservé tel quel pour que `tools/test_baseline_v17.js` continue de vérifier chaque chemin et chaque hash. **Aucun fichier de la maquette n'est modifié ; aucune assertion n'est supprimée.**

**Vérification :** `npm run test:baseline-v17` doit passer (voir RUNBOOK / rapport de publication).
