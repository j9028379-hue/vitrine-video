package com.vitrinevideo.engine

import java.io.File

/** Locates embedded template ZIPs from any Gradle module working directory. */
internal object TestAssetLocator {
    fun projectFile(relativePath: String): File {
        var dir = File(System.getProperty("user.dir") ?: ".").canonicalFile
        repeat(8) {
            val candidate = File(dir, relativePath)
            if (candidate.exists()) return candidate
            dir = dir.parentFile ?: return dir
        }
        error("Project file $relativePath not found from ${System.getProperty("user.dir")}")
    }

    fun packageZip(name: String): File {
        // The normalized founder-supplied Beauty T1 archive is a protected test fixture,
        // not an Android runtime asset. Keep legacy contract tests pointed at those exact bytes.
        val relativePath = if (name == "BEAUTE-T1-1.0.1.zip") {
            "test-fixtures/beauty-t1-source/$name"
        } else {
            "vitrine-video-app/src/main/assets/packages/$name"
        }
        return projectFile(relativePath).also { check(it.isFile) }
    }
}
