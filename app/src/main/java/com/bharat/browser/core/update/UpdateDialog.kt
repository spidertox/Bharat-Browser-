package com.bharat.browser.core.update

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DismissAction
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import com.bharat.browser.R
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.design.DeepNavy
import com.bharat.browser.core.design.IndianGreen
import com.bharat.browser.core.design.Saffron

/**
 * Dialog shown when a new app update is available on GitHub Releases.
 *
 * Displays the latest version, release notes, and an "Update" button that
 * opens the browser to download the APK. User can skip the update for this version.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDialog(
    updateInfo: UpdateInfo,
    onDismiss: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val url = updateInfo.downloadUrl.takeIf { it.isNotBlank() }
                        ?: "https://github.com/spidertox/Bharat-Browser-/releases/latest"
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW).setData(Uri.parse(url))
                    )
                    onDismiss()
                }
            ) {
                Text(
                    text = stringResource(id = R.string.update_button),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Saffron
                )
            }
        },
        dismissButton = {
            DismissAction(
                onClick = onSkip
            ) {
                Text(
                    text = stringResource(id = R.string.update_later),
                    style = MaterialTheme.typography.labelMedium.copy(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        title = {
            Text(
                text = stringResource(id = R.string.update_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "${stringResource(id = R.string.update_current_version)} ${Constants.VERSION}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${stringResource(id = R.string.update_latest_version)} ${updateInfo.latestVersion}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = IndianGreen
                )
                if (updateInfo.releaseNotes.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF138808).copy(alpha = 0.08f)),
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Text(
                            text = updateInfo.releaseNotes.take(300),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        modifier = modifier
    )
}
