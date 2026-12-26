package com.musicflow.app.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class RecentlyPlayedTest {
    @Test
    fun newestSongComesFirstWithoutDuplicates() {
        assertEquals(listOf("2", "3", "1"), addToHistory(listOf("3", "2", "1"), "2"))
    }

    @Test
    fun historyIsLimited() {
        assertEquals(listOf("4", "3"), addToHistory(listOf("3", "2"), "4", max = 2))
    }
}
