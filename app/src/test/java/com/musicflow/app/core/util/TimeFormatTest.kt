package com.musicflow.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("3:24", formatDuration(204_000L))
    }

    @Test
    fun padsSecondsWithZero() {
        assertEquals("0:05", formatDuration(5_000L))
    }

    @Test
    fun formatsHoursWhenLong() {
        assertEquals("1:02:03", formatDuration(3_723_000L))
    }

    @Test
    fun negativeBecomesZero() {
        assertEquals("0:00", formatDuration(-1_000L))
    }

    @Test
    fun ignoresPartialSeconds() {
        assertEquals("0:01", formatDuration(1_999L))
    }
}
