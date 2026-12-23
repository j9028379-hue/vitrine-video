# VITRINE VIDÉO V1.7 — archive de maquette validée

Cette archive est organisée pour un transfert autonome du dossier Drive officiel vers le dépôt GitHub. Les 17 dossiers `00_MANIFESTE` à `16_PREVISUALISATION_ET_DEPENDANCES` sont intentionnellement conservés avec leurs versions et leurs preuves séparées.

## Point d’entrée

- `00_MANIFESTE/FINAL_MANIFEST.json` — statut, périmètre et comptages finaux.
- `00_MANIFESTE/README_TRANSFER.md` — provenance, empreintes et procédure de clonage.
- `00_MANIFESTE/verify_transfer.py` — vérification locale sans modification des sources.
- `02_MAQUETTE_BILINGUE_ACTUALISEE/` — ZIP officiel actualisé, extraction complète et serveur d’aperçu.
- `16_PREVISUALISATION_ET_DEPENDANCES/README.md` — lancement de l’aperçu et dépendances.

## Lancer l’aperçu

```sh
cd docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE
node serveur-apercu.cjs
```

Le serveur écoute par défaut sur `0.0.0.0:4262`. Ouvrir ensuite `/sommaire?lang=fr` ou `/sommaire?lang=en`. Il s’agit d’une maquette web : caméra, montage, stockage durable, transaction, partage, export et intégration Android restent explicitement simulés ou indisponibles.

## Vérifier le transfert

```sh
python3 docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/00_MANIFESTE/verify_transfer.py
```

La commande vérifie le SHA-256 du ZIP prioritaire, ses 509 membres, les tailles et CRC-32 de l’extraction, la lisibilité JSON et les 136 combinaisons de guides. Les inventaires détaillés se trouvent dans `07_AUDIO_ET_VOIX_OFF`, `09_VIDEOS_ET_ANIMATIONS` et `10_GUIDES_DES_QUATRE_SCENES`.

## Statut honnête

Le transfert documentaire et la prévisualisation locale sont vérifiables. La livraison produit globale reste `BLOCKED` : aucune preuve Android/WebView réelle, CameraX, Media3/montage, stockage durable, paiement, export ou partage réel n’est créée par cette archive. Les rapports source et les preuves navigateur gardent leurs réserves d’origine.
