package com.vitrinevideo.engine.motion

import org.json.JSONObject

/**
 * Deterministic JSON parser for [MotionProfile] configurations.
 *
 * Accepts either the flat profile object or the founder-documented wrapper
 * (`{"motion_profile": { ... }}`). Missing fields fall back to safe defaults;
 * invalid colour values fall back to the documented defaults; unknown family
 * names resolve to later deterministic fallbacks in [MotionRegistry].
 *
 * Safety invariants enforced here:
 * - a price badge whose currency is not attached stays disabled;
 * - price/phone reveals are either whole-value block reveals or the masked
 *   group assembly (whole digit groups under an opaque mask): no partially
 *   built amount or number is ever presented as readable.
 */
object MotionProfileParser {

    private val HEX = Regex("^#[0-9A-Fa-f]{6}$")

    fun parse(jsonText: String): MotionProfile? = try {
        parseOrThrow(JSONObject(jsonText))
    } catch (t: Throwable) {
        null
    }

    fun parseOrThrow(root: JSONObject): MotionProfile {
        val body = root.optJSONObject("motion_profile") ?: root
        val packageId = body.optString("package_id").ifBlank { body.optString("template_id") }
        require(packageId.isNotBlank()) { "Motion profile sans package_id" }
        return MotionProfile(
            packageId = packageId,
            profileVersion = body.optString("version", "1.0.0").ifBlank { "1.0.0" },
            palette = parseStringMap(body.optJSONObject("palette")),
            priceBadge = parsePriceBadge(body.optJSONObject("price_badge")),
            productTitle = parseProductTitle(body.optJSONObject("product_title")),
            textReveal = parseTextReveal(body.optJSONObject("text_reveal")),
            finale = parseFinale(body.optJSONObject("finale")),
            transitions = parseTransitions(body.optJSONArray("transitions")),
            notes = parseStringMap(body.optJSONObject("notes"))
        )
    }

    private fun parsePriceBadge(json: JSONObject?): PriceBadge {
        if (json == null) return PriceBadge()
        val currencyAttached = json.optBoolean("currency_attached", true)
        val rawReveal = json.optString("reveal", "block_masked").trim().lowercase()
        return PriceBadge(
            // Invariant: a badge that could detach FCFA from the amount never renders.
            enabled = json.optBoolean("enabled", false) && currencyAttached,
            shape = json.optString("shape", "angled_ribbon").ifBlank { "angled_ribbon" },
            backgroundHex = validHex(json.optString("background_hex"), "#F06B2D"),
            backgroundRole = json.optString("background_role", "price_orange").ifBlank { "price_orange" },
            textHex = validHex(json.optString("text_hex"), "#FFFFFF"),
            shearFactor = json.optDouble("shear_factor", 0.35).toFloat().coerceIn(0f, 1f),
            shadow = json.optBoolean("shadow", true),
            currencyAttached = currencyAttached,
            // Seul "masked_digit_assembly" (groupes entiers sous masque opaque,
            // jamais de valeur partielle lisible) est préservé ; tout autre
            // vocabulaire retombe déterministiquement sur le bloc entier.
            reveal = if (rawReveal == "masked_digit_assembly") "masked_digit_assembly" else "block_masked"
        )
    }

    private fun parseProductTitle(json: JSONObject?): ProductTitle {
        if (json == null) return ProductTitle()
        return ProductTitle(
            style = json.optString("style", "contract").ifBlank { "contract" },
            slightRotationDeg = json.optDouble("slight_rotation_deg", 0.0).toFloat().coerceIn(-10f, 10f),
            reveal = json.optString("reveal", "contract").ifBlank { "contract" }
        )
    }

    private fun parseTextReveal(json: JSONObject?): TextReveal {
        if (json == null) return TextReveal()
        fun safeMode(key: String): String {
            val raw = json.optString(key, "block_masked").trim().lowercase()
            // L'assemblage masqué par groupes entiers est sûr (aucune valeur
            // intermédiaire lisible) ; tout autre mode retombe sur le bloc entier.
            return if (raw == "masked_digit_assembly") "masked_digit_assembly" else "block_masked"
        }
        return TextReveal(priceMode = safeMode("price_mode"), phoneMode = safeMode("phone_mode"))
    }

    private fun parseFinale(json: JSONObject?): Finale {
        if (json == null) return Finale()
        return Finale(
            strategy = json.optString("strategy", "scene_end").ifBlank { "scene_end" },
            params = parseDoubleMap(json.optJSONObject("params"))
        )
    }

    private fun parseTransitions(array: org.json.JSONArray?): List<MotionTransition> {
        if (array == null) return emptyList()
        val out = ArrayList<MotionTransition>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            out += MotionTransition(
                id = item.optString("id").ifBlank { "transition_$i" },
                family = MotionFamily.parseOrFallback(item.optString("family")),
                contractMotif = item.optString("contract_motif"),
                contractTransition = item.optString("contract_transition"),
                startFrame = item.optInt("start_frame", -1),
                endFrameExclusive = item.optInt("end_frame_exclusive", -1),
                performanceClass = PerformanceClass.parseOrDefault(item.optString("performance_class")),
                evidenceLevel = item.optInt("evidence_level", 1).coerceIn(1, 8),
                fallbackFamily = MotionFamily.parseOrFallback(item.optString("fallback_family", "HARD_CUT")),
                colorHex = if (HEX.matches(item.optString("color_hex"))) item.optString("color_hex") else "",
                params = parseDoubleMap(item.optJSONObject("params"))
            )
        }
        return out
    }

    private fun parseStringMap(json: JSONObject?): Map<String, String> {
        if (json == null) return emptyMap()
        val out = LinkedHashMap<String, String>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            out[key] = json.optString(key)
        }
        return out
    }

    private fun parseDoubleMap(json: JSONObject?): Map<String, Double> {
        if (json == null) return emptyMap()
        val out = LinkedHashMap<String, Double>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            out[key] = json.optDouble(key, 0.0)
        }
        return out
    }

    private fun validHex(raw: String?, fallback: String): String {
        val value = raw?.trim().orEmpty()
        return if (HEX.matches(value)) value.uppercase() else fallback
    }
}
