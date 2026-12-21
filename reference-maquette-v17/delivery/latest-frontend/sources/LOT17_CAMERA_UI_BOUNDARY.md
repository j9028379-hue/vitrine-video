# Frontière maquette / caméra / moteur

## Architecture observée dans le dépôt

- `scenes/guide.html` + `guide.js` présentent une vidéo **pédagogique** et les consignes audio. Un badge « VIDÉO D’EXEMPLE » rend explicite que ce média n'est pas la caméra. Le bouton Continuer émet `vitrine:scene-action` puis le bridge `camera.open`.
- `MainActivity.processHostCameraRequest` vérifie la scène et la progression, puis `openSceneCamera` affiche un overlay Android natif avec `PreviewView`. `camera/CameraXSceneRecorder.kt` gère permissions, aperçu, enregistrement, contrôles, fichier et erreurs. Aucune caméra HTML n'a été ajoutée.
- `onRecordingFinished` enregistre une prise provisoire, transmet `receiveCapture`, puis ouvre **la revue native**. `openSceneReview` charge le vrai fichier dans `VitrineMediaPlayer`, affiche succès/lecture/durée/reprise/validation et un message compréhensible en cas d'échec de lecture. La première revue a un bouton audio dédié ; lecture vidéo et récapitulatif sont exclusifs d'après la source native.
- `acceptScene` est l'autorité de validation. Scènes 1–3 : `goToSceneGuide` ; S4 : `requestRender`. `onRetakeCurrentScene` appelle `invalidateCapture` ; un enregistrement annulé utilise `requestCaptureRetry` avec une nouvelle corrélation.
- `VitrineRenderEngine` (`vitrine-render-engine/.../api/`) valide la session, assemble le travail et utilise `Media3RenderPipeline` (`.../export/`). Aucun moteur Kotlin, CameraX, Media3 ou contrat de gabarit n'a été modifié.

La page `previsualisation/vue.html` est une vue web de révision/exemple distincte ; le parcours Android actuel utilise d'abord la revue native. La page web n'affiche pas la chaîne URI, bloque sa validation tant que son média n'est pas chargé et garde un message d'erreur lisible. Aucun faux enregistrement n'est produit.

## Limites / écart identifié

Cette analyse est statique, pas une exécution Android. `MainActivity` affiche encore nativement « Scène n / 4 » dans la caméra **et** la revue (`camSceneBadge`, `revHeaderTitle`). Le badge rejeté a été retiré de la page web, mais il ne peut pas être retiré de ces overlays par CSS ou JS sans modifier le Kotlin interdit. La conformité visuelle native n'est donc pas acquise. De plus `CAMERA_INIT_FAILED` peut exposer le message brut d'une exception côté overlay natif ; on ne peut pas démontrer l'absence de chemin technique dans toutes les erreurs natives sans test ni modification native. Les messages d'erreur du résultat web sont, eux, génériques.
