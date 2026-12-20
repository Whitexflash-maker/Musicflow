package com.musicflow.app.domain.repository

import com.musicflow.app.domain.model.Song

/**
 * A source of songs. The device library is the first implementation; further legal
 * providers can implement the same interface later.
 */
interface SongRepository {
    suspend fun getSongs(): List<Song>
}
