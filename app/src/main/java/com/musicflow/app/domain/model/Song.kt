package com.musicflow.app.domain.model

/** A playable track. Plain Kotlin on purpose: the domain layer has no Android types. */
data class Song(
    val id: Long,
    val title: String,
    /** Null when the file has no artist tag. The UI shows a localised "Unknown artist". */
    val artist: String?,
    val album: String?,
    val durationMs: Long,
    /** Where the audio can be read from (a content:// URI for device files). */
    val uri: String,
    val artworkUri: String?,
    /** When the file was added to the device (seconds since 1970). */
    val dateAddedSec: Long = 0L,
)