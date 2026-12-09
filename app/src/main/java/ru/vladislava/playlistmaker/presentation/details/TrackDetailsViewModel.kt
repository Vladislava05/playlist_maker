package ru.kater1nart.playlistmaker.presentation.details
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.kater1nart.playlistmaker.domain.api.TracksLibraryRepository
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track

data class TrackDetailsState(val track: Track, val loading: Boolean = true, val busy: Boolean = false,
    val error: Boolean = false, val additionVersion: Long = 0, val addedPlaylistName: String? = null, val alreadyAdded: Boolean = false)
class TrackDetailsViewModel(track: Track, private val repository: TracksLibraryRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    private val mutableState = MutableStateFlow(TrackDetailsState(track))
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getTrackByNameAndArtist(track).flowOn(dispatcher)
                .catch { mutableState.update { it.copy(loading = false, error = true) } }
                .collect { stored -> mutableState.update { it.copy(track = stored ?: track, loading = false) } }
        }
    }

    fun toggleFavorite() {
        val current = state.value
        if (current.loading || current.busy) return
        mutableState.update { it.copy(busy = true, error = false) }
        viewModelScope.launch {
            try {
                val favorite = !current.track.favorite
                withContext(dispatcher) { repository.updateTrackFavoriteStatus(current.track, favorite) }
                mutableState.update { it.copy(track = it.track.copy(favorite = favorite), busy = false) }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { mutableState.update { it.copy(busy = false, error = true) } }
        }
    }

    fun addToPlaylist(playlist: Playlist) {
        val current = state.value
        if (current.loading || current.busy) return
        mutableState.update { it.copy(busy = true, error = false) }
        viewModelScope.launch {
            try {
                val added = withContext(dispatcher) { repository.addTrackToPlaylist(current.track, playlist.id) }
                mutableState.update { it.copy(busy = false, addedPlaylistName = playlist.name,
                    alreadyAdded = !added, additionVersion = it.additionVersion + 1) }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { mutableState.update { it.copy(busy = false, error = true) } }
        }
    }
}
