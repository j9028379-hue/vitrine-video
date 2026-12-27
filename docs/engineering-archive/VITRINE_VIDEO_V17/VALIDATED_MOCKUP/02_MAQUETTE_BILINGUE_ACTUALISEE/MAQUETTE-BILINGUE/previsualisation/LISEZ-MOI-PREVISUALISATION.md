> DOCUMENT HISTORIQUE : pour la présente livraison, consulter LISEZ-MOI-RESULTATS.md à la racine du ZIP.

> NOTICE HISTORIQUE : pour la mise à jour actuelle, voir LISEZ-MOI-MISE-A-JOUR.md et BOUTONS-MISE-A-JOUR.md à la racine de la livraison.

> DOCUMENT HISTORIQUE : les règles de la livraison « Pass et scènes » et sa notice principale priment, notamment la palette sans vert et le mode démonstration.

# Prévisualisation des scènes — lot 16

## Périmètre et provenance

Cette maquette autonome reproduit l'écran de relecture V10 après une prise, et non l'écran caméra. Elle concerne les quatre scènes de Commerce T1–T4, Restauration R1–R4 et Beauté B1/B2/B4 (coiffeur, coiffeuse, esthéticienne), en français et en anglais : 136 configurations. Les données de titre, durée prévue et choix de vidéo proviennent de `../scenes/donnees-scenes.js`, extrait de la V10 `7d40ea2dd99ee66c4dcbf9935f192aff7920f704`. Les titres de Beauté B1/B2/B4 dans les données EN restent en français comme dans la source ; ils ne sont pas des traductions validées.

L'écran garde une flèche retour simple, le numéro de scène et l'état Vérification, le titre et le résumé de la scène, le lecteur vertical 9:16, les commandes de lecture, son et pause, puis les boutons Refaire et Scène suivante (scènes 1–3) ou Passer au montage (scène 4). Une flèche circulaire à gauche de Refaire est accompagnée d'un texte horizontal. Sur les petits écrans, la partie supérieure défile sans masquer les commandes du bas.

La consigne audio supplémentaire « Lire la consigne » existe **uniquement sur la scène 1**, pour tous les secteurs et modèles ; elle utilise les deux fichiers `audio/vo-recap-scene1.mp3` et `audio/en/vo-recap-scene1.mp3`, copiés de la V10 et vérifiés par SHA-256. Le bouton joue / met en pause ; la lecture est interrompue lorsqu'on quitte la vue ou joue l'autre média. Les scènes 2–4 ne reçoivent pas cet audio, conformément à la V10.

## Démonstration et limites

`index.html` est un sélecteur d'aperçu hors application. Il peut afficher une vidéo d'exemple tirée des guides du lot 15, ou un lecteur vide. **Ces vidéos sont des exemples muets, et non une capture utilisateur.** Leurs durées ne sont pas toujours celles des scènes prévues ; pour éviter une durée contradictoire, l'écran d'exemple affiche la durée détectée dans le média. Le lecteur vide montre la durée prévue V10. Les commandes du lecteur sont désactivées s'il n'y a pas d'exemple. Le test en navigateur ne démontre pas qu'une vidéo filmée réelle est disponible ni qu'elle sera transmise à cette vue.

La caméra, la prise de vue, le moteur de montage, le parcours natif et les autres fonctionnalités n'ont pas été modifiés ni reliés. Aucun APK, push ou test Android n'a été effectué. Aucun mode d'intégration à l'agent autonome n'est autorisé sans feu vert du fondateur.

Les boutons d'action émettent dans l'aperçu un événement `vitrine:review-action`, avec `format`, `specialty` (null hors Beauté), `language`, `scene` (1–4) et `action` (`back`, `retake`, `next-scene`, `editing` ou `quit`). Ils ne déclenchent aucune caméra ni montage. Ces identifiants sont locaux à l'aperçu et ne prétendent pas définir un contrat natif.

## Contrôles

Le test `tests/controle-previsualisation-v16.cjs` a chargé les 136 configurations et vérifié 816 dispositions (280, 320, 360, 430, 480, 768 px), sans débordement ou chevauchement détecté. Lecture et pause de la vidéo d'exemple et événements des boutons ont été vérifiés sur les quatre scènes en FR et EN. La consigne de la scène 1 a été lue et mise en pause dans les deux langues ; son absence sur les scènes 2–4 a été contrôlée sur les 136 vues. Le lecteur vide et un zoom 200 % ont été contrôlés en FR/EN. Aucun essai réel de vidéo enregistrée, de son de capture ou de téléphone Android n'a été réalisé.
