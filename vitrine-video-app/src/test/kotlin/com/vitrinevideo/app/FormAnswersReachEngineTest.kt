package com.vitrinevideo.app

import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** What the approved question page sends must be accepted by the engine, for every template of the application. */
class FormAnswersReachEngineTest {
    private val assets = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets")).first { it.isDirectory }

    /** Answer names written by the page itself (`collectRawAnswers` in the bridge), per page format. */
    private fun pageAnswerKeys(): Map<String, List<String>> {
        val body = File(assets, "mockup/v17/android-v17-bridge.js").readText()
            .substringAfter("function collectRawAnswers()").substringBefore("function persistQuestions()")
        val formats = linkedMapOf<String, List<String>>()
        val waiting = mutableListOf<String>()
        Regex("case '(\\w+)':|(default):|return \\{([^}]*)\\}").findAll(body).forEach { part ->
            val (case, default, answers) = part.destructured
            when {
                case.isNotEmpty() -> waiting += case
                default.isNotEmpty() -> waiting += listOf("t1", "t2", "t3")
                else -> {
                    val keys = Regex("(\\w+): value\\(").findAll(answers).map { it.groupValues[1] }.toList()
                    waiting.forEach { formats[it] = keys }
                    waiting.clear()
                }
            }
        }
        return formats
    }

    private fun packages(work: File): Map<String, LoadedTemplatePackage> {
        val music = File(work, "music")
        File(assets, "music").copyRecursively(music)
        // Same derived index as TemplatePackageRepository.ensureBeautyT4MusicLibrary.
        val index = JSONObject(File(music, "RESTAURATION-T1/1.0.0/library.json").readText())
            .put("template_id", "BEAUTE-T4-ADAPTE").put("version", "1.0.0").put("audio_profile", "beaute_t4_t1_music_cycle_v1")
        val tracks = index.getJSONArray("tracks")
        for (i in 0 until tracks.length()) tracks.getJSONObject(i)
            .put("vault_template_id", "RESTAURATION-T1").put("vault_version", "1.0.0")
        File(music, "BEAUTE-T4-ADAPTE/1.0.0").apply { mkdirs() }.resolve("library.json").writeText(index.toString())
        return File(assets, "packages").listFiles()!!.filter { it.extension == "zip" }
            .map { TemplatePackageLoader.importZip(it, File(work, "installed"), music) }.associateBy { it.templateId }
    }

    @Test
    fun everyAnswerTypedOnThePageReachesTheEngine() {
        val work = Files.createTempDirectory("vitrine-form").toFile()
        try {
            val packages = packages(work)
            assertEquals(11, packages.size)
            val pages = pageAnswerKeys()
            assertEquals(11, pages.size)
            System.getenv("FORMS_JSON")?.let { target ->
                File(target).writeText(JSONObject().apply {
                    TemplateCatalogue.SUPPORTED_IDS.forEach { id -> put(id, packageOf(id, packages).formSpec.toDisplayJson()) }
                }.toString())
            }
            for (id in TemplateCatalogue.SUPPORTED_IDS) {
                val number = id.last()
                val format = when {
                    id == TemplateCatalogue.RESTAURATION_T5 -> "r4"
                    id.startsWith("COMMERCE") -> "t$number"
                    id.startsWith("RESTAURATION") -> "r$number"
                    else -> "b" + Regex("T(\\d)").find(id)!!.groupValues[1]
                }
                val typed = pages.getValue(format).associateWith { "reponse $it" }
                val received = MockupResponseMapper.parseFromWebJson(JSONObject(typed).toString(), id)
                val ready = TemplateJobAssembler.validateResponses(packageOf(id, packages), received)
                assertEquals(id, typed.values.toSet(), ready.values.filter { it.isNotBlank() }.toSet())
            }
        } finally {
            work.deleteRecursively()
        }
    }

    private fun packageOf(id: String, packages: Map<String, LoadedTemplatePackage>) = packages[id]
        ?: packages.values.single { it.acceptsSessionTemplateId(id) }

    @Test
    fun aPageWithoutItsFormNeverErasesTheAnswers() {
        val dir = Files.createTempDirectory("vitrine-form").toFile()
        val manager = SessionLifecycleManager(dir).apply { initialize(); selectTemplate("COMMERCE-T2") }
        val answers = mapOf("nom" to "Boutique Awa", "prix" to "345 Cedi")
        manager.updateResponses(answers)
        manager.updateResponses(mapOf("nom" to "", "prix" to " "))
        assertEquals(answers, manager.responses.toMap())
        assertEquals(answers, SessionLifecycleManager(dir).apply { initialize() }.responses.toMap())
        manager.updateResponses(mapOf("nom" to "Boutique Afi", "prix" to ""))
        assertTrue(manager.responses["nom"] == "Boutique Afi")
        dir.deleteRecursively()
    }
}
