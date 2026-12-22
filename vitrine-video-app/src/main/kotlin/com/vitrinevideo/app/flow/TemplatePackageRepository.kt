package com.vitrinevideo.app.flow

import android.content.Context
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import java.io.File

/** Loads and verifies bundled templates, preserving each package/version cache and music namespace. */
object TemplatePackageRepository {
    private data class Asset(val path: String, val version: String, val packageId: String)
    private val supported = mapOf(
        "COMMERCE-T1" to Asset("packages/COMMERCE-T1-2.0.0.zip", "2.0.0", "COMMERCE-T1"),
        "COMMERCE-T2" to Asset("packages/COMMERCE-T2-1.0.0.zip", "1.0.0", "COMMERCE-T2"),
        "COMMERCE-T3" to Asset("packages/COMMERCE-T3-1.0.0.zip", "1.0.0", "COMMERCE-T3"),
        "COMMERCE-T4" to Asset("packages/COMMERCE-T4-1.0.0.zip", "1.0.0", "COMMERCE-T4"),
        TemplateCatalogue.RESTAURATION_T1 to Asset("packages/RESTAURATION-T1-1.0.0.zip", "1.0.0", "RESTAURATION-T1"),
        TemplateCatalogue.RESTAURATION_T2 to Asset("packages/RESTAURATION-T2-1.0.0.zip", "1.0.0", "RESTAURATION-T2"),
        TemplateCatalogue.RESTAURATION_T3 to Asset("packages/RESTAURATION-T3-1.0.0.zip", "1.0.0", "RESTAURATION-T3"),
        TemplateCatalogue.RESTAURATION_T5 to Asset("packages/RESTAURATION-T5-1.0.0.zip", "1.0.0", "RESTAURATION-T5"),
        TemplateCatalogue.BEAUTY_T1_PACKAGE_ID to Asset("packages/BEAUTE-T1-ADAPTE-1.0.0.zip", "1.0.0", TemplateCatalogue.BEAUTY_T1_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_COIFFEUR_T1 to Asset("packages/BEAUTE-T1-ADAPTE-1.0.0.zip", "1.0.0", TemplateCatalogue.BEAUTY_T1_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_COIFFEUSE_T1 to Asset("packages/BEAUTE-T1-ADAPTE-1.0.0.zip", "1.0.0", TemplateCatalogue.BEAUTY_T1_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1 to Asset("packages/BEAUTE-T1-ADAPTE-1.0.0.zip", "1.0.0", TemplateCatalogue.BEAUTY_T1_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_T2_PACKAGE_ID to Asset("packages/BEAUTE-T2-3.0.0.zip", "3.0.0", TemplateCatalogue.BEAUTY_T2_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_COIFFEUR_T2 to Asset("packages/BEAUTE-T2-3.0.0.zip", "3.0.0", TemplateCatalogue.BEAUTY_T2_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_COIFFEUSE_T2 to Asset("packages/BEAUTE-T2-3.0.0.zip", "3.0.0", TemplateCatalogue.BEAUTY_T2_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T2 to Asset("packages/BEAUTE-T2-3.0.0.zip", "3.0.0", TemplateCatalogue.BEAUTY_T2_PACKAGE_ID),
        TemplateCatalogue.BEAUTY_COIFFEUR_T4 to Asset("packages/BEAUTE-T4-ADAPTE-1.0.0.zip", "1.0.0", "BEAUTE-T4-ADAPTE"),
        TemplateCatalogue.BEAUTY_COIFFEUSE_T4 to Asset("packages/BEAUTE-T4-ADAPTE-1.0.0.zip", "1.0.0", "BEAUTE-T4-ADAPTE"),
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4 to Asset("packages/BEAUTE-T4-ADAPTE-1.0.0.zip", "1.0.0", "BEAUTE-T4-ADAPTE")
    )

    /** Resolves the APK asset through the same registry used by ensureLoaded. */
    internal fun packageAssetPath(templateId: String): String? = supported[templateId]?.path

    /** Loads every distinct real package once for the universal montage inventory. */
    @Synchronized
    fun ensureAllRotationPackages(context: Context): List<LoadedTemplatePackage> =
        supported.entries
            .groupBy { (_, asset) -> asset.packageId }
            .toList()
            .sortedBy { (packageId, _) -> packageId }
            .map { (_, aliases) -> ensureLoaded(context, aliases.first().key) }

    @Synchronized
    fun ensureLoaded(context: Context, templateId: String): LoadedTemplatePackage {
        val asset = supported[templateId] ?: throw IllegalArgumentException("Gabarit non pris en charge: $templateId")
        val storageRoot = File(context.filesDir, "template_packages")
        val musicLibraryRoot = File(context.filesDir, "music_libraries")
        if (asset.packageId == TemplateCatalogue.BEAUTY_T1_PACKAGE_ID) {
            // Beauty T1 has its own rotation identity but points at these existing Commerce T2
            // sealed bytes. Stage the source vault once in private storage; never duplicate it in APK.
            ensureMusicLibrary(context, "COMMERCE-T2", "1.0.0", musicLibraryRoot)
        }
        if (asset.packageId == "BEAUTE-T4-ADAPTE") {
            ensureBeautyT4MusicLibrary(context, musicLibraryRoot)
        }
        ensureMusicLibrary(context, asset.packageId, asset.version, musicLibraryRoot)
        val existingDir = File(File(storageRoot, asset.packageId), asset.version)
        if (existingDir.exists() && File(existingDir, "MANIFEST.json").exists()) {
            val cached = runCatching {
                TemplatePackageLoader.loadFromDirectory(existingDir, musicLibraryRoot)
            }.getOrNull()
            if (cached != null) return cached
        }
        return context.assets.open(asset.path).use {
            TemplatePackageLoader.importZipStream(it, storageRoot, musicLibraryRoot)
        }
    }

    /**
     * Beauty T4 has a separate rotation namespace but reuses the already-shipped T1 vault bytes.
     * The APK contains one copy only, under RESTAURATION-T1; this private manifest points back to
     * those vaults without copying or resealing them into the Beauty package.
     */
    private fun ensureBeautyT4MusicLibrary(context: Context, storageRoot: File) {
        val sourceId = TemplateCatalogue.RESTAURATION_T1
        val sourceVersion = "1.0.0"
        ensureMusicLibrary(context, sourceId, sourceVersion, storageRoot)
        val targetDir = File(File(storageRoot, "BEAUTE-T4-ADAPTE"), "1.0.0")
        val target = File(targetDir, "library.json")
        val cachedIsValid = runCatching {
            val cached = org.json.JSONObject(target.readText())
            val tracks = cached.getJSONArray("tracks")
            cached.optString("template_id") == "BEAUTE-T4-ADAPTE" &&
                cached.optString("version") == "1.0.0" &&
                cached.optString("audio_profile") == "beaute_t4_t1_music_cycle_v1" &&
                tracks.length() == 4 && (0 until tracks.length()).all { index ->
                    val track = tracks.getJSONObject(index)
                    track.optString("vault_template_id") == sourceId &&
                        track.optString("vault_version") == sourceVersion &&
                        track.optInt("numero") == index + 1
                }
        }.getOrDefault(false)
        if (cachedIsValid) return
        target.delete()
        targetDir.mkdirs()
        val json = context.assets.open("music/$sourceId/$sourceVersion/library.json").bufferedReader().use {
            org.json.JSONObject(it.readText())
        }
        json.put("template_id", "BEAUTE-T4-ADAPTE")
        json.put("version", "1.0.0")
        json.put("audio_profile", "beaute_t4_t1_music_cycle_v1")
        val tracks = json.getJSONArray("tracks")
        for (index in 0 until tracks.length()) {
            tracks.getJSONObject(index).apply {
                put("vault_template_id", sourceId)
                put("vault_version", sourceVersion)
            }
        }
        val temp = File(targetDir, "library.json.tmp")
        temp.writeText(json.toString(2))
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
    }

    /** Copies sealed internal music entries to private storage; no raw MP3 is ever in assets. */
    private fun ensureMusicLibrary(
        context: Context,
        templateId: String,
        version: String,
        storageRoot: File
    ) {
        val assetDir = "music/$templateId/$version"
        val names = runCatching { context.assets.list(assetDir) }.getOrNull() ?: return
        if (names.isEmpty()) return
        val destDir = File(File(storageRoot, templateId), version).apply { mkdirs() }
        for (name in names) {
            val target = File(destDir, name)
            if (target.isFile && target.length() > 0L) continue
            context.assets.open("$assetDir/$name").use { input ->
                val tmp = File(destDir, "$name.tmp")
                tmp.outputStream().use { out -> input.copyTo(out, 32 * 1024) }
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
            }
        }
    }

    /**
     * Retains a verified render in the app-private result directory. This helper never
     * writes to MediaStore or public Movies; gallery export is a separate explicit action.
     */
    fun retainFinalVideoPrivately(context: Context, renderedMp4: File, sessionId: String): String {
        require(renderedMp4.isFile && renderedMp4.length() > 0L) { "Rendered video is missing or empty." }
        val resultDir = File(File(context.filesDir, "vitrine_exports"), sessionId).apply { mkdirs() }
        val retained = File(resultDir, "Film.mp4")
        if (runCatching { renderedMp4.canonicalFile != retained.canonicalFile }.getOrDefault(true)) {
            renderedMp4.copyTo(retained, overwrite = true)
        }
        require(retained.isFile && retained.length() == renderedMp4.length()) { "Private result copy was not verified." }
        return retained.absolutePath
    }
}
