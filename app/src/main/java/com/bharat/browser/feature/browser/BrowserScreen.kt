package com.bharat.browser.feature.browser

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.design.DeepNavy
import com.bharat.browser.core.design.IndianGreen
import com.bharat.browser.core.design.PureWhite
import com.bharat.browser.core.design.Saffron
import com.bharat.browser.core.webview.BharatWebChromeCallbacksAdapter
import com.bharat.browser.core.webview.BharatWebChromeClient
import com.bharat.browser.core.webview.BharatWebViewCallbacksAdapter
import com.bharat.browser.core.webview.BharatWebViewClient
import com.bharat.browser.core.webview.WebViewConfig
import com.bharat.browser.core.webview.WebViewFactory

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
    navController: NavController,
    viewModel: BrowserViewModel = hiltViewModel(),
    initialUrl: String? = null,
    tabCount: Int = 1
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val currentUrl by viewModel.currentUrl.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val canGoBack by viewModel.canGoBack.collectAsStateWithLifecycle()
    val canGoForward by viewModel.canGoForward.collectAsStateWithLifecycle()
    val isDesktopMode by viewModel.isDesktopMode.collectAsStateWithLifecycle()
    val isReaderMode by viewModel.isReaderMode.collectAsStateWithLifecycle()
    val isAdBlockEnabled by viewModel.isAdBlockEnabled.collectAsStateWithLifecycle()
    val isDataSaverEnabled by viewModel.isDataSaverEnabled.collectAsStateWithLifecycle()
    val blockImages by viewModel.blockImages.collectAsStateWithLifecycle()
    val blockThirdPartyCookies by viewModel.blockThirdPartyCookies.collectAsStateWithLifecycle()
    val fontSizeZoom by viewModel.fontSizeZoom.collectAsStateWithLifecycle()
    val liveTabCount by viewModel.tabCount.collectAsStateWithLifecycle()
    val isIncognito by viewModel.isIncognito.collectAsStateWithLifecycle()
    val findQuery by viewModel.findQuery.collectAsStateWithLifecycle()
    val findActiveMatchIndex by viewModel.findActiveMatchIndex.collectAsStateWithLifecycle()
    val findTotalMatches by viewModel.findTotalMatches.collectAsStateWithLifecycle()

    var urlInput by remember { mutableStateOf("") }
    var isUrlFieldFocused by remember { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isFindInPageVisible by remember { mutableStateOf(false) }

    LaunchedEffect(currentUrl, isUrlFieldFocused) {
        if (!isUrlFieldFocused) {
            urlInput = if (currentUrl == Constants.HOMEPAGE_URL) "" else currentUrl
        }
    }

    val webView = remember {
        val webViewClient = BharatWebViewClient(
            callbacks = BharatWebViewCallbacksAdapter(
                onPageStartedCb = { url, title, back, forward ->
                    viewModel.onPageStarted(url, title, back, forward)
                },
                onPageFinishedCb = { url, title, back, forward ->
                    viewModel.onPageFinished(url, title, back, forward)
                },
                onNavigationStateChangedCb = { url, back, forward ->
                    viewModel.onNavigationStateChanged(url, back, forward)
                },
                onSaveHistoryCb = { url, title ->
                    viewModel.onSaveHistory(url, title)
                },
                onAdBlockedCb = { _ ->
                    viewModel.onAdBlocked()
                }
            ),
            adBlockEngine = viewModel.adBlockEngine,
            isIncognito = isIncognito
        )

        val webChromeClient = BharatWebChromeClient(
            callbacks = BharatWebChromeCallbacksAdapter(
                onProgressChangedCb = { newProgress ->
                    viewModel.onProgressChanged(newProgress)
                },
                onReceivedTitleCb = { title ->
                    viewModel.onReceivedTitle(title)
                }
            ),
            isIncognito = isIncognito,
            context = context
        )

        WebViewFactory.create(
            context = context,
            config = WebViewConfig(
                isIncognito = isIncognito,
                dataSaverEnabled = isDataSaverEnabled,
                desktopMode = isDesktopMode,
                blockThirdPartyCookies = blockThirdPartyCookies
            )
        ).apply {
            this.webViewClient = webViewClient
            this.webChromeClient = webChromeClient
            settings.loadsImagesAutomatically = !blockImages
            settings.textZoom = fontSizeZoom
            setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                viewModel.onFindMatchesUpdated(activeMatchOrdinal, numberOfMatches)
            }
            setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
                viewModel.startDownload(
                    context = context,
                    url = url,
                    userAgent = userAgent,
                    contentDisposition = contentDisposition,
                    mimeType = mimeType,
                    contentLength = contentLength
                )
            }
        }
    }

    LaunchedEffect(webView, isDataSaverEnabled, blockImages, blockThirdPartyCookies, fontSizeZoom, isIncognito) {
        WebViewFactory.updateDataSaver(webView, isDataSaverEnabled, isIncognito)
        webView.settings.loadsImagesAutomatically = !blockImages
        webView.settings.textZoom = fontSizeZoom
        CookieManager.getInstance().setAcceptThirdPartyCookies(
            webView,
            !blockThirdPartyCookies && !isIncognito
        )
    }

    DisposableEffect(webView) {
        viewModel.attachWebView(webView)
        onDispose {
            viewModel.detachWebView(webView)
            WebViewFactory.destroyWebView(
                webView = webView,
                clearPrivateData = viewModel.isIncognito.value
            )
        }
    }

    LaunchedEffect(initialUrl, webView) {
        if (!initialUrl.isNullOrBlank()) {
            viewModel.loadUrl(initialUrl)
        } else if (webView.url == null && currentUrl != Constants.HOMEPAGE_URL) {
            webView.loadUrl(currentUrl)
        }
    }

    BackHandler(enabled = isFindInPageVisible || canGoBack) {
        if (isFindInPageVisible) {
            isFindInPageVisible = false
            viewModel.clearFindInPage()
        } else if (canGoBack) {
            viewModel.goBack()
        }
    }

    val isSecureConnection = currentUrl.startsWith("https://", ignoreCase = true)

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                BrowserTopBar(
                    urlInput = urlInput,
                    onUrlInputChange = { urlInput = it },
                    onUrlFocusChange = { focused -> isUrlFieldFocused = focused },
                    onSubmitUrl = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        viewModel.loadUrl(urlInput)
                    },
                    isSecure = isSecureConnection,
                    isBlankPage = currentUrl.isBlank() || currentUrl == Constants.HOMEPAGE_URL,
                    isLoading = isLoading,
                    isIncognito = isIncognito,
                    onReloadOrStop = {
                        if (isLoading) viewModel.stop() else viewModel.refresh()
                    }
                )

                if (isLoading && progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { (progress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = Saffron,
                        trackColor = Saffron.copy(alpha = 0.2f)
                    )
                } else if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = Saffron,
                        trackColor = Saffron.copy(alpha = 0.2f)
                    )
                }

                AnimatedVisibility(visible = isFindInPageVisible) {
                    FindInPageOverlay(
                        query = findQuery,
                        onQueryChange = { viewModel.updateFindQuery(it) },
                        activeMatchIndex = findActiveMatchIndex,
                        totalMatches = findTotalMatches,
                        onPrevious = { viewModel.findPrevious() },
                        onNext = { viewModel.findNext() },
                        onClose = {
                            isFindInPageVisible = false
                            viewModel.clearFindInPage()
                        }
                    )
                }
            }
        },
        bottomBar = {
            BrowserBottomBar(
                canGoBack = canGoBack,
                canGoForward = canGoForward,
                tabCount = maxOf(tabCount, liveTabCount),
                isIncognito = isIncognito,
                onBackClick = { viewModel.goBack() },
                onForwardClick = { viewModel.goForward() },
                onHomeClick = { navController.navigate("home") },
                onTabsClick = { navController.navigate("tabs") },
                onMenuClick = { isMenuExpanded = true },
                menuContent = {
                    BrowserOverflowMenu(
                        expanded = isMenuExpanded,
                        onDismiss = { isMenuExpanded = false },
                        isDesktopMode = isDesktopMode,
                        isReaderMode = isReaderMode,
                        isAdBlockEnabled = isAdBlockEnabled,
                        isIncognito = isIncognito,
                        onNewTab = {
                            isMenuExpanded = false
                            viewModel.openNewTab(incognito = false)
                        },
                        onIncognito = {
                            isMenuExpanded = false
                            viewModel.openNewTab(incognito = !isIncognito)
                        },
                        onAddBookmark = {
                            isMenuExpanded = false
                            viewModel.addBookmark(context)
                        },
                        onBookmarks = {
                            isMenuExpanded = false
                            navController.navigate("bookmarks")
                        },
                        onHistory = {
                            isMenuExpanded = false
                            navController.navigate("history")
                        },
                        onDownloads = {
                            isMenuExpanded = false
                            navController.navigate("downloads")
                        },
                        onFindInPage = {
                            isMenuExpanded = false
                            isFindInPageVisible = true
                        },
                        onToggleReaderMode = {
                            isMenuExpanded = false
                            viewModel.toggleReaderMode()
                        },
                        onToggleDesktopSite = {
                            isMenuExpanded = false
                            viewModel.toggleDesktopMode()
                        },
                        onToggleAdBlock = {
                            isMenuExpanded = false
                            viewModel.toggleAdBlock()
                        },
                        onCopyUrl = {
                            isMenuExpanded = false
                            viewModel.copyUrl(context)
                        },
                        onShare = {
                            isMenuExpanded = false
                            viewModel.shareUrl(context)
                        },
                        onSettings = {
                            isMenuExpanded = false
                            navController.navigate("settings")
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                factory = { webView },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun BrowserTopBar(
    urlInput: String,
    onUrlInputChange: (String) -> Unit,
    onUrlFocusChange: (Boolean) -> Unit,
    onSubmitUrl: () -> Unit,
    isSecure: Boolean,
    isBlankPage: Boolean,
    isLoading: Boolean,
    isIncognito: Boolean,
    onReloadOrStop: () -> Unit
) {
    val barColor = if (isIncognito) DeepNavy else MaterialTheme.colorScheme.surface
    val fieldColor = if (isIncognito) {
        PureWhite.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val textColor = if (isIncognito) PureWhite else MaterialTheme.colorScheme.onSurface
    val hintColor = if (isIncognito) {
        PureWhite.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = barColor,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(22.dp),
                color = fieldColor,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isIncognito) Saffron.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val securityIcon = when {
                        isIncognito -> Icons.Default.VisibilityOff
                        isBlankPage -> Icons.Default.Public
                        isSecure -> Icons.Default.Lock
                        else -> Icons.Default.LockOpen
                    }
                    val securityTint = when {
                        isIncognito -> Saffron
                        isBlankPage -> hintColor
                        isSecure -> IndianGreen
                        else -> MaterialTheme.colorScheme.error
                    }

                    Icon(
                        imageVector = securityIcon,
                        contentDescription = if (isSecure) "Secure HTTPS" else "Connection status",
                        tint = securityTint,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (urlInput.isEmpty()) {
                            Text(
                                text = if (isIncognito) "Incognito search or URL" else "Search or enter URL",
                                style = MaterialTheme.typography.bodyMedium,
                                color = hintColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = urlInput,
                            onValueChange = onUrlInputChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { onUrlFocusChange(it.isFocused) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = textColor),
                            cursorBrush = SolidColor(Saffron),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Go
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = { onSubmitUrl() }
                            )
                        )
                    }

                    if (urlInput.isNotEmpty()) {
                        IconButton(
                            onClick = { onUrlInputChange("") },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear URL",
                                tint = hintColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onReloadOrStop,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isLoading) Icons.Default.Close else Icons.Default.Refresh,
                    contentDescription = if (isLoading) "Stop loading" else "Reload page",
                    tint = if (isIncognito) PureWhite else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun FindInPageOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    activeMatchIndex: Int,
    totalMatches: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FindInPage,
                contentDescription = null,
                tint = Saffron,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Find in page...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(Saffron),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onNext() })
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (query.isEmpty()) "0/0" else "$activeMatchIndex/$totalMatches",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            IconButton(onClick = onPrevious, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Previous match"
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Next match"
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close find in page"
                )
            }
        }
    }
}

@Composable
private fun BrowserBottomBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    tabCount: Int,
    isIncognito: Boolean,
    onBackClick: () -> Unit,
    onForwardClick: () -> Unit,
    onHomeClick: () -> Unit,
    onTabsClick: () -> Unit,
    onMenuClick: () -> Unit,
    menuContent: @Composable () -> Unit
) {
    val barColor = if (isIncognito) DeepNavy else MaterialTheme.colorScheme.surface
    val contentTint = if (isIncognito) PureWhite else MaterialTheme.colorScheme.onSurface
    val disabledTint = contentTint.copy(alpha = 0.35f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = barColor,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp
    ) {
        Column {
            HorizontalDivider(
                color = if (isIncognito) {
                    PureWhite.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onBackClick, enabled = canGoBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (canGoBack) contentTint else disabledTint
                    )
                }

                IconButton(onClick = onForwardClick, enabled = canGoForward) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Forward",
                        tint = if (canGoForward) contentTint else disabledTint
                    )
                }

                IconButton(onClick = onHomeClick) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = contentTint
                    )
                }

                IconButton(onClick = onTabsClick) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .border(
                                width = 1.8.dp,
                                color = contentTint,
                                shape = RoundedCornerShape(5.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tabCount > 99) "99+" else tabCount.coerceAtLeast(1).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = contentTint
                        )
                    }
                }

                Box {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = contentTint
                        )
                    }
                    menuContent()
                }
            }
        }
    }
}

@Composable
private fun BrowserOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    isDesktopMode: Boolean,
    isReaderMode: Boolean,
    isAdBlockEnabled: Boolean,
    isIncognito: Boolean,
    onNewTab: () -> Unit,
    onIncognito: () -> Unit,
    onAddBookmark: () -> Unit,
    onBookmarks: () -> Unit,
    onHistory: () -> Unit,
    onDownloads: () -> Unit,
    onFindInPage: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onToggleDesktopSite: () -> Unit,
    onToggleAdBlock: () -> Unit,
    onCopyUrl: () -> Unit,
    onShare: () -> Unit,
    onSettings: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        DropdownMenuItem(
            text = { Text("New Tab") },
            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
            onClick = onNewTab
        )
        DropdownMenuItem(
            text = { Text(if (isIncognito) "Exit Incognito" else "Incognito") },
            leadingIcon = { Icon(Icons.Default.VisibilityOff, contentDescription = null) },
            trailingIcon = if (isIncognito) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = Saffron) }
            } else {
                null
            },
            onClick = onIncognito
        )
        DropdownMenuItem(
            text = { Text("Add Bookmark") },
            leadingIcon = { Icon(Icons.Default.BookmarkAdd, contentDescription = null) },
            onClick = onAddBookmark
        )
        DropdownMenuItem(
            text = { Text("Bookmarks") },
            leadingIcon = { Icon(Icons.Default.Bookmarks, contentDescription = null) },
            onClick = onBookmarks
        )
        DropdownMenuItem(
            text = { Text("History") },
            leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
            onClick = onHistory
        )
        DropdownMenuItem(
            text = { Text("Downloads") },
            leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
            onClick = onDownloads
        )
        DropdownMenuItem(
            text = { Text("Find in Page") },
            leadingIcon = { Icon(Icons.Default.FindInPage, contentDescription = null) },
            onClick = onFindInPage
        )
        DropdownMenuItem(
            text = { Text("Reader Mode") },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
            trailingIcon = if (isReaderMode) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = Saffron) }
            } else {
                null
            },
            onClick = onToggleReaderMode
        )
        DropdownMenuItem(
            text = { Text("Desktop Site") },
            leadingIcon = { Icon(Icons.Default.DesktopWindows, contentDescription = null) },
            trailingIcon = if (isDesktopMode) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = Saffron) }
            } else {
                null
            },
            onClick = onToggleDesktopSite
        )
        DropdownMenuItem(
            text = { Text("Ad Block") },
            leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
            trailingIcon = if (isAdBlockEnabled) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = IndianGreen) }
            } else {
                null
            },
            onClick = onToggleAdBlock
        )
        DropdownMenuItem(
            text = { Text("Copy Link") },
            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
            onClick = onCopyUrl
        )
        DropdownMenuItem(
            text = { Text("Share") },
            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
            onClick = onShare
        )
        DropdownMenuItem(
            text = { Text("Settings") },
            leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
            onClick = onSettings
        )
    }
}
