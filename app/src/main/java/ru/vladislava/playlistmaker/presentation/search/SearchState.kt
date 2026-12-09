package ru.kater1nart.playlistmaker.presentation.search

import ru.kater1nart.playlistmaker.domain.model.Track

sealed interface SearchState {
    data object Initial : SearchState
    data object Searching : SearchState
    data class Success(val foundList: List<Track>) : SearchState
    data class Fail(val error: SearchError) : SearchState
}
enum class SearchError { EMPTY, UNAVAILABLE }
