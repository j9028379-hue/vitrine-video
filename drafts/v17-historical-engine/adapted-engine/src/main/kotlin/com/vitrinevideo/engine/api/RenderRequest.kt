package com.vitrinevideo.engine.api

import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import com.vitrinevideo.engine.interpreter.LayeredMontageSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.RenderRotationMetadata
import java.io.File
import java.util.UUID

data class CaptureClip(
    val sceneId: String,
    val file: File,
    val expectedSha256: String,
    val validated: Boolean = true,
    val sessionId: String = ""
)

data class RenderRequest(
    val templateId: String,
    val templateVersion: String,
    val partitionJsonFile: File,
    val audioProfileJsonFile: File?,
    val resourcesDir: File,
    val responses: Map<String, String>,
    val captures: List<CaptureClip>,
    val visitedScreens: List<Int> = emptyList(),
    val expectedScreenCount: Int? = null,
    val outputDir: File,
    val rotationDbFile: File,
    val manifestJsonFile: File? = null,
    val jobJsonRaw: String? = null,
    val sessionId: String = "",
    val rejectedPreviousSessionIds: Set<String> = emptySet(),
    val rejectedPreviousCaptureSha256s: Set<String> = emptySet(),
    /** Pre-parsed IR from a verified package; avoids re-parsing derived adapters. */
    val preparsedPlan: RenderPlan? = null,
    val preparsedAudioProfile: AudioProfileSpec? = null,
    /** Package that owns the fonts of the montage in use; a borrowed montage keeps its own. */
    val montageFontsDir: File = resourcesDir,
    /** Lossless source plan for the generic multi-sequence compositor; null on legacy packages. */
    val layeredMontageSpec: LayeredMontageSpec? = null,
    /** Business identity and durable rotation assignment; distinct from templateId (package plan identity). */
    val targetTemplateId: String = templateId,
    val sourceStyleTemplateId: String = templateId,
    val montageProfileId: String = "native_$templateId",
    val adapterId: String = "native",
    val rotationSlot: Int = 1,
    val rotationCatalogueVersion: String = "legacy-unassigned",
    val rotationReservationId: String = "",
    val creationId: String = sessionId,
    val requestId: String = UUID.randomUUID().toString(),
    val fourValidatedTakeIds: List<String> = emptyList(),
    val musicTrackId: String = "",
    val musicAssetSha256: String = "",
    val musicLicenceId: String = "",
    val musicCatalogueVersion: String = "",
    val musicRotationSlot: Int = 0,
    val musicRotationReservationId: String = "",
    val rotationMetadata: RenderRotationMetadata? = null
)
