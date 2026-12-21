package com.musicflow.app.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.musicflow.app.domain.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The app's connection to the playback service. The UI sends commands here and reads
 * [state]. All calls must happen on the main thread.
 */
@Singleton
class PlayerConnection @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var pendingCommand: ((MediaController) -> Unit)? = null
    private var tickerJob: Job? = null
    private var lastError: String? = null

    private val playerListener = object : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
            lastError = "${error.errorCodeName}: ${error.message.orEmpty()}"
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            lastError = null
        }

        override fun onEvents(player: Player, events: Player.Events) {
            publish(player)
            updateTicker(player.isPlaying)
        }
    }

    /** Connects to the playback service. Safe to call more than once. */
    fun connect() {
        if (controllerFuture != null) return

        val token = SessionToken(context, ComponentName(context, MusicPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                val connected = try {
                    future.get()
                } catch (e: Exception) {
                    // Could not connect; allow a later connect() to try again.
                    controllerFuture = null
                    null
                }
                if (connected != null) {
                    controller = connected
                    connected.addListener(playerListener)
                    publish(connected)
                    updateTicker(connected.isPlaying)
                    pendingCommand?.invoke(connected)
                    pendingCommand = null
                }
            },
            MoreExecutors.directExecutor(),
        )
    }

    /** Replaces the queue with [songs] and starts playing at [startIndex]. */
    fun playQueue(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return
        val items = songs.map { it.toMediaItem() }
        val index = startIndex.coerceIn(0, items.lastIndex)
        lastError = null
        runWhenConnected { player ->
            player.setMediaItems(items, index, C.TIME_UNSET)
            player.prepare()
            player.play()
        }
    }

    fun seekTo(positionMs: Long) = runWhenConnected { player -> player.seekTo(positionMs.coerceAtLeast(0L)) }

    fun toggleShuffle() = runWhenConnected { player ->
        player.shuffleModeEnabled = !player.shuffleModeEnabled
    }

    fun cycleRepeat() = runWhenConnected { player ->
        player.repeatMode = player.repeatMode.toRepeatMode().next().toPlayerRepeatMode()
    }

    fun togglePlayPause() = runWhenConnected { player ->
        if (player.isPlaying) player.pause() else player.play()
    }

    fun skipToNext() = runWhenConnected { player -> player.seekToNext() }

    /** Restarts the song if it has played for a few seconds, otherwise goes to the previous one. */
    fun skipToPrevious() = runWhenConnected { player -> player.seekToPrevious() }

    private fun runWhenConnected(command: (MediaController) -> Unit) {
        val connected = controller
        if (connected != null) {
            command(connected)
        } else {
            pendingCommand = command
            connect()
        }
    }

    private fun publish(player: Player) {
        val item = player.currentMediaItem
        val metadata = item?.mediaMetadata
        val duration = player.duration
        _state.value = PlaybackState(
            mediaId = item?.mediaId?.takeIf { it.isNotEmpty() },
            title = metadata?.title?.toString(),
            artist = metadata?.artist?.toString(),
            artworkUri = metadata?.artworkUri?.toString(),
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = if (duration == C.TIME_UNSET) 0L else duration.coerceAtLeast(0L),
            hasNext = player.hasNextMediaItem(),
            errorMessage = lastError,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode.toRepeatMode(),
        )
    }

    /** Updates the progress only while something is playing, so an idle app does no work. */
    private fun updateTicker(playing: Boolean) {
        if (playing) {
            if (tickerJob?.isActive != true) {
                tickerJob = scope.launch {
                    while (isActive) {
                        delay(PROGRESS_INTERVAL_MS)
                        controller?.let { publish(it) }
                    }
                }
            }
        } else {
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    private fun Int.toRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.All
        Player.REPEAT_MODE_ONE -> RepeatMode.One
        else -> RepeatMode.Off
    }

    private fun RepeatMode.toPlayerRepeatMode(): Int = when (this) {
        RepeatMode.Off -> Player.REPEAT_MODE_OFF
        RepeatMode.All -> Player.REPEAT_MODE_ALL
        RepeatMode.One -> Player.REPEAT_MODE_ONE
    }

    private fun Song.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(artworkUri?.let { Uri.parse(it) })
                    .build(),
            )
            .build()

    private companion object {
        const val PROGRESS_INTERVAL_MS = 500L
    }
}
