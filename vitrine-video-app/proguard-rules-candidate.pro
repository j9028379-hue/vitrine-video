# Test APK only. The device test calls these classes by name, so R8 must neither
# rename nor remove them. The release build keeps the normal reduction.
-keep class com.vitrinevideo.** { *; }
-keep class kotlin.** { *; }
