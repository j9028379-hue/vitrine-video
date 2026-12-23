# Cartographie de câblage VITRINE VIDÉO V1.7

## Objet

Ce dossier documente uniquement la cartographie avant intégration. Il ne donne aucune autorisation de développement. La branche documentaire part du HEAD produit e28933a8bc66c92781b760546ae4f2fa6f5d2a1b et ses seules écritures prévues sont sous `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/`.

## Lire dans cet ordre

1. `00_MASTER_WIRING_MAP.json` — périmètre, invariants et compteurs.
2. `01_SCREEN_ROUTE_CATALOG.json` — les 29 écrans et 156 sélecteurs.
3. `02_NAVIGATION_DIRECTED_GRAPH.json` — sorties déclarées et transitions interdites.
4. `03_CONTROL_EVENT_BRIDGE_MATRIX.json` — familles d’événements et frontière native.
5. `15_CONTRADICTIONS_OPEN_DECISIONS.json` — décisions et contradictions non résolues.
6. `16_SOURCE_EVIDENCE_INDEX.json` — hashes GitHub des preuves et niveaux.
7. `14_GITHUB_ACTIONS_PIPELINE_MAP.json` — pipeline et restrictions CI.

## Légende des preuves

- `VERIFIED_SOURCE` : fichier/artefact présent au HEAD courant.
- `VERIFIED_STATIC` : symbole, route, manifeste ou association vérifiés par lecture statique.
- `FOUNDER_APPROVED_SPEC` : règle issue du mandat ou d’un addendum approuvé.
- `VERIFIED_ANDROID_RUNTIME` : preuve sur appareil; non revendiquée par ce dossier.
- `OPEN` : liaison ou décision non prouvée.
- `BLOCKED` : accès ou prérequis réellement indisponible.

Une sortie de catalogue n’est pas un déclencheur prouvé. Une présence d’asset n’est pas une preuve de lecture. Un test source présent n’est pas un test exécuté.

## Vérification locale

Depuis la racine du dépôt :

```bash
python3 docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/tools/validate_wiring_map.py
```

Cette mission n’exécute aucune compilation, aucun test produit, aucun APK et aucun test d’appareil. Le script est remis pour validation documentaire hors ligne.

## Points à résoudre avant intégration

- Distinguer l’épuisement des trois cadeaux de l’expiration d’un Pass payant et câbler les voix approuvées.
- Supprimer le contrôle réseau pour les opérations locales Save/Share, puis valider la politique de débit/idempotence.
- Exiger un passage natif par « Parle fort » avant chaque ouverture CameraX.
- Arbitrer l’ID générique BEAUTE-T4-ADAPTE absent de la liste live, et le vrai mapping retour système.
- Compléter les timeouts CI absents.

L’autorisation d’intégration n’est pas accordée par ce mandat. L’implémentation ne commence qu’après revue et approbation explicite du fondateur.
