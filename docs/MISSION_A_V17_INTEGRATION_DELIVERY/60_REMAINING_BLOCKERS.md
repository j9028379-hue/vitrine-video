# 60 — Blocages restants Mission B

**Date :** 2026-11-25  
**Branche :** `arena/dd66abee-vitrine-video`  
**Verdict global :** `ANDROID_DEVICE_UNPROVEN`  
**Statut :** Mission B source raccordée, approbation finale bloquée

## Bloquants immédiats

### 1. Aucun JDK dans l’environnement

`./gradlew :vitrine-video-app:testCandidateUnitTest --no-daemon` s’arrête avant toute compilation :

```text
JAVA_HOME is not set and no 'java' command could be found in your PATH
```

Sans JDK 17, il est impossible de produire un APK, de compiler `MainActivity.kt`, de vérifier les dépendances CameraX/Media3 ou d’exécuter les tests Kotlin. L’absence de compilation interdit toute preuve Android.

### 2. Aucun appareil ou émulateur observé

Aucun APK installé, permission caméra/microphone accordée, parcours CameraX, revue Media3, montage, URI `content://`, lecture WebView ou mesure de géométrie n’a été exécuté. Les tests Node/JSDOM ne lèvent pas ce blocage.

### 3. Lecture WebView obligatoire non exécutée

Le résultat passe par `FileProvider` et `resultat/index.html`, mais il faut encore observer sur Android :

- `resultat/index.html` effectivement chargé;
- `#video` avec l’URI privée;
- `loadeddata`;
- `videoWidth`/`videoHeight`, durée et contrôles;
- absence de second lecteur final natif;
- conservation de `creationId` et `videoId`.

### 4. Commerce T4 et `fin`

Le schéma réel de `COMMERCE-T4` déclare `fin` requis, tandis que le formulaire peut le considérer optionnel. Le code ne fabrique pas de valeur `fin`, volontairement. Le rendu T4 reste bloqué jusqu’à :

- correction du formulaire pour rendre `fin` réellement requis; ou
- révision approuvée du schéma de package; ou
- décision explicite d’exclure T4 du parcours candidat.

Aucune valeur inventée ne doit être introduite pour faire passer la validation.

## Vérifications appareil encore requises

1. Les quatre scènes CameraX réelles, avec microphone et finalisation des fichiers.
2. La revue native après chaque prise, y compris refaire une seule scène sans perdre les autres.
3. Le montage Media3 standard/layered et `PostRenderVerifier` avec rapport, taille et hash.
4. La conservation de la session après échec de rendu et retry.
5. La géométrie du `#video-frame` sur petits/grands écrans, portrait/paysage, encoche et clavier.
6. MediaStore/save avec readback, création de document sur anciennes API et nettoyage d’un objet partiel.
7. Chooser share : cible sélectionnée, annulation, absence de cible et timeout; aucun de ces cas ne doit devenir une livraison confirmée.
8. Retour système Android sur Résultat et écrans intermédiaires, sans réintroduire de flèche visuelle non approuvée.

## Robustesse et décisions restantes

### Process death et ledger

Le cache terminal Web/Android est borné et protège les doublons dans le processus courant. La reprise exacte après perte du processus, notamment pendant save/share/paiement, doit encore être exécutée et éventuellement complétée par un journal durable d’opérations.

### Identités

La séparation source est en place : `creationId` est l’UUID de création, `videoId` est l’identité finale dérivée, `requestId` corrèle la tentative et `operationId` corrèle la sortie ou le paiement test. La compilation et une trace appareil doivent encore prouver que le contrat est identique de bout en bout.

### Retour sur Résultat

La page Résultat ne présente pas de bouton retour visuel. Le callback système renvoie `EXIT_APP` lorsque le résultat est actif. Le comportement UX Android réel doit être observé et validé; aucune destination de navigation ne doit être inventée pour contourner cette décision.

### Paiement

Le paiement reste strictement `TEST_ONLY`, avec activation locale et `operationId` séparé. La production nécessiterait un contrat indépendant, un service et des preuves d’entitlement serveur; elle est hors du périmètre de cette Mission B et ne doit pas être insinuée par le build candidat.

## Gate de sortie

La Mission B ne peut être déclarée validée avant que les éléments suivants soient tous attachés à une livraison :

- build candidate réussi avec JDK/SDK;
- APK et SHA-256;
- installation et parcours observé sur au moins un appareil autorisé;
- quatre prises CameraX réelles et preuves de revue;
- montage Media3 vérifié;
- lecture WebView `content://` de `#video` après `loadeddata`;
- mesures de géométrie responsive;
- tests d’échec, retry, offline et process death;
- décision T4 `fin`;
- verdict explicite des sorties et du paiement test-only.

Tant que ces éléments manquent, le statut correct reste **`ANDROID_DEVICE_UNPROVEN`**, et non « intégré et validé ».
