# 27 — Rapport de réconciliation statique Lot 17 / Android

**Date d’audit:** 2026-11-25
**Checkout:** `7f8710aaacc785c276b3d6709f16c94b1acdb647`
**Branche:** `arena/dd66abee-vitrine-video`
**Base de branche:** `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f`
**Statut de l’arbre au démarrage:** propre; ce passage ajoute uniquement des documents de réconciliation.
**Niveaux de preuve obligatoires pour ce livrable:**

- `CURRENT_SOURCE_PROOF` — le code, l’asset, le registre ou le hash nommé est présent dans le checkout courant.
- `CONTRACT_ONLY` — la valeur est déclarée par un contrat, manifeste, bridge ou test; aucune exécution n’est déduite.
- `ANDROID_DEVICE_UNPROVEN` — le parcours WebView, CameraX, rendu, stockage ou callback Android n’a pas été exécuté sur appareil/émulateur dans cette passe.
- `PRODUCTION_UNPROVEN` — aucun paiement réel, entitlement serveur, déploiement ou livraison externe n’est prouvé.

## Verdict court

Le checkout contient une chaîne native substantielle et cohérente sur le plan statique: le registre V10 expose 29 descripteurs; le bridge V17 corrèle et valide les opérations; `MainActivity` possède les frontières CameraX, revue, rendu privé, Save/Share et Pass local; le moteur universel sélectionne plusieurs formes de partitions et vérifie le post-rendu. La réconciliation est donc documentée comme **source/contrat câblé**, pas comme application Android exécutée.

Aucun build Gradle, APK, test instrumenté, WebView Android, CameraX réel, rendu Media3/OpenGL sur appareil, paiement ou livraison WhatsApp n’a été exécuté dans cette passe. **Niveaux:** `ANDROID_DEVICE_UNPROVEN` et `PRODUCTION_UNPROVEN`. Les états B–D du plan restent bloqués.

## Résultats contrôlés

| Domaine | Résultat courant | Qualification | Référence | Niveaux de preuve |
|---|---|---|---|---|
| V10 | 29 IDs sans doublon dans l’ordre officiel. | Source actuelle; visuel navigateur/contrat selon ligne. | `22_LINE_BY_LINE_CONNECTION_MATRIX.md` | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY` |
| V17 | Routes principales présentes; `s-pass`, `s-expire`, `s-review` sont des IDs bridge supplémentaires/normalisés. | Équivalence non bijective documentée, aucun asset inventé. | `23_V10_V17_ROUTE_MATRIX.md` | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| Packages | 19 IDs applicatifs résolus vers 11 ZIP; bytes/SHA recomputés. | Provenance physique actuelle; chargement APK non exécuté. | `24_ID_ZIP_PACKAGE_MATRIX.md` | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| Formulaires/guides | Variantes `champs`, `fields`, objet plat, tableaux et guides `scenes`/`ecrans` réconciliées avec le loader. | Compatibilité statique; pas de session marchande réelle. | `24_ID_ZIP_PACKAGE_MATRIX.md`, `04_FORMS_AND_CAPTURE_GUIDES.md` | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| Audio | 6 bibliothèques vault × 4 membres hors ZIP; packages avec 0/3/4 MP3 selon leur contrat; rotation reserve/commit dans le moteur. | Hash/profil/source seulement; écoute et mix final non observés. | `05_AUDIO_AND_ASSET_PROVENANCE.md`, `24_ID_ZIP_PACKAGE_MATRIX.md` | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| Native | requestId, ordre scènes 1–4, URI absolues, rendu ready vérifié, restore et terminal replay borné. | Code actuel; aucun callback Android exécuté. | `08_V17_HOST_PROTOCOL.md`, `07_ANDROID_RUNTIME_AND_SESSION_TRACE.md` | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| Commercial | 3 crédits test, Pass Express/Pro simulés, prix pays statiques, réservation par videoId. | Test-only; aucun paiement/entitlement/delivery réel. | `25_COMMERCIAL_ENTITLEMENT_MATRIX.md` | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |

## Écarts qui restent intentionnellement visibles

1. Le V10 `s-splash` n’a pas de page V17 équivalente: Android démarre directement sur `s-lang`.
2. `s-abo-choix`/`s-payer` sont regroupés sous `s-pass`; `s-result-express`/`s-result-pro` sous `s-result`; `s-fin-abo` se rapproche de `s-expire` sans reproduire toutes ses actions.
3. Le bridge reconnaît `s-echec` en lecture de localisation, mais la liste de restauration et `routeForScreen()` ne le traitent pas comme un écran restaurable équivalent aux écrans ordinaires.
4. `site/previsualisation/index.html` et `site/scenes/index.html` conservent les références `../sommaire.html` absentes du snapshot; elles restent des écarts historiques documentés et ne sont pas comblées par un fichier inventé.
5. Le snapshot de référence publié et les assets V17 embarqués ne sont pas byte-identiques sur 11 fichiers; ce rapport n’écrase pas cette différence.
6. `02_PACKAGE_INVENTORY.json` porte un HEAD historique dans son champ `checkout`; les matrices courantes utilisent explicitement le HEAD ci-dessus et les hashes des fichiers présents.

## Preuves déjà disponibles mais limitées

| Commande / source | Résultat conservé | Limite | Niveaux de preuve |
|---|---|---|---|
| `npm run test:v17-phase1` | PASS: hashes/dépendances/documents/runtime Lot 17. | Pas CameraX/Media3/appareil. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| `npm run test:v10-native-flow` | PASS: contrat JSDOM du flux natif. | Pas Android réel. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| `python3 tools/lot17_android_asset_audit.py` | PASS: frontière assets/références Android. | Pas APK. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| tests Worker/renderer existants | PASS selon le journal de session. | Pas WebView/CameraX/WhatsApp. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| lecture source/hash ZIP | 11 archives, manifests et membres contrôlés. | Ne prouve pas l’import sur appareil ni la lecture des médias. | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |

## Décision de scope

- Aucun Kotlin, JavaScript applicatif, package, asset ou contrat n’est modifié par cette réconciliation; les nouveaux fichiers sont des livrables documentaires. **Niveau:** `CURRENT_SOURCE_PROOF`.
- La contrainte « pas de build/APK/modification Kotlin avant validation de la matrice et levée explicite » reste active. **Niveau:** `ANDROID_DEVICE_UNPROVEN`.
- Le prochain geste admissible est une relecture/validation des matrices, puis, seulement après levée explicite, le plan B d’exécution Android décrit dans `26_ACCEPTANCE_CATEGORIES_PLAN.md`.

## Livrables

1. `22_LINE_BY_LINE_CONNECTION_MATRIX.md` — raccordement de chaque ligne V10.
2. `23_V10_V17_ROUTE_MATRIX.md` — 29 routes et alias/écarts V17.
3. `24_ID_ZIP_PACKAGE_MATRIX.md` — 19 IDs et 11 ZIP physiques.
4. `25_COMMERCIAL_ENTITLEMENT_MATRIX.md` — crédits, Pass, paiement et simulations.
5. `26_ACCEPTANCE_CATEGORIES_PLAN.md` — gates A/B/C/D.
6. `27_CURRENT_HEAD_RECONCILIATION_REPORT.md` — verdict et limites du HEAD courant.
