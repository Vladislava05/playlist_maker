package ru.kater1nart.playlistmaker.presentation.playlists

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.model.Playlist

data class PlaylistState(val loading: Boolean = true, val playlist: Playlist? = null, val error: Boolean = false, val deleting: Boolean = false, val deleted: Boolean = false, val deleteError: Boolean = false)
class PlaylistViewModel(private val repository: PlaylistsRepository, private val playlistId: Long, private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    private val mutableState = MutableStateFlow(PlaylistState())
    val state = mutableState.asStateFlow()
    fun deletePlaylist() {
        if (mutableState.value.deleting || mutableState.value.deleted || mutableState.value.playlist == null) return
        mutableState.update { it.copy(deleting = true, deleteError = false) }
        viewModelScope.launch(dispatcher) {
            try {
                repository.deletePlaylistById(playlistId)
                mutableState.update { it.copy(deleting = false, deleted = true) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { mutableState.update { it.copy(deleting = false, deleteError = true) } }
        }
    }
    init {
        viewModelScope.launch {
            repository.getPlaylist(playlistId).flowOn(dispatcher)
                .catch { mutableState.update { it.copy(loading = false, error = true) } }
                .collect { mutableState.update { current -> current.copy(loading = false, playlist = it) } }
        }
    }
}
