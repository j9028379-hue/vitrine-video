# androidx.test references this compile-time Error Prone annotation, but the
# annotation library is intentionally not packaged in the application APK.
# R8 should drop the annotation reference rather than treating its optional
# compile-only type as a hard runtime dependency.
-dontwarn com.google.errorprone.annotations.**

# AndroidX Test's runner is initialized in the target application's process.
# R8 otherwise removes Kotlin facade classes whose calls are inlined from app
# code, leaving TestDirCalculator with no kotlin.LazyKt at instrumentation
# startup. Keep only the small runtime facades needed by the runner.
-keep class kotlin.Lazy { *; }
-keep class kotlin.LazyKt { *; }
-keep class kotlin.LazyKt__LazyJVMKt { *; }
-keep class kotlin.LazyKt__LazyKt { *; }
-keep class kotlin.Pair { *; }
-keep class kotlin.TuplesKt { *; }
-keep class kotlin.Unit { *; }
-keep class kotlin.StandardKt { *; }
-keep class kotlin.Result { *; }
-keep class kotlin.ResultKt { *; }
-keep class kotlin.PreconditionsKt { *; }
-keep class kotlin.ExceptionsKt { *; }
-keep class kotlin.jvm.internal.Intrinsics { *; }
-keep class kotlin.jvm.internal.FakeKt { *; }
-keep class kotlin.collections.MapsKt { *; }
-keep class kotlin.collections.CollectionsKt { *; }
-keep class kotlin.collections.CollectionsKt___CollectionsKt { *; }
-keep class kotlin.io.CloseableKt { *; }
-keep class kotlin.io.FilesKt { *; }
-keep class kotlin.io.FilesKt__FileReadWriteKt { *; }
-keep class kotlin.text.StringsKt { *; }
