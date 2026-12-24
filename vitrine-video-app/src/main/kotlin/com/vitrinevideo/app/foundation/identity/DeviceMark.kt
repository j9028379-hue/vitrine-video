package com.vitrinevideo.app.foundation.identity

import java.security.MessageDigest

/**
 * Mark of this phone for the server, NOT read by any screen yet. It survives a reinstall and serves only to avoid
 * giving the three free videos and the partner discount twice. It never gives back credits or a Pass.
 * Source at integration: Settings.Secure.ANDROID_ID, which Android gives per app without any permission.
 */
object DeviceMark {
    /** Null when Android has no usable identifier. The identifier itself never leaves the phone. */
    fun of(androidId: String?): String? {
        val value = androidId?.trim()?.lowercase()?.takeIf { it.length >= 8 && it != SHARED_BY_FAULTY_PHONES } ?: return null
        return MessageDigest.getInstance("SHA-256").digest("vitrine-video-free-offer|$value".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    private const val SHARED_BY_FAULTY_PHONES = "9774d56d682e549c"
}
