package ru.kater1nart.playlistmaker.presentation.playlists
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.api.CoverImageImporter

data class NewPlaylistState(val saving: Boolean = false, val savedId: Long? = null, val error: Boolean = false,
    val coverImageUri: String? = null, val importingCover: Boolean = false, val coverError: Boolean = false)
class NewPlaylistViewModel(private val repository: PlaylistsRepository, private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coverImporter: CoverImageImporter) : ViewModel() {
    private val mutableState = MutableStateFlow(NewPlaylistState())
    val state = mutableState.asStateFlow()

    fun save(name: String, description: String) {
        if (name.isBlank() || state.value.saving || state.value.importingCover || state.value.savedId != null) return
        mutableState.value = state.value.copy(saving = true, error = false)
        viewModelScope.launch {
            try {
                val id = withContext(dispatcher) { repository.addNewPlaylist(name.trim(), description, state.value.coverImageUri) }
                mutableState.value = state.value.copy(saving = false, savedId = id)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { mutableState.value = state.value.copy(saving = false, error = true) }
        }
    }
    fun selectCover(uri: String?) {
        if (uri == null || state.value.importingCover || state.value.saving || state.value.savedId != null) return
        mutableState.value = state.value.copy(importingCover = true, coverError = false)
        viewModelScope.launch {
            var pendingUri: String? = null
            try {
                withContext(dispatcher) { pendingUri = coverImporter.importImage(uri) }
                val oldUri = state.value.coverImageUri
                mutableState.value = state.value.copy(coverImageUri = pendingUri, importingCover = false)
                pendingUri = null
                if (oldUri != null) withContext(kotlinx.coroutines.NonCancellable + dispatcher) { coverImporter.discardImage(oldUri) }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { mutableState.value = state.value.copy(importingCover = false, coverError = true) }
            finally {
                pendingUri?.let { unused -> withContext(kotlinx.coroutines.NonCancellable + dispatcher) { coverImporter.discardImage(unused) } }
            }
        }
    }
    override fun onCleared() {
        // Wait for cancelled imports/saves to finish before disposing their draft.
        viewModelScope.coroutineContext.job.invokeOnCompletion {
            if (state.value.savedId == null) state.value.coverImageUri?.let { unused ->
                kotlinx.coroutines.CoroutineScope(dispatcher).launch {
                    try { coverImporter.discardImage(unused) } catch (_: java.io.IOException) { /* Keep inaccessible files rather than crash on exit. */ }
                }
            }
        }
        super.onCleared()
    }
}
