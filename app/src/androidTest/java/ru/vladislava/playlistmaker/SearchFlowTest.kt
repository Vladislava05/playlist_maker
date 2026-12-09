package ru.kater1nart.playlistmaker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import org.junit.Rule
import org.junit.Test
import ru.kater1nart.playlistmaker.ui.MainActivity

class SearchFlowTest {
    @get:Rule(order = 0) val fixture = LibraryFixtureRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    @Test fun initialHintReturnsAfterClearing() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithText("Введите строку для поиска").assertIsDisplayed()
        compose.onNodeWithTag("search_query").performTextInput("Beatles")
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithText("Введите строку для поиска").assertIsDisplayed()
    }
    @Test fun searchesTracksShowsDetailsAndClearsResults() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("yEsTeRdAy")
        closeSoftKeyboard()
        compose.onNodeWithContentDescription("Искать треки").performClick()
        compose.onNodeWithContentDescription("Идёт поиск").assertIsDisplayed()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.onNodeWithTag("track_details").assertIsDisplayed()
        compose.onNodeWithText("02:05").assertIsDisplayed()
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Yesterday (Remastered 2009)").assertIsDisplayed()
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithText("Yesterday (Remastered 2009)").assertDoesNotExist()
    }
    @Test fun unknownTrackShowsEmptyResult() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("zzzzmissing")
        closeSoftKeyboard()
        compose.onNodeWithContentDescription("Искать треки").performClick()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Ничего не найдено").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Ничего не найдено").assertIsDisplayed()
    }
    @Test fun automaticSearchAndHistoryCanRepeatQueryAfterClear() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("Yesterday")
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithTag("search_query").performClick()
        compose.onNodeWithTag("search_history").assertIsDisplayed()
        compose.onNodeWithText("Yesterday", substring = false).performClick()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithTag("search_query").performClick()
        compose.onNodeWithText("Yesterday", substring = false).assertIsDisplayed()
    }

}
