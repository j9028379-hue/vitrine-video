package com.vitrinevideo.app

import java.io.File

/**
 * Host-only filesystem inputs. These roots are deliberately separate:
 * operational V17 tests use [productionRoot], while the archived pre-V17
 * contracts use [historicalRoot]. Neither directory is an Android asset
 * source set, and `test-fixtures/historical-app-assets` is never packaged.
 */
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

    /** Archived pre-V17 inputs for historical host diagnostics only. */
    fun historicalRoot(): File = fixtureCandidates.firstOrNull { File(it, "packages").isDirectory }
        ?: error("historical assets root not found from ${File(".").absolutePath}")

    /** The actual V17/eight-pack source tree used by operational tests. */
    fun productionRoot(): File = productionCandidates.firstOrNull { it.isDirectory }
        ?: error("production assets root not found from ${File(".").absolutePath}")

    /** Keep the old host diagnostics explicit instead of silently mixing roots. */
    @Deprecated("Use historicalRoot() for pre-V17 tests or productionRoot() for V17 tests.")
    fun root(): File = historicalRoot()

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
