package ru.kater1nart.playlistmaker

import android.app.Activity
import android.app.Instrumentation.ActivityResult
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.*
import org.hamcrest.CoreMatchers.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ru.kater1nart.playlistmaker.ui.MainActivity

class SettingsAndSearchTest {
    @get:Rule(order = 0) val fixture = LibraryFixtureRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    @Before fun interceptExternalApps() {
        Intents.init()
        intending(not(isInternal())).respondWith(ActivityResult(Activity.RESULT_OK, null))
    }
    @After fun releaseIntents() = Intents.release()

    @Test fun searchQueryCanBeClearedAndSurvivesRecreation() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNodeWithTag("search_query").performTextInput("Beatles")
        closeSoftKeyboard()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("search_query").assertTextContains("Beatles")
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithTag("search_query").assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString("")))
        compose.onNodeWithContentDescription("Очистить поиск").assertDoesNotExist()
    }
    @Test fun shareOpensChooserWithText() {
        compose.onNodeWithText("Настройки").performClick()
        compose.onNodeWithText("Поделиться приложением").performClick()
        intended(allOf(hasAction(Intent.ACTION_CHOOSER), hasExtra(equalTo(Intent.EXTRA_INTENT),
            allOf(hasAction(Intent.ACTION_SEND), hasType("text/plain"), hasExtra(Intent.EXTRA_TEXT, "https://practicum.yandex.ru/android-developer/")))))
    }
    @Test fun emailUsesStudentAddressAndRequiredSubjectAndBody() {
        compose.onNodeWithText("Настройки").performClick()
        compose.onNodeWithText("Написать в поддержку").performClick()
        intended(allOf(hasAction(Intent.ACTION_SENDTO), hasData("mailto:katya.tara4eva@yandex.ru"),
            hasExtra(Intent.EXTRA_EMAIL, arrayOf("katya.tara4eva@yandex.ru")),
            hasExtra(Intent.EXTRA_SUBJECT, "Сообщение разработчикам и разработчицам приложения Playlist Maker"),
            hasExtra(Intent.EXTRA_TEXT, "Спасибо разработчикам и разработчицам за крутое приложение!")))
    }
    @Test fun agreementOpensOfficialOffer() {
        compose.onNodeWithText("Настройки").performClick()
        compose.onNodeWithText("Пользовательское соглашение").performClick()
        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData("https://yandex.ru/legal/praktikum_offer/")))
    }
}
