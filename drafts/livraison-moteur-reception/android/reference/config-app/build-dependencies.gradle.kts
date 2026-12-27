// Dépendances exactes pour l'app hôte — versions lues dans META-INF/*.version de l'APK d'origine [OBS]
// + media3 1.5.1 [OBS — chaîne présente dans classes.dex]. AGP 8.7.3, compileSdk 35, minSdk 23, Java 17.
//
// ⚠️ kotlin-stdlib, kotlinx-coroutines et Guava sont DÉJÀ embarqués dans vitrine-engine.jar — NE PAS les redéclarer.
dependencies {
    implementation(files("libs/vitrine-engine.jar"))
    implementation(files("libs/vitrine-capture-chain.jar"))

    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core:1.13.0")
    implementation("androidx.activity:activity:1.7.0")
    implementation("androidx.exifinterface:exifinterface:1.3.6")

    implementation("androidx.camera:camera-core:1.4.0")
    implementation("androidx.camera:camera-camera2:1.4.0")
    implementation("androidx.camera:camera-lifecycle:1.4.0")
    implementation("androidx.camera:camera-video:1.4.0")
    implementation("androidx.camera:camera-view:1.4.0")

    implementation("androidx.media3:media3-common:1.5.1")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-transformer:1.5.1")
    implementation("androidx.media3:media3-effect:1.5.1")
}
