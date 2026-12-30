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
import com.vitrinevideo.engine.form.TemplateFormValidationException
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Beauty routing : les neuf identités Beauty (T1/T2/T4) sont associées à leurs
 * packages sources partagés et suivent le parcours de montage natif complet.
 * V20 — aucune identité Beauty n'est capture-only : toutes utilisent
 * `launchRealMontageRender()` après acceptation de la scène 4.
 */
class BeautyCaptureFlowTest {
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

    @Test
    fun beautyT1ResolvesToOneSharedPackageAndT2T4FollowTheSameRenderFlow() {
        val expected = setOf(
            "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUR-T4",
            "BEAUTE-COIFFEUSE-T1", "BEAUTE-COIFFEUSE-T2", "BEAUTE-COIFFEUSE-T4",
            "BEAUTE-ESTHETICIENNE-T1", "BEAUTE-ESTHETICIENNE-T2", "BEAUTE-ESTHETICIENNE-T4"
        )
        assertEquals(expected, TemplateCatalogue.BEAUTY_IDS)
        expected.forEach { assertTrue(TemplateCatalogue.isSupported(it)) }
        // Matrice officielle des packages sources V18.9 (copy-call).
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
        // Invariant A — les neuf identités Beauty sont associées à leurs packages sources.
        beautySources.forEach { (beautyId, expectedPath) ->
            assertEquals("L'asset de $beautyId correspond à la matrice officielle",
                expectedPath, com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(beautyId))
        }
        // Invariant B — autorisation du rendu : V20, aucune identité Beauty n'est
        // capture-only. T2/T4 suivent le même parcours natif de montage que T1 :
        // acceptation de la scène 4 puis `launchRealMontageRender()`. Le catalogue
        // capture-only ne contient plus aucune identité Beauty.
        TemplateCatalogue.BEAUTY_IDS.forEach {
            assertFalse("Aucune identité Beauty n'est capture-only (V20)",
                TemplateCatalogue.isBeautyCaptureOnly(it))
        }
        assertFalse("Le catalogue capture-only ne contient aucune identité Beauty",
            TemplateCatalogue.BEAUTY_CAPTURE_ONLY_IDS.any { TemplateCatalogue.BEAUTY_IDS.contains(it) })
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-COIFFEUR-T3"))
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-ESTHETICIENNE-T3"))
    }

    @Test
    fun explicitBeautyFormatSelectionStartsFreshEvenWhenTheSameTemplateWasPreviouslyUsed() {
        val manager = SessionLifecycleManager(tempFolder.newFolder("beauty-session-lifecycle"))
        manager.initialize()
        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        val previousCreationId = manager.creationId
        manager.updateResponses(mapOf("salon" to "Ancien salon", "service" to "Ancienne prestation"))

        manager.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1)

        assertEquals(TemplateCatalogue.BEAUTY_COIFFEUR_T1, manager.templateId)
        assertTrue(previousCreationId != manager.creationId)
        assertTrue(manager.responses.isEmpty())
    }

    @Test
    fun beautyT1MapsSharedFormAliasesToTheFiveOfficialContractKeysWithoutInventingValues() {
        // Convention active V18.9 : les cinq réponses utilisateur (salon/service/ville/
        // contact/prix) alimentent les cinq clés canoniques du package source.
        // T1/T2 : produit ; T4 : offre. Aucune sixième clé, aucune valeur inventée.
        val userAnswers = linkedMapOf(
            "salon" to "Studio",
            "service" to "Tresses",
            "ville" to "Kandi",
            "contact" to "+229 01 00 00 00",
            "prix" to ""
        )
        val expectedT1 = linkedMapOf(
            "nom" to "Studio",
            "produit" to "Tresses",
            "quartier" to "Kandi",
            "whatsapp" to "+229 01 00 00 00",
            "prix" to ""
        )
        listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T1,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T1,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1
        ).forEach { id ->
            assertEquals(expectedT1, MockupResponseMapper.parseFromWebJson(JSONObject(userAnswers).toString(), id))
        }
        // T4 : la prestation aboutit à `offre`, jamais `produit`.
        val expectedT4 = linkedMapOf(
            "nom" to "Studio",
            "offre" to "Tresses",
            "quartier" to "Kandi",
            "whatsapp" to "+229 01 00 00 00",
            "prix" to ""
        )
        assertEquals(expectedT4,
            MockupResponseMapper.parseFromWebJson(JSONObject(userAnswers).toString(), TemplateCatalogue.BEAUTY_COIFFEUSE_T4))

        // Une réponse déjà exprimée dans les clés canoniques reste inchangée.
        val alreadyCanonical = linkedMapOf("nom" to "Atelier", "produit" to "Soin", "prix" to "")
        assertEquals(alreadyCanonical, MockupResponseMapper.normalizeRawResponses(alreadyCanonical, TemplateCatalogue.BEAUTY_COIFFEUR_T1))
        // Cas de vérification des valeurs vides lorsque les champs sont autorisés à être vides.
        assertEquals(
            mapOf("nom" to "Atelier", "produit" to "Soin", "prix" to ""),
            MockupResponseMapper.normalizeRawResponses(
                mapOf("salon" to "Atelier", "service" to "Soin", "prix" to ""),
                TemplateCatalogue.BEAUTY_COIFFEUR_T1
            )
        )
        assertEquals(
            "Prestation explicite",
            MockupResponseMapper.normalizeRawResponses(
                mapOf("service" to "Prestation explicite", "ville" to "Abomey"),
                TemplateCatalogue.BEAUTY_COIFFEUR_T1
            )["produit"]
        )
    }

    @Test
    fun demonstrationCompatibilityAliasReachesServiceThroughPackageValidationWithoutAnExtraField() {
        // Parcours actif V18.9 : package partagé RESTAURATION-T2.
        // `demonstration` est un alias de saisie historique pour q-accroche : il ne
        // devient jamais une prestation. La prestation réelle provient de q-produit,
        // et la clé `service` alimente la clé source `produit` (T1/T2) ou `offre` (T4).
        val pkgFile = File(assetsRoot(), "packages/RESTAURATION-T2-1.0.0.zip")
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-alias-package"), musicLibraryRoot())
        }
        // 1. Jeu complet de cinq réponses utilisateur valides.
        val fiveAnswers = mapOf(
            "salon" to "Studio",
            "service" to "Tresses",
            "ville" to "Cotonou",
            "contact" to "+229 01 97 00 00 00",
            "prix" to "12 000 FCFA"
        )
        val aliasOnly = MockupResponseMapper.normalizeRawResponses(fiveAnswers, TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        // 2. Les clés canoniques obtenues sont les cinq clés du package source.
        assertEquals(setOf("nom", "produit", "quartier", "whatsapp", "prix"), aliasOnly.keys)
        // 3. La prestation réelle provient de q-produit (clé `service` du formulaire).
        val validatedAlias = TemplateJobAssembler.validateResponses(pkg, aliasOnly)
        assertEquals("Tresses", validatedAlias["produit"])
        assertEquals("Studio", validatedAlias["nom"])
        assertEquals("Cotonou", validatedAlias["quartier"])
        assertEquals("+229 01 97 00 00 00", validatedAlias["whatsapp"])
        assertEquals("12 000 FCFA", validatedAlias["prix"])
        // Le champ facultatif accroche est normalisé vide, jamais inventé.
        assertEquals("", validatedAlias["accroche"])
        assertFalse("demonstration ne devient jamais une prestation", validatedAlias.containsKey("demonstration"))

        // 4. `demonstration` n'alimente jamais la prestation : le mapper ne le
        // transforme pas en clé source, et le validateur rejette la clé inconnue.
        val withDemonstration = MockupResponseMapper.normalizeRawResponses(
            fiveAnswers + mapOf("demonstration" to "Ancienne valeur"),
            TemplateCatalogue.BEAUTY_COIFFEUR_T1
        )
        assertFalse("demonstration n'alimente pas la clé source produit",
            withDemonstration.containsKey("produit") && withDemonstration["produit"] == "Ancienne valeur")
        try {
            TemplateJobAssembler.validateResponses(pkg, withDemonstration)
            fail("demonstration doit être rejeté par le validateur (clé inconnue)")
        } catch (e: TemplateFormValidationException) {
            assertEquals("Le rejet de demonstration est UNKNOWN_RESPONSE_KEY",
                "UNKNOWN_RESPONSE_KEY", e.code)
        }

        // 5. Une réponse inconnue n'est pas acceptée silencieusement par le validateur.
        val unknownKey = MockupResponseMapper.normalizeRawResponses(
            fiveAnswers + mapOf("inconnu" to "Valeur technique"),
            TemplateCatalogue.BEAUTY_COIFFEUR_T1
        )
        try {
            TemplateJobAssembler.validateResponses(pkg, unknownKey)
            fail("Une clé de réponse inconnue doit être rejetée par le validateur")
        } catch (e: TemplateFormValidationException) {
            assertEquals("Le rejet d'une clé inconnue est UNKNOWN_RESPONSE_KEY",
                "UNKNOWN_RESPONSE_KEY", e.code)
        }
    }

    @Test
    fun beautyT1FormAnswersAssembleThroughTheSharedPackageAndUniversalRenderJob() {
        // Parcours actif V18.9 : le mapping de session Beauty T1 utilise le vrai
        // package source RESTAURATION-T2-1.0.0 (matrice copy-call officielle).
        val pkgFile = File(assetsRoot(), "packages/RESTAURATION-T2-1.0.0.zip")
        val pkg = FileInputStream(pkgFile).use {
            TemplatePackageLoader.importZipStream(it, tempFolder.newFolder("beauty-t1-package"), musicLibraryRoot())
        }
        // Cinq réponses Beauté → clés canoniques du package source.
        val formAnswers = """{
            "salon":"Studio Kandi",
            "service":"Nattes collées",
            "ville":"Kandi",
            "contact":"+229 01 22 33 44",
            "prix":"12 000 FCFA"
        }""".trimIndent()
        val responses = MockupResponseMapper.parseFromWebJson(formAnswers, TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        assertEquals(setOf("nom", "produit", "quartier", "whatsapp", "prix"), responses.keys)
        assertEquals("Studio Kandi", responses["nom"])
        assertEquals("Nattes collées", responses["produit"])
        assertEquals("Kandi", responses["quartier"])
        assertEquals("+229 01 22 33 44", responses["whatsapp"])
        assertEquals("12 000 FCFA", responses["prix"])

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
        // Le payload marchand contient les clés canoniques du package source.
        assertEquals("Studio Kandi", merchantPayload.getString("nom"))
        assertEquals("Nattes collées", merchantPayload.getString("produit"))
        assertEquals("Kandi", merchantPayload.getString("quartier"))
        assertEquals("+229 01 22 33 44", merchantPayload.getString("whatsapp"))
        assertEquals("12 000 FCFA", merchantPayload.getString("prix"))
        assertFalse(merchantPayload.has("demonstration"))
        // Quatre scènes réelles du package partagé, chacune avec ses plans.
        assertEquals("Quatre scènes dans le package partagé RESTAURATION-T2",
            4, pkg.renderPlan.scenes.size)
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        // Le package source RESTAURATION-T2 possède un champ facultatif `accroche` :
        // le moteur normalise le résultat avec accroche="" ; aucune valeur n'est inventée.
        // La référence attendue est le résultat réel du validateur (six clés normalisées).
        val expectedNormalized = TemplateJobAssembler.validateResponses(pkg, responses)
        assertEquals("Les cinq valeurs utilisateur sont conservées exactement",
            "Studio Kandi", expectedNormalized["nom"])
        assertEquals("Nattes collées", expectedNormalized["produit"])
        assertEquals("Kandi", expectedNormalized["quartier"])
        assertEquals("+229 01 22 33 44", expectedNormalized["whatsapp"])
        assertEquals("12 000 FCFA", expectedNormalized["prix"])
        assertEquals("Le champ facultatif accroche est normalisé vide", "", expectedNormalized["accroche"])
        assertEquals("Le RenderRequest correspond exactement aux réponses normalisées du validateur",
            expectedNormalized, assembled.renderRequest.responses)
    }

    @Test
    fun beautyFormKeepsOnlySalonAndServiceRequiredAndDoesNotPreselectB1() {
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        val hostCss = File(assetsRoot(), "mockup/android-host.css").readText()
        assertTrue(html.contains("const state = { lang: \"fr\", sector: null, specialty: null, format: null, selectedFormat: null"))
        assertFalse(html.contains("state.format = \"b1\";state.selectedFormat=\"b1\""))
        assertTrue(html.contains("{id:\"q-nom\",fr:\"Quel est le nom de ton salon ou de ton activité ?\""))
        assertTrue(html.contains("{id:\"q-produit\",fr:\"Quelle prestation veux-tu présenter dans ta vidéo ?\""))
        assertTrue(html.contains("id:\"q-quartier\",fr:\"Dans quelle ville se trouve ton salon ?\",en:\"Dans quelle ville se trouve ton salon ?\",placeholder:\"Cotonou\",required:false"))
        assertTrue(html.contains("id:\"q-whatsapp\",fr:\"Quel est ton numéro WhatsApp ou téléphone ?\",en:\"Quel est ton numéro WhatsApp ou téléphone ?\",placeholder:\"+229 XX XX XX XX\",required:false"))
        assertTrue(html.contains("id:\"q-prix\",fr:\"Quel prix souhaites-tu afficher pour cette prestation ?\",en:\"Quel prix souhaites-tu afficher pour cette prestation ?\",placeholder:\"À partir de 2 500 FCFA\",required:false"))
        assertTrue(bridge.contains("salon: val(\"q-nom\")"))
        assertTrue(bridge.contains("service: val(\"q-produit\")"))
        assertFalse(bridge.substring(bridge.indexOf("if ([\"b1\", \"b2\", \"b4\"]"), bridge.indexOf("if (activeTemplateFormat === \"t4\")")).contains("demonstration:"))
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
            "images/beauty-ui/ecran-des-presentation-gabarit-reference.png"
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
    fun officialWebFlowUsesNativeCaptureAndDoesNotLaunchBeautyMontage() {
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        val mainActivity = File(assetsRoot(), "../kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        assertTrue(html.contains("id=\"s-specialty\""))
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
        assertTrue(bridge.contains("BEAUTE-\${String(window.__vitrineFlow"))
        // V20 — le routage Beauty T2/T4 ne passe plus par le pont capture-only :
        // acceptation de la scène 4 → montage natif direct.
        assertFalse("Le routage capture-only est retiré de MainActivity",
            mainActivity.contains("TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)"))
        assertFalse("Le pont setBeautyCaptureComplete n'est plus appelé pour T2/T4",
            mainActivity.contains("setBeautyCaptureComplete()"))
        assertTrue(mainActivity.contains("openSceneCamera(sceneIndex)"))
    }
}
