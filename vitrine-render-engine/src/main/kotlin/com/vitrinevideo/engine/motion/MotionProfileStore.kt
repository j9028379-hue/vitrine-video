package com.vitrinevideo.engine.motion

import android.content.Context

/**
 * Loads independent Motion profiles from application assets
 * (`motion/profiles/<PACKAGE_ID>.json`), additively to the protected packages.
 *
 * Any failure (missing asset, malformed JSON, unreadable context) resolves to
 * `null`: the render then follows the historical behaviour exactly. Profiles
 * are parsed with [MotionProfileParser], so the safety invariants (attached
 * currency, whole-value reveals) always apply.
 */
object MotionProfileStore {

    const val PROFILE_ASSET_DIR: String = "motion/profiles"

    fun assetPath(packageId: String): String = "$PROFILE_ASSET_DIR/$packageId.json"

    fun load(context: Context, packageId: String): MotionProfile? = try {
        context.assets.open(assetPath(packageId)).bufferedReader(Charsets.UTF_8).use { reader ->
            MotionProfileParser.parse(reader.readText())
        }
    } catch (t: Throwable) {
        null
    }

    /** Parses a profile whose package id must match [expectedPackageId]; null otherwise. */
    fun loadFromText(expectedPackageId: String, jsonText: String): MotionProfile? {
        val profile = MotionProfileParser.parse(jsonText) ?: return null
        return if (profile.packageId == expectedPackageId) profile else null
    }
}
