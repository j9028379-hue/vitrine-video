import org.gradle.api.tasks.Sync

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val lot17AssetsDir = layout.buildDirectory.dir("generated/lot17-assets").get().asFile
val prepareLot17Assets = tasks.register<Sync>("prepareLot17Assets") {
    from(layout.projectDirectory.dir("src/main/assets")) {
        exclude("mockup/v10/**")
        exclude("mockup/assets/**")
        exclude("mockup/vitrine-video-maquette.html")
        exclude("mockup/android-bridge.js")
        exclude("mockup/android-host.css")
        exclude("mockup/v17/**/*.webm")
        // Internal review page: kept in the repository, never shipped.
        exclude("mockup/v17/inspection/**")
        // Pages, pictures and voices that no merchant screen opens.
        exclude("mockup/v17/previsualisation/index.html")
        exclude("mockup/v17/scenes/index.html")
        exclude("mockup/v17/suite/exemple-questions-orange.html")
        exclude("mockup/v17/**/*.md")
        exclude("mockup/v17/**/*-fond-blanc.png")
        exclude("mockup/v17/**/*-sans-fleche.png")
        exclude("mockup/v17/**/*header-en.webp")
        exclude("mockup/v17/**/*header-fr.webp")
        exclude("mockup/v17/**/logo-reference*")
        exclude("mockup/v17/assets/illustration*.webp")
        exclude("mockup/v17/avant-tournage/assets/logo-v10.webp")
        exclude("mockup/v17/avant-tournage/assets/scene-film-intro*.webp")
        exclude("mockup/v17/etapes/assets/accueil.webp")
        exclude("mockup/v17/presentations/assets/*-header.webp")
        exclude("mockup/v17/presentations/assets/*-sans-logo.png")
        exclude("mockup/v17/presentations/assets/*-sans-soulignement.webp")
        exclude("mockup/v17/presentations/assets/coiffeu*.mp3")
        exclude("mockup/v17/presentations/assets/estheticienne.mp3")
        exclude("mockup/v17/presentations/assets/v10-original/**/vo-presentation-*.mp3")
        exclude("mockup/v17/renouvellement/assets/mesures-voix-en.json")
        exclude("config/global-music-approval-policy.json")
        exclude("mockup/v17/avant-tournage/assets/personnage-original-detoure.png")
    }
    into(lot17AssetsDir)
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
        // Phones: 64-bit and 32-bit ARM (founder decision, 2026-12-24: many entry-level
        // phones are 32-bit). x86_64 serves the CI emulator.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    buildTypes {
        release {
            // The APK carries the approved private media/catalogue payloads. Keep the
            // executable part optimized so the CI-only candidate stays below the
            // documented 110 MB transfer ceiling without removing any package or media.
            isMinifyEnabled = true
            // Keep all approved XML drawables/resources; the size guard is met by
            // code shrinking, while asset/package audits remain byte-for-byte exact.
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            testProguardFiles("proguard-rules-androidTest.pro")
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
            proguardFile("proguard-rules-candidate.pro")
            resValue("string", "app_name", "Vitrine Vidéo — candidat")
        }
    }

    // Only Lot 17 is an Android delivery surface. The source checkout keeps
    // historical material for provenance and host contracts, but the Android
    // asset source is a generated Sync tree containing only the approved Lot 17
    // runtime, packages and music vaults. This makes the boundary deterministic
    // instead of relying on aapt/source-set excludes that do not match nested
    // asset paths consistently across AGP versions.
    sourceSets["main"].assets.setSrcDirs(listOf(lot17AssetsDir))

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

tasks.configureEach {
    // The generated asset directory is consumed by the normal merge tasks and
    // by the release lint-vital model/analyzer. Declare both edges explicitly
    // so Gradle 8.10 validation cannot observe an implicit output dependency.
    if ((name.startsWith("merge") && name.endsWith("Assets")) ||
        name.contains("lintVital", ignoreCase = true)
    ) {
        dependsOn(prepareLot17Assets)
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
    // AndroidX Test's Kotlin implementation uses kotlin.LazyKt at runner startup.
    // Keep the stdlib in the instrumentation APK as well as the candidate app;
    // the test APK is loaded by a separate classloader on the emulator.
    androidTestImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
}
