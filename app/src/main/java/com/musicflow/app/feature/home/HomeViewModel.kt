package com.musicflow.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicflow.app.domain.model.Song
import com.musicflow.app.domain.repository.SongRepository
import com.musicflow.app.playback.PlayerConnection
import com.musicflow.app.playback.RecentlyPlayed
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerConnection: PlayerConnection,
    recentlyPlayed: RecentlyPlayed,
) : ViewModel() {

    val recentIds: StateFlow<List<String>> = recentlyPlayed.ids

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    val currentMediaId: StateFlow<String?> = playerConnection.state
        .map { it.mediaId }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Reads the songs on the device. Call this once the audio permission is granted. */
    fun load() {
        viewModelScope.launch {
            _songs.value = try {
                songRepository.getSongs()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    fun play(songs: List<Song>, index: Int) = playerConnection.playQueue(songs, index)
}