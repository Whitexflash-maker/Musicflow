package com.musicflow.app.playback

/** One song in the playback queue. [index] is its position in the player's playlist. */
data class QueueItem(
    val index: Int,
    val mediaId: String,
    val title: String,
    val artist: String?,
    val artworkUri: String?,
)
