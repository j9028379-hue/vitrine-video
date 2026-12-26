package com.vitrinevideo.app

import java.io.File

/** Filesystem inputs for historical host tests; never an Android asset source set. */
internal object TestAssets {
    private val fixtureCandidates = listOf(
        File("test-fixtures/historical-app-assets"),
        File("../test-fixtures/historical-app-assets"),
        File("../../test-fixtures/historical-app-assets")
    )

    private val productionCandidates = listOf(
        File("src/main/assets"),
        File("vitrine-video-app/src/main/assets"),
        File("../src/main/assets")
    )

    fun root(): File = fixtureCandidates.firstOrNull { File(it, "packages").isDirectory }
        ?: productionCandidates.firstOrNull { it.isDirectory }
        ?: error("assets root not found from ${File(".").absolutePath}")

    fun mainSource(relativePath: String): File {
        val candidates = listOf(
            File("src/main/kotlin"),
            File("vitrine-video-app/src/main/kotlin"),
            File("../src/main/kotlin")
        )
        val root = candidates.firstOrNull { it.isDirectory }
            ?: error("main Kotlin source root not found from ${File(".").absolutePath}")
        return File(root, relativePath)
    }
}
