plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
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
        // Marqueur de build contrôlé pour la simulation TEST_ONLY « Fin d'abonnement ».
        // false dans TOUTES les variantes existantes (debug + release) : le
        // bouton de simulation reste inaccessible jusqu'à ce qu'une variante de
        // test explicitement autorisée l'active. Aucune variante n'est inventée
        // en silence ; la valeur doit être changée uniquement sur autorisation.
        buildConfigField("boolean", "IS_CANDIDATE_TEST_BUILD", "false")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Release commerciale : le marqueur reste FALSE. Le bouton de
            // simulation FIN ABONNEMENT est strictement inaccessible — aucune
            // débit réel, aucun abonnement expiré réel (double garde native et
            // JavaScript). La valeur ne doit jamais être changée ici.
            buildConfigField("boolean", "IS_CANDIDATE_TEST_BUILD", "false")
        }
        // Variante de test explicitement autorisée (directive fondateur §8) :
        // simulation FIN ABONNEMENT disponible pour fondateur/QA, sans débit
        // réel ni création d'un abonnement expiré réel. Double protection native
        // (guard BuildConfig.IS_CANDIDATE_TEST_BUILD) et JavaScript
        // (isCandidateTestBuild === true). Cette variante ne produirait JAMAIS
        // une Release commerciale ; la Release garde false.
        // Correspondance des variantes : le moteur ne fournit que Debug et
        // Release ; la variante FounderQA de l'application utilise la variante
        // Debug du moteur via matchingFallbacks (AGP). Aucun buildType n'est
        // ajouté au moteur ; aucune variante parallèle.
        // Signature : la variante FounderQA utilise la signature Debug
        // existante (apksigner verify doit passer en CI). Aucune clé
        // commerciale, aucun secret dans le dépôt.
        create("founderQA") {
            matchingFallbacks += listOf("debug")
            signingConfig = signingConfigs.getByName("debug")
            buildConfigField("boolean", "IS_CANDIDATE_TEST_BUILD", "true")
        }
    }

    // Correction blocage BuildConfig : active la génération de BuildConfig pour
    // que buildConfigField("IS_CANDIDATE_TEST_BUILD") soit réellement exposé aux
    // variantes Debug/Release/FounderQA. Sans ce drapeau, BuildConfig.IS_CANDIDATE_TEST_BUILD
    // n'existe pas et la compilation échoue. Aucun moteur n'est modifié.
    buildFeatures {
        buildConfig = true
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
