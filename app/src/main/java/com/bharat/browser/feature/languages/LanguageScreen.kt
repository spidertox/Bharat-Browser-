package com.bharat.browser.feature.languages

import android.app.Activity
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(
    onNavigateBack: () -> Unit = {},
    onLanguageApplied: (String) -> Unit = {},
    viewModel: LanguageViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val persistedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    var pendingLanguage by remember { mutableStateOf(persistedLanguage) }

    LaunchedEffect(persistedLanguage) {
        pendingLanguage = persistedLanguage
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose Language / भाषा चुनें") },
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
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Preview card in the currently highlighted language
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Preview",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                            )
                            Text(
                                text = getPreviewText(pendingLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.selectLanguage(pendingLanguage)
                            LocaleHelper.setLocale(context, pendingLanguage)
                            onLanguageApplied(pendingLanguage)
                            (context as? Activity)?.recreate()
                            onNavigateBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(text = getApplyButtonLabel(pendingLanguage))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.languages, key = { it.code }) { language ->
                val isSelected = pendingLanguage == language.code
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pendingLanguage = language.code },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Column {
                                Text(
                                    text = language.nativeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = when (language.code) {
                                        "bho", "mai" -> "${language.name} (UI uses Hindi fallback)"
                                        else -> language.name
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(0.dp))
                        RadioButton(
                            selected = isSelected,
                            onClick = { pendingLanguage = language.code }
                        )
                    }
                }
            }
        }
    }
}

private fun getPreviewText(langCode: String): String {
    return when (langCode) {
        "hi" -> "भारत ब्राउज़र में आपका स्वागत है — तेज़, सुरक्षित और निजी ब्राउज़िंग।"
        "bho" -> "भारत ब्राउज़र में रउआ सभे के स्वागत बा — तेज आ सुरक्षित ब्राउज़िंग।"
        "mai" -> "भारत ब्राउज़र मे अहाँक स्वागत अछि — तेज आ सुरक्षित ब्राउज़िंग।"
        "bn" -> "ভারত ব্রাউজারে স্বাগতম — দ্রুত, নিরাপদ এবং ব্যক্তিগত ব্রাউজিং।"
        "mr" -> "भारत ब्राउझरमध्ये आपले स्वागत आहे — जलद, सुरक्षित आणि खाजगी ब्राउझिंग."
        "ta" -> "பாரத் உலாவிற்கு வரவேற்கிறோம் — வேகமான, பாதுகாப்பான உலாவல்."
        "te" -> "భారత్ బ్రౌజర్‌కు స్వాగతం — వేగవంతమైన, సురక్షితమైన బ్రౌజింగ్."
        else -> "Welcome to Bharat Browser — Fast, safe, and private browsing."
    }
}

private fun getApplyButtonLabel(langCode: String): String {
    return when (langCode) {
        "hi", "bho", "mai" -> "लागू करें / Apply"
        "bn" -> "প্রয়োগ করুন / Apply"
        "mr" -> "लागू करा / Apply"
        "ta" -> "பயன்படுத்து / Apply"
        "te" -> "వర్తింపజేయి / Apply"
        else -> "Apply"
    }
}
