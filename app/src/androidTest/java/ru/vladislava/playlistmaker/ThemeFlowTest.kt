package ru.kater1nart.playlistmaker
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.graphics.toPixelMap
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.ui.MainActivity
class ThemeFlowTest {
    @get:Rule(order=0) val fixture=LibraryFixtureRule()
    @get:Rule(order=1) val compose=createAndroidComposeRule<MainActivity>()
    @Test fun themeChangesAcrossScreensAndSurvivesActivityRecreation() {
        val light=compose.onRoot().captureToImage().let { it.toPixelMap()[it.width/2,it.height/2] }
        compose.onNodeWithText("Настройки").performClick()
        compose.waitUntil(5000) { compose.onAllNodes(hasContentDescription("Темная тема") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Темная тема").assertIsOff().performClick()
        compose.waitUntil(5000) { compose.onAllNodes(hasContentDescription("Темная тема") and isToggleable() and isOn()).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        val dark=compose.onRoot().captureToImage().let { it.toPixelMap()[it.width/2,it.height/2] }
        assertNotEquals(light,dark)
        compose.activityRule.scenario.recreate()
        assertEquals(dark,compose.onRoot().captureToImage().let { it.toPixelMap()[it.width/2,it.height/2] })
        compose.onNodeWithText("Настройки").performClick()
        compose.onNodeWithContentDescription("Темная тема").assertIsOn().performClick()
        compose.waitUntil(5000) { compose.onAllNodes(hasContentDescription("Темная тема") and isOff()).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        assertEquals(light,compose.onRoot().captureToImage().let { it.toPixelMap()[it.width/2,it.height/2] })
    }
}
