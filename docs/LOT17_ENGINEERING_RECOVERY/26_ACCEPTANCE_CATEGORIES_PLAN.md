# 26 — Plan d’acceptation Catégories A / B / C / D

> Convention de ce dossier pour le checkout `7f8710aaacc785c276b3d6709f16c94b1acdb647`. Les catégories ne sont pas un score de qualité; elles séparent les preuves statiques, runtime, commerciales et de production afin d’éviter de transformer un contrat lisible en claim exécuté.
**Niveaux de preuve obligatoires pour ce livrable:**

- `CURRENT_SOURCE_PROOF` — le code, l’asset, le registre ou le hash nommé est présent dans le checkout courant.
- `CONTRACT_ONLY` — la valeur est déclarée par un contrat, manifeste, bridge ou test; aucune exécution n’est déduite.
- `ANDROID_DEVICE_UNPROVEN` — le parcours WebView, CameraX, rendu, stockage ou callback Android n’a pas été exécuté sur appareil/émulateur dans cette passe.
- `PRODUCTION_UNPROVEN` — aucun paiement réel, entitlement serveur, déploiement ou livraison externe n’est prouvé.

## Définitions et état au 2026-11-25

| Catégorie | Périmètre | Preuve attendue | État actuel | Gate de sortie | Niveaux de preuve |
|---|---|---|---|---|---|
| **A — Réconciliation statique** | Registry V10, routes V17, ponts, assets, IDs/packages, schémas, parseurs, règles de session et ledger local. | Fichier source actuel, hash recomputé, matrice, test de contrat déterministe. | **FAIT pour le périmètre lu.** Les six livrables de ce dossier complètent la trace. | Relecture des tables; aucun « runtime pass » ne peut être déduit de A. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY` |
| **B — Exécution Android non commerciale** | Build candidate, WebView, routes, CameraX, permission micro/caméra, revue, retake, quatre captures réelles, Media3/OpenGL, post-vérification, restore, stockage privé. | APK identifiable, logs requestId, captures réelles SHA, MP4/rapport/contrôle, vidéo vérifiée, reprise après interruption sur émulateur/appareil. | **BLOQUÉ / NON EXÉCUTÉ.** Contrainte persistante: pas de build Gradle, APK, WebView Android, caméra ou appareil avant levée explicite. | Parcours quatre scènes sur au moins un appareil cible + reprise et échec non destructif; aucune donnée synthétique acceptée. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| **C — Sortie, crédits et commerce** | Save, Share/chooser, MediaStore/DocumentProvider, ledger crédits/Pass, réseau, prix, activation et erreurs. | Tests Android isolés avec opérations idempotentes, read-back, reservation/commit/release, logs sans données marchand; puis preuve de hand-off séparée de livraison. | **C partiellement câblé, non qualifié.** Simulation locale seulement; aucun paiement, export device ou WhatsApp effectué. | Fixture candidate verte; pour production, remplacer le ledger et obtenir fournisseur/serveur/receipts. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| **D — Production / livraison** | Paiement réel, entitlement serveur, droits médias/voix, confidentialité, observabilité, release/signature, distribution, support et livraison externe. | Contrats opérés, secrets hors dépôt, APK release signé, matrice devices, runbook, reçus et preuves de service. | **NON DÉMARRÉ / HORS PREUVE DU CHECKOUT.** | Go produit indépendant signé par le fondateur; les docs statiques ne suffisent pas. | `PRODUCTION_UNPROVEN` |

## Plan séquencé

### A — maintenant, sans toucher au code applicatif (`CURRENT_SOURCE_PROOF` / `CONTRACT_ONLY`)

- [x] Figer `HEAD=7f8710aa...` et le merge-base `145e85f...` dans le rapport courant.
- [x] Réconcilier les 29 IDs V10 avec les pages/alias V17 et conserver les trois IDs V17 supplémentaires.
- [x] Réconcilier 19 IDs → 11 ZIP, avec bytes/SHA, chemins effectifs de formulaire/guide/schéma et parser par forme.
- [x] Documenter les trois niveaux commerciaux: cadeau, Pass local simulé, absence de preuve de paiement/delivery.
- [x] Laisser les 11 ZIP, le moteur et les assets inchangés; ne pas corriger un écart par invention d’un asset.

### B — après levée explicite de la contrainte de build (`ANDROID_DEVICE_UNPROVEN` à lever)

1. Préparer l’environnement JDK/SDK/Gradle et construire **uniquement** la variante candidate documentée; enregistrer versions, SHA APK et taille.
2. Installer sur un émulateur x86_64 et un appareil arm64; vérifier le host `appassets.vitrinevideo.local`, les insets, l’URL d’entrée, les 29 transitions utiles et les alias `s-pass/s-expire/s-review`.
3. Exécuter une session réelle Commerce, une Restauration et une Beauté représentatives: réponses, permissions, 4 prises CameraX, revue, retake d’une seule scène, acceptation dans l’ordre.
4. Produire un rendu par famille de parser au minimum: `ContratCandidatParser`, `PartitionV1Parser`, `EvidenceMontageContractParser`; conserver `job.json`, `Film.mp4`, `resultat.json`, `controle.json` et le log de rotation.
5. Tuer/reprendre l’application pendant formulaire, capture, revue, rendu et résultat; vérifier que le checkpoint est retenu en cas d’erreur et que le résultat privé n’est pas auto-exporté.

### C — seulement après B (`PRODUCTION_UNPROVEN` tant que le commerce réel n’est pas intégré)

1. Vérifier que Save et Share du même `videoId` ne consomment qu’une réservation, que les erreurs libèrent la réservation et que les crédits ne changent qu’après succès vérifié.
2. Tester réseau absent, chooser annulé, cible sélectionnée, MediaStore pending/publish, DocumentProvider et restauration du dernier résultat privé.
3. Garder l’étiquette `TEST UNIQUEMENT / SIMULATION` visible dans toute variante candidate; ne pas appeler l’activation locale « paiement ».
4. Faire valider séparément le produit commercial, les prix par pays et la politique de droit de partage des pistes/voix.

### D — passage production (`PRODUCTION_UNPROVEN` jusqu’au go opéré)

- intégrer paiement et entitlements serveur avec signatures, idempotence, expiration, remboursement et support offline explicites;
- auditer licences/crédits de toutes les musiques, voix, images, polices et médias; aucune provenance non établie ne doit devenir un claim marketing;
- réaliser privacy/security review: FileProvider, logs, données marchand, stockage, sauvegarde, `FLAG_SECURE`, permissions et suppression;
- publier une release signée après la qualification des appareils, puis obtenir une preuve de service externe pour toute affirmation de livraison WhatsApp.

## Règle de blocage

**Tant que B n’est pas exécutée et que la contrainte n’est pas levée, aucune modification Kotlin/applicative, aucun APK et aucun claim de livraison ne doit être ajouté pour « fermer » les catégories.** Les tables A sont le livrable de réconciliation; B–D restent des gates à exécuter.
