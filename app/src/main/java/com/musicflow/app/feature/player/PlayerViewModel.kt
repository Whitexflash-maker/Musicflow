package com.musicflow.app.feature.player

import androidx.lifecycle.ViewModel
import com.musicflow.app.playback.PlaybackState
import com.musicflow.app.playback.PlayerConnection
import com.musicflow.app.playback.QueueItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val connection: PlayerConnection,
) : ViewModel() {

    val state: StateFlow<PlaybackState> = connection.state

    val queue: StateFlow<List<QueueItem>> = connection.queue

    init {
        connection.connect()
    }

    fun togglePlayPause() = connection.togglePlayPause()

    fun playAt(index: Int) = connection.playAt(index)

    fun seekTo(positionMs: Long) = connection.seekTo(positionMs)

    fun toggleShuffle() = connection.toggleShuffle()

    fun cycleRepeat() = connection.cycleRepeat()

    fun skipToNext() = connection.skipToNext()

    fun skipToPrevious() = connection.skipToPrevious()
}
