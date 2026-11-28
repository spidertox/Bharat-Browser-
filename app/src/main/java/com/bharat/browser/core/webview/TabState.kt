package com.bharat.browser.core.webview

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.webkit.WebView
import com.bharat.browser.core.security.UrlValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.lang.ref.WeakReference
import java.util.UUID

/**
 * Immutable snapshot representing a single browser tab's UI and navigation state.
 */
data class TabState(
    val id: String = UUID.randomUUID().toString(),
    val title: String = DEFAULT_TITLE,
    val url: String = "",
    val favicon: Bitmap? = null,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isIncognito: Boolean = false,
    val webView: WeakReference<WebView>? = null
) {
    val webViewInstance: WebView?
        get() = webView?.get()

    companion object {
        const val DEFAULT_TITLE = "New Tab"
    }
}

/**
 * Serializable representation of a tab's persistent session metadata.
 */
data class PersistedTab(
    val id: String,
    val title: String,
    val url: String
)

/**
 * Serializable browser session containing non-incognito tabs and the active tab ID.
 */
data class TabSession(
    val tabs: List<PersistedTab>,
    val activeTabId: String?
)

/**
 * Storage abstraction for persisting and restoring tab sessions.
 */
interface TabSessionStorage {
    fun save(session: TabSession)
    fun load(): TabSession?
    fun clear()
}

/**
 * Default [TabSessionStorage] backed by Android [SharedPreferences] using JSON serialization.
 */
class SharedPreferencesTabSessionStorage(
    context: Context,
    prefsName: String = PREFS_NAME
) : TabSessionStorage {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    override fun save(session: TabSession) {
        val tabsArray = JSONArray()
        for (tab in session.tabs) {
            val item = JSONObject().apply {
                put(KEY_ID, tab.id)
                put(KEY_TITLE, tab.title)
                put(KEY_URL, tab.url)
            }
            tabsArray.put(item)
        }

        val root = JSONObject().apply {
            put(KEY_ACTIVE_TAB_ID, session.activeTabId ?: JSONObject.NULL)
            put(KEY_TABS, tabsArray)
        }

        prefs.edit().putString(KEY_SESSION_JSON, root.toString()).apply()
    }

    override fun load(): TabSession? {
        val raw = prefs.getString(KEY_SESSION_JSON, null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val activeId = if (root.isNull(KEY_ACTIVE_TAB_ID)) {
                null
            } else {
                root.optString(KEY_ACTIVE_TAB_ID).takeIf { it.isNotBlank() }
            }

            val tabsArray = root.optJSONArray(KEY_TABS) ?: JSONArray()
            val tabs = ArrayList<PersistedTab>(tabsArray.length())
            for (i in 0 until tabsArray.length()) {
                val obj = tabsArray.optJSONObject(i) ?: continue
                val id = obj.optString(KEY_ID).takeIf { it.isNotBlank() } ?: continue
                val title = obj.optString(KEY_TITLE).ifBlank { TabState.DEFAULT_TITLE }
                val url = obj.optString(KEY_URL)
                tabs += PersistedTab(id = id, title = title, url = url)
            }

            TabSession(tabs = tabs, activeTabId = activeId)
        }.getOrNull()
    }

    override fun clear() {
        prefs.edit().remove(KEY_SESSION_JSON).apply()
    }

    companion object {
        private const val PREFS_NAME = "bharat_browser_tab_session"
        private const val KEY_SESSION_JSON = "session_json"
        private const val KEY_ACTIVE_TAB_ID = "active_tab_id"
        private const val KEY_TABS = "tabs"
        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_URL = "url"
    }
}

/**
 * Manages the lifecycle, active selection, state updates, and session persistence of browser tabs.
 */
class TabManager(
    private val sessionStorage: TabSessionStorage? = null
) {

    constructor(context: Context) : this(SharedPreferencesTabSessionStorage(context))

    private val lock = Any()

    private val _tabs = MutableStateFlow<List<TabState>>(emptyList())
    val tabs: StateFlow<List<TabState>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow<String?>(null)
    val activeTabId: StateFlow<String?> = _activeTabId.asStateFlow()

    private val _activeTab = MutableStateFlow<TabState?>(null)
    val activeTab: StateFlow<TabState?> = _activeTab.asStateFlow()

    /**
     * Creates a new tab and optionally switches to it.
     * Any non-empty [url] is validated and sanitized before being stored in [TabState].
     */
    fun createTab(
        url: String = "",
        title: String = TabState.DEFAULT_TITLE,
        isIncognito: Boolean = false,
        selectTab: Boolean = true,
        webView: WebView? = null
    ): TabState {
        val safeUrl = if (url.isBlank()) {
            ""
        } else if (UrlValidator.isSafeUrl(url)) {
            UrlValidator.sanitizeUrl(url)
        } else {
            "about:blank"
        }

        val newTab = TabState(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { TabState.DEFAULT_TITLE },
            url = safeUrl,
            isIncognito = isIncognito,
            webView = webView?.let { WeakReference(it) }
        )

        val previousActiveWebView: WebView?
        synchronized(lock) {
            previousActiveWebView = if (selectTab) getActiveTabLocked()?.webViewInstance else null
            val updated = _tabs.value + newTab
            val nextActiveId = if (selectTab || _activeTabId.value == null) {
                newTab.id
            } else {
                _activeTabId.value
            }
            commitStateLocked(updated, nextActiveId)
        }

        if (selectTab) {
            previousActiveWebView?.takeIf { it !== webView }?.onPause()
            webView?.onResume()
        }

        return newTab
    }

    /**
     * Closes the tab with [tabId], safely destroys any attached [WebView], and updates the active tab
     * to an adjacent tab if the closed tab was selected.
     */
    fun closeTab(tabId: String): Boolean {
        val removedTab: TabState
        val nextActiveWebView: WebView?

        synchronized(lock) {
            val currentTabs = _tabs.value
            val index = currentTabs.indexOfFirst { it.id == tabId }
            if (index == -1) return false

            removedTab = currentTabs[index]
            val remaining = currentTabs.toMutableList().apply { removeAt(index) }

            val nextActiveId = if (_activeTabId.value == tabId) {
                when {
                    remaining.isEmpty() -> null
                    index < remaining.size -> remaining[index].id
                    else -> remaining.last().id
                }
            } else {
                _activeTabId.value
            }

            commitStateLocked(remaining, nextActiveId)
            nextActiveWebView = remaining.firstOrNull { it.id == nextActiveId }?.webViewInstance
        }

        removedTab.webViewInstance?.let { wv ->
            WebViewFactory.destroyWebView(wv, clearPrivateData = removedTab.isIncognito)
        }
        nextActiveWebView?.onResume()
        return true
    }

    /**
     * Closes all tabs (or only incognito tabs when [incognitoOnly] is `true`).
     */
    fun closeAllTabs(incognitoOnly: Boolean = false) {
        val tabsToDestroy: List<TabState>
        val nextActiveWebView: WebView?

        synchronized(lock) {
            val currentTabs = _tabs.value
            tabsToDestroy = if (incognitoOnly) {
                currentTabs.filter { it.isIncognito }
            } else {
                currentTabs
            }

            val remaining = if (incognitoOnly) {
                currentTabs.filterNot { it.isIncognito }
            } else {
                emptyList()
            }

            val currentActive = _activeTabId.value
            val nextActiveId = when {
                remaining.isEmpty() -> null
                remaining.any { it.id == currentActive } -> currentActive
                else -> remaining.last().id
            }

            commitStateLocked(remaining, nextActiveId)
            nextActiveWebView = remaining.firstOrNull { it.id == nextActiveId }?.webViewInstance
        }

        for (tab in tabsToDestroy) {
            tab.webViewInstance?.let { wv ->
                WebViewFactory.destroyWebView(wv, clearPrivateData = tab.isIncognito)
            }
        }
        nextActiveWebView?.onResume()
    }

    /**
     * Switches the active tab to [tabId], pausing the previous tab's [WebView] and resuming the target's.
     */
    fun switchTab(tabId: String): TabState? {
        val previousWebView: WebView?
        val targetTab: TabState

        synchronized(lock) {
            val currentTabs = _tabs.value
            targetTab = currentTabs.firstOrNull { it.id == tabId } ?: return null
            if (_activeTabId.value == tabId) {
                return targetTab
            }

            previousWebView = getActiveTabLocked()?.webViewInstance
            commitStateLocked(currentTabs, tabId)
        }

        previousWebView?.takeIf { it !== targetTab.webViewInstance }?.onPause()
        targetTab.webViewInstance?.onResume()
        return targetTab
    }

    /**
     * Returns the tab matching [tabId], or `null` if not found.
     */
    fun getTab(tabId: String): TabState? {
        synchronized(lock) {
            return _tabs.value.firstOrNull { it.id == tabId }
        }
    }

    /**
     * Returns the currently active [TabState], or `null` if no tabs exist.
     */
    fun getActiveTab(): TabState? {
        synchronized(lock) {
            return getActiveTabLocked()
        }
    }

    /**
     * Applies an atomic state transformation to the tab with [tabId].
     */
    fun updateTab(tabId: String, transform: (TabState) -> TabState): TabState? {
        synchronized(lock) {
            val currentTabs = _tabs.value
            val index = currentTabs.indexOfFirst { it.id == tabId }
            if (index == -1) return null

            val updatedTab = transform(currentTabs[index])
            val nextTabs = currentTabs.toMutableList().apply {
                set(index, updatedTab)
            }
            commitStateLocked(nextTabs, _activeTabId.value)
            return updatedTab
        }
    }

    /**
     * Associates a [WebView] instance via [WeakReference] with the tab matching [tabId].
     */
    fun attachWebView(tabId: String, webView: WebView): TabState? {
        return updateTab(tabId) { it.copy(webView = WeakReference(webView)) }
    }

    /**
     * Clears the [WebView] reference for [tabId] without destroying the tab entry itself.
     */
    fun detachWebView(tabId: String): TabState? {
        return updateTab(tabId) { it.copy(webView = null) }
    }

    /**
     * Persists all non-incognito tabs and the active regular tab ID via [sessionStorage].
     * Incognito tabs are strictly excluded from disk persistence.
     */
    fun saveSession() {
        val storage = sessionStorage ?: return
        val session: TabSession

        synchronized(lock) {
            val regularTabs = _tabs.value.filterNot { it.isIncognito }
            val persisted = regularTabs.map { tab ->
                val safeUrl = if (tab.url.isNotBlank() && UrlValidator.isSafeUrl(tab.url)) {
                    UrlValidator.sanitizeUrl(tab.url)
                } else {
                    ""
                }
                PersistedTab(
                    id = tab.id,
                    title = tab.title,
                    url = safeUrl
                )
            }

            val currentActiveId = _activeTabId.value
            val persistedActiveId = when {
                persisted.isEmpty() -> null
                persisted.any { it.id == currentActiveId } -> currentActiveId
                else -> persisted.last().id
            }

            session = TabSession(
                tabs = persisted,
                activeTabId = persistedActiveId
            )
        }

        if (session.tabs.isEmpty()) {
            storage.clear()
        } else {
            storage.save(session)
        }
    }

    /**
     * Restores previously saved non-incognito tabs from [sessionStorage].
     * Any unsafe or malformed persisted URLs are sanitized or reset to blank before restoration.
     */
    fun restoreSession(): List<TabState> {
        val storage = sessionStorage ?: return emptyList()
        val session = storage.load() ?: return emptyList()
        if (session.tabs.isEmpty()) return emptyList()

        val restoredTabs = session.tabs.map { persisted ->
            val safeUrl = when {
                persisted.url.isBlank() -> ""
                UrlValidator.isSafeUrl(persisted.url) -> UrlValidator.sanitizeUrl(persisted.url)
                else -> ""
            }
            TabState(
                id = persisted.id,
                title = persisted.title.ifBlank { TabState.DEFAULT_TITLE },
                url = safeUrl,
                isIncognito = false
            )
        }

        val tabsToDestroy: List<TabState>
        synchronized(lock) {
            tabsToDestroy = _tabs.value
            val targetActiveId = session.activeTabId
                ?.takeIf { id -> restoredTabs.any { it.id == id } }
                ?: restoredTabs.first().id
            commitStateLocked(restoredTabs, targetActiveId)
        }

        for (oldTab in tabsToDestroy) {
            oldTab.webViewInstance?.let { wv ->
                WebViewFactory.destroyWebView(wv, clearPrivateData = oldTab.isIncognito)
            }
        }

        return restoredTabs
    }

    /**
     * Clears any persisted session data from [sessionStorage].
     */
    fun clearSavedSession() {
        sessionStorage?.clear()
    }

    private fun getActiveTabLocked(): TabState? {
        val activeId = _activeTabId.value ?: return null
        return _tabs.value.firstOrNull { it.id == activeId }
    }

    private fun commitStateLocked(nextTabs: List<TabState>, nextActiveId: String?) {
        _tabs.value = nextTabs
        _activeTabId.value = nextActiveId
        _activeTab.value = if (nextActiveId == null) {
            null
        } else {
            nextTabs.firstOrNull { it.id == nextActiveId }
        }
    }
}
