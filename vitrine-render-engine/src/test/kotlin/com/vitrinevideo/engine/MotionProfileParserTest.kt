package com.vitrinevideo.engine

import com.vitrinevideo.engine.motion.MotionFamily
import com.vitrinevideo.engine.motion.MotionProfileParser
import com.vitrinevideo.engine.motion.PerformanceClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Motion Design global : le parseur de profils est déterministe et sûr —
 * défauts explicites, badge refusé si la devise peut se détacher, révélations
 * de valeurs toujours par bloc entier (aucun prix partiel lisible).
 */
class MotionProfileParserTest {

    private val fullJson = """
        {
          "motion_profile": {
            "package_id": "RESTAURATION-T3",
            "version": "1.0.0",
            "palette": {"price_orange": "#F06B2D", "ruban": "#F3D77B"},
            "price_badge": {
              "enabled": true, "shape": "angled_ribbon",
              "background_hex": "#F06B2D", "background_role": "price_orange",
              "text_hex": "#FFFFFF", "shear_factor": 0.4, "shadow": true,
              "currency_attached": true, "reveal": "masked_digit_assembly"
            },
            "product_title": {"style": "contract", "slight_rotation_deg": -4.0, "reveal": "contract"},
            "text_reveal": {"price_mode": "masked_digit_assembly", "phone_mode": "masked_digit_assembly"},
            "finale": {"strategy": "background_dim_never_black", "params": {"hero_opacity_min": 1.0}},
            "transitions": [
              {"id": "E01", "family": "TILES", "start_frame": 0, "end_frame_exclusive": 18,
               "performance_class": "P1", "evidence_level": 5, "color_hex": "#F3D77B"}
            ]
          }
        }
    """.trimIndent()

    @Test
    fun parsesWrappedProfile() {
        val profile = MotionProfileParser.parse(fullJson)!!
        assertEquals("RESTAURATION-T3", profile.packageId)
        assertEquals("1.0.0", profile.profileVersion)
        assertEquals("#F06B2D", profile.palette["price_orange"])
        assertTrue(profile.priceBadge.enabled)
        assertEquals("#F06B2D", profile.priceBadge.backgroundHex)
        assertEquals(-4.0f, profile.productTitle.slightRotationDeg, 0.001f)
        assertEquals("background_dim_never_black", profile.finale.strategy)
        assertEquals(1, profile.transitions.size)
        val transition = profile.transitions[0]
        assertEquals("E01", transition.id)
        assertEquals(MotionFamily.TILES, transition.family)
        assertEquals(0, transition.startFrame)
        assertEquals(18, transition.endFrameExclusive)
        assertEquals(PerformanceClass.P1, transition.performanceClass)
        assertEquals(5, transition.evidenceLevel)
        assertEquals("#F3D77B", transition.colorHex)
    }

    @Test
    fun revealsAreNormalisedToWholeValueBlocks() {
        val profile = MotionProfileParser.parse(fullJson)!!
        // "masked_digit_assembly" (groupes entiers sous masque opaque) est le
        // seul mode progressif préservé : aucun chiffre partiel n'est jamais
        // présenté comme lu, la devise reste soudée au dernier groupe.
        assertEquals("masked_digit_assembly", profile.priceBadge.reveal)
        assertEquals("masked_digit_assembly", profile.textReveal.priceMode)
        assertEquals("masked_digit_assembly", profile.textReveal.phoneMode)
    }

    @Test
    fun unsafeRevealModesFallBackToWholeValueBlocks() {
        val json = """
            {"package_id": "COMMERCE-T1",
             "price_badge": {"enabled": true, "reveal": "char_by_char"},
             "text_reveal": {"price_mode": "progressive_digits", "phone_mode": "typewriter"}}
        """.trimIndent()
        val profile = MotionProfileParser.parse(json)!!
        assertEquals("block_masked", profile.priceBadge.reveal)
        assertEquals("block_masked", profile.textReveal.priceMode)
        assertEquals("block_masked", profile.textReveal.phoneMode)
    }

    @Test
    fun badgeStaysDisabledWhenCurrencyMayDetach() {
        val json = """
            {"package_id": "COMMERCE-T1",
             "price_badge": {"enabled": true, "currency_attached": false}}
        """.trimIndent()
        val profile = MotionProfileParser.parse(json)!!
        assertFalse(profile.priceBadge.enabled)
    }

    @Test
    fun missingFieldsFallBackToSafeDefaults() {
        val profile = MotionProfileParser.parse("""{"package_id": "COMMERCE-T2"}""")!!
        assertEquals("1.0.0", profile.profileVersion)
        assertFalse(profile.priceBadge.enabled)
        assertEquals("#F06B2D", profile.priceBadge.backgroundHex)
        assertEquals(PerformanceClass.P1, PerformanceClass.parseOrDefault(profile.transitions.firstOrNull()?.performanceClass?.name))
        assertEquals("scene_end", profile.finale.strategy)
        assertTrue(profile.transitions.isEmpty())
        assertEquals("block_masked", profile.textReveal.priceMode)
    }

    @Test
    fun invalidHexAndUnknownFamilyResolveDeterministically() {
        val json = """
            {"package_id": "COMMERCE-T3",
             "price_badge": {"enabled": true, "background_hex": "pas-une-couleur"},
             "transitions": [{"id": "x", "family": "FAMILLE_INVENTEE", "color_hex": "rouge"}]}
        """.trimIndent()
        val profile = MotionProfileParser.parse(json)!!
        assertEquals("#F06B2D", profile.priceBadge.backgroundHex)
        assertEquals(MotionFamily.HARD_CUT, profile.transitions[0].family)
        assertEquals("", profile.transitions[0].colorHex)
    }

    @Test
    fun rotationIsClampedToReadableRange() {
        val json = """{"package_id": "COMMERCE-T4", "product_title": {"slight_rotation_deg": -45.0}}"""
        val profile = MotionProfileParser.parse(json)!!
        assertEquals(-10.0f, profile.productTitle.slightRotationDeg, 0.001f)
    }

    @Test
    fun malformedJsonReturnsNull() {
        assertNull(MotionProfileParser.parse("{pas du json"))
        assertNull(MotionProfileParser.parse("""{"version": "1.0.0"}"""))
    }
}
