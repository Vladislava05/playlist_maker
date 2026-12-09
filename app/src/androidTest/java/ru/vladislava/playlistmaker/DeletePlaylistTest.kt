package ru.kater1nart.playlistmaker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.koin.core.context.GlobalContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import ru.kater1nart.playlistmaker.data.database.*
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.ui.MainActivity

class DeletePlaylistTest {
 @get:Rule(order=0) val fixture=LibraryFixtureRule()
 @get:Rule(order=1) val compose=createAndroidComposeRule<MainActivity>()
 private fun waitGone(id:Long) { compose.waitUntil(5000) { compose.onAllNodesWithTag("playlist_row_$id").fetchSemanticsNodes().isEmpty() } }
 @Test fun deleteFromDetailsReturnsToListAndPreservesSharedTrackAndFavorite() {
  val store=RoomLibraryStorage(GlobalContext.get().get<AppDatabase>())
  val track=Track(888,"Shared song","Artist","02:00")
  runBlocking { store.updateTrackFavoriteStatus(track,true);store.addTrackToPlaylist(track,1);store.addTrackToPlaylist(track,2) }
  compose.onNodeWithText("Плейлисты").performClick()
  compose.onNodeWithTag("playlist_row_1").performClick()
  compose.onNodeWithContentDescription("Удалить плейлист").performClick()
  compose.onNodeWithText("Удалить").performClick()
  compose.waitUntil(5000) { compose.onAllNodesWithTag("playlist_row_2").fetchSemanticsNodes().size==1 }
  waitGone(1)
  compose.activityRule.scenario.recreate()
  compose.onNodeWithTag("playlist_row_2").assertIsDisplayed()
  compose.onNodeWithTag("playlist_row_1").assertDoesNotExist()
  runBlocking {
   assertNull(store.getPlaylist(1).first())
   assertEquals(listOf(track.copy(favorite=true)),store.getPlaylist(2).first()!!.tracks)
   assertEquals(listOf(track.copy(favorite=true)),store.getFavoriteTracks().first())
  }
 }
 @Test fun longPressOffersDeletionCancelKeepsPlaylistAndDeletingAllShowsEmptyState() {
  compose.onNodeWithText("Плейлисты").performClick()
  compose.onNodeWithTag("playlist_row_1").performTouchInput { longClick() }
  compose.onNodeWithText("Отмена").performClick()
  compose.onNodeWithTag("playlist_row_1").assertIsDisplayed()
  compose.onNodeWithTag("playlist_row_1").performTouchInput { longClick() }
  compose.activityRule.scenario.recreate()
  compose.onNodeWithText("Удалить").performClick();waitGone(1)
  compose.onNodeWithTag("playlist_row_2").performTouchInput { longClick() }
  compose.onNodeWithText("Удалить").performClick();waitGone(2)
  compose.onNodeWithText("Плейлистов пока нет").assertIsDisplayed()
  compose.activityRule.scenario.recreate()
  compose.onNodeWithText("Плейлистов пока нет").assertIsDisplayed()
 }
}
