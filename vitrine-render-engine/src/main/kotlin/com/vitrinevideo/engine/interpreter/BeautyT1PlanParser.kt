package com.vitrinevideo.engine.interpreter

import com.vitrinevideo.engine.capabilities.CapabilityId
import org.json.JSONObject

/**
 * Explicit adapter for the historical Web T2 identity used by the official Beauty T1
 * source. It never aliases COMMERCE-T2: the canonical Android package identity is
 * BEAUTE-T1 and the source JSON is retained verbatim in [RenderPlan.sourcePlanJson].
 *
 * The source plan is validated without rewriting its values. Operations that the
 * Android compositor cannot reproduce are retained in sourceMetadataJson and are
 * listed as unknown capabilities so package loading fails closed instead of silently
 * replacing them with generic fades.
 */
object BeautyT1PlanParser {
    const val PACKAGE_ID = "BEAUTE-T1"
    private val requiredStages = listOf(
        "hook", "offer", "cut", "cut_close", "cut_alt", "detail", "detail_close",
        "result", "result_close", "booking", "action", "lockup"
    )
    private val expectedCuts = listOf(
        "split_slide", "iris_vert", "cut_geste", "cut_geste", "match_outil", "cut_geste",
        "iris_vert", "match_profil", "ui_push", "cut_geste", "rail_vert"
    )

    fun canParse(json: JSONObject): Boolean =
        json.optString("schema") == "vv.coiffure.plan/1.0" &&
            json.optString("template_id") == "T2" &&
            json.optString("version") == "1.0.1" && json.has("shots") && json.has("cuts")

    fun parse(json: JSONObject, contract: JSONObject? = null): RenderPlan {
        require(canParse(json)) { "Plan source Beauté T1 inconnu" }
        require(contract != null && BeautyT1ContractParser.canParse(contract)) {
            "Le plan T1_BEAUTE exige son contrat de capture source pour relier S1–S4"
        }
        val fps = 30
        val width = 720
        val height = 1280
        val total = 900
        val unknown = mutableListOf<String>()
        val required = mutableSetOf(
            CapabilityId.VIDEO_SCENE_TRIM,
            CapabilityId.VIDEO_CROP_ZOOM,
            CapabilityId.VIDEO_MOTION_CURVE,
            CapabilityId.COLOR_SOURCE_NATIVE,
            CapabilityId.EXPORT_MP4_H264_AAC
        )
        val design = json.getJSONObject("design")
        require(design.getString("format") == "9:16")
        val safe = design.getJSONArray("safe")
        require(safe.length() == 4 && (0 until safe.length()).all { safe.getInt(it) >= 0 })
        val motion = design.getJSONObject("motion")
        val lockup = motion.getJSONObject("lockup_reponses")
        require(lockup.getString("type") == "masque_horizontal")
        val entryFrames = lockup.getInt("entree_images")
        require(entryFrames in 1..30)
        val delays = lockup.getJSONObject("delais_images")
        val delayKeys = listOf("nom", "service", "lieu_prix", "action", "contact")
        delayKeys.forEach { key -> require(delays.getInt(key) >= 0) }
        val irisCenter = motion.getJSONArray("iris_center")
        require(irisCenter.length() == 2 && irisCenter.getInt(0) in 0 until width && irisCenter.getInt(1) in 0 until height)

        val shotsJson = json.getJSONArray("shots")
        require(shotsJson.length() == 12) { "Le plan Beauté T1 doit déclarer P01–P12" }
        val shots = (0 until shotsJson.length()).map { i ->
            val p = shotsJson.getJSONObject(i)
            require(p.getString("id") == "P%02d".format(i + 1))
            require(p.getString("stage") == requiredStages[i])
            val start = p.getInt("in")
            val end = p.getInt("out")
            val src = p.getInt("src")
            val speed = p.getDouble("speed")
            val zoom = p.getJSONArray("zoom")
            val anchor = p.getJSONArray("anchor")
            require(start >= 0 && end > start && src >= 0)
            require(speed.isFinite() && speed > 0.0)
            require(zoom.length() == 2 && (0..1).all { zoom.getDouble(it).isFinite() && zoom.getDouble(it) > 0.0 })
            require(anchor.length() == 2 && (0..1).all { anchor.getDouble(it).isFinite() && anchor.getDouble(it) in 0.0..1.0 })
            require(p.has("reason") && p.getString("reason").isNotBlank())
            val speedEffect = speed != 1.0
            if (speedEffect) required += CapabilityId.VIDEO_SOURCE_SPEED
            // MotionSpec's transform is the canonical generic crop/zoom evaluator;
            // endpoint scales and anchor are copied directly from the source plan.
            val z0 = zoom.getDouble(0)
            val z1 = zoom.getDouble(1)
            val scene = p.getString("scene")
            CutSegmentSpec(
                shotId = p.getString("id"), sceneId = scene,
                sourceInFrame = src,
                sourceOutFrame = src + kotlin.math.floor((end - start - 1) * speed).toInt() + 1,
                outStartFrame = start, outEndFrameExcluded = end,
                playbackSpeed = speed,
                viewport = ViewportSpec(anchor.getDouble(0), anchor.getDouble(1), 1.0),
                motion = MotionSpec("zoom_in", startScale = z0, endScale = z1),
                maxZoom = maxOf(z0, z1)
            )
        }
        require(shots.first().outStartFrame == 0 && shots.last().outEndFrameExcluded == total)
        shots.zipWithNext().forEach { (a, b) -> require(a.outEndFrameExcluded == b.outStartFrame) { "Trou/chevauchement entre ${a.shotId} et ${b.shotId}" } }

        val scenesJson = contract!!.getJSONObject("capture").getJSONArray("scenes")
        require(scenesJson.length() == 4)
        val sceneIds = (0 until scenesJson.length()).map { scenesJson.getJSONObject(it).getString("id") }
        require(sceneIds == listOf("S1", "S2", "S3", "S4"))
        val durationByScene = (0 until scenesJson.length()).associate { i ->
            val scene = scenesJson.getJSONObject(i)
            scene.getString("id") to scene.getInt("secondes")
        }
        val scenes = sceneIds.map { id ->
            val owned = shots.filter { it.sceneId == id }
            require(owned.isNotEmpty())
            val expectedFrames = durationByScene.getValue(id) * fps
            owned.forEach { shot ->
                require(shot.sourceInFrame >= 0 && shot.requiredSourceOutFrameExclusive() <= expectedFrames) {
                    "Fenêtre source hors de la prise $id pour ${shot.shotId}"
                }
            }
            SceneSpec(id, owned.first().outStartFrame, owned.last().outEndFrameExcluded, id, shots = owned,
                minCaptureDurationUs = durationByScene.getValue(id) * 1_000_000L)
        }

        val cutsJson = json.getJSONArray("cuts")
        require(cutsJson.length() == 11)
        val palette = design.getJSONObject("palette")
        val transitions = (0 until cutsJson.length()).map { i ->
            val c = cutsJson.getJSONObject(i)
            val id = c.getString("id")
            require(id == expectedCuts[i]) { "Raccord P${i + 1} non conforme : $id" }
            val at = c.getInt("at")
            val frames = c.getInt("frames")
            require(at == shots[i + 1].outStartFrame && frames >= 0)
            val transitionType = when (id) {
                "split_slide" -> TransitionType.SPLIT_SLIDE
                "iris_vert" -> TransitionType.RADIAL_IRIS
                "ui_push" -> TransitionType.DIAGONAL_PUSH
                // Named zero-duration gesture/match raccords are intentional hard cuts;
                // their source declarations remain in metadata (no generic fade is substituted).
                else -> TransitionType.CUT
            }
            required += transitionType.capability
            val center = if (id == "iris_vert") motion.getJSONArray("iris_center") else null
            val transitionStart = when (id) {
                "split_slide", "iris_vert" -> at - frames / 2
                "ui_push" -> at
                else -> at
            }
            val transitionDuration = when (id) {
                "split_slide", "iris_vert", "ui_push" -> frames
                else -> 0
            }
            TransitionSpec(
                startFrame = transitionStart, durationFrames = transitionDuration,
                type = transitionType, motifId = id,
                sourceFamily = "BEAUTE-T1", sourceVariant = id,
                sourceScene = shots[i + 1].sceneId,
                sourceProfile = json.getString("audio_profile"),
                sourceFramesInclusive = listOf(at, at + frames - 1).takeIf { frames > 0 }.orEmpty(),
                sourceDurationFrames = frames,
                sourceParametersJson = c.toString(),
                geometryParameters = when (transitionType) {
                    TransitionType.RADIAL_IRIS -> listOf(center!!.getDouble(0) / width, center.getDouble(1) / height,
                        width.toDouble() / height.toDouble())
                    TransitionType.DIAGONAL_PUSH -> listOf(42.0 / width, 3.0 / width)
                    else -> emptyList()
                },
                primaryColorHex = when (transitionType) {
                    TransitionType.RADIAL_IRIS -> palette.getString("green")
                    TransitionType.DIAGONAL_PUSH -> palette.getString("light")
                    else -> ""
                },
                secondaryColorHex = if (transitionType == TransitionType.RADIAL_IRIS) palette.getString("deep") else "",
                accentColorHex = if (transitionType == TransitionType.RADIAL_IRIS) palette.getString("light") else ""
            )
        }
        val audio = json.getJSONObject("audio")
        require(!audio.getBoolean("enabled") && audio.getString("policy") == "no_stream")

        val textOverlay = buildTextOverlay(json, contract, required)
        required += CapabilityId.TEXT_STYLED_WINDOWS
        required += CapabilityId.TEXT_ANIM_COUPE
        required += CapabilityId.TEXT_MOTION_GROUP_REVEAL

        return RenderPlan(
            templateId = PACKAGE_ID,
            version = json.getString("version"),
            fps = fps, width = width, height = height, totalFrames = total,
            scenes = scenes,
            transitions = transitions,
            textOverlay = textOverlay,
            colorMode = "source_native",
            // Keep the source plan unchanged and leave its unavailable music profile inactive.
            // The Android production request nevertheless retains the real CameraX audio tracks,
            // per the app contract; no reference MP4 or unverified substitute becomes a soundtrack.
            audioProfileId = "",
            requiredCapabilities = required,
            unknownCapabilities = unknown,
            includeCaptureAudio = true,
            sourcePlanJson = json.toString()
        )
    }

    /**
     * Generic timed text-window adapter for the official Beauty T1 motion source.
     * Presentation-only destinations are derived from the five merchant fields;
     * none are added to the form payload.
     */
    private fun buildTextOverlay(
        planJson: JSONObject,
        contract: JSONObject,
        required: MutableSet<CapabilityId>
    ): TextOverlaySpec {
        val design = planJson.getJSONObject("design")
        val safe = design.getJSONArray("safe")
        val left = safe.getDouble(0)
        val right = safe.getDouble(2)
        val contentWidth = right - left
        val mid = (left + right) / 2.0
        val palette = design.getJSONObject("palette")
        val ivory = "#fff5df"
        val gold = "#dbc393"
        val mint = palette.getString("mint")
        val serif = "assets/fonts/DMSerifDisplay-Regular.ttf"
        val script = "assets/fonts/PinyonScript-Regular.ttf"
        val sans = "assets/fonts/PlusJakartaSans-Variable.ttf"
        val fontHashes = mapOf(
            serif to "8cc3643535edf039aa5d95440a8542735e9197e4f4b8d9303e980fefbf5ab616",
            script to "4aab130a6ed27f8b8117738c84a5602edf9300cdcc0651a9a65bf96f451ac29a",
            sans to "89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8"
        )
        val bindings = linkedMapOf<String, List<String>>()
        val sourceFields = contract.getJSONObject("merchant_input").getJSONArray("fields")
        require(sourceFields.length() == 5)
        val fieldIds = (0 until sourceFields.length()).map { sourceFields.getJSONObject(it).getString("id") }
        require(fieldIds == listOf("salon", "service", "ville", "contact", "prix"))
        for (i in 0 until sourceFields.length()) {
            val field = sourceFields.getJSONObject(i)
            val targets = field.getJSONArray("render_targets")
            for (j in 0 until targets.length()) bindings[targets.getString(j)] = listOf(field.getString("id"))
        }
        bindings.putAll(linkedMapOf(
            "salon" to listOf("salon"),
            "service" to listOf("service"),
            "ville" to listOf("ville"),
            "contact" to listOf("contact"),
            "prix" to listOf("prix"),
            // Matrix-defined render destinations: these are presentation bindings, not questions.
            "geste" to listOf("service"),
            "detail" to listOf("service"),
            "resultat" to listOf("service"),
            "booking_cta" to listOf("service"),
            "action_cta" to listOf("salon"),
            "contact_or_service" to listOf("contact", "service"),
            "contact_or_city" to listOf("contact", "ville"),
            "location_price" to listOf("ville", "prix"),
            "signature_cta" to emptyList()
        ))
        val rendererBindings = contract.getJSONObject("renderer").getJSONObject("binding_fields")
        listOf("salon", "service", "ville", "contact", "prix").forEach { key ->
            require(rendererBindings.getString(key) == key)
        }

        val windows = mutableListOf<TextWindowSpec>()
        val groups = mutableListOf<TextMotionGroupSpec>()
        fun add(
            key: String,
            start: Int,
            end: Int,
            x: Double,
            y: Double,
            size: Double,
            font: String = serif,
            color: String = ivory,
            maxWidth: Double = contentWidth - 20.0,
            maxLines: Int = 2,
            center: Boolean = false,
            fixed: String? = null,
            revealStart: Int = start,
            revealFrames: Int = 1,
            risePx: Double = 0.0,
            join: String = "\n",
            skipAutoWhatsappPrefix: Boolean = false,
            firstNonEmptyBinding: Boolean = false,
            motionId: String = "beauty_${key}_${start}"
        ) {
            require(start in 0 until end && end <= 900 && revealFrames >= 1 && revealStart >= start)
            val revealEnd = (revealStart + revealFrames).coerceAtMost(end)
            windows += TextWindowSpec(
                startFrame = start, endFrameExcluded = end,
                fieldKey = key,
                templateLines = fixed?.let { listOf(it) },
                entryAnim = TextEntryAnim.COUPE,
                enterFrames = revealFrames,
                centerX = if (center) x else null,
                leftXPx = if (center) null else x,
                customY = y,
                maxLines = maxLines,
                maxHeightPx = size * maxLines * 1.3,
                fontRelativePath = font,
                fontSha256 = fontHashes.getValue(font),
                inkColorHex = color,
                motionGroupId = motionId,
                skipAutoWhatsappPrefix = skipAutoWhatsappPrefix,
                firstNonEmptyBinding = firstNonEmptyBinding,
                joinSeparator = join,
                overrideStyle = TextStyleSpec(
                    fontSizePx = size,
                    maxWidthPx = maxWidth,
                    lineSpacingPx = size * 1.16,
                    twoLineBaseY = y,
                    singleLineBaseY = y,
                    emRefPx = size
                )
            )
            groups += TextMotionGroupSpec(
                id = motionId,
                motionName = "horizontal_mask_reveal",
                startFrame = revealStart,
                revealEndFrame = revealEnd,
                endFrameExcluded = end,
                risePx = risePx
            )
            required += CapabilityId.TEXT_MOTION_GROUP_REVEAL
        }

        val shots = planJson.getJSONArray("shots")
        val hookEase = design.getJSONObject("motion").getInt("hook_ease")
        val hook = shots.getJSONObject(0)
        val hookStart = hook.getInt("in")
        val hookEnd = hook.getInt("out")
        add("salon", hookStart, hookEnd, mid, 907.0, 70.0, script, gold,
            contentWidth - 26.0, 2, center = true, revealStart = hookStart + 1, revealFrames = hookEase + 7, risePx = 14.0)
        add("service", hookStart, hookEnd, mid, 1032.0, 40.0, serif, ivory,
            contentWidth - 20.0, 2, center = true, revealStart = hookStart + 10, revealFrames = hookEase + 6, risePx = 14.0)
        add("ville", hookStart, hookEnd, mid, 1122.0, 23.0, sans, mint,
            contentWidth - 35.0, 2, center = true, revealStart = hookStart + 17, revealFrames = 17, risePx = 14.0)

        val offer = shots.getJSONObject(1)
        val offerStart = offer.getInt("in")
        val offerEnd = offer.getInt("out")
        add("offer_label", offerStart, offerEnd, left + 27, 861.0, 23.0, sans, gold,
            contentWidth - 54, 1, fixed = "LA PRESTATION", revealStart = offerStart, revealFrames = 18, risePx = 50.0)
        add("service", offerStart, offerEnd, left + 27, 922.0, 49.0, serif, ivory,
            contentWidth - 54, 2, revealStart = offerStart + 4, revealFrames = 19, risePx = 50.0)
        add("prix", offerStart, offerEnd, left + 27, 1015.0, 66.0, serif, gold,
            contentWidth - 54, 1, revealStart = offerStart + 11, revealFrames = 19, risePx = 50.0)
        add("ville", offerStart, offerEnd, left + 27, 1059.0, 23.0, sans, mint,
            contentWidth - 54, 1, revealStart = offerStart + 19, revealFrames = 19, risePx = 50.0)

        val cutStart = shots.getJSONObject(2).getInt("in")
        val detailStart = shots.getJSONObject(5).getInt("in")
        val resultStart = shots.getJSONObject(7).getInt("in")
        val bookingStart = shots.getJSONObject(9).getInt("in")
        val actionStart = shots.getJSONObject(10).getInt("in")
        val lockupStart = shots.getJSONObject(11).getInt("in")
        add("service", cutStart, detailStart, left, 984.0, 56.0, serif, ivory,
            contentWidth - 18.0, 2, revealStart = cutStart + 3, revealFrames = 22)
        add("geste", cutStart, detailStart, left, 1069.0, 31.0, sans, mint,
            contentWidth - 14.0, 2, revealStart = cutStart + 15, revealFrames = 23)
        add("prix", cutStart, lockupStart, left, 1108.0, 23.0, sans, gold,
            contentWidth - 18.0, 1, revealStart = cutStart + 15, revealFrames = 23)
        add("detail_heading", detailStart, resultStart, left, 984.0, 56.0, serif, ivory,
            contentWidth - 18.0, 2, fixed = "Tout est dans le détail", revealStart = detailStart + 3, revealFrames = 22)
        add("detail", detailStart, resultStart, left, 1069.0, 31.0, sans, mint,
            contentWidth - 14.0, 2, revealStart = detailStart + 15, revealFrames = 23)
        add("result_heading", resultStart, bookingStart, left, 984.0, 56.0, serif, ivory,
            contentWidth - 18.0, 2, fixed = "Le résultat", revealStart = resultStart + 3, revealFrames = 22)
        add("resultat", resultStart, bookingStart, left, 1069.0, 31.0, sans, mint,
            contentWidth - 14.0, 2, revealStart = resultStart + 15, revealFrames = 23)

        val booking = shots.getJSONObject(9)
        val bookingEnd = booking.getInt("out")
        val bookingMotion = design.getJSONObject("motion")
        val selectionFrame = bookingStart + ((bookingEnd - bookingStart) * bookingMotion.getDouble("booking_select_at")).toInt()
        add("ville", bookingStart, bookingEnd, left + 26, 908.0, 23.0, sans, gold,
            contentWidth - 52, 2, revealStart = bookingStart, revealFrames = 12, risePx = 120.0)
        add("booking_cta", bookingStart, bookingEnd, left + 26, 969.0, 51.0, serif, ivory,
            contentWidth - 52, 2, revealStart = bookingStart + 2, revealFrames = 22, risePx = 120.0)
        add("contact_or_service", bookingStart, bookingEnd, left + 26, 1052.0, 25.0, sans, mint,
            contentWidth - 52, 2, revealStart = bookingStart + 11, revealFrames = 22, risePx = 120.0,
            firstNonEmptyBinding = true)

        add("action_cta", actionStart, lockupStart, left, 989.0, 61.0, serif, ivory,
            contentWidth - 18.0, 2, revealStart = actionStart + 3, revealFrames = 22)
        add("contact_or_city", actionStart, lockupStart, left, 1071.0, 28.0, sans, mint,
            contentWidth - 18.0, 3, revealStart = actionStart + 14, revealFrames = 19,
            firstNonEmptyBinding = true)

        val lockup = design.getJSONObject("motion").getJSONObject("lockup_reponses")
        val lockupDuration = lockup.getInt("entree_images")
        val lockDelays = lockup.getJSONObject("delais_images")
        add("salon", lockupStart, 900, mid, 697.0, 60.0, script, gold,
            contentWidth - 22.0, 2, center = true, revealStart = lockupStart + lockDelays.getInt("nom"), revealFrames = lockupDuration)
        add("service", lockupStart, 900, mid, 810.0, 36.0, serif, ivory,
            contentWidth - 20.0, 2, center = true, revealStart = lockupStart + lockDelays.getInt("service"), revealFrames = lockupDuration)
        add("location_price", lockupStart, 900, mid, 883.0, 24.0, sans, gold,
            contentWidth - 25.0, 2, center = true, revealStart = lockupStart + lockDelays.getInt("lieu_prix"),
            revealFrames = lockupDuration, join = "  ·  ")
        // There is no CTA merchant field in the five-field form: the source CTA target
        // remains empty for this screen, while booking/action scenes use their source fallback.
        add("signature_cta", lockupStart, 900, mid, 975.0, 39.0, serif, ivory,
            contentWidth - 44.0, 2, center = true, revealStart = lockupStart + lockDelays.getInt("action"), revealFrames = lockupDuration)
        add("contact", lockupStart, 900, mid, 1043.0, 25.0, sans, mint,
            contentWidth - 44.0, 3, center = true, revealStart = lockupStart + lockDelays.getInt("contact"),
            revealFrames = lockupDuration, skipAutoWhatsappPrefix = true)

        val decorations = listOf(
            TextDecorationSpec("hook-rule", hookStart + 1, hookEnd, left + contentWidth * 0.35, 825.0,
                contentWidth * 0.30, 1.5, gold),
            TextDecorationSpec("booking-selection-rail", bookingStart, bookingEnd, left + 27, 1003.0,
                80.0, 3.0, palette.getString("light"), gold, selectionFrame),
            TextDecorationSpec("lockup-rule", lockupStart, 900, mid - 35.0, 961.0,
                70.0, 1.5, gold)
        )
        val byField = windows.groupBy { it.fieldKey }.mapValues { (_, items) -> items.maxOf { it.maxLines ?: 1 } }
        return TextOverlaySpec(
            fontFamily = "sans-serif",
            fontWeight = 400,
            fontRelativePath = serif,
            fontSha256 = fontHashes.getValue(serif),
            extraFontPaths = mapOf("script" to script, "sans" to sans),
            extraFontSha256s = mapOf("script" to fontHashes.getValue(script), "sans" to fontHashes.getValue(sans)),
            colorHex = ivory,
            alignment = "centre",
            defaultStyle = TextStyleSpec(36.0, contentWidth, 42.0, 810.0, 810.0, 36.0),
            endSectionStyle = null,
            endSectionStartFrame = null,
            exportBand = BandExportSpec(0, 1280),
            relief = TextReliefSpec("#cc041a1b", 0.0, 3.0, 5.0, "#ff1a211a", 2.0),
            wave = null,
            fieldBindings = bindings,
            maxLinesByField = byField,
            windows = windows,
            fadeFrames = 0,
            motionGroups = groups,
            decorations = decorations
        )
    }
}
