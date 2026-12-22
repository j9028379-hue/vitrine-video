# 58 — Plan de validation Android Mission B

**Date de préparation :** 2026-11-25  
**Branche :** `arena/dd66abee-vitrine-video`  
**Statut :** `NOT_RUN` / `ANDROID_DEVICE_UNPROVEN`

Ce plan est le protocole à exécuter avant toute déclaration de preuve Android. Les tests source/JSDOM de Mission B ne le remplacent pas.

## Préconditions obligatoires

1. Un JDK 17 fonctionnel (`java`, `javac`, `JAVA_HOME`) et l’Android SDK correspondant à `compileSdk = 35`.
2. Les dépendances Gradle résolues sans erreur.
3. Un APK `candidate` installé sur un appareil ou émulateur autorisé, avec caméra et microphone disponibles.
4. Une capture des versions : commit Git, modèle/API, ABI, version WebView/Chrome, version CameraX et Media3.
5. Un répertoire de preuves séparé contenant logs, captures d’écran et mesures; aucune donnée personnelle de commerçant ne doit y être ajoutée.

## Construction et installation à exécuter

```text
./gradlew :vitrine-video-app:assembleCandidate --no-daemon
./gradlew :vitrine-video-app:testCandidateUnitTest --no-daemon
./gradlew :vitrine-video-app:connectedCandidateAndroidTest --no-daemon
adb install -r <APK-candidate>
```

Les commandes ci-dessus sont un protocole prévu, pas des commandes déjà réussies dans cette livraison. Le seul essai Gradle observé s’est arrêté avant compilation avec `JAVA_HOME is not set and no 'java' command could be found in your PATH`.

## Parcours nominal obligatoire

### A. Entrée et navigation

1. Ouvrir l’APK candidat.
2. Choisir FR puis un format supporté hors T4, par exemple Commerce T1.
3. Remplir les réponses requises et laisser vide un champ déclaré optionnel.
4. Observer `s-film-intro` puis `scenes/guide.html`.
5. Vérifier que le bouton du guide de scène navigue vers Parle fort sans ouvrir CameraX.
6. Vérifier que le second bouton Parle fort demande les permissions puis ouvre l’overlay CameraX.

**Preuves attendues :** vidéo d’écran ou captures séquencées, log des événements, `requestId`, absence de faux timer Web.

### B. Quatre prises réelles et revue

Pour les scènes 1 à 4 :

1. Accorder caméra et microphone.
2. Vérifier le `PreviewView` CameraX et l’indicateur d’enregistrement.
3. Enregistrer une prise réelle.
4. Vérifier la finalisation et le hash dans la session privée.
5. Revoir la prise dans le `TextureView` natif.
6. Valider ou refaire la prise.
7. Vérifier que la scène suivante reste verrouillée tant que la précédente n’est pas validée.

**Pass :** quatre fichiers CameraX réels, quatre `videoId` de prise, même `creationId`, ordre 1–4, aucune ressource d’exemple utilisée comme prise commerciale.

### C. Montage et échec

1. Déclencher le montage après la quatrième validation.
2. Enregistrer les états `pending`, `rendering`, progression monotone et terminal.
3. Vérifier Media3, `Film.mp4`, le rapport de vérification, la taille non nulle et le hash.
4. Injecter ou provoquer un échec contrôlé avant la réussite finale.
5. Vérifier que les réponses, les quatre prises, le `creationId` et le checkpoint restent présents.
6. Relancer le montage avec un nouveau `requestId` sans créer de seconde session.

**Pass :** un échec ne transforme jamais la session en succès et ne supprime pas les prises nécessaires au retry.

### D. Résultat HTML officiel et URI privée

Après un montage réussi :

1. Capturer le payload `render.ready` avec `creationId`, `videoId`, `requestId`, `videoUri` et dimensions.
2. Vérifier que l’overlay natif de rendu disparaît.
3. Vérifier que l’URL active est `resultat/index.html`.
4. Vérifier la présence unique de `#video-frame` et `#video` comme lecteur final visible.
5. Vérifier que `video.src` est une URI privée `content://` lisible par le WebView.
6. Attendre `loadeddata` puis enregistrer `video.videoWidth`, `video.videoHeight`, le ratio intrinsèque, la durée et l’état `usable`.
7. Vérifier qu’aucun second `TextureView` final n’est visible.

**Pass :** lecture réelle du MP4 privé dans le WebView, contrôles HTML utilisables et aucune substitution par vidéo d’exemple.

### E. Géométrie responsive

Répéter D sur :

| Profil | Orientation | Mesures minimales |
|---|---|---|
| petit téléphone | portrait | `#video-frame` rect, `#video` rect, intrinsèque, insets |
| grand téléphone | portrait | mêmes mesures et position des crédits/actions |
| petit téléphone | paysage | grille, rects et débordements |
| grand téléphone/tablette | paysage | grille, rects et débordements |
| appareil avec encoche | portrait/paysage | safe area et WindowInsets |
| clavier/resize | après ouverture puis fermeture | visual viewport, scroll et rects |

Pour chaque mesure, enregistrer `creationId`, `videoId`, `requestId`, dimensions CSS, dimensions intrinsèques, `devicePixelRatio`, `visualViewport`, orientation et horodatage.

**Pass :** le conteneur reste gouverné par la CSS responsive approuvée; le MP4 conserve son ratio dans `object-fit: contain`; aucune mutation de `#video-frame` ni déplacement inattendu des textes, crédits ou actions.

### F. Sorties et simulation commerciale

1. Tester `save` avec readback MediaStore ou du document choisi.
2. Tester `share.whatsapp` jusqu’au chooser.
3. Tester fermeture/annulation et composant choisi inconnu.
4. Vérifier `operationId`, réserve de crédit, absence de double débit et conservation du MP4 privé.
5. Tester `payment.request` uniquement dans le build candidat et vérifier `testOnly: true`.
6. Vérifier qu’aucun appel de paiement production n’existe.

**Pass :** un résultat inconnu reste inconnu; une erreur libère la réserve; un retry corrélé ne double pas l’opération.

### G. Reprise et process death

1. Fermer l’application pendant le formulaire.
2. Fermer pendant une prise/revue.
3. Fermer pendant le rendu.
4. Fermer après succès avant l’ouverture de la page Résultat.
5. Redémarrer et comparer `creationId`, réponses, prises, résultat privé et `videoId`.
6. Rejouer un `requestId` terminal puis un retry avec nouveau `requestId`.

Ce cas reste particulièrement important : le cache de callbacks en mémoire protège le processus courant, mais ne constitue pas à lui seul une garantie exactement-une-fois après perte de processus.

## Artefacts à conserver

- APK et SHA-256;
- sortie Gradle complète;
- `adb logcat` filtré `Vitrine`, CameraX, Media3 et WebView;
- rapport de render/post-verification;
- URI privée et résultat de `loadeddata`;
- mesures des six profils de géométrie;
- événements `requestId`/`operationId` sans contenu personnel;
- captures avant/après et parcours de reprise;
- verdict signé : `PASS`, `FAIL` ou `BLOCKED`, jamais `PASS` par inférence.

## Verdict actuel

Aucun cas A–G n’a été exécuté sur Android dans cette livraison. Le verdict est donc : **`ANDROID_DEVICE_UNPROVEN`**.
