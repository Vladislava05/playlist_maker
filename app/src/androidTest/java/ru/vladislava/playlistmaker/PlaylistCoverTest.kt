package ru.kater1nart.playlistmaker

import android.app.Activity
import android.app.Instrumentation.ActivityResult
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.koin.core.context.GlobalContext
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.ui.MainActivity
import java.io.File

class PlaylistCoverTest {
    @get:Rule(order = 0) val fixture = LibraryFixtureRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    @Before fun setup() { Intents.init() }
    @After fun cleanup() { Intents.release() }
    private fun openForm() {
        compose.onNodeWithText("Плейлисты").performClick()
        compose.onNodeWithContentDescription("Создать плейлист").performClick()
    }
    @Test fun pickedCoverIsCopiedAndDisplayedAfterOriginalIsDeleted() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val source = File(context.cacheDir,"test-cover.png")
        val bitmap = Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }; bitmap.recycle()
        intending(hasAction(Intent.ACTION_GET_CONTENT)).respondWith(ActivityResult(Activity.RESULT_OK, Intent().setData(Uri.fromFile(source))))
        openForm()
        compose.onNodeWithContentDescription("Выбрать обложку").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("artwork_loaded", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("playlist_name").performTextInput("Blue cover")
        closeSoftKeyboard()
        compose.onNodeWithText("Сохранить").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Blue cover").fetchSemanticsNodes().isNotEmpty() }
        val repo = GlobalContext.get().get<PlaylistsRepository>()
        val saved = runBlocking { repo.getAllPlaylists().first().single { it.name=="Blue cover" } }
        assertNotEquals(source.toURI().toString(), saved.coverImageUri)
        val copy = File(Uri.parse(saved.coverImageUri).path!!)
        assertTrue(copy.isFile); assertTrue(copy.canonicalPath.startsWith(context.filesDir.canonicalPath+"/"))
        assertTrue(source.delete())
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Blue cover").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("artwork_loaded", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Blue cover").assertIsDisplayed()
    }
    @Test fun cancelledPickerStillAllowsSavingPlaylistWithoutCover() {
        intending(hasAction(Intent.ACTION_GET_CONTENT)).respondWith(ActivityResult(Activity.RESULT_CANCELED,null))
        openForm()
        compose.onNodeWithContentDescription("Выбрать обложку").performClick()
        compose.onNodeWithTag("playlist_name").performTextInput("No cover")
        closeSoftKeyboard();compose.onNodeWithText("Сохранить").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("No cover").fetchSemanticsNodes().isNotEmpty() }
        val repo = GlobalContext.get().get<PlaylistsRepository>()
        assertNull(runBlocking { repo.getAllPlaylists().first().single { it.name=="No cover" }.coverImageUri })
    }
    @Test fun unreadableImageShowsErrorAndDoesNotPreventSavingWithoutCover() {
        intending(hasAction(Intent.ACTION_GET_CONTENT)).respondWith(ActivityResult(Activity.RESULT_OK,
            Intent().setData(Uri.parse("content://unavailable.provider/missing.png"))))
        openForm();compose.onNodeWithContentDescription("Выбрать обложку").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Не удалось загрузить обложку. Выберите другое изображение.").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("playlist_name").performTextInput("Failed cover")
        closeSoftKeyboard();compose.onNodeWithText("Сохранить").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Failed cover").fetchSemanticsNodes().isNotEmpty() }
        val repo = GlobalContext.get().get<PlaylistsRepository>()
        assertNull(runBlocking { repo.getAllPlaylists().first().single { it.name=="Failed cover" }.coverImageUri })
    }

}
