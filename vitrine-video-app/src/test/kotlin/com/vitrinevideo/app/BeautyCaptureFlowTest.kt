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
    fun beautyT1CameraSentenceNamesTheServiceTypedByTheMerchant() {
        val template = "Filme tes mains pendant la prestation : {prestation}."
        fun fill(answers: Map<String, String>) =
            MockupResponseMapper.fillGuideSentence(template, answers, TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        assertEquals("Filme tes mains pendant la prestation : Coupe homme.", fill(mapOf("prestation" to " Coupe homme ")))
        assertEquals("Filme tes mains pendant la prestation : Tresses.", fill(mapOf("produit" to "Tresses")))
        assertEquals("Filme tes mains pendant la prestation : ton travail.", fill(emptyMap()))
        assertEquals("Reste stable.", MockupResponseMapper.fillGuideSentence("Reste stable.", emptyMap(), "BEAUTE-T2"))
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
    fun beautyT4PackageLoadsWithFourScenesRequiredPriceAndSharedNonDuplicatedMusic() {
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
        assertEquals(setOf("salon", "ville", "contact", "prix"), loaded.formSpec.requiredKeys())
        val normalized = MockupResponseMapper.normalizeRawResponses(
            mapOf("salon" to "Atelier", "ville" to "Kandi", "contact" to "+229 01 00 00 00", "prix" to "5 000 FCFA"),
            TemplateCatalogue.BEAUTY_COIFFEUR_T4
        )
        val validated = TemplateJobAssembler.validateResponses(loaded, normalized)
        assertEquals("5 000 FCFA", validated["prix"])
        assertTrue(runCatching { TemplateJobAssembler.validateResponses(loaded, normalized + ("prix" to "")) }.isFailure)
        assertEquals(setOf("salon", "ville", "contact", "prix"), validated.keys)
        assertTrue(loaded.manifest.files.none { it.relativePath.startsWith("music/") })
    }

    @Test
    fun beautyT2MapperEmitsOnlyFourAnswersAndNeverInventsAPrice() {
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
    fun beautyFormatSelectionContinuesTheSingleCreation() {
        val manager = SessionLifecycleManager(tempFolder.newFolder("beauty-session-lifecycle"))
        manager.initialize()
        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        val firstCreationId = manager.creationId
        manager.updateResponses(mapOf("salon" to "Ancien salon", "ville" to "Kandi", "contact" to "+229 01 00 00 00"))

        // Touching the same card again continues the same creation.
        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        assertEquals(firstCreationId, manager.creationId)
        assertEquals("Ancien salon", manager.responses["salon"])

        // Another specialty: new scenes, and the answers already written stay in the form.
        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUSE_T1)
        assertTrue(firstCreationId != manager.creationId)
        assertEquals("Ancien salon", manager.responses["salon"])
        assertTrue(manager.progression.allValidatedTakes().isEmpty())
    }

    @Test
    fun beautyT1MapsOnlyTheFiveOfficialContractKeysWithoutInventingValues() {
        val sharedForm = linkedMapOf(
            "nom" to "Studio",
            "prix" to "",
            "quartier" to "Kandi",
            "whatsapp" to "+229 01 00 00 00",
            "produit" to "Tresses africaines"
        )
        val expected = linkedMapOf(
            "salon" to "Studio",
            "prestation" to "Tresses africaines",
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
            "salon" to "Atelier", "prestation" to "Tresses africaines", "ville" to "Kandi", "contact" to "+229 01 00 00 00", "prix" to ""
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
                "produit" to "Tresses africaines",
                "quartier" to "Kandi",
                "whatsapp" to "+229 01 00 00 00",
                "prix" to "5 000 FCFA",
                "service" to "legacy value",
                "demonstration" to "legacy value"
            ),
            TemplateCatalogue.BEAUTY_COIFFEUR_T1
        )
        val validated = TemplateJobAssembler.validateResponses(pkg, normalized)
        assertEquals(setOf("salon", "prestation", "ville", "contact", "prix"), validated.keys)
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
            "produit":"Tresses africaines",
            "quartier":"Kandi",
            "whatsapp":"+229 01 00 00 00",
            "prix":"5 000 FCFA"
        }""".trimIndent()
        val responses = MockupResponseMapper.parseFromWebJson(formAnswers, TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        assertEquals(setOf("salon", "prestation", "ville", "contact", "prix"), responses.keys)
        assertEquals("Studio Kandi", responses["salon"])
        assertEquals("Tresses africaines", responses["prestation"])
        assertEquals("Kandi", responses["ville"])
        assertEquals("+229 01 00 00 00", responses["contact"])
        assertEquals("5 000 FCFA", responses["prix"])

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
        assertEquals("5 000 FCFA", merchantPayload.getString("prix"))
        assertEquals("Tresses africaines", merchantPayload.getString("prestation"))
        assertFalse(merchantPayload.has("service"))
        assertFalse(merchantPayload.has("demonstration"))
        assertEquals(4, pkg.renderPlan.scenes.sumOf { it.shots.size })
        assertEquals(responses, assembled.renderRequest.responses)
    }

    @Test
    fun beautyFormKeepsOnlySalonCityContactAndOptionalPriceAndDoesNotPreselectB1() {
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        val hostCss = File(assetsRoot(), "mockup/android-host.css").readText()
        assertTrue(html.contains("localStorage.getItem(\"vitrine-language\")"))
        assertTrue(html.contains("localStorage.setItem(\"vitrine-language\", state.lang)"))
        assertTrue(html.contains("const state = { lang: (() =>"))
        assertFalse(html.contains("state.format = \"b1\";state.selectedFormat=\"b1\""))
        assertTrue(html.contains("{id:\"q-nom\",fr:\"Quel est le nom de ton salon ou de ton activité ?\""))
        assertFalse(html.contains("{id:\"q-produit\",fr:\"Quelle prestation veux-tu présenter dans ta vidéo ?\""))
        assertTrue(html.contains("{id:\"q-quartier\",fr:\"Dans quelle ville se trouve ton salon ?\""))
        assertTrue(html.contains("{id:\"q-whatsapp\",fr:\"Quel est ton numéro WhatsApp ou téléphone ?\""))
        assertTrue(html.contains("{id:\"q-prix\",fr:\"Quel prix souhaites-tu afficher pour cette prestation ?\""))
        assertTrue(html.contains("state.format===\"b2\"?(fr?\"PRÉPARE TON SERVICE\""))
        assertTrue(html.contains("Comment s'appelle ton activité ?"))
        assertTrue(html.contains("Quel est ton numéro WhatsApp ou téléphone ?"))
        assertTrue(html.contains("À partir de combien coûtent vos services ?"))
        assertFalse(html.contains("q-contact-channel"))
        assertFalse(html.contains("q-contact-consent"))
        assertFalse(html.contains("q-prix-consent"))
        assertTrue(html.contains("Which city is your salon in?"))
        assertTrue(html.contains("What is your WhatsApp or phone number?"))
        assertTrue(html.contains("What price would you like to display for this service?"))
        assertTrue(html.contains("object-fit:contain;object-position:center"))
        assertTrue(html.contains("home-start-button:focus-visible"))
        assertTrue(hostCss.contains("#s-intro:not(.is-english) .home-start-group {\n  /* Keep the invisible hit target anchored to the full intro screen."))
        assertTrue(hostCss.contains("position: absolute !important;\n  inset: 0 !important;\n  z-index: 7 !important;"))
        assertTrue(hostCss.contains("background: #FFFFFF !important;\n  color: #F05B00 !important;"))
        assertTrue(hostCss.contains(".home-start-group .home-start-button .arrow"))
        assertTrue(bridge.contains("introNext.addEventListener(\"click\""))
        assertTrue(bridge.contains("window.__vitrineFlow.goTo(\"s-sector\", false)"))
        assertTrue(bridge.contains("notifyActiveScreen();"))
        assertTrue(bridge.contains("salon: val(\"q-nom\")"))
        assertTrue(bridge.contains("ville: val(\"q-quartier\")"))
        assertTrue(bridge.contains("contact: val(\"q-whatsapp\")"))
        assertTrue(bridge.contains("const formatsScreen = document.getElementById(\"s-formats\")"))
        assertTrue(bridge.contains(".beauty-hotspot[data-format]"))
        assertTrue(bridge.contains("BEAUTE-T1"))
        assertTrue(bridge.indexOf("activeTemplateFormat = fmt;") < bridge.indexOf("window.VitrineAndroid.onTemplateSelected(packageId)"))
        val beautyCollectorStart = bridge.indexOf("salon: val")
        val beautyCollectorEnd = bridge.indexOf("if (activeTemplateFormat ===", beautyCollectorStart)
        assertTrue(beautyCollectorStart >= 0 && beautyCollectorEnd > beautyCollectorStart)
        assertFalse(bridge.substring(beautyCollectorStart, beautyCollectorEnd).contains("service:"))
        assertFalse(bridge.substring(beautyCollectorStart, beautyCollectorEnd).contains("produit:"))
        assertFalse(bridge.substring(beautyCollectorStart, beautyCollectorEnd).contains("demonstration:"))
        val beautySelectionStart = bridge.indexOf("if (fmt.startsWith(\"b\"))")
        val beautySelectionEnd = bridge.indexOf("} else {", beautySelectionStart)
        assertTrue(beautySelectionStart >= 0 && beautySelectionEnd > beautySelectionStart)
        assertFalse(bridge.substring(beautySelectionStart, beautySelectionEnd).contains("getSavedResponsesJson"))
        assertTrue(hostCss.contains("object-fit: contain !important"))
        assertFalse(hostCss.contains("#s-intro .intro-reference-image {\n  display: none !important;"))
        assertTrue(hostCss.contains("--safe-top"))
        assertTrue(hostCss.contains("--safe-bottom"))
        assertTrue(hostCss.contains("--kb-bottom"))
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
        val root = File(assetsRoot(), "mockup/assets")
        val specialties = listOf("coiffeur", "coiffeuse", "estheticienne")
        val formats = listOf("b1", "b2", "b4")
        val imagePaths = mutableSetOf<String>()
        for (specialty in specialties) for (format in formats) {
            for (scene in 1..4) {
                val image = "images/$format-$specialty-scene$scene-portrait.webp"
                val audioStem = when (format) {
                    "b1" -> if (specialty == "estheticienne") "b1-estheticienne" else "b1-coiffeur"
                    "b2" -> "b2-coiffeur"
                    else -> "b4-commun"
                }
                val suffix = if (format == "b4") "-guide-v2.mp3" else "-guide.mp3"
                val audio = "audio/$audioStem-scene$scene$suffix"
                assertTrue("Missing $image", File(root, image).isFile)
                assertTrue("Missing $audio", File(root, audio).isFile)
                imagePaths += image
            }
        }
        assertEquals("each specialty/template route has four separate images", 36, imagePaths.size)
    }

    @Test
    fun referenceArtRemainsTheExactValidatedBeautyScreenImage() {
        val image = File(assetsRoot(), "mockup/assets/images/beauty-ui/ecran-des-presentation-gabarit-reference.png")
        assertTrue("Validated Beauty reference image is missing", image.isFile)
        val androidDerivative = File(assetsRoot(), "mockup/assets/images/beauty-ui/ecran-des-presentation-gabarit-android.png")
        assertTrue("Android-only derivative is missing", androidDerivative.isFile)
        val actualSha = MessageDigest.getInstance("SHA-256").digest(image.readBytes())
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        assertEquals("8da873fdd33eaf62c00658e86f9045cda3437399287862fd8e691bd8ace5191a", actualSha)
    }

    @Test
    fun officialBeautyScreensUseReferenceArtAndVisibleT3KeepsTechnicalB4Route() {
        val root = File(assetsRoot(), "mockup/assets")
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val referenceArt = listOf(
            "images/beauty-ui/specialty-coiffeur.png", "images/beauty-ui/specialty-coiffeuse.png",
            "images/beauty-ui/specialty-estheticienne.png", "images/beauty-ui/icon-specialty-banner.png", "images/beauty-ui/icon-coiffeur.png",
            "images/beauty-ui/icon-coiffeuse.png", "images/beauty-ui/icon-estheticienne.png",
            "images/beauty-ui/ecran-des-presentation-gabarit-android.png"
        )
        referenceArt.forEach {
            assertTrue("Missing reference crop $it", File(root, it).isFile)
            assertTrue("Reference crop is not rendered by the official screen: $it", html.contains(it))
        }
        listOf("Quelle est votre spécialité ?", "Choisissez votre activité pour voir", "Coiffeur", "Coiffeuse", "Esthéticienne", "Suivant").forEach {
            assertTrue("Missing final specialty-screen copy: $it", html.contains(it))
        }
        assertTrue(html.contains("id=\"beauty-reference-screen\""))
        assertTrue(html.contains("object-fit:contain"))
        assertTrue(html.contains("background:linear-gradient(180deg,#FD5D01 0%,#FD5D01 88%,#FD8D01 100%)"))
        assertTrue(html.contains("beauty-hotspot--t1"))
        assertTrue(html.contains("beauty-hotspot--t2"))
        assertTrue(html.contains("beauty-hotspot--t3"))
        listOf("aria-label=\"Vitrine simple\"", "aria-label=\"Avant / Après\"", "aria-label=\"Ma boutique &amp; mon service\"").forEach {
            assertTrue("Missing exact Beauty title: $it", html.contains(it))
        }
        assertTrue(html.contains("data-format=\"b1\""))
        assertTrue(html.contains("data-format=\"b2\""))
        assertTrue(html.contains("data-format=\"b4\""))
        assertTrue(html.contains("state.specialty=card.dataset.specialty"))
        assertTrue(html.contains("flow.specialty=state.specialty"))
    }

    @Test
    fun officialWebFlowUsesNativeCaptureAndRoutesBeautyT1ToUniversalMontage() {
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        val hostCss = File(assetsRoot(), "mockup/android-host.css").readText()
        val mainActivity = File(assetsRoot(), "../kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        assertTrue(html.contains("id=\"s-specialty\""))
        assertFalse(html.contains("class=\"beauty-specialty is-selected\""))
        assertTrue(html.contains("id=\"specialty-next\" type=\"button\" disabled"))
        assertTrue(html.contains("sector: null, specialty: null, format: null, selectedFormat: null"))
        assertTrue(html.contains("next.disabled=!Boolean(state.specialty)"))
        assertTrue(hostCss.contains("#s-formats .format-card:not(.is-selected)"))
        assertTrue(hostCss.contains("background-color: #FFF9F6 !important"))
        assertTrue(hostCss.contains("border-color: transparent !important"))
        listOf("coiffeur", "coiffeuse", "estheticienne").forEach { assertTrue(html.contains("data-specialty=\"$it\"")) }
        assertTrue(html.contains("data-format=\"b1\""))
        assertTrue(html.contains("data-format=\"b2\""))
        assertTrue(html.contains("data-format=\"b4\""))
        assertTrue(html.contains("b1-estheticienne"))
        assertTrue(html.contains("b1-coiffeur"))
        assertTrue(html.contains("b2-coiffeur"))
        assertTrue(html.contains("b4-commun"))
        assertTrue(bridge.contains("sector !== \"beaute\""))
        assertTrue(bridge.contains("window.VitrineAndroid.openSceneCamera(sceneIdx)"))
        assertTrue(bridge.contains("BEAUTE-T1"))
        assertTrue(mainActivity.contains("TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)"))
        assertTrue(mainActivity.contains("setBeautyCaptureComplete()"))
        assertTrue(mainActivity.contains("openSceneCamera(sceneIndex)"))
        assertTrue(mainActivity.contains("launchRealMontageRender()"))
        assertTrue(mainActivity.contains("engine.renderPackage("))
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly(TemplateCatalogue.BEAUTY_COIFFEUR_T1))
    }
}
