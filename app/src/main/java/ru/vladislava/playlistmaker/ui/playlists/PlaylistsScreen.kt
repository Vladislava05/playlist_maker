package ru.kater1nart.playlistmaker.ui.playlists

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistsState
import ru.kater1nart.playlistmaker.ui.ScreenHeader
import ru.kater1nart.playlistmaker.ui.TrackArtwork

@Composable fun PlaylistListItem(playlist: Playlist, enabled: Boolean = true, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().testTag("playlist_row_${playlist.id}").combinedClickable(enabled = enabled, onLongClick = onLongClick, onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        TrackArtwork(playlist.coverImageUri, Modifier.size(48.dp), Icons.Default.LibraryMusic)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(playlist.name, style = MaterialTheme.typography.titleMedium)
            Text(pluralStringResource(R.plurals.track_count, playlist.tracks.size, playlist.tracks.size),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable fun PlaylistChoices(state: PlaylistsState, enabled: Boolean = true, onClick: (Playlist) -> Unit) {
    when {
        state.loading -> Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        state.error -> Text(stringResource(R.string.library_error), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
        state.playlists.isEmpty() -> Text(stringResource(R.string.no_playlists), Modifier.padding(16.dp))
        else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
            items(state.playlists, key = { it.id }) { playlist ->
                PlaylistListItem(playlist, enabled) { onClick(playlist) }
                HorizontalDivider()
            }
        }
    }
}

@Composable fun PlaylistsScreen(state: PlaylistsState, navigateBack: () -> Unit,
    addNewPlaylist: () -> Unit, deletePlaylist: (Long) -> Unit, navigateToPlaylist: (Long) -> Unit) {
    var pendingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val pending = state.playlists.find { it.id == pendingId }
    if (pending != null) DeletePlaylistDialog(pending.name, { pendingId = null }) {
        pendingId = null
        deletePlaylist(pending.id)
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(stringResource(R.string.playlists), navigateBack)
            if (state.deleteError) Text(stringResource(R.string.playlist_delete_error), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.error -> Text(stringResource(R.string.library_error), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                state.playlists.isEmpty() -> Text(stringResource(R.string.no_playlists), Modifier.padding(16.dp))
                else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 100.dp)) {
                    items(state.playlists, key = { it.id }) { playlist ->
                        PlaylistListItem(playlist, enabled = playlist.id !in state.deletingIds, onLongClick = { pendingId = playlist.id }) { navigateToPlaylist(playlist.id) }
                        HorizontalDivider()
                    }
                }
            }
        }
        FloatingActionButton(onClick = addNewPlaylist, shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)) {
            Icon(Icons.Default.Add, stringResource(R.string.create_playlist))
        }
    }
}
