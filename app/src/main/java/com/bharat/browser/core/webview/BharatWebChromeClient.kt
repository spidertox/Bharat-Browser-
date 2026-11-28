package com.bharat.browser.core.webview

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Message
import android.text.InputType
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.FrameLayout
import com.bharat.browser.core.security.UrlValidator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.lang.ref.WeakReference
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Callbacks for UI updates, tab window lifecycle, file uploads, and permission delegation
 * from [BharatWebChromeClient].
 */
interface BharatWebChromeCallbacks {
    fun onProgressChanged(progress: Int) {}
    fun onReceivedTitle(title: String) {}
    fun onReceivedIcon(icon: Bitmap?) {}

    /**
     * Handle `<input type="file">` requests. Return `true` if the host owns [filePathCallback]
     * and will invoke `onReceiveValue(...)`; return `false` to cancel immediately.
     */
    fun onShowFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>,
        fileChooserParams: WebChromeClient.FileChooserParams?
    ): Boolean = false

    /**
     * Handle WebRTC/media [PermissionRequest]. Return `true` if handled externally; return `false`
     * to let [BharatWebChromeClient] display a Material permission confirmation dialog.
     */
    fun onPermissionRequest(request: PermissionRequest): Boolean = false

    /**
     * Handle geolocation permission prompts. Return `true` if handled externally; return `false`
     * to let [BharatWebChromeClient] display a Material confirmation dialog.
     */
    fun onGeolocationPermissionRequested(
        origin: String,
        callback: GeolocationPermissions.Callback
    ): Boolean = false

    /**
     * Requests Android runtime [permissions] from the host Activity and delivers grant results to [onResult].
     * Return `true` if the host will launch the permission prompt and invoke [onResult].
     */
    fun onRequestRuntimePermissions(
        permissions: Array<String>,
        onResult: (Map<String, Boolean>) -> Unit
    ): Boolean = false

    /**
     * Called when a user-initiated popup / `target="_blank"` window should be opened in a new tab.
     */
    fun onCreateWindow(isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean = false

    /**
     * Called when a script requests closing a popup window created via [onCreateWindow].
     */
    fun onCloseWindow(window: WebView) {}
}

/**
 * Lambda-friendly implementation of [BharatWebChromeCallbacks].
 */
class BharatWebChromeCallbacksAdapter(
    private val onProgressChangedCb: ((Int) -> Unit)? = null,
    private val onReceivedTitleCb: ((String) -> Unit)? = null,
    private val onReceivedIconCb: ((Bitmap?) -> Unit)? = null,
    private val onShowFileChooserCb: ((ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams?) -> Boolean)? = null,
    private val onPermissionRequestCb: ((PermissionRequest) -> Boolean)? = null,
    private val onGeolocationPermissionRequestedCb: ((String, GeolocationPermissions.Callback) -> Boolean)? = null,
    private val onRequestRuntimePermissionsCb: ((Array<String>, (Map<String, Boolean>) -> Unit) -> Boolean)? = null,
    private val onCreateWindowCb: ((Boolean, Boolean, Message) -> Boolean)? = null,
    private val onCloseWindowCb: ((WebView) -> Unit)? = null
) : BharatWebChromeCallbacks {

    override fun onProgressChanged(progress: Int) {
        onProgressChangedCb?.invoke(progress)
    }

    override fun onReceivedTitle(title: String) {
        onReceivedTitleCb?.invoke(title)
    }

    override fun onReceivedIcon(icon: Bitmap?) {
        onReceivedIconCb?.invoke(icon)
    }

    override fun onShowFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>,
        fileChooserParams: WebChromeClient.FileChooserParams?
    ): Boolean {
        return onShowFileChooserCb?.invoke(filePathCallback, fileChooserParams) ?: false
    }

    override fun onPermissionRequest(request: PermissionRequest): Boolean {
        return onPermissionRequestCb?.invoke(request) ?: false
    }

    override fun onGeolocationPermissionRequested(
        origin: String,
        callback: GeolocationPermissions.Callback
    ): Boolean {
        return onGeolocationPermissionRequestedCb?.invoke(origin, callback) ?: false
    }

    override fun onRequestRuntimePermissions(
        permissions: Array<String>,
        onResult: (Map<String, Boolean>) -> Unit
    ): Boolean {
        return onRequestRuntimePermissionsCb?.invoke(permissions, onResult) ?: false
    }

    override fun onCreateWindow(
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message
    ): Boolean {
        return onCreateWindowCb?.invoke(isDialog, isUserGesture, resultMsg) ?: false
    }

    override fun onCloseWindow(window: WebView) {
        onCloseWindowCb?.invoke(window)
    }
}

/**
 * Security-conscious [WebChromeClient] for Bharat Browser.
 *
 * Reports loading progress, titles, favicons; handles file uploads, camera/mic and geolocation
 * permissions, user-initiated popup windows, and Material JavaScript dialogs.
 */
class BharatWebChromeClient(
    private val callbacks: BharatWebChromeCallbacks,
    private val isIncognito: Boolean = false,
    context: Context? = null
) : WebChromeClient() {

    private val contextRef: WeakReference<Context>? = context?.let { WeakReference(it) }
    private var activeFileCallback: ValueCallback<Array<Uri>>? = null

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        callbacks.onProgressChanged(newProgress.coerceIn(0, 100))
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        super.onReceivedTitle(view, title)
        val sanitizedTitle = title?.trim().orEmpty()
        if (sanitizedTitle.isNotEmpty() && sanitizedTitle != "about:blank") {
            callbacks.onReceivedTitle(sanitizedTitle)
        }
    }

    override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
        super.onReceivedIcon(view, icon)
        callbacks.onReceivedIcon(icon)
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        if (filePathCallback == null) return false

        // Resolve any stale callback to prevent WebView's file input from becoming permanently stuck.
        if (activeFileCallback != null && activeFileCallback !== filePathCallback) {
            activeFileCallback?.onReceiveValue(null)
        }
        activeFileCallback = filePathCallback

        val wrappedCallback = ValueCallback<Array<Uri>> { result ->
            if (activeFileCallback === filePathCallback) {
                activeFileCallback = null
            }
            filePathCallback.onReceiveValue(result)
        }

        val handled = runCatching {
            callbacks.onShowFileChooser(wrappedCallback, fileChooserParams)
        }.getOrDefault(false)

        if (!handled) {
            activeFileCallback = null
            filePathCallback.onReceiveValue(null)
        }
        return handled
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        if (request == null) return

        if (callbacks.onPermissionRequest(request)) {
            return
        }

        val context = contextRef?.get()
        if (context != null) {
            showSitePermissionDialog(context, request)
        } else {
            // Fail closed when no live UI context is attached to prompt the user.
            request.deny()
        }
    }

    /**
     * Helper for Activity/Fragment hosts that want [BharatWebChromeClient] to render the standard
     * Material permission dialog and verify Android runtime permissions for [request].
     */
    fun showSitePermissionDialog(
        context: Context,
        request: PermissionRequest
    ) {
        val activity = context.findLiveActivity()
        if (activity == null) {
            request.deny()
            return
        }

        val originUri = request.origin
        val originScheme = originUri?.scheme?.lowercase(Locale.ROOT)
        val originHost = originUri?.host?.lowercase(Locale.ROOT)
        val isSecureOrigin = originScheme == "https" ||
            (originScheme == "http" && (originHost == "localhost" || originHost == "127.0.0.1"))

        val allowedResources = request.resources.filter { resource ->
            resource == PermissionRequest.RESOURCE_VIDEO_CAPTURE ||
                resource == PermissionRequest.RESOURCE_AUDIO_CAPTURE ||
                resource == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
        }.toTypedArray()

        if (!isSecureOrigin || allowedResources.isEmpty()) {
            request.deny()
            return
        }

        val settled = AtomicBoolean(false)
        val denyOnce = {
            if (settled.compareAndSet(false, true)) {
                request.deny()
            }
        }

        val labels = allowedResources.mapNotNull { res ->
            when (res) {
                PermissionRequest.RESOURCE_VIDEO_CAPTURE -> "Camera"
                PermissionRequest.RESOURCE_AUDIO_CAPTURE -> "Microphone"
                PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID -> "Protected media playback"
                else -> null
            }
        }
        val displayHost = originHost ?: originUri?.toString() ?: "This site"

        MaterialAlertDialogBuilder(activity)
            .setTitle("Site Permission Request")
            .setMessage("$displayHost wants to access: ${labels.joinToString(", ")}")
            .setCancelable(true)
            .setPositiveButton("Allow") { _, _ ->
                if (!settled.compareAndSet(false, true)) return@setPositiveButton
                val requiredRuntime = mutableListOf<String>()
                if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in allowedResources &&
                    !hasPermission(activity, Manifest.permission.CAMERA)
                ) {
                    requiredRuntime += Manifest.permission.CAMERA
                }
                if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in allowedResources &&
                    !hasPermission(activity, Manifest.permission.RECORD_AUDIO)
                ) {
                    requiredRuntime += Manifest.permission.RECORD_AUDIO
                }

                if (requiredRuntime.isEmpty()) {
                    request.grant(allowedResources)
                } else {
                    val requested = callbacks.onRequestRuntimePermissions(requiredRuntime.toTypedArray()) { results ->
                        val grantedResources = allowedResources.filter { res ->
                            when (res) {
                                PermissionRequest.RESOURCE_VIDEO_CAPTURE ->
                                    results[Manifest.permission.CAMERA] == true ||
                                        hasPermission(activity, Manifest.permission.CAMERA)
                                PermissionRequest.RESOURCE_AUDIO_CAPTURE ->
                                    results[Manifest.permission.RECORD_AUDIO] == true ||
                                        hasPermission(activity, Manifest.permission.RECORD_AUDIO)
                                else -> true
                            }
                        }.toTypedArray()

                        if (grantedResources.isNotEmpty()) {
                            request.grant(grantedResources)
                        } else {
                            request.deny()
                        }
                    }
                    if (!requested) {
                        request.deny()
                    }
                }
            }
            .setNegativeButton("Deny") { _, _ -> denyOnce() }
            .setOnCancelListener { denyOnce() }
            .setOnDismissListener { denyOnce() }
            .show()
    }

    override fun onGeolocationPermissionsShowPrompt(
        origin: String?,
        callback: GeolocationPermissions.Callback?
    ) {
        if (origin.isNullOrBlank() || callback == null) return

        if (callbacks.onGeolocationPermissionRequested(origin, callback)) {
            return
        }

        val context = contextRef?.get()
        if (context != null) {
            showGeolocationDialog(context, origin, callback)
        } else {
            // Deny by default if no UI host is wired to display the location prompt.
            callback.invoke(origin, false, false)
        }
    }

    /**
     * Helper for Activity/Fragment hosts to display a Material geolocation prompt and verify
     * Android location runtime permissions before invoking [callback].
     */
    fun showGeolocationDialog(
        context: Context,
        origin: String,
        callback: GeolocationPermissions.Callback
    ) {
        val activity = context.findLiveActivity()
        if (activity == null) {
            callback.invoke(origin, false, false)
            return
        }

        val settled = AtomicBoolean(false)
        val denyOnce = {
            if (settled.compareAndSet(false, true)) {
                callback.invoke(origin, false, false)
            }
        }

        val displayOrigin = UrlValidator.extractDomain(origin) ?: origin
        val retainPermission = !isIncognito

        MaterialAlertDialogBuilder(activity)
            .setTitle("Location Access")
            .setMessage("$displayOrigin wants to know your device location.")
            .setCancelable(true)
            .setPositiveButton("Allow") { _, _ ->
                if (!settled.compareAndSet(false, true)) return@setPositiveButton
                val hasFine = hasPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                val hasCoarse = hasPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION)

                if (hasFine || hasCoarse) {
                    callback.invoke(origin, true, retainPermission)
                } else {
                    val requested = callbacks.onRequestRuntimePermissions(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    ) { results ->
                        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                        callback.invoke(origin, granted, granted && retainPermission)
                    }
                    if (!requested) {
                        callback.invoke(origin, false, false)
                    }
                }
            }
            .setNegativeButton("Block") { _, _ -> denyOnce() }
            .setOnCancelListener { denyOnce() }
            .setOnDismissListener { denyOnce() }
            .show()
    }

    override fun onCreateWindow(
        view: WebView?,
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message?
    ): Boolean {
        // Block unsolicited popup spam when not triggered by a user gesture
        if (!isUserGesture || resultMsg == null) {
            return false
        }
        return callbacks.onCreateWindow(isDialog, isUserGesture, resultMsg)
    }

    override fun onCloseWindow(window: WebView?) {
        super.onCloseWindow(window)
        if (window != null) {
            callbacks.onCloseWindow(window)
        }
    }

    override fun onJsAlert(
        view: WebView?,
        url: String?,
        message: String?,
        result: JsResult?
    ): Boolean {
        if (result == null) return false

        val activity = view?.context?.findLiveActivity()
        if (activity == null) {
            result.cancel()
            return true
        }

        val settled = AtomicBoolean(false)
        val confirmOnce = {
            if (settled.compareAndSet(false, true)) {
                result.confirm()
            }
        }
        val cancelOnce = {
            if (settled.compareAndSet(false, true)) {
                result.cancel()
            }
        }

        val hostLabel = formatDialogOrigin(url)

        MaterialAlertDialogBuilder(activity)
            .setTitle("$hostLabel says")
            .setMessage(message.orEmpty())
            .setCancelable(true)
            .setPositiveButton("OK") { _, _ -> confirmOnce() }
            .setOnCancelListener { cancelOnce() }
            .setOnDismissListener { cancelOnce() }
            .show()

        return true
    }

    override fun onJsConfirm(
        view: WebView?,
        url: String?,
        message: String?,
        result: JsResult?
    ): Boolean {
        if (result == null) return false

        val activity = view?.context?.findLiveActivity()
        if (activity == null) {
            result.cancel()
            return true
        }

        val settled = AtomicBoolean(false)
        val confirmOnce = {
            if (settled.compareAndSet(false, true)) {
                result.confirm()
            }
        }
        val cancelOnce = {
            if (settled.compareAndSet(false, true)) {
                result.cancel()
            }
        }

        val hostLabel = formatDialogOrigin(url)

        MaterialAlertDialogBuilder(activity)
            .setTitle("$hostLabel says")
            .setMessage(message.orEmpty())
            .setCancelable(true)
            .setPositiveButton("OK") { _, _ -> confirmOnce() }
            .setNegativeButton("Cancel") { _, _ -> cancelOnce() }
            .setOnCancelListener { cancelOnce() }
            .setOnDismissListener { cancelOnce() }
            .show()

        return true
    }

    override fun onJsPrompt(
        view: WebView?,
        url: String?,
        message: String?,
        defaultValue: String?,
        result: JsPromptResult?
    ): Boolean {
        if (result == null) return false

        val activity = view?.context?.findLiveActivity()
        if (activity == null) {
            result.cancel()
            return true
        }

        val settled = AtomicBoolean(false)
        val cancelOnce = {
            if (settled.compareAndSet(false, true)) {
                result.cancel()
            }
        }

        val density = activity.resources.displayMetrics.density
        val horizontalPadding = (24 * density).toInt()
        val verticalPadding = (8 * density).toInt()

        val editText = TextInputEditText(activity).apply {
            setText(defaultValue.orEmpty())
            setSelection(text?.length ?: 0)
            inputType = InputType.TYPE_CLASS_TEXT
        }

        val inputLayout = TextInputLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            addView(editText)
        }

        val container = FrameLayout(activity).apply {
            setPadding(horizontalPadding, verticalPadding, horizontalPadding, 0)
            addView(inputLayout)
        }

        val hostLabel = formatDialogOrigin(url)

        MaterialAlertDialogBuilder(activity)
            .setTitle("$hostLabel says")
            .setMessage(message.orEmpty())
            .setView(container)
            .setCancelable(true)
            .setPositiveButton("OK") { _, _ ->
                if (settled.compareAndSet(false, true)) {
                    result.confirm(editText.text?.toString().orEmpty())
                }
            }
            .setNegativeButton("Cancel") { _, _ -> cancelOnce() }
            .setOnCancelListener { cancelOnce() }
            .setOnDismissListener { cancelOnce() }
            .show()

        return true
    }

    private fun formatDialogOrigin(url: String?): String {
        if (url.isNullOrBlank()) return "This page"
        return UrlValidator.extractDomain(url) ?: "This page"
    }

    private fun hasPermission(context: Context, permission: String): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private tailrec fun Context.findLiveActivity(): Activity? {
        return when (this) {
            is Activity -> if (!isFinishing && !isDestroyed) this else null
            is ContextWrapper -> baseContext.findLiveActivity()
            else -> null
        }
    }
}
