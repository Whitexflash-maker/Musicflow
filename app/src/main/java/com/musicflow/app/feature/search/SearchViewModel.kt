package com.musicflow.app.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicflow.app.domain.model.Song
import com.musicflow.app.domain.repository.SongRepository
import com.musicflow.app.playback.PlayerConnection
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerConnection: PlayerConnection,
) : ViewModel() {

    private val songs = MutableStateFlow<List<Song>>(emptyList())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val results: StateFlow<List<Song>> = combine(songs, _query, ::searchSongs)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentMediaId: StateFlow<String?> = playerConnection.state
        .map { it.mediaId }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Reads the songs on the device. Call this once the audio permission is granted. */
    fun load() {
        viewModelScope.launch {
            songs.value = try {
                songRepository.getSongs()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun play(songs: List<Song>, index: Int) = playerConnection.playQueue(songs, index)
}
