package com.musicflow.app.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class RepeatModeTest {

    @Test
    fun nextCyclesOffAllOneAndBackToOff() {
        assertEquals(RepeatMode.All, RepeatMode.Off.next())
        assertEquals(RepeatMode.One, RepeatMode.All.next())
        assertEquals(RepeatMode.Off, RepeatMode.One.next())
    }

    @Test
    fun playbackStateProgressIsClampedBetweenZeroAndOne() {
        assertEquals(0f, PlaybackState(positionMs = 5_000L, durationMs = 0L).progress, 0f)
        assertEquals(0.5f, PlaybackState(positionMs = 5_000L, durationMs = 10_000L).progress, 0.0001f)
        assertEquals(1f, PlaybackState(positionMs = 20_000L, durationMs = 10_000L).progress, 0f)
    }
}
