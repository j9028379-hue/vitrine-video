plugins {
    id("com.android.application")
}

android {
    namespace = "com.vitrinevideo.preuve"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vitrinevideo.preuve"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0-preuve"
    }

    buildTypes {
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Assets partagés avec la livraison : packs + coffres + shaders + config
    sourceSets {
        getByName("main") {
            assets.srcDirs(rootProject.file("../assets-runtime"))
        }
    }
}

dependencies {
    implementation(files("libs/vitrine-engine.jar"))          // LE moteur (gelé)
    implementation(files("libs/vitrine-capture-chain.jar"))   // caméra + countdown + lecteur (compilés)

    // Versions exactes de l'APK d'origine [OBS META-INF] + media3 1.5.1 [OBS dex]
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
    // ⚠️ kotlin-stdlib / coroutines / Guava : déjà DANS vitrine-engine.jar — ne pas ajouter
}
