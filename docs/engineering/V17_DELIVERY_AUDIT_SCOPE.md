# Périmètre des audits de livraison V17

## Source de vérité du livrable

Le lanceur du APK est `com.vitrinevideo.delivery.DeliveryMainActivity`. La chaîne
active est `pack-contracts.js` → `livraison-moteur-native.js` →
`livraison-moteur-adapter.js`, réinjectée après chaque navigation. Le fichier
`mockup/v17/android-v17-bridge.js` est une source V17 conservée, mais ce n'est pas
le transport injecté par `DeliveryMainActivity`; il ne faut pas le prendre pour
une preuve d'exécution native.

La baseline opérationnelle contient exactement huit ZIP Commerce/Restauration.
Les écrans Beauté et leurs sources historiques restent dans le dépôt, mais aucun
ZIP ou aucune bibliothèque musicale Beauté n'entre dans cette baseline. Les
fixtures `test-fixtures/historical-app-assets` ne sont pas un source set Android.

## Diagnostics historiques, pas des succès V17

Les contrôles suivants ont été exécutés et restent rouges ou inutilisables pour
ce livrable; ils ne sont pas masqués ni présentés comme des audits réussis:

- `tools/verify_assembly_contract.py` (copie locale non commitée) demandait les
  anciens `MainActivity`/`V10UiCheckpointStore`, `PriceCurrency`, trois ZIP
  Beauté et des hashes antérieurs à l'isolation. Le lanceur et le périmètre ont
  changé; ses 30 erreurs ne décrivent donc pas le APK V17 actuel.
- `tools/verify_vision_guardrails.py` lit notamment l'ancien
  `MainActivity.kt`, `AssetWebRequestHandler`, `RenderRotationCoordinator`,
  `DeviceMark` et les fixtures `EngineProofInstrumentedTest` supprimés ou
  isolés. Ses contrôles de `localmedia`, `webVideoUri`, `finishOffline` et de la
  progression ne correspondent pas à `DeliveryMainActivity` +
  `localMediaResponse`/`mp4Response` + `CreditLedger`.
- `tools/verify_assembly_map.py` attend encore
  `rotation/answer-slot-maps-1.0.0.json`, absent de la baseline isolée.
- `tools/verify_protected_package_hashes.py` attend les packages Beauté et les
  hashes d'avant la baseline; `tools/verify_global_music_catalog.py` attend
  `music/global-catalog.json`, également retiré de cette baseline.

Ces outils historiques ne sont pas modifiés pour faire semblant de réussir et
ne constituent pas les gates de `delivery-motor.yml`. Leur présence dans le
dépôt ne désactive aucune de leurs protections pour un usage ultérieur.

## Gate V17 appliqué

`tools/verify_v17_delivery.py --source` contrôle la chaîne effective, les huit
ZIP et leurs empreintes, les questionnaires/devises, les prévisualisations,
Résultat, `Film.mp4`, les crédits et l'absence des anciens écrans. En mode
`--apk`, il compare en outre les octets des assets V17 et des huit ZIP avec le
APK construit. Le résultat est un audit statique/APK, pas une preuve CameraX,
Media3, d'un nouveau rendu ou d'un téléphone. Les tests JVM, la compilation,
la signature et le job device restent des gates distincts.
