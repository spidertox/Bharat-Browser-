package com.bharat.browser.feature.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bharat.browser.core.database.entity.DownloadEntity
import com.bharat.browser.core.database.entity.DownloadStatus
import com.bharat.browser.core.design.BharatCard
import com.bharat.browser.core.design.ErrorRed
import com.bharat.browser.core.design.Gold
import com.bharat.browser.core.design.IndianGreen
import com.bharat.browser.core.design.Saffron
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

/**
 * Downloads manager screen showing active, completed, and failed downloads with file actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Downloads",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (downloads.isEmpty()) {
            DownloadsEmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = downloads,
                    key = { it.id },
                ) { download ->
                    DownloadItemCard(
                        download = download,
                        onOpen = { viewModel.openFile(context, download) },
                        onShare = { viewModel.shareFile(context, download) },
                        onRetry = { viewModel.retryDownload(download) },
                        onDelete = { viewModel.deleteDownload(download) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadItemCard(
    download: DownloadEntity,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
) {
    val fileIcon = iconForMimeType(download.mimeType, download.fileName)
    val isActive = download.status == DownloadStatus.DOWNLOADING ||
        download.status == DownloadStatus.PENDING ||
        download.status == DownloadStatus.PAUSED
    val isCompleted = download.status == DownloadStatus.COMPLETED
    val isFailed = download.status == DownloadStatus.FAILED

    BharatCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Saffron.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = fileIcon,
                    contentDescription = null,
                    tint = Saffron,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = download.fileName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = formatDownloadSize(download),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DownloadStatusChip(status = download.status)
                }
            }
        }

        if (isActive) {
            Spacer(modifier = Modifier.height(12.dp))
            if (download.fileSize > 0L) {
                val progress = (download.downloadedSize.toFloat() / download.fileSize.toFloat())
                    .coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Saffron,
                    trackColor = Saffron.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round,
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Saffron,
                    trackColor = Saffron.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isFailed) {
                TextButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retry")
                }
            }

            TextButton(
                onClick = onOpen,
                enabled = isCompleted,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Open")
            }

            TextButton(
                onClick = onShare,
                enabled = isCompleted,
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Share")
            }

            TextButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Delete",
                    color = ErrorRed,
                )
            }
        }
    }
}

@Composable
private fun DownloadStatusChip(
    status: DownloadStatus,
) {
    val (label, chipColor) = when (status) {
        DownloadStatus.COMPLETED -> "Completed" to IndianGreen
        DownloadStatus.FAILED -> "Failed" to ErrorRed
        DownloadStatus.DOWNLOADING -> "Downloading" to Saffron
        DownloadStatus.PENDING -> "Pending" to MaterialTheme.colorScheme.primary
        DownloadStatus.PAUSED -> "Paused" to Gold
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = chipColor.copy(alpha = 0.14f),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = chipColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DownloadsEmptyState(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Saffron.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = null,
                tint = Saffron,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No downloads yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Files you download from the web will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun iconForMimeType(mimeType: String?, fileName: String): ImageVector {
    val mime = mimeType.orEmpty().lowercase(Locale.ROOT)
    val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)

    return when {
        mime.startsWith("image/") || ext in setOf("png", "jpg", "jpeg", "webp", "gif", "svg") ->
            Icons.Default.Image

        mime.startsWith("video/") || ext in setOf("mp4", "mkv", "webm", "avi", "mov") ->
            Icons.Default.VideoFile

        mime.startsWith("audio/") || ext in setOf("mp3", "wav", "ogg", "aac", "flac", "m4a") ->
            Icons.Default.AudioFile

        mime == "application/pdf" || ext == "pdf" ->
            Icons.Default.PictureAsPdf

        mime == "application/vnd.android.package-archive" || ext == "apk" ->
            Icons.Default.Android

        mime in setOf("application/zip", "application/x-rar-compressed", "application/x-7z-compressed") ||
            ext in setOf("zip", "rar", "7z", "tar", "gz") ->
            Icons.Default.FolderZip

        mime.startsWith("text/") || ext in setOf("txt", "csv", "json", "xml", "html", "md") ->
            Icons.Default.Description

        else -> Icons.AutoMirrored.Filled.InsertDriveFile
    }
}

private fun formatDownloadSize(download: DownloadEntity): String {
    return if (download.status == DownloadStatus.DOWNLOADING && download.fileSize > 0L) {
        "${formatBytes(download.downloadedSize)} / ${formatBytes(download.fileSize)}"
    } else if (download.fileSize > 0L) {
        formatBytes(download.fileSize)
    } else if (download.downloadedSize > 0L) {
        formatBytes(download.downloadedSize)
    } else {
        "Unknown size"
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroup = (log10(bytes.toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.lastIndex)
    val value = bytes / 1024.0.pow(digitGroup.toDouble())
    return String.format(Locale.getDefault(), "%.1f %s", value, units[digitGroup])
}
