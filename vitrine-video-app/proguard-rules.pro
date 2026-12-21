# androidx.test references this compile-time Error Prone annotation, but the
# annotation library is intentionally not packaged in the application APK.
# R8 should drop the annotation reference rather than treating its optional
# compile-only type as a hard runtime dependency.
-dontwarn com.google.errorprone.annotations.**
