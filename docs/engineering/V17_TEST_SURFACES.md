# Surfaces de test V17 et diagnostics historiques

## Surface livrée

La porte de livraison concerne `DeliveryMainActivity`, `CaptureActivity`, les
assets `mockup/v17/`, les contrats `pack-contracts.*`, les adaptateurs
`livraison-moteur-*` et les huit ZIP Commerce/Restauration. `BaselineScope`
autorise exactement les huit identifiants opérationnels. Les écrans Beauté V17
restent navigables, mais aucune capture, aucun montage et aucun package Beauté
ne font partie de ce pipeline.

Les tests suivants décrivent cette surface :

- la commande `npm run test:v17-operational`, qui regroupe
  `tools/test_baseline_v17.js`, `test:v17-remediation`,
  `test:v17-native-acceptance`, `test:v17-visibility`, `test:lot3-static`,
  `tools/test_v17_resume_and_scenes.js` et
  `tools/test_v17_restart_and_display.js` ;
- la tâche complète `:vitrine-video-app:testDebugUnitTest`, qui comprend
  `DeliveryBaselineOperationalTest`, `T4ResponseContractTest` et les diagnostics
  historiques séparés par `TestAssets` ;
- la tâche complète `:vitrine-render-engine:testDebugUnitTest`, lancée sans
  filtre par `tools/run_v17_operational_jvm_tests.sh` ;
- `IntegratedAppInstrumentedTest`, `ShippedTemplatesInstrumentedTest` et
  `BeautyScreensInstrumentedTest` pour les tests device, lorsque CI ou un
  appareil les exécute réellement.

Ces tests ne prouvent pas à eux seuls CameraX, Media3, un rendu MP4, le partage
ou un téléphone. La compilation, la signature et l'exécution device sont des
gates distincts.

## Diagnostics historiques, non livrables

Les anciens tests de la maquette monolithique et les contrats qui ciblent
`MainActivity.kt`/`__vitrineFlow` ne décrivent pas le lanceur V17. Ils restent
des diagnostics host-only, avec `test-fixtures/historical-app-assets` explicitement
réservé à ces tests. Le répertoire n'est jamais un source set Android et son ZIP
Beauty n'est pas empaqueté.

Sont notamment concernés les anciens tests `BeautyCaptureFlowTest`,
`CommerceFormatSelectionTest`, `GuideAudioAndAssetTest`, les assertions de
maquette dans les tests Restauration/AppIntegration/T2, ainsi que
`tools/test_v17_phase1.js`, `tools/test_v17_phase2.js` et
`tools/test_v17_answers_reach_engine.js`. Les tâches JVM complètes les exécutent
aussi, mais leurs résultats restent des diagnostics historiques et ne sont pas
présentés comme des preuves V17 livrées. Leur fixture Beauty diffère de la
référence Git : ne pas la modifier pour masquer un diagnostic.

### Décision de périmètre explicite

`MainActivity.kt` et son client `AssetWebRequestHandler.kt`, y compris son
`ENTRY_URL` historique, ne sont pas le lanceur déclaré du APK : celui-ci est
`DeliveryMainActivity`. Leur ancienne cible ne doit donc pas être réécrite pour
faire passer un test du pipeline V17.

Les scripts `tools/test_v17_phase1.js`, `tools/test_v17_phase2.js` et
`tools/test_v17_answers_reach_engine.js` restent des diagnostics historiques et
ne font pas partie de `test:v17-operational`. Leurs assertions ne sont ni
supprimées ni réécrites pour masquer les écarts : phase1/phase2 encore attachés
à d’anciens symboles natifs, et answers demandant aussi des formats Beauté
hors du pipeline opérationnel. Les migrer vers les surfaces livrées exigera une
spécification et des tests distincts ; ils ne constituent pas une preuve de la
livraison actuelle.

Commande manuelle de diagnostic moteur historique (pas une validation de
livraison) :

```bash
./gradlew :vitrine-render-engine:testDebugUnitTest \
  --tests 'com.vitrinevideo.engine.BeautyT1ContractTest'
```

## Validation device hors livraison CI

Le workflow de livraison ne lance aucun émulateur et ne simule aucun appareil.
Le fondateur installe les APK et exécute personnellement les tests sur son
téléphone Android : caméra, quatre scènes, prévisualisations, montage,
`Film.mp4`, résultats, crédits et abonnements. Ces validations device sont
distinctes des gates A à D et F et ne sont pas revendiquées par la CI.

## Variant de test de livraison

Le défaut Gradle historique reste `candidate` pour ne pas casser l’autre workflow
QA. Le job C de `delivery-motor.yml` définit
`ORG_GRADLE_PROJECT_vitrineTestBuildType=debug` uniquement pour sa commande :

```bash
./gradlew assembleDebug assembleRelease :vitrine-video-app:assembleDebugAndroidTest --stacktrace
```

Ainsi la tâche DebugAndroidTest demandée existe et son APK de test correspond à
l’APK Debug `com.vitrinevideo.app`.

Le workflow normal exécute les gates A, B, C, D et F : contrats, tests JVM,
compilation, signature CI avec audits et empreintes, puis publication de
`release-apk-transfer`. Il n’existe plus d’entrée `compile_only` et aucun job
d’émulateur dans ce parcours. La clé temporaire de CI est une clé de vérification,
pas une clé officielle Play Store ; les tests sur téléphone restent à réaliser par
le fondateur.
