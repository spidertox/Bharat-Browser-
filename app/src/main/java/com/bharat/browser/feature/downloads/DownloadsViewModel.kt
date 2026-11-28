package com.bharat.browser.feature.downloads

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.common.showToast
import com.bharat.browser.core.database.entity.DownloadEntity
import com.bharat.browser.core.database.entity.DownloadStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel for managing file downloads, retries, opening, and sharing.
 */
@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val repository: DownloadsRepository
) : ViewModel() {

    val downloads: StateFlow<List<DownloadEntity>> = repository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun deleteDownload(download: DownloadEntity, deleteFileFromDisk: Boolean = false) {
        viewModelScope.launch {
            if (deleteFileFromDisk && !download.filePath.startsWith("content://")) {
                runCatching {
                    val file = File(download.filePath)
                    if (file.exists()) {
                        file.delete()
                    }
                }
            }
            repository.delete(download)
        }
    }

    fun retryDownload(download: DownloadEntity) {
        viewModelScope.launch {
            repository.update(
                download.copy(
                    status = DownloadStatus.PENDING,
                    downloadedSize = 0L
                )
            )
        }
    }

    fun openFile(context: Context, download: DownloadEntity) {
        val uri = resolveContentUri(context, download) ?: return
        val mimeType = resolveMimeType(context, uri, download)

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        runCatching {
            context.startActivity(intent)
        }.onFailure {
            context.showToast("No app found to open ${download.fileName}")
        }
    }

    fun shareFile(context: Context, download: DownloadEntity) {
        val uri = resolveContentUri(context, download) ?: return
        val mimeType = resolveMimeType(context, uri, download)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, download.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooserIntent = Intent.createChooser(shareIntent, "Share ${download.fileName}").apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        runCatching {
            context.startActivity(chooserIntent)
        }.onFailure {
            context.showToast("Unable to share ${download.fileName}")
        }
    }

    private fun resolveContentUri(context: Context, download: DownloadEntity): Uri? {
        if (download.filePath.isBlank()) {
            context.showToast("File path is unavailable")
            return null
        }

        if (download.filePath.startsWith("content://", ignoreCase = true)) {
            return Uri.parse(download.filePath)
        }

        val file = File(download.filePath)
        if (!file.exists()) {
            context.showToast("File not found on device")
            return null
        }

        return runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }.onFailure {
            context.showToast("Unable to access file")
        }.getOrNull()
    }

    private fun resolveMimeType(
        context: Context,
        uri: Uri,
        download: DownloadEntity
    ): String {
        download.mimeType?.takeIf { it.isNotBlank() }?.let { return it }
        context.contentResolver.getType(uri)?.takeIf { it.isNotBlank() }?.let { return it }
        val extension = download.fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (extension.isNotEmpty()) {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)?.let { return it }
        }
        return "*/*"
    }
}
