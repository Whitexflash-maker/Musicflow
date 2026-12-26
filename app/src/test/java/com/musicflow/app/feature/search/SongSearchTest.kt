package com.musicflow.app.feature.search

import com.musicflow.app.domain.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class SongSearchTest {
    private fun song(id: Long, title: String, artist: String?) =
        Song(id, title, artist, album = null, durationMs = 0L, uri = "", artworkUri = null)

    private val songs = listOf(
        song(1, "Shape of You", "Ed Sheeran"),
        song(2, "Heat Waves", "Glass Animals"),
        song(3, "Bristi Elei", null),
    )

    @Test
    fun matchesTitleAndArtistIgnoringCase() {
        assertEquals(listOf(1L), searchSongs(songs, "  sheeran SHAPE ").map { it.id })
    }

    @Test
    fun blankQueryMatchesNothing() {
        assertEquals(emptyList<Song>(), searchSongs(songs, "   "))
    }

    @Test
    fun everyWordMustMatch() {
        assertEquals(emptyList<Song>(), searchSongs(songs, "heat sheeran"))
    }
}
