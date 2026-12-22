# 56 — Résumé de révision Mission A.1

**Révision documentaire :** Mission A.1 — ajustements avant approbation finale
**Parent révisé :** `ed0c240` — `docs: map V17 integration boundaries and approval gates`
**Branche :** `arena/dd66abee-vitrine-video`
**Date :** 2026-11-25
**Statut :** **DOCUMENTATION UNIQUEMENT — ARRÊT AVANT EXÉCUTION**

## Corrections apportées

### 1. Lecteur final

Le contrat révisé confirme le lecteur HTML existant comme solution privilégiée :

- `resultat/index.html` ;
- `#video-frame` ;
- `#video` ;
- `resultat.js` ;
- `resultat.css`.

Le MP4 Media3 vérifié doit être transmis par sa référence privée validée. Le `TextureView` final natif n’est pas activé comme second lecteur. `VitrineMediaPlayer` reste réservé à la revue native des scènes.

Le test Android de lecture du MP4 privé dans WebView est désormais **obligatoire avant approbation finale**. Il devra prouver l’accès à l’URI privée, `loadeddata`, les dimensions intrinsèques du média et la conservation de l’identité de création.

### 2. Géométrie du résultat

La distinction suivante est maintenant explicite :

- le **conteneur** `#video-frame` est gouverné par les règles responsive approuvées de la maquette ;
- le **média** utilise son rapport intrinsèque pour être ajusté à l’intérieur du conteneur ;
- `object-fit: contain` est conservé ;
- aucune déformation, extension, découpe ou déplacement des crédits, textes et boutons n’est accepté.

Le comportement actuel de `resultat.js` qui affecte `#video-frame.style.aspectRatio` après chargement est enregistré comme divergence de source. Aucun code n’a été modifié pour A.1 ; la règle documentaire révisée interdit qu’un MP4 redéfinisse arbitrairement la composition du conteneur.

Les profils petit/grand téléphone en portrait et paysage sont explicitement couverts dans le design 53.

### 3. Flèche retour de Résultat

La référence v1.7 consultée ne comporte pas de flèche retour sur l’écran Résultat. La flèche actuellement présente dans le checkout est donc documentée comme une divergence de source non approuvée et ne fait plus partie des éléments à préserver.

Le retour système Android est séparé du contrat visuel de la page. Aucune destination de page n’est inventée. Il devra préserver `creationId`, `videoId` et le MP4 privé, avec une décision ultérieure sur son comportement exact.

### 4. Parcours Parle fort

La séquence est maintenant explicitement cartographiée :

```text
Guide de scène
  #flow-start
  -> vitrine:scene-action start-filming
  -> navigation seule vers Parle fort

Parle fort
  #film-intro-start
  -> vitrine:avant-tournage-action {screen: parle-fort, action: start}
  -> bridge requestCapture
  -> camera.open
  -> MainActivity.processHostCameraRequest
  -> openSceneCamera
  -> CameraX
```

Les fichiers, contrôles, événements et méthodes sont listés dans les livrables 51, 52, 53 et 54. Le chemin direct encore présent dans `android-v17-bridge.js` entre le guide de scène et `requestCapture` est marqué **SOURCE_DIVERGENCE / REQUIRES_DESIGN_DECISION**. Il n’a pas été modifié.

### 5. Identité complète de création

Le contrat distingue désormais :

- `creationId` : identité de la création/session ;
- `videoId` : identité de la prise ou du résultat dans cette création ;
- `requestId` : identité d’une tentative d’opération ;
- `operationId` : identité séparée d’une opération d’enregistrement, partage ou paiement.

La propagation explicite est détaillée pour : succès du montage, retour du résultat, restauration, accès aux abonnements, paiement simulé, activation simulée, échec/annulation, absence de réseau, enregistrement et partage. Un simple `videoId` ne peut pas remplacer `creationId`.

## Référence visuelle alternative

L’archive complémentaire fournie dans la transmission est accessible et a été consultée :

- `VITRINE-VIDEO-CAPTURES-STYLE-v1.7.zip` ;
- Drive ID `1pvlcOLa3xsO33NlCw0Jz3_3soh3jHkcb` ;
- `7 639 669` octets ;
- 74 PNG, 37 FR et 37 EN.

Entrées FR consultées :

- `FR/21-avant-tournage-parle-fort.png` — écran Parle fort et bouton distinct ;
- `FR/22-scenes-guide.png` — guide de scène et bouton distinct ;
- `FR/32-34-resultat-apercu.png` — résultat sans flèche retour visuelle.

Cette archive est uniquement une référence visuelle complémentaire. Elle ne prouve pas l’exécution Android, CameraX, Media3, WebView ou le paiement. Le PDF de captures précédent reste inaccessible en 404 et n’a pas été utilisé.

## Éléments inchangés

- La mission reste strictement documentaire.
- Aucun Kotlin, Java, JavaScript applicatif, HTML ou CSS n’a été modifié.
- Aucun package, ZIP, média, configuration de production ou service n’a été modifié.
- Aucun build Android, APK, émulateur, appareil, CameraX, Media3, lecture native, partage ou paiement réel n’a été lancé.
- Les 29 routes et les inventaires existants restent la base de cartographie.
- Le paiement, les droits commerciaux et l’activation restent `TEST_ONLY`/`PRODUCTION_UNPROVEN`.

## Éléments toujours non vérifiés

- Lecture réelle de l’URI privée `content://` dans WebView Android et événement `loadeddata`.
- Dimensions intrinsèques du MP4 sur appareil et stabilité de la géométrie responsive.
- Permissions, microphone, finalisation et reprise CameraX.
- Export Media3 standard/layered, codec, post-vérification et progression de l’anneau.
- FileProvider, MediaStore, readback, chooser et opérations au statut inconnu.
- Reprise après interruption/perte de processus et journal d’opérations durable.
- Parcours réseau hors ligne et conservation observée de l’identité.
- Droits commerciaux, entitlement serveur et paiement réel.

## Points en attente d’arbitrage

1. Autoriser la correction future du chemin Guide de scène → Parle fort avant `camera.open`.
2. Confirmer la géométrie fixe du conteneur contre la mutation actuelle de `resultat.js`.
3. Confirmer l’absence de flèche retour sur Résultat et le comportement système sans destination inventée.
4. Résoudre Commerce T4 et le champ `fin`.
5. Approuver la propagation explicite `creationId`/`videoId`/`requestId`/`operationId`.
6. Définir la reprise après interruption, le partage inconnu et la politique offline.
7. Maintenir la simulation de paiement isolée d’un futur contrat production.
8. Définir la matrice Android et les preuves obligatoires.

## Cohérence et arrêt

Les cinq livrables 51 à 55 ont été mis à jour ensemble. La matrice CSV contient toujours les 29 routes et ajoute les frontières A.1 spécifiques : résultat sans flèche, géométrie, parcours Parle fort, identité et test WebView obligatoire.

Après ce commit documentaire, le travail doit s’arrêter. Aucune intégration ne doit commencer avant l’examen du fondateur et une autorisation explicite.
