# Sources exactes de la référence 781b3b2

Le module `webview/app` compile les sources Kotlin copiées depuis le commit Git
`781b3b2667ae18704f0f1ceaa3ceb06646556b37`. Aucun fichier décompilé de l'APK n'est
utilisé comme source.

- `SOURCE_EXACT_781B3B2.sha256` contient 61 empreintes SHA-256.
- `tools/verify_exact_reference_sources.py` compare chaque fichier au blob Git original.
- `com/vitrinevideo/engine/**` vient de `vitrine-render-engine/src/main/kotlin/**`.
- `com/vitrinevideo/app/**` vient de `vitrine-video-app/src/main/kotlin/**` pour la
  caméra, les contrats/session, le player et l'audio.
- Les adaptateurs Java `com.vitrinevideo.delivery` et le bridge V17 restent la frontière
  avec la maquette actuelle.

Le module `webview` ne référence plus les deux JAR binaires. Le projet `apk-preuve`
conserve ses JAR historiques pour sa propre preuve ; ils ne sont pas utilisés par
l'APK de livraison `com.vitrinevideo.delivery`.
