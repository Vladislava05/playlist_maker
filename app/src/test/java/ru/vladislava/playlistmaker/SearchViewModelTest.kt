package ru.kater1nart.playlistmaker

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.domain.api.TracksRepository
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.search.*
import java.io.IOException
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.repository.SearchHistoryRepositoryImpl

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private lateinit var dispatcher: TestDispatcher
    @Before fun mainDispatcher() { dispatcher = StandardTestDispatcher(); Dispatchers.setMain(dispatcher) }
    @After fun resetDispatcher() = Dispatchers.resetMain()
    private val track = Track(1, "Yesterday", "The Beatles", "02:05")

    @Test fun repositoryUsesInjectedDispatcher() = runTest {
        var actual: kotlin.coroutines.ContinuationInterceptor? = null
        val vm = SearchViewModel(TracksRepository {
            actual = kotlin.coroutines.coroutineContext[kotlin.coroutines.ContinuationInterceptor]
            emptyList()
        }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.searchTracks("Beatles"); advanceUntilIdle()
        assertSame(dispatcher, actual)
    }
    @Test fun initialThenLoadingThenContent() = runTest {
        val vm = SearchViewModel(TracksRepository { delay(1000); listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        assertEquals(SearchState.Initial, vm.searchScreenState.value)
        vm.searchTracks("Yesterday"); runCurrent()
        assertEquals(SearchState.Searching, vm.searchScreenState.value)
        advanceUntilIdle()
        assertEquals(SearchState.Success(listOf(track)), vm.searchScreenState.value)
    }
    @Test fun emptyResultHasDistinctState() = runTest {
        val vm = SearchViewModel(TracksRepository { emptyList() }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.searchTracks("missing"); advanceUntilIdle()
        assertEquals(SearchState.Fail(SearchError.EMPTY), vm.searchScreenState.value)
    }
    @Test fun sourceFailureIsReported() = runTest {
        val vm = SearchViewModel(TracksRepository { throw IOException("Offline") }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.searchTracks("Yesterday"); advanceUntilIdle()
        assertEquals(SearchState.Fail(SearchError.UNAVAILABLE), vm.searchScreenState.value)
    }
    @Test fun clearingCancelsPendingResult() = runTest {
        val vm = SearchViewModel(TracksRepository { delay(3000); listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Yesterday"); vm.searchTracks(vm.query.value); runCurrent()
        vm.clearSearch(); advanceUntilIdle()
        assertEquals("", vm.query.value)
        assertEquals(SearchState.Initial, vm.searchScreenState.value)
    }
    @Test fun editingQueryCancelsStaleResult() = runTest {
        val vm = SearchViewModel(TracksRepository { query -> delay(3000); listOf(track.copy(trackName=query)) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.searchTracks("Yesterday"); runCurrent(); vm.onQueryChange("Girl"); advanceUntilIdle()
        assertEquals("Girl", vm.query.value)
        assertEquals(SearchState.Success(listOf(track.copy(trackName="Girl"))), vm.searchScreenState.value)
    }
    @Test fun newestSearchWins() = runTest {
        val vm = SearchViewModel(TracksRepository { query -> delay(if(query=="old") 3000 else 100); listOf(track.copy(trackName=query)) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.searchTracks("old"); runCurrent(); vm.searchTracks("new"); advanceUntilIdle()
        assertEquals(SearchState.Success(listOf(track.copy(trackName="new"))), vm.searchScreenState.value)
    }
    @Test fun blankQueryDoesNotCallRepository() = runTest {
        var calls = 0
        val vm = SearchViewModel(TracksRepository { calls++; listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.searchTracks("  "); advanceUntilIdle()
        assertEquals(0, calls)
        assertEquals(SearchState.Initial, vm.searchScreenState.value)
    }
    @Test fun queryIsSavedForRecreation() {
        val handle = SavedStateHandle()
        val vm = SearchViewModel(TracksRepository { emptyList() }, handle, dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Beatles")
        assertEquals("Beatles", handle.get<String>("query"))
    }
    @Test fun typingSearchesOnlyAfterOneSecondOfSilence() = runTest {
        val calls = mutableListOf<String>()
        val vm = SearchViewModel(TracksRepository { calls += it; listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Yesterday")
        runCurrent(); advanceTimeBy(999); runCurrent()
        assertTrue(calls.isEmpty())
        advanceTimeBy(1); runCurrent()
        assertEquals(listOf("Yesterday"), calls)
    }
    @Test fun rapidTypingSearchesOnlyTheFinalQuery() = runTest {
        val calls = mutableListOf<String>()
        val vm = SearchViewModel(TracksRepository { calls += it; listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Y"); runCurrent(); advanceTimeBy(600)
        vm.onQueryChange("Yes"); runCurrent(); advanceTimeBy(600)
        vm.onQueryChange("Yesterday"); advanceUntilIdle()
        assertEquals(listOf("Yesterday"), calls)
    }
    @Test fun clearingBeforeDebouncePreventsSearch() = runTest {
        var calls = 0
        val vm = SearchViewModel(TracksRepository { calls++; listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Yesterday"); runCurrent(); advanceTimeBy(500)
        vm.clearSearch(); advanceUntilIdle()
        assertEquals(0, calls)
        assertEquals(SearchState.Initial, vm.searchScreenState.value)
    }
    @Test fun manualSearchDoesNotAlsoTriggerAutomaticDuplicate() = runTest {
        var calls = 0
        val vm = SearchViewModel(TracksRepository { calls++; delay(3000); listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Yesterday"); vm.searchTracks("Yesterday"); advanceUntilIdle()
        assertEquals(1, calls)
    }

    @Test fun historyIsSharedAcrossSearchViewModels() = runTest {
        val history = SearchHistoryRepositoryImpl(DatabaseMock(false))
        val vm = SearchViewModel(TracksRepository { listOf(track) }, SavedStateHandle(), dispatcher, history)
        vm.searchTracks("Yesterday"); advanceUntilIdle()
        assertEquals(listOf("Yesterday"), vm.history.value)
        val reopened = SearchViewModel(TracksRepository { emptyList() }, SavedStateHandle(), dispatcher, history)
        advanceUntilIdle()
        assertEquals(listOf("Yesterday"), reopened.history.value)
    }
    @Test fun leavingScreenCancelsActiveAndDebouncedSearch() = runTest {
        var calls = 0
        val vm = SearchViewModel(TracksRepository { calls++; delay(3000); listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Yesterday"); runCurrent(); advanceTimeBy(500)
        vm.onScreenLeft(); advanceUntilIdle()
        assertEquals(0, calls)
        vm.onScreenEntered(); runCurrent()
        assertEquals(1, calls)
        vm.onScreenLeft(); advanceUntilIdle()
        assertEquals(SearchState.Initial, vm.searchScreenState.value)
    }

    @Test fun returningToSameQueryAfterQuickEditRestartsSearch() = runTest {
        val calls = mutableListOf<String>()
        val vm = SearchViewModel(TracksRepository { calls += it; listOf(track) }, SavedStateHandle(), dispatcher, SearchHistoryRepositoryImpl(DatabaseMock(false)))
        vm.onQueryChange("Yesterday"); advanceUntilIdle()
        assertEquals(SearchState.Success(listOf(track)), vm.searchScreenState.value)
        vm.onQueryChange("YesterdayX"); runCurrent(); advanceTimeBy(100)
        vm.onQueryChange("Yesterday"); advanceUntilIdle()
        assertEquals(listOf("Yesterday", "Yesterday"), calls)
        assertEquals(SearchState.Success(listOf(track)), vm.searchScreenState.value)
    }

}
