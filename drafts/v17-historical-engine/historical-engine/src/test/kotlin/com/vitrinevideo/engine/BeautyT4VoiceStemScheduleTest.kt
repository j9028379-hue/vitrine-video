package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.UniversalCaptureAudioComposer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BeautyT4VoiceStemScheduleTest {
    @Test
    fun captureVoiceStaysAtNaturalSpeedAcrossTheThirtySecondMusicBed() {
        val windows = UniversalCaptureAudioComposer.beautyT4VoiceOutputWindows(
            sceneDurationFrames = listOf(150, 360, 210, 180),
            totalFrames = 900
        )
        assertEquals(listOf(0 until 150, 150 until 510, 510 until 720, 720 until 900), windows)
        assertEquals(900, windows.sumOf { it.count() })
    }

    @Test
    fun voiceScheduleRejectsAnyPlanThatWouldNeedToStretchOrCutCaptureSpeech() {
        assertThrows(IllegalArgumentException::class.java) {
            UniversalCaptureAudioComposer.beautyT4VoiceOutputWindows(
                sceneDurationFrames = listOf(150, 360, 210, 179),
                totalFrames = 900
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            UniversalCaptureAudioComposer.beautyT4VoiceOutputWindows(
                sceneDurationFrames = listOf(150, 0, 210, 180),
                totalFrames = 540
            )
        }
    }
}
