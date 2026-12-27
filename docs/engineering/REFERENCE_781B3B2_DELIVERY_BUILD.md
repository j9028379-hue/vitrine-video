# Référence exacte 781b3b2 et livraison Android

## Provenance contrôlée

- Commit Git de référence : `781b3b2667ae18704f0f1ceaa3ceb06646556b37`.
- APK local `google_drive/VitrineVideo-APK-ORIGINALE-reference.apk` : 76 433 869 octets ; SHA-256 `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78`.
- Les huit ZIP d'exécution de `android/assets-runtime/packages/` correspondent octet pour octet aux ZIP du commit de référence.
- Le module `delivery` contient 61 sources Kotlin copiées verbatim depuis ce commit ; `SOURCE_EXACT_781B3B2.sha256` et `verify_exact_reference_sources.py` controlent chaque blob Git. Cette provenance ne signifie pas que les sources ont été compilées.
- Les JAR du moteur (`ee7799c1…`) et de la capture (`d113af81…`) restent uniquement dans le projet de preuve historique, pas dans l'APK `delivery`.
- `CameraXSceneRecorder.kt` du projet V17 est identique octet pour octet à celui du commit de référence.

Les fichiers `android/reference/` et `camera-ins-source-v2/` peuvent contenir des stubs ou sorties de décompilation. Ils ne sont pas des sources Git et ne sont pas utilisés comme tels pour la compilation ou la preuve.

## Frontière d'intégration

L'exécution de livraison reste dans `drafts/livraison-moteur-reception/android/webview/`. Son source-set Kotlin contient les sources exactes du moteur, de CameraX, des contrats/session, du player et de l'audio. Les adaptateurs V17 relient uniquement les intentions WebView (`camera.open`, `render.prepare`) aux sessions, captures et exports natifs. Ils ne remplacent pas le moteur, les contracts de capture, le pipeline Media3 ou les packages.

Les adaptations locales de défilement, de retour, de reprise et de nouvelle demande de capture sont conservées séparément de la baseline moteur figée.

## Contrôles disponibles

- Préflight local : `prepare_webview_assets.py`, puis `verify_frozen_inputs.py --repo . --web-root <generated> --require-tracked --no-zip` : contrôles de fusion et de manifestes ; à rejouer après toute modification des sources Web.
- Provenance : `verify_exact_reference_sources.py --repo . --require-tracked` : 61 sources, SHA-256 et blobs Git identiques, aucun JAR moteur/capture dans `delivery`.
- Contrats Node/JSDOM de livraison, de reprise, d’acceptation native et de défilement : les tests du module passent après les dernières modifications ; JSDOM ne valide pas Android.
- Compilation locale : aucun `javac`, Gradle ou `adb` exploitable dans ce sandbox après les dernières modifications. L’ancienne mention d’un javac avec stubs ne prouve pas les sources actuelles.
- Build et publication : le workflow `delivery-motor.yml` est présent, mais aucun nouveau run GitHub n’a été exécuté sur ce worktree dans cette passe. Un ancien run `SUCCESS` ne constitue pas une preuve du worktree actuel.

## Limites de preuve

Aucun appareil physique ou émulateur n'est disponible dans l'environnement local. Un build réussi ne prouve donc pas CameraX, la revue, Media3, l'export, le partage ou la reprise sur appareil. Ces parcours restent `ANDROID_DEVICE_UNPROVEN` jusqu'à une validation instrumentée ou physique distincte.
