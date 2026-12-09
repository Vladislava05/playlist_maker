package ru.kater1nart.playlistmaker.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.api.TracksLibraryRepository
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistViewModel
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistsViewModel
import ru.kater1nart.playlistmaker.presentation.playlists.NewPlaylistViewModel
import ru.kater1nart.playlistmaker.presentation.details.TrackDetailsViewModel
import ru.kater1nart.playlistmaker.ui.playlists.*
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.gson.Gson
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.search.SearchViewModel
import ru.kater1nart.playlistmaker.ui.ScreenHeader
import ru.kater1nart.playlistmaker.ui.main.MainScreen
import ru.kater1nart.playlistmaker.ui.search.SearchScreen
import ru.kater1nart.playlistmaker.ui.settings.SettingsScreen
import ru.kater1nart.playlistmaker.ui.details.DetailsScreen
import ru.kater1nart.playlistmaker.ui.favorites.FavoritesScreen

enum class Screen { MAIN, SEARCH, SETTINGS, DETAILS, PLAYLISTS, FAVORITES, NEW_PLAYLIST, PLAYLIST_DETAILS }

@Composable fun PlaylistHost(navController: NavHostController, searchViewModel: SearchViewModel, gson: Gson,
    libraryViewModel: PlaylistsViewModel, playlistsRepository: PlaylistsRepository, tracksRepository: TracksLibraryRepository, coverImporter: ru.kater1nart.playlistmaker.domain.api.CoverImageImporter,
    themeViewModel: ru.kater1nart.playlistmaker.presentation.settings.ThemeViewModel) {
    fun navigate(screen: Screen) { navController.navigate(screen.name) { launchSingleTop = true } }
    fun back() { navController.popBackStack() }
    val library by libraryViewModel.state.collectAsStateWithLifecycle()
    fun showTrack(track: Track) {
        navController.navigate("${Screen.DETAILS.name}/${Uri.encode(gson.toJson(track))}") { launchSingleTop = true }
    }
    NavHost(navController = navController, startDestination = Screen.MAIN.name) {
        composable(Screen.MAIN.name) {
            MainScreen(navigateToSearch = { navigate(Screen.SEARCH) }, navigateToSettings = { navigate(Screen.SETTINGS) },
                navigateToPlaylists = { navigate(Screen.PLAYLISTS) }, navigateToFavorites = { navigate(Screen.FAVORITES) })
        }
        composable(Screen.SEARCH.name) {
            SearchScreen(searchViewModel, navigateToDetailScreen = ::showTrack, navigateBack = ::back)
        }
        composable(Screen.PLAYLISTS.name) {
            PlaylistsScreen(library, ::back, { navigate(Screen.NEW_PLAYLIST) }, libraryViewModel::deletePlaylist) { id ->
                navController.navigate("${Screen.PLAYLIST_DETAILS.name}/$id") { launchSingleTop = true }
            }
        }
        composable(Screen.NEW_PLAYLIST.name) { entry ->
            val factory = remember(playlistsRepository, coverImporter) { viewModelFactory { initializer { NewPlaylistViewModel(playlistsRepository, coverImporter = coverImporter) } } }
            val creation: NewPlaylistViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            NewPlaylistScreen(creation, ::back)
        }
        composable("${Screen.PLAYLIST_DETAILS.name}/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1
            val factory = remember(entry, id) { viewModelFactory { initializer { PlaylistViewModel(playlistsRepository, id) } } }
            val details: PlaylistViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            val playlist by details.state.collectAsStateWithLifecycle()
            PlaylistDetailsScreen(playlist, ::back, ::showTrack, details::deletePlaylist)
        }
        composable(Screen.FAVORITES.name) {
            val favorites by libraryViewModel.favoriteList.collectAsStateWithLifecycle()
            val loading by libraryViewModel.favoriteLoading.collectAsStateWithLifecycle()
            val error by libraryViewModel.favoriteLoadFailed.collectAsStateWithLifecycle()
            FavoritesScreen(favorites, loading, error, ::back, ::showTrack, libraryViewModel::removeFavorite)
        }
        composable(Screen.SETTINGS.name) {
            val theme by themeViewModel.state.collectAsStateWithLifecycle()
            SettingsScreen(navigateBack = ::back, theme = theme, setDarkTheme = themeViewModel::setDarkTheme)
        }
        composable("${Screen.DETAILS.name}/{track}", arguments = listOf(navArgument("track") { type = NavType.StringType })) { entry ->
            val track = runCatching { gson.fromJson(entry.arguments?.getString("track"), Track::class.java) }.getOrNull()
            if (track != null) {
                val factory = remember(entry, track.id) { viewModelFactory { initializer { TrackDetailsViewModel(track, tracksRepository) } } }
                val details: TrackDetailsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                DetailsScreen(details, library, navigateBack = ::back)
            }
            else Column { ScreenHeader(stringResource(R.string.details), ::back); Text(stringResource(R.string.track_unavailable)) }
        }
    }
}
