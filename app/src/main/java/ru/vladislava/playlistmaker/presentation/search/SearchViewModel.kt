package ru.kater1nart.playlistmaker.presentation.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import ru.kater1nart.playlistmaker.domain.api.SearchHistoryRepository
import ru.kater1nart.playlistmaker.domain.api.TracksRepository

@OptIn(FlowPreview::class)
class SearchViewModel(private val repository: TracksRepository, private val savedState: SavedStateHandle,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val historyRepository: SearchHistoryRepository
) : ViewModel() {
    private val state = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState = state.asStateFlow()
    val query = savedState.getStateFlow("query", "")
    private var searchJob: Job? = null
    private var lastRequested: String? = null
    private var screenActive = true
    private val historyState = MutableStateFlow<List<String>>(emptyList())
    val history = historyState.asStateFlow()
    private val historyLoadJob: Job

    init {
        historyLoadJob = viewModelScope.launch {
            historyState.value = withContext(ioDispatcher) { historyRepository.getHistory() }
        }
        viewModelScope.launch {
            // StateFlow already suppresses unchanged input. Deduplicating after debounce
            // would drop edit-away/revert and clear/reselect after resetting the result.
            query.debounce(1000).collect { value ->
                if (screenActive && value.isNotBlank() && value.trim() != lastRequested) searchTracks(value)
            }
        }
    }

    fun onScreenEntered() {
        screenActive = true
        if (query.value.isNotBlank() && state.value == SearchState.Initial) searchTracks(query.value)
    }

    fun onScreenLeft() {
        screenActive = false
        searchJob?.cancel()
        if (state.value == SearchState.Searching) state.value = SearchState.Initial
    }

    fun onQueryChange(value: String) {
        if (value == query.value) return
        searchJob?.cancel()
        lastRequested = null
        savedState["query"] = value
        state.value = SearchState.Initial
    }

    fun searchTracks(value: String) {
        searchJob?.cancel()
        if (value.isBlank()) { clearSearch(); return }
        savedState["query"] = value
        lastRequested = value.trim()
        searchJob = viewModelScope.launch {
            state.value = SearchState.Searching
            try {
                historyLoadJob.cancelAndJoin()
                historyState.value = withContext(ioDispatcher) {
                    historyRepository.addToHistory(value.trim())
                    historyRepository.getHistory()
                }
                val tracks = withContext(ioDispatcher) { repository.searchTracksContains(value.trim()) }
                state.value = if (tracks.isEmpty()) SearchState.Fail(SearchError.EMPTY) else SearchState.Success(tracks)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.value = SearchState.Fail(SearchError.UNAVAILABLE)
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        lastRequested = null
        savedState["query"] = ""
        state.value = SearchState.Initial
    }
}
