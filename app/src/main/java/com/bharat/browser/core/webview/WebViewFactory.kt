package com.bharat.browser.core.webview

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Configuration options applied when creating or reconfiguring a [WebView] instance.
 */
data class WebViewConfig(
    val isIncognito: Boolean = false,
    val dataSaverEnabled: Boolean = false,
    val javaScriptEnabled: Boolean = true,
    val domStorageEnabled: Boolean = true,
    val databaseEnabled: Boolean = true,
    val geolocationEnabled: Boolean = false,
    val desktopMode: Boolean = false,
    val blockThirdPartyCookies: Boolean = true,
    val safeBrowsingEnabled: Boolean = true,
    val appVersion: String = DEFAULT_APP_VERSION
) {
    companion object {
        const val DEFAULT_APP_VERSION = "1.0.0"
    }
}

/**
 * Factory and configurator for hardened [WebView] instances in Bharat Browser.
 */
object WebViewFactory {

    private const val BHARAT_UA_TOKEN = "BharatBrowser"
    private const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/128.0.0.0 Safari/537.36"

    /**
     * Creates a new [WebView] configured with Bharat Browser's security-hardened defaults and
     * the provided [config].
     */
    fun create(
        context: Context,
        config: WebViewConfig = WebViewConfig()
    ): WebView {
        val webView = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }

        return configure(webView, config)
    }

    /**
     * Applies Bharat Browser's security, privacy, rendering, and caching settings to an existing [webView].
     */
    @SuppressLint("SetJavaScriptEnabled")
    @Suppress("DEPRECATION")
    fun configure(
        webView: WebView,
        config: WebViewConfig = WebViewConfig()
    ): WebView {
        val settings = webView.settings

        // Core execution & storage
        settings.javaScriptEnabled = config.javaScriptEnabled
        settings.domStorageEnabled = config.domStorageEnabled
        settings.databaseEnabled = config.databaseEnabled

        // Strict file/content access hardening to prevent local file exfiltration
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.allowFileAccessFromFileURLs = false
        settings.allowUniversalAccessFromFileURLs = false

        // Never allow insecure HTTP subresources on HTTPS pages
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

        // Safe Browsing (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.safeBrowsingEnabled = config.safeBrowsingEnabled
        }

        // Disable geolocation by default; require explicit user permission
        settings.setGeolocationEnabled(config.geolocationEnabled && !config.isIncognito)

        // Popup & media hardening
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(true)
        settings.mediaPlaybackRequiresUserGesture = true

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            settings.saveFormData = false
        }

        // Viewport & zoom controls (enable pinch-zoom without intrusive overlay buttons)
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true

        // Custom Bharat Browser User-Agent
        settings.userAgentString = buildUserAgent(
            context = webView.context,
            appVersion = config.appVersion,
            desktopMode = config.desktopMode
        )

        // Cache mode driven by incognito & data saver settings
        settings.cacheMode = resolveCacheMode(
            isIncognito = config.isIncognito,
            dataSaverEnabled = config.dataSaverEnabled
        )

        // Cookie policy
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(
            webView,
            !config.blockThirdPartyCookies && !config.isIncognito
        )

        return webView
    }

    /**
     * Builds the Bharat Browser User-Agent string based on the system WebView default or a desktop UA.
     */
    fun buildUserAgent(
        context: Context,
        appVersion: String = WebViewConfig.DEFAULT_APP_VERSION,
        desktopMode: Boolean = false
    ): String {
        val baseUa = if (desktopMode) {
            DESKTOP_USER_AGENT
        } else {
            runCatching { WebSettings.getDefaultUserAgent(context) }
                .getOrDefault(System.getProperty("http.agent").orEmpty())
                .replace("; wv)", ")")
        }.trim()

        val bharatToken = "$BHARAT_UA_TOKEN/$appVersion"
        return when {
            baseUa.isEmpty() -> bharatToken
            baseUa.contains(BHARAT_UA_TOKEN) -> baseUa
            else -> "$baseUa $bharatToken"
        }
    }

    /**
     * Updates the cache mode on an existing [webView] when the data saver preference changes.
     */
    fun updateDataSaver(
        webView: WebView,
        dataSaverEnabled: Boolean,
        isIncognito: Boolean = false
    ) {
        webView.settings.cacheMode = resolveCacheMode(
            isIncognito = isIncognito,
            dataSaverEnabled = dataSaverEnabled
        )
    }

    /**
     * Explicitly enables or disables geolocation on [webView] after permission checks.
     */
    fun setGeolocationEnabled(webView: WebView, enabled: Boolean) {
        webView.settings.setGeolocationEnabled(enabled)
    }

    /**
     * Toggles desktop vs mobile User-Agent and viewport behavior on [webView].
     */
    fun setDesktopMode(
        webView: WebView,
        desktopMode: Boolean,
        appVersion: String = WebViewConfig.DEFAULT_APP_VERSION
    ) {
        webView.settings.apply {
            userAgentString = buildUserAgent(webView.context, appVersion, desktopMode)
            useWideViewPort = true
            loadWithOverviewMode = true
        }
    }

    /**
     * Safely tears down and destroys a [webView] instance to prevent memory leaks.
     */
    fun destroyWebView(webView: WebView, clearPrivateData: Boolean = false) {
        webView.stopLoading()
        webView.onPause()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()

        if (clearPrivateData) {
            webView.clearHistory()
            webView.clearFormData()
            webView.clearCache(false)
        }

        webView.removeAllViews()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.destroy()
    }

    private fun resolveCacheMode(isIncognito: Boolean, dataSaverEnabled: Boolean): Int {
        return when {
            isIncognito -> WebSettings.LOAD_NO_CACHE
            dataSaverEnabled -> WebSettings.LOAD_CACHE_ELSE_NETWORK
            else -> WebSettings.LOAD_DEFAULT
        }
    }
}
