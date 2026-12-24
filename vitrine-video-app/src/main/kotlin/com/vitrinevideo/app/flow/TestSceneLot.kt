package com.vitrinevideo.app.flow

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * TEST_ONLY: the four scenes the tester filmed with the real camera, kept on this phone so an edit can be
 * replayed without filming again. Empty until the tester keeps a lot; the shop build never calls it.
 */
class TestSceneLot(filesDir: File) {
    private val dir = File(filesDir, "test_scene_lot")
    private val index = File(dir, "lot.json")

    /** The new lot replaces the previous one only once its four files are complete. */
    fun save(takes: List<CapturedSceneTake>) {
        require(takes.map { it.sceneIndex } == listOf(0, 1, 2, 3)) { "Four filmed scenes are required" }
        val next = File(dir.parentFile, "${dir.name}.new").apply { deleteRecursively(); mkdirs() }
        val rows = JSONArray()
        for (take in takes) {
            require(take.source == CaptureSource.CAMERAX_REAL) { "Only camera takes can be kept" }
            val source = File(take.filePath)
            val copy = source.copyTo(File(next, "${take.sceneId}.mp4"), overwrite = true)
            require(copy.length() == source.length() && copy.length() > 0L) { "Scene ${take.sceneId} was not copied" }
            rows.put(JSONObject().apply {
                put("scene_index", take.sceneIndex)
                put("scene_id", take.sceneId)
                put("duration_us", take.durationUs)
                put("width", take.width)
                put("height", take.height)
                put("rotation", take.rotation)
                put("audio_present", take.audioPresent)
                put("sha256", take.sha256)
                put("recorded_at_epoch_ms", take.recordedAtEpochMs)
            })
        }
        File(next, index.name).writeText(JSONObject().put("scenes", rows).toString())
        dir.deleteRecursively()
        check(next.renameTo(dir)) { "The test lot could not be written" }
    }

    /** The four scenes, or an empty list when nothing usable is kept. */
    fun load(): List<CapturedSceneTake> = runCatching {
        val rows = JSONObject(index.readText()).getJSONArray("scenes")
        (0 until rows.length()).map { i ->
            val row = rows.getJSONObject(i)
            val id = row.getString("scene_id")
            CapturedSceneTake(
                sceneIndex = row.getInt("scene_index"),
                sceneId = id,
                filePath = File(dir, "$id.mp4").path,
                durationUs = row.getLong("duration_us"),
                width = row.getInt("width"),
                height = row.getInt("height"),
                rotation = row.getInt("rotation"),
                audioPresent = row.getBoolean("audio_present"),
                sha256 = row.getString("sha256"),
                source = CaptureSource.CAMERAX_REAL,
                validatedByMerchant = true,
                recordedAtEpochMs = row.getLong("recorded_at_epoch_ms")
            )
        }.takeIf { lot -> lot.size == 4 && lot.all { File(it.filePath).length() > 0L } }.orEmpty()
    }.getOrDefault(emptyList())
}
