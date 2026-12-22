# The Candidate app is minified, but the instrumentation APK is only a test
# harness. Keep its test code intact and silence optional compile-only types
# referenced by androidx.test and Error Prone annotations.
-dontshrink
-dontoptimize
-dontobfuscate
# AndroidX Test's runner is initialized before the target application classes are
# available to its classloader. Keep the Kotlin runtime used by TestDirCalculator.
-keep class com.vitrinevideo.app.KotlinRuntimeAnchor { *; }
-keep class kotlin.** { *; }
-keep class kotlin.jvm.** { *; }
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.lang.model.**
