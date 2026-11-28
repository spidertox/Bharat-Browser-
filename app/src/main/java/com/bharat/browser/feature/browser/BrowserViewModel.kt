package com.bharat.browser.feature.browser

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.common.shareUrl as shareUrlExt
import com.bharat.browser.core.common.showToast
import com.bharat.browser.core.database.dao.AdBlockExceptionDao
import com.bharat.browser.core.database.dao.BookmarkDao
import com.bharat.browser.core.database.dao.DownloadDao
import com.bharat.browser.core.database.dao.HistoryDao
import com.bharat.browser.core.database.dao.TabDao
import com.bharat.browser.core.database.entity.BookmarkEntity
import com.bharat.browser.core.database.entity.DownloadEntity
import com.bharat.browser.core.database.entity.DownloadStatus
import com.bharat.browser.core.database.entity.HistoryEntity
import com.bharat.browser.core.database.entity.TabEntity
import com.bharat.browser.core.datastore.PreferencesManager
import com.bharat.browser.core.security.UrlValidator
import com.bharat.browser.core.webview.WebViewFactory
import com.bharat.browser.data.local.SearchEngines
import com.bharat.browser.feature.adblock.AdBlockEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.lang.ref.WeakReference
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class BrowserViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val bookmarkDao: BookmarkDao,
    private val historyDao: HistoryDao,
    private val tabDao: TabDao,
    private val downloadDao: DownloadDao,
    private val adBlockExceptionDao: AdBlockExceptionDao,
    val adBlockEngine: AdBlockEngine
) : ViewModel() {

    private var webViewRef: WeakReference<WebView>? = null
    private var activeTabId: String? = null

    private val _currentUrl = MutableStateFlow(Constants.HOMEPAGE_URL)
    val currentUrl: StateFlow<String> = _currentUrl.asStateFlow()

    private val _pageTitle = MutableStateFlow("New Tab")
    val pageTitle: StateFlow<String> = _pageTitle.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _progress = MutableStateFlow(0)
    val progress: StateFlow<Int> = _progress.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val _canGoForward = MutableStateFlow(false)
    val canGoForward: StateFlow<Boolean> = _canGoForward.asStateFlow()

    private val _isDesktopMode = MutableStateFlow(false)
    val isDesktopMode: StateFlow<Boolean> = _isDesktopMode.asStateFlow()

    private val _isReaderMode = MutableStateFlow(false)
    val isReaderMode: StateFlow<Boolean> = _isReaderMode.asStateFlow()

    private val _findQuery = MutableStateFlow("")
    val findQuery: StateFlow<String> = _findQuery.asStateFlow()

    private val _findActiveMatchIndex = MutableStateFlow(0)
    val findActiveMatchIndex: StateFlow<Int> = _findActiveMatchIndex.asStateFlow()

    private val _findTotalMatches = MutableStateFlow(0)
    val findTotalMatches: StateFlow<Int> = _findTotalMatches.asStateFlow()

    private val _isIncognito = MutableStateFlow(false)
    val isIncognito: StateFlow<Boolean> = _isIncognito.asStateFlow()

    val blockedCount: StateFlow<Int> = adBlockEngine.blockedCountFlow

    val isAdBlockEnabled: StateFlow<Boolean> = preferencesManager.isAdBlockEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true
        )

    val isDataSaverEnabled: StateFlow<Boolean> = preferencesManager.isDataSaverEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val blockImages: StateFlow<Boolean> = preferencesManager.blockImages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val blockThirdPartyCookies: StateFlow<Boolean> = preferencesManager.blockThirdPartyCookies
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true
        )

    val fontSizeZoom: StateFlow<Int> = preferencesManager.fontSize
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = Constants.DEFAULT_FONT_SIZE
        )

    val tabCount: StateFlow<Int> = tabDao.getAll()
        .map { it.size.coerceAtLeast(1) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 1
        )

    private val searchEngine: StateFlow<String> = preferencesManager.searchEngine
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = Constants.DEFAULT_SEARCH_ENGINE
        )

    init {
        viewModelScope.launch {
            preferencesManager.isAdBlockEnabled.collect { enabled ->
                adBlockEngine.isEnabled = enabled
            }
        }
        viewModelScope.launch {
            adBlockExceptionDao.getAll().collect { exceptions ->
                adBlockEngine.updateExceptions(
                    exceptions.filter { it.isAllowed }.map { it.domain }
                )
            }
        }
        viewModelScope.launch {
            preferencesManager.isIncognitoMode.collect { incognito ->
                _isIncognito.value = incognito
            }
        }
    }

    fun attachWebView(webView: WebView) {
        webViewRef = WeakReference(webView)
    }

    fun detachWebView(webView: WebView? = null) {
        val current = webViewRef?.get()
        if (webView == null || current === webView) {
            webViewRef = null
        }
    }

    /**
     * Resolves [url] as either a safe web URL or a search query URL and loads it in the WebView.
     */
    fun loadUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            val activeEngine = runCatching { preferencesManager.searchEngine.first() }
                .getOrDefault(searchEngine.value)
            val resolvedUrl = resolveInputToUrl(trimmed, activeEngine)
            _currentUrl.value = resolvedUrl
            _isReaderMode.value = false
            syncActiveTabRecord(url = resolvedUrl, title = _pageTitle.value)
            webViewRef?.get()?.loadUrl(resolvedUrl)
        }
    }

    fun goBack() {
        val webView = webViewRef?.get() ?: return
        if (webView.canGoBack()) {
            webView.goBack()
        }
    }

    fun goForward() {
        val webView = webViewRef?.get() ?: return
        if (webView.canGoForward()) {
            webView.goForward()
        }
    }

    fun refresh() {
        _isReaderMode.value = false
        webViewRef?.get()?.reload()
    }

    fun stop() {
        webViewRef?.get()?.stopLoading()
        _isLoading.value = false
    }

    fun toggleDesktopMode() {
        val nextMode = !_isDesktopMode.value
        _isDesktopMode.value = nextMode
        webViewRef?.get()?.let { webView ->
            WebViewFactory.setDesktopMode(webView, nextMode)
            webView.reload()
        }
    }

    fun toggleReaderMode() {
        val webView = webViewRef?.get() ?: return
        val next = !_isReaderMode.value
        _isReaderMode.value = next
        if (next) {
            val readerJs = """
                (function() {
                    if (document.getElementById('bharat-reader-style')) return;
                    var style = document.createElement('style');
                    style.id = 'bharat-reader-style';
                    style.innerHTML = 'body { max-width: 720px !important; margin: 16px auto !important; padding: 16px !important; font-size: 18px !important; line-height: 1.7 !important; background: #FAF8F5 !important; color: #1F2937 !important; } header, nav, aside, footer, iframe, .ad, [class*="banner"] { display: none !important; } img { max-width: 100% !important; height: auto !important; }';
                    document.head.appendChild(style);
                })();
            """.trimIndent()
            webView.evaluateJavascript(readerJs, null)
        } else {
            webView.reload()
        }
    }

    fun toggleAdBlock() {
        viewModelScope.launch {
            val next = !isAdBlockEnabled.value
            adBlockEngine.isEnabled = next
            preferencesManager.setAdBlockEnabled(next)
            webViewRef?.get()?.reload()
        }
    }

    fun toggleIncognito() {
        viewModelScope.launch {
            val next = !_isIncognito.value
            _isIncognito.value = next
            preferencesManager.setIncognitoMode(next)
        }
    }

    fun openNewTab(incognito: Boolean = false) {
        viewModelScope.launch {
            _isIncognito.value = incognito
            preferencesManager.setIncognitoMode(incognito)
            activeTabId = UUID.randomUUID().toString()
            _currentUrl.value = Constants.HOMEPAGE_URL
            _pageTitle.value = if (incognito) "Incognito Tab" else "New Tab"
            _progress.value = 0
            _isLoading.value = false
            _canGoBack.value = false
            _canGoForward.value = false
            _isReaderMode.value = false

            if (!incognito) {
                tabDao.insert(
                    TabEntity(
                        id = activeTabId!!,
                        title = _pageTitle.value,
                        url = Constants.HOMEPAGE_URL,
                        isIncognito = false,
                        lastAccessed = System.currentTimeMillis()
                    )
                )
            }

            webViewRef?.get()?.apply {
                clearHistory()
                loadUrl(Constants.HOMEPAGE_URL)
            }
        }
    }

    fun addBookmark(context: Context? = null) {
        val url = _currentUrl.value
        if (url.isBlank() || url == Constants.HOMEPAGE_URL || !UrlValidator.isSafeUrl(url)) {
            context?.showToast("Cannot bookmark this page")
            return
        }

        val title = _pageTitle.value.ifBlank {
            UrlValidator.extractDomain(url) ?: url
        }

        viewModelScope.launch {
            bookmarkDao.insert(
                BookmarkEntity(
                    title = title,
                    url = url
                )
            )
            context?.showToast("Bookmark saved")
        }
    }

    fun copyUrl(context: Context) {
        val url = _currentUrl.value
        if (url.isBlank() || url == Constants.HOMEPAGE_URL) {
            context.showToast("Nothing to copy")
            return
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("URL", url))
        context.showToast("Link copied")
    }

    fun shareUrl(context: Context) {
        val url = _currentUrl.value
        if (url.isBlank() || url == Constants.HOMEPAGE_URL) {
            context.showToast("Nothing to share")
            return
        }
        context.shareUrlExt(url = url, title = _pageTitle.value.takeIf { it.isNotBlank() })
    }

    /**
     * Initiates a file download via Android [DownloadManager] and tracks metadata in Room.
     */
    fun startDownload(
        context: Context,
        url: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?,
        contentLength: Long
    ) {
        if (!UrlValidator.isSafeUrl(url)) {
            context.showToast("Blocked unsafe download link")
            return
        }

        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
            .ifBlank { "download_${System.currentTimeMillis()}" }

        val targetDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val destinationFile = File(targetDir, fileName)

        runCatching {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setDescription("Downloading via Bharat Browser")
                if (!mimeType.isNullOrBlank()) {
                    setMimeType(mimeType)
                }
                addRequestHeader("User-Agent", userAgent)
                val cookie = CookieManager.getInstance().getCookie(url)
                if (!cookie.isNullOrBlank()) {
                    addRequestHeader("Cookie", cookie)
                }
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)

            viewModelScope.launch {
                downloadDao.insert(
                    DownloadEntity(
                        url = url,
                        fileName = fileName,
                        filePath = destinationFile.absolutePath,
                        mimeType = mimeType,
                        fileSize = contentLength.coerceAtLeast(0L),
                        downloadedSize = contentLength.coerceAtLeast(0L),
                        status = DownloadStatus.COMPLETED
                    )
                )
            }
            context.showToast("Downloading $fileName")
        }.onFailure {
            viewModelScope.launch {
                downloadDao.insert(
                    DownloadEntity(
                        url = url,
                        fileName = fileName,
                        filePath = destinationFile.absolutePath,
                        mimeType = mimeType,
                        fileSize = contentLength.coerceAtLeast(0L),
                        status = DownloadStatus.FAILED
                    )
                )
            }
            context.showToast("Failed to start download")
        }
    }

    fun updateFindQuery(query: String) {
        _findQuery.value = query
        val webView = webViewRef?.get() ?: return
        if (query.isEmpty()) {
            webView.clearMatches()
            _findActiveMatchIndex.value = 0
            _findTotalMatches.value = 0
        } else {
            webView.findAllAsync(query)
        }
    }

    fun findNext() {
        if (_findQuery.value.isNotEmpty()) {
            webViewRef?.get()?.findNext(true)
        }
    }

    fun findPrevious() {
        if (_findQuery.value.isNotEmpty()) {
            webViewRef?.get()?.findNext(false)
        }
    }

    fun clearFindInPage() {
        _findQuery.value = ""
        _findActiveMatchIndex.value = 0
        _findTotalMatches.value = 0
        webViewRef?.get()?.clearMatches()
    }

    fun onFindMatchesUpdated(activeMatchOrdinal: Int, numberOfMatches: Int) {
        _findTotalMatches.value = numberOfMatches
        _findActiveMatchIndex.value = if (numberOfMatches > 0) activeMatchOrdinal + 1 else 0
    }

    fun onPageStarted(
        url: String?,
        title: String?,
        canGoBack: Boolean,
        canGoForward: Boolean
    ) {
        if (!url.isNullOrBlank() && !url.startsWith("data:")) {
            _currentUrl.value = url
        }
        if (!title.isNullOrBlank()) {
            _pageTitle.value = title
        }
        _isLoading.value = true
        _isReaderMode.value = false
        _canGoBack.value = canGoBack
        _canGoForward.value = canGoForward
    }

    fun onPageFinished(
        url: String?,
        title: String?,
        canGoBack: Boolean,
        canGoForward: Boolean
    ) {
        if (!url.isNullOrBlank() && !url.startsWith("data:")) {
            _currentUrl.value = url
        }
        if (!title.isNullOrBlank()) {
            _pageTitle.value = title
        }
        _isLoading.value = false
        _progress.value = 100
        _canGoBack.value = canGoBack
        _canGoForward.value = canGoForward
        if (!url.isNullOrBlank() && url != Constants.HOMEPAGE_URL) {
            syncActiveTabRecord(url = url, title = title ?: _pageTitle.value)
        }
    }

    fun onNavigationStateChanged(
        url: String?,
        canGoBack: Boolean,
        canGoForward: Boolean
    ) {
        if (!url.isNullOrBlank() && !url.startsWith("data:")) {
            _currentUrl.value = url
        }
        _canGoBack.value = canGoBack
        _canGoForward.value = canGoForward
    }

    fun onProgressChanged(newProgress: Int) {
        val clamped = newProgress.coerceIn(0, 100)
        _progress.value = clamped
        _isLoading.value = clamped in 1..99
    }

    fun onReceivedTitle(title: String) {
        if (title.isNotBlank()) {
            _pageTitle.value = title
        }
    }

    fun onSaveHistory(url: String, title: String?) {
        if (_isIncognito.value) return
        if (url.isBlank() || url == Constants.HOMEPAGE_URL || !UrlValidator.isSafeUrl(url)) return

        val resolvedTitle = title?.takeIf { it.isNotBlank() }
            ?: UrlValidator.extractDomain(url)
            ?: url

        viewModelScope.launch {
            historyDao.insert(
                HistoryEntity(
                    title = resolvedTitle,
                    url = url
                )
            )
        }
    }

    fun onAdBlocked() {
        // Blocked count is updated atomically inside AdBlockEngine.shouldBlock
    }

    private fun syncActiveTabRecord(url: String, title: String) {
        if (_isIncognito.value || url == Constants.HOMEPAGE_URL) return
        val tabId = activeTabId ?: UUID.randomUUID().toString().also { activeTabId = it }
        val resolvedTitle = title.ifBlank { UrlValidator.extractDomain(url) ?: "New Tab" }
        viewModelScope.launch {
            tabDao.insert(
                TabEntity(
                    id = tabId,
                    title = resolvedTitle,
                    url = url,
                    isIncognito = false,
                    lastAccessed = System.currentTimeMillis()
                )
            )
        }
    }

    /**
     * Converts raw user omnibox input into a validated URL or search engine query URL.
     */
    fun resolveInputToUrl(input: String, engine: String = searchEngine.value): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return Constants.HOMEPAGE_URL

        if (UrlValidator.isSearchQuery(trimmed)) {
            return SearchEngines.getSearchUrl(engine, trimmed)
        }

        return if (UrlValidator.isSafeUrl(trimmed)) {
            UrlValidator.sanitizeUrl(trimmed)
        } else {
            Constants.HOMEPAGE_URL
        }
    }
}
