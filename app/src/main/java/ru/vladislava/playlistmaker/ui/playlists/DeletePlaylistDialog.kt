package ru.kater1nart.playlistmaker.ui.playlists

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.kater1nart.playlistmaker.R

@Composable fun DeletePlaylistDialog(name: String, dismiss: () -> Unit, confirm: () -> Unit) {
    AlertDialog(onDismissRequest = dismiss,
        text = { Text(stringResource(R.string.delete_playlist_confirmation, name)) },
        confirmButton = { TextButton(onClick = confirm) { Text(stringResource(R.string.delete_action)) } },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel_action)) } })
}
