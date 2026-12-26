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

    /** Operational packages always come from the actual APK source assets. */
    fun packageZip(name: String): File {
        check(!name.startsWith("BEAUTE")) {
            "Beauty has no operational APK package; use historicalPackageZip for its archived contract"
        }
        return projectFile("vitrine-video-app/src/main/assets/packages/$name")
            .also { check(it.isFile) }
    }

    /** Explicit host-only input for the frozen Beauty engine contract. */
    fun historicalPackageZip(name: String): File {
        check(name.startsWith("BEAUTE")) { "not a historical Beauty package: $name" }
        return projectFile("test-fixtures/historical-app-assets/packages/$name")
            .also { check(it.isFile) }
    }
}
