plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Stage a filtered copy so the source tree stays intact while the APK only ships
// the active v10 WebView tree (plus packages/music and other production assets).
val filteredMainAssets = layout.buildDirectory.dir("generated/filteredMainAssets")
val stageProductionAssets = tasks.register<Sync>("stageProductionAssets") {
    from(layout.projectDirectory.dir("src/main/assets")) {
        exclude("**/BEAUTE-T1-1.0.1.zip")
        exclude("mockup/assets/**", "**/mockup/assets/**")
        exclude("mockup/vitrine-video-maquette.html", "**/mockup/vitrine-video-maquette.html")
        exclude("mockup/android-bridge.js", "**/mockup/android-bridge.js")
        exclude("mockup/android-host.css", "**/mockup/android-host.css")
    }
    into(layout.buildDirectory.dir("generated/filteredMainAssets"))
}

android {
    namespace = "com.vitrinevideo.app"
    compileSdk = 35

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
            isMinifyEnabled = false
        }
    }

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

    // Use the Sync task as the source so Gradle carries its output dependency into
    // every Android variant's merge-assets task.
    sourceSets.getByName("main").assets.setSrcDirs(listOf(filteredMainAssets.get().asFile))
    // The source set points at a generated directory, so ensure each variant stages
    // the filtered files before its asset merger inspects that path.
    tasks.configureEach {
        if (name.startsWith("merge") && name.endsWith("Assets")) {
            dependsOn(stageProductionAssets)
        }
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
