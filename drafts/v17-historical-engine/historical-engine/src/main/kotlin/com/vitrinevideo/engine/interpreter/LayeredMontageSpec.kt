package com.vitrinevideo.engine.interpreter

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import kotlin.math.floor

/** Frame-accurate source crop rectangle keyframe in the T2 source coordinate system. */
data class LayerRectKeyframeSpec(
    val frame: Int,
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double
)

data class LayerPanSpec(val frame: Int, val anchorX: Double, val anchorY: Double)

data class LayerSourceVariantSpec(
    val sourceSceneId: String,
    val sourceStartFrame: Int,
    val sourceRate: Double,
    val anchorX: Double,
    val anchorY: Double,
    val zoomStart: Double,
    val zoomEnd: Double,
    val pan: LayerPanSpec? = null
)

data class LayerSourceSpec(
    val id: String,
    val sourceSceneId: String,
    val sourceStartFrame: Int,
    val sourceRate: Double,
    val anchorX: Double,
    val anchorY: Double,
    val zoomStart: Double,
    val zoomEnd: Double,
    /** Source shot-local active interval. Null means the whole containing segment. */
    val activeStartFrame: Int?,
    val activeEndFrameExclusive: Int?,
    val rectKeyframes: List<LayerRectKeyframeSpec>,
    /** Conditional source replacement allowed only by the user-approved S3-from-S2 path. */
    val reuseVariant: LayerSourceVariantSpec?,
    /** Verbatim canonical JSON for round-trip and conversion auditing. */
    val sourceJson: String
)

data class LayeredMontageSegmentSpec(
    val id: String,
    val outputStartFrame: Int,
    val outputEndFrameExclusive: Int,
    val layers: List<LayerSourceSpec>
)

data class LayerImpactSpec(
    val atFrame: Int,
    val beforeFrames: Int,
    val afterFrames: Int,
    val power: Double,
    val pivotX: Double,
    val pivotY: Double
)

data class LayeredMontageSpec(
    val schema: String,
    val sourceTemplateId: String,
    val revision: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val totalFrames: Int,
    val sourceSceneFrames: Map<String, Int>,
    val detailReviewSegmentIds: List<String>,
    val segments: List<LayeredMontageSegmentSpec>,
    val impacts: List<LayerImpactSpec>,
    val sourceSha256: String,
    val sourceJson: String
) {
    val layerCount: Int get() = segments.sumOf { it.layers.size }
}

/**
 * Strict, lossless adapter for the source's multi-source layered-timeline format.
 * It parses every rendering-relevant field and rejects unknown fields. It does not claim
 * that a decoded-layer compositor has executed the resulting intermediate representation.
 */
object LayeredMontageParser {
    private const val SOURCE_SCHEMA = "vv.coiffure.plan/3"
    private val topLevelKeys = setOf(
        "schema", "template", "revision", "width", "height", "fps", "frames",
        "audio", "videoText", "scenes", "detailReview", "shots", "impacts"
    )
    private val layerKeys = setOf("scene", "from", "rate", "anchor", "zoom", "when", "rect", "reuse")
    private val reuseKeys = setOf("from", "rate", "anchor", "zoom", "pan")

    fun canParse(json: JSONObject): Boolean = json.optString("schema") == SOURCE_SCHEMA

    fun parse(rawJson: String): LayeredMontageSpec = parseInternal(JSONObject(rawJson), rawJson)

    fun parse(json: JSONObject): LayeredMontageSpec = parseInternal(json, json.toString())

    private fun parseInternal(json: JSONObject, sourceText: String): LayeredMontageSpec {
        require(canParse(json)) { "Schéma montage multicouche non reconnu: ${json.optString("schema")}" }
        val unknownTop = json.keys().asSequence().filter { it !in topLevelKeys }.toList()
        require(unknownTop.isEmpty()) { "Propriétés de plan non prises en charge: ${unknownTop.joinToString()}" }
        require(json.optString("template") == "COIFFURE-T2") { "Identité source du plan différente de COIFFURE-T2" }
        require(!json.optBoolean("audio", true)) { "Le plan vidéo source déclare une bande audio intégrée" }
        require(!json.optBoolean("videoText", true)) { "Le plan source déclare du texte vidéo non décrit par ce contrat" }

        val width = json.getInt("width")
        val height = json.getInt("height")
        val fps = json.getInt("fps")
        val totalFrames = json.getInt("frames")
        require(width > 0 && height > 0 && fps > 0 && totalFrames > 0) { "Dimensions ou cadence invalides" }
        val sceneObject = json.getJSONObject("scenes")
        val sourceScenes = linkedMapOf<String, Int>()
        for (id in listOf("S1", "S2", "S3", "S4")) {
            require(sceneObject.has(id)) { "Scène source manquante: $id" }
            val frames = sceneObject.getInt(id)
            require(frames > 0) { "Durée source invalide pour $id" }
            sourceScenes[id] = frames
        }
        val sceneKeys = sceneObject.keys().asSequence().toSet()
        require(sceneKeys == sourceScenes.keys) { "Identifiants de scènes non pris en charge: $sceneKeys" }

        val shots = json.getJSONArray("shots")
        require(shots.length() > 0) { "Le plan n'a aucun segment" }
        val segments = mutableListOf<LayeredMontageSegmentSpec>()
        val seenIds = mutableSetOf<String>()
        var cursor = 0
        for (shotIndex in 0 until shots.length()) {
            val shot = shots.getJSONObject(shotIndex)
            val id = shot.getString("id")
            val start = shot.getInt("in")
            val end = shot.getInt("out")
            require(id.isNotBlank() && seenIds.add(id)) { "Identifiant de segment vide ou dupliqué: $id" }
            require(start == cursor && end > start && end <= totalFrames) { "Segment $id discontinu ou hors timeline" }
            val layerArray = shot.getJSONArray("layers")
            require(layerArray.length() in 1..16) { "Nombre de couches invalide dans $id" }
            val segmentDuration = end - start
            val layers = (0 until layerArray.length()).map { layerIndex ->
                parseLayer(layerArray.getJSONObject(layerIndex), "$id#$layerIndex", segmentDuration, sourceScenes)
            }
            require(layers.first().activeStartFrame == null && layers.first().rectKeyframes.isEmpty()) {
                "La première couche de $id doit fournir le fond opaque continu du segment"
            }
            segments += LayeredMontageSegmentSpec(id, start, end, layers)
            cursor = end
        }
        require(cursor == totalFrames) { "La chronologie des segments ($cursor) ne couvre pas $totalFrames images" }

        val reviewIdsJson = json.getJSONArray("detailReview")
        val reviewIds = (0 until reviewIdsJson.length()).map { reviewIdsJson.getString(it) }
        require(reviewIds.isNotEmpty() && reviewIds.distinct().size == reviewIds.size &&
            reviewIds.all { id -> segments.any { it.id == id && it.layers.size == 1 && it.layers.single().sourceSceneId == "S3" } }) {
            "Liste detailReview vide, dupliquée ou non représentative du détail S3"
        }
        val sourceScenesUsed = segments.flatMap { it.layers }.flatMap { layer ->
            listOfNotNull(layer.sourceSceneId, layer.reuseVariant?.sourceSceneId)
        }.toSet()
        require(sourceScenesUsed == sourceScenes.keys) { "Le plan ne couvre pas les quatre scènes source: $sourceScenesUsed" }

        val impactsJson = json.getJSONArray("impacts")
        val impacts = (0 until impactsJson.length()).map { i ->
            val impact = impactsJson.getJSONObject(i)
            val pivot = impact.getJSONArray("pivot")
            require(pivot.length() == 2) { "Pivot d'impact invalide à l'index $i" }
            val result = LayerImpactSpec(
                atFrame = impact.getInt("at"),
                beforeFrames = impact.getInt("before"),
                afterFrames = impact.getInt("after"),
                power = impact.getDouble("power"),
                pivotX = pivot.getDouble(0), pivotY = pivot.getDouble(1)
            )
            require(result.atFrame in segments.map { it.outputStartFrame } &&
                result.beforeFrames in 1..7 && result.afterFrames in 1..7 &&
                result.atFrame - result.beforeFrames >= 0 && result.atFrame + result.afterFrames < totalFrames &&
                result.power in 0.0..0.27 && result.pivotX in 0.0..1.0 && result.pivotY in 0.0..1.0) {
                "Impact hors contrat à l'image ${result.atFrame}"
            }
            result
        }
        require(impacts.zipWithNext().all { (a, b) -> a.atFrame < b.atFrame }) { "Impacts non ordonnés" }

        val sourceBytes = sourceText.toByteArray(Charsets.UTF_8)
        return LayeredMontageSpec(
            schema = SOURCE_SCHEMA,
            sourceTemplateId = json.getString("template"),
            revision = json.getString("revision"),
            width = width, height = height, fps = fps, totalFrames = totalFrames,
            sourceSceneFrames = sourceScenes,
            detailReviewSegmentIds = reviewIds,
            segments = segments,
            impacts = impacts,
            sourceSha256 = sha256(sourceBytes),
            sourceJson = sourceText
        )
    }

    private fun parseLayer(
        json: JSONObject,
        id: String,
        segmentDuration: Int,
        sceneFrames: Map<String, Int>
    ): LayerSourceSpec {
        val unknown = json.keys().asSequence().filter { it !in layerKeys }.toList()
        require(unknown.isEmpty()) { "Propriétés de couche non prises en charge dans $id: ${unknown.joinToString()}" }
        val scene = json.getString("scene")
        val sourceFrames = sceneFrames[scene] ?: throw IllegalArgumentException("Scène source inconnue $scene dans $id")
        val from = json.getInt("from")
        val rate = json.getDouble("rate")
        val anchor = json.getJSONArray("anchor")
        val zoom = json.getJSONArray("zoom")
        require(anchor.length() == 2 && zoom.length() == 2) { "Ancre/zoom invalides dans $id" }
        require(from >= 0 && rate in 0.2..2.5 && anchor.getDouble(0) in 0.0..1.0 && anchor.getDouble(1) in 0.0..1.0 &&
            zoom.getDouble(0) in 1.0..1.4 && zoom.getDouble(1) in 1.0..1.4) { "Paramètres source hors bornes dans $id" }
        val whenArray = json.optJSONArray("when")
        val activeStart = whenArray?.getInt(0)
        val activeEnd = whenArray?.getInt(1)
        require(whenArray == null || (whenArray.length() == 2 && activeStart!! >= 0 && activeEnd!! <= segmentDuration && activeEnd!! - activeStart!! >= 2)) {
            "Fenêtre conditionnelle invalide dans $id"
        }
        val activeDuration = (activeEnd ?: segmentDuration) - (activeStart ?: 0)
        require(from + floor((activeDuration - 1) * rate + 1e-8).toInt() < sourceFrames) { "Fenêtre source dépasse $scene dans $id" }

        val rect = json.optJSONArray("rect")?.let { array ->
            (0 until array.length()).map { index ->
                val item = array.getJSONArray(index)
                require(item.length() == 5) { "Clé de rectangle invalide dans $id" }
                LayerRectKeyframeSpec(item.getInt(0), item.getDouble(1), item.getDouble(2), item.getDouble(3), item.getDouble(4))
            }
        }.orEmpty()
        if (rect.isNotEmpty()) {
            val duration = (activeEnd ?: segmentDuration) - (activeStart ?: 0)
            require(rect.first().frame == 0 && rect.last().frame == duration - 1 && rect.zipWithNext().all { (a, b) -> a.frame < b.frame }) {
                "Trajectoire de masque incomplète/non ordonnée dans $id"
            }
            require(rect.all {
                it.x.isFinite() && it.y.isFinite() && it.width.isFinite() && it.height.isFinite() &&
                    it.x in (-widthOfCanvas - 16.0)..(widthOfCanvas + 16.0) &&
                    it.y in (-heightOfCanvas - 16.0)..(heightOfCanvas + 16.0) &&
                    it.width in 48.0..widthOfCanvas && it.height in 48.0..heightOfCanvas
            }) { "Rectangle de masque non fini ou hors limites dans $id" }
        }

        val reuse = json.optJSONObject("reuse")?.let { r -> parseReuse(r, "$id.reuse", activeDuration, sceneFrames) }
        require(reuse == null || scene == "S3") { "Une variante de réutilisation n'est autorisée que pour S3 dans $id" }
        if (scene == "S3") require(reuse != null && reuse.sourceSceneId == "S2") {
            "La réutilisation du détail dans $id doit cibler S2" 
        }
        return LayerSourceSpec(
            id = id, sourceSceneId = scene, sourceStartFrame = from, sourceRate = rate,
            anchorX = anchor.getDouble(0), anchorY = anchor.getDouble(1),
            zoomStart = zoom.getDouble(0), zoomEnd = zoom.getDouble(1),
            activeStartFrame = activeStart, activeEndFrameExclusive = activeEnd,
            rectKeyframes = rect, reuseVariant = reuse, sourceJson = json.toString()
        )
    }

    private fun parseReuse(json: JSONObject, id: String, activeDuration: Int, sceneFrames: Map<String, Int>): LayerSourceVariantSpec {
        val unknown = json.keys().asSequence().filter { it !in reuseKeys }.toList()
        require(unknown.isEmpty()) { "Propriétés de réutilisation non prises en charge dans $id: ${unknown.joinToString()}" }
        val scene = "S2"
        val from = json.getInt("from")
        val rate = json.getDouble("rate")
        val anchor = json.getJSONArray("anchor")
        val zoom = json.getJSONArray("zoom")
        require(anchor.length() == 2 && zoom.length() == 2 && from >= 0 && rate in 0.2..2.5 &&
            anchor.getDouble(0) in 0.0..1.0 && anchor.getDouble(1) in 0.0..1.0 &&
            zoom.getDouble(0) in 1.0..1.4 && zoom.getDouble(1) in 1.0..1.4) { "Paramètres de réutilisation invalides dans $id" }
        require(from + floor((activeDuration - 1) * rate + 1e-8).toInt() < (sceneFrames[scene] ?: 0)) {
            "Fenêtre réutilisée dépasse S2 dans $id"
        }
        val pan = json.optJSONArray("pan")?.let {
            require(it.length() == 3 && it.getInt(0) in 0 until activeDuration - 1 && it.getDouble(1) in 0.0..1.0 && it.getDouble(2) in 0.0..1.0) {
                "Trajectoire de panoramique invalide dans $id"
            }
            LayerPanSpec(it.getInt(0), it.getDouble(1), it.getDouble(2))
        }
        return LayerSourceVariantSpec(scene, from, rate, anchor.getDouble(0), anchor.getDouble(1), zoom.getDouble(0), zoom.getDouble(1), pan)
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    private const val widthOfCanvas = 720.0
    private const val heightOfCanvas = 1280.0
}
