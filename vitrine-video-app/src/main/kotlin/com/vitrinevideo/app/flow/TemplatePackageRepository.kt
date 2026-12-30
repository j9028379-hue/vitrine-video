package com.vitrinevideo.app.flow

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.net.Uri
import android.provider.MediaStore
import com.vitrinevideo.engine.interpreter.BeautyT1ContractParser
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Loads and verifies bundled Commerce templates, preserving independent package caches. */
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
        BeautyT1ContractParser.PACKAGE_ID to Asset("packages/BEAUTE-T1-1.0.1.zip", "1.0.1", BeautyT1ContractParser.PACKAGE_ID),
        // §4-V18.9 COPY-CALL : les neuf identités de session Beauty pointent les
        // packages sources validés. Le package physique reste unique par source ;
        // la version et le packageId sont ceux de la source, jamais l'ID Beauty.
        "BEAUTE-COIFFEUR-T1" to Asset("packages/RESTAURATION-T2-1.0.0.zip", "1.0.0", "RESTAURATION-T2"),
        "BEAUTE-COIFFEUSE-T1" to Asset("packages/RESTAURATION-T2-1.0.0.zip", "1.0.0", "RESTAURATION-T2"),
        "BEAUTE-ESTHETICIENNE-T1" to Asset("packages/RESTAURATION-T2-1.0.0.zip", "1.0.0", "RESTAURATION-T2"),
        "BEAUTE-COIFFEUR-T2" to Asset("packages/COMMERCE-T1-2.0.0.zip", "2.0.0", "COMMERCE-T1"),
        "BEAUTE-COIFFEUSE-T2" to Asset("packages/COMMERCE-T1-2.0.0.zip", "2.0.0", "COMMERCE-T1"),
        "BEAUTE-ESTHETICIENNE-T2" to Asset("packages/COMMERCE-T1-2.0.0.zip", "2.0.0", "COMMERCE-T1"),
        "BEAUTE-COIFFEUR-T4" to Asset("packages/RESTAURATION-T5-1.0.0.zip", "1.0.0", "RESTAURATION-T5"),
        "BEAUTE-COIFFEUSE-T4" to Asset("packages/RESTAURATION-T5-1.0.0.zip", "1.0.0", "RESTAURATION-T5"),
        "BEAUTE-ESTHETICIENNE-T4" to Asset("packages/RESTAURATION-T5-1.0.0.zip", "1.0.0", "RESTAURATION-T5")
    )

    /** Resolves the APK asset through the same registry used by ensureLoaded. */
    internal fun packageAssetPath(templateId: String): String? = supported[templateId]?.path

    @Synchronized
    fun ensureLoaded(context: Context, templateId: String): LoadedTemplatePackage {
        val asset = supported[templateId] ?: throw IllegalArgumentException("Gabarit non pris en charge: $templateId")
        val storageRoot = File(context.filesDir, "template_packages")
        val musicLibraryRoot = File(context.filesDir, "music_libraries")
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
     * Publie et revérifie le MP4 final dans Movies/VitrineVideo.
     *
     * Cette fonction est le point de non-retour de la sauvegarde permanente : elle
     * n'a pas de repli implicite vers le stockage privé. Toute défaillance (insertion
     * MediaStore, copie, relecture, taille différente) est signalée par une exception ;
     * la session ne doit donc pas être close tant que la vidéo n'existe pas réellement
     * dans l'emplacement promis au commerçant.
     */
    fun publishFinalVideo(context: Context, renderedMp4: File, sessionId: String, templateId: String): String {
        if (!renderedMp4.isFile || renderedMp4.length() <= 0L) {
            throw IllegalArgumentException("Le MP4 final à publier est absent ou vide")
        }
        val tag = templateId.removePrefix("COMMERCE-").replace(Regex("[^A-Za-z0-9_-]"), "").ifEmpty { "VIDEO" }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val shortTag = sessionId.filter { it.isLetterOrDigit() }.takeLast(4).ifEmpty { "0000" }
        val displayName = "Vitrine_${tag}_${stamp}_${shortTag}.mp4"
        val expectedLength = renderedMp4.length()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            var uri: Uri? = null
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/VitrineVideo")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("MediaStore a refusé la création de la vidéo finale")

                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(renderedMp4).use { input -> input.copyTo(out, 32 * 1024) }
                    out.flush()
                } ?: throw IllegalStateException("MediaStore a refusé le flux d'écriture de la vidéo finale")

                val completed = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
                if (resolver.update(uri, completed, null, null) < 1) {
                    throw IllegalStateException("MediaStore n'a pas finalisé la vidéo finale")
                }
                resolver.query(uri, arrayOf(MediaStore.Video.Media.SIZE, MediaStore.Video.Media.IS_PENDING), null, null, null)?.use { cursor ->
                    if (!cursor.moveToFirst()) throw IllegalStateException("La vidéo finale relue par MediaStore est introuvable")
                    val storedLength = cursor.getLong(0)
                    val stillPending = cursor.getInt(1) != 0
                    if (storedLength != expectedLength) throw IllegalStateException("La vidéo finale MediaStore a une taille inattendue")
                    if (stillPending) throw IllegalStateException("La vidéo finale MediaStore est encore marquée en attente")
                } ?: throw IllegalStateException("La vidéo finale MediaStore n'a pas pu être vérifiée")
                return "Movies/VitrineVideo/$displayName"
            } catch (error: Throwable) {
                uri?.let { runCatching { context.contentResolver.delete(it, null, null) } }
                throw error
            }
        }

        @Suppress("DEPRECATION")
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "VitrineVideo").apply {
            if (!mkdirs() && !isDirectory) throw IllegalStateException("Le dossier Movies/VitrineVideo ne peut pas être créé")
        }
        val dest = File(dir, displayName)
        renderedMp4.copyTo(dest, overwrite = true)
        if (!dest.isFile || dest.length() != expectedLength) {
            dest.delete()
            throw IllegalStateException("La copie de la vidéo finale dans Movies/VitrineVideo est incomplète")
        }
        return dest.absolutePath
    }
    /**
     * Confirme qu'une sauvegarde existante désigne toujours une vidéo complète.
     *
     * Pour MediaStore, la lecture se fait par le nom et le dossier public. La
     * taille et l'état IS_PENDING ne suffisent PAS : l'empreinte SHA-256 de la
     * copie publiée est vérifiée contre l'empreinte attendue. Pour Android < Q,
     * l'emplacement historique est un fichier absolu, vérifié de la même façon.
     * Aucun chemin privé n'est accepté comme preuve de sauvegarde publique.
     */
    fun verifyPublishedFinalVideo(
        context: Context,
        publishedLocation: String,
        expectedLength: Long,
        expectedSha256: String
    ): Boolean {
        if (expectedLength <= 0L || publishedLocation.isBlank()) return false
        val expectedFingerprint = expectedSha256.trim().lowercase()
        if (!Regex("^[0-9a-f]{64}$").matches(expectedFingerprint)) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val prefix = Environment.DIRECTORY_MOVIES + "/VitrineVideo/"
            if (!publishedLocation.startsWith(prefix)) return false
            val displayName = publishedLocation.removePrefix(prefix)
            if (displayName.isBlank() || displayName.contains('/') || displayName.contains('\\') || displayName.contains("..")) return false
            val resolver = context.contentResolver
            val selection = MediaStore.Video.Media.DISPLAY_NAME + "=? AND " + MediaStore.Video.Media.RELATIVE_PATH + "=?"
            resolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Video.Media._ID, MediaStore.Video.Media.SIZE, MediaStore.Video.Media.IS_PENDING),
                selection,
                arrayOf(displayName, Environment.DIRECTORY_MOVIES + "/VitrineVideo/"),
                null
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val pendingIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.IS_PENDING)
                while (cursor.moveToNext()) {
                    if (cursor.getLong(sizeIndex) != expectedLength || cursor.getInt(pendingIndex) != 0) continue
                    val id = cursor.getLong(idIndex)
                    val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI.buildUpon()
                        .appendPath(id.toString()).build()
                    val actual = sha256OfContentUri(resolver, uri) ?: return false
                    if (actual == expectedFingerprint) return true
                }
            }
            return false
        }
        val file = File(publishedLocation)
        if (!file.isFile || file.length() != expectedLength || !file.canRead()) return false
        val actual = runCatching {
            java.security.MessageDigest.getInstance("SHA-256").digest(file.inputStream().readBytes())
                .joinToString("") { "%02x".format(it) }
        }.getOrNull() ?: return false
        return actual == expectedFingerprint
    }

    /** Empreinte SHA-256 d'un flux MediaStore (copie publiée). */
    private fun sha256OfContentUri(resolver: android.content.ContentResolver, uri: android.net.Uri): String? {
        return runCatching {
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            resolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                }
            } ?: return null
            val bytes = digest.digest()
            bytes.joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }
}
