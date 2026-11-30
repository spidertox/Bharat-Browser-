package com.bharat.browser.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bharat.browser.R
import com.bharat.browser.data.local.SearchEngines
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToLanguage: () -> Unit = {},
    onNavigateToPrivacy: () -> Unit = {},
    onNavigateToAdBlock: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val searchEngine by viewModel.searchEngine.collectAsStateWithLifecycle()
    val isAdBlockEnabled by viewModel.isAdBlockEnabled.collectAsStateWithLifecycle()
    val isDataSaverEnabled by viewModel.isDataSaverEnabled.collectAsStateWithLifecycle()
    val fontSize by viewModel.fontSize.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val homepage by viewModel.homepage.collectAsStateWithLifecycle()
    val blockThirdPartyCookies by viewModel.blockThirdPartyCookies.collectAsStateWithLifecycle()
    val blockImages by viewModel.blockImages.collectAsStateWithLifecycle()

    var showSearchEngineMenu by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showHomepageDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // GENERAL
            item { SettingsSectionHeader("General") }

            item {
                ListItem(
                    modifier = Modifier.clickable { onNavigateToLanguage() },
                    leadingContent = {
                        Icon(Icons.Default.Language, contentDescription = null)
                    },
                    headlineContent = { Text("Language") },
                    supportingContent = { Text(languageDisplayName(selectedLanguage)) },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open")
                    }
                )
            }

            item {
                Box {
                    ListItem(
                        modifier = Modifier.clickable { showSearchEngineMenu = true },
                        leadingContent = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        headlineContent = { Text("Search Engine") },
                        supportingContent = {
                            val current = SearchEngines.findByName(searchEngine)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (current.logoResId != null) {
                                    Image(
                                        painter = painterResource(id = current.logoResId),
                                        contentDescription = current.name,
                                        modifier = Modifier.size(20.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                } else {
                                    Text(text = current.iconEmoji, fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = current.name)
                            }
                        },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Select")
                        }
                    )
                    DropdownMenu(
                        expanded = showSearchEngineMenu,
                        onDismissRequest = { showSearchEngineMenu = false }
                    ) {
                        SearchEngines.engines.forEach { engine ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (engine.logoResId != null) {
                                            Image(
                                                painter = painterResource(id = engine.logoResId),
                                                contentDescription = engine.name,
                                                modifier = Modifier.size(20.dp),
                                                contentScale = ContentScale.Fit,
                                            )
                                        } else {
                                            Text(text = engine.iconEmoji, fontSize = 18.sp)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = engine.name)
                                    }
                                },
                                onClick = {
                                    viewModel.setSearchEngine(engine.name)
                                    showSearchEngineMenu = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                ListItem(
                    modifier = Modifier.clickable { showThemeDialog = true },
                    leadingContent = {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                    },
                    headlineContent = { Text("Theme") },
                    supportingContent = { Text(themeMode) },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Choose Theme")
                    }
                )
            }

            item {
                ListItem(
                    modifier = Modifier.clickable { showHomepageDialog = true },
                    leadingContent = {
                        Icon(Icons.Default.Home, contentDescription = null)
                    },
                    headlineContent = { Text("Homepage") },
                    supportingContent = { Text(homepage) },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Edit Homepage")
                    }
                )
            }

            item { HorizontalDivider() }

            // PRIVACY & SECURITY
            item { SettingsSectionHeader("Privacy & Security") }

            item {
                ListItem(
                    modifier = Modifier.clickable { onNavigateToPrivacy() },
                    leadingContent = {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null)
                    },
                    headlineContent = { Text("Clear Data") },
                    supportingContent = { Text("Clear history, cookies, cache, site data, and downloads") },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open")
                    }
                )
            }

            item {
                ListItem(
                    modifier = Modifier.clickable {
                        viewModel.setBlockThirdPartyCookies(!blockThirdPartyCookies)
                    },
                    leadingContent = {
                        Icon(Icons.Default.Cookie, contentDescription = null)
                    },
                    headlineContent = { Text("Block third-party cookies") },
                    supportingContent = {
                        Text(if (blockThirdPartyCookies) "Blocked across sites" else "Allowed")
                    },
                    trailingContent = {
                        Switch(
                            checked = blockThirdPartyCookies,
                            onCheckedChange = { viewModel.setBlockThirdPartyCookies(it) }
                        )
                    }
                )
            }

            item { HorizontalDivider() }

            // AD BLOCKING
            item { SettingsSectionHeader("Ad Blocking") }

            item {
                ListItem(
                    modifier = Modifier.clickable { viewModel.setAdBlockEnabled(!isAdBlockEnabled) },
                    leadingContent = {
                        Icon(Icons.Default.Shield, contentDescription = null)
                    },
                    headlineContent = { Text("Ad Blocker") },
                    supportingContent = {
                        Text(if (isAdBlockEnabled) "Enabled — blocking ads & trackers" else "Disabled")
                    },
                    trailingContent = {
                        Switch(
                            checked = isAdBlockEnabled,
                            onCheckedChange = { viewModel.setAdBlockEnabled(it) }
                        )
                    }
                )
            }

            item {
                ListItem(
                    modifier = Modifier.clickable { onNavigateToAdBlock() },
                    leadingContent = {
                        Icon(Icons.Default.Tune, contentDescription = null)
                    },
                    headlineContent = { Text("Manage exceptions") },
                    supportingContent = { Text("View blocked count & allowlisted sites") },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open")
                    }
                )
            }

            item { HorizontalDivider() }

            // DATA SAVER
            item { SettingsSectionHeader("Data Saver") }

            item {
                ListItem(
                    modifier = Modifier.clickable { viewModel.setDataSaverEnabled(!isDataSaverEnabled) },
                    leadingContent = {
                        Icon(Icons.Default.DataSaverOn, contentDescription = null)
                    },
                    headlineContent = { Text("Data Saver") },
                    supportingContent = {
                        Text(if (isDataSaverEnabled) "On — reduces mobile data usage" else "Off")
                    },
                    trailingContent = {
                        Switch(
                            checked = isDataSaverEnabled,
                            onCheckedChange = { viewModel.setDataSaverEnabled(it) }
                        )
                    }
                )
            }

            item {
                ListItem(
                    modifier = Modifier.clickable { viewModel.setBlockImages(!blockImages) },
                    leadingContent = {
                        Icon(Icons.Default.ImageNotSupported, contentDescription = null)
                    },
                    headlineContent = { Text("Block images") },
                    supportingContent = {
                        Text(if (blockImages) "Images disabled to save data" else "Load images normally")
                    },
                    trailingContent = {
                        Switch(
                            checked = blockImages,
                            onCheckedChange = { viewModel.setBlockImages(it) }
                        )
                    }
                )
            }

            item { HorizontalDivider() }

            // ACCESSIBILITY
            item { SettingsSectionHeader("Accessibility") }

            item {
                val fontSizeLabel = fontSizeDisplayName(fontSize)
                ListItem(
                    leadingContent = {
                        Icon(Icons.Default.FormatSize, contentDescription = null)
                    },
                    headlineContent = { Text("Font size") },
                    supportingContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(fontSizeLabel)
                            Slider(
                                value = fontSize.toFloat(),
                                onValueChange = { viewModel.setFontSize(it.roundToInt()) },
                                valueRange = 0f..3f,
                                steps = 2
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Small", style = MaterialTheme.typography.labelSmall)
                                Text("Medium", style = MaterialTheme.typography.labelSmall)
                                Text("Large", style = MaterialTheme.typography.labelSmall)
                                Text("XL", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    },
                    trailingContent = {
                        Text(
                            text = fontSizeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                )
            }

            item { HorizontalDivider() }

            // ABOUT
            item { SettingsSectionHeader("About") }

            item {
                ListItem(
                    leadingContent = {
                        Image(
                            painter = painterResource(id = R.drawable.bharat_icon),
                            contentDescription = "Bharat Browser Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    },
                    headlineContent = { Text("Bharat Browser") },
                    supportingContent = { Text("Apni Bhasha, Apna Internet • 100% Free") },
                    trailingContent = {
                        Text(
                            text = "v1.0.0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            item {
                ListItem(
                    modifier = Modifier.clickable { showPrivacyPolicyDialog = true },
                    leadingContent = {
                        Icon(Icons.Default.Policy, contentDescription = null)
                    },
                    headlineContent = { Text("Privacy Policy") },
                    supportingContent = { Text("How Bharat Browser protects your data") },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "View")
                    }
                )
            }

            item {
                ListItem(
                    modifier = Modifier.clickable { showLicensesDialog = true },
                    leadingContent = {
                        Icon(Icons.Default.Description, contentDescription = null)
                    },
                    headlineContent = { Text("Open Source Licenses") },
                    supportingContent = { Text("Third-party libraries and acknowledgements") },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "View")
                    }
                )
            }
        }
    }

    if (showThemeDialog) {
        val themeOptions = listOf(
            SettingsViewModel.THEME_LIGHT,
            SettingsViewModel.THEME_DARK,
            SettingsViewModel.THEME_SYSTEM
        )
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose Theme") },
            text = {
                Column {
                    themeOptions.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setThemeMode(option)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode.equals(option, ignoreCase = true),
                                onClick = {
                                    viewModel.setThemeMode(option)
                                    showThemeDialog = false
                                }
                            )
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showHomepageDialog) {
        var urlInput by remember(homepage) { mutableStateOf(homepage) }
        AlertDialog(
            onDismissRequest = { showHomepageDialog = false },
            title = { Text("Set Homepage") },
            text = {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Homepage URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setHomepage(urlInput)
                        showHomepageDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHomepageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            title = { Text("Privacy Policy") },
            text = {
                Text(
                    "Bharat Browser stores your browsing history, bookmarks, preferences, and ad-block " +
                        "exceptions locally on your device. No browsing activity is sold or shared with third-party brokers."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyPolicyDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = { Text("Open Source Licenses") },
            text = {
                Text(
                    "Built with Android Jetpack Compose, Material 3, Dagger Hilt, Room, DataStore, " +
                        "AndroidX WebKit, Retrofit, OkHttp, and Coil — licensed under Apache License 2.0."
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)
    )
}

private fun languageDisplayName(code: String): String {
    return when (code.lowercase()) {
        "hi" -> "हिन्दी (Hindi)"
        "bho" -> "भोजपुरी (Bhojpuri)"
        "mai" -> "मैथिली (Maithili)"
        "bn" -> "বাংলা (Bengali)"
        "mr" -> "मराठी (Marathi)"
        "ta" -> "தமிழ் (Tamil)"
        "te" -> "తెలుగు (Telugu)"
        else -> "English"
    }
}

private fun fontSizeDisplayName(size: Int): String {
    return when (size) {
        SettingsViewModel.FONT_SMALL -> "Small"
        SettingsViewModel.FONT_LARGE -> "Large"
        SettingsViewModel.FONT_XL -> "XL"
        else -> "Medium"
    }
}
