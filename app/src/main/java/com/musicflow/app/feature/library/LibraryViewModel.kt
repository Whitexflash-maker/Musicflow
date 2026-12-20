package com.musicflow.app.feature.library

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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LibraryUiState {
    data object Loading : LibraryUiState
    data object Empty : LibraryUiState
    data object Error : LibraryUiState
    data class Ready(val songs: List<Song>) : LibraryUiState
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerConnection: PlayerConnection,
) : ViewModel() {

    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState.Loading)
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    /** Only the id of the current song, so the list does not redraw on every progress update. */
    val currentMediaId: StateFlow<String?> = playerConnection.state
        .map { it.mediaId }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Reads the songs on the device. Call this once the audio permission is granted. */
    fun load() {
        viewModelScope.launch {
            _uiState.value = LibraryUiState.Loading
            _uiState.value = try {
                val songs = songRepository.getSongs()
                if (songs.isEmpty()) LibraryUiState.Empty else LibraryUiState.Ready(songs)
            } catch (e: Exception) {
                LibraryUiState.Error
            }
        }
    }

    fun play(songs: List<Song>, index: Int) = playerConnection.playQueue(songs, index)
}
