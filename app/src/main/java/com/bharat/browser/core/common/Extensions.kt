package com.bharat.browser.core.common

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Checks whether this string represents a valid web URL or supported browser internal URL.
 */
fun String.isValidUrl(): Boolean {
    val trimmed = trim()
    if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) {
        return false
    }
    if (trimmed.equals(Constants.HOMEPAGE_URL, ignoreCase = true)) {
        return true
    }
    if (trimmed.startsWith("file://", ignoreCase = true)) {
        return true
    }
    return Patterns.WEB_URL.matcher(trimmed).matches()
}

/**
 * Converts user input into either a normalized URL or a search query URL.
 */
fun String.toSearchUrl(searchEngine: String = Constants.DEFAULT_SEARCH_ENGINE): String {
    val trimmed = trim()
    if (trimmed.isEmpty()) {
        return Constants.HOMEPAGE_URL
    }
    if (trimmed.equals(Constants.HOMEPAGE_URL, ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("file://", ignoreCase = true) ||
        trimmed.startsWith("about:", ignoreCase = true)
    ) {
        return trimmed
    }
    if (trimmed.isValidUrl()) {
        return "https://$trimmed"
    }
    val encodedQuery = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
    return "$searchEngine$encodedQuery"
}

/**
 * Extracts the host domain (without leading "www.") from a URL string.
 */
fun String.extractDomain(): String {
    val trimmed = trim()
    if (trimmed.isEmpty()) return ""
    val normalized = if (
        trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }
    val host = Uri.parse(normalized).host.orEmpty()
    return host.removePrefix("www.").lowercase()
}

/**
 * Displays a Toast message using this [Context].
 */
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

/**
 * Opens the system share sheet for sharing a URL.
 */
fun Context.shareUrl(url: String, title: String? = null) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, url)
        if (!title.isNullOrBlank()) {
            putExtra(Intent.EXTRA_SUBJECT, title)
        }
    }
    val chooserIntent = Intent.createChooser(sendIntent, title ?: "Share URL").apply {
        if (this@shareUrl !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    startActivity(chooserIntent)
}
