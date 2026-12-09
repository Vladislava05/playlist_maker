package ru.kater1nart.playlistmaker.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.ui.theme.PlaylistBlue

@Composable fun MainScreen(navigateToSearch: () -> Unit, navigateToSettings: () -> Unit, navigateToPlaylists: () -> Unit, navigateToFavorites: () -> Unit) {
    val playlists = stringResource(R.string.playlists)
    val favorites = stringResource(R.string.favorites)
    Column(Modifier.fillMaxSize().background(PlaylistBlue)) {
        Text(stringResource(R.string.app_name), color = Color.White, fontSize = 22.sp,
            fontWeight = FontWeight.Medium, modifier = Modifier.padding(16.dp).heightIn(min = 40.dp))
        Surface(shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp), modifier = Modifier.fillMaxSize()) {
            Column(Modifier.padding(vertical = 8.dp)) {
                MenuRow(stringResource(R.string.search), Icons.Default.Search, navigateToSearch)
                MenuRow(playlists, Icons.Default.LibraryMusic, navigateToPlaylists)
                MenuRow(favorites, Icons.Outlined.FavoriteBorder, navigateToFavorites)
                MenuRow(stringResource(R.string.settings), Icons.Default.Settings, navigateToSettings)
            }
        }
    }
}

@Composable private fun MenuRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Text(label, fontSize = 22.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
    }
}
