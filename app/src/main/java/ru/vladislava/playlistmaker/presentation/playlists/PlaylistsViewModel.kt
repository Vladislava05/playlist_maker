package ru.kater1nart.playlistmaker.presentation.playlists
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.api.TracksLibraryRepository
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track

data class PlaylistsState(val loading: Boolean = true, val playlists: List<Playlist> = emptyList(), val error: Boolean = false, val deletingIds: Set<Long> = emptySet(), val deleteError: Boolean = false)
class PlaylistsViewModel(private val repository: PlaylistsRepository, private val tracks: TracksLibraryRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    private val mutableState = MutableStateFlow(PlaylistsState())
    val state = mutableState.asStateFlow()
    private val favorites = MutableStateFlow<List<Track>>(emptyList())
    val favoriteList = favorites.asStateFlow()
    private val favoriteLoadingState = MutableStateFlow(true)
    val favoriteLoading = favoriteLoadingState.asStateFlow()
    private val favoriteErrorState = MutableStateFlow(false)
    val favoriteLoadFailed = favoriteErrorState.asStateFlow()

    fun deletePlaylist(id: Long) {
        if (id in mutableState.value.deletingIds || mutableState.value.playlists.none { it.id == id }) return
        mutableState.update { it.copy(deletingIds = it.deletingIds + id, deleteError = false) }
        viewModelScope.launch(dispatcher) {
            try { repository.deletePlaylistById(id) }
            catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { mutableState.update { it.copy(deleteError = true) } }
            finally { mutableState.update { it.copy(deletingIds = it.deletingIds - id) } }
        }
    }
    init {
        viewModelScope.launch {
            repository.getAllPlaylists().flowOn(dispatcher)
                .catch { mutableState.update { it.copy(loading = false, error = true) } }
                .collect { mutableState.update { current -> current.copy(loading = false, playlists = it) } }
        }
        viewModelScope.launch {
            tracks.getFavoriteTracks().flowOn(dispatcher)
                .catch { favoriteErrorState.value = true; favoriteLoadingState.value = false }
                .collect { favorites.value = it; favoriteLoadingState.value = false }
        }
    }
    fun removeFavorite(track: Track) {
        viewModelScope.launch(dispatcher) {
            try { tracks.updateTrackFavoriteStatus(track, false) }
            catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { favoriteErrorState.value = true }
        }
    }

}
