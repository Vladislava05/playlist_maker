package ru.kater1nart.playlistmaker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import ru.kater1nart.playlistmaker.domain.model.*
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistState
import ru.kater1nart.playlistmaker.ui.playlists.PlaylistDetailsScreen

class DeletePlaylistPendingTest {
 @get:Rule val compose=createComposeRule()
 @Test fun pendingDeleteDisablesTrackNavigationAndRepeatedDelete() {
  var opened=0
  val playlist=Playlist(1,"Road","",tracks=listOf(Track(8,"Shared song","Artist","02:00")))
  compose.setContent { PlaylistDetailsScreen(PlaylistState(loading=false,playlist=playlist,deleting=true),{}, {opened++}, {}) }
  compose.onNodeWithText("Shared song").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
  compose.onNodeWithContentDescription("Удалить плейлист").assertIsNotEnabled()
  compose.runOnIdle { assertEquals(0,opened) }
 }
}
