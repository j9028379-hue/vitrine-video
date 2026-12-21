# Cartographie initiale avant modification

| Écran / état | Données / actions | Pont ou retour | Preuve |
|---|---|---|---|
| langue, accueil | FR/EN, continuer | `setLanguage`, `onScreenChanged`, navigation Web | `dispatchRoute`, `etapes.js` |
| secteur, spécialité, présentation, formats | secteur, spécialité, format | `onTemplateSelected(id)` ; alias `r4→RESTAURATION-T5`, `b*→BEAUTE-{specialty}-T*` | bridge `selectedTemplateId`, `TemplateCatalogue.kt` |
| écoute / questions | format, réponses | `saveResponses`, mapper Kotlin, `saveUiCheckpoint` après restauration | `suite.js`, bridge `collectRawAnswers`, `MainActivity.kt` |
| instructions / Parle fort / guide | scène, langue, conseils | `camera.open` via `handleHostRequest`; réponse `receiveCapture` | bridge, `processHostCameraRequest`, `MainActivity.kt` |
| capture et revue natives | prise CameraX, reprise, accepter | overlays natifs, `receiveCapture`, `invalidateCapture`, `requestCaptureRetry`; retour prioritaire natif | `MainActivity.kt` 1500–1879 |
| rendu | quatre couples ordonnés scène/ID | `render.prepare`, `receiveRender`; moteur natif | bridge et `processHostRenderRequest` |
| résultat | ID/URI privé | `share.whatsapp`, `export.save`, `receiveAction` | bridge / MainActivity |
| pays / Pass | pays, Express/Pro | `payment.request`, `receivePayment`; test local uniquement | bridge / `processHostPaymentRequest` |
| restauration | checkpoint, réponses et captures validées | `restoreResponses`, `restoreSessionUi`, `markNativeRestoreComplete` | `MainActivity.kt` 1263–1355, bridge |
