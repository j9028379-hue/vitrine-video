# Mission B V1.7 — rapport historique supersédé

**Branche :** `arena/dd66abee-vitrine-video`
**Calibration :** 2026-11-25
**État actuel :** `PREBUILD_GATE_INCOMPLETE` — le statut historique `PREPARED_FOR_BUILD` est refusé par la directive V1.7. Compilation non autorisée tant que le fondateur n'a pas fourni `AUTORISATION_COMPILATION`.

Les sept rapports JSON de référence sont désormais sous `docs/checkpoints/MISSION_B_V17/`. Ce fichier est conservé comme trace historique et ne constitue plus le rapport d'acceptation.

## Ce qui a été réalisé sans build

- Inventaires réels sous ce dossier : 11 ZIP packages, plans montage hashés, questionnaires séparés, catalogue global de 30 pistes / 31 versions et fichiers scellés.
- Registre de profils montage hashés et dédupliqués, matrice d'adaptation sémantique, registre de compatibilité et blocage explicite `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` lorsqu'il n'y a pas douze profils démontrés.
- Adaptateur qui conserve le questionnaire du `targetTemplateId`, mappe uniquement des réponses existantes et exclut les rôles obligatoires absents.
- Catalogue musique qui intersecte les profils audio approuvés des packages avec les versions globales par SHA, licence et durée réelle déclarée; aucun total supposé n'est utilisé.
- Réservations SQLite target-scoped pour montage et musique, réutilisables par `creationId`, distinctes de `requestId`/`operationId`, avec commit combiné après MP4 et audit enregistrés.
- Contrats `RenderRequest`, `RenderPlan`, `RenderResult` et `resultat.audit.json` enrichis des identités de style, adaptateur, musique, réservations, création, tentative et quatre prises.
- Parcours existant conservé : WebView/bridge, 29 routes, CameraX, Media3, lecteur HTML officiel, stockage privé, packages et mapping visibles; aucune nouvelle sélection visible de style ou de musique.
- Débit TEST_ONLY déplacé dans `acceptOutput(videoId)` avant chooser/livraison, idempotent par `videoId`; les crédits restent trois et les Pass restent locaux.
- Workflow manuel préparé : `.github/workflows/mission-b-v17-preflight.yml`. Il ne compile que si l'input explicite `autorisation_compilation=true` et `run_android_build=true` est fourni.

## Blocage connu et volontaire

L'inventaire ne démontre actuellement qu'un profil natif compatible par cible. Les 11 plans réels ne sont pas transformés artificiellement en douze. Un rendu package passe donc par le blocage explicite avec matrice et options, jusqu'à ce que des recettes/adaptateurs réels supplémentaires soient validés. Le rapport n'appelle pas cela une couverture de douze.

La lecture des durées/codec sur appareil Android, le build, les tests Media3/CameraX réels, la taille APK/AAB, l'installation et les artefacts CI restent non prouvés.

## Préconditions pour la phase suivante

1. Installer ou rendre disponible un JDK 17 compatible avec Gradle/AGP.
2. Obtenir explicitement `AUTORISATION_COMPILATION` du fondateur.
3. Après cette autorisation seulement, exécuter le workflow manuel ou les tâches Gradle documentées, récupérer logs et rapports, puis effectuer les tests Android réels.
4. Si la couverture montage reste bloquée, ne pas publier un APK présenté comme conforme; joindre le fichier `montage-rotation-coverage-block.json` et la matrice `coverage_matrix.json`.

## Commandes prévues, non exécutées

```text
./gradlew :vitrine-render-engine:testDebugUnitTest :vitrine-video-app:testCandidateUnitTest --no-daemon --stacktrace
./gradlew :vitrine-video-app:assembleCandidate :vitrine-video-app:assembleCandidateAndroidTest --no-daemon --stacktrace
```

Ces commandes sont listées pour la procédure uniquement. Elles n'ont pas été lancées pendant cette phase.

## Statut de ce fichier

Ce rapport historique ne demande plus l'autorisation de compilation. Le verdict courant, les blocages D-01 à D-39 et les questions fondatrices sont dans `PREBUILD_ACCEPTANCE_REPORT.json`. Le gate reste `PREBUILD_GATE_INCOMPLETE` et `build_authorized=false`; aucune compilation, génération APK/AAB, installation Android ou workflow compilant ne doit être lancée.
