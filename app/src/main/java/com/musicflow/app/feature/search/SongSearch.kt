package com.musicflow.app.feature.search

import com.musicflow.app.domain.model.Song

/**
 * Songs whose title, artist or album together contain every word of [query], in any order and
 * ignoring upper or lower case. A blank query matches nothing.
 */
fun searchSongs(songs: List<Song>, query: String): List<Song> {
    val words = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    return songs.filter { song ->
        val text = listOfNotNull(song.title, song.artist, song.album).joinToString(" ")
        words.all { text.contains(it, ignoreCase = true) }
    }
}
