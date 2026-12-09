package ru.kater1nart.playlistmaker.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.ui.ScreenHeader
import ru.kater1nart.playlistmaker.ui.search.TrackListItem

@Composable
fun FavoritesScreen(tracks: List<Track>, loading: Boolean, error: Boolean,
    navigateBack: () -> Unit, navigateToTrack: (Track) -> Unit, removeFavorite: (Track) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.favorites), navigateBack)
        when {
            loading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val description = stringResource(R.string.favorites_loading)
                CircularProgressIndicator(Modifier.semantics { contentDescription = description })
            }
            error -> Text(stringResource(R.string.library_error), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
            tracks.isEmpty() -> Column(Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Outlined.FavoriteBorder, null, Modifier.size(96.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.empty_favorites), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.empty_favorites_hint), textAlign = TextAlign.Center)
            }
            else -> LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
                items(tracks, key = { it.id }) { track -> TrackListItem(track, onLongClick = { removeFavorite(track) }) { navigateToTrack(track) } }
            }
        }
    }
}
