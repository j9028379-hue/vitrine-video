# Prévisualisation et dépendances

La maquette est autonome après clonage : aucune dépendance obligatoire à Google Drive n’est requise pour lancer l’aperçu.

```sh
cd docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE
node serveur-apercu.cjs
```

Le serveur écoute par défaut sur `0.0.0.0:4262`, accepte `PORT`, sert `/sommaire?lang=fr|en` et `/mockup/v17/...`, et gère les requêtes Range des médias. Les tests navigateur fournis dans le ZIP peuvent nécessiter leur propre outil local ; leur présence ne constitue pas une validation native. Node.js et un navigateur sont les dépendances de la prévisualisation ; la source ne fournit pas de `package.json` requis et aucune installation distante n’est déclarée.
