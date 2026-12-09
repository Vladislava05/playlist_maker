package ru.kater1nart.playlistmaker

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.kater1nart.playlistmaker.data.repository.TracksRepositoryImpl
import ru.kater1nart.playlistmaker.data.network.DemoNetworkClient
import ru.kater1nart.playlistmaker.presentation.details.TrackDetailsViewModel
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistsState
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.ui.details.DetailsScreen
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.repository.SearchHistoryRepositoryImpl
import ru.kater1nart.playlistmaker.domain.api.TracksRepository
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.search.SearchViewModel
import ru.kater1nart.playlistmaker.ui.TrackArtwork
import ru.kater1nart.playlistmaker.ui.search.SearchScreen
import java.io.File
import java.io.IOException

class NetworkPresentationTest {
    @get:Rule val compose = createComposeRule()
    @Test fun retryRepeatsFailedQueryThenClearRemovesFocusAndResults() {
        val calls = mutableListOf<String>()
        val repository = TracksRepository { query ->
            calls.add(query)
            if (calls.size == 1) throw IOException("offline")
            listOf(Track(987654321,"Network Song","Queen","03:00"))
        }
        lateinit var vm: SearchViewModel
        val store = ViewModelStore()
        compose.runOnUiThread { vm = SearchViewModel(repository, SavedStateHandle(), historyRepository = SearchHistoryRepositoryImpl(DatabaseMock(false)));store.put("search",vm) }
        try {
            compose.setContent { SearchScreen(vm, {}, {}) }
            compose.onNodeWithTag("search_query").performTextInput("Queen")
            compose.onNodeWithContentDescription("Искать треки").performClick()
            compose.waitUntil(5000) { compose.onAllNodesWithText("Обновить").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Обновить").performClick()
            compose.waitUntil(5000) { compose.onAllNodesWithText("Network Song").fetchSemanticsNodes().isNotEmpty() }
            assertEquals(listOf("Queen","Queen"), calls)
            compose.onNodeWithTag("search_query").performClick()
            compose.onNodeWithContentDescription("Очистить поиск").performClick()
            compose.onNodeWithTag("search_query").assertIsNotFocused()
            compose.onNodeWithText("Network Song").assertDoesNotExist()
        } finally { compose.runOnUiThread { store.clear() } }
    }
    @Test fun compactTrackDetailsKeepFavoriteAndPlaylistActionsReachable() {
        val db = DatabaseMock(false)
        val playlistId = kotlinx.coroutines.runBlocking { db.addNewPlaylist("Compact playlist","",null) }
        val store = ViewModelStore()
        lateinit var vm: TrackDetailsViewModel
        compose.runOnUiThread {
            vm = TrackDetailsViewModel(Track(987,"Song","Artist","03:00"),TracksRepositoryImpl(DemoNetworkClient(),db))
            store.put("details",vm)
        }
        try {
            compose.setContent {
                Box(Modifier.height(430.dp)) {
                    DetailsScreen(vm,PlaylistsState(loading=false,playlists=listOf(Playlist(playlistId,"Compact playlist",""))), {})
                }
            }
            compose.waitUntil(5000) { !vm.state.value.loading }
            compose.onNodeWithContentDescription("Добавить в избранное").performScrollTo().assertIsDisplayed().performClick()
            compose.waitUntil(5000) { vm.state.value.track.favorite }
            compose.onNodeWithContentDescription("Добавить в плейлист").performScrollTo().assertIsDisplayed().performClick()
            compose.onNodeWithText("Compact playlist").assertIsDisplayed().performClick()
            compose.waitUntil(5000) { vm.state.value.additionVersion == 1L }
        } finally { compose.runOnUiThread { store.clear() } }
    }
    @Test fun absentArtworkShowsPlaceholder() {
        compose.setContent { TrackArtwork(null) }
        compose.onNodeWithTag("artwork_placeholder").assertExists()
    }
    @Test fun unreadableImageFileKeepsPlaceholder() {
        compose.setContent { TrackArtwork("file:///missing-cover.png") }
        compose.waitForIdle()
        compose.onNodeWithTag("artwork_placeholder").assertExists()
    }
    @Test fun existingImageFileLoadsInsteadOfPlaceholder() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.cacheDir, "test-cover.png")
        Bitmap.createBitmap(10,10,Bitmap.Config.ARGB_8888).also { bitmap ->
            bitmap.eraseColor(android.graphics.Color.RED)
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) };bitmap.recycle()
        }
        try {
            compose.setContent { TrackArtwork(file.toURI().toString()) }
            compose.waitUntil(5000) { compose.onAllNodesWithTag("artwork_loaded").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("artwork_placeholder").assertDoesNotExist()
        } finally { file.delete() }
    }
}
