package ru.kater1nart.playlistmaker

import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test
import ru.kater1nart.playlistmaker.ui.MainActivity

class NavigationTest {
    @get:Rule(order = 0) val fixture = LibraryFixtureRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    @Test fun playlistsAndFavoritesHaveRealRoutes() {
        listOf("Плейлисты", "Избранное").forEach { title ->
            compose.onNodeWithText(title).performClick()
            compose.onNodeWithContentDescription("Назад").assertIsDisplayed().performClick()
            compose.onNodeWithText("Playlist Maker").assertIsDisplayed()
        }
    }

    @Test fun searchAndSettingsOpenAndReturnToMain() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onAllNodesWithText("Поиск")[0].assertIsDisplayed()
        pressBack()
        compose.onNodeWithText("Настройки").performClick()
        compose.onNodeWithText("Настройки").assertIsDisplayed()
        pressBack()
        compose.onNodeWithText("Плейлисты").assertIsDisplayed()
        compose.onNodeWithText("Избранное").assertIsDisplayed()
    }
}
