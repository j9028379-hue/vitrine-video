# Référence publique — maquette Vitrine Vidéo V17

Ce dossier centralise une copie auditée de la dernière maquette web V17 disponible dans Google Drive, sans modifier les originaux Drive ni l’architecture Android du dépôt.

> **Horodatage à signaler :** la session est datée du 2026-11-25 UTC, mais Google Drive a renvoyé des `modifiedTime` au 2026-12-21. L’ordre “plus récent” ci-dessous suit les métadonnées Drive et cette anomalie est conservée dans `PROVENANCE.json`.

## Version retenue

1. **Livraison front-end la plus récente détectée :** `LOT17-TRANSMISSION-FRONTEND-AVEC-RESERVES.zip` — 47 fichiers V17, patches, tests et rapports; taille 6,127,015 octets, MD5 `c0aac74414a0cda0e246145dadfe4961`, SHA-256 `d5c3047a6bd1fd50d1f4a0f4ce540d356ea5feb523d3a231abdc0e9de4fade97`. Cette archive indique explicitement qu’elle ne contient pas tous les médias.
2. **Sauvegarde complète antérieure contenant les médias :** `MISE-A-JOUR-LOT17-MAQUETTE-COMPLETE.zip` — 431 fichiers V17 et ressources associées; taille 80,027,127 octets, MD5 `871eb848d9da2d3e0d48a3558f97f8dc`, SHA-256 `c52e6b3ca2ad6c3cd81bd91b95c74805a0a23fcf8aa3f49d66198166ca3b5fe6`.

La publication utilise la sauvegarde complète comme base, puis superpose les 47 fichiers front-end. Les quatre différences effectives sont détaillées dans [`DIFFERENCES.md`](DIFFERENCES.md). Les conteneurs ZIP originaux ne sont pas committés; leurs empreintes et leur provenance sont dans [`PROVENANCE.json`](PROVENANCE.json).

## Contenu récupéré et publié

- `site/` : snapshot autonome de la maquette web V17 fusionnée, soit **431 fichiers**. Il contient HTML, CSS, JavaScript, configurations de données, images, SVG, polices, voix MP3, vidéos MP4/WebM, posters JPG et ressources associées.
- `AUDIO_ASSOCIATIONS.json` : associations statiques entre formats/scènes/langues et fichiers audio/vidéo; les chemins sont vérifiés.
- `RESOURCE_MANIFEST.json` : taille et SHA-256 de chaque fichier publié, comptage par extension et contrôle des références directes HTML/CSS.
- `delivery/latest-frontend/` : sous-ensemble exact de code V17 livré dans l’archive front-end récente, patches, rapports, tests et preuves navigateur. Le ZIP imbriqué de parcours n’est pas republié comme conteneur; ses fichiers utiles sont présents dans ce dossier.
- `delivery/complete-backup/` : documents de suivi de la sauvegarde complète.
- `DIFFERENCES.md` : comparaison entre la livraison récente et la sauvegarde complète.
- `preview-server.cjs` : serveur Node minimal pour consulter la maquette dans un navigateur, sans caméra ni Android.

Comptage des extensions du site : `{"css": 14, "html": 16, "jpg": 49, "js": 17, "md": 2, "mp3": 134, "mp4": 49, "png": 28, "svg": 16, "txt": 1, "webm": 49, "webp": 52, "woff2": 4}`.

## Consulter la maquette

Depuis la racine du dépôt :

```bash
node reference-maquette-v17/preview-server.cjs
```

Puis ouvrir `http://127.0.0.1:4250/`. Le serveur redirige vers l’entrée V17 `etapes/index.html?ecran=langue&lang=fr`. Des routes directes utiles sont également disponibles sous `/mockup/v17/`, par exemple `/mockup/v17/scenes/index.html` et `/mockup/v17/previsualisation/index.html`.

Il s’agit d’un **aperçu navigateur uniquement** : aucun appel CameraX, rendu Media3, paiement, export, partage, sauvegarde native ou APK n’est fourni par ce dossier.

## Ressources manquantes ou non publiées

Le contrôle statique trouve **2 référence(s) directe(s) non résolue(s)** dans la maquette :

- `previsualisation/index.html` → `../sommaire.html`
- `scenes/index.html` → `../sommaire.html`

Les chemins dynamiques JavaScript de scènes et les quatre associations audio UI déclarées sont contrôlés séparément dans `AUDIO_ASSOCIATIONS.json`; résultat : **tous les chemins déclarés existent**. Les hôtes Android, CameraX, Media3/moteur de rendu, Kotlin et APK ne sont pas des fichiers manquants de la maquette web : ils sont hors périmètre des archives front-end et ne sont volontairement pas publiés ici.

Les droits des médias V17 ne sont pas certifiés indépendamment par cette opération; voir [`NOTICE.md`](NOTICE.md). Aucun média d’un autre projet Drive avec avertissement explicite de droits non vérifiés n’a été inclus.

## Vérifications réalisées

- comparaison des deux archives Drive et fusion sans suppression;
- SHA-256 recalculés pour les 431 fichiers du site;
- références littérales HTML/CSS vérifiées;
- associations audio/vidéo des scènes vérifiées;
- recherche de clés privées, jetons GitHub et clés AWS : aucun motif à haute confiance trouvé;
- aucun build Android, APK ou fichier Kotlin modifié.

Voir [`PROVENANCE.json`](PROVENANCE.json) et [`RESOURCE_MANIFEST.json`](RESOURCE_MANIFEST.json) pour les résultats machine-readable.
