package com.musicflow.app.data.local

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.musicflow.app.domain.model.Song
import com.musicflow.app.domain.repository.SongRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads the music files that the user has on the device, through MediaStore. */
@Singleton
class MediaStoreSongRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : SongRepository {

    override suspend fun getSongs(): List<Song> = withContext(Dispatchers.IO) { querySongs() }

    private fun querySongs(): List<Song> {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val songs = ArrayList<Song>()
        context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                songs.add(
                    Song(
                        id = id,
                        title = cursor.getString(titleColumn)?.takeIf { it.isNotBlank() } ?: "Untitled",
                        artist = cursor.getString(artistColumn).cleanTag(),
                        album = cursor.getString(albumColumn).cleanTag(),
                        durationMs = cursor.getLong(durationColumn),
                        uri = ContentUris.withAppendedId(collection, id).toString(),
                        artworkUri = ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString(),
                        dateAddedSec = cursor.getLong(dateAddedColumn),
                    ),
                )
            }
        }
        return songs
    }

    /** MediaStore uses "<unknown>" for a missing tag; treat that and blanks as no value. */
    private fun String?.cleanTag(): String? =
        this?.takeUnless { it.isBlank() || it == MediaStore.UNKNOWN_STRING }

    private companion object {
        val ALBUM_ART_URI: Uri = Uri.parse("content://media/external/audio/albumart")
    }
}