package ru.kater1nart.playlistmaker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import org.junit.Rule
import org.junit.Test
import ru.kater1nart.playlistmaker.ui.MainActivity

class FavoritesFlowTest {
    @get:Rule(order = 0) val fixture = LibraryFixtureRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    @Test fun emptyFavoritesExplainHowToStart() {
        compose.onNodeWithText("Избранное").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("В избранном пока нет треков").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("В избранном пока нет треков").assertIsDisplayed()
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Playlist Maker").assertIsDisplayed()
    }
    @Test fun addingAndRemovingTrackUpdatesFavoritesListAndDetails() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("Yesterday")
        closeSoftKeyboard()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.onNodeWithContentDescription("Добавить в избранное").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Удалить из избранного").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Избранное").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.onNodeWithContentDescription("Удалить из избранного").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Добавить в избранное").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("В избранном пока нет треков").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("В избранном пока нет треков").assertIsDisplayed()
    }
    @Test fun longPressRemovesFavoriteWithoutOpeningDetailsAndPersists() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("Yesterday")
        closeSoftKeyboard()
        compose.waitUntil(8000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performClick()
        compose.onNodeWithContentDescription("Добавить в избранное").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Удалить из избранного").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Избранное").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Yesterday (Remastered 2009)").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Yesterday (Remastered 2009)").performTouchInput { longClick() }
        compose.waitUntil(5000) { compose.onAllNodesWithText("В избранном пока нет треков").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Избранное").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("В избранном пока нет треков").assertIsDisplayed()
    }

}
