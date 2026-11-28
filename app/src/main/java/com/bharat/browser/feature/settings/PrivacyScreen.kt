package com.bharat.browser.feature.settings

import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.database.dao.DownloadDao
import com.bharat.browser.core.database.dao.HistoryDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ClearDataTimeRange(val label: String, val durationMillis: Long?) {
    LAST_HOUR("Last hour", 60L * 60L * 1000L),
    LAST_24_HOURS("24h", 24L * 60L * 60L * 1000L),
    LAST_7_DAYS("7 days", 7L * 24L * 60L * 60L * 1000L),
    ALL_TIME("All time", null)
}

data class ClearDataSelection(
    val history: Boolean = true,
    val cookies: Boolean = true,
    val cache: Boolean = true,
    val siteData: Boolean = false,
    val downloads: Boolean = false
) {
    fun hasAnySelected(): Boolean = history || cookies || cache || siteData || downloads
}

private data class ClearDataOptionItem(
    val key: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val checked: Boolean,
    val onToggle: (Boolean) -> Unit
)

@HiltViewModel
class PrivacyViewModel @Inject constructor(
    private val historyDao: HistoryDao,
    private val downloadDao: DownloadDao
) : ViewModel() {

    fun clearDatabaseRecords(selection: ClearDataSelection, timeRange: ClearDataTimeRange) {
        val duration = timeRange.durationMillis
        val sinceTimestamp = duration?.let { System.currentTimeMillis() - it }

        viewModelScope.launch {
            if (selection.history) {
                if (sinceTimestamp == null) {
                    historyDao.deleteAll()
                } else {
                    historyDao.deleteSince(sinceTimestamp)
                }
            }
            if (selection.downloads) {
                if (sinceTimestamp == null) {
                    downloadDao.deleteAll()
                } else {
                    downloadDao.deleteSince(sinceTimestamp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(
    onNavigateBack: () -> Unit = {},
    onClearData: (selection: ClearDataSelection, timeRange: ClearDataTimeRange) -> Unit = { _, _ -> },
    viewModel: PrivacyViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selection by remember { mutableStateOf(ClearDataSelection()) }
    var selectedRange by remember { mutableStateOf(ClearDataTimeRange.ALL_TIME) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val options = listOf(
        ClearDataOptionItem(
            key = "history",
            title = "History",
            description = "Clears browsing history and visited page URLs from the selected period.",
            icon = Icons.Default.History,
            checked = selection.history,
            onToggle = { selection = selection.copy(history = it) }
        ),
        ClearDataOptionItem(
            key = "cookies",
            title = "Cookies",
            description = "Signs you out of most websites and clears stored session & tracking cookies.",
            icon = Icons.Default.Cookie,
            checked = selection.cookies,
            onToggle = { selection = selection.copy(cookies = it) }
        ),
        ClearDataOptionItem(
            key = "cache",
            title = "Cache",
            description = "Frees up storage by removing cached images, scripts, and page resources.",
            icon = Icons.Default.Cached,
            checked = selection.cache,
            onToggle = { selection = selection.copy(cache = it) }
        ),
        ClearDataOptionItem(
            key = "site_data",
            title = "Site Data",
            description = "Removes offline website databases, localStorage, and service worker storage.",
            icon = Icons.Default.Storage,
            checked = selection.siteData,
            onToggle = { selection = selection.copy(siteData = it) }
        ),
        ClearDataOptionItem(
            key = "downloads",
            title = "Downloads",
            description = "Clears your in-app download history list (downloaded files remain on device).",
            icon = Icons.Default.Download,
            checked = selection.downloads,
            onToggle = { selection = selection.copy(downloads = it) }
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clear Browsing Data") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Time range",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedRange.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Delete data from") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            ClearDataTimeRange.entries.forEach { range ->
                                DropdownMenuItem(
                                    text = { Text(range.label) },
                                    onClick = {
                                        selectedRange = range
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Data to clear",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(options, key = { it.key }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.onToggle(!item.checked) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    ListItem(
                        leadingContent = {
                            Icon(imageVector = item.icon, contentDescription = null)
                        },
                        headlineContent = {
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        supportingContent = {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Checkbox(
                                checked = item.checked,
                                onCheckedChange = item.onToggle
                            )
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { showConfirmDialog = true },
                    enabled = selection.hasAnySelected(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
                        Text("Clear Data")
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        val selectedNames = buildList {
            if (selection.history) add("History")
            if (selection.cookies) add("Cookies")
            if (selection.cache) add("Cache")
            if (selection.siteData) add("Site Data")
            if (selection.downloads) add("Downloads")
        }.joinToString(", ")

        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Clear Browsing Data?") },
            text = {
                Text(
                    "This will permanently remove: $selectedNames (${selectedRange.label}). " +
                        "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        viewModel.clearDatabaseRecords(selection, selectedRange)
                        if (selection.cookies) {
                            CookieManager.getInstance().removeAllCookies(null)
                            CookieManager.getInstance().flush()
                        }
                        if (selection.siteData) {
                            WebStorage.getInstance().deleteAllData()
                        }
                        if (selection.cache) {
                            context.cacheDir.deleteRecursively()
                        }
                        onClearData(selection, selectedRange)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Selected browsing data cleared")
                        }
                    }
                ) {
                    Text(
                        text = "Clear",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
