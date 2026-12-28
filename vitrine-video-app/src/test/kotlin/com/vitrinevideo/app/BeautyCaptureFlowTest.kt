package com.vitrinevideo.app

import com.vitrinevideo.app.flow.AppExecutionMode
import com.vitrinevideo.app.flow.CaptureProgressionStateMachine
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.zip.ZipFile

/** Beauty T1 shared-package routing and independent Beauty T2 package selection. */
class BeautyCaptureFlowTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    private fun musicLibraryRoot(): File = File(assetsRoot(), "music")

    private fun beautyT1SourcePackage(): File {
        val candidates = listOf(
            File(assetsRoot(), "packages/BEAUTE-T1-ADAPTE-1.0.0.zip"),
            File("src/main/assets/packages/BEAUTE-T1-ADAPTE-1.0.0.zip"),
            File("vitrine-video-app/src/main/assets/packages/BEAUTE-T1-ADAPTE-1.0.0.zip")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Adapted Beauty T1 package not found")
    }

    private fun beautySourceRoot(): File {
        val candidates = listOf(
            File("test-fixtures/beauty-t1-source/T1"),
            File("../test-fixtures/beauty-t1-source/T1")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Beauty T1 source fixture root not found from ${File(".").absolutePath}")
    }

    @Test
    fun beautyT1KeepsItsSharedPackageAndAllBeautyT2SpecialtiesUseTheStandaloneT3BasedPackage() {
        val expected = setOf(
            "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUR-T4",
            "BEAUTE-COIFFEUSE-T1", "BEAUTE-COIFFEUSE-T2", "BEAUTE-COIFFEUSE-T4",
            "BEAUTE-ESTHETICIENNE-T1", "BEAUTE-ESTHETICIENNE-T2", "BEAUTE-ESTHETICIENNE-T4"
        )
        assertEquals(expected + TemplateCatalogue.BEAUTY_T1_PACKAGE_ID, TemplateCatalogue.BEAUTY_IDS)
        expected.forEach { assertTrue(TemplateCatalogue.isSupported(it)) }
        assertTrue(TemplateCatalogue.isSupported("BEAUTE-T1-ADAPTE"))
        assertFalse(TemplateCatalogue.isSupported("BEAUTE-T1"))
        assertNull(com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath("BEAUTE-T1"))
        assertTrue(TemplateCatalogue.resolvesToBeautyT1(TemplateCatalogue.BEAUTY_T1_PACKAGE_ID))
        assertTrue(TemplateCatalogue.resolvesToBeautyT1("BEAUTE-COIFFEUR-T1"))
        assertTrue(TemplateCatalogue.resolvesToBeautyT1("BEAUTE-COIFFEUSE-T1"))
        assertTrue(TemplateCatalogue.resolvesToBeautyT1("BEAUTE-ESTHETICIENNE-T1"))
        assertFalse(TemplateCatalogue.resolvesToBeautyT1("COMMERCE-T2"))
        assertTrue(TemplateCatalogue.BEAUTY_CAPTURE_ONLY_IDS.isEmpty())
        TemplateCatalogue.BEAUTY_RENDERABLE_T4_IDS.forEach {
            assertTrue(TemplateCatalogue.resolvesToBeautyT4(it))
            assertFalse(TemplateCatalogue.isBeautyCaptureOnly(it))
            assertEquals("packages/BEAUTE-T4-ADAPTE-1.0.0.zip", com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(it))
        }
        listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T1,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T1,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1
        ).forEach {
            assertFalse(TemplateCatalogue.isBeautyCaptureOnly(it))
            assertEquals("packages/BEAUTE-T1-ADAPTE-1.0.0.zip", com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(it))
        }
        listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T2,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T2,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T2
        ).forEach {
            assertTrue(TemplateCatalogue.resolvesToBeautyT2(it))
            assertFalse(TemplateCatalogue.isBeautyCaptureOnly(it))
            assertEquals("packages/BEAUTE-T2-3.0.0.zip", com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(it))
        }
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-COIFFEUR-T3"))
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-ESTHETICIENNE-T3"))
    }

    @Test
    fun beautyT4KeepsOnlyItsFourFounderApprovedFormAnswers() {
        val response = MockupResponseMapper.normalizeRawResponses(
            linkedMapOf("salon" to "Atelier", "ville" to "Kandi", "contact" to "+229 01 00 00 00", "prix" to "", "service" to "", "whatsapp" to "ignored"),
            TemplateCatalogue.BEAUTY_COIFFEUSE_T4
        )
        assertEquals(linkedSetOf("salon", "ville", "contact", "prix"), response.keys)
        assertEquals("", response["prix"])
        assertTrue(TemplateCatalogue.resolvesToBeautyT4(TemplateCatalogue.BEAUTY_COIFFEUR_T4))
        assertTrue(TemplateCatalogue.resolvesToBeautyT4(TemplateCatalogue.BEAUTY_COIFFEUSE_T4))
        assertTrue(TemplateCatalogue.resolvesToBeautyT4(TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4))
    }

    @Test
    fun beautyT4PackageLoadsWithFourScenesOptionalPriceAndSharedNonDuplicatedMusic() {
        val sourceLibrary = File(musicLibraryRoot(), "RESTAURATION-T1/1.0.0")
        val musicRoot = tempFolder.newFolder("beauty-t4-music-root")
        val sharedSource = File(musicRoot, "RESTAURATION-T1/1.0.0")
        sourceLibrary.copyRecursively(sharedSource, overwrite = true)
        assertTrue(File(sharedSource, "library.json").isFile)
        val sharedManifest = JSONObject(File(sharedSource, "library.json").readText())
        val tracks = sharedManifest.getJSONArray("tracks")
        for (index in 0 until tracks.length()) {
            tracks.getJSONObject(index).apply {
                put("vault_template_id", "RESTAURATION-T1")
                put("vault_version", "1.0.0")
            }
        }
        sharedManifest.put("template_id", "BEAUTE-T4-ADAPTE")
        sharedManifest.put("audio_profile", "beaute_t4_t1_music_cycle_v1")
        val privateBeautyLibrary = File(musicRoot, "BEAUTE-T4-ADAPTE/1.0.0/library.json")
        privateBeautyLibrary.parentFile!!.mkdirs()
        privateBeautyLibrary.writeText(sharedManifest.toString())

        val packageFile = File(assetsRoot(), "packages/BEAUTE-T4-ADAPTE-1.0.0.zip")
        ZipFile(packageFile).use { zip ->
            assertTrue(zip.entries().asSequence().none { it.name.endsWith(".vault") || it.name.startsWith("music/") })
        }
        val loaded = FileInputStream(packageFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t4-package"), musicRoot)
        }
        assertTrue(loaded.acceptsSessionTemplateId(TemplateCatalogue.BEAUTY_COIFFEUR_T4))
        assertTrue(loaded.acceptsSessionTemplateId(TemplateCatalogue.BEAUTY_COIFFEUSE_T4))
        assertTrue(loaded.acceptsSessionTemplateId(TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4))
        assertEquals(listOf(5, 12, 7, 6), loaded.captureGuides.map { it.durationSec })
        assertEquals(listOf(5, 12, 7, 6), loaded.renderPlan.scenes.map {
            (it.endFrameExcluded - it.startFrame) / loaded.renderPlan.fps
        })
        assertEquals(listOf(3, 4, 3, 4), loaded.renderPlan.scenes.map { it.shots.size })
        assertEquals(14, loaded.renderPlan.scenes.sumOf { it.shots.size })
        assertEquals(32, loaded.renderPlan.visualEffects.size)
        assertEquals(setOf("ZOOM", "VEIL", "BLURRED_OVERLAY"), loaded.renderPlan.visualEffects.map { it.kind.name }.toSet())
        assertTrue(loaded.renderPlan.visualEffects.all { it.startFrame < it.endFrameExcluded })
        assertEquals("beaute_t4_t1_music_cycle_v1", loaded.audioProfile?.id)
        assertEquals(listOf(1, 2, 3, 4), loaded.audioProfile?.tracks?.map { it.number })
        assertEquals(setOf("salon", "ville", "contact", "prix"), loaded.formSpec.keys())
        assertEquals(setOf("salon", "ville", "contact"), loaded.formSpec.requiredKeys())
        val normalized = MockupResponseMapper.normalizeRawResponses(
            mapOf("salon" to "Atelier", "ville" to "Kandi", "contact" to "+229 01 00 00 00", "prix" to ""),
            TemplateCatalogue.BEAUTY_COIFFEUR_T4
        )
        val validated = TemplateJobAssembler.validateResponses(loaded, normalized)
        assertEquals("", validated["prix"])
        assertEquals(setOf("salon", "ville", "contact", "prix"), validated.keys)
        assertTrue(loaded.manifest.files.none { it.relativePath.startsWith("music/") })
    }

    @Test
    fun beautyT2MapperEmitsOnlyFourAnswersAndDoesNotRequireAnOptionalPrice() {
        val responses = MockupResponseMapper.normalizeRawResponses(
            linkedMapOf(
                "salon" to "Beauté Awa", "ville" to "Kandi", "contact" to "+229 01 00 00 00 00",
                "prix" to "", "canal" to "whatsapp", "contactConfirme" to "true",
                "prixConfirme" to "true", "prixMode" to "minimum", "unexpected" to "value"
            ),
            TemplateCatalogue.BEAUTY_COIFFEUR_T2
        )
        assertEquals(listOf("salon", "ville", "contact", "prix"), responses.keys.toList())
        assertEquals("", responses["prix"])
    }

    @Test
    fun explicitBeautyFormatSelectionStartsFreshEvenWhenTheSameTemplateWasPreviouslyUsed() {
        val manager = SessionLifecycleManager(tempFolder.newFolder("beauty-session-lifecycle"))
        manager.initialize()
        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        val previousCreationId = manager.creationId
        manager.updateResponses(mapOf("salon" to "Ancien salon", "ville" to "Kandi", "contact" to "+229 01 00 00 00"))

        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1)

        assertEquals(TemplateCatalogue.BEAUTY_COIFFEUR_T1, manager.templateId)
        assertTrue(previousCreationId != manager.creationId)
        assertTrue(manager.responses.isEmpty())

        manager.selectTemplate(TemplateCatalogue.BEAUTY_T1_PACKAGE_ID)
        val adaptedCreationId = manager.creationId
        manager.updateResponses(mapOf("salon" to "Nouveau salon", "ville" to "Kandi", "contact" to "+229 01 00 00 00"))
        manager.selectTemplate(TemplateCatalogue.BEAUTY_T1_PACKAGE_ID)
        assertTrue(adaptedCreationId != manager.creationId)
        assertTrue(manager.responses.isEmpty())
    }

    @Test
    fun beautyT1MapsOnlyTheFourOfficialContractKeysWithoutInventingValues() {
        val sharedForm = linkedMapOf(
            "nom" to "Studio",
            "prix" to "",
            "quartier" to "Kandi",
            "whatsapp" to "+229 01 00 00 00",
            "produit" to "legacy value"
        )
        val expected = linkedMapOf(
            "salon" to "Studio",
            "prix" to "",
            "ville" to "Kandi",
            "contact" to "+229 01 00 00 00"
        )
        listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T1,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T1,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1,
            TemplateCatalogue.BEAUTY_T1_PACKAGE_ID
        ).forEach { id ->
            assertEquals(expected, MockupResponseMapper.parseFromWebJson(JSONObject(sharedForm).toString(), id))
        }

        val alreadyCanonical = linkedMapOf(
            "salon" to "Atelier", "ville" to "Kandi", "contact" to "+229 01 00 00 00", "prix" to ""
        )
        assertEquals(alreadyCanonical, MockupResponseMapper.normalizeRawResponses(alreadyCanonical, TemplateCatalogue.BEAUTY_COIFFEUR_T1))
        assertEquals(
            alreadyCanonical,
            MockupResponseMapper.normalizeRawResponses(
                alreadyCanonical + ("service" to "must be ignored") + ("demonstration" to "must be ignored"),
                TemplateCatalogue.BEAUTY_COIFFEUR_T1
            )
        )
    }

    @Test
    fun legacyBeautyAliasesAreDroppedWithoutCreatingAHiddenMerchantAnswer() {
        val pkgFile = beautyT1SourcePackage()
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-alias-package"), musicLibraryRoot())
        }
        val normalized = MockupResponseMapper.normalizeRawResponses(
            mapOf(
                "nom" to "Studio",
                "quartier" to "Kandi",
                "whatsapp" to "+229 01 00 00 00",
                "prix" to "",
                "service" to "legacy value",
                "demonstration" to "legacy value"
            ),
            TemplateCatalogue.BEAUTY_COIFFEUR_T1
        )
        val validated = TemplateJobAssembler.validateResponses(pkg, normalized)
        assertEquals(setOf("salon", "ville", "contact", "prix"), validated.keys)
        assertFalse("service" in validated)
        assertFalse("demonstration" in validated)
    }

    @Test
    fun beautyT1FormAnswersAssembleThroughTheSharedPackageAndUniversalRenderJob() {
        val pkgFile = beautyT1SourcePackage()
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t1-package"), musicLibraryRoot())
        }
        val formAnswers = """{
            "nom":"Studio Kandi",
            "quartier":"Kandi",
            "whatsapp":"+229 01 00 00 00",
            "prix":""
        }""".trimIndent()
        val responses = MockupResponseMapper.parseFromWebJson(formAnswers, TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        assertEquals(setOf("salon", "ville", "contact", "prix"), responses.keys)
        assertEquals("Studio Kandi", responses["salon"])
        assertEquals("Kandi", responses["ville"])
        assertEquals("+229 01 00 00 00", responses["contact"])
        assertEquals("", responses["prix"])

        val sessionId = "beauty-t1-session"
        val sourceMediaDir = File(beautySourceRoot(), "media")
        val captures = pkg.renderPlan.scenes.map { scene ->
            val file = File(sourceMediaDir, "${scene.id}.mp4")
            assertTrue("Verified source rush is missing: ${scene.id}", file.isFile && file.length() > 0L)
            val sourceSha = MessageDigest.getInstance("SHA-256").digest(file.readBytes())
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            SceneCaptureDescriptor(
                sessionId = sessionId,
                templateId = pkg.templateId,
                templateVersion = pkg.version,
                sceneId = scene.id,
                localVideoPath = file.absolutePath,
                sha256 = sourceSha,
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
            rawResponses = responses,
            captures = captures,
            outputDir = tempFolder.newFolder("beauty-render-output"),
            rotationDbFile = tempFolder.newFile("beauty-rotation.db")
        )
        assertEquals(listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
        assertEquals(captures.map { it.localVideoPath }, assembled.renderRequest.captures.map { it.file.absolutePath })
        assertEquals(captures.map { it.sha256 }, assembled.renderRequest.captures.map { it.expectedSha256 })
        val merchantPayload = assembled.jobJson.getJSONObject("merchant_payload")
        assertEquals("Studio Kandi", merchantPayload.getString("salon"))
        assertEquals("Kandi", merchantPayload.getString("ville"))
        assertEquals("+229 01 00 00 00", merchantPayload.getString("contact"))
        assertEquals("", merchantPayload.getString("prix"))
        assertFalse(merchantPayload.has("service"))
        assertFalse(merchantPayload.has("demonstration"))
        assertEquals(4, pkg.renderPlan.scenes.sumOf { it.shots.size })
        assertEquals(responses, assembled.renderRequest.responses)
    }

    @Test
    fun beautyFormKeepsOnlySalonCityContactAndOptionalPriceAndDoesNotPreselectB1() {
        val v17 = File(assetsRoot(), "mockup/v17")
        val parcours = File(v17, "parcours/parcours.js").readText()
        val bridge = File(v17, "android-v17-bridge.js").readText()
        val suite = File(v17, "suite/questions-v10.js").readText()
        val page = File(v17, "parcours/index.html").readText()
        assertTrue(page.contains("id=\"cards\""))
        assertTrue(parcours.contains("formats-beaute"))
        assertTrue(parcours.contains("specialites"))
        assertTrue(parcours.contains("coiffeur"))
        assertTrue(parcours.contains("coiffeuse"))
        assertTrue(parcours.contains("estheticienne"))
        assertTrue(parcours.contains("b1"))
        assertTrue(parcours.contains("b2"))
        assertTrue(parcours.contains("b4"))
        assertTrue(bridge.contains("FORM_INPUT_ALIASES"))
        assertTrue(bridge.contains("salon: 'q-nom'"))
        assertTrue(bridge.contains("ville: 'q-quartier'"))
        assertTrue(bridge.contains("contact: 'q-whatsapp'"))
        assertTrue(bridge.contains("BEAUTE-\${beauty}-\${tier}"))
        assertTrue(bridge.contains("vitrine:scene-action"))
        assertTrue(suite.contains("\"b1\""))
        assertTrue(suite.contains("\"b2\""))
        assertTrue(suite.contains("\"b4\""))
        listOf("q-nom", "q-quartier", "q-whatsapp", "q-prix").forEach { id ->
            assertTrue("V17 beauty form question missing: $id", suite.contains("\"$id\""))
        }
        assertFalse("the V17 route must not silently preselect a beauty card", parcours.contains("selectedFormat='b1'"))
    }
    @Test
    fun existingSequentialCaptureProgressionAcceptsFourBeautyScenesInOrder() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        for (index in 0..3) {
            assertTrue(progression.canOpenSceneCamera(index))
            progression.onRecordingCompleted(
                CapturedSceneTake(
                    sceneIndex = index,
                    sceneId = "S${index + 1}",
                    filePath = "/tmp/beauty-scene-${index + 1}.mp4",
                    durationUs = 1_000_000L,
                    width = 720,
                    height = 1280,
                    rotation = 0,
                    audioPresent = true,
                    sha256 = "beauty-fixture-$index",
                    source = CaptureSource.TECHNICAL_FIXTURE,
                    validatedByMerchant = false,
                    recordedAtEpochMs = index.toLong()
                )
            )
            progression.acceptScene(index)
        }
        assertTrue(progression.isAllScenesValidated())
    }

    @Test
    fun eachApprovedBeautyRouteResolvesFourSpecialtyImagesAndMappedGuideAudio() {
        val root = File(assetsRoot(), "mockup/v17/scenes")
        val specialties = listOf("coiffeur", "coiffeuse", "estheticienne")
        val formats = listOf("b1", "b2", "b4")
        val videoPaths = mutableListOf<String>()
        for (specialty in specialties) for (format in formats) {
            for (scene in 1..4) {
                val tier = when {
                    format == "b1" -> "T1"
                    format == "b2" && specialty == "coiffeur" && scene == 3 -> "T1"
                    else -> "T2"
                }
                val video = "assets/video/scenes/coiffure_beaute/$specialty/$tier/S$scene.mp4"
                val poster = video.removeSuffix(".mp4") + ".jpg"
                val bank = when {
                    format == "b4" -> "commun"
                    format == "b1" && specialty == "estheticienne" -> "estheticienne"
                    else -> "coiffeur"
                }
                val audioStem = if (format == "b4") "b4-commun" else "$format-$bank"
                val audioSuffix = if (format == "b4") "-guide-v2.mp3" else "-guide.mp3"
                val audio = "assets/audio/$audioStem-scene$scene$audioSuffix"
                assertTrue("Missing V17 example video $video", File(root, video).isFile)
                assertTrue("Missing V17 poster $poster", File(root, poster).isFile)
                assertTrue("Missing V17 guide audio $audio", File(root, audio).isFile)
                videoPaths += video
            }
        }
        assertEquals("each specialty/template route declares four videos", 36, videoPaths.size)
    }
    @Test
    fun referenceArtRemainsTheExactValidatedBeautyScreenImage() {
        val root = File(assetsRoot(), "mockup/v17")
        val js = File(root, "parcours/parcours.js").readText()
        listOf("specialty-coiffeur.webp", "specialty-coiffeuse.webp", "specialty-esth.webp").forEach { name ->
            val image = File(root, "parcours/assets/$name")
            assertTrue("V17 specialty image is missing: $name", image.isFile && image.length() > 0L)
            assertTrue("V17 specialty image is not routed by parcours.js: $name", js.contains(name))
        }
        listOf("beauty-1.webp", "beauty-2.webp", "beauty-3.webp").forEach { name ->
            assertTrue("V17 beauty presentation image is missing: $name", File(root, "parcours/assets/$name").isFile)
            assertTrue(js.contains(name))
        }
        assertTrue(js.contains("Coiffeur"))
        assertTrue(js.contains("Coiffeuse"))
        assertTrue(js.contains("Esthéticienne"))
    }
    @Test
    fun officialBeautyScreensUseReferenceArtAndVisibleT3KeepsTechnicalB4Route() {
        val root = File(assetsRoot(), "mockup/v17")
        val html = File(root, "parcours/index.html").readText()
        val js = File(root, "parcours/parcours.js").readText()
        val bridge = File(root, "android-v17-bridge.js").readText()
        assertTrue(html.contains("id=\"banner\""))
        assertTrue(html.contains("id=\"cards\""))
        listOf("coiffeur", "coiffeuse", "estheticienne").forEach { assertTrue(js.contains(it)) }
        listOf("b1", "b2", "b4").forEach { assertTrue(js.contains("id:'$it'")) }
        assertTrue(js.contains("specialty-coiffeur.webp"))
        assertTrue(js.contains("specialty-coiffeuse.webp"))
        assertTrue(js.contains("specialty-esth.webp"))
        assertTrue(bridge.contains("BEAUTE-\${beauty}-\${tier}"))
        assertTrue(bridge.contains("formats-beaute"))
        assertTrue(File(root, "scenes/donnees-scenes.js").readText().contains("b4|commun"))
    }
    @Test
    fun officialWebFlowUsesNativeCaptureAndRoutesBeautyT1ToUniversalMontage() {
        val root = File(assetsRoot(), "mockup/v17")
        val parcours = File(root, "parcours/parcours.js").readText()
        val bridge = File(root, "android-v17-bridge.js").readText()
        val guide = File(root, "scenes/guide.js").readText()
        val mainActivity = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        assertTrue(parcours.contains("formats-beaute"))
        assertTrue(parcours.contains("b1"))
        assertTrue(bridge.contains("selectedTemplateId"))
        assertTrue(bridge.contains("BEAUTE-\${beauty}-\${tier}"))
        assertTrue(bridge.contains("camera.open"))
        assertTrue(bridge.contains("vitrine:scene-action"))
        assertTrue(guide.contains("openSceneCamera") || bridge.contains("openSceneCamera"))
        assertTrue(mainActivity.contains("openSceneCamera(sceneIndex)"))
        assertTrue(mainActivity.contains("engine.renderPackage("))
        assertTrue(mainActivity.contains("setBeautyCaptureComplete()"))
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly(TemplateCatalogue.BEAUTY_COIFFEUR_T1))
    }
}
