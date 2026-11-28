package com.bharat.browser.feature.tabs

import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.database.entity.TabEntity
import com.bharat.browser.core.design.BharatButton
import com.bharat.browser.core.design.DeepNavy
import com.bharat.browser.core.design.NavyContainerDark
import com.bharat.browser.core.design.PureWhite
import com.bharat.browser.core.design.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabsScreen(
    navController: NavController,
    viewModel: TabsViewModel = hiltViewModel()
) {
    val tabs by viewModel.tabs.collectAsStateWithLifecycle()
    val activeTabId by viewModel.activeTabId.collectAsStateWithLifecycle()
    val hasIncognitoTabs = tabs.any { it.isIncognito }

    val openTabInBrowser: (TabEntity) -> Unit = { tab ->
        viewModel.switchTab(tab.id)
        if (tab.url.isBlank() || tab.url == Constants.HOMEPAGE_URL) {
            navController.navigate("browser")
        } else {
            navController.navigate("browser?url=${Uri.encode(tab.url)}")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tabs (${tabs.size})",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (hasIncognitoTabs) {
                        IconButton(onClick = { viewModel.closeIncognito() }) {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = "Close incognito tabs",
                                tint = Saffron
                            )
                        }
                    }
                    if (tabs.isNotEmpty()) {
                        TextButton(onClick = { viewModel.closeAll() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                tint = Saffron,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Close All",
                                color = Saffron,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.createTab()
                    navController.navigate("browser")
                },
                containerColor = Saffron,
                contentColor = PureWhite
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Tab"
                )
            }
        }
    ) { innerPadding ->
        if (tabs.isEmpty()) {
            TabsEmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onCreateTab = {
                    viewModel.createTab()
                    navController.navigate("browser")
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 12.dp,
                    bottom = 88.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = tabs,
                    key = { it.id }
                ) { tab ->
                    TabPreviewCard(
                        tab = tab,
                        isActive = tab.id == activeTabId,
                        onClick = { openTabInBrowser(tab) },
                        onClose = { viewModel.closeTab(tab.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TabPreviewCard(
    tab: TabEntity,
    isActive: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit
) {
    val isIncognito = tab.isIncognito
    val cardContainerColor = when {
        isIncognito -> DeepNavy
        else -> MaterialTheme.colorScheme.surface
    }
    val headerContainerColor = when {
        isIncognito -> NavyContainerDark
        isActive -> Saffron.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val titleColor = if (isIncognito) PureWhite else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isIncognito) {
        PureWhite.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderStroke = when {
        isActive -> BorderStroke(2.dp, Saffron)
        isIncognito -> BorderStroke(1.dp, Color(0xFF2B3E5E))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp),
        border = borderStroke
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Card Header with icon, title, and close X button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerContainerColor)
                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isIncognito) Icons.Default.VisibilityOff else Icons.Default.Public,
                    contentDescription = if (isIncognito) "Incognito tab" else "Tab",
                    tint = if (isIncognito || isActive) Saffron else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = tab.title.ifBlank { if (isIncognito) "Incognito Tab" else "New Tab" },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close tab",
                        tint = titleColor.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(
                color = if (isIncognito) {
                    PureWhite.copy(alpha = 0.1f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )

            // Preview Body
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    if (isIncognito) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Saffron.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "INCOGNITO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Saffron,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Text(
                        text = tab.url.ifBlank { Constants.HOMEPAGE_URL },
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Saffron)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabsEmptyState(
    onCreateTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Saffron.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Tab,
                contentDescription = null,
                tint = Saffron,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No Open Tabs",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Open a new tab to start browsing safely with Bharat Browser.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        BharatButton(
            text = "New Tab",
            onClick = onCreateTab,
            leadingIcon = Icons.Default.Add
        )
    }
}
