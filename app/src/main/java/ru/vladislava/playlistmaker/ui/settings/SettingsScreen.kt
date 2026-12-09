package ru.kater1nart.playlistmaker.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import ru.kater1nart.playlistmaker.presentation.settings.ThemeState
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.ui.ScreenHeader

@Composable fun SettingsScreen(navigateBack: () -> Unit, theme: ThemeState, setDarkTheme: (Boolean) -> Unit) {
    val context = LocalContext.current
    val shareLink = stringResource(R.string.share_link)
    val email = stringResource(R.string.support_email)
    val subject = stringResource(R.string.support_subject)
    val body = stringResource(R.string.support_body)
    val offer = stringResource(R.string.offer_link)
    val chooser = stringResource(R.string.share_app)
    val unavailable = stringResource(R.string.no_handler)
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.settings), navigateBack)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.dark_theme), fontSize = 16.sp, modifier = Modifier.weight(1f))
            val label = stringResource(R.string.dark_theme)
            Switch(checked = theme.darkTheme, onCheckedChange = setDarkTheme, enabled = theme.ready && !theme.saving,
                modifier = Modifier.semantics { contentDescription = label })
        }
        if (theme.error) Text(stringResource(R.string.theme_save_error), Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.error)
        SettingsRow(stringResource(R.string.share_app), Icons.Default.Share) {
            val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareLink) }
            openExternal(context, Intent.createChooser(send, chooser), unavailable)
        }
        SettingsRow(stringResource(R.string.support), Icons.Outlined.SupportAgent) {
            val send = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            openExternal(context, send, unavailable)
        }
        SettingsRow(stringResource(R.string.agreement), Icons.AutoMirrored.Filled.KeyboardArrowRight) {
            openExternal(context, Intent(Intent.ACTION_VIEW, Uri.parse(offer)), unavailable)
        }
    }
}

private fun openExternal(context: Context, intent: Intent, unavailable: String) {
    try { context.startActivity(intent) }
    catch (_: ActivityNotFoundException) { Toast.makeText(context, unavailable, Toast.LENGTH_LONG).show() }
}

@Composable private fun SettingsRow(label: String, icon: ImageVector, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(onClick = action).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
    }
}
