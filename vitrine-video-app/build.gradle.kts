plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.vitrinevideo.app"
    compileSdk = 35
    // The phase-1 evidence APK and its instrumentation APK must share the
    // debuggable founderqa applicationId; do not silently fall back to debug.
    testBuildType = "candidate"

    defaultConfig {
        applicationId = "com.vitrinevideo.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // The APK carries the approved private media/catalogue payloads. Keep the
            // executable part optimized so the CI-only candidate stays below the
            // documented 100 MB transfer ceiling without removing any package or media.
            isMinifyEnabled = true
            // Keep all approved XML drawables/resources; the size guard is met by
            // code shrinking, while asset/package audits remain byte-for-byte exact.
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        create("candidate") {
            initWith(getByName("release"))
            applicationIdSuffix = ".founderqa"
            versionNameSuffix = "-candidate"
            isDebuggable = true
            // Keep the installable QA candidate shrinkable as well. R8 does not
            // touch the WebView/media payload; it removes only unreachable JVM
            // bytecode and keeps the Candidate below the hard byte ceiling.
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            resValue("string", "app_name", "Vitrine Vidéo — candidat")
        }
    }

    // Only Lot 17 is an Android delivery surface. The v10 WebView tree, the
    // superseded shared mockup library, and WebM compatibility copies remain in
    // the checkout for provenance/tests but are deliberately not packaged. The
    // active Lot 17 runtime uses its bundled H.264 MP4 files on Android WebView.
    sourceSets["main"].assets.exclude("mockup/v10/**")
    sourceSets["main"].assets.exclude("mockup/assets/**")
    sourceSets["main"].assets.exclude("mockup/vitrine-video-maquette.html")
    sourceSets["main"].assets.exclude("mockup/android-bridge.js")
    sourceSets["main"].assets.exclude("mockup/android-host.css")
    sourceSets["main"].assets.exclude("mockup/v17/**/*.webm")
    sourceSets["main"].assets.exclude("mockup/v17/avant-tournage/assets/personnage-original-detoure.png")

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    androidResources {
        noCompress += listOf("zip", "mp4", "mp3", "ttf", "webp")
    }
}

dependencies {
    implementation(project(":vitrine-render-engine"))

    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.13.0")

    // Media3 (ExoPlayer for review/final playback + Transformer via engine)
    implementation("androidx.media3:media3-common:1.5.1")
    implementation("androidx.media3:media3-effect:1.5.1")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-transformer:1.5.1")

    // CameraX 1.4.0 for real guided scene capture
    implementation("androidx.camera:camera-core:1.4.0")
    implementation("androidx.camera:camera-camera2:1.4.0")
    implementation("androidx.camera:camera-lifecycle:1.4.0")
    implementation("androidx.camera:camera-video:1.4.0")
    implementation("androidx.camera:camera-view:1.4.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}
