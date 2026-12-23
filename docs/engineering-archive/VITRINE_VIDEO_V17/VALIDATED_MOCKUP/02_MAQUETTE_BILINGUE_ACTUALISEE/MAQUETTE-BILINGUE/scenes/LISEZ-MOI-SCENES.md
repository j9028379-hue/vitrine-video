# Guides des scènes — lot 15

Aperçu autonome de l'interface de consigne, fondé sur la V10 `7d40ea2dd99ee66c4dcbf9935f192aff7920f704`. Il ne remplace ni ne modifie le moteur réel, la caméra ou l'enregistrement. Aucune intégration Android n'est fournie ni testée. Attendre l'autorisation du fondateur avant toute intégration ou transmission d'instructions à l'autre agent.

## Périmètre

- Commerce : T1 à T4 ; Restauration : R1 à R4 ; Beauté : B1, B2 et B4, chacun pour coiffeur, coiffeuse et esthéticienne. Quatre scènes par configuration, français et anglais : **136 vues**.
- `index.html` est un sélecteur d'aperçu extérieur à l'application ; `guide.html`, `guide.css`, `guide.js` constituent la vue autonome. Exemple : `guide.html?format=b1&specialite=estheticienne&scene=1&lang=fr`. Les noms de formats, spécialités et index existants sont conservés ; B3 n'est pas inventé.
- À l'image de la V10, le guide présente numéro de scène, vidéo muette en boucle, commande de conseil vocal, transport à l'écoute et bouton de tournage ; les titres et consignes source sont conservés dans `donnees-scenes.js`. Ils ne sont pas ajoutés visuellement au guide car la V10 ne les affiche pas à cet endroit. Les enregistrements vocaux français et anglais sont ceux de la source et n'ont pas été recréés.
- Le manifeste conserve les références vidéo V10 et ses alias : quatre vidéos de scène ne signifient pas nécessairement quatre fichiers différents. Les banques audio respectent la sélection V10 : B1 esthéticienne dédiée, B1 coiffeur/coiffeuse et B2 toutes spécialités coiffeur, B4 commun. Les données textuelles EN B1, B2 et B4 en français dans la source ont été traduites en anglais dans la copie actualisée ; traduction à relire et valider humainement. Les fichiers audio et vidéo d’origine restent inchangés.
- Les MP4 et MP3 sélectionnés ont été copiés de la V10, puis comparés par SHA-256. Les fichiers WebM sont des copies dérivées basse résolution pour les navigateurs ne décodant pas le MP4 ; les JPEG sont des images extraites des vidéos, utilisées en affiche. Le MP4 original reste prioritaire ; les fichiers dérivés ne remplacent pas les originaux.

## Aperçu et événements

Lancer `python3 apercu_serveur.py` depuis la racine du lot puis ouvrir `/scenes/`. Le serveur d'aperçu gère les requêtes partielles HTTP, nécessaires à la navigation dans les médias. Les choix du sélecteur et les URL ne modifient aucune donnée métier. Sur très petit écran ou à fort zoom, la page défile plutôt que de masquer les commandes.

`vitrine:scene-action` porte les propriétés `action` (`back` ou `start-filming`), `format`, `specialty` (`null` hors Beauté), `language` et `scene` (1 à 4). Ces événements ne déclenchent pas la caméra et ne sont pas raccordés au parcours réel. Ils décrivent l'aperçu, non un contrat natif validé. L'écoute s'arrête avant leur émission ; la vidéo est également mise en pause.

## Contrôles et limites

Test navigateur automatisé : les 136 vues ont chargé un média vidéo et un audio avec durée non nulle ; 816 dispositions sur 280, 320, 360, 430, 480 et 768 px sans débordement horizontal ou chevauchement détecté. Dans les 34 configurations secteur/modèle/spécialité/langue, la scène 1 a été lancée et mise en pause, avec sauts ±10 secondes et événement de tournage. Zoom 200 % vérifié sur un échantillon FR/EN. La lecture audio du navigateur a été vérifiée ; elle n'atteste pas de l'exactitude humaine de chaque enregistrement. Chaque source vidéo a été chargée mais les 136 vues n'ont pas été évaluées visuellement par un humain. Pas de test sur téléphone Android, ni de vérification d'intégration, d'autorisations, de caméra ou de moteur.
