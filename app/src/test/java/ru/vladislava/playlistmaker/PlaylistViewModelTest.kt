package ru.kater1nart.playlistmaker

import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.repository.PlaylistsRepositoryImpl
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistViewModelTest {
    private lateinit var dispatcher: TestDispatcher
    @Before fun setup() { dispatcher = StandardTestDispatcher(); Dispatchers.setMain(dispatcher) }
    @After fun reset() { Dispatchers.resetMain() }
    @Test fun loadsOnlyRequestedPlaylistAndKeepsItsTracksCurrent() = runTest {
        val db = DatabaseMock(false)
        val id = db.addNewPlaylist("Road", "Car", null)
        db.addNewPlaylist("Other", "", null)
        val vm = PlaylistViewModel(PlaylistsRepositoryImpl(db), id, dispatcher)
        assertTrue(vm.state.value.loading)
        runCurrent()
        assertEquals("Road", vm.state.value.playlist?.name)
        val track = Track(999, "Song", "Artist", "03:00")
        db.addTrackToPlaylist(track, id); runCurrent()
        assertEquals(listOf(track), vm.state.value.playlist?.tracks)
        db.deletePlaylistById(id); runCurrent()
        assertFalse(vm.state.value.loading)
        assertNull(vm.state.value.playlist)
    }
    @Test fun missingPlaylistIsNotAStorageError() = runTest {
        val vm = PlaylistViewModel(PlaylistsRepositoryImpl(DatabaseMock(false)), 44, dispatcher)
        runCurrent()
        assertFalse(vm.state.value.loading);assertFalse(vm.state.value.error);assertNull(vm.state.value.playlist)
    }
    @Test fun storageErrorEndsLoadingWithErrorState() = runTest {
        val delegate = PlaylistsRepositoryImpl(DatabaseMock(false))
        val repository = object : PlaylistsRepository by delegate {
            override fun getPlaylist(id: Long): Flow<Playlist?> = flow { throw IllegalStateException("unavailable") }
        }
        val vm = PlaylistViewModel(repository, 1, dispatcher)
        runCurrent()
        assertFalse(vm.state.value.loading);assertTrue(vm.state.value.error)
    }
    @Test fun clearingViewModelStopsCollectingPlaylist() = runTest {
        var stopped = false
        val delegate = PlaylistsRepositoryImpl(DatabaseMock(false))
        val repository = object : PlaylistsRepository by delegate {
            override fun getPlaylist(id: Long): Flow<Playlist?> = flow {
                try { emit(Playlist(id,"Road",""));awaitCancellation() } finally { stopped = true }
            }
        }
        val vm = PlaylistViewModel(repository, 1, dispatcher)
        val store = ViewModelStore();store.put("playlist",vm)
        runCurrent();store.clear();runCurrent();assertTrue(stopped)
    }
}
