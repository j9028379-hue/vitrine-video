package com.vitrinevideo.app

import com.vitrinevideo.app.flow.AppExecutionMode
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.engine.capture.CaptureDurationPolicy
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Beauté T1 — contrat end-to-end côté Android (test JVM historique).
 *
 * Vérifie la persistance complète des réponses Beauté T1 : sérialisation JSON,
 * sauvegarde en point de reprise, rechargement dans une nouvelle session, lecture
 * byte-identique, restauration WebView (map de réponses), et validation montage
 * via le paquet historique BEAUTE-T1.
 *
 * Les sept devises sont conservées en texte inline dans le prix : il n'existe
 * aucune clé JSON devise. Les textes du commerçant (accents, apostrophes,
 * espaces, décimales, promotion) traversent toute la chaîne sans réécriture.
 */
class BeautyT1ContractTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    private fun musicLibraryRoot(): File = File(assetsRoot(), "music")

    private fun beautySourceRoot(): File {
        val candidates = listOf(
            File("test-fixtures/beauty-t1-source/T1"),
            File("../test-fixtures/beauty-t1-source/T1")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Beauty T1 source fixture root not found from ${File(".").absolutePath}")
    }

    private fun sha256(file: File): String =
        MessageDigest.getInstance("SHA-256").digest(file.readBytes())
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }

    /** Prix réalistes — un par devise (7), plus une promotion et une décimale. */
    private val priceVariants = listOf(
        "2 500 FCFA",
        "5 000 FCFA au lieu de 10 000 FCFA",
        "À partir de 2 500 FCFA — l'offre d'ouverture",
        "1,850,000 Naira",
        "150 Cedi — élixir du salon, l'huile d'argan",
        "25 000 Francs",
        "12 000 Shillings",
        "800 Rand",
        "60 000 Kwacha"
    )

    private fun beautyAnswers(prix: String): LinkedHashMap<String, String> =
        linkedMapOf(
            "salon" to "L'Institut Éclat & Soi — Cotonou",
            "service" to "Nattes collées d'Afrique de l'Ouest — l'élégance, l'éblouissante",
            "ville" to "Cotonou (Bénin) — quartier Saint-Michel, l'île côté marché",
            "contact" to "+229 01 23 45 67 — l'accueil Fidèle, l'employée du matin",
            "prix" to prix
        )

    @Test
    fun merchantAnswersSurviveJsonSerializationAndCheckpointReloadRestoreByteForByte() {
        val captured = priceVariants.map { price -> beautyAnswers(price) }
        for ((index, answers) in captured.withIndex()) {
            val filesDir = tempFolder.newFolder("beauty-t1-roundtrip-$index")
            val writer = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
            writer.initialize()
            writer.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUSE_T1)
            writer.updateResponses(answers)
            val checkpointText = File(filesDir, "checkpoints/active_session.json").readText()
            assertTrue("checkpoint must contain salon for variant $index", checkpointText.contains("L'Institut"))

            val reader = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
            assertTrue("an unfinished Beauty T1 session must restore", reader.initialize())
            assertEquals(TemplateCatalogue.BEAUTY_COIFFEUSE_T1, reader.templateId)
            assertEquals(answers, reader.responses)
        }
    }

    @Test
    fun restoredResponsesFeedMontageValidationWithoutInventingValues() {
        val answers = beautyAnswers("5 000 FCFA au lieu de 10 000 FCFA — promo d'ouverture de l'été")
            .plus("fin" to "Jusqu'à épuisement du stock — le 31 décembre")
            .toMutableMap()
        // `fin` n'appartient pas au contrat Beauté T1 : la validation montage
        // historique le refuse, comme elle refuse toute clé hors contrat.
        val filesDir = tempFolder.newFolder("beauty-t1-montage-validate")
        val writer = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
        writer.initialize()
        writer.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUSE_T1)
        writer.updateResponses(answers)

        val reader = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
        assertTrue(reader.initialize())
        val restored = reader.responses

        val pkgFile = File(assetsRoot(), "packages/BEAUTE-T1-1.0.1.zip")
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t1-validate-pkg"), musicLibraryRoot())
        }
        try {
            TemplateJobAssembler.validateResponses(pkg, restored)
            throw AssertionError("Une clé hors contrat Beauty T1 aurait dû être refusée")
        } catch (expected: com.vitrinevideo.engine.form.TemplateFormValidationException) {
            assertEquals("UNKNOWN_RESPONSE_KEY", expected.code)
        }

        val contractAnswers = restored - "fin"
        val validated = TemplateJobAssembler.validateResponses(pkg, contractAnswers)
        assertEquals(contractAnswers, validated)
    }

    @Test
    fun allSevenCurrenciesTraverseSerializationCheckpointAndMontageByteForByte() {
        // Parcours actif V18.9 : le package partagé RESTAURATION-T2-1.0.0 (mapping de
        // session Beauty T1). Le package historique BEAUTE-T1-1.0.1 reste intact et
        // ses tests historiques restent présents.
        val pkgFile = File(assetsRoot(), "packages/RESTAURATION-T2-1.0.0.zip")
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t1-seven-pkg"), musicLibraryRoot())
        }
        for ((index, price) in priceVariants.withIndex()) {
            val answers = beautyAnswers(price)
            // 1) Convertir les réponses Beauté en clés canoniques du package source.
            val canonical = MockupResponseMapper.parseFromWebJson(
                JSONObject(answers.toMap()).toString(), TemplateCatalogue.BEAUTY_COIFFEUSE_T1
            )
            assertEquals(setOf("nom", "produit", "quartier", "whatsapp", "prix"), canonical.keys)

            // 2) Enregistrer les réponses canoniques en point de reprise puis recharger.
            val filesDir = tempFolder.newFolder("beauty-t1-seven-$index")
            val writer = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
            writer.initialize()
            writer.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUSE_T1)
            writer.updateResponses(canonical)
            val reader = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
            assertTrue(reader.initialize())
            val restored = reader.responses

            // 3) Identité byte-for-byte : les réponses restaurées sont identiques.
            assertEquals(canonical, restored)

            // 4) Validation avec le package RESTAURATION-T2 : aucune clé devise.
            // Le package source possède un champ facultatif `accroche` : le moteur
            // normalise le résultat avec accroche="" ; aucune valeur n'est inventée.
            val validated = TemplateJobAssembler.validateResponses(pkg, restored)
            assertEquals(setOf("nom", "produit", "quartier", "whatsapp", "prix", "accroche"), validated.keys)
            assertEquals(price, validated["prix"])
            assertEquals("Le champ facultatif accroche est normalisé vide", "", validated["accroche"])
            // Les cinq réponses utilisateur restent intactes ; aucune réponse métier
            // supplémentaire n'est inventée.
            assertEquals(canonical["nom"], validated["nom"])
            assertEquals(canonical["produit"], validated["produit"])
            assertEquals(canonical["quartier"], validated["quartier"])
            assertEquals(canonical["whatsapp"], validated["whatsapp"])
            val payload = JSONObject(validated as Any)
            assertFalse("aucune clé JSON devise ne doit jamais exister", payload.has("devise"))
            assertFalse(payload.has("currency"))

            // 5) Montage bout-en-bout : le prix et les textes arrivent inchangés.
            val sessionId = "beauty-t1-seven-$index"
            val sourceMediaDir = File(beautySourceRoot(), "media")
            val captures = pkg.renderPlan.scenes.map { scene ->
                val file = File(sourceMediaDir, "${scene.id}.mp4")
                assertTrue("Verified source rush is missing: ${scene.id}", file.isFile && file.length() > 0L)
                SceneCaptureDescriptor(
                    sessionId = sessionId,
                    templateId = pkg.templateId,
                    templateVersion = pkg.version,
                    sceneId = scene.id,
                    localVideoPath = file.absolutePath,
                    sha256 = sha256(file),
                    durationUs = CaptureDurationPolicy.requiredDurationUs(scene, pkg.renderPlan.fps),
                    width = 1920,
                    height = 1080,
                    rotation = 0,
                    audioPresent = false,
                    validatedByMerchant = true
                )
            }
            val assembled = TemplateJobAssembler.assemble(
                pkg = pkg,
                sessionId = sessionId,
                rawResponses = restored,
                captures = captures,
                outputDir = tempFolder.newFolder("beauty-t1-seven-out-$index"),
                rotationDbFile = tempFolder.newFile("beauty-t1-seven-rotation-$index.db")
            )
            val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
            assertEquals(price, merchantPayload.getString("prix"))
            assertEquals(canonical["nom"], merchantPayload.getString("nom"))
            assertEquals(canonical["produit"], merchantPayload.getString("produit"))
            assertEquals(canonical["quartier"], merchantPayload.getString("quartier"))
            assertEquals(canonical["whatsapp"], merchantPayload.getString("whatsapp"))
            assertFalse(merchantPayload.has("devise"))
            // Le RenderRequest correspond exactement aux réponses normalisées du validateur
            // (six clés, accroche facultatif vide), pas aux cinq clés brutes de la session.
            assertEquals(validated, assembled.renderRequest.responses)
        }
    }

    @Test
    fun fullCaptureMontageSurvivesRestoreThroughTheAndroidCheckpoint() {
        val pkgFile = File(assetsRoot(), "packages/BEAUTE-T1-1.0.1.zip")
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t1-full-pkg"), musicLibraryRoot())
        }
        val price = "À partir de 2 500 FCFA — l'offre d'ouverture, c'est l'été à Cotonou"
        val answers = beautyAnswers(price)
        val filesDir = tempFolder.newFolder("beauty-t1-full-session")
        val writer = SessionLifecycleManager(filesDir, AppExecutionMode.REAL_APPLICATION)
        writer.initialize()
        writer.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUSE_T1)
        writer.configureForPackage(pkg)

        // Simule quatre prises CameraX validées par le commerçant : fichiers réels
        // possédés par la session, SHA-256 recalculé sur le disque.
        val sourceMediaDir = File(beautySourceRoot(), "media")
        val captureDir = writer.currentSessionCaptureDir()
        val takes = pkg.renderPlan.scenes.mapIndexed { index, scene ->
            val src = File(sourceMediaDir, "${scene.id}.mp4")
            val dest = File(captureDir, "${scene.id}_${System.currentTimeMillis()}_$index.mp4")
            src.copyTo(dest, overwrite = true)
            CapturedSceneTake(
                sceneIndex = index,
                sceneId = scene.id,
                filePath = dest.absolutePath,
                durationUs = CaptureDurationPolicy.requiredDurationUs(scene, pkg.renderPlan.fps),
                width = 720,
                height = 1280,
                rotation = 0,
                audioPresent = false,
                sha256 = sha256(dest),
                source = CaptureSource.CAMERAX_REAL,
                validatedByMerchant = true,
                recordedAtEpochMs = (index + 1L) * 1000L
            )
        }
        takes.forEach { writer.progression.restoreValidatedTake(it) }
        assertTrue(writer.progression.isAllScenesValidated())
        writer.updateResponses(answers)

        // Relancer l'application : la session reprend les prises et les réponses.
        val reader = SessionLifecycleManager(filesDir, AppExecutionMode.REAL_APPLICATION)
        assertTrue(reader.initialize())
        reader.configureForPackage(pkg)
        assertEquals(answers, reader.responses)
        assertEquals(4, reader.progression.allValidatedTakes().size)

        val restoredCaptures = reader.progression.allValidatedTakes().map { take ->
            SceneCaptureDescriptor(
                sessionId = reader.creationId,
                templateId = pkg.templateId,
                templateVersion = pkg.version,
                sceneId = take.sceneId,
                localVideoPath = take.filePath,
                sha256 = sha256(File(take.filePath)),
                durationUs = take.durationUs,
                width = take.width,
                height = take.height,
                rotation = take.rotation,
                audioPresent = take.audioPresent,
                validatedByMerchant = true
            )
        }
        val assembled = TemplateJobAssembler.assemble(
            pkg = pkg,
            sessionId = reader.creationId,
            rawResponses = reader.responses,
            captures = restoredCaptures,
            outputDir = tempFolder.newFolder("beauty-t1-full-out"),
            rotationDbFile = tempFolder.newFile("beauty-t1-full-rotation.db")
        )
        val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
        assertEquals(price, merchantPayload.getString("prix"))
        assertEquals(answers["salon"], merchantPayload.getString("salon"))
        assertEquals(answers["service"], merchantPayload.getString("service"))
        assertFalse(merchantPayload.has("devise"))
    }

    @Test
    fun optionalEmptyMerchantFieldsStayEmptyThroughCheckpointAndMontage() {
        val answers = linkedMapOf(
            "salon" to "Chez Diarra l'élégance",
            "service" to "Soin visage l'éclair — la peau l'embellit, l'attache",
            "ville" to "",
            "contact" to "",
            "prix" to ""
        )
        val filesDir = tempFolder.newFolder("beauty-t1-optional")
        val writer = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
        writer.initialize()
        writer.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUSE_T1)
        writer.updateResponses(answers)
        val reader = SessionLifecycleManager(filesDir, AppExecutionMode.TECHNICAL_TEST)
        assertTrue(reader.initialize())
        assertEquals(answers, reader.responses)

        val pkgFile = File(assetsRoot(), "packages/BEAUTE-T1-1.0.1.zip")
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t1-optional-pkg"), musicLibraryRoot())
        }
        val validated = TemplateJobAssembler.validateResponses(pkg, reader.responses)
        assertEquals(setOf("salon", "service", "ville", "contact", "prix"), validated.keys)
        assertEquals("", validated["ville"])
        assertEquals("", validated["contact"])
        assertEquals("", validated["prix"])
    }
}
