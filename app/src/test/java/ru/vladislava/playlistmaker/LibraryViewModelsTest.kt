package ru.kater1nart.playlistmaker

import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.network.DemoNetworkClient
import ru.kater1nart.playlistmaker.data.repository.*
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.playlists.*
import ru.kater1nart.playlistmaker.presentation.details.TrackDetailsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelsTest {
    private lateinit var dispatcher: TestDispatcher
    @Before fun mainDispatcher() { dispatcher = StandardTestDispatcher(); Dispatchers.setMain(dispatcher) }
    @After fun resetDispatcher() = Dispatchers.resetMain()
    private val track = Track(1, "Yesterday", "The Beatles", "02:05")
    private fun tracks(db: DatabaseMock) = TracksRepositoryImpl(DemoNetworkClient(), db)

    @Test fun playlistsAndFavoritesLoadAndReflectSharedDatabaseUpdates() = runTest {
        val db = DatabaseMock(false)
        val repo = PlaylistsRepositoryImpl(db)
        val vm = PlaylistsViewModel(repo, tracks(db), dispatcher)
        assertTrue(vm.state.value.loading)
        advanceUntilIdle()
        assertFalse(vm.state.value.loading)
        repo.addNewPlaylist("Road", "Car")
        db.updateTrackFavoriteStatus(track, true)
        advanceUntilIdle()
        assertEquals("Road", vm.state.value.playlists.single().name)
        assertTrue(vm.favoriteList.value.single().favorite)
    }
    @Test fun savePersistsNameAndDescriptionAndIgnoresRepeatedTap() = runTest {
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        val vm = NewPlaylistViewModel(repo, dispatcher, ru.kater1nart.playlistmaker.domain.api.CoverImageImporter { error("No image expected") })
        vm.save("  Road  ", "Driving"); vm.save("Road", "Driving")
        assertTrue(vm.state.value.saving)
        advanceUntilIdle()
        assertNotNull(vm.state.value.savedId)
        val saved = repo.getAllPlaylists().first().single()
        assertEquals("Road", saved.name); assertEquals("Driving", saved.description)
    }
    @Test fun blankNameLeavesStorageEmpty() = runTest {
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        val vm = NewPlaylistViewModel(repo, dispatcher, ru.kater1nart.playlistmaker.domain.api.CoverImageImporter { error("No image expected") })
        vm.save("   ", ""); advanceUntilIdle()
        assertNull(vm.state.value.savedId); assertFalse(vm.state.value.saving)
        assertTrue(repo.getAllPlaylists().first().isEmpty())
    }
    @Test fun favoriteReadsStoredStatusAndToggleSurvivesReopening() = runTest {
        val db = DatabaseMock(false)
        db.updateTrackFavoriteStatus(track, true)
        val vm = TrackDetailsViewModel(track, tracks(db), dispatcher)
        advanceUntilIdle()
        assertFalse(vm.state.value.loading); assertTrue(vm.state.value.track.favorite)
        vm.toggleFavorite(); advanceUntilIdle()
        assertFalse(vm.state.value.track.favorite)
        val reopened = TrackDetailsViewModel(track.copy(favorite=true), tracks(db), dispatcher)
        advanceUntilIdle()
        assertFalse(reopened.state.value.track.favorite)
    }
    @Test fun apiTrackKeepsItsIdentityArtworkAndDurationWhenNamesMatchStoredSong() = runTest {
        val db = DatabaseMock(false)
        db.updateTrackFavoriteStatus(track,true)
        val real = track.copy(id=999, trackTime="03:30", image="https://example.com/new.jpg")
        val vm = TrackDetailsViewModel(real, tracks(db), dispatcher)
        advanceUntilIdle()
        assertEquals(real,vm.state.value.track)
        val id = db.addNewPlaylist("API songs","",null)
        vm.addToPlaylist(db.getPlaylist(id).first()!!);advanceUntilIdle()
        assertEquals(listOf(real),db.getPlaylist(id).first()!!.tracks)
    }
    @Test fun addingSameTrackTwiceProducesOneMembershipAndCompletionFeedback() = runTest {
        val db = DatabaseMock(false)
        val id = db.addNewPlaylist("Road", "", null)
        val playlist = db.getPlaylist(id).first()!!
        val vm = TrackDetailsViewModel(track, tracks(db), dispatcher)
        advanceUntilIdle()
        vm.addToPlaylist(playlist); advanceUntilIdle()
        assertEquals(1L, vm.state.value.additionVersion)
        assertEquals("Road", vm.state.value.addedPlaylistName)
        vm.addToPlaylist(playlist); advanceUntilIdle()
        assertEquals(2L, vm.state.value.additionVersion)
        assertTrue(vm.state.value.alreadyAdded)
        assertEquals(1, db.getPlaylist(id).first()!!.tracks.size)
    }
    @Test fun clearingCreationViewModelCancelsPendingSave() = runTest {
        val db = DatabaseMock(false)
        val delegate = PlaylistsRepositoryImpl(db)
        val repo = object : PlaylistsRepository by delegate {
            override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?): Long {
                delay(1000)
                return delegate.addNewPlaylist(name, description, coverImageUri)
            }
        }
        val vm = NewPlaylistViewModel(repo, dispatcher, ru.kater1nart.playlistmaker.domain.api.CoverImageImporter { error("No image expected") })
        val store = ViewModelStore(); store.put("create", vm)
        vm.save("Road", ""); runCurrent()
        assertTrue(vm.state.value.saving)
        store.clear(); advanceUntilIdle()
        assertTrue(db.getAllPlaylists().first().isEmpty())
    }
    @Test fun coverImportBlocksSaveThenPersistsLocalUriAndCancelKeepsSelection() = runTest {
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        val pending = kotlinx.coroutines.CompletableDeferred<String>()
        val vm = NewPlaylistViewModel(repo, dispatcher, ru.kater1nart.playlistmaker.domain.api.CoverImageImporter { pending.await() })
        vm.selectCover("content://gallery/1"); runCurrent()
        vm.save("Cover", ""); advanceUntilIdle()
        assertTrue(repo.getAllPlaylists().first().isEmpty())
        pending.complete("file:///private/cover.png"); advanceUntilIdle()
        vm.selectCover(null)
        assertEquals("file:///private/cover.png", vm.state.value.coverImageUri)
        vm.save("Cover", ""); advanceUntilIdle()
        assertEquals("file:///private/cover.png", repo.getAllPlaylists().first().single().coverImageUri)
    }
    @Test fun failedReplacementPreservesExistingCoverAndAllowsRetry() = runTest {
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        val vm = NewPlaylistViewModel(repo, dispatcher, ru.kater1nart.playlistmaker.domain.api.CoverImageImporter {
            if (it=="bad") throw java.io.IOException("Unavailable")
            "file:///private/$it.png"
        })
        vm.selectCover("first"); advanceUntilIdle()
        vm.selectCover("bad"); advanceUntilIdle()
        assertTrue(vm.state.value.coverError);assertFalse(vm.state.value.importingCover)
        assertEquals("file:///private/first.png",vm.state.value.coverImageUri)
        vm.selectCover("second"); advanceUntilIdle()
        assertFalse(vm.state.value.coverError)
        vm.save("Cover", ""); advanceUntilIdle()
        assertEquals("file:///private/second.png",repo.getAllPlaylists().first().single().coverImageUri)
    }

    @Test fun replacingAndAbandoningDraftDiscardsOnlyUnsavedCoverFiles() = runTest {
        val removed = mutableListOf<String>()
        val importer = object : ru.kater1nart.playlistmaker.domain.api.CoverImageImporter {
            override suspend fun importImage(sourceUri: String) = "file:///private/$sourceUri.png"
            override suspend fun discardImage(localUri: String) { removed += localUri }
        }
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        val vm = NewPlaylistViewModel(repo, dispatcher, importer)
        val store = ViewModelStore();store.put("draft",vm)
        vm.selectCover("first");advanceUntilIdle()
        vm.selectCover("second");advanceUntilIdle()
        assertEquals(listOf("file:///private/first.png"),removed)
        store.clear();advanceUntilIdle()
        assertEquals(listOf("file:///private/first.png","file:///private/second.png"),removed)
        val savedVm = NewPlaylistViewModel(repo, dispatcher, importer)
        val savedStore=ViewModelStore();savedStore.put("saved",savedVm)
        savedVm.selectCover("saved");advanceUntilIdle();savedVm.save("Saved","");advanceUntilIdle()
        savedStore.clear();advanceUntilIdle()
        assertFalse(removed.contains("file:///private/saved.png"))
    }

}
