package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SceneSpec
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.interpreter.TransitionType
import com.vitrinevideo.engine.motion.MotionFamily
import com.vitrinevideo.engine.motion.MotionProfile
import com.vitrinevideo.engine.motion.MotionProfileParser
import com.vitrinevideo.engine.motion.MotionProfileStore
import com.vitrinevideo.engine.motion.MotionRegistry
import com.vitrinevideo.engine.motion.MotionShaderMapping
import com.vitrinevideo.engine.motion.MotionTransition
import com.vitrinevideo.engine.motion.PerformanceClass
import com.vitrinevideo.engine.motion.PriceBadge
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Motion Design global : résolution déterministe profil × RenderPlan réel.
 * Inclut la correction G1 (RESTAURATION-T2 rend ses six transitions déclarées)
 * et la couverture des neuf packages livrés avec leurs profils additifs.
 */
class MotionRegistryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun syntheticPlan(
        templateId: String = "COMMERCE-T1",
        totalFrames: Int = 900,
        transitions: List<TransitionSpec> = emptyList()
    ): RenderPlan = RenderPlan(
        templateId = templateId,
        version = "1.0.0",
        fps = 30,
        width = 720,
        height = 1280,
        totalFrames = totalFrames,
        scenes = listOf(
            SceneSpec("S1", 0, totalFrames, shots = listOf(CutSegmentSpec("P1", "S1", 0, totalFrames, 0, totalFrames)))
        ),
        transitions = transitions,
        textOverlay = null,
        colorMode = "source_native",
        audioProfileId = "test-motion",
        requiredCapabilities = emptySet(),
        unknownCapabilities = emptyList()
    )

    private fun profileOf(packageId: String, vararg transitions: MotionTransition) = MotionProfile(
        packageId = packageId,
        priceBadge = PriceBadge(enabled = true),
        transitions = transitions.toList()
    )

    @Test
    fun nullOrMismatchedProfileResolvesToNull() {
        val plan = syntheticPlan()
        assertNull(MotionRegistry.resolve(null, plan))
        assertNull(MotionRegistry.resolve(profileOf("COMMERCE-T9"), plan))
    }

    @Test
    fun planWindowIsAuthoritativeOverProfileWindow() {
        val plan = syntheticPlan(
            transitions = listOf(
                TransitionSpec(startFrame = 174, durationFrames = 12, type = TransitionType.BANDE_OBLIQUE_RECUL, motifId = "A")
            )
        )
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "t", family = MotionFamily.DIAGONAL_WIPE, contractMotif = "A", startFrame = 0, endFrameExclusive = 13)
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        val transition = resolved.transitions[0]
        assertEquals("plan", transition.windowSource)
        assertEquals(174, transition.startFrame)
        assertEquals(186, transition.endFrameExclusive)
    }

    @Test
    fun explicitWindowOffRealJointIsRejected() {
        // Ordre §3 : un simple clamp [0, totalFrames] ne suffit pas — la fenêtre
        // candidate doit débuter sur un joint réel du plan (scène unique [0,900]
        // du plan synthétique : joint en 0 uniquement).
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "t", family = MotionFamily.ZOOM_RADIAL, startFrame = 850, endFrameExclusive = 1200)
        )
        val resolved = MotionRegistry.resolve(profile, syntheticPlan())!!
        val transition = resolved.transitions[0]
        assertEquals("none", transition.windowSource)
        assertEquals(-1, transition.startFrame)
        assertEquals("profile_window_not_on_real_joint", transition.note)
        assertTrue(!transition.supportedNow)
    }

    @Test
    fun explicitWindowOnSceneJointIsAcceptedWithinScene() {
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "zoom", family = MotionFamily.ZOOM_RADIAL, startFrame = 0, endFrameExclusive = 18)
        )
        val resolved = MotionRegistry.resolve(profile, syntheticPlan())!!
        val transition = resolved.transitions[0]
        assertEquals("profile_joint", transition.windowSource)
        assertEquals(0, transition.startFrame)
        assertEquals(18, transition.endFrameExclusive)
        assertTrue(transition.supportedNow)
        assertEquals(MotionFamily.ZOOM_RADIAL, transition.effectiveFamily)
        assertEquals("gl_motion_mode_zoom_radial_standard", transition.component)
    }

    @Test
    fun p2RadialBlurGatesToLightVariantBelowCeiling() {
        // Ordre §3/§8 : au plafond P1, RADIAL_BLUR déclaré P2 conserve son
        // identité visuelle en variante légère (5 taps) plutôt qu'une coupe
        // franche ; le repli nommé ne s'applique qu'aux familles sans variante.
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(
                id = "blur", family = MotionFamily.RADIAL_BLUR,
                startFrame = 100, endFrameExclusive = 120,
                performanceClass = PerformanceClass.P2, fallbackFamily = MotionFamily.SOFT_BLEND
            )
        )
        val plan = syntheticPlan()
        val gated = MotionRegistry.resolve(profile, plan, PerformanceClass.P1)!!.transitions[0]
        assertTrue(gated.gatedToFallback)
        assertEquals(MotionFamily.RADIAL_BLUR, gated.effectiveFamily)
        assertEquals("light", gated.variant)
        assertEquals("gl_motion_mode_radial_blur_light", gated.component)
        assertEquals("performance_gate_light_variant", gated.note)

        val allowed = MotionRegistry.resolve(profile, plan, PerformanceClass.P2)!!.transitions[0]
        assertTrue(!allowed.gatedToFallback)
        assertEquals(MotionFamily.RADIAL_BLUR, allowed.effectiveFamily)
        assertEquals("standard", allowed.variant)
        assertEquals("gl_motion_mode_radial_blur_standard", allowed.component)
    }

    @Test
    fun declaredOnlyTransitionIsMarkedWithoutPlanWindow() {
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "future", family = MotionFamily.SELECTIVE_COLOR)
        )
        val resolved = MotionRegistry.resolve(profile, syntheticPlan())!!
        val transition = resolved.transitions[0]
        assertEquals("none", transition.windowSource)
        assertEquals(-1, transition.startFrame)
        assertTrue(!transition.supportedNow)
        assertEquals("declared_only_no_plan_window", transition.note)
    }

    private fun deliveredProfile(packageId: String): MotionProfile {
        val file: File = TestAssetLocator.projectFile(
            "vitrine-video-app/src/main/assets/${MotionProfileStore.assetPath(packageId)}"
        )
        assertTrue("profil absent: ${file.path}", file.isFile)
        val profile = MotionProfileParser.parse(file.readText())
        assertNotNull("profil illisible: $packageId", profile)
        assertEquals(packageId, profile!!.packageId)
        return profile
    }

    private fun deliveredPlan(zipName: String, folder: String) =
        TemplatePackageLoader.importZip(
            TestAssetLocator.packageZip(zipName),
            tmp.newFolder(folder),
            TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        ).renderPlan

    @Test
    fun allNinePackagesResolveWithBadgeAndTransitions() {
        val zipByPackage = mapOf(
            "BEAUTE-T1" to "BEAUTE-T1-1.0.1.zip",
            "COMMERCE-T1" to "COMMERCE-T1-2.0.0.zip",
            "COMMERCE-T2" to "COMMERCE-T2-1.0.0.zip",
            "COMMERCE-T3" to "COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4" to "COMMERCE-T4-1.0.0.zip",
            "RESTAURATION-T1" to "RESTAURATION-T1-1.0.0.zip",
            "RESTAURATION-T2" to "RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3" to "RESTAURATION-T3-1.0.0.zip",
            "RESTAURATION-T5" to "RESTAURATION-T5-1.0.0.zip"
        )
        assertEquals(MotionRegistry.PACKAGE_IDS, zipByPackage.keys)
        zipByPackage.forEach { (packageId, zipName) ->
            val plan = deliveredPlan(zipName, "motion-$packageId")
            assertEquals("$packageId : templateId du plan", packageId, plan.templateId)
            val profile = deliveredProfile(packageId)
            val resolved = MotionRegistry.resolve(profile, plan)
            assertNotNull("$packageId : résolution nulle", resolved)
            assertTrue("$packageId : badge de prix activé", resolved!!.badgeEnabled)
            assertTrue("$packageId : transitions déclarées", resolved.transitions.isNotEmpty())
            assertTrue(
                "$packageId : aucune fenêtre hors film",
                resolved.transitions.all { it.startFrame in -1 until 900 && it.endFrameExclusive <= 900 }
            )
        }
    }

    @Test
    fun restaurationT2DeclaredTransitionsReachThePlan() {
        // Correction G1 : les six transition_moteur déclarées deviennent les
        // TransitionSpec du plan (auparavant ignorées au profit des motifs A-F).
        val plan = deliveredPlan("RESTAURATION-T2-1.0.0.zip", "motion-rt2-g1")
        val types = plan.transitions.map { it.type }
        assertEquals(
            listOf(
                TransitionType.BANDE_OBLIQUE_RECUL,
                TransitionType.CASE_VERS_PLEIN_CADRE,
                TransitionType.ECLAT_COLORE,
                TransitionType.LAMELLES_OUVERTURE,
                TransitionType.FENTE_HORIZONTALE,
                TransitionType.BALAYAGE_DIAGONAL
            ),
            types
        )
        assertTrue(plan.transitions.all { it.durationFrames > 0 && it.startFrame in 0 until 900 })
        assertEquals(0, plan.transitions.first().startFrame)
    }

    @Test
    fun restaurationT3ResolvesSeventeenEventsWithFinaleStrategy() {
        val plan = deliveredPlan("RESTAURATION-T3-1.0.0.zip", "motion-rt3")
        val profile = deliveredProfile("RESTAURATION-T3")
        val resolved = MotionRegistry.resolve(profile, plan)!!
        assertEquals(17, resolved.transitions.size)
        assertEquals("background_dim_never_black", resolved.finaleStrategy)
        val e01 = resolved.transitions.first { it.id.startsWith("E01") }
        val e11 = resolved.transitions.first { it.id.startsWith("E11") }
        val e13 = resolved.transitions.first { it.id.startsWith("E13") }
        assertEquals(MotionFamily.TILES, e01.effectiveFamily)
        assertEquals(0, e01.startFrame)
        assertEquals("gl_source_mode_18", e01.component)
        assertTrue(e01.supportedNow)
        assertEquals(MotionFamily.PANELS, e11.effectiveFamily)
        assertEquals(453, e11.startFrame)
        assertEquals("gl_source_mode_19", e11.component)
        // Ordre §3 : chaque événement avancé R-T3 est dessiné par le mode source
        // du contrat (E03 zoom mode 3, E06 couleur sélective mode 17, E12 masque
        // rotatif mode 12, E13 flou radial mode 13) — composant identifié.
        val e03 = resolved.transitions.first { it.id.startsWith("E03") }
        val e06 = resolved.transitions.first { it.id.startsWith("E06") }
        val e12 = resolved.transitions.first { it.id.startsWith("E12") }
        assertEquals("gl_source_mode_3", e03.component)
        assertEquals(MotionFamily.ZOOM_RADIAL, e03.effectiveFamily)
        assertEquals("gl_source_mode_17", e06.component)
        assertEquals(MotionFamily.SELECTIVE_COLOR, e06.effectiveFamily)
        assertEquals("gl_source_mode_12", e12.component)
        assertEquals(MotionFamily.ROTATING_MASK, e12.effectiveFamily)
        // E13 est déclarée P2 mais portée par la famille source du contrat
        // R4_RADIAL_BLUR : le plan fait autorité aux deux plafonds, le gating
        // ne supprime jamais un effet déclaré par le contrat protégé.
        assertEquals(MotionFamily.RADIAL_BLUR, e13.effectiveFamily)
        assertEquals("gl_source_mode_13", e13.component)
        assertTrue(e13.supportedNow)
        assertTrue(!e13.gatedToFallback)
        val allowed = MotionRegistry.resolve(profile, plan, PerformanceClass.P2)!!
        val e13Allowed = allowed.transitions.first { it.id.startsWith("E13") }
        assertEquals(MotionFamily.RADIAL_BLUR, e13Allowed.effectiveFamily)
        assertEquals("gl_source_mode_13", e13Allowed.component)
    }

    @Test
    fun commerceT1MotifsStillMapThroughHistoricalPath() {
        // Non-régression : sans transition_moteur déclaré, les motifs A-H de
        // COMMERCE-T1 continuent de produire leurs huit transitions historiques.
        val plan = deliveredPlan("COMMERCE-T1-2.0.0.zip", "motion-ct1-motifs")
        val motifs = plan.transitions.map { it.motifId }
        assertEquals(listOf("A", "B", "C", "D", "E", "F", "G", "H"), motifs)
    }

    @Test
    fun fourAdvancedFamiliesReceiveRealRenderingPathsOnEveryDeclaredJoint() {
        // Ordre fondateur §3 : ZOOM_RADIAL / RADIAL_BLUR / SELECTIVE_COLOR /
        // ROTATING_MASK déclarées dans un profil doivent aboutir à un
        // composant réel qui les dessine (mode source du contrat, type du plan
        // faisant autorité, ou mode motion 21–24), dans une fenêtre validée —
        // jamais à une simple présence JSON ou registre. Le message d'échec
        // dump les joints réels de chaque plan pour aligner les profils.
        val packages = listOf(
            "BEAUTE-T1" to "BEAUTE-T1-1.0.1.zip",
            "COMMERCE-T2" to "COMMERCE-T2-1.0.0.zip",
            "COMMERCE-T3" to "COMMERCE-T3-1.0.0.zip",
            "RESTAURATION-T1" to "RESTAURATION-T1-1.0.0.zip",
            "RESTAURATION-T3" to "RESTAURATION-T3-1.0.0.zip"
        )
        val advanced = setOf(
            MotionFamily.ZOOM_RADIAL, MotionFamily.RADIAL_BLUR,
            MotionFamily.SELECTIVE_COLOR, MotionFamily.ROTATING_MASK
        )
        val problems = StringBuilder()
        packages.forEach { (packageId, zipName) ->
            val plan = deliveredPlan(zipName, "motion-adv-$packageId")
            val profile = deliveredProfile(packageId)
            val resolved = MotionRegistry.resolve(profile, plan)!!
            val jointsDump = "scenes=${plan.scenes.map { it.startFrame }} transitions=" +
                plan.transitions.map {
                    "(${it.startFrame}+${it.durationFrames},${it.type},src='${it.sourceFamily}',motif='${it.motifId}')"
                }
            resolved.transitions
                .filter { it.declaredFamily in advanced }
                .forEach { t ->
                    val authoritative = t.component.startsWith("gl_plan_type") ||
                        t.component.startsWith("gl_source_mode")
                    val ok = t.supportedNow && t.component != "none" &&
                        (t.effectiveFamily == t.declaredFamily || authoritative)
                    if (!ok) {
                        problems.append(
                            "\n$packageId/${t.id}: declared=${t.declaredFamily} effective=${t.effectiveFamily} " +
                                "window=${t.windowSource}(${t.startFrame}..${t.endFrameExclusive}) " +
                                "component=${t.component} note=${t.note} supportedNow=${t.supportedNow} " +
                                "variant=${t.variant}\n  joints: $jointsDump"
                        )
                    }
                }
        }
        assertTrue("Familles avancées sans chemin de rendu réel:$problems", problems.isEmpty())
    }

    @Test
    fun realizingComponentsArePinnedPerPackage() {
        // Preuve §3 reproductible : chaque entrée avancée clé pointe vers le
        // composant qui la dessine réellement (mode motion inséré/estampillé,
        // ou géométrie du plan faisant autorité — jamais un no-op muet).
        fun resolvedEntry(packageId: String, zipName: String, entryId: String) =
            MotionRegistry.resolve(
                deliveredProfile(packageId),
                deliveredPlan(zipName, "motion-pin-$packageId-$entryId")
            )!!.transitions.first { it.id == entryId }

        val beauteZoom = resolvedEntry("BEAUTE-T1", "BEAUTE-T1-1.0.1.zip", "beaute_zoom_doux")
        assertEquals("gl_motion_mode_zoom_radial_standard", beauteZoom.component)
        assertEquals("profile_joint", beauteZoom.windowSource)
        assertTrue(beauteZoom.supportedNow)

        val beauteIris = resolvedEntry("BEAUTE-T1", "BEAUTE-T1-1.0.1.zip", "beaute_iris_vert")
        // L'iris radial approuvé du contrat BEAUTÉ fait autorité sur le joint ;
        // la déclaration ROTATING_MASK est supplantée et nommée, pas cachée.
        assertEquals("gl_plan_type:RADIAL_IRIS", beauteIris.component)
        assertEquals(MotionFamily.MASK_GEOMETRIC, beauteIris.effectiveFamily)
        assertEquals("plan", beauteIris.windowSource)
        assertTrue(beauteIris.supportedNow)

        val ct3Zoom = resolvedEntry("COMMERCE-T3", "COMMERCE-T3-1.0.0.zip", "ct3_zoom_produit")
        assertEquals("gl_plan_type:QUATRE_VOLETS", ct3Zoom.component)
        assertEquals(MotionFamily.MASK_GEOMETRIC, ct3Zoom.effectiveFamily)
        assertTrue(ct3Zoom.supportedNow)

        val rt1Zooms = resolvedEntry("RESTAURATION-T1", "RESTAURATION-T1-1.0.0.zip", "rt1_zooms")
        assertEquals("gl_motion_mode_zoom_radial_standard", rt1Zooms.component)
        assertEquals("profile_joint", rt1Zooms.windowSource)
        assertTrue(rt1Zooms.supportedNow)

        val rt1Flou = resolvedEntry("RESTAURATION-T1", "RESTAURATION-T1-1.0.0.zip", "rt1_flou")
        // P2 au plafond P1 : même famille en variante légère (5 taps), pas de coupe.
        assertEquals("gl_motion_mode_radial_blur_light", rt1Flou.component)
        assertEquals(MotionFamily.RADIAL_BLUR, rt1Flou.effectiveFamily)
        assertTrue(rt1Flou.supportedNow)
    }

    @Test
    fun everyProfileEntryResolvesToARealComponentOrDocumentedException() {
        // Ordre §3/§9 : aucun effet déclaré sans résolution documentée — sur les
        // 9 packages, chaque entrée du profil doit aboutir à un composant réel
        // dans une fenêtre validée, sauf l'exception whitelistée ci-dessous
        // (déclarée uniquement, nommée dans la doc 11). Le message d'échec
        // dump les joints réels pour aligner les profils.
        val zipByPackage = mapOf(
            "BEAUTE-T1" to "BEAUTE-T1-1.0.1.zip",
            "COMMERCE-T1" to "COMMERCE-T1-2.0.0.zip",
            "COMMERCE-T2" to "COMMERCE-T2-1.0.0.zip",
            "COMMERCE-T3" to "COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4" to "COMMERCE-T4-1.0.0.zip",
            "RESTAURATION-T1" to "RESTAURATION-T1-1.0.0.zip",
            "RESTAURATION-T2" to "RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3" to "RESTAURATION-T3-1.0.0.zip",
            "RESTAURATION-T5" to "RESTAURATION-T5-1.0.0.zip"
        )
        val documentedExceptions = setOf("RESTAURATION-T1/rt1_voiles")
        val problems = StringBuilder()
        zipByPackage.forEach { (packageId, zipName) ->
            val plan = deliveredPlan(zipName, "motion-all-$packageId")
            val profile = deliveredProfile(packageId)
            val resolved = MotionRegistry.resolve(profile, plan)!!
            resolved.transitions.forEach { t ->
                val key = "$packageId/${t.id}"
                if (!t.supportedNow && key !in documentedExceptions) {
                    problems.append(
                        "\n$key: declared=${t.declaredFamily} effective=${t.effectiveFamily} " +
                            "window=${t.windowSource}(${t.startFrame}..${t.endFrameExclusive}) " +
                            "component=${t.component} note=${t.note}\n  joints: " +
                            "scenes=${plan.scenes.map { it.startFrame }} transitions=" +
                            plan.transitions.map {
                                "(${it.startFrame}+${it.durationFrames},${it.type},src='${it.sourceFamily}',motif='${it.motifId}')"
                            }
                    )
                }
            }
        }
        assertTrue("Entrées profil sans résolution réelle:$problems", problems.isEmpty())

        // L'exception whitelistée reste honnêtement déclarative (doc 11 §5).
        val rt1 = MotionRegistry.resolve(
            deliveredProfile("RESTAURATION-T1"),
            deliveredPlan("RESTAURATION-T1-1.0.0.zip", "motion-all-rt1-voiles")
        )!!
        val voiles = rt1.transitions.first { it.id == "rt1_voiles" }
        assertEquals("none", voiles.windowSource)
        assertEquals(MotionShaderMapping.NO_COMPONENT, voiles.component)
        assertEquals("declared_only_no_plan_window", voiles.note)
        assertTrue(!voiles.supportedNow)
    }
}
