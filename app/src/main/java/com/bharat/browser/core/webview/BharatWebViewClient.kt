package com.bharat.browser.core.webview

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.bharat.browser.core.security.UrlValidator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.ByteArrayInputStream
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Contract for ad/tracker blocking integrated into [BharatWebViewClient.shouldInterceptRequest].
 */
interface AdBlockEngine {
    /**
     * Returns `true` if [requestUrl] loaded on [pageUrl] should be blocked.
     */
    fun shouldBlock(requestUrl: String, pageUrl: String?): Boolean

    /**
     * Creates an empty [WebResourceResponse] returned for blocked requests.
     */
    fun createBlockedResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
}

/**
 * Callbacks for UI updates, history persistence, ad blocking metrics, and custom dialogs.
 */
interface BharatWebViewCallbacks {
    fun onPageStarted(url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) {}
    fun onPageFinished(url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) {}
    fun onNavigationStateChanged(url: String?, canGoBack: Boolean, canGoForward: Boolean) {}
    fun onSaveHistory(url: String, title: String?) {}
    fun onAdBlocked(blockedUrl: String) {}
    fun onPageError(url: String?, errorCode: Int, description: String) {}
    fun onHttpError(url: String?, statusCode: Int, reasonPhrase: String?) {}

    /**
     * Return `true` if the host UI handles the SSL error dialog itself; return `false` to let
     * [BharatWebViewClient] display its default Material confirmation dialog.
     */
    fun onSslError(view: WebView?, handler: SslErrorHandler, error: SslError?): Boolean = false

    /**
     * Optional hook before launching an external app intent (`tel:`, `mailto:`, `intent:`).
     * Return `true` if handled externally; return `false` to use default safe launch logic.
     */
    fun onExternalNavigation(intent: Intent, uriString: String): Boolean = false
}

/**
 * Lambda-friendly implementation of [BharatWebViewCallbacks].
 */
class BharatWebViewCallbacksAdapter(
    private val onPageStartedCb: ((url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit)? = null,
    private val onPageFinishedCb: ((url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit)? = null,
    private val onNavigationStateChangedCb: ((url: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit)? = null,
    private val onSaveHistoryCb: ((url: String, title: String?) -> Unit)? = null,
    private val onAdBlockedCb: ((blockedUrl: String) -> Unit)? = null,
    private val onPageErrorCb: ((url: String?, errorCode: Int, description: String) -> Unit)? = null,
    private val onHttpErrorCb: ((url: String?, statusCode: Int, reasonPhrase: String?) -> Unit)? = null,
    private val onSslErrorCb: ((view: WebView?, handler: SslErrorHandler, error: SslError?) -> Boolean)? = null,
    private val onExternalNavigationCb: ((intent: Intent, uriString: String) -> Boolean)? = null
) : BharatWebViewCallbacks {

    override fun onPageStarted(url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        onPageStartedCb?.invoke(url, title, canGoBack, canGoForward)
    }

    override fun onPageFinished(url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        onPageFinishedCb?.invoke(url, title, canGoBack, canGoForward)
    }

    override fun onNavigationStateChanged(url: String?, canGoBack: Boolean, canGoForward: Boolean) {
        onNavigationStateChangedCb?.invoke(url, canGoBack, canGoForward)
    }

    override fun onSaveHistory(url: String, title: String?) {
        onSaveHistoryCb?.invoke(url, title)
    }

    override fun onAdBlocked(blockedUrl: String) {
        onAdBlockedCb?.invoke(blockedUrl)
    }

    override fun onPageError(url: String?, errorCode: Int, description: String) {
        onPageErrorCb?.invoke(url, errorCode, description)
    }

    override fun onHttpError(url: String?, statusCode: Int, reasonPhrase: String?) {
        onHttpErrorCb?.invoke(url, statusCode, reasonPhrase)
    }

    override fun onSslError(view: WebView?, handler: SslErrorHandler, error: SslError?): Boolean {
        return onSslErrorCb?.invoke(view, handler, error) ?: false
    }

    override fun onExternalNavigation(intent: Intent, uriString: String): Boolean {
        return onExternalNavigationCb?.invoke(intent, uriString) ?: false
    }
}

/**
 * Security-hardened [WebViewClient] for Bharat Browser.
 *
 * Handles safe scheme routing (`http`/`https`, `tel:`, `mailto:`, `intent:`), SSL warning dialogs,
 * main-frame error pages, history callbacks, and [AdBlockEngine] request interception.
 */
class BharatWebViewClient(
    private val callbacks: BharatWebViewCallbacks,
    private val adBlockEngine: AdBlockEngine? = null,
    private val isIncognito: Boolean = false,
    private val showBuiltInErrorPage: Boolean = true
) : WebViewClient() {

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var currentPageUrl: String? = null

    @Volatile
    private var hasMainFrameError: Boolean = false

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val uri = request?.url ?: return false
        val url = uri.toString()
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return true

        return when (scheme) {
            "http", "https" -> {
                if (!UrlValidator.isSafeUrl(url)) {
                    // Block malformed or obfuscated web URLs
                    true
                } else {
                    false
                }
            }

            "tel" -> {
                if (request.isForMainFrame || request.hasGesture()) {
                    val number = uri.schemeSpecificPart?.trim()
                    if (!number.isNullOrEmpty() && view != null) {
                        val dialIntent = Intent(Intent.ACTION_DIAL, uri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        launchExternalIntentSafely(view.context, dialIntent, url)
                    }
                }
                true
            }

            "mailto" -> {
                if (request.isForMainFrame || request.hasGesture()) {
                    if (!uri.schemeSpecificPart.isNullOrBlank() && view != null) {
                        val mailIntent = Intent(Intent.ACTION_SENDTO, uri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        launchExternalIntentSafely(view.context, mailIntent, url)
                    }
                }
                true
            }

            "intent" -> {
                if ((request.isForMainFrame || request.hasGesture()) && view != null) {
                    handleIntentScheme(view, url)
                }
                true
            }

            // Explicitly block javascript:, data:, file:, content:, vbscript:, and unknown schemes
            else -> true
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        if (url != null && !url.startsWith("data:")) {
            currentPageUrl = url
            hasMainFrameError = false
        }
        callbacks.onPageStarted(
            url = url,
            title = view?.title?.takeIf { it.isNotBlank() } ?: UrlValidator.extractDomain(url.orEmpty()),
            canGoBack = view?.canGoBack() ?: false,
            canGoForward = view?.canGoForward() ?: false
        )
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        if (url != null && !url.startsWith("data:")) {
            currentPageUrl = url
        }

        val title = view?.title?.takeIf { it.isNotBlank() }
        val canGoBack = view?.canGoBack() ?: false
        val canGoForward = view?.canGoForward() ?: false

        callbacks.onPageFinished(
            url = url,
            title = title,
            canGoBack = canGoBack,
            canGoForward = canGoForward
        )

        if (!isIncognito &&
            !hasMainFrameError &&
            url != null &&
            url != "about:blank" &&
            !url.startsWith("data:") &&
            UrlValidator.isSafeUrl(url)
        ) {
            callbacks.onSaveHistory(url, title)
        }
    }

    override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
        super.doUpdateVisitedHistory(view, url, isReload)
        if (url != null && !url.startsWith("data:")) {
            currentPageUrl = url
        }
        callbacks.onNavigationStateChanged(
            url = url,
            canGoBack = view?.canGoBack() ?: false,
            canGoForward = view?.canGoForward() ?: false
        )
    }

    override fun onReceivedSslError(
        view: WebView?,
        handler: SslErrorHandler?,
        error: SslError?
    ) {
        if (handler == null) return

        val handledByCallback = callbacks.onSslError(view, handler, error)
        if (handledByCallback) return

        val context = view?.context
        val activity = context?.findActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            // Fail closed when no live UI context can prompt the user
            handler.cancel()
            return
        }

        showSslWarningDialog(activity, handler, error)
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame != true) return

        val failingUrl = request.url?.toString()
        val errorCode = error?.errorCode ?: ERROR_UNKNOWN
        val description = error?.description?.toString()?.takeIf { it.isNotBlank() }
            ?: mapErrorCodeToMessage(errorCode)

        hasMainFrameError = true
        callbacks.onPageError(failingUrl, errorCode, description)

        if (showBuiltInErrorPage && view != null) {
            renderErrorPage(
                view = view,
                failingUrl = failingUrl,
                title = "Page could not be loaded",
                message = description
            )
        }
    }

    override fun onReceivedHttpError(
        view: WebView?,
        request: WebResourceRequest?,
        errorResponse: WebResourceResponse?
    ) {
        super.onReceivedHttpError(view, request, errorResponse)
        if (request?.isForMainFrame != true || errorResponse == null) return

        val statusCode = errorResponse.statusCode
        if (statusCode < 400) return

        val failingUrl = request.url?.toString()
        val reasonPhrase = errorResponse.reasonPhrase

        callbacks.onHttpError(failingUrl, statusCode, reasonPhrase)
    }

    override fun shouldInterceptRequest(
        view: WebView?,
        request: WebResourceRequest?
    ): WebResourceResponse? {
        val engine = adBlockEngine ?: return super.shouldInterceptRequest(view, request)
        val req = request ?: return super.shouldInterceptRequest(view, request)

        // Never access WebView methods (like view.url) here because this runs on a background thread.
        val requestUrl = req.url?.toString() ?: return super.shouldInterceptRequest(view, request)
        if (req.isForMainFrame) {
            return super.shouldInterceptRequest(view, request)
        }

        if (engine.shouldBlock(requestUrl, currentPageUrl)) {
            mainHandler.post { callbacks.onAdBlocked(requestUrl) }
            return engine.createBlockedResponse()
        }

        return super.shouldInterceptRequest(view, request)
    }

    private fun handleIntentScheme(view: WebView, intentUrl: String) {
        val context = view.context
        val parsedIntent = try {
            Intent.parseUri(intentUrl, Intent.URI_INTENT_SCHEME)
        } catch (_: Exception) {
            return
        }

        // Prevent Intent Redirection attacks against internal/unexported components or URI grants
        parsedIntent.component = null
        parsedIntent.selector = null
        parsedIntent.addCategory(Intent.CATEGORY_BROWSABLE)
        parsedIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        parsedIntent.flags = parsedIntent.flags and (
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
            ).inv()

        val resolved = context.packageManager.resolveActivity(
            parsedIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )

        if (resolved != null && resolved.activityInfo?.packageName != context.packageName) {
            launchExternalIntentSafely(context, parsedIntent, intentUrl)
            return
        }

        val fallbackUrl = parsedIntent.getStringExtra("browser_fallback_url")
        if (!fallbackUrl.isNullOrBlank() && UrlValidator.isSafeUrl(fallbackUrl)) {
            view.loadUrl(UrlValidator.sanitizeUrl(fallbackUrl))
        }
    }

    private fun launchExternalIntentSafely(context: Context, intent: Intent, uriString: String) {
        if (callbacks.onExternalNavigation(intent, uriString)) {
            return
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No handler installed; ignore safely without crashing.
        } catch (_: SecurityException) {
            // Target rejected invocation; ignore safely.
        }
    }

    private fun showSslWarningDialog(
        activity: Activity,
        handler: SslErrorHandler,
        error: SslError?
    ) {
        val settled = AtomicBoolean(false)
        val settleCancel = {
            if (settled.compareAndSet(false, true)) {
                handler.cancel()
            }
        }
        val settleProceed = {
            if (settled.compareAndSet(false, true)) {
                handler.proceed()
            }
        }

        val failingHost = error?.url?.let { UrlValidator.extractDomain(it) ?: it } ?: "this site"
        val errorDetail = describeSslError(error)

        MaterialAlertDialogBuilder(activity)
            .setTitle("Connection is not private")
            .setMessage(
                "Bharat Browser could not verify the security certificate for $failingHost.\n\n" +
                    "Reason: $errorDetail\n\n" +
                    "Attackers might be trying to steal your information. Going back is strongly recommended."
            )
            .setCancelable(true)
            .setPositiveButton("Go Back") { _, _ -> settleCancel() }
            .setNegativeButton("Proceed Anyway (Unsafe)") { _, _ -> settleProceed() }
            .setOnCancelListener { settleCancel() }
            .setOnDismissListener { settleCancel() }
            .show()
    }

    private fun describeSslError(error: SslError?): String {
        if (error == null) return "Unknown certificate error."
        return when (error.primaryError) {
            SslError.SSL_EXPIRED -> "The security certificate has expired."
            SslError.SSL_IDMISMATCH -> "The certificate hostname does not match the website address."
            SslError.SSL_NOTYETVALID -> "The security certificate is not yet valid."
            SslError.SSL_UNTRUSTED -> "The certificate authority is not trusted."
            SslError.SSL_DATE_INVALID -> "The certificate date is invalid."
            SslError.SSL_INVALID -> "A generic SSL certificate error occurred."
            else -> "Certificate validation failed (code ${error.primaryError})."
        }
    }

    private fun mapErrorCodeToMessage(errorCode: Int): String {
        return when (errorCode) {
            ERROR_HOST_LOOKUP -> "Could not find the server address. Check your internet connection."
            ERROR_CONNECT -> "Failed to connect to the server."
            ERROR_TIMEOUT -> "The connection timed out while waiting for a response."
            ERROR_IO -> "A network read/write error occurred."
            ERROR_TOO_MANY_REQUESTS -> "Too many requests were sent to the server."
            ERROR_UNSUPPORTED_SCHEME -> "This link type is not supported."
            ERROR_FAILED_SSL_HANDSHAKE -> "Could not establish a secure encrypted connection."
            else -> "An unexpected network error occurred."
        }
    }

    private fun renderErrorPage(
        view: WebView,
        failingUrl: String?,
        title: String,
        message: String
    ) {
        val safeTitle = escapeHtml(title)
        val safeMessage = escapeHtml(message)
        val safeDisplayUrl = escapeHtml(failingUrl.orEmpty())
        val retryLinkHtml = if (!failingUrl.isNullOrBlank() && UrlValidator.isSafeUrl(failingUrl)) {
            val sanitizedRetry = escapeHtml(UrlValidator.sanitizeUrl(failingUrl))
            """<a class="btn" href="$sanitizedRetry">Try Again</a>"""
        } else {
            ""
        }

        val html = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>$safeTitle</title>
              <style>
                :root { color-scheme: light dark; }
                body {
                  font-family: system-ui, -apple-system, sans-serif;
                  margin: 0;
                  padding: 32px 24px;
                  display: flex;
                  min-height: 85vh;
                  align-items: center;
                  justify-content: center;
                  background: #f8f9fa;
                  color: #1f2937;
                }
                @media (prefers-color-scheme: dark) {
                  body { background: #111827; color: #f3f4f6; }
                  .card { background: #1f2937; border-color: #374151; }
                  .url { color: #9ca3af; }
                }
                .card {
                  max-width: 440px;
                  width: 100%;
                  background: #ffffff;
                  border: 1px solid #e5e7eb;
                  border-radius: 16px;
                  padding: 24px;
                  box-sizing: border-box;
                }
                h1 { font-size: 20px; margin: 0 0 10px 0; }
                p { font-size: 14px; line-height: 1.5; margin: 0 0 12px 0; }
                .url { font-size: 12px; word-break: break-all; color: #6b7280; margin-bottom: 20px; }
                .btn {
                  display: inline-block;
                  background: #ea580c;
                  color: #ffffff;
                  text-decoration: none;
                  padding: 10px 18px;
                  border-radius: 10px;
                  font-weight: 600;
                  font-size: 14px;
                }
              </style>
            </head>
            <body>
              <div class="card">
                <h1>$safeTitle</h1>
                <p>$safeMessage</p>
                <div class="url">$safeDisplayUrl</div>
                $retryLinkHtml
              </div>
            </body>
            </html>
        """.trimIndent()

        view.loadDataWithBaseURL(null, html, "text/html", "utf-8", failingUrl)
    }

    private fun escapeHtml(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&#39;")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private tailrec fun Context.findActivity(): Activity? {
        return when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.findActivity()
            else -> null
        }
    }
}
