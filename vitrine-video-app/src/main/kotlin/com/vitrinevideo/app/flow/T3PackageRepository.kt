package com.vitrinevideo.app.flow

import android.content.Context
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import java.io.File

/**
 * Loads and SHA-256 verifies the bundled COMMERCE-T3-1.0.0.zip package directly from app assets,
 * and retains final renders only in app-private storage; public export is explicit.
 */
object T3PackageRepository {

    private const val ASSET_ZIP_PATH = "packages/COMMERCE-T3-1.0.0.zip"
    private const val TEMPLATE_ID = "COMMERCE-T3"
    private const val TEMPLATE_VERSION = "1.0.0"

    @Synchronized
    fun ensureLoaded(context: Context): LoadedTemplatePackage {
        val storageRoot = File(context.filesDir, "template_packages")
        val existingDir = File(File(storageRoot, TEMPLATE_ID), TEMPLATE_VERSION)
        if (existingDir.exists() && File(existingDir, "MANIFEST.json").exists()) {
            val cached = runCatching { TemplatePackageLoader.loadFromDirectory(existingDir) }.getOrNull()
            if (cached != null) return cached
        }
        return context.assets.open(ASSET_ZIP_PATH).use { stream ->
            TemplatePackageLoader.importZipStream(stream, storageRoot)
        }
    }

    /**
     * Legacy-compatible alias that now retains the result only in app-private storage.
     * It does not publish to public Movies or MediaStore.
     */
    fun publishFinalVideo(context: Context, renderedMp4: File, sessionId: String): String =
        TemplatePackageRepository.retainFinalVideoPrivately(context, renderedMp4, sessionId)

}
