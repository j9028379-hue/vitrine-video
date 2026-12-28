# Corrections de compilation V17

La compilation Android continue de partir exclusivement de l’archive Drive
`CODE_SOURCE_COMPLET_CORRIGE_V17.tar.gz`, SHA-256
`67110d7c845fa4792c4772bc107ffbbc215ce640930d95ddf0680bec63fbf8ef`, commit
source `4394ce11a5f3c4e63c30dbec97b0a37c0a31be49`.

L’archive originale n’est jamais réécrite. Après vérification et extraction, le
workflow applique uniquement l’overlay fail-closed
`tools/apply_v17_build_corrections.py`. Le script vérifie l’empreinte attendue
de chaque fichier de l’archive avant de copier la correction revue depuis la
branche. Les médias V17, les paquets, CameraX, Media3, OpenGL, Timeline et les
composants natifs protégés ne sont pas remplacés.

| Fichier | Problème | Correction | Validation |
| --- | --- | --- | --- |
| `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt` | Les réponses MP3/MP4 annonçaient `Cache-Control: public, max-age=31536000, immutable`, alors que le contrat d’assets et le test RFC 206 attendent `no-transform`. | `Cache-Control: no-transform` sur les réponses 200 et 206 à portée audio/vidéo ; longueur exacte et plages RFC 206 conservées. | `GuideAudioAndAssetTest.assetResponseBuilder_servesExactContentLengthAndRfc206RangesForMp3`, plus la suite JVM app. |
| `AppIntegrationContractTest.kt` | Les assertions lisaient l’ancien arbre retiré `mockup/vitrine-video-maquette.html`, `mockup/android-bridge.js` et `mockup/assets`. | Les contrats lisent les pages, le bridge, les 144 MP3, 49 MP4 et 49 WebM de `mockup/v17`, et vérifient le même trajet formulaire/capture/montage. | Suite JVM app et tests de parité V17. |
| `BeautyCaptureFlowTest.kt` | Les contrôles Beauté visaient l’ancien monolithe et des images `b*-...-portrait.webp` absentes de la publication V17. | Les contrôles utilisent les routes V17 `parcours`, `suite`, `scenes`, les posters JPG, les vidéos approuvées et les banques audio propres à chaque spécialité/gabarit. | Contrats Beauté, ressources des 3 spécialités × 3 gabarits × 4 scènes, suite JVM app. |
| `CommerceFormatSelectionTest.kt` | Le test cherchait les anciennes cartes HTML statiques. | Il vérifie la génération des quatre cartes Commerce par `formats/formats.js`, leur état neutre et l’événement de sélection. | Suite JVM app. |
| `RestaurationT1AppFlowTest.kt`, `RestaurationT2AppFlowTest.kt`, `RestaurationT3AppFlowTest.kt`, `RestaurationT5AppFlowTest.kt`, `T2AppFlowTest.kt` | Les contrats d’intégration lisaient l’ancien bridge et l’ancienne maquette, alors que V17 est publié sous `mockup/v17`. | Les assertions conservent les contrats de catalogue, formulaires, routes, sélection, guide scène, audio, capture native et montage, mais pointent vers les fichiers V17 réellement embarqués. Aucun test n’est supprimé ni désactivé. | Suite JVM app complète ; les tests moteur restent inchangés. |

Les fichiers médias et la maquette V17 sont uniquement vérifiés dans l’archive
source autorisée ; ils ne sont pas dupliqués dans cet overlay.
