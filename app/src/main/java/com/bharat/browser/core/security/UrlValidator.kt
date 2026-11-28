package com.bharat.browser.core.security

import java.net.IDN
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

/**
 * Security-focused URL validation, sanitization, search detection, and domain utilities
 * for Bharat Browser.
 */
object UrlValidator {

    private const val ABOUT_BLANK = "about:blank"

    private val ALLOWED_WEB_SCHEMES = setOf("http", "https")

    private val DANGEROUS_SCHEMES = setOf(
        "javascript",
        "vbscript",
        "data",
        "file",
        "content",
        "blob",
        "jar",
        "view-source",
        "ftp",
        "ftps",
        "chrome",
        "chrome-extension",
        "edge",
        "about",
        "intent",
        "android-app",
        "market",
        "tel",
        "mailto",
        "sms",
        "smsto",
        "mms",
        "geo"
    )

    private val CONTROL_AND_ZERO_WIDTH_REGEX = Regex("[\\u0000-\\u001F\\u007F\\u200B-\\u200D\\uFEFF]")
    private val SCHEME_PREFIX_REGEX = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):")
    private val HOST_PORT_REGEX = Regex("^[a-zA-Z0-9.-]+:\\d{1,5}([/?#].*)?$")
    private val DOMAIN_LABEL_REGEX = Regex("^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?$")
    private val TLD_REGEX = Regex("^([a-zA-Z]{2,63}|xn--[a-zA-Z0-9-]{2,59})$")
    private val IPV4_REGEX = Regex(
        "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$"
    )

    /**
     * Authoritative Indian government and recognized public governance domains.
     * Matched strictly by exact host or subdomain boundary (e.g. `*.gov.in`).
     */
    private val GOVERNMENT_DOMAINS = setOf(
        "gov.in",
        "nic.in",
        "mil.in",
        "mygov.in",
        "sansad.in",
        "gov"
    )

    /**
     * Checks whether [url] is a syntactically valid web URL (with `http`/`https` scheme or a valid
     * schemeless domain/IP address) and passes [isSafeUrl].
     */
    fun isValidUrl(url: String): Boolean {
        val cleaned = stripControlChars(url).trim()
        if (cleaned.isEmpty() || cleaned.any { it.isWhitespace() }) {
            return false
        }

        if (cleaned.equals(ABOUT_BLANK, ignoreCase = true)) {
            return true
        }

        val scheme = extractNormalizedScheme(cleaned)
        if (scheme != null && scheme !in ALLOWED_WEB_SCHEMES) {
            return false
        }

        if (!isSafeUrl(cleaned)) {
            return false
        }

        val candidate = if (scheme == null) "https://$cleaned" else cleaned
        return parseValidWebUri(candidate) != null
    }

    /**
     * Sanitizes [url] for safe WebView loading.
     *
     * - Strips control/zero-width characters and surrounding whitespace.
     * - Blocks dangerous schemes (such as `javascript:`, `data:`, `file:`) by returning `"about:blank"`.
     * - Normalizes `http`/`https` schemes to lowercase and defaults schemeless inputs to `https://`.
     */
    fun sanitizeUrl(url: String): String {
        val cleaned = stripControlChars(url).trim()
        if (cleaned.isEmpty()) {
            return ABOUT_BLANK
        }

        if (cleaned.equals(ABOUT_BLANK, ignoreCase = true)) {
            return ABOUT_BLANK
        }

        if (!isSafeUrl(cleaned)) {
            return ABOUT_BLANK
        }

        val scheme = extractNormalizedScheme(cleaned)
        return if (scheme != null) {
            val rest = cleaned.substring(scheme.length + 1)
            "$scheme:$rest"
        } else {
            "https://$cleaned"
        }
    }

    /**
     * Determines whether omnibox [input] should be treated as a search query rather than a direct URL.
     */
    fun isSearchQuery(input: String): Boolean {
        val trimmed = stripControlChars(input).trim()
        if (trimmed.isEmpty()) {
            return false
        }

        if (trimmed.startsWith("?")) {
            return true
        }

        if (trimmed.any { it.isWhitespace() }) {
            return true
        }

        if (trimmed.equals(ABOUT_BLANK, ignoreCase = true)) {
            return false
        }

        val scheme = extractNormalizedScheme(trimmed)
        if (scheme != null) {
            if (scheme in ALLOWED_WEB_SCHEMES) {
                return parseValidWebUri(trimmed) == null
            }
            if (scheme in DANGEROUS_SCHEMES) {
                // Treat unrecognized/non-navigable colon prefixes as search unless explicitly dangerous.
                return false
            }
            // Expressions like "site:gov.in" or "define:bharat" should be searched.
            return !trimmed.contains("://")
        }

        // Schemeless candidate: treat as URL only if it parses cleanly as a domain/IP/localhost.
        return parseValidWebUri("https://$trimmed") == null
    }

    /**
     * Builds a safe HTTPS search URL for [query] using the specified [engine] identifier
     * (e.g. `"google"`, `"duckduckgo"`, `"bing"`, `"brave"`, `"startpage"`, `"ecosia"`, `"yahoo"`),
     * or a validated `https://` template containing `%s` or `{searchTerms}`.
     */
    fun buildSearchUrl(query: String, engine: String): String {
        val encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
        val normalizedEngine = engine.trim().lowercase(Locale.ROOT)

        if (normalizedEngine.startsWith("https://")) {
            val template = engine.trim()
            if (isValidUrl(template.replace("%s", "test").replace("{searchTerms}", "test"))) {
                return when {
                    template.contains("%s") -> template.replace("%s", encodedQuery)
                    template.contains("{searchTerms}") -> template.replace("{searchTerms}", encodedQuery)
                    else -> {
                        val separator = if (template.contains("?")) "&" else "?"
                        "$template${separator}q=$encodedQuery"
                    }
                }
            }
        }

        return when (normalizedEngine) {
            "duckduckgo", "ddg" -> "https://duckduckgo.com/?q=$encodedQuery"
            "bing" -> "https://www.bing.com/search?q=$encodedQuery"
            "brave" -> "https://search.brave.com/search?q=$encodedQuery"
            "startpage" -> "https://www.startpage.com/sp/search?query=$encodedQuery"
            "ecosia" -> "https://www.ecosia.org/search?q=$encodedQuery"
            "yahoo" -> "https://search.yahoo.com/search?p=$encodedQuery"
            "qwant" -> "https://www.qwant.com/?q=$encodedQuery"
            "kagi" -> "https://kagi.com/search?q=$encodedQuery"
            "google", "" -> "https://www.google.com/search?q=$encodedQuery"
            else -> "https://www.google.com/search?q=$encodedQuery"
        }
    }

    /**
     * Extracts the normalized lowercase domain/host from [url], or `null` if [url] is invalid or unsafe.
     */
    fun extractDomain(url: String): String? {
        val cleaned = stripControlChars(url).trim()
        if (cleaned.isEmpty() || cleaned.equals(ABOUT_BLANK, ignoreCase = true)) {
            return null
        }

        if (!isSafeUrl(cleaned)) {
            return null
        }

        val scheme = extractNormalizedScheme(cleaned)
        val candidate = if (scheme == null) "https://$cleaned" else cleaned
        val uri = parseValidWebUri(candidate) ?: return null
        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return null
        return host.ifEmpty { null }
    }

    /**
     * Returns `true` only if [url] uses a safe web scheme (`http`, `https`, or exact `about:blank`)
     * and does not attempt scheme obfuscation (control chars, percent-encoded schemes, `javascript:`,
     * `data:text/html`, `file://`, `content://`, `vbscript:`, etc.).
     */
    fun isSafeUrl(url: String): Boolean {
        val rawTrimmed = url.trim()
        if (rawTrimmed.isEmpty()) {
            return false
        }

        // Strip ASCII control characters and zero-width characters commonly used to bypass filters
        // (e.g. "java\tscript:alert(1)" or "\u0000javascript:alert(1)").
        val collapsed = CONTROL_AND_ZERO_WIDTH_REGEX.replace(rawTrimmed, "").trim()
        if (collapsed.isEmpty()) {
            return false
        }

        if (collapsed.equals(ABOUT_BLANK, ignoreCase = true)) {
            return true
        }

        // Also check a whitespace-stripped & percent-decoded copy of the prefix before ':' to catch
        // obfuscations like "java script:" or "java%73cript:".
        val prefix = collapsed.substringBefore(':', missingDelimiterValue = "")
        if (collapsed.contains(':')) {
            val noSpacePrefix = prefix.filterNot { it.isWhitespace() }.lowercase(Locale.ROOT)
            val decodedPrefix = safeUrlDecode(noSpacePrefix).filterNot { it.isWhitespace() }.lowercase(Locale.ROOT)

            for (candidatePrefix in listOf(noSpacePrefix, decodedPrefix)) {
                if (candidatePrefix in DANGEROUS_SCHEMES) {
                    return false
                }
                if (candidatePrefix.startsWith("javascript") ||
                    candidatePrefix.startsWith("vbscript") ||
                    candidatePrefix.startsWith("data") ||
                    candidatePrefix.startsWith("file")
                ) {
                    return false
                }
            }
        }

        val scheme = extractNormalizedScheme(collapsed)
        if (scheme != null) {
            if (scheme !in ALLOWED_WEB_SCHEMES) {
                return false
            }
            // Reject scheme-relative/malformed slashes like "http:javascript:alert(1)"
            val afterScheme = collapsed.substring(scheme.length + 1)
            if (!afterScheme.startsWith("//")) {
                return false
            }
        }

        return true
    }

    /**
     * Checks whether [url] points to a verified Indian government or `.gov` domain.
     * Enforces strict domain-boundary matching and rejects URLs containing userinfo (`@`) spoofing.
     */
    fun isGovernmentUrl(url: String): Boolean {
        val cleaned = stripControlChars(url).trim()
        if (cleaned.isEmpty() || !isSafeUrl(cleaned)) {
            return false
        }

        val scheme = extractNormalizedScheme(cleaned)
        if (scheme != null && scheme !in ALLOWED_WEB_SCHEMES) {
            return false
        }

        val candidate = if (scheme == null) "https://$cleaned" else cleaned
        val uri = parseValidWebUri(candidate) ?: return false

        // Prevent phishing URLs like https://india.gov.in@evil.com
        if (!uri.rawUserInfo.isNullOrEmpty()) {
            return false
        }

        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        val asciiHost = try {
            IDN.toASCII(host).lowercase(Locale.ROOT)
        } catch (_: IllegalArgumentException) {
            return false
        }

        return GOVERNMENT_DOMAINS.any { govSuffix ->
            asciiHost == govSuffix || asciiHost.endsWith(".$govSuffix")
        }
    }

    private fun stripControlChars(input: String): String {
        return CONTROL_AND_ZERO_WIDTH_REGEX.replace(input, "")
    }

    private fun extractNormalizedScheme(input: String): String? {
        if (HOST_PORT_REGEX.matches(input)) {
            val hostPart = input.substringBefore(':')
            if (hostPart.equals("localhost", ignoreCase = true) || hostPart.contains('.')) {
                return null
            }
        }
        val match = SCHEME_PREFIX_REGEX.find(input) ?: return null
        return match.groupValues[1].lowercase(Locale.ROOT)
    }

    private fun safeUrlDecode(value: String): String {
        return try {
            URLDecoder.decode(value, StandardCharsets.UTF_8.name())
        } catch (_: IllegalArgumentException) {
            value
        }
    }

    private fun parseValidWebUri(candidate: String): URI? {
        val uri = try {
            URI(candidate)
        } catch (_: Exception) {
            return null
        }

        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
        if (scheme !in ALLOWED_WEB_SCHEMES) {
            return null
        }

        val host = uri.host ?: return null
        if (host.isBlank()) {
            return null
        }

        if (uri.port != -1 && uri.port !in 1..65535) {
            return null
        }

        if (!isValidHost(host)) {
            return null
        }

        return uri
    }

    private fun isValidHost(host: String): Boolean {
        val normalized = host.lowercase(Locale.ROOT).trimEnd('.')
        if (normalized.isEmpty() || normalized.length > 253) {
            return false
        }

        if (normalized == "localhost") {
            return true
        }

        // IPv6 literal wrapped in brackets
        if (normalized.startsWith("[") && normalized.endsWith("]")) {
            val inner = normalized.substring(1, normalized.length - 1)
            return inner.contains(':') && inner.all { it in '0'..'9' || it in 'a'..'f' || it == ':' || it == '.' }
        }

        if (IPV4_REGEX.matches(normalized)) {
            return true
        }

        val asciiHost = try {
            IDN.toASCII(normalized)
        } catch (_: IllegalArgumentException) {
            return false
        }

        val labels = asciiHost.split('.')
        if (labels.size < 2) {
            return false
        }

        if (labels.any { !DOMAIN_LABEL_REGEX.matches(it) }) {
            return false
        }

        val tld = labels.last()
        return TLD_REGEX.matches(tld)
    }
}
