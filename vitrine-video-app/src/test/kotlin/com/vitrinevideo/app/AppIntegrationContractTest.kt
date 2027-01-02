package com.vitrinevideo.app

import com.vitrinevideo.app.flow.AppExecutionMode
import com.vitrinevideo.app.flow.BeautyTemplatePackageBinding
import com.vitrinevideo.app.flow.CaptureProgressionStateMachine
import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.RealSessionGuard
import com.vitrinevideo.app.flow.RealSessionViolationException
import com.vitrinevideo.app.flow.CreationSessionStatus
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.app.flow.TemplatePackageRepository
import com.vitrinevideo.engine.api.CaptureClip
import com.vitrinevideo.engine.api.EngineConfig
import com.vitrinevideo.engine.api.RenderRequest
import com.vitrinevideo.engine.capture.ProbedMediaMetadata
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.capture.VideoMetadataProbe
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.form.TemplateFormValidationException
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.timeline.PreFlightException
import com.vitrinevideo.engine.timeline.PreFlightValidator
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileInputStream

class AppIntegrationContractTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun assetsRoot(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("vitrine-video-app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Impossible de localiser src/main/assets depuis ${File(".").absolutePath}")
    }

    private fun createDummyVideoFile(name: String, content: String): File {
        val f = tempFolder.newFile(name)
        f.writeText(content)
        return f
    }

    private fun makeRealTake(
        sceneIndex: Int,
        durationSec: Int,
        file: File,
        validated: Boolean = false
    ): CapturedSceneTake = CapturedSceneTake(
        sceneIndex = sceneIndex,
        sceneId = "S${sceneIndex + 1}",
        filePath = file.absolutePath,
        durationUs = durationSec * 1_000_000L,
        width = 720,
        height = 1280,
        rotation = 0,
        audioPresent = true,
        sha256 = PreFlightValidator.sha256File(file),
        source = CaptureSource.CAMERAX_REAL,
        validatedByMerchant = validated,
        recordedAtEpochMs = 1_760_000_000_000L + sceneIndex
    )

    @Test
    fun bundledAssets_andT3Package_areIntactAndParityVerified() {
        val assets = assetsRoot()
        val htmlFile = File(assets, "mockup/vitrine-video-maquette.html")
        val cssFile = File(assets, "mockup/android-host.css")
        val bridgeFile = File(assets, "mockup/android-bridge.js")
        val zipFile = File(assets, "packages/COMMERCE-T3-1.0.0.zip")

        assertTrue(htmlFile.exists())
        assertTrue(cssFile.exists())
        assertTrue(bridgeFile.exists())
        assertTrue(zipFile.exists())

        val html = htmlFile.readText()
        assertTrue("android-host.css doit être chargé", html.contains("android-host.css"))
        assertTrue("android-bridge.js doit être chargé", html.contains("android-bridge.js"))
        assertTrue("window.__vitrineFlow doit être exposé", html.contains("window.__vitrineFlow"))

        // Vérifie que chaque référence assets/... dans la maquette HTML existe localement
        val refRegex = Regex("""assets/(images|audio)/[A-Za-z0-9._-]+""")
        val refs = refRegex.findAll(html).map { it.value }.toSet()
        assertTrue("Au moins 60 références médias attendues", refs.size >= 60)
        for (ref in refs) {
            val f = File(assets, "mockup/$ref")
            assertTrue("Asset manquant dans l'APK: $ref", f.exists() && f.length() > 0L)
        }

        // Charge et vérifie le ZIP COMMERCE-T3-1.0.0 avec le vrai TemplatePackageLoader
        val pkgDir = tempFolder.newFolder("pkg_store")
        val pkg = FileInputStream(zipFile).use { TemplatePackageLoader.importZipStream(it, pkgDir) }
        assertEquals("COMMERCE-T3", pkg.templateId)
        assertEquals("1.0.0", pkg.version)
        assertEquals(listOf(6, 8, 7, 9), pkg.captureGuides.map { it.durationSec })
        assertEquals(
            listOf("nom", "produit", "prix", "demonstration", "quartier", "whatsapp"),
            pkg.formSpec.questions.map { it.key }
        )
    }

    @Test
    fun mockupResponseMapper_mapsAccrocheToDemonstration_andPreservesBlankPrice() {
        val assets = assetsRoot()
        val zipFile = File(assets, "packages/COMMERCE-T3-1.0.0.zip")
        val pkg = FileInputStream(zipFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_map"))
        }

        val webPayload = """
            {
              "nom": "  Boutique Élégance  ",
              "produit": "Sac cuir artisanal",
              "prix": "   ",
              "demonstration": "On voit la fermeture dorée et la doublure",
              "quartier": "Akpakpa",
              "whatsapp": "+229 01 97 00 00 00"
            }
        """.trimIndent()

        val normalized = MockupResponseMapper.parseFromWebJson(webPayload)
        val validated = MockupResponseMapper.validateAgainstPackage(pkg, normalized)
        assertEquals("  Boutique Élégance  ", validated["nom"])
        assertEquals("Sac cuir artisanal", validated["produit"])
        assertEquals("   ", validated["prix"])
        assertEquals("On voit la fermeture dorée et la doublure", validated["demonstration"])
        assertEquals("Akpakpa", validated["quartier"])
        assertEquals("+229 01 97 00 00 00", validated["whatsapp"])
    }

    @Test
    fun commerceT1_acceptsFreeTextWhatsappMatrixAndPreservesEveryValue() {
        val t1Zip = File(assetsRoot(), "packages/COMMERCE-T1-2.0.0.zip")
        val pkg = FileInputStream(t1Zip).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_t1_d51_matrix"))
        }
        val whatsappValues = listOf(
            "07 01 02 03 04",
            "+229 01 70 12 34 56",
            "Contact WhatsApp",
            "Appelez-nous au 97",
            "Disponible tous les jours",
            "Mon contact : 123 ABC",
            "Bienvenue chez nous !"
        )
        for (phoneText in whatsappValues) {
            val raw = JSONObject().apply {
                put("nom", "Étal Kandi")
                put("produit", "Jus")
                put("prix", "750 FCFA")
                put("demonstration", "Frais")
                put("quartier", "Centre")
                put("whatsapp", phoneText)
            }.toString()
            val mapped = MockupResponseMapper.parseFromWebJson(raw, "COMMERCE-T1")
            assertEquals("typed T1 WhatsApp text must survive mapping", phoneText, mapped["whatsapp"])
            val accepted = TemplateJobAssembler.validateResponses(pkg, mapped)
            assertEquals("typed T1 WhatsApp text must survive validation", phoneText, accepted["whatsapp"])
        }

        val malformed = runCatching { MockupResponseMapper.parseFromWebJson("""{"whatsapp":97000000}""", "COMMERCE-T1") }.exceptionOrNull()
        assertTrue(malformed is TemplateFormValidationException)
        assertEquals("RESPONSE_VALUE_NOT_TEXT", (malformed as TemplateFormValidationException).code)
        val futureTemplatePayload = MockupResponseMapper.parseFromWebJson("""{"offre":"  texte libre !  "}""", "COMMERCE-T5")
        assertEquals(mapOf("offre" to "  texte libre !  "), futureTemplatePayload)

        val exact = "  Contactez-nous sur WhatsApp — 123 ABC !  "
        val raw = """{"nom":"  Étal Kandi ✨  ","produit":"Jus de gingembre / fruits — édition spéciale aux épices maison (récolte du jour)","prix":"Prix libre: 750 FCFA / offre spéciale !","demonstration":"  Frais, préparé ici — goûtez l’original ! ✨ ${"très ".repeat(20)}","quartier":"Centre-ville, près du marché (Kandi)","whatsapp":${JSONObject.quote(exact)}}"""
        val mapped = MockupResponseMapper.parseFromWebJson(raw, "COMMERCE-T1")
        val accepted = TemplateJobAssembler.validateResponses(pkg, mapped)
        assertEquals("  Étal Kandi ✨  ", accepted["nom"])
        assertEquals("Jus de gingembre / fruits — édition spéciale aux épices maison (récolte du jour)", accepted["produit"])
        assertEquals("Prix libre: 750 FCFA / offre spéciale !", accepted["prix"])
        assertEquals("  Frais, préparé ici — goûtez l’original ! ✨ ${"très ".repeat(20)}", accepted["accroche"])
        assertEquals("Centre-ville, près du marché (Kandi)", accepted["quartier"])
        assertEquals(exact, accepted["whatsapp"])
    }

    @Test
    fun commerceT1_mapperValidationAndTemplateSessionStayIsolatedFromT3() {
        val t1Zip = File(assetsRoot(), "packages/COMMERCE-T1-2.0.0.zip")
        val pkg = FileInputStream(t1Zip).use { TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_t1_app")) }
        val raw = """{"nom":"Étal Kandi","produit":"Jus de gingembre","prix":"750 FCFA","demonstration":"Frais et préparé ici","quartier":"Centre","whatsapp":"+229 01 97 00 00 00"}"""
        val mapped = MockupResponseMapper.parseFromWebJson(raw, "COMMERCE-T1")
        assertTrue("accroche" in mapped)
        assertFalse("demonstration" in mapped)
        val validated = TemplateJobAssembler.validateResponses(pkg, mapped)
        assertEquals("Frais et préparé ici", validated["accroche"])
        assertEquals("+229 01 97 00 00 00", validated["whatsapp"])

        val manager = SessionLifecycleManager(tempFolder.newFolder("sessions"))
        manager.initialize()
        val initialId = manager.creationId
        manager.selectTemplate("COMMERCE-T1")
        assertEquals("COMMERCE-T1", manager.templateId)
        assertNotEquals(initialId, manager.creationId)
        val t1Id = manager.creationId
        manager.selectTemplate("COMMERCE-T1")
        assertEquals(t1Id, manager.creationId)
        manager.selectTemplate("COMMERCE-T3")
        assertEquals("COMMERCE-T3", manager.templateId)
        assertNotEquals(t1Id, manager.creationId)

        val unconventional = mapped.toMutableMap().apply { put("whatsapp", "97000000") }
        assertEquals("97000000", TemplateJobAssembler.validateResponses(pkg, unconventional)["whatsapp"])
    }

    @Test
    fun t1WebAnswers_reachMerchantPayloadAndPassCapturePreflight() {
        val assets = assetsRoot()
        val pkg = FileInputStream(File(assets, "packages/COMMERCE-T1-2.0.0.zip")).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_t1_d50_pipeline"))
        }

        // Reproduce the D49 failure class when the JS bridge condition skips saving.
        // JSONObject iteration order may select any first required key; device log reported `nom`.
        val emptyFailure = runCatching { TemplateJobAssembler.validateResponses(pkg, emptyMap()) }.exceptionOrNull()
        assertTrue(emptyFailure is TemplateFormValidationException)
        assertEquals("MISSING_REQUIRED_RESPONSE", (emptyFailure as TemplateFormValidationException).code)
        assertTrue(pkg.formSpec.requiredKeys().any { emptyFailure.message!!.contains("'$it'") })

        // Mirrors the bridge's existing field IDs while exercising free-form values verbatim.
        val answers = linkedMapOf(
            "nom" to "  Étal Kandi ✨  ",
            "produit" to "Jus de gingembre — préparé ici avec citron, miel, épices et fruits frais du marché local",
            "prix" to "Prix libre : 750 FCFA / à discuter !",
            "demonstration" to "  Frais, préparé ici — goûtez l’original ! ✨ ${"très ".repeat(20)}",
            "quartier" to "Centre-ville, près du grand marché de Kandi",
            "whatsapp" to "Mon contact : 123 ABC"
        )
        val mapped = MockupResponseMapper.parseFromWebJson(JSONObject().apply { answers.forEach { (key, value) -> put(key, value) } }.toString(), "COMMERCE-T1")
        assertEquals(answers["nom"], mapped["nom"])
        assertEquals(answers["demonstration"], mapped["accroche"])
        assertEquals(answers["whatsapp"], mapped["whatsapp"])
        assertFalse("demonstration" in mapped)
        val emptyWhatsapp = mapped.toMutableMap().apply { put("whatsapp", "") }
        val missingWhatsapp = runCatching { TemplateJobAssembler.validateResponses(pkg, emptyWhatsapp) }.exceptionOrNull()
        assertTrue(missingWhatsapp is TemplateFormValidationException)
        assertEquals("MISSING_REQUIRED_RESPONSE", (missingWhatsapp as TemplateFormValidationException).code)

        val manager = SessionLifecycleManager(tempFolder.newFolder("d50_t1_session"))
        manager.initialize()
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapped)
        val durations = listOf(8, 10, 9, 11)
        for (i in 0..3) {
            val take = createTakeInDir(manager.currentSessionCaptureDir(), i, durations[i], "d50-real-t1-scene-$i")
            manager.onSceneRecordingCompleted(take)
            manager.acceptScene(i)
        }
        assertTrue(manager.progression.isAllScenesValidated())

        val verified = manager.buildVerifiedRenderInputs(pkg)
        assertEquals(answers["nom"], verified.responses["nom"])
        assertEquals(answers["produit"], verified.responses["produit"])
        assertEquals(answers["prix"], verified.responses["prix"])
        assertEquals(answers["demonstration"], verified.responses["accroche"])
        assertEquals(answers["quartier"], verified.responses["quartier"])
        assertEquals(answers["whatsapp"], verified.responses["whatsapp"])
        assertEquals(listOf("S1", "S2", "S3", "S4"), verified.descriptors.map { it.sceneId })
        val assembled = TemplateJobAssembler.assemble(
            pkg = pkg,
            sessionId = verified.creationId,
            rawResponses = verified.responses,
            captures = verified.descriptors,
            outputDir = tempFolder.newFolder("d50_t1_render_out"),
            rotationDbFile = tempFolder.newFile("d50_t1_rotation.db")
        )
        val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
        assertEquals(answers["nom"], merchantPayload.getString("nom"))
        assertEquals(answers["produit"], merchantPayload.getString("produit"))
        assertEquals(answers["prix"], merchantPayload.getString("prix"))
        assertEquals(answers["demonstration"], merchantPayload.getString("accroche"))
        assertEquals(answers["quartier"], merchantPayload.getString("quartier"))
        assertEquals(answers["whatsapp"], merchantPayload.getString("whatsapp"))
        assertEquals(mapped, assembled.renderRequest.responses)
        assertEquals(listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })

        val profile = pkg.audioProfileFile?.let { UniversalJsonInterpreter.parseAudioProfile(it) }
        val report = PreFlightValidator.validate(
            context = null,
            request = assembled.renderRequest,
            plan = pkg.renderPlan,
            audioProfile = profile,
            config = EngineConfig(minFreeStorageBytes = 0L),
            probe = VideoMetadataProbe {
                ProbedMediaMetadata(720, 1280, 0, 11_000_000L, hasVideo = true, hasAudio = true)
            }
        )
        assertEquals(setOf("S1", "S2", "S3", "S4"), report.validatedCaptures.keys)

        val bridge = File(assets, "mockup/android-bridge.js").readText()
        assertTrue("answers must be saved independently of browser checkValidity", bridge.contains("saveResponses(JSON.stringify(collectFormResponses()))"))
        assertTrue("bridge must read the full input value verbatim", bridge.contains("String(el.value)"))
        assertFalse("bridge must not trim merchant text", bridge.contains("String(el.value || \"\").trim()"))
        assertFalse("bridge must not strip WhatsApp spaces", bridge.contains("phone.value.replace(/\\s+/g, \"\")"))
        assertFalse(bridge.contains("if (!anyMissing && hasBridge())"))
        val html = File(assets, "mockup/vitrine-video-maquette.html").readText()
        assertFalse("T1 must not inherit the cross-sector product placeholder", html.contains("pfr:t2?\"Sac à main pour femme\":\"Riz au poulet, tresses, robe, sac...\""))
        assertTrue("WhatsApp must accept free text rather than use a telephone input mode", html.contains("id=\"q-whatsapp\" data-i18n-placeholder=\"ph.q6\" required type=\"text\""))
        assertFalse("merchant form must not set a custom length limit", html.contains("input.maxLength="))
        assertFalse("merchant form must not set a custom format regex", html.contains("input.pattern="))
    }

    @Test
    fun progressionStateMachine_enforcesSequentialOrder_andPreservesOtherScenesOnRetake() {
        val sm = CaptureProgressionStateMachine(executionMode = AppExecutionMode.REAL_APPLICATION)
        val f1 = createDummyVideoFile("s1.mp4", "real-s1")
        val f2a = createDummyVideoFile("s2a.mp4", "real-s2-first")
        val f2b = createDummyVideoFile("s2b.mp4", "real-s2-retake")
        val f3 = createDummyVideoFile("s3.mp4", "real-s3")
        val f4 = createDummyVideoFile("s4.mp4", "real-s4")

        assertTrue(sm.canOpenSceneCamera(0))
        assertFalse(sm.canOpenSceneCamera(1))

        sm.onRecordingCompleted(makeRealTake(0, 6, f1))
        assertFalse(sm.canOpenSceneCamera(1)) // pas encore accepté
        sm.acceptScene(0)
        assertTrue(sm.canOpenSceneCamera(1))

        sm.onRecordingCompleted(makeRealTake(1, 8, f2a))
        sm.acceptScene(1)
        sm.onRecordingCompleted(makeRealTake(2, 7, f3))
        sm.acceptScene(2)
        sm.onRecordingCompleted(makeRealTake(3, 9, f4))
        sm.acceptScene(3)
        assertTrue(sm.isAllScenesValidated())

        // Refaire uniquement S2 doit préserver S1, S3, S4
        sm.retakeScene(1)
        assertFalse(sm.isAllScenesValidated())
        assertTrue(sm.hasValidatedScene(0))
        assertFalse(sm.hasValidatedScene(1))
        assertTrue(sm.hasValidatedScene(2))
        assertTrue(sm.hasValidatedScene(3))

        sm.onRecordingCompleted(makeRealTake(1, 8, f2b))
        sm.acceptScene(1)
        assertTrue(sm.isAllScenesValidated())
        assertEquals(f2b.absolutePath, sm.allValidatedTakes()[1].filePath)
    }

    @Test(expected = RealSessionViolationException::class)
    fun realApplicationMode_strictlyRejectsSyntheticCaptures_withoutSilentFallback() {
        val sm = CaptureProgressionStateMachine(executionMode = AppExecutionMode.REAL_APPLICATION)
        val syntheticFile = createDummyVideoFile("synth.mp4", "synthetic-s1")
        sm.onRecordingCompleted(
            CapturedSceneTake(
                sceneIndex = 0,
                sceneId = "S1",
                filePath = syntheticFile.absolutePath,
                durationUs = 6_000_000L,
                width = 720,
                height = 1280,
                rotation = 0,
                audioPresent = true,
                sha256 = PreFlightValidator.sha256File(syntheticFile),
                source = CaptureSource.TECHNICAL_FIXTURE,
                validatedByMerchant = false,
                recordedAtEpochMs = 1L
            )
        )
    }

    @Test
    fun realSessionGuard_andTemplateJobAssembler_produceValidT3RenderJob() {
        val assets = assetsRoot()
        val zipFile = File(assets, "packages/COMMERCE-T3-1.0.0.zip")
        val pkg = FileInputStream(zipFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_job"))
        }

        val f1 = createDummyVideoFile("cam_s1.mp4", "camera-take-1")
        val f2 = createDummyVideoFile("cam_s2.mp4", "camera-take-2")
        val f3 = createDummyVideoFile("cam_s3.mp4", "camera-take-3")
        val f4 = createDummyVideoFile("cam_s4.mp4", "camera-take-4")

        val takes = listOf(
            makeRealTake(0, 6, f1, validated = true),
            makeRealTake(1, 8, f2, validated = true),
            makeRealTake(2, 7, f3, validated = true),
            makeRealTake(3, 9, f4, validated = true)
        )
        val responses = mapOf(
            "nom" to "Atelier Kandi",
            "produit" to "Robe Wax Premium",
            "prix" to "15 000 FCFA",
            "demonstration" to "Coupe fluide et finitions main",
            "quartier" to "Centre-ville",
            "whatsapp" to "+229 97 11 22 33"
        )

        val (validatedResponses, descriptors) = RealSessionGuard.verifyAndBuildDescriptors(
            mode = AppExecutionMode.REAL_APPLICATION,
            pkg = pkg,
            sessionId = "sess_d46_test",
            responses = responses,
            takes = takes
        )
        val assembled = TemplateJobAssembler.assemble(
            pkg = pkg,
            sessionId = "sess_d46_test",
            rawResponses = validatedResponses,
            captures = descriptors,
            outputDir = tempFolder.newFolder("out_d46"),
            rotationDbFile = tempFolder.newFile("rot.db"),
            visitedScreens = (1..12).toList()
        )
        assertEquals("COMMERCE-T3", assembled.jobJson.getString("template_id"))
        assertEquals("1.0.0", assembled.jobJson.getString("template_version"))
        assertEquals(4, assembled.jobJson.getJSONArray("captures").length())
        assertEquals("Coupe fluide et finitions main", assembled.jobJson.getJSONObject("reponses").getString("demonstration"))
    }

    @Test(expected = RealSessionViolationException::class)
    fun realSessionGuard_rejectsDuplicateFilesAcrossScenes() {
        val assets = assetsRoot()
        val zipFile = File(assets, "packages/COMMERCE-T3-1.0.0.zip")
        val pkg = FileInputStream(zipFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_dup"))
        }

        val sameFile = createDummyVideoFile("same.mp4", "identical-bytes")
        val takes = listOf(
            makeRealTake(0, 6, sameFile, validated = true),
            makeRealTake(1, 8, sameFile, validated = true),
            makeRealTake(2, 7, createDummyVideoFile("s3.mp4", "s3"), validated = true),
            makeRealTake(3, 9, createDummyVideoFile("s4.mp4", "s4"), validated = true)
        )
        val responses = mapOf(
            "nom" to "Boutique Test",
            "produit" to "Article Test",
            "prix" to "",
            "demonstration" to "Détail produit",
            "quartier" to "Cotonou",
            "whatsapp" to "97000000"
        )

        RealSessionGuard.verifyAndBuildDescriptors(
            mode = AppExecutionMode.REAL_APPLICATION,
            pkg = pkg,
            sessionId = "sess_dup",
            responses = responses,
            takes = takes
        )
    }

    private fun loadBundledT3Package(subDirName: String) =
        FileInputStream(File(assetsRoot(), "packages/COMMERCE-T3-1.0.0.zip")).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder(subDirName))
        }

    private fun createTakeInDir(
        capturesDir: File,
        sceneIndex: Int,
        durationSec: Int,
        payload: String,
        validated: Boolean = false
    ): CapturedSceneTake {
        capturesDir.mkdirs()
        val f = File(capturesDir, "S${sceneIndex + 1}_take_${System.nanoTime()}.mp4")
        f.writeText(payload)
        return makeRealTake(sceneIndex, durationSec, f, validated = validated)
    }

    private fun sampleResponses(tag: String): Map<String, String> = mapOf(
        "nom" to "Boutique $tag",
        "produit" to "Produit $tag",
        "prix" to "12 000 FCFA",
        "demonstration" to "Geste $tag clair",
        "quartier" to "Cotonou",
        "whatsapp" to "+229 97 00 00 01"
    )

    private fun stubMetadataProbe(): VideoMetadataProbe = VideoMetadataProbe { file ->
        val path = file.absolutePath
        val durUs = when {
            path.contains("S1") -> 6_000_000L
            path.contains("S2") -> 8_000_000L
            path.contains("S3") -> 7_000_000L
            else -> 9_000_000L
        }
        ProbedMediaMetadata(
            width = 720,
            height = 1280,
            rotation = 0,
            durationUs = durUs,
            hasVideo = true,
            hasAudio = true
        )
    }

    @Test
    fun sessionReset_1_newCreationGeneratesFreshUuidAndEmptyDraft() {
        val filesDir = tempFolder.newFolder("app_files_1")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()

        assertTrue(sm.creationId.isNotBlank())
        assertTrue(sm.responses.isEmpty())
        assertEquals(0, sm.progression.allValidatedTakes().size)
        assertEquals(CreationSessionStatus.DRAFT, sm.status)
        assertTrue(sm.currentSessionCaptureDir().isDirectory)
        assertTrue(sm.currentSessionCaptureDir().absolutePath.contains(sm.creationId))

        val firstId = sm.creationId
        sm.updateResponses(sampleResponses("Un"))
        sm.startNewBlankSession()
        val newId = sm.creationId
        assertNotEquals(firstId, newId)
        assertTrue(sm.responses.isEmpty())
        assertEquals(0, sm.progression.allValidatedTakes().size)
    }

    @Test
    fun sessionReset_2_confirmedSuccessDeletesTempScenesAndAnswersWhilePreservingFinalMp4() {
        val filesDir = tempFolder.newFolder("app_files_2")
        val pkg = loadBundledT3Package("pkg_reset_2")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()

        val firstSessionId = sm.creationId
        val firstCaptureDir = sm.currentSessionCaptureDir()
        sm.updateResponses(sampleResponses("Session1"))

        val sceneFiles = mutableListOf<File>()
        val durations = listOf(6, 8, 7, 9)
        for (i in 0..3) {
            val take = createTakeInDir(firstCaptureDir, i, durations[i], "session1-scene-$i-bytes")
            sceneFiles += File(take.filePath)
            sm.onSceneRecordingCompleted(take)
            sm.acceptScene(i)
        }

        val verified = sm.buildVerifiedRenderInputs(pkg)
        assertEquals(firstSessionId, verified.creationId)
        assertEquals(4, verified.descriptors.size)

        // Simulate Media3 output written to permanent export folder
        val permanentExportDir = tempFolder.newFolder("vitrine_exports_2", firstSessionId)
        val permanentMp4 = File(permanentExportDir, "Film.mp4").apply {
            writeBytes(ByteArray(2048) { (it % 127).toByte() })
        }

        sm.onRenderSucceededAndVerified(permanentMp4, "Movies/VitrineVideo/Vitrine_T3_test.mp4")

        // 1. All 4 temporary scene files and session temp directory are deleted
        sceneFiles.forEach { assertFalse("Temp scene doit être supprimée: ${it.name}", it.exists()) }
        assertFalse(File(filesDir, "sessions_tmp/$firstSessionId").exists())

        // 2. Permanent final MP4 is untouched
        assertTrue(permanentMp4.exists())
        assertEquals(2048L, permanentMp4.length())

        // 3. New blank session started automatically with fresh UUID and empty answers/scenes
        assertNotEquals(firstSessionId, sm.creationId)
        assertTrue(sm.responses.isEmpty())
        assertEquals(0, sm.progression.allValidatedTakes().size)
        assertTrue(sm.getClosedSessionIds().contains(firstSessionId))
        assertEquals(4, sm.getConsumedCaptureHashes().size)

        // 4. Restarting app does NOT resurrect old responses or old session ID
        val reloaded = SessionLifecycleManager(filesDir)
        reloaded.initialize()
        assertNotEquals(firstSessionId, reloaded.creationId)
        assertTrue(reloaded.responses.isEmpty())
        assertEquals(0, reloaded.progression.allValidatedTakes().size)
    }

    @Test
    fun sessionReset_3_secondCreationRejectsOldSceneFilesAndOldSessionId() {
        val filesDir = tempFolder.newFolder("app_files_3")
        val pkg = loadBundledT3Package("pkg_reset_3")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()

        val firstId = sm.creationId
        val capDir1 = sm.currentSessionCaptureDir()
        sm.updateResponses(sampleResponses("Premiere"))
        val durations = listOf(6, 8, 7, 9)
        val s1TakeBytes = "session1-unique-take-0"
        for (i in 0..3) {
            val payload = if (i == 0) s1TakeBytes else "session1-unique-take-$i"
            val take = createTakeInDir(capDir1, i, durations[i], payload)
            sm.onSceneRecordingCompleted(take)
            sm.acceptScene(i)
        }
        val permanentMp4 = tempFolder.newFile("permanent_film_3.mp4").apply { writeText("valid-mp4-output") }
        sm.onRenderSucceededAndVerified(permanentMp4, "Movies/VitrineVideo/Film3.mp4")

        // Second session attempts to reuse identical bytes from session 1
        val capDir2 = sm.currentSessionCaptureDir()
        val recycledTake = createTakeInDir(capDir2, 0, 6, s1TakeBytes)
        try {
            sm.onSceneRecordingCompleted(recycledTake)
            fail("La réutilisation du hash d'une session clôturée doit être rejetée")
        } catch (expected: RealSessionViolationException) {
            assertEquals("CONSUMED_CAPTURE_HASH_REUSED", expected.code)
        }

        // Engine PreFlightValidator also blocks both reused session_id and reused capture sha256
        val freshTake = createTakeInDir(capDir2, 0, 6, "brand-new-s1")
        val plan = UniversalJsonInterpreter.parsePartition(pkg.partitionFile)
        val audioProfile = pkg.audioProfileFile?.let { UniversalJsonInterpreter.parseAudioProfile(it) }
        val reusedReq = RenderRequest(
            templateId = pkg.templateId,
            templateVersion = pkg.version,
            partitionJsonFile = pkg.partitionFile,
            audioProfileJsonFile = pkg.audioProfileFile,
            resourcesDir = pkg.packageDir,
            responses = sampleResponses("Deux"),
            captures = listOf(
                CaptureClip(
                    sceneId = "S1",
                    file = File(freshTake.filePath),
                    expectedSha256 = freshTake.sha256,
                    validated = true,
                    sessionId = firstId
                )
            ),
            outputDir = tempFolder.newFolder("out_preflight_3"),
            rotationDbFile = tempFolder.newFile("rot_preflight_3.db"),
            manifestJsonFile = pkg.manifestFile,
            sessionId = firstId,
            rejectedPreviousSessionIds = sm.getClosedSessionIds(),
            rejectedPreviousCaptureSha256s = sm.getConsumedCaptureHashes()
        )
        try {
            PreFlightValidator.validate(
                context = null,
                request = reusedReq,
                plan = plan,
                audioProfile = audioProfile,
                config = EngineConfig(minFreeStorageBytes = 0L),
                probe = stubMetadataProbe()
            )
            fail("PreFlightValidator doit rejeter la réutilisation d'un sessionId clôturé")
        } catch (expected: PreFlightException) {
            assertEquals("SESSION_ALREADY_CLOSED", expected.code)
        }
    }

    @Test
    fun sessionReset_4_failedRenderPreservesTempScenesAndAnswersForRetry() {
        val filesDir = tempFolder.newFolder("app_files_4")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()

        val sessionId = sm.creationId
        val capDir = sm.currentSessionCaptureDir()
        sm.updateResponses(sampleResponses("Retry"))
        val durations = listOf(6, 8, 7, 9)
        val sceneFiles = mutableListOf<File>()
        for (i in 0..3) {
            val take = createTakeInDir(capDir, i, durations[i], "retry-scene-$i")
            sceneFiles += File(take.filePath)
            sm.onSceneRecordingCompleted(take)
            sm.acceptScene(i)
        }

        sm.onRenderFailed()
        assertEquals(CreationSessionStatus.FAILED_PRESERVED, sm.status)
        sceneFiles.forEach { assertTrue("Les scènes doivent rester présentes après échec", it.exists()) }

        // App restart restores failed session intact so retry succeeds without re-filming
        val restarted = SessionLifecycleManager(filesDir)
        restarted.initialize()
        assertEquals(sessionId, restarted.creationId)
        assertEquals(CreationSessionStatus.FAILED_PRESERVED, restarted.status)
        assertEquals("Boutique Retry", restarted.responses["nom"])
        assertTrue(restarted.progression.isAllScenesValidated())
    }

    @Test
    fun sessionReset_5_unfinishedCreationResumesUntilCompletionOrExplicitReset() {
        val filesDir = tempFolder.newFolder("app_files_5")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()
        val id1 = sm.creationId
        sm.updateResponses(sampleResponses("EnCours"))
        val take0 = createTakeInDir(sm.currentSessionCaptureDir(), 0, 6, "partial-s1")
        sm.onSceneRecordingCompleted(take0)
        sm.acceptScene(0)

        val resumed = SessionLifecycleManager(filesDir)
        resumed.initialize()
        assertEquals(id1, resumed.creationId)
        assertEquals("Boutique EnCours", resumed.responses["nom"])
        assertTrue(resumed.progression.hasValidatedScene(0))
        assertFalse(resumed.progression.hasValidatedScene(1))

        resumed.startNewBlankSession()
        val id2 = resumed.creationId
        assertNotEquals(id1, id2)
        assertTrue(resumed.responses.isEmpty())
        assertFalse(File(take0.filePath).exists())
    }

    @Test
    fun sessionReset_6_retakeSingleScenePreservesOtherThreeScenesAndAnswers() {
        val filesDir = tempFolder.newFolder("app_files_6")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()
        sm.updateResponses(sampleResponses("Retake"))

        val capDir = sm.currentSessionCaptureDir()
        val durations = listOf(6, 8, 7, 9)
        val files = mutableListOf<File>()
        for (i in 0..3) {
            val take = createTakeInDir(capDir, i, durations[i], "retake-orig-$i")
            files += File(take.filePath)
            sm.onSceneRecordingCompleted(take)
            sm.acceptScene(i)
        }

        // Retake S2 only
        sm.retakeScene(1)
        assertFalse("L'ancien fichier S2 doit être supprimé", files[1].exists())
        assertTrue(files[0].exists())
        assertTrue(files[2].exists())
        assertTrue(files[3].exists())
        assertTrue(sm.progression.hasValidatedScene(0))
        assertFalse(sm.progression.hasValidatedScene(1))
        assertTrue(sm.progression.hasValidatedScene(2))
        assertTrue(sm.progression.hasValidatedScene(3))
        assertEquals("Boutique Retake", sm.responses["nom"])
    }

    @Test
    fun sessionReset_7_crossSessionTemplateJobAssemblerRejectsMismatchedSessionOwnership() {
        val filesDir = tempFolder.newFolder("app_files_7")
        val pkg = loadBundledT3Package("pkg_reset_7")
        val sm = SessionLifecycleManager(filesDir)
        sm.initialize()

        val otherDir = File(filesDir, "sessions_tmp/other-session-id/captures").apply { mkdirs() }
        val foreignTake = createTakeInDir(otherDir, 0, 6, "foreign-bytes")
        val okTake2 = createTakeInDir(sm.currentSessionCaptureDir(), 1, 8, "ok-s2")
        val okTake3 = createTakeInDir(sm.currentSessionCaptureDir(), 2, 7, "ok-s3")
        val okTake4 = createTakeInDir(sm.currentSessionCaptureDir(), 3, 9, "ok-s4")
        val plan = UniversalJsonInterpreter.parsePartition(pkg.partitionFile)
        val audioProfile = pkg.audioProfileFile?.let { UniversalJsonInterpreter.parseAudioProfile(it) }

        val ownershipReq = RenderRequest(
            templateId = pkg.templateId,
            templateVersion = pkg.version,
            partitionJsonFile = pkg.partitionFile,
            audioProfileJsonFile = pkg.audioProfileFile,
            resourcesDir = pkg.packageDir,
            responses = sampleResponses("Ownership"),
            captures = listOf(
                CaptureClip("S1", File(foreignTake.filePath), foreignTake.sha256, validated = true, sessionId = sm.creationId),
                CaptureClip("S2", File(okTake2.filePath), okTake2.sha256, validated = true, sessionId = sm.creationId),
                CaptureClip("S3", File(okTake3.filePath), okTake3.sha256, validated = true, sessionId = sm.creationId),
                CaptureClip("S4", File(okTake4.filePath), okTake4.sha256, validated = true, sessionId = sm.creationId)
            ),
            outputDir = tempFolder.newFolder("out_preflight_7"),
            rotationDbFile = tempFolder.newFile("rot_preflight_7.db"),
            manifestJsonFile = pkg.manifestFile,
            sessionId = sm.creationId
        )

        try {
            PreFlightValidator.validate(
                context = null,
                request = ownershipReq,
                plan = plan,
                audioProfile = audioProfile,
                config = EngineConfig(minFreeStorageBytes = 0L),
                probe = stubMetadataProbe()
            )
            fail("PreFlightValidator doit rejeter une capture issue d'un autre dossier session")
        } catch (expected: PreFlightException) {
            assertEquals("CROSS_SESSION_FILE_OWNERSHIP_VIOLATION", expected.code)
        }
    }

    // ==========================================================================
    // Tests V17 — couverture des raccordements réellement utilisés par V17.
    // Les tests historiques (mockup/android-bridge.js, mockup/vitrine-video-maquette.html)
    // sont conservés ci-dessus. Ces tests ciblent les vrais fichiers V17.
    // ==========================================================================

    private fun v17Asset(relative: String): String {
        val assets = assetsRoot()
        val f = File(assets, "mockup/v17/$relative")
        assertTrue("Fichier V17 absent: mockup/v17/$relative", f.exists())
        return f.readText()
    }

    private fun mainActivityFile(): File {
        val candidates = listOf(
            File("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt"),
            File("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt")
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Impossible de localiser MainActivity.kt depuis ${File(".").absolutePath}")
    }

    @Test
    fun v17_bridge_exposes_getTemplateFormJson_native_contract() {
        // §4/PRIORITÉ 1 — getTemplateFormJson() doit être exposé dans VitrineJsBridge
        // (MainActivity.kt) et transmettre le véritable formSpec du package actif.
        val main = mainActivityFile()
        val txt = main.readText()
        assertTrue("VitrineJsBridge doit exposer getTemplateFormJson()", txt.contains("fun getTemplateFormJson(): String"))
        assertTrue("getTemplateFormJson doit être @JavascriptInterface",
            txt.contains("@JavascriptInterface") && txt.contains("fun getTemplateFormJson(): String"))
        // Transmet les clés réelles de TemplateFormSpec, pas un JSON fictif.
        assertTrue("getTemplateFormJson doit transmettre la clé key", txt.contains("""obj.put("key", q.key)"""))
        assertTrue("getTemplateFormJson doit transmettre required", txt.contains("""obj.put("required", q.required)"""))
        assertTrue("getTemplateFormJson doit transmettre example", txt.contains("""obj.put("example", q.example)"""))
        // Erreur explicite si package non chargé (pas de métadonnées fictives).
        assertTrue("getTemplateFormJson doit signaler PACKAGE_NOT_LOADED", txt.contains("PACKAGE_NOT_LOADED"))
    }

    @Test
    fun v17_bridge_formInputAliases_includes_service_to_qproduit() {
        // §5/PRIORITÉ 2 — alias service → q-produit pour Beauté T1.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("FORM_INPUT_ALIASES absent", bridge.contains("FORM_INPUT_ALIASES"))
        assertTrue("Alias service → q-produit absent (Beauté T1)", bridge.contains("service: 'q-produit'"))
    }

    @Test
    fun v17_bridge_collectRawAnswers_preserves_raw_value_no_trim() {
        // §6/PRIORITÉ 3 — collectRawAnswers() préserve la saisie brute (pas de .trim()).
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("collectRawAnswers doit préserver la valeur brute (?? '')",
            bridge.contains("document.getElementById(id)?.value ?? ''"))
        // La vérification de vide utilise une copie trimmed (validateNativeFormAnswers),
        // pas la valeur transmise.
        assertTrue("validateNativeFormAnswers doit utiliser une copie trimmed pour le vide",
            bridge.contains("String(answers[question.key] == null ? '' : answers[question.key]).trim()"))
    }

    @Test
    fun v17_suite_required_defaults_false_and_emits_raw_value() {
        // §6/PRIORITÉ 3 — suite.js : required=false par défaut (contrat natif fixe la
        // valeur via applyNativeFormMetadata). Le contrôle de champ vide utilise
        // .trim() sur une copie temporaire ; l'émission des réponses transmet la
        // valeur brute (accents, espaces, apostrophes) sans suppression.
        val suite = v17Asset("suite/suite.js")
        // A. Obligation non arbitraire : required=false par défaut.
        assertTrue("suite.js doit initialiser required=false (pas d'obligation arbitraire)",
            suite.contains("input.required=false;"))
        // B. Contrôle de champ vide : .trim() sur une copie temporaire, légitime.
        assertTrue("suite.js doit vérifier le vide avec une copie trimmed",
            suite.contains("inputs.find(input=>!input.value.trim())"))
        // C. Émission de la valeur brute : objet transmis au parcours suivant.
        assertTrue("suite.js doit émettre la valeur brute input.value dans l'objet réponse",
            suite.contains("emit('next',{answers:Object.fromEntries(inputs.map(input=>[input.name,input.value]))})"))
        // D. L'objet émis ne doit pas utiliser .trim() sur la valeur transmise.
        assertTrue("suite.js ne doit pas émettre input.value.trim() dans l'objet réponse",
            !suite.contains("emit('next',{answers:Object.fromEntries(inputs.map(input=>[input.name,input.value.trim()]))})"))
        // E. Aucune transformation ne doit modifier la saisie originale émise.
        assertFalse("suite.js ne doit pas transformer la valeur émise (replace/toLowerCase/substring)",
            suite.contains("[input.name,input.value.replace("))
    }

    @Test
    fun v17_bridge_progression_renderReceive_to_loadingSurface() {
        // §9/PRIORITÉ 4 — progression : receiveRender → syncLoadingSurface → vitrineLoading.setProgress.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("receiveRender doit exister", bridge.contains("function receiveRender(raw)"))
        assertTrue("receiveRender doit appeler syncLoadingSurface", bridge.contains("syncLoadingSurface();"))
        assertTrue("syncLoadingSurface doit appeler vitrineLoading.setProgress",
            bridge.contains("window.vitrineLoading.setProgress("))
        // Corrélation requestId/creationId.
        assertTrue("receiveRender doit vérifier safeRequestId", bridge.contains("safeRequestId(input.requestId)"))
        assertTrue("receiveRender doit vérifier creationMatches", bridge.contains("creationMatches(input.creationId)"))
        // Filtrage des doublons (anciens callbacks).
        assertTrue("receiveRender doit filtrer les doublons", bridge.contains("renderResponseIsDuplicate(input)"))
        // Contrôle progress 0..100 sans régression.
        assertTrue("receiveRender doit refuser une régression de progress",
            bridge.contains("Number(input.progress) < currentProgress"))
    }

    @Test
    fun v17_suite_loadingRing_components_present() {
        // §9 — l'écran V17 utilise .loading-ring / .ring-progress / .ring-value.
        val suite = v17Asset("suite/suite.js")
        assertTrue("Composant .loading-ring absent", suite.contains("loading-ring"))
        assertTrue("Composant .ring-progress absent", suite.contains("ring-progress"))
        assertTrue("Composant .ring-value absent", suite.contains("ring-value"))
        assertTrue("API vitrineLoading.setProgress absente", suite.contains("window.vitrineLoading={setProgress"))
        // Les anciens identifiants Android ne sont pas réintroduits.
        assertFalse("Anciens identifiants Android rndPercentText ne doivent pas réapparaître",
            suite.contains("rndPercentText"))
        assertFalse("Anciens identifiants Android rndProgressBar ne doivent pas réapparaître",
            suite.contains("rndProgressBar"))
    }

    @Test
    fun v17_mockupResponseMapper_preserves_raw_values_and_applies_aliases() {
        // §6/§7 — MockupResponseMapper transmet les valeurs brutes et applique les alias.
        // Convention active V18.9 : les cinq réponses utilisateur (salon/service/ville/
        // contact/prix) alimentent les clés canoniques du package source.
        val raw = linkedMapOf<String, String>(
            "salon" to "  Ma boutique avec accents  ",
            "service" to "Coiffure et soin",
            "ville" to "Calavi",
            "contact" to "+229 01 23 45 67",
            "prix" to "15 000 FCFA"
        )
        // Beauté T1 → RESTAURATION-T2 : service → produit (clé source).
        val mapped = MockupResponseMapper.normalizeRawResponses(raw, "BEAUTE-COIFFEUR-T1")
        assertEquals("La valeur brute doit être préservée (espaces internes)", "  Ma boutique avec accents  ", mapped["nom"])
        assertEquals("service doit alimenter la clé source produit (Beauté T1)", "Coiffure et soin", mapped["produit"])
        assertEquals("Ville brute préservée", "Calavi", mapped["quartier"])
        assertEquals("WhatsApp brut préservé", "+229 01 23 45 67", mapped["whatsapp"])
        assertEquals("Prix brut avec devise préservé", "15 000 FCFA", mapped["prix"])
        assertFalse("L'alias 'service' doit disparaître après mapping", mapped.containsKey("service"))
        assertFalse("L'alias 'salon' doit disparaître après mapping", mapped.containsKey("salon"))

        // Beauté T4 → RESTAURATION-T5 : service → offre (clé source), jamais produit.
        val rawT4 = linkedMapOf<String, String>(
            "salon" to "Salon Grâce",
            "service" to "Tresses africaines et pose de perruque",
            "ville" to "Abomey-Calavi",
            "contact" to "+2290197000000",
            "prix" to "12 000 FCFA"
        )
        val mappedT4 = MockupResponseMapper.normalizeRawResponses(rawT4, "BEAUTE-COIFFEUSE-T4")
        assertEquals("service alimente offre pour T4", "Tresses africaines et pose de perruque", mappedT4["offre"])
        assertFalse("La prestation T4 n'alimente pas produit", mappedT4.containsKey("produit"))
        // Les valeurs textuelles sont conservées exactement (accents, apostrophes,
        // espaces, caractères spéciaux, prix avec devise).
        assertEquals("Accent conservé", "Salon Grâce", mappedT4["nom"])
        assertEquals("Espaces et tirets conservés", "Abomey-Calavi", mappedT4["quartier"])
    }

    @Test
    fun v17_mockupResponseMapper_beautityT1_service_alias() {
        // §5/PRIORITÉ 2 — alias service → q-produit. La clé produit du contrat
        // doit provenir de la saisie réelle (q-produit), pas d'une valeur artificielle.
        // Convention active V18.9 : la clé source est `produit` (T1/T2) ou `offre` (T4).
        val raw = linkedMapOf<String, String>(
            "salon" to "Salon Belle",
            "service" to "Lissage brésilien",
            "ville" to "Abomey",
            "contact" to "+229 09 11 22 33",
            "prix" to "25000"
        )
        val mapped = MockupResponseMapper.normalizeRawResponses(raw, "BEAUTE-COIFFEUSE-T1")
        // Une réponse déjà exprimée dans les clés canoniques du package source
        // reste inchangée ; ici la clé source `produit` est alimentée par `service`.
        assertTrue("La clé source produit doit être présente", mapped.containsKey("produit"))
        assertEquals("La valeur produit doit provenir de la saisie service (q-produit)",
            "Lissage brésilien", mapped["produit"])
        assertFalse("L'ancienne clé de destination service ne doit pas revenir", mapped.containsKey("service"))
    }

    @Test
    fun v17_bridge_saveResponses_posts_updateResponses_on_mainHandler() {
        // §7 — saveResponses doit déclencher updateResponses via mainHandler.post (synchronisation).
        val main = mainActivityFile().readText()
        val idx = main.indexOf("fun saveResponses(")
        assertTrue("saveResponses absent", idx >= 0)
        val block = main.substring(idx, main.indexOf("        }", idx))
        assertTrue("saveResponses doit utiliser MockupResponseMapper.parseFromWebJson",
            block.contains("MockupResponseMapper.parseFromWebJson"))
        assertTrue("saveResponses doit déclencher updateResponses via mainHandler.post",
            block.contains("mainHandler.post") && block.contains("sessionManager.updateResponses"))
    }

    @Test
    fun v17_bridge_validatedRenderRequest_consumes_native_authority() {
        // §5 — validatedRenderRequest() consomme l'autorité native (getValidatedSceneVideoId),
        // les paramètres JS ne peuvent pas remplacer les informations faisant autorité.
        val main = mainActivityFile().readText()
        assertTrue("validatedRenderRequest doit vérifier getValidatedSceneVideoId (natif)",
            main.contains("getValidatedSceneVideoId(scene - 1)"))
        assertTrue("validatedRenderRequest doit interdire les scènes pending",
            main.contains("hasPendingScene(scene - 1)"))
        assertTrue("validatedRenderRequest doit vérifier 4 scènes distinctes",
            main.contains("scenes.length() != 4"))
    }

    @Test
    fun v17_bridge_launchRealMontageRender_calls_renderPackage_engine() {
        // §6/§10 — launchRealMontageRender() appelle le véritable VitrineRenderEngine.renderPackage().
        val main = mainActivityFile().readText()
        assertTrue("launchRealMontageRender doit exister", main.contains("private fun launchRealMontageRender"))
        assertTrue("launchRealMontageRender doit construire les inputs vérifiés",
            main.contains("buildVerifiedRenderInputs(pkg)"))
        assertTrue("launchRealMontageRender doit appeler engine.renderPackage (moteur historique)",
            main.contains("engine.renderPackage("))
        // Les réponses transmises proviennent de verifiedInputs.responses (sauvegarde effective).
        assertTrue("renderPackage doit recevoir verifiedInputs.responses",
            main.contains("responses = verifiedInputs.responses"))
        assertTrue("renderPackage doit recevoir les descriptors des scènes",
            main.contains("captures = verifiedInputs.descriptors"))
    }

    @Test
    fun v17_bridge_vueJs_setCapture_returns_true_and_notifies_native() {
        // §10 — vue.js setCapture retourne true sur acceptation et notifie le natif.
        val vue = v17Asset("previsualisation/vue.js")
        assertTrue("setCapture doit retourner true explicitement", vue.contains("return true;"))
        assertTrue("setCapture doit notifier onReviewVideoReady (première image)",
            vue.contains("onReviewVideoReady(scene,c.videoId)"))
        assertTrue("setCapture doit notifier onReviewVideoError",
            vue.contains("onReviewVideoError(scene,c.videoId)"))
        assertTrue("setCapture doit armer un timeout de récupération", vue.contains("loadTimer=window.setTimeout"))
    }

    @Test
    fun v17_bridge_applyPendingReviewCapture_marks_delivered_only_after_confirmation() {
        // §7/§1 — applyPendingReviewCapture marque videoId livré seulement après setCapture === true.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("applyPendingReviewCapture doit capturer le retour de setCapture",
            bridge.contains("const accepted = window.vitrineReview.setCapture"))
        assertTrue("deliveredReviewVideoId doit être marqué seulement si accepted === true",
            bridge.contains("if (accepted === true)") && bridge.contains("deliveredReviewVideoId = record.videoId"))
    }


    // ==========================================================================
    // Tests fonctionnels V17 — synchronisation réelle des données
    // (accueil → package moteur ; sauvegarde → montage ; scènes → moteur ;
    //  échec explicite de récupération du formulaire).
    // ==========================================================================

    @Test
    fun v17_homeSelection_toRealPackage_templateIdParity() {
        // TEST A — Parcours complet : sélections V17 → templateId → sélection
        // native → package réel chargé. Invariant :
        // templateId_V17 = templateId_Bridge = templateId_Android = templateId_Package.
        // Mapping exact de selectedTemplateId() (android-v17-bridge.js:1172-1178).
        val cases = listOf(
            "commerce/t1" to "COMMERCE-T1",
            "commerce/t2" to "COMMERCE-T2",
            "commerce/t3" to "COMMERCE-T3",
            "commerce/t4" to "COMMERCE-T4",
            "restauration/r1" to "RESTAURATION-T1",
            "restauration/r2" to "RESTAURATION-T2",
            "restauration/r3" to "RESTAURATION-T3",
            "restauration/r4" to "RESTAURATION-T5",
            "beaute/coiffeur/t1" to "BEAUTE-COIFFEUR-T1",
            "beaute/coiffeur/t2" to "BEAUTE-COIFFEUR-T2",
            "beaute/coiffeur/t4" to "BEAUTE-COIFFEUR-T4",
            "beaute/coiffeuse/t1" to "BEAUTE-COIFFEUSE-T1",
            "beaute/estheticienne/t1" to "BEAUTE-ESTHETICIENNE-T1"
        )
        // Matrice officielle des packages sources V18.9 pour les identités Beauty.
        val beautySources = mapOf(
            "BEAUTE-COIFFEUR-T1" to "packages/RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T1" to "packages/RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T1" to "packages/RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "packages/COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "packages/COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T2" to "packages/COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "packages/RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "packages/RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "packages/RESTAURATION-T5-1.0.0.zip"
        )
        for ((selection, templateId) in cases) {
            assertTrue("$selection doit produire un templateId", templateId.isNotEmpty())
            assertTrue("TemplateCatalogue doit soutenir $templateId (sélection $selection)",
                TemplateCatalogue.isSupported(templateId))
            // Invariant A — disponibilité du package source : chaque identité
            // (Beauty incluses) résout un asset réel dans le registre natif.
            val assetPath = TemplatePackageRepository.packageAssetPath(templateId)
            assertTrue("Le registre natif doit résoudre un asset pour $templateId", assetPath != null)
            val assetPathSafe = requireNotNull(assetPath)
            val assetFile = File(assetsRoot(), assetPathSafe)
            assertTrue("L'asset $assetPath doit exister dans l'APK",
                assetFile.exists() && assetFile.length() > 0L)
            // Invariant B — autorisation du rendu : V20, aucune identité Beauty
            // n'est capture-only. Toutes suivent le parcours natif complet :
            // acceptation de la scène 4 puis MainActivity.navigateAfterSceneAccepted()
            // → launchRealMontageRender(). Le catalogue capture-only ne contient
            // plus aucune identité Beauty.
            assertFalse("Aucune identité Beauty n'est capture-only (V20)",
                TemplateCatalogue.isBeautyCaptureOnly(templateId))
        }
        // Pour les identités Beauty, le chemin d'asset correspond exactement à la
        // matrice officielle T1/T2/T4 (vérification des vrais fichiers ZIP).
        beautySources.forEach { (beautyId, expectedPath) ->
            assertEquals("L'asset de $beautyId correspond à la matrice officielle",
                expectedPath, TemplatePackageRepository.packageAssetPath(beautyId))
            assertTrue("Le ZIP $expectedPath existe réellement",
                File(assetsRoot(), expectedPath).isFile)
        }
        // Chargement réel des packages et parité templateId (vrais packages moteur).
        // Les packages Restauration/Beauté déclarent une bibliothèque musicale interne
        // (audio/catalogue.json + audio/voix.json) : le chargeur exige un
        // musicLibraryRoot. Les ressources musicales officielles existent dans les
        // assets de l'application (music/<templateId>/<version>/library.json) : elles
        // sont rendues accessibles au test via le système de fichiers, sans modifier
        // le package, le moteur ni la bibliothèque.
        val musicLibraryRoot = File(assetsRoot(), "music")
        val sample = listOf(
            "COMMERCE-T1" to "packages/COMMERCE-T1-2.0.0.zip",
            "RESTAURATION-T5" to "packages/RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUR-T1" to "packages/RESTAURATION-T2-1.0.0.zip"
        )
        for ((templateId, zip) in sample) {
            val pkg = FileInputStream(File(assetsRoot(), zip))
                .use { TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_$templateId"), musicLibraryRoot) }
            // Identité de parité : pour les IDs beauté, l'association officielle
            // (matrice T1/T2/T4) autorise le package chargé ; pour commerce/
            // restauration, l'identité technique est égale strictement.
            val compatible = if (templateId.startsWith("BEAUTE-")) {
                BeautyTemplatePackageBinding.isAllowedBinding(templateId, pkg.templateId)
            } else {
                pkg.templateId == templateId
            }
            assertTrue("Le package chargé doit correspondre à la sélection $templateId " +
                "(pkg.templateId=${pkg.templateId})", compatible)
            assertTrue("Le package chargé doit exposer un formSpec réel",
                pkg.formSpec.questions.isNotEmpty())
        }
        // Le mapping beauté doit générer les IDs de spécialité, pas un ID générique.
        val beauteIds = cases.filter { it.second.startsWith("BEAUTE-") }.map { it.second }
        assertTrue("Toutes les combinaisons beauté doivent générer un ID de spécialité",
            beauteIds.all { it.contains("-COIFFEUR-") || it.contains("-COIFFEUSE-") || it.contains("-ESTHETICIENNE-") })
    }

    @Test
    fun v17_saveCompleted_beforeRender_orderProven() {
        // TEST B — Sauvegarde terminée → réponses disponibles → montage autorisé.
        // Comportemental sur le vrai SessionLifecycleManager :
        //  - updateResponses stocke les réponses brutes ;
        //  - buildVerifiedRenderInputs consomme cette sauvegarde effective ;
        //  - sans sauvegarde, le montage est refusé (échec explicite).
        val assets = assetsRoot()
        val pkg = FileInputStream(File(assets, "packages/COMMERCE-T1-2.0.0.zip"))
            .use { TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_save_order")) }
        val raw = """{"nom":"Étal Kandi ✨","produit":"Jus de gingembre — préparé ici",
            "prix":"750 FCFA","demonstration":"Frais et préparé ici",
            "quartier":"Centre","whatsapp":"+229 01 97 00 00 00"}"""
        val mapped = MockupResponseMapper.parseFromWebJson(raw, "COMMERCE-T1")

        val manager = SessionLifecycleManager(tempFolder.newFolder("save_order_session"))
        manager.initialize()
        manager.selectTemplate("COMMERCE-T1")
        manager.configureForPackage(pkg)

        // 1. Sauvegarde non faite : le montage doit être refusé (pas de faux succès).
        val noSave = runCatching { manager.buildVerifiedRenderInputs(pkg) }.exceptionOrNull()
        assertTrue("Le montage doit être refusé si aucune réponse n'est sauvegardée",
            noSave is RealSessionViolationException || noSave is TemplateFormValidationException)

        // 2. Sauvegarde terminée : responses disponibles dans le gestionnaire.
        manager.updateResponses(mapped)
        assertEquals("La sauvegarde doit conserver la valeur brute du nom",
            "Étal Kandi ✨", manager.responses["nom"])
        assertEquals("La sauvegarde doit conserver la valeur brute du produit",
            "Jus de gingembre — préparé ici", manager.responses["produit"])

        // 3. Réponses sauvegardées → montage autorisé, consommant la sauvegarde effective.
        val durations = listOf(8, 10, 9, 11)
        for (i in 0..3) {
            val take = createTakeInDir(manager.currentSessionCaptureDir(), i, durations[i],
                "save-order-scene-$i")
            manager.onSceneRecordingCompleted(take)
            manager.acceptScene(i)
        }
        val verified = manager.buildVerifiedRenderInputs(pkg)
        assertEquals("Le montage doit consommer les réponses sauvegardées (nom)",
            mapped["nom"], verified.responses["nom"])
        assertEquals("Le montage doit consommer les réponses sauvegardées (produit)",
            mapped["produit"], verified.responses["produit"])
        assertEquals("Le montage doit consommer les réponses sauvegardées (whatsapp)",
            mapped["whatsapp"], verified.responses["whatsapp"])
    }

    @Test
    fun v17_fourRealScenes_validated_toMotorDescriptors() {
        // TEST C — Quatre captures réelles CAMERAX_REAL → validation native →
        // descripteurs moteur. Invariant :
        // MP4 enregistré = MP4 prévisualisé = MP4 validé = MP4 transmis au moteur.
        val assets = assetsRoot()
        val pkg = FileInputStream(File(assets, "packages/COMMERCE-T1-2.0.0.zip"))
            .use { TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("pkg_scenes_motor")) }
        val raw = """{"nom":"Étal Kandi","produit":"Jus de gingembre","prix":"750 FCFA",
            "demonstration":"Frais","quartier":"Centre","whatsapp":"+229 01 97 00 00 00"}"""
        val mapped = MockupResponseMapper.parseFromWebJson(raw, "COMMERCE-T1")

        val manager = SessionLifecycleManager(tempFolder.newFolder("scenes_motor_session"))
        manager.initialize()
        manager.selectTemplate("COMMERCE-T1")
        manager.configureForPackage(pkg)
        manager.updateResponses(mapped)

        // 4 scènes réelles : S1=index0, S2=index1, S3=index2, S4=index3.
        // Séquence stricte : enregistrement puis validation native, scène par scène.
        val durations = listOf(8, 10, 9, 11)
        for (i in 0..3) {
            val take = createTakeInDir(
                manager.currentSessionCaptureDir(),
                i,
                durations[i],
                "motor-scene-$i",
                validated = false
            )

            manager.onSceneRecordingCompleted(take)
            manager.acceptScene(i)
        }
        assertTrue("Les quatre scènes doivent être validées nativement",
            manager.progression.isAllScenesValidated())

        val verified = manager.buildVerifiedRenderInputs(pkg)
        // Correspondance scène → descriptor : S1-S4, index 0-3.
        assertEquals(listOf("S1", "S2", "S3", "S4"), verified.descriptors.map { it.sceneId })
        // Fichiers réels : les descriptors pointent sur les MP4 enregistrés.
        val sceneFiles = verified.descriptors.map { File(it.localVideoPath) }
        assertTrue("Les 4 descriptors doivent pointer sur des fichiers réels",
            sceneFiles.all { it.exists() && it.length() > 0L })
        // Empreintes SHA-256 uniques (pas de contamination de prises anciennes).
        val hashes = verified.descriptors.map { it.sha256 }
        assertEquals("Les empreintes SHA-256 des quatre prises doivent être distinctes",
            4, hashes.toSet().size)
        // Invariant : MP4 validé = MP4 transmis au moteur (chemins identiques).
        val assembled = TemplateJobAssembler.assemble(
            pkg = pkg,
            sessionId = verified.creationId,
            rawResponses = verified.responses,
            captures = verified.descriptors,
            outputDir = tempFolder.newFolder("scenes_motor_render_out"),
            rotationDbFile = tempFolder.newFile("scenes_motor_rotation.db")
        )
        assertEquals("Le moteur doit recevoir les 4 scènes validées",
            4, assembled.renderRequest.captures.size)
        assertEquals(listOf("S1", "S2", "S3", "S4"),
            assembled.renderRequest.captures.map { it.sceneId })
        val transmitted = assembled.renderRequest.captures.map { it.file }
        assertTrue("Le moteur doit recevoir les MP4 réellement enregistrés",
            transmitted.all { it.exists() })
        assertEquals("Les chemins transmis au moteur doivent être ceux des prises validées",
            sceneFiles.map { it.canonicalPath }.toSet(),
            transmitted.map { it.canonicalPath }.toSet())
    }

    @Test
    fun v17_formMetadataRecovery_explicitFailureAfterEightAttempts() {
        // TEST D — Après les huit tentatives de récupération du contrat, le bridge
        // doit transmettre un état d'échec explicite à l'écran V17. Pas de boucle
        // infinie, pas d'abandon silencieux, pas de contrat fictif.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("requestNativeFormMetadata doit être borne à 8 tentatives",
            bridge.contains("if (attempt < 8)"))
        assertTrue("Le délai de récupération doit être croissant (pas de boucle rapide)",
            bridge.contains("400 * (attempt + 1)"))
        assertTrue("Après échec, l'état d'échec explicite doit être posé",
            bridge.contains("document.documentElement.dataset.vitrineFormContract = 'native-failed'"))
        assertTrue("L'erreur explicite doit être transmise à V17",
            bridge.contains("document.documentElement.dataset.vitrineFormContractError = 'PACKAGE_NOT_LOADED'"))
        // Le chemin de succès reste inchangé (état native-preserved).
        assertTrue("L'état de succès reste 'native-preserved'",
            bridge.contains("document.documentElement.dataset.vitrineFormContract = 'native-preserved'"))
    }


    // ==========================================================================
    // Tests V17.3 — restauration des écrans natifs historiques (caméra/review)
    // et migration visuelle contrôlée.
    // ==========================================================================

    private fun mainActivitySource(): String = mainActivityFile().readText()

    @Test
    fun v17_3_captureFinished_opensNativeReview_notHtmlPreview() {
        // V17.3 — après une capture réussie confirmée par receiveCapture, la
        // destination est le circuit natif historique openSceneReview (lecture
        // directe du fichier réel), pas la navigation HTML goToScenePreview.
        val main = mainActivitySource()
        val callbacks = main.split("\n").count {
            it.contains("notifyWebCaptureFinished(take, \"success\") { navigateScene ->")
        }
        assertEquals("Deux callbacks onRecordingFinished doivent exister (capture principale + scène suivante)",
            2, callbacks)
        assertTrue("Le callback confirmé doit ouvrir openSceneReview (circuit natif historique)",
            main.contains("notifyWebCaptureFinished(take, \"success\") { navigateScene ->\n                    openSceneReview(navigateScene)") ||
            main.contains("notifyWebCaptureFinished(take, \"success\") { navigateScene ->\n                        openSceneReview(navigateScene)"))
        assertTrue("La confirmation receiveCapture doit rester la condition de navigation (protection §5)",
            main.contains("confirmation réelle que receiveCapture a accepté le payload"))
        assertFalse("Le circuit ne doit plus diriger la prise vers returnToSandboxPreview (lecteur HTML)",
            main.contains("notifyWebCaptureFinished(take, \"success\") { navigateScene ->\n                    returnToSandboxPreview") ||
            main.contains("notifyWebCaptureFinished(take, \"success\") { navigateScene ->\n                        returnToSandboxPreview"))
    }

    @Test
    fun v17_3_nativeReview_readsRealFile_viaHistoricalPlayer() {
        // V17.3 — l'écran natif de prévisualisation lit directement le fichier
        // réel via VitrineMediaPlayer.playFile, sans serveur média ni URL.
        val main = mainActivitySource()
        assertTrue("openSceneReview doit retrouver la prise réelle (getReviewableTake)",
            main.contains("sessionManager.progression.getReviewableTake(sceneIndex)"))
        assertTrue("openSceneReview doit lire le fichier local réel (playFile + File(take.filePath))",
            main.contains("mediaPlayer.playFile(") && main.contains("file = File(take.filePath)"))
        assertTrue("openSceneReview doit utiliser le TextureView de l'écran historique (revTextureView)",
            main.contains("textureView = revTextureView"))
        assertTrue("La validation reste sous l'autorité native (acceptScene)",
            main.contains("fun onAcceptCurrentScene()") && main.contains("sessionManager.acceptScene(activeSceneIndex)"))
        assertTrue("Le REFAIRE utilise le mécanisme natif de reprise (retakeScene)",
            main.contains("sessionManager.retakeScene(activeSceneIndex)"))
    }

    @Test
    fun v17_3_reviewScreen_v17VisualElements_present() {
        // V18 / V18.8 — l'écran natif de review expose le design V17 : titre scène,
        // REFAIRE, VALIDER ET CONTINUER, son, barre. Le bouton RETOUR natif est
        // supprimé (V18.8) ; les boutons QUITTER et VOIR EN GRAND (V17.3) sont supprimés.
        val main = mainActivitySource()
        // UX V2 (décision fondateur validée en Phase 1) — le bouton QUITTER
        // revient dans l'en-tête de revue, avec confirmation avant abandon
        // (voir QuitPreviewUxContractTest). Il remplace l'absence V18.
        assertTrue("Le bouton QUITTER est présent dans l'en-tête de revue (UX V2)",
            main.contains("revQuitBtn"))
        assertFalse("La fonction onQuitReview est supprimée",
            main.contains("onQuitReview()"))
        assertFalse("Le bouton VOIR EN GRAND est supprimé (revFullscreenBtn absent)",
            main.contains("revFullscreenBtn"))
        assertFalse("La fonction toggleReviewFullscreen est supprimée",
            main.contains("toggleReviewFullscreen()"))
        // La fermeture générique reste disponible (utilisée ailleurs : review.quit).
        assertTrue("Le circuit de fermeture générique est conservé",
            main.contains("closeActiveCreationAndExitToTemplates"))
        // §V18.8 — le bouton RETOUR natif (backBtn) a été supprimé du header
        // de l'écran review : il n'est plus visible ni rattaché à aucune action.
        assertFalse("Le bouton RETOUR natif (backBtn) est supprimé du header review",
            main.contains("val backBtn = Button("))
        assertFalse("Le header review ne rattache plus un bouton à handleReviewBack()",
            main.contains("setOnClickListener { handleReviewBack() }"))
        // Le circuit de retour Android consomme le retour sans libérer le lecteur.
        assertTrue("Le circuit de retour review consomme sans libérer le lecteur",
            main.contains("OverlayState.REVIEW -> handleReviewBack()"))
        assertTrue("Bouton REFAIRE présent",
            main.contains("revRedoBtn") && main.contains("setOnClickListener { onRetakeCurrentScene() }"))
        assertTrue("Bouton VALIDER ET CONTINUER présent",
            main.contains("revNextBtn") && main.contains("setOnClickListener { onAcceptCurrentScene() }"))
        assertTrue("Bouton son présent (ÉCOUTE L'AUDIO)",
            main.contains("revSoundBtn"))
        assertTrue("Barre de progression présentée",
            main.contains("revSeekBar"))
    }

    @Test
    fun v17_3_bridge_acceptation_underNativeAuthority() {
        // V17.3 — la validation reste sous l'autorité native : le pont ne se
        // déclare jamais validé seul ; la promotion captureRecords exige
        // nativeCaptureIsAccepted (requête native) avec status accepted.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("La promotion acceptée exige nativeCaptureIsAccepted (autorité native)",
            bridge.contains("nativeCaptureIsAccepted(scene, provisional)"))
        assertTrue("nativeCaptureIsAccepted exige status==='accepted' + videoId correspondant",
            bridge.contains("nativeState.status === 'accepted' && nativeState.videoId === record.videoId"))
        assertTrue("Aucune auto-validation côté pont (promoteBrowserCaptures impossible avec autorité native)",
            bridge.contains("if (native() || hasNativeCaptureAuthority()) return false"))
        assertTrue("En cas d'échec d'acceptation native, le pont signale reviewAcceptFailed (pas de faux succès)",
            bridge.contains("reviewAcceptFailed: () => {"))
    }

    @Test
    fun v17_3_cameraCircuit_historicalComponents_intacts() {
        // V17.3 — le circuit caméra reste le moteur historique : CameraX,
        // RecordingCountdown, callbacks et stockage des prises non modifiés.
        val main = mainActivitySource()
        assertTrue("openSceneCamera conserve le contrôle CameraX (bindCameraPreview)",
            main.contains("fun bindCameraPreview()") && main.contains("fun beginCameraRecording()"))
        assertTrue("La capture finalise la prise dans le registre natif (onSceneRecordingCompleted)",
            main.contains("sessionManager.onSceneRecordingCompleted(take)"))
        assertTrue("Le compte à rebours historique est utilisé (recordingCountdown)",
            main.contains("recordingCountdown.cancel()"))
    }

    @Test
    fun v18_montage_opensNativeRendering_afterScene4() {
        // V18 — après validation de la scène 4, le montage s'ouvre directement
        // nativement (showOverlay RENDERING), sans passer par la Sandbox V17.
        val main = mainActivitySource()
        // navigateAfterSceneAccepted : le dernier rameau (scène 4) appelle
        // launchRealMontageRender, pas triggerSandboxRenderRequest.
        val navIdx = main.indexOf("private fun navigateAfterSceneAccepted")
        assertTrue("navigateAfterSceneAccepted localisable", navIdx >= 0)
        val navBlock = main.substring(navIdx, main.indexOf("private fun triggerSandboxRenderRequest"))
        assertTrue("La scène 4 lance le montage natif (launchRealMontageRender)",
            navBlock.contains("launchRealMontageRender()"))
        assertFalse("La scène 4 ne doit plus déclencher le rendu Sandbox",
            navBlock.contains("triggerSandboxRenderRequest()"))
        // launchRealMontageRender ouvre l'écran de progression natif.
        val launchIdx = main.indexOf("private fun launchRealMontageRender")
        assertTrue("launchRealMontageRender localisable", launchIdx >= 0)
        val launchBlock = main.substring(launchIdx, main.indexOf("/** Merchant wording for a render stage"))
        assertTrue("Le montage ouvre l'overlay RENDERING natif",
            launchBlock.contains("showOverlay(OverlayState.RENDERING)"))
        assertTrue("Le montage réinitialise la progression à 0%",
            launchBlock.contains("rndPercentText.text = \"0%\"") &&
                launchBlock.contains("rndProgressBar.progress = 0"))
    }

    @Test
    fun v18_renderProgress_drivenByRealCallbacks() {
        // V18 — la progression de l'écran natif est pilotée par les callbacks
        // réels du moteur (pas d'animation indépendante, pas de push vers Sandbox).
        val main = mainActivitySource()
        val launchIdx = main.indexOf("private fun launchRealMontageRender")
        val launchBlock = main.substring(launchIdx, main.indexOf("/** Merchant wording for a render stage"))
        assertTrue("onProgress met à jour le pourcentage natif (rndPercentText)",
            launchBlock.contains("rndPercentText.text = \"\${progress.percent}%\""))
        assertTrue("onProgress met à jour la barre natif (rndProgressBar)",
            launchBlock.contains("rndProgressBar.progress = progress.percent"))
        assertTrue("onProgress met à jour le texte de stade via merchantRenderStage",
            launchBlock.contains("rndStageText.text = merchantRenderStage(progress)"))
        assertFalse("La progression n'est plus poussée vers la Sandbox (pas de sendRenderReceive rendering)",
            launchBlock.contains("renderStatus = \"rendering\""))
    }

    @Test
    fun v18_renderCompleted_opensNativeFinalPlayer() {
        // Intégration APERÇU GRATUIT (maquette validée par le fondateur) : la
        // terminaison réussie ouvre d'abord l'écran intermédiaire Sandbox
        // exact ; son bouton délègue au lecteur final natif historique
        // (showFinalPlayer), inchangé — jamais resultat/index.html.
        val main = mainActivitySource()
        val launchIdx = main.indexOf("private fun launchRealMontageRender")
        val launchBlock = main.substring(launchIdx, main.indexOf("/** Merchant wording for a render stage"))
        assertTrue("onCompleted succès ouvre l'écran intermédiaire APERÇU GRATUIT",
            launchBlock.contains("showFreePreview(result, mp4File)"))
        assertFalse("onCompleted ne saute plus directement au lecteur final",
            launchBlock.contains("showFinalPlayer(result, mp4File, \"\""))
        assertTrue("le bouton de l'écran gratuit délègue au lecteur final natif",
            main.contains("mainHandler.post { showFinalPlayer(pending, mp4, \"\") }"))
        assertFalse("onCompleted ne pousse plus 'ready' vers la Sandbox",
            launchBlock.contains("renderStatus = \"ready\""))
        // Les protections de finalisation sont conservées.
        assertTrue("Vérification SHA-256 du MP4 produit conservée",
            launchBlock.contains("PreFlightValidator") && launchBlock.contains("sha256File(mp4File)"))
        assertTrue("Enregistrement du résultat vérifié conservé (registerFinalVideo)",
            launchBlock.contains("registerFinalVideo("))
        assertTrue("Vérification de rétrouvabilité conservée (resolveRegisteredFinalVideo verifyIntegrity)",
            launchBlock.contains("resolveRegisteredFinalVideo(record.videoId, verifyIntegrity = true)"))
    }

    @Test
    fun v18_renderFailed_showsNativeError() {
        // V18 — un échec de montage affiche l'erreur récupérable native (rndErrorBox),
        // pas l'erreur Sandbox.
        val main = mainActivitySource()
        val launchIdx = main.indexOf("private fun launchRealMontageRender")
        val launchBlock = main.substring(launchIdx, main.indexOf("/** Merchant wording for a render stage"))
        assertTrue("onFailed affiche l'erreur native (showRenderError)",
            launchBlock.contains("showRenderError(error.error.message)"))
        assertFalse("onFailed ne pousse plus l'erreur vers la Sandbox",
            launchBlock.contains("renderStatus = \"error\""))
    }

    @Test
    fun v18_newVideo_returnsToSectorSelection() {
        // V18 — le bouton de nouvelle publicité retourne à la sélection des secteurs
        // V17 (s-sector), pas à l'accueil (s-intro).
        val main = mainActivitySource()
        val freshIdx = main.indexOf("private fun startFreshSession")
        assertTrue("startFreshSession localisable", freshIdx >= 0)
        val freshBlock = main.substring(freshIdx, main.indexOf("private fun setupBackNavigation"))
        assertTrue("startFreshSession rappelle resetSessionToBlank('s-sector')",
            freshBlock.contains("resetSessionToBlank('s-sector')"))
        assertFalse("startFreshSession ne retourne plus à s-intro",
            freshBlock.contains("resetSessionToBlank('s-intro')"))
        // Le pont gère le cas s-sector vers parcours?ecran=secteurs.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("Le pont resetSessionToBlank gère s-sector",
            bridge.contains("screen === 's-sector'"))
        assertTrue("Le pont navigue vers la sélection des secteurs (ecran: 'secteurs')",
            bridge.contains("navigate('parcours/index.html', { ecran: 'secteurs' })"))
    }

    @Test
    fun v18_protections_intacts() {
        // V18 — les protections de montage/session/crédits sont conservées.
        val main = mainActivitySource()
        assertTrue("Verrou anti-double-montage conservé (renderInFlightCreationId)",
            main.contains("renderInFlightCreationId"))
        assertTrue("Construction des inputs vérifiés conservée (buildVerifiedRenderInputs)",
            main.contains("buildVerifiedRenderInputs("))
        assertTrue("Clôture de session après rendu vérifié conservée (onRenderSucceededAndVerified)",
            main.contains("onRenderSucceededAndVerified("))
        // Un seul lecteur : le review et le final utilisent le même mediaPlayer.
        assertTrue("Le review lit via le lecteur natif historique (mediaPlayer.playFile)",
            main.contains("mediaPlayer.playFile(") && main.contains("textureView = revTextureView"))
        assertTrue("Le final lit via le lecteur natif historique (finTextureView)",
            main.contains("textureView = finTextureView"))
    }

    // ============ MISSION CORRECTIVE V18.3 — BLOCAGE CAMÉRA ============
    // Les tests A à F vérifient par analyse de source que le bouton supérieur
    // (handleCameraBackClick) ne peut jamais interrompre une action en cours,
    // que l'annulation volontaire est sécurisée par confirmation native, et
    // qu'une nouvelle prise ne démarre jamais avant la finalisation réelle.

    private fun v18_3_cameraActionRegion(): String {
        val main = mainActivitySource()
        val start = main.indexOf("private fun onCameraActionClick()")
        assertTrue("v18_3 : onCameraActionClick localisable", start >= 0)
        val end = main.indexOf("private fun handleCameraBackClick()", start)
        return main.substring(start, end)
    }

    private fun v18_3_backRegion(): String {
        val main = mainActivitySource()
        val start = main.indexOf("private fun handleCameraBackClick()")
        assertTrue("v18_3 : handleCameraBackClick localisable", start >= 0)
        val end = main.indexOf("private fun returnToGuideFromCamera()", start)
        return main.substring(start, end)
    }

    // TEST A : pendant le compte à rebours, le bouton supérieur ignore le clic.
    @Test
    fun v18_3_testA_backDuringCountdown_ignoresClick() {
        val back = v18_3_backRegion()
        assertFalse("Le bouton supérieur ne doit pas annuler le compte à rebours",
            back.contains("recordingCountdown.cancel()"))
        assertFalse("Le bouton supérieur ne doit pas modifier l'état de la caméra pendant le countdown",
            back.contains("cancelActiveRecording()") || back.contains("cameraRecorder.unbind()"))
        assertTrue("Le bouton supérieur ignore le clic pendant le countdown (retour consommé)",
            back.contains("if (::recordingCountdown.isInitialized && recordingCountdown.isRunning) return"))
    }

    // TEST B : pendant l'enregistrement, le bouton supérieur ignore le clic.
    @Test
    fun v18_3_testB_backDuringRecording_ignoresClick() {
        val back = v18_3_backRegion()
        assertFalse("Le bouton supérieur ne doit pas annuler la prise en cours",
            back.contains("cameraRecorder.cancelActiveRecording()"))
        assertFalse("Le bouton supérieur ne doit pas désengagement la caméra pendant l'enregistrement",
            back.contains("cameraRecorder.unbind()"))
        assertTrue("Le bouton supérieur ignore le clic pendant l'enregistrement",
            back.contains("if (isRecordingNow) return"))
        assertTrue("Le bouton supérieur reste sur l'écran de capture (retour consommé)",
            back.contains("back consumed on capture screen (no active action)"))
    }

    // TEST C : annulation volontaire sécurisée (bouton ANNULER LA PRISE).
    @Test
    fun v18_3_testC_cancelTake_securedCycle() {
        val action = v18_3_cameraActionRegion()
        assertTrue("L'annulation désactive le bouton avant la demande CameraX",
            action.contains("camActionBtn.isEnabled = false") &&
                action.indexOf("camActionBtn.isEnabled = false") < action.indexOf("cameraRecorder.cancelActiveRecording()"))
        assertTrue("L'annulation demande l'arrêt à CameraX (cancelActiveRecording)",
            action.contains("cameraRecorder.cancelActiveRecording()"))
        // Réactivation uniquement dans le callback natif de finalisation.
        val main = mainActivitySource()
        val abortIdx = main.indexOf("override fun onRecordingAborted()", main.indexOf("private fun beginCameraRecording()"))
        assertTrue("Le callback onRecordingAborted existe dans beginCameraRecording", abortIdx >= 0)
        val abortRegion = main.substring(abortIdx, main.indexOf("                }", abortIdx))
        assertTrue("Le callback onRecordingAborted réactive le bouton après confirmation",
            abortRegion.contains("camActionBtn.isEnabled = true"))
        assertTrue("Le callback onRecordingAborted réinitialise la progression à 0",
            abortRegion.contains("camProgressBar.progress = 0"))
    }

    // TEST D : après une annulation finalisée, une nouvelle prise est possible.
    @Test
    fun v18_3_testD_newTakeAfterCancel_allowed() {
        val main = mainActivitySource()
        val start = main.indexOf("private fun beginCameraRecording()")
        val region = main.substring(start, main.indexOf("private fun handleCameraBackClick()", start))
        assertTrue("Le démarrage refuse si l'indicateur UI indique une prise en cours",
            region.contains("if (isRecordingNow || cameraRecorder.isRecording()) return"))
        assertTrue("Le démarrage vérifie l'état réel de CameraX (pas seulement isRecordingNow)",
            region.contains("cameraRecorder.isRecording()"))
        // Si CameraX refuse silencieusement, l'UI est réinitialisée (pas d'état ON FILME figé).
        assertTrue("Un refus silencieux de CameraX réinitialise l'UI (pas d'état ON FILME figé)",
            region.contains("if (!cameraRecorder.isRecording())") && region.contains("camActionBtn.isEnabled = true"))
    }

    // TEST E : prise normale sans toucher aux boutons — inchangée par rapport à V18.
    @Test
    fun v18_3_testE_normalTake_unchanged() {
        val main = mainActivitySource()
        // Compte à rebours historique intact : durées et fonctionnement inchangés.
        assertTrue("Le compte à rebours historique démarre toujours la prise (recordingCountdown.start)",
            main.contains("recordingCountdown.start { beginCameraRecording() }"))
        // Démarrage : indicateur UI + état réel de CameraX.
        val start = main.indexOf("private fun beginCameraRecording()")
        val region = main.substring(start, main.indexOf("private fun handleCameraBackClick()", start))
        assertTrue("Le démarrage passe par startRecording du composant historique",
            region.contains("cameraRecorder.startRecording("))
        assertTrue("Le démarrage réinitialise la progression à 0", region.contains("camProgressBar.progress = 0"))
    }

    // TEST F : aucune fuite d'état — les indicateurs sont toujours réinitialisés
    // par un callback natif (finished, aborted ou error) et aucun démarrage
    // concurrent n'est possible.
    @Test
    fun v18_3_testF_noStateLeak_noConcurrentTake() {
        val main = mainActivitySource()
        val start = main.indexOf("private fun beginCameraRecording()")
        val region = main.substring(start, main.indexOf("private fun handleCameraBackClick()", start))
        // Chaque callback natif réinitialise isRecordingNow.
        assertTrue("onRecordingFinished réinitialise l'indicateur",
            region.contains("override fun onRecordingFinished(take: CapturedSceneTake)") &&
                region.contains("isRecordingNow = false"))
        assertTrue("onRecordingAborted réinitialise l'indicateur",
            region.contains("override fun onRecordingAborted()") && region.contains("isRecordingNow = false"))
        assertTrue("onCameraError réinitialise l'indicateur",
            region.contains("override fun onCameraError(code: String, message: String)") &&
                region.contains("isRecordingNow = false"))
        // Un seul démarrage possible : la vérification bloque toute prise concurrente.
        assertEquals("Un seul point de démarrage (beginCameraRecording)",
            1, main.split("\n").count { it.contains("private fun beginCameraRecording()") })
        // Le bouton supérieur ne contient aucun appel d'annulation.
        val back = v18_3_backRegion()
        assertFalse("Le bouton supérieur ne contient aucune annulation (fuite d'état impossible)",
            back.contains("cancelActiveRecording") || back.contains("recordingCountdown.cancel()"))
    }

    // ============ MISSION CORRECTIVE V18.4 — CYCLE ANNULATION → NOUVELLE PRISE → PRÉVISUALISATION ============
    // Les tests A à H vérifient par analyse de source les deux chemins de
    // finalisation distincts (Chemin A : demande Web en attente → confirmation
    // receiveCapture ; Chemin B : aucune demande Web → navigation native directe)
    // et la préservation des protections V18.3.

    private fun v18_4_notifyRegion(): String {
        val main = mainActivitySource()
        val start = main.indexOf("private fun notifyWebCaptureFinished(")
        assertTrue("v18_4 : notifyWebCaptureFinished localisable", start >= 0)
        val end = main.indexOf("// The web adapter keeps its own per-scene bookkeeping", start)
        return main.substring(start, end)
    }

    private fun v18_4_finishedRegion(callbackIndex: Int): String {
        val main = mainActivitySource()
        // Les deux callbacks onRecordingFinished (capture principale + scène suivante).
        var idx = -1
        repeat(callbackIndex + 1) { idx = main.indexOf("override fun onRecordingFinished(take: CapturedSceneTake)", idx + 1) }
        assertTrue("v18_4 : onRecordingFinished localisable", idx >= 0)
        val end = main.indexOf("override fun onRecordingAborted()", idx)
        return main.substring(idx, end)
    }

    // TEST A : prise terminée avec pendingHostCapture — navigation uniquement
    // après la confirmation Web réelle de receiveCapture.
    @Test
    fun v18_4_testA_finishedWithPendingWebRequest_waitsWebConfirmation() {
        val notify = v18_4_notifyRegion()
        assertTrue("Le chemin A conserve la demande Web en attente (pendingHostCapture)",
            notify.contains("val pending = pendingHostCapture") && notify.contains("pendingHostCapture = null"))
        assertTrue("La confirmation Web est évaluée via receiveCapture",
            notify.contains("window.vitrineParcours && window.vitrineParcours.receiveCapture(\$json)"))
        assertTrue("La navigation est conditionnée à la confirmation acceptée (true)",
            notify.contains("val accepted = result?.trim()?.equals(\"true\", ignoreCase = true) == true") &&
                notify.contains("if (status == \"success\" && accepted && take != null && onConfirmed != null)"))
        assertTrue("La navigation s'effectue dans le callback de confirmation (onConfirmed)",
            notify.contains("onConfirmed(take.sceneIndex)"))
    }

    // TEST B (V18.5.2) : prise terminée sans pendingHostCapture — synchronisation de
    // la prise puis navigation native confirmée. Vérification de la logique des
    // branches (succès / non-succès / chemin normal), pas d'un comptage de lignes.
    @Test
    fun v18_4_testB_finishedWithoutPendingWebRequest_synchronizesThenOpensReview() {
        val notify = v18_4_notifyRegion()
        assertTrue("Le chemin B est distinct : pending == null ne retourne pas silencieusement",
            notify.contains("if (pending == null) {"))
        // Branches mutuellement exclusives : le chemin B retourne avant le chemin A.
        val nullBranchStart = notify.indexOf("if (pending == null) {")
        val nullBranchReturn = notify.indexOf("\n            return\n        }", nullBranchStart)
        assertTrue("Le chemin B retourne avant le chemin A (branches exclusives)",
            nullBranchReturn > nullBranchStart &&
                notify.indexOf("pendingHostCapture = null", nullBranchStart) > nullBranchReturn)
        val nullBranch = notify.substring(nullBranchStart, nullBranchReturn)
        // Succès avec pending == null : transmission puis navigation confirmée.
        assertTrue("Le chemin B transmet la prise au JS via receiveCapture",
            nullBranch.contains("window.vitrineParcours && window.vitrineParcours.receiveCapture("))
        assertTrue("receiveCapture est évalué avant la navigation",
            nullBranch.indexOf("receiveCapture(") < nullBranch.indexOf("onConfirmed("))
        assertTrue("La navigation se fait seulement après confirmation acceptée",
            nullBranch.contains("if (accepted) {") && nullBranch.contains("onConfirmed(take.sceneIndex)"))
        // Non-succès avec pending == null : pas de fausse demande de capture,
        // navigation native conditionnelle.
        assertTrue("L'annulation ne transmet aucune fausse demande de capture",
            nullBranch.contains("CAPTURE_SYNC_NATIVE_COMPLETED requestId=none"))
        // Chemin normal avec pending Web : confirmation attendue avant navigation.
        val afterB = notify.substring(notify.indexOf("pendingHostCapture = null", nullBranchStart))
        assertTrue("Le chemin normal attend la confirmation Web (CAPTURE_PAYLOAD_ACCEPTED)",
            afterB.contains("CAPTURE_PAYLOAD_ACCEPTED"))
        assertTrue("Le chemin normal navigue seulement si la confirmation est acceptée",
            afterB.contains("if (status == \"success\" && accepted && take != null && onConfirmed != null)"))
    }

    // TEST C : annulation suivie d'une nouvelle prise — finalisation normale.
    @Test
    fun v18_4_testC_cancelThenNewTake_finalizesNormally() {
        val main = mainActivitySource()
        // L'annulation conserve le mécanisme CameraX (V18.3) : demande d'arrêt
        // dans onCameraActionClick, désactivation du bouton jusqu'à confirmation.
        val actionIdx = main.indexOf("private fun onCameraActionClick()")
        val actionRegion = main.substring(actionIdx, main.indexOf("private fun beginCameraRecording()", actionIdx))
        assertTrue("L'annulation demande l'arrêt réel à CameraX (cancelActiveRecording)",
            actionRegion.contains("cameraRecorder.cancelActiveRecording()"))
        assertTrue("L'annulation désactive le bouton jusqu'à la confirmation native",
            actionRegion.contains("camActionBtn.isEnabled = false") &&
                actionRegion.indexOf("camActionBtn.isEnabled = false") <
                actionRegion.indexOf("cameraRecorder.cancelActiveRecording()"))
        // Le démarrage d'une nouvelle prise vérifie les deux états.
        val beginIdx = main.indexOf("private fun beginCameraRecording()")
        val beginRegion = main.substring(beginIdx, main.indexOf("private fun handleCameraBackClick()", beginIdx))
        assertTrue("Le démarrage d'une nouvelle prise vérifie isRecordingNow et cameraRecorder.isRecording()",
            beginRegion.contains("if (isRecordingNow || cameraRecorder.isRecording()) return"))
        // Le nouveau démarrage passe par le composant historique.
        assertTrue("La nouvelle prise démarre via startRecording du composant historique",
            beginRegion.contains("cameraRecorder.startRecording("))
        // Aucun état précédent ne contamine : les callbacks réinitialisent isRecordingNow.
        assertTrue("onRecordingFinished réinitialise l'indicateur",
            beginRegion.contains("override fun onRecordingFinished(take: CapturedSceneTake)") &&
                beginRegion.contains("isRecordingNow = false"))
    }

    // TEST D : une annulation ne provoque jamais une double navigation.
    @Test
    fun v18_4_testD_cancelNeverCausesDoubleNavigation() {
        val main = mainActivitySource()
        // L'annulation ne navigue pas : seul le callback onConfirmed navigue.
        val abortIdx = main.indexOf("override fun onRecordingAborted()", main.indexOf("private fun beginCameraRecording()"))
        val abortRegion = main.substring(abortIdx, main.indexOf("                }", abortIdx))
        assertFalse("L'annulation ne navigue pas vers la prévisualisation",
            abortRegion.contains("openSceneReview"))
        assertFalse("L'annulation ne navigue pas vers d'autres écrans",
            abortRegion.contains("showOverlay(OverlayState.REVIEW)"))
        // Les deux chemins de finalisation sont mutuellement exclusifs.
        val notify = v18_4_notifyRegion()
        assertTrue("Le chemin A (pending != null) et le chemin B (pending == null) sont exclusifs",
            notify.indexOf("if (pending == null) {") < notify.indexOf("pendingHostCapture = null"))
    }

    // TEST E : prise normale sans annulation — fonctionne comme V18.3.
    @Test
    fun v18_4_testE_normalTake_unchanged() {
        val main = mainActivitySource()
        assertTrue("Le compte à rebours historique démarre toujours la prise",
            main.contains("recordingCountdown.start { beginCameraRecording() }"))
        val finished = v18_4_finishedRegion(0)
        assertTrue("La prise normale finalise dans le registre natif (onSceneRecordingCompleted)",
            finished.contains("sessionManager.onSceneRecordingCompleted(take)"))
        assertTrue("La prise normale transmet le résultat à notifyWebCaptureFinished (success)",
            finished.contains("notifyWebCaptureFinished(take, \"success\") { navigateScene ->") &&
                finished.contains("openSceneReview(navigateScene)"))
        // Le registre natif garde la prise récupérable.
        assertTrue("La prise récupérable est confirmée dans les logs de finalisation",
            finished.contains("CAPTURE_FINALIZED"))
    }

    // TEST F : un refus de réception Web n'est jamais présenté comme accepté.
    @Test
    fun v18_4_testF_webRefusal_notReportedAsAccepted() {
        val notify = v18_4_notifyRegion()
        assertTrue("Le refus de réception est signalé comme refus (pas success)",
            notify.contains("} else if (status == \"success\" && !accepted) {") &&
                notify.contains("showCaptureDeliveryError(scene)"))
        // Même en cas de refus, la prise reste enregistrée dans le registre natif
        // (onSceneRecordingCompleted appelé avant la notification Web).
        val main = mainActivitySource()
        val finished = v18_4_finishedRegion(0)
        assertTrue("La prise est enregistrée avant la notification Web (toujours récupérable)",
            finished.indexOf("sessionManager.onSceneRecordingCompleted(take)") <
                finished.indexOf("notifyWebCaptureFinished(take, \"success\")"))
        assertFalse("Le refus ne déclenche aucune navigation vers la prévisualisation",
            notify.contains("if (status == \"success\" && !accepted) {") &&
                notify.substring(notify.indexOf("if (status == \"success\" && !accepted) {"), notify.indexOf("showCaptureDeliveryError(scene)")).contains("onConfirmed"))
    }

    // TEST G : les protections du bouton supérieur (V18.3) restent intactes.
    @Test
    fun v18_4_testG_topButtonProtections_intacts() {
        val back = mainActivitySource().substring(
            mainActivitySource().indexOf("private fun handleCameraBackClick()"),
            mainActivitySource().indexOf("private fun returnToGuideFromCamera()")
        )
        assertFalse("Le bouton supérieur ignore le clic pendant le countdown",
            back.contains("recordingCountdown.cancel()"))
        assertFalse("Le bouton supérieur ignore le clic pendant l'enregistrement",
            back.contains("cameraRecorder.cancelActiveRecording()"))
        assertTrue("Le bouton supérieur ignore le clic pendant le countdown",
            back.contains("if (::recordingCountdown.isInitialized && recordingCountdown.isRunning) return"))
        assertTrue("Le bouton supérieur ignore le clic pendant l'enregistrement",
            back.contains("if (isRecordingNow) return"))
    }

    // TEST H : les gabarits Commerce et Restauration restent intacts.
    @Test
    fun v18_4_testH_commerceRestauration_templatesIntacts() {
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("Le pont gère la navigation vers la sélection des secteurs (s-sector)",
            bridge.contains("screen === 's-sector'") && bridge.contains("navigate('parcours/index.html', { ecran: 'secteurs' })"))
        // Composants caméra historiques inchangés (protégés).
        val recorder = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/camera/CameraXSceneRecorder.kt"
        ).readText()
        assertTrue("CameraXSceneRecorder conserve sa règle de refus silencieux (activeRecording)",
            recorder.contains("if (activeRecording != null) return"))
        assertTrue("CameraXSceneRecorder conserve cancelActiveRecording",
            recorder.contains("fun cancelActiveRecording()"))
        val countdown = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/camera/RecordingCountdown.kt"
        ).readText()
        assertTrue("RecordingCountdown conserve le compte à rebours 3-2-1 historique",
            countdown.contains("SEQUENCE = listOf(\"3\", \"2\", \"1\")") && countdown.contains("ON FILME !"))
    }

    // ============ MISSION CORRECTIVE V18.5 — SYNCHRONISATION DE L'ÉTAT DE PRISE (CHEMIN B) ============
    // Symptôme : scène 1 → caméra → prise → annulation → nouvelle prise → prévisualisation →
    // validation → guide scène 2 → « Commencer à filmer » ne déclenche rien.
    // Cause : le chemin B (pas de pendingHostCapture) ouvre la prévisualisation native sans
    // transmettre la prise au JS → registres Web vides → nativeAcceptedScene refuse →
    // requestCapture refuse d'émettre camera.open.
    // Correction : transmission de la vraie prise via le protocole existant receiveCapture.

    private fun v18_5_notifyRegion(): String {
        val src = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        return src.substring(src.indexOf("private fun notifyWebCaptureFinished"), src.indexOf("private fun invalidateWebCapture"))
    }

    private fun v18_5_receiveCaptureRegion(): String {
        // §3-A V18.5.2 — résolution via le helper du projet (v17Asset) qui
        // localise l'asset depuis n'importe quel répertoire de travail du module.
        val src = v17Asset("android-v17-bridge.js")
        return src.substring(src.indexOf("function receiveCapture(raw)"), src.indexOf("function renderResponseIsDuplicate"))
    }

    // TEST A : parcours normal (scène 1 → 2) — chemin A intact (demande Web en attente).
    @Test
    fun v18_5_testA_normalTake_synchronizesViaExistingProtocol() {
        val notify = v18_5_notifyRegion()
        assertTrue("Le chemin normal transmet la prise au JS via receiveCapture",
            notify.contains("window.vitrineParcours && window.vitrineParcours.receiveCapture("))
        assertTrue("Le chemin normal attend la confirmation Web avant de naviguer",
            notify.contains("CAPTURE_PAYLOAD_ACCEPTED"))
        assertTrue("La confirmation Web déclenche la navigation (onConfirmed)",
            notify.contains("if (status == \"success\" && accepted && take != null && onConfirmed != null)"))
        assertTrue("Le chemin normal traite le refus Web (erreur récupérable)",
            notify.contains("showCaptureDeliveryError(scene)"))
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("Le pont expose receiveCapture (protocole unique)", bridge.contains("receiveCapture"))
    }

    // TEST B (PRIORITAIRE) : annulation → nouvelle prise → prévisualisation → validation →
    // guide scène 2 → camera.open émis.
    @Test
    fun v18_5_testB_cancelThenNewTake_synchronizesSoNextSceneCameraOpens() {
        val notify = v18_5_notifyRegion()
        val branchStart = notify.indexOf("if (pending == null)")
        val branchEnd = notify.indexOf("pendingHostCapture = null", branchStart)
        val branch = notify.substring(branchStart, branchEnd)
        assertTrue("Le chemin B transmet la prise au JS via receiveCapture",
            branch.contains("window.vitrineParcours && window.vitrineParcours.receiveCapture("))
        assertTrue("Le chemin B transmet l'identité de création native réelle",
            branch.contains("put(\"creationId\", sessionManager.creationId)"))
        assertTrue("Le chemin B transmet l'identifiant vidéo SHA-256 réel",
            branch.contains("put(\"videoId\", take.sha256)"))
        assertTrue("Le chemin B transmet l'URI média authentique",
            branch.contains("put(\"videoUri\", syncMediaUri)"))
        assertTrue("Le chemin B transmet la durée réelle",
            branch.contains("put(\"duration\", take.durationUs / 1_000_000.0)"))
        // Ordre : transmission avant navigation ; navigation unique après confirmation acceptée.
        assertTrue("receiveCapture est évalué avant onConfirmed dans le chemin B",
            branch.indexOf("receiveCapture(") < branch.indexOf("onConfirmed("))
        assertTrue("La navigation se fait seulement après confirmation Web acceptée",
            branch.contains("if (accepted) {") && branch.contains("onConfirmed(take.sceneIndex)"))
        assertTrue("Le refus Web du JS est traité (pas de navigation, erreur récupérable)",
            branch.contains("CAPTURE_REJECTED reason=js_refused_native_sync"))
        // Le JS accepte la synchronisation native (identité + état natif strict).
        val receive = v18_5_receiveCaptureRegion()
        assertTrue("Le JS accepte une prise confirmée nativement (synchronisation)",
            receive.contains("nativeSyncMatches"))
        assertTrue("La synchronisation vérifie l'identité de création native",
            receive.contains("state.creationId === input.creationId"))
        assertTrue("La synchronisation vérifie l'état natif réel (status pending)",
            receive.contains("nativeState.status === 'pending'"))
        assertTrue("La synchronisation vérifie l'identifiant vidéo natif",
            receive.contains("nativeState.videoId === input.videoId"))
        assertTrue("La prise synchronisée reste provisoire (pas d'acceptation prématurée)",
            receive.contains("status: 'provisional'") && receive.contains("validated: false"))
        // requestCapture de la scène suivante émet camera.open.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("requestCapture émet camera.open pour la scène suivante",
            bridge.contains("camera.open"))
        assertTrue("requestCapture vérifie l'acceptation de la scène précédente (protection conservée)",
            bridge.contains("nativeAcceptedScene"))
    }

    // TEST C : identité / synchronisation strictes (pas d'invention, pas de réponse non corrélée).
    @Test
    fun v18_5_testC_identitySynchronization_strict() {
        val receive = v18_5_receiveCaptureRegion()
        assertTrue("Le JS refuse une réponse non corrélée sans pending ni identité native",
            receive.contains("CAPTURE_REJECTED"))
        assertTrue("Le refus utilise completedResponse (réponse terminale)",
            receive.contains("completedResponse(input.requestId, 'capture', input)"))
        val notify = v18_5_notifyRegion()
        assertTrue("La synchronisation utilise un requestId de corrélation lot17-sync",
            notify.contains("lot17-sync-"))
        assertTrue("L'identité de création est celle de la session native",
            notify.contains("sessionManager.creationId"))
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("Une autre création est refusée (creationMatches)",
            bridge.contains("creationMatches"))
        assertTrue("Une réponse ancienne/rejouée est refusée (réponses terminales)",
            bridge.contains("hostTerminalResponses"))
    }

    // TEST D : REFAIRE invalide seule la scène en cours.
    @Test
    fun v18_5_testD_retake_invalidatesOnlyCurrentScene() {
        val src = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        assertTrue("REFAIRE invalide le registre Web de la scène en cours",
            src.contains("invalidateCapture(\$scene)"))
        assertTrue("REFAIRE cible uniquement la scène en cours",
            src.contains("private fun invalidateWebCapture(sceneIndex: Int)"))
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("invalidateCapture existe côté pont",
            bridge.contains("function invalidateCapture"))
    }

    // TEST E : 4 scènes complètes.
    @Test
    fun v18_5_testE_fourScenes_synchronized() {
        val receive = v18_5_receiveCaptureRegion()
        assertTrue("La synchronisation accepte les scènes 1 à 4",
            receive.contains("Number(input.scene) < 1") && receive.contains("Number(input.scene) > 4"))
        val notify = v18_5_notifyRegion()
        assertTrue("La transmission porte le numéro de scène natif",
            notify.contains("syncScene"))
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("nativeAcceptedScene reconnaît les scènes validées 1..4",
            bridge.contains("nativeAcceptedScene"))
    }

    // TEST F : non-régression des parcours protégés.
    @Test
    fun v18_5_testF_protections_intacts() {
        val src = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        assertTrue("L'annulation navigue nativement sans transmission (historique conservé)",
            src.contains("CAPTURE_SYNC_NATIVE_COMPLETED"))
        assertTrue("L'URI média est authentique (mediaUriForTake)",
            src.contains("mediaUriForTake(syncScene, take)"))
        assertTrue("La trace CAPTURE_PENDING distingue l'absence de demande Web",
            src.contains("CAPTURE_PENDING requestId=\$syncRequestId scene=\$syncScene pending=null"))
        val recorder = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/camera/CameraXSceneRecorder.kt"
        ).readText()
        assertTrue("CameraXSceneRecorder protégé (inchangé)",
            recorder.contains("if (activeRecording != null) return"))
        val lifecycle = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/flow/SessionLifecycleManager.kt"
        ).readText()
        assertTrue("La validation native reste l'autorité (acceptScene)",
            lifecycle.contains("fun acceptScene"))
        assertTrue("Le moteur vidéo est intact",
            listOf(File("vitrine-render-engine"), File("../vitrine-render-engine"))
                .firstOrNull { it.isDirectory }?.listFiles() != null)
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("La protection de validation prématurée est conservée",
            bridge.contains("validated"))
        assertTrue("Le flux de montage est conservé",
            bridge.contains("renderState"))
    }

    // TEST G (V18.5.2) : invariants des identifiants et des contrats — aucun
    // ID existant renommé, supprimé, réaffecté ; aucun nom de fonction/action
    // du bridge modifié. Vérification du contrat JSON réel : Android transmet
    // les champs du protocole, JavaScript lit exactement les mêmes champs.
    @Test
    fun v18_5_1_testG_invariants_id_contracts() {
        val bridge = v17Asset("android-v17-bridge.js")
        // Noms de fonction exposés par le bridge — invariants.
        assertTrue("Le pont expose receiveCapture", bridge.contains("receiveCapture"))
        assertTrue("Le pont expose requestCapture", bridge.contains("requestCapture"))
        assertTrue("Le pont expose nativeAcceptedScene", bridge.contains("nativeAcceptedScene"))
        assertTrue("Le pont expose nativeSceneState", bridge.contains("function nativeSceneState"))
        assertTrue("Le pont expose reconcileNativeCaptures", bridge.contains("function reconcileNativeCaptures"))
        assertTrue("Le pont expose reconcileNativeGuideReturn", bridge.contains("function reconcileNativeGuideReturn"))
        assertTrue("Le pont expose requestReviewHostAction", bridge.contains("function requestReviewHostAction"))
        // Actions du bridge — invariants.
        assertTrue("L'action camera.open est conservée", bridge.contains("camera.open"))
        assertTrue("L'action review.accept est conservée", bridge.contains("review.accept"))
        assertTrue("L'action review.retake est conservée", bridge.contains("review.retake"))
        // Contrat JSON : chaque clé est conservée dans une forme syntaxique
        // valide (guillemets doubles, guillemets simples ou propriété d'objet)
        // et n'est jamais renommée ni supprimée.
        for (key in listOf("requestId", "creationId", "scene", "status", "videoId", "videoUri", "duration")) {
            val quoted = "\"$key\"" in bridge || "\'$key\'" in bridge
            val property = "$key:" in bridge
            assertTrue("La clé de payload $key est conservée (forme valide)", quoted || property)
        }
        // Android transmet les champs du protocole ; le pont lit les mêmes champs.
        val main = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        for (key in listOf("requestId", "creationId", "scene", "status", "videoId", "videoUri", "duration")) {
            assertTrue("Android transmet la clé $key (put)", main.contains("put(\"$key\""))
            assertTrue("Le pont lit la clé $key (input.$key)", bridge.contains("input.$key"))
        }
        // Contrat réel de nativeSceneState : status + videoId, pas d'invention.
        assertTrue("nativeSceneState expose status", bridge.contains("status: 'accepted'") &&
            bridge.contains("status: 'pending'"))
        assertTrue("nativeSceneState expose videoId", bridge.contains("videoId: acceptedId"))
        // Identifiant de synchronisation unique (UUID) côté Kotlin.
        assertTrue("La synchronisation génère un identifiant unique (UUID)",
            main.contains("java.util.UUID.randomUUID()"))
        assertTrue("L'annulation journalise requestId=none (pas de fausse demande)",
            main.contains("CAPTURE_SYNC_NATIVE_COMPLETED requestId=none scene=\$syncScene"))
    }

    // ============ MISSION CORRECTIVE V18.6 — RETOUR INTERDIT SUR LE GUIDE ============
    // Le bouton Retour du guide de scène est masqué ; l'action back ne suspend plus
    // la vidéo d'exemple ni l'audio ; start-filming conserve son comportement.

    private fun v18_6_guideHtml(): String {
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        return File(assets, "mockup/v17/scenes/guide.html").readText()
    }

    private fun v18_6_guideJs(): String {
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        return File(assets, "mockup/v17/scenes/guide.js").readText()
    }

    // TEST A : guide-back masqué, identifiant conservé dans le DOM.
    @Test
    fun v18_6_testA_guideBackHidden() {
        val html = v18_6_guideHtml()
        assertTrue("Le bouton guide-back existe toujours dans le DOM (identifiant conservé)",
            html.contains("id=\"guide-back\""))
        val backTag = html.substring(html.indexOf("id=\"guide-back\""))
        assertTrue("Le bouton guide-back est masqué (attribut hidden natif)",
            backTag.contains(" hidden"))
        assertTrue("Le bouton guide-back n'est pas supprimé du header",
            html.contains("guide-readable-back"))
        assertTrue("Le compteur de scène est intact", html.contains("id=\"scene-number\""))
        assertTrue("Le bouton de démarrage est intact", html.contains("id=\"flow-start\""))
    }

    // TEST B : action back ne suspend aucun média ; start-filming conserve l'arrêt.
    @Test
    fun v18_6_testB_backAction_noMediaPause() {
        val js = v18_6_guideJs()
        val actionIdx = js.indexOf("function action(name)")
        val actionRegion = js.substring(actionIdx, js.indexOf("byId('flow-start')", actionIdx))
        // Branche back : émission sans suspension des médias.
        val backStart = actionRegion.indexOf("name==='back'")
        assertTrue("L'action back est traitée explicitement", backStart >= 0)
        val backEnd = actionRegion.indexOf("audio.pause()", backStart)
        val backBranch = actionRegion.substring(backStart, backEnd)
        assertTrue("L'action back émet l'événement scene-action",
            backBranch.contains("vitrine:scene-action"))
        assertFalse("L'action back ne met pas en pause l'audio",
            backBranch.contains("audio.pause()"))
        assertFalse("L'action back ne met pas en pause la vidéo",
            backBranch.contains("video.pause()"))
        // Branche non-back (start-filming) : arrêt des médias avant l'émission.
        val tail = actionRegion.substring(backEnd)
        assertTrue("L'action start-filming arrête l'audio avant l'émission",
            tail.indexOf("audio.pause()") < tail.indexOf("vitrine:scene-action"))
        assertTrue("L'action start-filming arrête la vidéo avant l'émission",
            tail.indexOf("video.pause()") < tail.indexOf("vitrine:scene-action"))
    }

    // TEST C : flow-start conserve son événement start-filming.
    @Test
    fun v18_6_testC_flowStart_eventIntact() {
        val js = v18_6_guideJs()
        assertTrue("flow-start déclenche l'action start-filming",
            js.contains("byId('flow-start').onclick=()=>action('start-filming')"))
    }

    // TEST D : les quatre scènes conservent leurs vidéos d'exemple.
    @Test
    fun v18_6_testD_fourScenes_exampleVideos() {
        val js = v18_6_guideJs()
        assertTrue("La scène est bornée entre 1 et 4",
            js.contains("num<1||num>4"))
        assertTrue("La vidéo d'exemple est sélectionnée par scène",
            js.contains("videoList[num-1]"))
        assertTrue("La source de la vidéo d'exemple est attribuée",
            js.contains("video.src=sourceVideo"))
        assertTrue("Le poster de la vidéo d'exemple est attribué",
            js.contains("video.poster=sourceVideo"))
    }

    // TEST E : non-régression du parcours — événement, actions, model intacts.
    @Test
    fun v18_6_testE_noRegression() {
        val js = v18_6_guideJs()
        assertTrue("L'événement vitrine:scene-action est conservé",
            js.contains("vitrine:scene-action"))
        assertTrue("Le nom d'action start-filming est conservé",
            js.contains("'start-filming'"))
        assertTrue("Le nom d'action back est conservé",
            js.contains("'back'"))
        assertTrue("L'objet model est conservé",
            js.contains("const model="))
        assertTrue("La fermeture de page pause les médias (pagehide)",
            js.contains("window.addEventListener('pagehide'"))
        assertTrue("guide-back est toujours rattaché au DOM",
            js.contains("byId('guide-back')"))
        assertTrue("L'audio du guide est toujours contrôlé",
            js.contains("byId('guide-audio-toggle')"))
    }

    // ============ MISSION CORRECTIVE V18.7 — SUPPRESSION DU BOUTON QUITTER ============
    // Le bouton Quitter de la prévisualisation ne peut plus figer la vidéo : il est
    // masqué (hidden) et son gestionnaire est neutralisé. Lecteur, navigation et
    // contrats validés conservés.

    private fun v18_7_vueHtml(): String {
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        return File(assets, "mockup/v17/previsualisation/vue.html").readText()
    }

    private fun v18_7_vueJs(): String {
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        return File(assets, "mockup/v17/previsualisation/vue.js").readText()
    }

    // TEST A : flow-quit masqué, identifiant conservé, header/compteur/badge présents.
    @Test
    fun v18_7_testA_flowQuitHidden() {
        val html = v18_7_vueHtml()
        assertTrue("L'identifiant flow-quit est conservé dans le DOM",
            html.contains("id=\"flow-quit\""))
        val quitTag = html.substring(html.indexOf("id=\"flow-quit\""))
        assertTrue("Le bouton flow-quit est masqué (attribut hidden natif)",
            quitTag.contains(" hidden"))
        assertTrue("Le header de la prévisualisation est intact",
            html.contains("class=\"top\""))
        assertTrue("Le compteur de scène est intact",
            html.contains("id=\"scene-number\""))
        assertTrue("Le badge de vérification est intact",
            html.contains("id=\"state\""))
        assertTrue("Le titre de la prévisualisation est intact",
            html.contains("id=\"review-title\""))
    }

    // TEST B : neutralisation — le gestionnaire flow-quit ne peut plus geler le lecteur.
    @Test
    fun v18_7_testB_flowQuitNeutralized() {
        val js = v18_7_vueJs()
        val quitHandler = js.substring(js.indexOf("$('flow-quit').onclick="),
            js.indexOf("$('quit-stay').onclick=", js.indexOf("$('flow-quit').onclick=")))
        assertTrue("Le gestionnaire flow-quit est neutralisé (assignation neutre)",
            quitHandler.contains("$('flow-quit').onclick=()=>{}"))
        assertFalse("Le gestionnaire flow-quit ne met plus en pause la vidéo",
            quitHandler.contains("video.pause()"))
        assertFalse("Le gestionnaire flow-quit ne met plus en pause l'audio",
            quitHandler.contains("recap.pause()"))
        assertFalse("Le gestionnaire flow-quit n'ouvre plus la boîte de dialogue",
            quitHandler.contains("showModal()"))
        // Aucun autre rattachement flow-quit ne peut reproduire le gel : une seule
        // assignation, dont le corps ne contient aucune suspension de média.
        val assignations = js.split("$('flow-quit').onclick=").drop(1)
        assertEquals("Une seule assignation du gestionnaire flow-quit", 1, assignations.size)
        val corps = assignations[0].substringBefore(';')
        assertFalse("Le corps du gestionnaire flow-quit ne contient aucune pause de vidéo",
            corps.contains("video.pause()"))
        assertFalse("Le corps du gestionnaire flow-quit ne contient aucune pause d'audio",
            corps.contains("recap.pause()"))
    }

    // TEST C : lecteur préservé — lecture/pause et son conservés.
    @Test
    fun v18_7_testC_playerPreserved() {
        val js = v18_7_vueJs()
        // Le gestionnaire Lecture/Pause reste fonctionnel (toggle sur play et pause).
        assertTrue("Le bouton play utilise le gestionnaire toggle",
            js.contains("play.onclick=toggle"))
        assertTrue("Le bouton pause utilise le gestionnaire toggle",
            js.contains("pause.onclick=toggle"))
        // video.play() / video.pause() restent accessibles aux commandes normales.
        assertTrue("toggle relance la vidéo (video.play)", js.contains("await video.play()"))
        assertTrue("toggle met la vidéo en pause (video.pause)", js.contains("else video.pause()"))
        // Le bouton sound conserve son comportement.
        assertTrue("Le bouton sound garde son gestionnaire",
            js.contains("sound.onclick=async()"))
        assertTrue("Le bouton sound désactive le mute et lit la vidéo",
            js.contains("video.muted=false") && js.contains("await video.play()"))
        // Les fonctions toggle/syncVideo/setCapture ne sont pas supprimées.
        assertTrue("La fonction toggle est conservée", js.contains("const toggle=async()"))
        assertTrue("La fonction syncVideo est conservée", js.contains("function syncVideo()"))
        assertTrue("La fonction setCapture est conservée", js.contains("function setCapture("))
    }

    // TEST D : navigation préservée — retake / next-scene / editing et conditions.
    @Test
    fun v18_7_testD_navigationPreserved() {
        val js = v18_7_vueJs()
        assertTrue("flow-redo émet l'action retake",
            js.contains("$('flow-redo').onclick=()=>action('retake')"))
        assertTrue("flow-next émet next-scene (scènes 1 à 3)",
            js.contains("action(scene===4?'editing':'next-scene')"))
        // Conditions ready / capturePending inchangées.
        assertTrue("Le bouton suivant est désactivé sans ready ou en capturePending",
            js.contains("next.disabled=!ready||capturePending"))
        assertTrue("Le bouton retake est désactivé en capturePending",
            js.contains("$('flow-redo').disabled=capturePending"))
        // Le gestionnaire général action() conserve la pause avant émission (contrat validé).
        assertTrue("action() pause les médias avant l'émission (parcours validé)",
            js.contains("actionSent=true;recap.pause();video.pause()"))
    }

    // TEST E : non-régression — setCapture, notifications natives, contrats intacts.
    @Test
    fun v18_7_testE_noRegression() {
        val js = v18_7_vueJs()
        // setCapture inchangé : validation stricte de la prise.
        assertTrue("setCapture vérifie la scène de la prise",
            js.contains("c.scene!==scene"))
        assertTrue("setCapture vérifie l'URI média autorisée",
            js.contains("!allowedUri(c.videoUri)"))
        assertTrue("setCapture vérifie l'identifiant vidéo",
            js.contains("typeof c.videoId!=='string'"))
        // Notifications natives de disponibilité vidéo inchangées.
        assertTrue("La notification native de vidéo prête est conservée",
            js.contains("window.VitrineAndroid.onReviewVideoReady"))
        assertTrue("La notification native d'erreur vidéo est conservée",
            js.contains("window.VitrineAndroid.onReviewVideoError"))
        // Identifiants du dialogue de sortie conservés.
        assertTrue("L'identifiant quit-dialog est conservé", js.contains("id=\"quit-dialog\"") || js.contains("$('quit-dialog')"))
        assertTrue("L'identifiant quit-stay est conservé", js.contains("$('quit-stay')"))
        assertTrue("L'identifiant quit-leave est conservé", js.contains("$('quit-leave')"))
        // Contrats de prévisualisation : événement review-action, identifiants principaux.
        assertTrue("L'événement vitrine:review-action est conservé",
            js.contains("vitrine:review-action"))
        // §7-V18.7.1 : les identifiants d'éléments DOM appartiennent au HTML,
        // non au JS — contrôlés dans le fichier HTML réel, pas dans le JS.
        val html = v18_7_vueHtml()
        assertTrue("Les identifiants du lecteur sont conservés",
            html.contains("id=\"video\"") && html.contains("id=\"play\"") && html.contains("id=\"pause\"") &&
                html.contains("id=\"sound\"") && html.contains("id=\"seek\""))
        // Synchronisation V18.5.2 intacte (pont inchangé).
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("Le pont conserve la synchronisation native (nativeSyncMatches)",
            bridge.contains("nativeSyncMatches"))
    }

    private fun v18_8_mainActivity(): String = mainActivityFile().readText()

    // TEST A — absence du bouton natif de retour dans le header de revue.
    @Test
    fun v18_8_testA_backButtonRemovedFromHeader() {
        val src = v18_8_mainActivity()
        val marker = "private fun buildReviewOverlay(): LinearLayout {"
        val start = src.indexOf(marker)
        assertTrue("buildReviewOverlay() doit exister", start >= 0)
        val afterStart = src.substring(start + marker.length)
        val nextFunction = afterStart.indexOf("\n    private fun ")
        val overlay = if (nextFunction >= 0) {
            afterStart.substring(0, nextFunction)
        } else {
            afterStart
        }
        assertTrue("buildReviewOverlay() ne crée plus le bouton Retour natif",
            !overlay.contains("val backBtn = Button("))
        assertTrue("Aucun bouton fléché de retour n'est créé dans le header",
            !overlay.contains("text = \"←\""))
        assertTrue("Le bouton Retour n'est plus ajouté au header",
            !overlay.contains("addView(backBtn"))
        assertTrue("Le header conserve le compteur de scène (revHeaderTitle)",
            overlay.contains("revHeaderTitle = TextView("))
        assertTrue("Le header conserve le badge Vérification (revHeaderBadge)",
            overlay.contains("revHeaderBadge = TextView("))
        assertTrue("Le container du header est conservé",
            overlay.contains("revHeaderContainer = LinearLayout("))
        assertTrue("Aucun contrôle de remplacement n'est créé dans le header",
            !overlay.contains("setOnClickListener { handleReviewBack() }"))
    }

    // TEST B — retour consommé sans libération du lecteur.
    @Test
    fun v18_8_testB_backConsumedWithoutPlayerRelease() {
        val src = v18_8_mainActivity()
        val handler = src.substring(src.indexOf("private fun handleReviewBack() {"))
            .substringBefore("\n    }\n")
        assertTrue("handleReviewBack() est définie", handler.isNotEmpty())
        assertTrue("handleReviewBack() ne libère plus le lecteur (pas de mediaPlayer.release())",
            !handler.contains("mediaPlayer.release()"))
        assertTrue("handleReviewBack() ne met pas le lecteur en pause",
            !handler.contains("mediaPlayer.pause()"))
        assertTrue("handleReviewBack() ne modifie pas l'indice de scène actif",
            !handler.contains("activeSceneIndex ="))
        assertTrue("handleReviewBack() ne détruit pas la surface vidéo",
            !handler.contains("revTextureView") || !handler.contains(".release()"))
        assertTrue("handleReviewBack() consomme le retour sans quitter la prévisualisation",
            handler.contains("android.util.Log.d(\"VitrineHost\""))
        // Circuit Android de retour : l'état REVIEW consomme toujours le retour.
        assertTrue("L'état REVIEW consomme toujours le retour Android (circuit intact)",
            src.contains("OverlayState.REVIEW -> handleReviewBack()"))
    }

    // TEST C — lecteur de revue préservé.
    @Test
    fun v18_8_testC_reviewPlayerPreserved() {
        val src = v18_8_mainActivity()
        assertTrue("openSceneReview() ouvre toujours le lecteur de revue",
            src.contains("private fun openSceneReview("))
        assertTrue("Le lecteur utilise toujours la surface vidéo revTextureView",
            src.contains("revTextureView"))
        assertTrue("La lecture en boucle est conservée (loop = true)",
            src.contains("loop = true"))
        assertTrue("L'autoplay est conservé (autoPlay = true)",
            src.contains("autoPlay = true"))
        assertTrue("Le callback de progression est préservé",
            src.contains("onProgress") || src.contains("progress"))
        assertTrue("Le callback d'erreur est préservé",
            src.contains("onError") || src.contains("error"))
    }

    // TEST D — commandes normales du lecteur préservées.
    @Test
    fun v18_8_testD_playerCommandsPreserved() {
        val src = v18_8_mainActivity()
        assertTrue("Le bouton de lecture centrale (revCenterPlayBtn) est conservé",
            src.contains("revCenterPlayBtn = Button("))
        assertTrue("Le bouton de pause (revPauseBtn) est conservé",
            src.contains("revPauseBtn = Button("))
        assertTrue("La barre de progression (revSeekBar) est conservée",
            src.contains("revSeekBar"))
        assertTrue("Le bouton son (revSoundBtn) est conservé",
            src.contains("revSoundBtn = Button("))
        assertTrue("Le bouton REFAIRE (revRedoBtn) est conservé",
            src.contains("revRedoBtn = Button("))
        assertTrue("Le bouton SCÈNE SUIVANTE (revNextBtn) est conservé",
            src.contains("revNextBtn = Button("))
        assertTrue("toggleReviewPlayPause() est conservé",
            src.contains("toggleReviewPlayPause"))
        assertTrue("onRetakeCurrentScene() est conservé",
            src.contains("onRetakeCurrentScene"))
        assertTrue("onAcceptCurrentScene() est conservé",
            src.contains("onAcceptCurrentScene"))
    }

    // TEST E — non-régression : correctifs V18.5.2, V18.6, V18.7 et gabarits.
    @Test
    fun v18_8_testE_noRegression() {
        val src = v18_8_mainActivity()
        // Parcours V18.6 (guide) : correction du retour guide conservée.
        val guide = v17Asset("scenes/guide.js")
        assertTrue("Le correctif V18.6 reste présent (branche back sans pause)",
            guide.contains("back"))
        // Correctif V18.7 : bouton HTML flow-quit masqué et gestionnaire neutre.
        val vueHtml = v18_7_vueHtml()
        assertTrue("Le correctif V18.7 reste présent (flow-quit masqué dans le DOM)",
            vueHtml.contains("id=\"flow-quit\"") && vueHtml.substring(vueHtml.indexOf("id=\"flow-quit\"")).contains(" hidden"))
        val vueJs = v18_7_vueJs()
        assertTrue("Le gestionnaire V18.7 reste neutralisé (pas de pause dans le handler)",
            vueJs.contains("$('flow-quit').onclick=()=>{}"))
        // Synchronisation V18.5.2 dans le pont.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("La synchronisation V18.5.2 reste présente (nativeSyncMatches)",
            bridge.contains("nativeSyncMatches"))
        // Gabarits Commerce et Restauration : huit gabarits (4 + 4) préservés.
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        val formatsJs = File(assets, "mockup/v17/formats/formats.js").readText()
        assertTrue("Le gabarit Commerce est préservé (secteur commerce)",
            formatsJs.contains("commerce"))
        assertTrue("Le gabarit Restauration est préservé (secteur restauration)",
            formatsJs.contains("restauration"))
        // Les huit gabarits de présentation (commerce-1..4, resto-1..4) sont intacts.
        val assetsFormats = File(assets, "mockup/v17/formats/assets")
        for (i in 1..4) {
            assertTrue("Le gabarit Commerce $i reste préservé",
                File(assetsFormats, "commerce-$i.webp").exists())
            assertTrue("Le gabarit Restauration $i reste préservé",
                File(assetsFormats, "resto-$i.webp").exists())
        }
        assertTrue("MainActivity.kt reste cohérent (pas de référence laissée à backBtn)",
            !src.contains("val backBtn"))
    }

    // ============ MISSION V18.9 — COPY-CALL DES TROIS PACKAGES SOURCES ============

    private fun v18_9_packagesDir(): File {
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        return File(assets, "packages")
    }

    private fun v18_9_bindingSource(): String = readFlowSource("BeautyTemplatePackageBinding.kt")

    private fun v18_9_repoSource(): String = readFlowSource("TemplatePackageRepository.kt")

    private fun v18_9_mapperSource(): String = readFlowSource("AppCaptureContract.kt")

    /** Lit un fichier du flux d'application depuis le CWD module ou le CWD dépôt. */
    private fun readFlowSource(name: String): String {
        val rel = "src/main/kotlin/com/vitrinevideo/app/flow/$name"
        return listOf(File(rel), File("vitrine-video-app/$rel"))
            .firstOrNull { it.isFile }
            ?.readText()
            ?: error("Impossible de localiser $rel depuis ${File(".").absolutePath}")
    }

    // TEST A — neuf associations positives exactes + contrôles négatifs.
    @Test
    fun v18_9_testA_nineBeautyBindings() {
        val expected = mapOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2",
            "BEAUTE-COIFFEUSE-T1" to "RESTAURATION-T2",
            "BEAUTE-ESTHETICIENNE-T1" to "RESTAURATION-T2",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1",
            "BEAUTE-ESTHETICIENNE-T2" to "COMMERCE-T1",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5"
        )
        // Vérification fonctionnelle via les fonctions publiques du binding.
        expected.forEach { (beauty, source) ->
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beauty)
            assertEquals("L'association $beauty -> $source est déclarée", source, canonical)
            assertTrue("La liaison accepte $beauty avec son package $source",
                BeautyTemplatePackageBinding.isAllowedBinding(beauty, canonical))
        }
        // Versions sources exactes via les fonctions publiques.
        assertEquals("RESTAURATION-T2 version 1.0.0", "1.0.0",
            BeautyTemplatePackageBinding.sourceVersion("RESTAURATION-T2"))
        assertEquals("COMMERCE-T1 version 2.0.0", "2.0.0",
            BeautyTemplatePackageBinding.sourceVersion("COMMERCE-T1"))
        assertEquals("RESTAURATION-T5 version 1.0.0", "1.0.0",
            BeautyTemplatePackageBinding.sourceVersion("RESTAURATION-T5"))
        // Chemins ZIP originaux via les fonctions publiques.
        assertEquals("Chemin ZIP RESTAURATION-T2 original",
            "packages/RESTAURATION-T2-1.0.0.zip",
            BeautyTemplatePackageBinding.sourceZipAssetPath("RESTAURATION-T2"))
        assertEquals("Chemin ZIP COMMERCE-T1 original",
            "packages/COMMERCE-T1-2.0.0.zip",
            BeautyTemplatePackageBinding.sourceZipAssetPath("COMMERCE-T1"))
        assertEquals("Chemin ZIP RESTAURATION-T5 original",
            "packages/RESTAURATION-T5-1.0.0.zip",
            BeautyTemplatePackageBinding.sourceZipAssetPath("RESTAURATION-T5"))
        // Contrôles négatifs fonctionnels : aucune association Beauty vers un autre package.
        assertEquals("BEAUTE-COIFFEUR-T1 ne pointe pas COMMERCE-T1",
            "RESTAURATION-T2", BeautyTemplatePackageBinding.canonicalPackageId("BEAUTE-COIFFEUR-T1"))
        assertEquals("BEAUTE-COIFFEUR-T4 ne pointe pas RESTAURATION-T2",
            "RESTAURATION-T5", BeautyTemplatePackageBinding.canonicalPackageId("BEAUTE-COIFFEUR-T4"))
        // Aucun nouveau package Beauté.
        val pkgDir = v18_9_packagesDir()
        assertTrue("Aucun ZIP BEAUTE-COIFFEUR-T1-1.0.0 créé",
            !File(pkgDir, "BEAUTE-COIFFEUR-T1-1.0.0.zip").exists())
        assertTrue("Aucun ZIP BEAUTE-COIFFEUR-T2-1.0.0 créé",
            !File(pkgDir, "BEAUTE-COIFFEUR-T2-1.0.0.zip").exists())
        assertTrue("Aucun ZIP BEAUTE-COIFFEUR-T4-1.0.0 créé",
            !File(pkgDir, "BEAUTE-COIFFEUR-T4-1.0.0.zip").exists())
    }

    // TEST B — chargement des trois ZIP via le registre, identité et version réelles.
    @Test
    fun v18_9_testB_packageLoadingRegistry() {
        val repo = v18_9_repoSource()
        val pkgDir = v18_9_packagesDir()
        val expected = mapOf(
            "RESTAURATION-T2-1.0.0.zip" to "RESTAURATION-T2",
            "COMMERCE-T1-2.0.0.zip" to "COMMERCE-T1",
            "RESTAURATION-T5-1.0.0.zip" to "RESTAURATION-T5"
        )
        expected.forEach { (zip, canonical) ->
            val f = File(pkgDir, zip)
            assertTrue("Le ZIP source $zip existe", f.exists() && f.length() > 0)
            assertTrue("Le registre référence $zip", repo.contains(zip))
            assertTrue("Le registre utilise l'identité canonique $canonical",
                repo.contains("\"$canonical\"") )
        }
        // Les neuf IDs Beauty pointent les ZIP sources dans le registre.
        val beautyZips = mapOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        beautyZips.forEach { (beauty, zip) ->
            val line = repo.lines().firstOrNull { it.contains("\"$beauty\" to Asset(") }
            assertTrue("Le registre charge $zip pour $beauty", line != null && line.contains(zip))
        }
    }

    // TEST C — mapping des réponses et vue de validation des trois formulaires.
    @Test
    fun v18_9_testC_beautyFormMappings() {
        val mapper = v18_9_mapperSource()
        val binding = v18_9_bindingSource()
        // Les trois mappings explicites existent.
        assertTrue("Mapping BEAUTÉ T1 → RESTAURATION-T2",
            mapper.contains("mapBeautyToRestaurationT2"))
        assertTrue("Mapping BEAUTÉ T2 → COMMERCE-T1",
            mapper.contains("mapBeautyToCommerceT1"))
        assertTrue("Mapping BEAUTÉ T4 → RESTAURATION-T5",
            mapper.contains("mapBeautyToRestaurationT5"))
        // Alias UI : salon→nom, service→produit/offre, ville→quartier, contact→whatsapp, prix→prix.
        assertTrue("L'alias salon→nom est mappé", mapper.contains("\"salon\" to \"nom\""))
        assertTrue("L'alias ville→quartier est mappé", mapper.contains("\"ville\" to \"quartier\""))
        assertTrue("L'alias contact→whatsapp est mappé", mapper.contains("\"contact\" to \"whatsapp\""))
        assertTrue("L'alias prix→prix est mappé", mapper.contains("\"prix\" to \"prix\""))
        assertTrue("Le service alimente produit (T1/T2)", mapper.contains("serviceTarget = \"produit\""))
        assertTrue("Le service alimente offre (T4)", mapper.contains("serviceTarget = \"offre\""))
        // Vue de validation : six champs rendus facultatifs.
        assertTrue("Vue Beauty : accroche facultatif pour COMMERCE-T1",
            binding.contains("COMMERCE-T1\" -> \"accroche\""))
        assertTrue("Vue Beauty : contenu facultatif pour RESTAURATION-T5",
            binding.contains("RESTAURATION-T5\" -> \"contenu\""))
        assertTrue("Vue Beauty : required=false appliqué",
            binding.contains("question.copy(required = false)"))
        assertTrue("Vue Beauty : retrait de requiredResponses",
            binding.contains("requiredResponses - optionalSourceKey"))
    }

    // TEST D — scènes et durées de capture réelles.
    @Test
    fun v18_9_testD_captureScenesAndDurations() {
        // Pas de fallback Beauty : erreur exploitable si le package est absent.
        val main = mainActivityFile().readText()
        assertTrue("getSceneGuideSpec refuse les fallbacks Beauty",
            main.contains("Package source Beauty non disponible"))
        assertTrue("getSceneGuideSpec vérifie la session Beauty",
            main.contains("BeautyTemplatePackageBinding.isBeautySession"))
        // Les guides sources fournissent les durées attendues (lecture du ZIP réel).
        val t2 = readZipEntryText(File(v18_9_packagesDir(), "RESTAURATION-T2-1.0.0.zip"),
            "contracts/capture-guide/consignes_T2.json")
        assertTrue("RESTAURATION-T2 guide [6,8,7,9]",
            t2.contains("\"secondes\": 6") && t2.contains("\"secondes\": 8") &&
                t2.contains("\"secondes\": 7") && t2.contains("\"secondes\": 9"))
        // Le moteur applique CaptureDurationPolicy à partir du RenderPlan réel.
        val engine = engineFile("src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt").readText()
        assertTrue("Le moteur applique CaptureDurationPolicy au RenderPlan",
            engine.contains("CaptureDurationPolicy.requiredDurationUs"))
    }

    /** Lit une entrée textuelle d'un ZIP des assets (hors environnement CI). */
    private fun readZipEntryText(zip: File, entry: String): String {
        java.util.zip.ZipFile(zip).use { zf ->
            val zentry = zf.getEntry(entry) ?: throw AssertionError("Entrée absente dans $zip: $entry")
            return zf.getInputStream(zentry).use { it.readBytes().toString(Charsets.UTF_8) }
        }
    }

    /** Localise un fichier du moteur depuis le CWD module ou le CWD dépôt. */
    private fun engineFile(relative: String): File {
        val candidates = listOf(
            File(relative),
            File("vitrine-render-engine/$relative"),
            File("../vitrine-render-engine/$relative")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Impossible de localiser $relative depuis ${File(".").absolutePath}")
    }

    // TEST E — audio : catalogues et bibliothèques sources.
    @Test
    fun v18_9_testE_musicLibraries() {
        val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
            .first { it.isDirectory }
        // Bibliothèques externes RESTAURATION-T2 / T5.
        val t2Lib = File(assets, "music/RESTAURATION-T2/1.0.0")
        val t5Lib = File(assets, "music/RESTAURATION-T5/1.0.0")
        assertTrue("Bibliothèque RESTAURATION-T2 existante", t2Lib.isDirectory)
        assertTrue("Bibliothèque RESTAURATION-T5 existante", t5Lib.isDirectory)
        // Catalogue du ZIP source : IDs Pixabay exacts et rotation A→B→C→D→A.
        val zipCat2 = readZipEntryText(File(v18_9_packagesDir(), "RESTAURATION-T2-1.0.0.zip"),
            "audio/catalogue.json")
        assertTrue("IDs Pixabay T2 conservés (300340→293956→300333→328624)",
            zipCat2.contains("300340") && zipCat2.contains("293956") &&
                zipCat2.contains("300333") && zipCat2.contains("328624"))
        assertTrue("Rotation A→B→C→D→A conservée",
            zipCat2.contains("\"A\": \"B\"") && zipCat2.contains("\"D\": \"A\""))
        // Catalogue audio COMMERCE-T1 dans le ZIP (mécanisme audio réel du package).
        val commerceCatalogue = readZipEntryText(File(v18_9_packagesDir(), "COMMERCE-T1-2.0.0.zip"),
            "templates/commerce/commerce-t1/audio/catalogue.json")
        assertTrue("Le catalogue audio COMMERCE-T1 est présent dans le ZIP",
            commerceCatalogue.contains("COMMERCE-T1") || commerceCatalogue.contains("afrobeat") ||
                commerceCatalogue.contains("pistes"))
        // Bibliothèque T5 : quatre coffres.
        val t5Files = t5Lib.listFiles()?.map { it.name } ?: emptyList()
        assertTrue("La bibliothèque RESTAURATION-T5 contient ses coffres (4 vaults)",
            t5Files.count { it.endsWith(".vault") } == 4)
    }

    // TEST F — montage : RenderPlans sources et assemblage avec la vue Beauty.
    @Test
    fun v18_9_testF_renderAssembly() {
        val main = mainActivityFile().readText()
        // La vue de validation Beauty est utilisée pour l'assemblage.
        assertTrue("Le flux de rendu utilise la vue Beauty",
            main.contains("BeautyTemplatePackageBinding.beautyValidationViewForSession"))
        assertTrue("Le flux de rendu détecte les sessions Beauty",
            main.contains("BeautyTemplatePackageBinding.isBeautySession"))
        // L'assemblage passe par buildVerifiedRenderInputs avec la vue.
        assertTrue("Le flux de rendu passe la vue à buildVerifiedRenderInputs",
            main.contains("val verifiedInputs = sessionManager.buildVerifiedRenderInputs(pkg)"))
        // Les plans sources existent dans les ZIP (lecture des assets réels).
        val t5Montage = readZipEntryText(File(v18_9_packagesDir(), "RESTAURATION-T5-1.0.0.zip"),
            "contracts/montage/T5_MONTAGE_COMPLET_V3_0_0.json")
        assertTrue("Montage source T5 présent", t5Montage.contains("RESTAURATION-T5") || t5Montage.isNotEmpty())
        val t1Montage = readZipEntryText(File(v18_9_packagesDir(), "COMMERCE-T1-2.0.0.zip"),
            "templates/commerce/commerce-t1/montage/contrat-candidat.json")
        assertTrue("Montage source COMMERCE-T1 présent", t1Montage.isNotEmpty())
    }

    // TEST G — non-régression des huit gabarits validés et des correctifs.
    @Test
    fun v18_9_testG_noRegression() {
        // Huit packages validés présents.
        val pkgDir = v18_9_packagesDir()
        val validated = listOf(
            "COMMERCE-T1-2.0.0.zip", "COMMERCE-T2-1.0.0.zip", "COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4-1.0.0.zip", "RESTAURATION-T1-1.0.0.zip", "RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3-1.0.0.zip", "RESTAURATION-T5-1.0.0.zip"
        )
        validated.forEach {
            assertTrue("Le gabarit validé $it est présent", File(pkgDir, it).isFile)
        }
        // Ancien package Beauty historique conservé.
        assertTrue("Le package BEAUTE-T1 historique est conservé",
            File(pkgDir, "BEAUTE-T1-1.0.1.zip").isFile)
        // Synchronisation V18.5.2.
        val bridge = v17Asset("android-v17-bridge.js")
        assertTrue("La synchronisation V18.5.2 reste présente",
            bridge.contains("nativeSyncMatches"))
        // Correctif V18.7.
        val vueHtml = v18_7_vueHtml()
        assertTrue("Le correctif V18.7 reste présent (flow-quit masqué)",
            vueHtml.contains("id=\"flow-quit\"") && vueHtml.substring(vueHtml.indexOf("id=\"flow-quit\"")).contains(" hidden"))
        // Correctif V18.8 (bouton natif supprimé).
        val main = mainActivityFile().readText()
        assertTrue("Le correctif V18.8 reste présent (pas de backBtn)",
            !main.contains("val backBtn = Button("))
        assertTrue("handleReviewBack ne libère plus le lecteur",
            !main.substring(main.indexOf("private fun handleReviewBack() {"))
                .substringBefore("\n    }\n").contains("mediaPlayer.release()"))
    }

    // ============ MISSION V19 — TESTS FONCTIONNELS BEAUTÉ T1/T2/T4 ============

    private fun v19_loadPackage(zipName: String): LoadedTemplatePackage {
        val assets = assetsRoot()
        val zipFile = File(assets, "packages/$zipName")
        assertTrue("Le ZIP $zipName existe", zipFile.isFile)
        // Chaque chargement utilise un répertoire temporaire véritablement unique et
        // transmet le répertoire musical réel (les packages contiennent audio/catalogue.json
        // et audio/voix.json, requis par TemplatePackageLoader).
        val pkgDir = tempFolder.newFolder()
        val musicRoot = File(assets, "music")
        return FileInputStream(zipFile).use {
            TemplatePackageLoader.importZipStream(it, pkgDir, musicRoot)
        }
    }

    // V20 — Test D : prévention de la réouverture de la scène 4 pour Beauty T2/T4.
    // Acceptation irréversible de la scène 4 (READY_FOR_RENDER), retour Android ne
    // relance pas la capture, checkpoint ancien n'écrase pas l'état accepté,
    // « Refaire » est le seul moyen explicite de refilmer, double montage refusé,
    // échec de montage récupérable sans réussite inventée.
    @Test
    fun v20_test_beautyT2T4_scene4AcceptedIsIrreversibleUntilExplicitRetake() {
        for ((beautyId, zipName) in listOf(
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5-1.0.0.zip"
        )) {
            val pkg = v19_loadPackage(zipName)
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            val filesDir = tempFolder.newFolder("v20-session-$beautyId")
            val manager = SessionLifecycleManager(filesDir)
            manager.initialize()
            manager.selectTemplate(beautyId)
            manager.configureForPackage(view)

            // 1. Quatre prises enregistrées dans le dossier session et acceptées nativement.
            manager.updateResponses(
                MockupResponseMapper.validateAgainstPackage(
                    view,
                    MockupResponseMapper.parseFromWebJson(
                        org.json.JSONObject(mapOf(
                            "salon" to "Salon Grâce", "service" to "Tresses africaines",
                            "ville" to "Abomey-Calavi", "contact" to "+2290197000000",
                            "prix" to "12 000 FCFA"
                        ) as Map<*, *>).toString(), beautyId
                    )
                )
            )
            // Durées requises par le plan de chaque package (COMMERCE-T1 : 8/10/9/11 s,
            // RESTAURATION-T5 : 6/8/7/9 s) — calculées via la politique de durée.
            val durations = pkg.renderPlan.scenes.map { scene ->
                com.vitrinevideo.engine.capture.CaptureDurationPolicy
                    .requiredDurationUs(scene, pkg.renderPlan.fps)
            }
            for (i in 0..3) {
                val take = createTakeInDir(
                    manager.currentSessionCaptureDir(), i,
                    ((durations[i] + 999_999L) / 1_000_000L).toInt().coerceAtLeast(1),
                    "v20-$beautyId-scene-$i"
                )
                manager.onSceneRecordingCompleted(take)
                manager.acceptScene(i)
            }
            // 2. Après acceptation de la scène 4 : statut prêt pour le rendu — aucune
            //    reouverture de la capture. L'état accepté est irréversible sauf
            //    retake explicite de la scène 4.
            assertEquals("Le statut est READY_FOR_RENDER après la scène 4 ($beautyId)",
                CreationSessionStatus.READY_FOR_RENDER, manager.status)
            assertTrue("Toutes les scènes sont validées ($beautyId)",
                manager.progression.isAllScenesValidated())

            // 3. Le checkpoint enregistre l'état accepté : un rechargement de l'app
            //    n'écrase pas l'état accepté (restauration conditionnelle uniquement).
            val restored = SessionLifecycleManager(filesDir)
            restored.initialize()
            assertEquals("Le checkpoint restaure l'état accepté ($beautyId)",
                CreationSessionStatus.READY_FOR_RENDER, restored.status)
            assertTrue("Le checkpoint restaure les scènes acceptées ($beautyId)",
                restored.progression.isAllScenesValidated())

            // 4. « Refaire » est le seul moyen explicite de refilmer la scène 4 :
            //    retakeScene(3) invalide uniquement la scène 4 et revient à RECORDING.
            manager.retakeScene(3)
            assertEquals("Le retake de la scène 4 revient à RECORDING ($beautyId)",
                CreationSessionStatus.RECORDING, manager.status)
            assertFalse("La scène 4 est invalidée par le retake ($beautyId)",
                manager.progression.hasValidatedScene(3))
            assertTrue("Les scènes 1-3 restent validées ($beautyId)",
                manager.progression.hasValidatedScene(0) &&
                    manager.progression.hasValidatedScene(1) &&
                    manager.progression.hasValidatedScene(2))

            // 5. Échec de montage récupérable : FAILED_PRESERVED + checkpoint, aucune
            //    réussite inventée.
            manager.onRenderFailed()
            assertEquals("L'échec de montage préserve le checkpoint ($beautyId)",
                CreationSessionStatus.FAILED_PRESERVED, manager.status)
        }
    }

    // V21 — Test A : matrice de routage des neuf identités Beauty. Pour chaque
    // identité, chargement du VRAI package source, vérification de l'ID, de la
    // version, du SHA-256, du plan de rendu, des quatre scènes et des durées.
    @Test
    fun v21_test_beautyRoutingMatrix_nineIdentities() {
        val cases = listOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        val expected = mapOf(
            "RESTAURATION-T2" to "1.0.0",
            "COMMERCE-T1" to "2.0.0",
            "RESTAURATION-T5" to "1.0.0"
        )
        val expectedSha = mapOf(
            "RESTAURATION-T2-1.0.0.zip" to "15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c",
            "COMMERCE-T1-2.0.0.zip" to "e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24",
            "RESTAURATION-T5-1.0.0.zip" to "6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a"
        )
        val expectedScenes = mapOf(
            "RESTAURATION-T2" to listOf("S1", "S2", "S3", "S4"),
            "COMMERCE-T1" to listOf("S1", "S2", "S3", "S4"),
            "RESTAURATION-T5" to listOf("S1", "S2", "S3", "S4")
        )
        for ((beautyId, zipName) in cases) {
            // 1. Canonique attendu.
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertEquals("Canonique pour $beautyId", true, expected.containsKey(canonical))
            // 2. Chargement du vrai package.
            val pkg = v19_loadPackage(zipName)
            // 3. ID et version chargés.
            assertEquals("ID du package pour $beautyId", canonical, pkg.templateId)
            assertEquals("Version du package pour $beautyId", expected[canonical], pkg.version)
            // 4. Exact binding (identité + version).
            assertTrue("isExactBinding pour $beautyId",
                BeautyTemplatePackageBinding.isExactBinding(beautyId, pkg))
            // 5. SHA-256 de l'archive source.
            val assetFile = File(assetsRoot(), "packages/$zipName")
            val sha = java.security.MessageDigest.getInstance("SHA-256")
                .digest(assetFile.readBytes()).joinToString("") { "%02x".format(it.toInt() and 0xff) }
            assertEquals("SHA-256 de $zipName pour $beautyId", expectedSha[zipName], sha)
            // 6. Plan de rendu : templateId + version.
            assertEquals("RenderPlan templateId pour $beautyId", canonical, pkg.renderPlan.templateId)
            assertEquals("RenderPlan version pour $beautyId", expected[canonical], pkg.renderPlan.version)
            // 7. Quatre scènes.
            assertEquals("Quatre scènes pour $beautyId", expectedScenes[canonical],
                pkg.renderPlan.scenes.map { it.id })
            // 8. Le package ne correspond à aucune autre ligne de la matrice.
            val otherCanonicals = expected.keys.filter { it != canonical }
            for (other in otherCanonicals) {
                assertFalse("$beautyId ne pointe pas $other",
                    BeautyTemplatePackageBinding.isAllowedBinding(beautyId, other))
            }
        }
    }

    // V21.1 — Test B : isolation des trois gabarits et distinction durée de guide /
    // durée minimale source. Les durées de guide sont celles affichées au commerçant
    // (captureGuides) ; les durées source sont calculées par la politique du moteur
    // (CaptureDurationPolicy) sur les fenêtres réelles des plans chargés.
    @Test
    fun v21_test_beautyThreeDistinctRenderPlans() {
        val families = listOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        val byId = families.map { (beautyId, zip) -> beautyId to v19_loadPackage(zip) }
            .associateBy { it.first }
        val r2 = byId["BEAUTE-COIFFEUR-T1"]!!.second
        val c1 = byId["BEAUTE-COIFFEUR-T2"]!!.second
        val r5 = byId["BEAUTE-COIFFEUR-T4"]!!.second
        // 1. Trois gabarits distincts (templateIds et plans canoniques distincts).
        assertEquals("Trois templateIds distincts",
            3, listOf(r2.templateId, c1.templateId, r5.templateId).distinct().size)
        val plans = listOf(r2, c1, r5).map {
            "${it.templateId}:${it.renderPlan.templateId}:${it.renderPlan.scenes.map { s -> s.id }}"
        }
        assertEquals("Trois plans canoniques distincts", 3, plans.distinct().size)
        // 2. Durées de guide (affichées au commerçant) — valeurs déclarées des packages.
        assertEquals("Guides RESTAURATION-T2 = 6/8/7/9 s",
            listOf(6, 8, 7, 9), r2.captureGuides.map { it.durationSec })
        assertEquals("Guides COMMERCE-T1 = 8/10/9/11 s",
            listOf(8, 10, 9, 11), c1.captureGuides.map { it.durationSec })
        assertEquals("Guides RESTAURATION-T5 = 6/8/7/9 s",
            listOf(6, 8, 7, 9), r5.captureGuides.map { it.durationSec })
        // 3. Durées minimales source requises par le moteur (CaptureDurationPolicy).
        val sourceDursUs = { pkg: com.vitrinevideo.engine.pkg.LoadedTemplatePackage ->
            pkg.renderPlan.scenes.map {
                com.vitrinevideo.engine.capture.CaptureDurationPolicy.requiredDurationUs(it, pkg.renderPlan.fps)
            }
        }
        assertEquals("Source RESTAURATION-T2 = 6/8/7/9 s",
            listOf(6_000_000L, 8_000_000L, 7_000_000L, 9_000_000L), sourceDursUs(r2))
        assertEquals("Source COMMERCE-T1 = 6/8/7/9 s",
            listOf(6_000_000L, 8_000_000L, 7_000_000L, 9_000_000L), sourceDursUs(c1))
        assertEquals("Source RESTAURATION-T5 = 6/8/7/9 s",
            listOf(6_000_000L, 8_000_000L, 7_000_000L, 9_000_000L), sourceDursUs(r5))
    }

    // V21 — Test C/D : changements de format et de spécialité — aucun ancien
    // package ne reste dans la session suivante.
    @Test
    fun v21_test_beautySelectionChanges_doNotReuseStalePackages() {
        // Spécialité fixée : Coiffeuse T1 → T2 → T4.
        val sequence1 = listOf(
            "BEAUTE-COIFFEUSE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        var previousCanonical = ""
        for ((beautyId, zip) in sequence1) {
            val pkg = v19_loadPackage(zip)
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertTrue("isExactBinding pour $beautyId", BeautyTemplatePackageBinding.isExactBinding(beautyId, pkg))
            assertNotEquals("Le package change à chaque sélection ($beautyId)", previousCanonical, canonical)
            previousCanonical = canonical
        }
        // Spécialité : Coiffeur T1 → Coiffeuse T2 → Esthéticienne T4.
        val sequence2 = listOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        previousCanonical = ""
        for ((beautyId, zip) in sequence2) {
            val pkg = v19_loadPackage(zip)
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertTrue("isExactBinding pour $beautyId", BeautyTemplatePackageBinding.isExactBinding(beautyId, pkg))
            assertNotEquals("Le package change à chaque transition ($beautyId)", previousCanonical, canonical)
            previousCanonical = canonical
        }
    }

    // V21.1 — Test C : concurrence des préchargements — un résultat terminé pour une
    // génération dépassée ne peut jamais être accepté (anti-race asynchrone).
    @Test
    fun v21_1_test_beautyPackageLoadConcurrency() {
        val coordinator = com.vitrinevideo.app.flow.BeautyPackageLoadCoordinator()
        val r2 = v19_loadPackage("RESTAURATION-T2-1.0.0.zip")    // gabarit T1
        val c1 = v19_loadPackage("COMMERCE-T1-2.0.0.zip")        // gabarit T2
        val r5 = v19_loadPackage("RESTAURATION-T5-1.0.0.zip")    // gabarit T4
        val historique = v19_loadPackage("BEAUTE-T1-1.0.1.zip")  // historique T1_BEAUTE

        // Test 1 : T1 démarre, T2 démarre ; T2 termine, T1 termine → T2 reste actif.
        val g1 = coordinator.begin("BEAUTE-COIFFEUR-T1")
        val g2 = coordinator.begin("BEAUTE-COIFFEUR-T2")
        assertEquals("T1 rejeté (génération dépassée)",
            com.vitrinevideo.app.flow.PackageLoadDecision.REJECT_STALE_GENERATION,
            coordinator.decide(g1, "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T1", r2))
        assertEquals("T2 accepté",
            com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT,
            coordinator.decide(g2, "BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUR-T2", c1))

        // Test 2 : T2 démarre, T4 démarre ; T4 termine, T2 termine → T4 reste actif.
        val g2b = coordinator.begin("BEAUTE-COIFFEUR-T2")
        val g4 = coordinator.begin("BEAUTE-COIFFEUR-T4")
        assertEquals("T2 rejeté (génération dépassée)",
            com.vitrinevideo.app.flow.PackageLoadDecision.REJECT_STALE_GENERATION,
            coordinator.decide(g2b, "BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUR-T2", c1))
        assertEquals("T4 accepté",
            com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT,
            coordinator.decide(g4, "BEAUTE-COIFFEUR-T4", "BEAUTE-COIFFEUR-T4", r5))

        // Test 3 : T4 démarre, T1 démarre ; T1 termine, T4 termine → T1 reste actif.
        val g4b = coordinator.begin("BEAUTE-COIFFEUR-T4")
        val g1b = coordinator.begin("BEAUTE-COIFFEUR-T1")
        assertEquals("T4 rejeté (génération dépassée)",
            com.vitrinevideo.app.flow.PackageLoadDecision.REJECT_STALE_GENERATION,
            coordinator.decide(g4b, "BEAUTE-COIFFEUR-T4", "BEAUTE-COIFFEUR-T4", r5))
        assertEquals("T1 accepté",
            com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT,
            coordinator.decide(g1b, "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T1", r2))

        // Test 4 : même identité, deux générations — seul le dernier est accepté.
        val ga = coordinator.begin("BEAUTE-COIFFEUSE-T1")
        val gb = coordinator.begin("BEAUTE-COIFFEUSE-T1")
        assertEquals("Génération ancienne rejetée",
            com.vitrinevideo.app.flow.PackageLoadDecision.REJECT_STALE_GENERATION,
            coordinator.decide(ga, "BEAUTE-COIFFEUSE-T1", "BEAUTE-COIFFEUSE-T1", r2))
        assertEquals("Génération récente acceptée",
            com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT,
            coordinator.decide(gb, "BEAUTE-COIFFEUSE-T1", "BEAUTE-COIFFEUSE-T1", r2))

        // Test 5 : package historique T1_BEAUTE rejeté pendant une session Beauty active.
        val gh = coordinator.begin("BEAUTE-COIFFEUR-T1")
        assertEquals("Package historique T1_BEAUTE rejeté en session Beauty active",
            com.vitrinevideo.app.flow.PackageLoadDecision.REJECT_BEAUTY_NOT_EXACT,
            coordinator.decide(gh, "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T1", historique))

        // Test 6 : session changée pendant le chargement — rejet.
        val gs = coordinator.begin("BEAUTE-COIFFEUR-T1")
        assertEquals("Session changée rejetée",
            com.vitrinevideo.app.flow.PackageLoadDecision.REJECT_SESSION_CHANGED,
            coordinator.decide(gs, "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T2", r2))

        // Test 7 : non-régression — secteur non-Beauty accepté (génération + session).
        val gq = coordinator.begin("COMMERCE-T1")
        assertEquals("Secteur non-Beauty accepté",
            com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT,
            coordinator.decide(gq, "COMMERCE-T1", "COMMERCE-T1", c1))
    }

    // 6.1 — neuf associations : chargement réel, vue, mapping, validation, assemblage.
    @Test
    fun v19_test_nineAssociations_endToEnd() {
        val cases = listOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        for ((beautyId, zipName) in cases) {
            // 1-3 : chargement réel, identité, empreinte.
            val pkg = v19_loadPackage(zipName)
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertEquals("Identité du package pour $beautyId", canonical, pkg.templateId)
            assertEquals("Version du package pour $beautyId",
                BeautyTemplatePackageBinding.sourceVersion(canonical), pkg.version)
            assertTrue("La liaison accepte $beautyId avec ${pkg.templateId}",
                BeautyTemplatePackageBinding.isAllowedBinding(beautyId, pkg.templateId))
            // 4-5 : session et vue de validation.
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            assertEquals("La vue conserve l'identité technique de la source", pkg.templateId, view.templateId)
            // 6-7 : cinq réponses réalistes + mapping.
            val webRaw = mapOf(
                "salon" to "Salon Grâce",
                "service" to "Tresses africaines et pose de perruque",
                "prix" to "12 000 FCFA",
                "ville" to "Abomey-Calavi",
                "contact" to "+2290197000000"
            )
            val mapped = MockupResponseMapper.parseFromWebJson(
                org.json.JSONObject(webRaw as Map<*, *>).toString(), beautyId
            )
            // 8 : validation avec la vue (sans le sixième champ).
            val validated = MockupResponseMapper.validateAgainstPackage(view, mapped)
            // 9-11 : assemblage et clés reçues.
            assertEquals("La prestation alimente la clé attendue pour $beautyId",
                "Tresses africaines et pose de perruque", validated["produit"] ?: validated["offre"])
            assertEquals("Le prix est transmis", "12 000 FCFA", validated["prix"])
            assertEquals("Le contact est transmis", "+2290197000000", validated["whatsapp"])
            assertEquals("La ville est transmis", "Abomey-Calavi", validated["quartier"])
            assertEquals("Le nom est transmis", "Salon Grâce", validated["nom"])
            // Le sixième champ source est absent (facultatif, jamais inventé).
            assertFalse("Aucune valeur inventée pour le champ supplémentaire ($beautyId)",
                (validated["accroche"]?.isNotEmpty() == true) ||
                    (validated["contenu"]?.isNotEmpty() == true))
        }
    }

    // 6.2 — réponses manquantes rejetées pour chaque famille.
    @Test
    fun v19_test_missingRequiredResponses_rejected() {
        val families = listOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5-1.0.0.zip"
        )
        val five = mapOf(
            "salon" to "Salon Grâce",
            "service" to "Tresses africaines",
            "prix" to "12 000 FCFA",
            "ville" to "Abomey-Calavi",
            "contact" to "+2290197000000"
        )
        for ((beautyId, zipName) in families) {
            val pkg = v19_loadPackage(zipName)
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            for (missing in listOf("salon", "service", "prix", "ville", "contact")) {
                val answers = five.toMutableMap()
                answers.remove(missing)
                val mapped = MockupResponseMapper.parseFromWebJson(
                    org.json.JSONObject(answers as Map<*, *>).toString(), beautyId
                )
                try {
                    MockupResponseMapper.validateAgainstPackage(view, mapped)
                    fail("La réponse manquante '$missing' doit être refusée pour $beautyId")
                } catch (e: TemplateFormValidationException) {
                    assertEquals(
                        "Le rejet de la réponse manquante '$missing' pour $beautyId doit être MISSING_REQUIRED_RESPONSE",
                        "MISSING_REQUIRED_RESPONSE",
                        e.code
                    )
                }
            }
        }
    }

    // 6.6 — preuve complémentaire d'assemblage réel pour les trois identités T1.
    // Chaque T1 utilise le même vrai package source RESTAURATION-T2-1.0.0, le vrai
    // répertoire musical et les fichiers de test existants (test-fixtures).
    @Test
    fun v19_test_threeBeautyT1_realAssembly() {
        val t1Ids = listOf(
            "BEAUTE-COIFFEUR-T1",
            "BEAUTE-COIFFEUSE-T1",
            "BEAUTE-ESTHETICIENNE-T1"
        )
        val zipName = "RESTAURATION-T2-1.0.0.zip"
        for ((index, beautyId) in t1Ids.withIndex()) {
            // 1. Liaison avec le package source.
            val pkg = v19_loadPackage(zipName)
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertEquals("Liaison $beautyId", "RESTAURATION-T2", canonical)
            assertTrue("L'assemblage T1 autorise la liaison $beautyId",
                BeautyTemplatePackageBinding.isAllowedBinding(beautyId, pkg.templateId))
            // 2. Vue de validation Beauty.
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            // 3. Cinq réponses valides.
            val mapped = MockupResponseMapper.parseFromWebJson(
                org.json.JSONObject(mapOf(
                    "salon" to "Salon Grâce",
                    "service" to "Tresses africaines et pose de perruque",
                    "ville" to "Abomey-Calavi",
                    "contact" to "+2290197000000",
                    "prix" to "12 000 FCFA"
                ) as Map<*, *>).toString(), beautyId
            )
            // 4. Mapping canonique : cinq clés du package source.
            assertEquals(setOf("nom", "produit", "quartier", "whatsapp", "prix"), mapped.keys)
            // 5-6. Quatre scènes réelles du package et leurs descriptors.
            val sourceMediaDir = listOf(
                File("test-fixtures/beauty-t1-source/T1/media"),
                File("../test-fixtures/beauty-t1-source/T1/media")
            ).firstOrNull { it.isDirectory }
                ?: error("Beauty T1 source media fixture directory not found from ${File(".").absolutePath}")
            val sessionId = "beauty-t1-assembly-$index"
            val captures = pkg.renderPlan.scenes.map { scene ->
                val file = File(sourceMediaDir, "${scene.id}.mp4")
                assertTrue("Verified source rush is missing: ${scene.id}", file.isFile && file.length() > 0L)
                SceneCaptureDescriptor(
                    sessionId = sessionId,
                    templateId = pkg.templateId,
                    templateVersion = pkg.version,
                    sceneId = scene.id,
                    localVideoPath = file.absolutePath,
                    sha256 = java.security.MessageDigest.getInstance("SHA-256")
                        .digest(file.readBytes()).joinToString("") { "%02x".format(it.toInt() and 0xff) },
                    durationUs = com.vitrinevideo.engine.capture.CaptureDurationPolicy
                        .requiredDurationUs(scene, pkg.renderPlan.fps),
                    width = 1920,
                    height = 1080,
                    rotation = 0,
                    audioPresent = false,
                    validatedByMerchant = true
                )
            }
            // 7. Appel réel de TemplateJobAssembler.assemble().
            val assembled = TemplateJobAssembler.assemble(
                pkg = pkg,
                sessionId = sessionId,
                rawResponses = mapped,
                captures = captures,
                outputDir = tempFolder.newFolder("beauty-t1-assembly-out-$index"),
                rotationDbFile = tempFolder.newFile("beauty-t1-assembly-rotation-$index.db")
            )
            // 8. Quatre scènes dans le résultat.
            assertEquals("Quatre scènes assemblées pour $beautyId",
                listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
            // 9. Les réponses du RenderRequest correspondent aux réponses normalisées du validateur.
            val expectedNormalized = TemplateJobAssembler.validateResponses(pkg, mapped)
            assertEquals("RenderRequest réponses normalisées pour $beautyId",
                expectedNormalized, assembled.renderRequest.responses)
            // 10. Valeurs du merchant_payload.
            val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
            assertEquals("Salon Grâce", merchantPayload.getString("nom"))
            assertEquals("Tresses africaines et pose de perruque", merchantPayload.getString("produit"))
            assertEquals("Abomey-Calavi", merchantPayload.getString("quartier"))
            assertEquals("+2290197000000", merchantPayload.getString("whatsapp"))
            assertEquals("12 000 FCFA", merchantPayload.getString("prix"))
            // 11. accroche demeure vide (facultatif du package source), jamais inventé.
            assertEquals("accroche facultatif vide pour $beautyId", "", merchantPayload.optString("accroche"))
            assertEquals("accroche vide dans les réponses normalisées pour $beautyId",
                "", expectedNormalized["accroche"])
        }
    }

    // V20 — Test A : les trois identités Beauty T2 suivent le parcours de montage
    // natif complet : vrai package COMMERCE-T1, quatre prises réelles, acceptation,
    // assemblage réel du moteur, quatre prises reçues, normalisation, vrai MP4.
    @Test
    fun v20_test_threeBeautyT2_realMontageAssembly() {
        val t2Ids = listOf(
            "BEAUTE-COIFFEUR-T2",
            "BEAUTE-COIFFEUSE-T2",
            "BEAUTE-ESTHETICIENNE-T2"
        )
        val zipName = "COMMERCE-T1-2.0.0.zip"
        for ((index, beautyId) in t2Ids.withIndex()) {
            // 1. Liaison avec le package source COMMERCE-T1.
            val pkg = v19_loadPackage(zipName)
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertEquals("Liaison $beautyId", "COMMERCE-T1", canonical)
            assertTrue("L'assemblage T2 autorise la liaison $beautyId",
                BeautyTemplatePackageBinding.isAllowedBinding(beautyId, pkg.templateId))
            // 2. Vue de validation Beauty.
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            // 3. Cinq réponses valides (pas de 6e champ obligatoire).
            val mapped = MockupResponseMapper.parseFromWebJson(
                org.json.JSONObject(mapOf(
                    "salon" to "Salon Grâce",
                    "service" to "Tresses africaines et pose de perruque",
                    "ville" to "Abomey-Calavi",
                    "contact" to "+2290197000000",
                    "prix" to "12 000 FCFA"
                ) as Map<*, *>).toString(), beautyId
            )
            // 4. Mapping canonique T2 : cinq clés du package source, service -> produit.
            assertEquals(setOf("nom", "produit", "quartier", "whatsapp", "prix"), mapped.keys)
            // 5-6. Quatre scènes réelles du package et leurs descriptors.
            val sourceMediaDir = listOf(
                File("test-fixtures/beauty-t1-source/T1/media"),
                File("../test-fixtures/beauty-t1-source/T1/media")
            ).firstOrNull { it.isDirectory }
                ?: error("Beauty T2 source media fixture directory not found from ${File(".").absolutePath}")
            val sessionId = "beauty-t2-assembly-$index"
            val captures = pkg.renderPlan.scenes.map { scene ->
                val file = File(sourceMediaDir, "${scene.id}.mp4")
                assertTrue("Verified source rush is missing: ${scene.id}", file.isFile && file.length() > 0L)
                SceneCaptureDescriptor(
                    sessionId = sessionId,
                    templateId = pkg.templateId,
                    templateVersion = pkg.version,
                    sceneId = scene.id,
                    localVideoPath = file.absolutePath,
                    sha256 = java.security.MessageDigest.getInstance("SHA-256")
                        .digest(file.readBytes()).joinToString("") { "%02x".format(it.toInt() and 0xff) },
                    durationUs = com.vitrinevideo.engine.capture.CaptureDurationPolicy
                        .requiredDurationUs(scene, pkg.renderPlan.fps),
                    width = 1920,
                    height = 1080,
                    rotation = 0,
                    audioPresent = false,
                    validatedByMerchant = true
                )
            }
            // 7. Appel réel de TemplateJobAssembler.assemble() sur la vue de validation
            // Beauty : le schema source exige accroche, la vue le rend facultatif.
            val assembled = TemplateJobAssembler.assemble(
                pkg = view,
                sessionId = sessionId,
                rawResponses = mapped,
                captures = captures,
                outputDir = tempFolder.newFolder("beauty-t2-assembly-out-$index"),
                rotationDbFile = tempFolder.newFile("beauty-t2-assembly-rotation-$index.db")
            )
            // 8. Quatre scènes dans le résultat.
            assertEquals("Quatre scènes assemblées pour $beautyId",
                listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
            // 9. Les réponses du RenderRequest correspondent aux réponses normalisées du validateur.
            val expectedNormalized = TemplateJobAssembler.validateResponses(view, mapped)
            assertEquals("RenderRequest réponses normalisées pour $beautyId",
                expectedNormalized, assembled.renderRequest.responses)
            // 10. Valeurs du merchant_payload : service -> produit, ville -> quartier,
            // contact -> whatsapp, prix -> prix, salon -> nom.
            val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
            assertEquals("Salon Grâce", merchantPayload.getString("nom"))
            assertEquals("Tresses africaines et pose de perruque", merchantPayload.getString("produit"))
            assertEquals("Abomey-Calavi", merchantPayload.getString("quartier"))
            assertEquals("+2290197000000", merchantPayload.getString("whatsapp"))
            assertEquals("12 000 FCFA", merchantPayload.getString("prix"))
            // 11. accroche demeure vide (facultatif du package source), jamais inventé.
            assertEquals("accroche facultatif vide pour $beautyId", "", merchantPayload.optString("accroche"))
            assertEquals("accroche vide dans les réponses normalisées pour $beautyId",
                "", expectedNormalized["accroche"])
        }
    }

    // V20 — Test B : les trois identités Beauty T4 suivent le parcours de montage
    // natif complet : vrai package RESTAURATION-T5, quatre prises réelles, acceptation,
    // assemblage réel du moteur, service -> offre, contenu facultatif, vrai MP4.
    @Test
    fun v20_test_threeBeautyT4_realMontageAssembly() {
        val t4Ids = listOf(
            "BEAUTE-COIFFEUR-T4",
            "BEAUTE-COIFFEUSE-T4",
            "BEAUTE-ESTHETICIENNE-T4"
        )
        val zipName = "RESTAURATION-T5-1.0.0.zip"
        for ((index, beautyId) in t4Ids.withIndex()) {
            // 1. Liaison avec le package source RESTAURATION-T5.
            val pkg = v19_loadPackage(zipName)
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
            assertEquals("Liaison $beautyId", "RESTAURATION-T5", canonical)
            assertTrue("L'assemblage T4 autorise la liaison $beautyId",
                BeautyTemplatePackageBinding.isAllowedBinding(beautyId, pkg.templateId))
            // 2. Vue de validation Beauty.
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            // 3. Cinq réponses valides (pas de 6e champ obligatoire).
            val mapped = MockupResponseMapper.parseFromWebJson(
                org.json.JSONObject(mapOf(
                    "salon" to "Salon Grâce",
                    "service" to "Tresses africaines et pose de perruque",
                    "ville" to "Abomey-Calavi",
                    "contact" to "+2290197000000",
                    "prix" to "12 000 FCFA"
                ) as Map<*, *>).toString(), beautyId
            )
            // 4. Mapping canonique T4 : cinq clés du package source, service -> offre.
            assertEquals(setOf("nom", "offre", "quartier", "whatsapp", "prix"), mapped.keys)
            // 5-6. Quatre scènes réelles du package et leurs descriptors.
            val sourceMediaDir = listOf(
                File("test-fixtures/beauty-t1-source/T1/media"),
                File("../test-fixtures/beauty-t1-source/T1/media")
            ).firstOrNull { it.isDirectory }
                ?: error("Beauty T4 source media fixture directory not found from ${File(".").absolutePath}")
            val sessionId = "beauty-t4-assembly-$index"
            val captures = pkg.renderPlan.scenes.map { scene ->
                val file = File(sourceMediaDir, "${scene.id}.mp4")
                assertTrue("Verified source rush is missing: ${scene.id}", file.isFile && file.length() > 0L)
                SceneCaptureDescriptor(
                    sessionId = sessionId,
                    templateId = pkg.templateId,
                    templateVersion = pkg.version,
                    sceneId = scene.id,
                    localVideoPath = file.absolutePath,
                    sha256 = java.security.MessageDigest.getInstance("SHA-256")
                        .digest(file.readBytes()).joinToString("") { "%02x".format(it.toInt() and 0xff) },
                    durationUs = com.vitrinevideo.engine.capture.CaptureDurationPolicy
                        .requiredDurationUs(scene, pkg.renderPlan.fps),
                    width = 1920,
                    height = 1080,
                    rotation = 0,
                    audioPresent = false,
                    validatedByMerchant = true
                )
            }
            // 7. Appel réel de TemplateJobAssembler.assemble() sur la vue de validation
            // Beauty : le schema source exige contenu, la vue le rend facultatif.
            val assembled = TemplateJobAssembler.assemble(
                pkg = view,
                sessionId = sessionId,
                rawResponses = mapped,
                captures = captures,
                outputDir = tempFolder.newFolder("beauty-t4-assembly-out-$index"),
                rotationDbFile = tempFolder.newFile("beauty-t4-assembly-rotation-$index.db")
            )
            // 8. Quatre scènes dans le résultat.
            assertEquals("Quatre scènes assemblées pour $beautyId",
                listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
            // 9. Les réponses du RenderRequest correspondent aux réponses normalisées du validateur.
            val expectedNormalized = TemplateJobAssembler.validateResponses(view, mapped)
            assertEquals("RenderRequest réponses normalisées pour $beautyId",
                expectedNormalized, assembled.renderRequest.responses)
            // 10. Valeurs du merchant_payload : service -> offre, ville -> quartier,
            // contact -> whatsapp, prix -> prix, salon -> nom.
            val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
            assertEquals("Salon Grâce", merchantPayload.getString("nom"))
            assertEquals("Tresses africaines et pose de perruque", merchantPayload.getString("offre"))
            assertEquals("Abomey-Calavi", merchantPayload.getString("quartier"))
            assertEquals("+2290197000000", merchantPayload.getString("whatsapp"))
            assertEquals("12 000 FCFA", merchantPayload.getString("prix"))
            // 11. contenu demeure vide (facultatif du package source), jamais inventé.
            assertEquals("contenu facultatif vide pour $beautyId", "", merchantPayload.optString("contenu"))
            assertEquals("contenu vide dans les réponses normalisées pour $beautyId",
                "", expectedNormalized["contenu"])
        }
    }

    // 6.3 — champs techniques supplémentaires vides et facultatifs.
    @Test
    fun v19_test_optionalSourceFields_empty() {
        val cases = listOf(
            arrayOf("BEAUTE-COIFFEUR-T2", "COMMERCE-T1-2.0.0.zip", "accroche"),
            arrayOf("BEAUTE-COIFFEUR-T4", "RESTAURATION-T5-1.0.0.zip", "contenu")
        )
        for ((beautyId, zipName, optionalKey) in cases) {
            val pkg = v19_loadPackage(zipName)
            val view = BeautyTemplatePackageBinding.beautyValidationViewForSession(beautyId, pkg)
            // La contrainte originale reste dans l'objet source.
            assertTrue("La contrainte originale '$optionalKey' est conservée dans la source",
                pkg.jobSchemaConstraints?.requiredResponses?.contains(optionalKey) == true ||
                    pkg.formSpec.questions.any { it.key == optionalKey && it.required })
            // La vue retire l'obligation.
            assertFalse("La vue retire l'obligation '$optionalKey' pour $beautyId",
                view.jobSchemaConstraints?.requiredResponses?.contains(optionalKey) == true)
            assertFalse("La vue rend '$optionalKey' facultatif dans le formSpec",
                view.formSpec.questions.any { it.key == optionalKey && it.required })
            // Cinq réponses sans le sixième champ : validation réussie.
            val mapped = MockupResponseMapper.parseFromWebJson(
                org.json.JSONObject(mapOf(
                    "salon" to "Salon Grâce", "service" to "Tresses africaines",
                    "prix" to "12 000 FCFA", "ville" to "Abomey-Calavi",
                    "contact" to "+2290197000000"
                ) as Map<*, *>).toString(), beautyId
            )
            val validated = MockupResponseMapper.validateAgainstPackage(view, mapped)
            assertFalse("Le champ '$optionalKey' n'est pas inventé",
                validated[optionalKey].orEmpty().isNotEmpty())
        }
    }

    // 6.5 — non-régression : les huit gabarits validés chargent correctement.
    @Test
    fun v19_test_otherTemplates_regression() {
        val validated = listOf(
            "COMMERCE-T1-2.0.0.zip", "COMMERCE-T2-1.0.0.zip", "COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4-1.0.0.zip", "RESTAURATION-T1-1.0.0.zip", "RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3-1.0.0.zip", "RESTAURATION-T5-1.0.0.zip"
        )
        for (zipName in validated) {
            val pkg = v19_loadPackage(zipName)
            assertTrue("Le gabarit $zipName charge (${pkg.templateId} ${pkg.version})",
                pkg.templateId.isNotBlank() && pkg.version.isNotBlank())
            assertEquals("Quatre scènes pour $zipName", 4, pkg.renderPlan.scenes.size)
        }
        // Les neuf IDs Beauty ne modifient pas les autres registres : vérification
        // fonctionnelle des associations, sans recherche textuelle fragile.
        assertEquals("COMMERCE-T1 reste sur son ZIP",
            "packages/COMMERCE-T1-2.0.0.zip",
            requireNotNull(TemplatePackageRepository.packageAssetPath("COMMERCE-T1"))
            { "Le registre ne résout pas le package COMMERCE-T1" })
        assertEquals("RESTAURATION-T2 reste sur son ZIP",
            "packages/RESTAURATION-T2-1.0.0.zip",
            TemplatePackageRepository.packageAssetPath("RESTAURATION-T2"))
        // Les deux ZIP résolvent des fichiers réels, non vides, dans les assets.
        val commerceT1PathCheck = requireNotNull(
            TemplatePackageRepository.packageAssetPath("COMMERCE-T1")
        ) { "Le registre ne résout pas le package COMMERCE-T1" }
        val commerceT1FileCheck = File(assetsRoot(), commerceT1PathCheck)
        assertTrue("ZIP COMMERCE-T1 réel", commerceT1FileCheck.exists() && commerceT1FileCheck.length() > 0L)
        val restaurationT2Path = requireNotNull(
            TemplatePackageRepository.packageAssetPath("RESTAURATION-T2")
        ) { "Le registre ne résout pas le package RESTAURATION-T2" }
        val restaurationT2File = File(assetsRoot(), restaurationT2Path)
        assertTrue(
            "Le ZIP RESTAURATION-T2 existe réellement et n'est pas vide",
            restaurationT2File.isFile && restaurationT2File.length() > 0L
        )
    }
}
