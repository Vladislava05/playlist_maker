package ru.kater1nart.playlistmaker.ui

import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.android.ext.android.inject
import com.google.gson.Gson
import ru.kater1nart.playlistmaker.presentation.search.SearchViewModel
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistsViewModel
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.api.TracksLibraryRepository
import ru.kater1nart.playlistmaker.ui.navigation.PlaylistHost
import ru.kater1nart.playlistmaker.ui.theme.PlaylistTheme

class MainActivity : ComponentActivity() {
    private val themeViewModel: ru.kater1nart.playlistmaker.presentation.settings.ThemeViewModel by viewModel()
    private val searchViewModel: SearchViewModel by viewModel()
    private val libraryViewModel: PlaylistsViewModel by viewModel()
    private val playlistsRepository: PlaylistsRepository by inject()
    private val tracksRepository: TracksLibraryRepository by inject()
    private val coverImporter: ru.kater1nart.playlistmaker.domain.api.CoverImageImporter by inject()
    private val gson: Gson by inject()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val theme by themeViewModel.state.collectAsStateWithLifecycle()
            PlaylistTheme(darkTheme = theme.darkTheme) {
                Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
                    PlaylistHost(navController = rememberNavController(), searchViewModel = searchViewModel, gson = gson, libraryViewModel = libraryViewModel,
                        playlistsRepository = playlistsRepository, tracksRepository = tracksRepository, coverImporter = coverImporter, themeViewModel = themeViewModel)
                }
            }
        }
    }
}
