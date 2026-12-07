# Beauté T1 — paquet intégrateur normalisé

> Mise à jour de livraison : cette archive source reste conservée avec ses octets d’origine dans `test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1.zip` et demeure vérifiée en CI. Elle n’est pas incluse dans l’APK Release; le package runtime actif est la version indépendante `BEAUTE-T1-ADAPTE-1.0.0.zip`.

## Source runtime unique

L’application référence désormais le ZIP intégrateur normalisé `BEAUTE-T1-1.0.1.zip`, correspondant octet pour octet au paquet fourni `BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip`. SHA-256 du ZIP : `99c45221b411cde088c68aaa4c2e7fdee50febc1ae6e4db975aa2b2ed408f878` (4 174 055 octets). Son `MANIFEST.json` couvre ses 32 autres fichiers et toutes les empreintes/taille ont été vérifiées.

Le paquet place à sa racine `catalogue/catalogue.json`, `montage/partition.json`, `form/questions.json`, `form/schema.json`, `capture-guide/ecrans.json`, `audio/catalogue.json`, `audio/voix.json`, `schemas/*`, `approvals/validation.json`, `assets/fonts/*` et les quatre coffres musicaux. L’interpréteur générique `ContratCandidatParser` lit la partition depuis le chemin indiqué par le catalogue; les anciens convertisseurs et parsers Beauté dédiés ne sont plus utilisés.

## Raccordement à l’application existante

Les trois routes déjà existantes — Coiffeur, Coiffeuse et Esthéticienne T1 — pointent vers le même package `BEAUTE-T1`. Les cinq réponses existantes restent `salon`, `service`, `ville`, `contact`, `prix`; seules les deux premières sont requises. Les quatre scènes restent S1–S4, sans écran supplémentaire. Le contrat d’exécution contient 12 plans P01–P12 et 11 raccords; les tests du package doivent valider ces objets chargés, et non uniquement leur présence dans le ZIP.

Aucun écran, ordre de question ou composant de maquette n’a été modifié pour ce raccordement. Les gabarits Commerce/Restauration restent hors de portée.

## Audio intégré

La bibliothèque `music/BEAUTE-T1/1.0.1` réside dans le même ZIP et contient `library.json` ainsi que quatre coffres HMAC-SHA256-CTR, sans MP3 en clair. Le chargeur universel privilégie cette bibliothèque embarquée et ne prend le magasin musical externe qu’en repli pour les anciens packages qui n’en ont pas. L’import déchiffre chaque coffre dans le cache privé, vérifie HMAC, taille et SHA-256, puis relie les ressources au catalogue et au profil `beauty_t1_fma_rotation_v1`.

| Ordre | ID | SHA-256 de la ressource dérivée |
|---:|---|---|
| A | `fma-279236` | `c178123f082aacebb693821e9f78a912d737bb343edabdbc783ff2ed26399434` |
| B | `fma-279237` | `fdf09f6d433641228f2d3a96d757296bdedc2dc7bc84f1e05d57c34c0d255a4b` |
| C | `fma-279239` | `31b7f62ec3ae82a2faebcd37761b7159c8a061028bc10c39f1946d60fb475d1b` |
| D | `fma-265362` | `5f74a021f91a930257e4a0b4d03d8aa7e1a69f2ef57d2925a7614f067e1a684c` |

La règle déclarée est A→B→C→D→A, commitée après export réussi. Les identifiants, empreintes et paramètres sources restent aussi dans la métadonnée audio du paquet. Le statut Content ID demeure non vérifié.

## Limite de rendu

Le précédent run Android `47516626954` avait encore rapporté `EXPORT_7002` / `Muxer error` et `Abort: no output sample written in the last 21000 milliseconds`; Restauration T1 avait rendu avec le même moteur. Ces éléments ne démontrent pas encore la cause. Le nouveau package doit repasser par les tests Android universels et l’export Release; ne pas présenter une compilation ou un audit ZIP comme preuve de réussite du rendu Beauté. L’acceptation visuelle et physique reste au fondateur.
