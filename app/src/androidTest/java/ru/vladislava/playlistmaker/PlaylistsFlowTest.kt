package ru.kater1nart.playlistmaker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import org.junit.Rule
import org.junit.Test
import ru.kater1nart.playlistmaker.ui.MainActivity

class PlaylistsFlowTest {
    @get:Rule(order = 0) val fixture = LibraryFixtureRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    @Test fun createPlaylistValidatesNamePreservesFieldsAndReturnsToList() {
        compose.onNodeWithText("Плейлисты").performClick()
        compose.onNodeWithContentDescription("Создать плейлист").performClick()
        compose.onNodeWithText("Сохранить").assertIsNotEnabled()
        compose.onNodeWithTag("playlist_name").performTextInput("Тестовый плейлист")
        compose.onNodeWithTag("playlist_description").performTextInput("Музыка в дорогу")
        closeSoftKeyboard()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("playlist_name").assertTextContains("Тестовый плейлист")
        compose.onNodeWithTag("playlist_description").assertTextContains("Музыка в дорогу")
        compose.onNodeWithText("Сохранить").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Тестовый плейлист").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Тестовый плейлист").performClick()
        compose.onNodeWithText("Музыка в дорогу").assertIsDisplayed()
        compose.onNodeWithText("В плейлисте пока нет треков").assertIsDisplayed()
    }

    @Test fun favoriteAndPlaylistMembershipSurviveLeavingTrackDetails() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("Yesterday")
        closeSoftKeyboard()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Добавить в избранное").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Добавить в избранное").performClick()
        compose.onNodeWithContentDescription("Удалить из избранного").assertIsDisplayed()
        compose.onNodeWithContentDescription("Добавить в плейлист").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Best songs 2021").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Best songs 2021").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("playlist_sheet").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Удалить из избранного").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Удалить из избранного").assertIsDisplayed()
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Плейлисты").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Best songs 2021").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("playlist_row_1").assertTextContains("1 трек", substring = true)
        compose.onNodeWithText("Best songs 2021").performClick()
        compose.onNodeWithText("Yesterday (Remastered 2009)").assertIsDisplayed()
    }
    @Test fun reopenedPlaylistSheetSurvivesRecreationAfterAnEarlierAddition() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("Yesterday")
        closeSoftKeyboard()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.onNodeWithContentDescription("Добавить в плейлист").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Best songs 2021").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Best songs 2021").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("playlist_sheet").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithContentDescription("Добавить в плейлист").performClick()
        compose.onNodeWithTag("playlist_sheet").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("playlist_sheet").assertIsDisplayed()
        compose.onNodeWithText("Best songs 2021").assertIsDisplayed()
    }

}
