plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val repoRoot = rootProject.file("../../../..")
val isolatedApp = rootProject.file("../../app")
val v17App = rootProject.file("../../../../vitrine-video-app/src/main/assets/mockup/v17")
val fusedWebAssets = layout.buildDirectory.dir("generated/delivery-web-assets")

// V17 supplies media which is intentionally ignored by Git. The isolated copy
// overlays the reviewed pages/scripts; duplicate media are byte-identical and
// are checked again by verify_frozen_inputs.py before Android packaging.
val prepareDeliveryWebAssets by tasks.registering(Exec::class) {
    inputs.files(v17App, isolatedApp)
    outputs.dir(fusedWebAssets)
    commandLine(
        "python3",
        rootProject.file("../tools/prepare_webview_assets.py").absolutePath,
        "--v17", v17App.absolutePath,
        "--overlay", isolatedApp.absolutePath,
        "--output", fusedWebAssets.get().asFile.absolutePath
    )
}

val verifyDeliveryInputs by tasks.registering(Exec::class) {
    dependsOn(prepareDeliveryWebAssets)
    workingDir(repoRoot)
    commandLine(
        "python3",
        rootProject.file("../tools/verify_frozen_inputs.py").absolutePath,
        "--repo", repoRoot.absolutePath,
        "--web-root", fusedWebAssets.get().asFile.absolutePath
    )
}

android {
    namespace = "com.vitrinevideo.delivery"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vitrinevideo.delivery"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0-livraison"
    }

    buildTypes {
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    // The fused root contains the 14 reviewed pages and all V17 media. The
    // second root contributes only the frozen runtime assets from the ZIP.
    sourceSets {
        getByName("main") {
            assets.srcDir(fusedWebAssets)
            assets.srcDir(rootProject.file("../assets-runtime"))
        }
    }
}

tasks.matching { it.name.startsWith("process") && it.name.endsWith("Assets") }
    .configureEach { dependsOn(verifyDeliveryInputs) }

dependencies {
    // The engine, CameraX, session, player and audio sources in src/main/kotlin
    // are verbatim Git blobs from 781b3b2. Do not substitute binary JARs here.
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.13.0")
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
