package com.vitrinevideo.app.bridge

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Miroir fichier borné des diagnostics audio.
 *
 * La source principale reste logcat (tags VitrineAudioServe pour les requêtes
 * servies aux voix intégrées, VitrineAudioDiag pour les événements média et
 * le cycle de vie) ; ce fichier `files/audio-diag.log` en conserve une copie
 * horodatée sur l'appareil pour reconstruction a posteriori des lectures.
 * Rotation simple : au-delà de 512 Ko, seuls les 256 derniers Ko sont gardés.
 * Aucune donnée personnelle ou commerciale : chemins d'assets locaux, états
 * média, positions et codes d'erreur uniquement. Toute erreur d'écriture est
 * silencieusement ignorée — le diagnostic ne doit jamais perturber la lecture.
 */
internal object AudioDiagFile {
    private const val NAME = "audio-diag.log"
    private const val MAX_BYTES = 512 * 1024
    private const val KEEP_BYTES = 256 * 1024
    private val stampFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    @Synchronized
    fun append(context: Context, line: String) {
        try {
            val file = File(context.filesDir, NAME)
            file.appendText("[" + stampFormat.format(Date()) + "] " + line + "\n")
            if (file.length() > MAX_BYTES) {
                val all = file.readBytes()
                val from = (all.size - KEEP_BYTES).coerceAtLeast(0)
                file.writeBytes(all.copyOfRange(from, all.size))
            }
        } catch (_: Throwable) {
            // Best effort uniquement.
        }
    }
}
