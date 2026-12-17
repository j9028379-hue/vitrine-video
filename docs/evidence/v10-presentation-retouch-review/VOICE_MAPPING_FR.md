# Raccordement des voix françaises — présentations beauté

## Règle de vérification

Aucune voix n'a été générée, synthétisée ou remplacée. Le parcours utilise les MP3 français déjà présents dans la maquette V10. Les tests vérifient le chemin demandé, le chargement et le démarrage; ils ne transcrivent pas l'audio et ne constituent pas une écoute humaine.

## Fichiers actifs de la maquette

| Spécialité | Chemin relatif dans le dépôt | Nom d'origine utilisé | Taille | SHA-256 du fichier actif | Écran associé |
|---|---|---|---:|---|---|
| Coiffeur | `vitrine-video-app/src/main/assets/mockup/v10/assets/audio/vo-presentation-coiffeur.mp3` | `vo-presentation-coiffeur.mp3` | 62 756 octets | `3b1a9ad8e61abafb315456f4ca4a4a2eb24b2d6b3d8e644d5318d22d8824c2d7` | `s-presentation-beaute`, quand `specialty=coiffeur` |
| Coiffeuse | `vitrine-video-app/src/main/assets/mockup/v10/assets/audio/vo-presentation-coiffeuse.mp3` | `vo-presentation-coiffeuse.mp3` | 58 676 octets | `9c058304ac07bfe052a9d1a60ed05faa02ca00676813ba985db4d4f422cb2380` | `s-presentation-beaute`, quand `specialty=coiffeuse` |
| Esthéticienne | `vitrine-video-app/src/main/assets/mockup/v10/assets/audio/vo-presentation-esth.mp3` | `vo-presentation-esth.mp3` | 65 756 octets | `def3ba95be66e9a084055a169bc29b6e8c30e249342333740581a7d089d0cb` | `s-presentation-beaute`, quand `specialty=estheticienne` |

Le même choix par spécialité est réutilisé par les boutons d'écoute des formats dans `s-formats-beaute`. Le code de la présentation se trouve dans `index.html` autour de `VO_FILES_BY_SPECIALTY`; le code des aperçus de formats utilise `BEAUTE_VOICES`.

## Texte prononcé

**Aucune transcription fiable n'est fournie dans la maquette, dans les métadonnées MP3 ou dans les preuves actuellement disponibles.** Je ne donne donc pas de texte mot à mot et je ne prétends pas que le texte visible est la transcription.

Le texte visible reconstruit sur l'écran est : « Fais connaître tes services et attire plus de clients ! ». C'est un libellé HTML de l'interface, pas une preuve de ce qui est effectivement prononcé par les trois MP3. Le texte parlé de chaque fichier reste **à relever après écoute humaine**.

## MP3 envoyés sur Drive : originaux ou copies ?

Les trois fichiers Drive sont des **copies byte-for-byte des fichiers actifs du dépôt**, créées par upload direct du chemin de travail, sans synthèse ni ré-encodage :

- [Coiffeur — MP3 à écouter](https://drive.google.com/file/d/1Q6taGKRXmMCUGMqKqUbZVb8wnKkB9x8D/view?usp=drivesdk) — 62 756 octets, MD5 `36b52f3c22a1dadd37f3c323ff3a7169`.
- [Coiffeuse — MP3 à écouter](https://drive.google.com/file/d/1GASJDtBpdNVgwhXN2QBqhCaGCBJPDQiJ/view?usp=drivesdk) — 58 676 octets, MD5 `b04ef073e1590ca3b0e6a7fbb3ae2688`.
- [Esthéticienne — MP3 à écouter](https://drive.google.com/file/d/16AM-osS-4elnfIdb4sJVF3ByRIGch0iv/view?usp=drivesdk) — 65 756 octets, MD5 `db1155f3f2d7e66d494699d4a5991068`.

Nuance importante : le ZIP source de la maquette contient des versions antérieures plus grandes et aux hash différents. Les fichiers actifs ci-dessus sont les versions optimisées présentes dans la maquette actuelle; ils ne sont donc pas byte-for-byte identiques aux trois entrées du ZIP source. Les tableaux `docs/PHASE1_V10_ASSET_OPTIMIZATION.tsv` documentent cette optimisation. Si « fichier d'origine » désigne le ZIP brut plutôt que l'asset actif de la maquette, la réponse est donc : **non, les MP3 Drive sont des copies des assets actifs optimisés, pas les octets bruts du ZIP**.

## État restant

- Raccordement technique : effectué et publié dans le commit `e193fc0a12b84c9a1b26f3d09c8f187b3f3ef21d`.
- Écoute humaine et texte mot à mot : **non terminés**; à confirmer par l'utilisateur après écoute.
- Aucune voix synthétique ajoutée.
- Aucune compilation locale ni compilation finale autorisée n'a été lancée volontairement par l'agent. Un workflow CI automatique du push `e193fc0` a néanmoins exécuté `Assemble Release APK` avant d'échouer à la signature/audit; aucune livraison approuvée n'a été produite.
- Aucune vérification Android réelle déclarée.
