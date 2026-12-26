# Référence exacte 781b3b2 et livraison Android

## Provenance contrôlée

- Commit Git de référence : `781b3b2667ae18704f0f1ceaa3ceb06646556b37`.
- APK local `google_drive/VitrineVideo-APK-ORIGINALE-reference.apk` : 76 433 869 octets ; SHA-256 `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78`.
- Les huit ZIP d'exécution de `android/assets-runtime/packages/` correspondent octet pour octet aux ZIP du commit de référence.
- JAR du moteur : `ee7799c1e219d93633947cef3472494a959f639613940fd62a8aee7feb30488f`.
- JAR de la chaîne de capture : `d113af81e8e114f591d6312614363f7c955c89c08f66f22595fb269b6054d61f`.
- `CameraXSceneRecorder.kt` du projet V17 est identique octet pour octet à celui du commit de référence.

Les fichiers `android/reference/` et `camera-ins-source-v2/` peuvent contenir des stubs ou sorties de décompilation. Ils ne sont pas des sources Git et ne sont pas utilisés comme tels pour la compilation ou la preuve.

## Frontière d'intégration

L'exécution de livraison reste dans `drafts/livraison-moteur-reception/android/webview/`. Les adaptateurs V17 relient uniquement les intentions WebView (`camera.open`, `render.prepare`) aux sessions, captures et exports natifs. Ils ne remplacent pas le moteur, les contracts de capture, le pipeline Media3 ou les packages.

Les adaptations locales de défilement, de retour, de reprise et de nouvelle demande de capture sont conservées séparément de la baseline moteur figée.

## Contrôles disponibles

- Préflight CI local : `prepare_webview_assets.py`, puis `verify_frozen_inputs.py --repo . --web-root <generated> --require-tracked --no-zip` : PASS, 465 fichiers WebView et 521 entrées requises.
- Contrats Node/jsdom de livraison, de reprise, d'acceptation native et de défilement : PASS.
- Compilation locale javac avec stubs : PASS, mais ce n'est pas un build Gradle Android complet.
- Build et publication : workflow GitHub `delivery-motor.yml`, deux APK Release signés avec une clé temporaire du runner et publiés dans une pré-release.

## Limites de preuve

Aucun appareil physique ou émulateur n'est disponible dans l'environnement local. Un build réussi ne prouve donc pas CameraX, la revue, Media3, l'export, le partage ou la reprise sur appareil. Ces parcours restent `ANDROID_DEVICE_UNPROVEN` jusqu'à une validation instrumentée ou physique distincte.
