# The Candidate app is minified, but the instrumentation APK is only a test
# harness. Keep its test code intact and silence optional compile-only types
# referenced by androidx.test and Error Prone annotations.
-dontshrink
-dontoptimize
-dontobfuscate
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.lang.model.**
