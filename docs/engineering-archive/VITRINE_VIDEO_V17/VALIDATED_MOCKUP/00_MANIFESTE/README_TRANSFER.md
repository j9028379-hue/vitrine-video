# Transfert autonome — maquette VITRINE VIDÉO V1.7 actualisée

Cette archive est la copie GitHub autonome du dossier Drive officiel. La source prioritaire est le ZIP `02_MAQUETTE_BILINGUE_ACTUALISEE/VITRINE-V17-MAQUETTE-BILINGUE-VOIX-VALIDEES.zip`. Le ZIP est conservé octet pour octet et ses 509 membres sont extraits dans le même dossier avec leurs chemins internes.

## Versions séparées

- `01_MAQUETTE_ORIGINALE_VALIDEE/` : `LOT17-VITRINE-MONTAGE-v1.7.zip`.
- `02_MAQUETTE_BILINGUE_ACTUALISEE/` : ZIP actualisé + extraction intégrale (HTML, CSS, JS, JSON, images, polices, audio, vidéo, configurations et tests).
- `03_ANCIENNE_COPIE_CORRIGEE/` : `VITRINE-V17-COPIE-AUDIT-CORRIGEE.zip`.

Aucune version n’a été fusionnée, remplacée ou supprimée. Les liens Drive, tailles, MD5, SHA-256 et rôles sont dans `DRIVE_SOURCES.json`.

## Contrôles de transfert

- ZIP source : SHA-256 attendu et observé `f7f6bd92d5e253210c1537ac6deffb172adf7869f78e3c8e54ed2e183992636f` ; taille 93 562 905 octets.
- ZIP : 509 entrées fichier avant extraction ; extraction primaire : 509 fichiers (458 fichiers visibles après le ZIP racine et l’extraction du membre principal ; les 51 fichiers racine du package restent séparés) ; 99 480 234 octets décompressés.
- `EXTRACTION_VERIFICATION.json` contient la taille, le CRC-32 et le SHA-256 de chaque membre.
- `07_AUDIO_ET_VOIX_OFF/AUDIO_INVENTORY.json` vérifie chaque audio ; `09_VIDEOS_ET_ANIMATIONS/VIDEO_INVENTORY.json` vérifie chaque MP4/WebM ; `10_GUIDES_DES_QUATRE_SCENES/GUIDES_INVENTORY.json` conserve les 136 combinaisons annoncées.
- `SHA256SUMS.txt` est un manifeste de vérification des fichiers transférés, hors lui-même.

## Prévisualisation après clonage

```sh
cd docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE
node serveur-apercu.cjs
```

Puis ouvrir `http://localhost:4262/sommaire?lang=fr` ou `http://localhost:4262/sommaire?lang=en`. Le serveur est local, sert les ressources du clone et annonce explicitement les limites de maquette. Il n’ajoute ni API distante, ni paiement, ni caméra, ni moteur Android.

## Limites à conserver

La maquette et ses tests de navigateur ne constituent pas une validation CameraX, WebView Android, permissions, stockage natif, Media3, export ou paiement réel. Le statut de fonctionnement produit décrit par les documents source reste distinct du statut de transfert documentaire. Les textes anglais et l’écoute exhaustive des autres audios demandent encore une revue humaine.
