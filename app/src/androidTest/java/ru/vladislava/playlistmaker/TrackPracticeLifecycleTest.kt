package ru.kater1nart.playlistmaker

import androidx.test.core.app.ActivityScenario
import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.practice.mvvm.TrackPracticeActivity
import ru.kater1nart.playlistmaker.practice.mvvm.TrackPracticeViewModel

class TrackPracticeLifecycleTest {
    @Test fun factoryInjectsArgumentsAndViewModelSurvivesRecreationUntilFinish() {
        val scenario=ActivityScenario.launch(TrackPracticeActivity::class.java)
        lateinit var original: TrackPracticeViewModel
        try {
            scenario.onActivity { original=it.viewModel; assertEquals("123",original.trackId);assertNotNull(original.repository) }
            scenario.recreate()
            scenario.onActivity { assertSame(original,it.viewModel);assertFalse(it.viewModel.cleared) }
        } finally { scenario.close() }
        assertTrue(original.cleared)
    }
}
