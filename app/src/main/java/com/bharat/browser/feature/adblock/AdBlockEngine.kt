package com.bharat.browser.feature.adblock

import com.bharat.browser.core.webview.AdBlockEngine as WebViewAdBlockEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lightweight, thread-safe in-memory ad & tracker blocking engine for Bharat Browser.
 */
@Singleton
class AdBlockEngine @Inject constructor() : WebViewAdBlockEngine {

    private val lock = Any()

    @Volatile
    var isEnabled: Boolean = true

    private val _blockedCountFlow = MutableStateFlow(0)
    val blockedCountFlow: StateFlow<Int> = _blockedCountFlow.asStateFlow()

    var blockedCount: Int
        get() = synchronized(lock) { _blockedCountFlow.value }
        set(value) = synchronized(lock) { _blockedCountFlow.value = value }

    private val dynamicExceptions = mutableSetOf<String>()

    /**
     * Exact host+path rules for domains that host both user-facing pages and tracking endpoints.
     */
    private val blockedUrlPaths: Set<String> = setOf(
        "facebook.com/tr",
        "connect.facebook.net/en_us/fbevents.js",
        "twitter.com/i/adsct",
        "t.co/i/adsct",
        "linkedin.com/px",
        "reddit.com/pixel"
    )

    /**
     * Comprehensive built-in blocklist of 120+ ad networks, trackers, and analytics domains.
     */
    val blockedDomains: Set<String> = setOf(
        // Google Ads & Analytics
        "googlesyndication.com",
        "pagead2.googlesyndication.com",
        "pagead.googlesyndication.com",
        "tpc.googlesyndication.com",
        "afs.googlesyndication.com",
        "doubleclick.net",
        "ad.doubleclick.net",
        "googleads.g.doubleclick.net",
        "securepubads.g.doubleclick.net",
        "stats.g.doubleclick.net",
        "cm.g.doubleclick.net",
        "m.doubleclick.net",
        "adclick.g.doubleclick.net",
        "adx.g.doubleclick.net",
        "mediavisor.doubleclick.net",
        "pubads.g.doubleclick.net",
        "analytics.google.com",
        "google-analytics.com",
        "ssl.google-analytics.com",
        "www.google-analytics.com",
        "googletagmanager.com",
        "www.googletagmanager.com",
        "googleadservices.com",
        "www.googleadservices.com",
        "adservice.google.com",
        "adservice.google.co.in",
        "fundingchoicesmessages.google.com",
        "app-measurement.com",
        "firebase-settings.crashlytics.com",
        "crashlytics.com",
        "dartsearch.net",
        "clickserve.dartsearch.net",

        // Meta / Facebook / Instagram Trackers
        "an.facebook.com",
        "pixel.facebook.com",
        "graph.instagram.com",

        // Yahoo / Verizon / Bing / Microsoft Ads
        "ads.yahoo.com",
        "adserver.yahoo.com",
        "analytics.yahoo.com",
        "gemini.yahoo.com",
        "bat.bing.com",
        "clarity.ms",
        "ads.msn.com",
        "adnxs.com",
        "ib.adnxs.com",

        // Amazon & Retail Media
        "amazon-adsystem.com",
        "aax.amazon-adsystem.com",
        "c.amazon-adsystem.com",
        "fls-na.amazon-adsystem.com",
        "assoc-amazon.com",

        // Social Network Trackers
        "ads.twitter.com",
        "analytics.twitter.com",
        "ads-api.twitter.com",
        "ads.linkedin.com",
        "px.ads.linkedin.com",
        "snap.licdn.com",
        "ads.pinterest.com",
        "ct.pinterest.com",
        "trk.pinterest.com",
        "tr.snapchat.com",
        "sc-static.net",
        "analytics.tiktok.com",
        "ads.tiktok.com",
        "business-api.tiktok.com",
        "alb.reddit.com",
        "events.redditmedia.com",

        // Programmatic Ad Exchanges & SSPs/DSPs
        "criteo.com",
        "static.criteo.net",
        "bidder.criteo.com",
        "outbrain.com",
        "widgets.outbrain.com",
        "taboola.com",
        "cdn.taboola.com",
        "trc.taboola.com",
        "pubmatic.com",
        "ads.pubmatic.com",
        "hb.pubmatic.com",
        "rubiconproject.com",
        "fastlane.rubiconproject.com",
        "eus.rubiconproject.com",
        "openx.net",
        "us-u.openx.net",
        "casalemedia.com",
        "indexexchange.com",
        "js-sec.indexww.com",
        "advertising.com",
        "media.net",
        "contextual.media.net",
        "revcontent.com",
        "trends.revcontent.com",
        "mgid.com",
        "jsc.mgid.com",
        "propellerads.com",
        "popads.net",
        "popcash.net",
        "adcolony.com",
        "applovin.com",
        "d.applovin.com",
        "unityads.unity3d.com",
        "vungle.com",
        "chartboost.com",
        "inmobi.com",
        "w.inmobi.com",
        "ironsrc.com",
        "smaato.net",
        "mopub.com",
        "tapjoy.com",
        "bidswitch.net",
        "triplelift.com",
        "tlx.3lift.com",
        "sovrn.com",
        "lijit.com",
        "sharethrough.com",
        "teads.tv",
        "a.teads.tv",
        "spotxchange.com",
        "smartadserver.com",
        "adform.net",
        "track.adform.net",
        "sizmek.com",
        "serving-sys.com",
        "flashtalking.com",
        "mediamath.com",
        "thetradedesk.com",
        "adsrvr.org",
        "adroll.com",
        "d.adroll.com",
        "yieldmo.com",
        "kargo.com",
        "nativo.com",
        "connatix.com",
        "lkqd.net",
        "springserve.com",
        "innovid.com",
        "celtra.com",
        "tremorhub.com",
        "liveintent.com",
        "33across.com",
        "undertone.com",
        "sonobi.com",
        "gumgum.com",
        "rhythmone.com",
        "districtm.io",
        "adblade.com",
        "buysellads.com",
        "carbonads.com",
        "carbonads.net",
        "adsbynimbus.com",
        "zedo.com",
        "e-planning.net",

        // Analytics, Attribution, Fingerprinting & Telemetry
        "scorecardresearch.com",
        "sb.scorecardresearch.com",
        "quantserve.com",
        "pixel.quantserve.com",
        "moatads.com",
        "doubleverify.com",
        "adsafeprotected.com",
        "integralads.com",
        "comscore.com",
        "flurry.com",
        "mixpanel.com",
        "api.mixpanel.com",
        "amplitude.com",
        "api.amplitude.com",
        "segment.io",
        "segment.com",
        "api.segment.io",
        "hotjar.com",
        "static.hotjar.com",
        "fullstory.com",
        "crazyegg.com",
        "mouseflow.com",
        "luckyorange.com",
        "inspectlet.com",
        "heapanalytics.com",
        "kissmetrics.com",
        "optimizely.com",
        "branch.io",
        "api.branch.io",
        "adjust.com",
        "app.adjust.com",
        "appsflyer.com",
        "t.appsflyer.com",
        "kochava.com",
        "singular.net",
        "bluekai.com",
        "krxd.net",
        "demdex.net",
        "omtrdc.net",
        "2o7.net",
        "adobedtm.com",
        "assets.adobedtm.com",
        "everesttech.net",
        "mathtag.com",
        "rlcdn.com",
        "exelator.com",
        "tapad.com",
        "lotame.com",
        "crwdcntrl.net",
        "eyeota.net",
        "addthis.com",
        "sharethis.com",
        "skimlinks.com",
        "viglink.com",
        "chartbeat.com",
        "static.chartbeat.com",
        "parsely.com",
        "newrelic.com",
        "js-agent.newrelic.com",
        "nr-data.net",
        "statcounter.com",
        "histats.com",
        "clicky.com",
        "getclicky.com",
        "mc.yandex.ru",
        "an.yandex.ru",
        "adfox.ru",
        "adtago.s3.amazonaws.com",
        "advice-ads.s3.amazonaws.com",
        "bounceexchange.com"
    )

    /**
     * Updates the in-memory exception list used by the 2-argument [shouldBlock] overload.
     */
    fun updateExceptions(exceptions: List<String>) {
        synchronized(lock) {
            dynamicExceptions.clear()
            exceptions.mapNotNull { normalizeDomain(it).takeIf(String::isNotEmpty) }
                .forEach { dynamicExceptions.add(it) }
        }
    }

    /**
     * Resets the in-memory blocked request counter.
     */
    fun resetBlockedCount() {
        synchronized(lock) {
            _blockedCountFlow.value = 0
        }
    }

    /**
     * Checks whether [requestUrl] loaded on [pageUrl] should be blocked.
     */
    override fun shouldBlock(requestUrl: String, pageUrl: String?): Boolean {
        if (!isEnabled) return false
        val currentExceptions = synchronized(lock) { dynamicExceptions.toList() }
        return shouldBlock(requestUrl, pageUrl.orEmpty(), currentExceptions)
    }

    /**
     * Checks whether [requestUrl] loaded on [pageUrl] should be blocked, honoring [exceptions].
     */
    fun shouldBlock(requestUrl: String, pageUrl: String, exceptions: List<String>): Boolean {
        if (!isEnabled) return false
        val requestDomain = extractDomain(requestUrl)
        if (requestDomain.isEmpty()) return false

        val pageDomain = extractDomain(pageUrl)

        synchronized(lock) {
            if (isException(requestDomain, exceptions) ||
                (pageDomain.isNotEmpty() && isException(pageDomain, exceptions))
            ) {
                return false
            }

            val isBlocked = matchesPathRule(requestUrl) || matchesBlockedDomain(requestDomain)
            if (isBlocked) {
                _blockedCountFlow.value += 1
            }
            return isBlocked
        }
    }

    /**
     * Returns true if [domain] matches or is a subdomain of any domain in [exceptions].
     */
    fun isException(domain: String, exceptions: List<String>): Boolean {
        val normalizedDomain = normalizeDomain(domain)
        if (normalizedDomain.isEmpty()) return false

        return exceptions.any { rawException ->
            val exception = normalizeDomain(rawException)
            exception.isNotEmpty() &&
                (normalizedDomain == exception || normalizedDomain.endsWith(".$exception"))
        }
    }

    private fun matchesBlockedDomain(domain: String): Boolean {
        var candidate = domain
        while (candidate.isNotEmpty()) {
            if (candidate in blockedDomains) {
                return true
            }
            val dotIndex = candidate.indexOf('.')
            if (dotIndex == -1) break
            candidate = candidate.substring(dotIndex + 1)
        }
        return false
    }

    private fun matchesPathRule(requestUrl: String): Boolean {
        val host = extractDomain(requestUrl)
        if (host.isEmpty()) return false

        val path = extractPath(requestUrl)
        if (path.isEmpty()) return false

        val hostAndPath = "$host$path".lowercase()
        return blockedUrlPaths.any { rule ->
            hostAndPath == rule ||
                hostAndPath.startsWith("$rule/") ||
                hostAndPath.startsWith("$rule?")
        }
    }

    private fun extractDomain(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty() || trimmed.startsWith("data:", ignoreCase = true) ||
            trimmed.startsWith("blob:", ignoreCase = true) ||
            trimmed.startsWith("javascript:", ignoreCase = true) ||
            trimmed.startsWith("about:", ignoreCase = true)
        ) {
            return ""
        }

        val normalizedInput = when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.contains("://") -> trimmed
            else -> "https://$trimmed"
        }

        val host = try {
            URI(normalizedInput).host
        } catch (_: Exception) {
            null
        } ?: fallbackExtractHost(normalizedInput)

        return normalizeDomain(host)
    }

    private fun extractPath(url: String): String {
        val normalizedInput = when {
            url.startsWith("//") -> "https:$url"
            url.contains("://") -> url
            else -> "https://$url"
        }
        return try {
            URI(normalizedInput).path.orEmpty()
        } catch (_: Exception) {
            val withoutScheme = normalizedInput.substringAfter("://", "")
            val slashIdx = withoutScheme.indexOf('/')
            if (slashIdx == -1) "" else withoutScheme.substring(slashIdx).substringBefore('?').substringBefore('#')
        }
    }

    private fun fallbackExtractHost(url: String): String {
        val withoutScheme = url.substringAfter("://", url)
        val authority = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val hostWithoutUser = authority.substringAfterLast('@')
        return hostWithoutUser.substringBefore(':')
    }

    private fun normalizeDomain(raw: String): String {
        val cleaned = raw.trim()
            .lowercase()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore(':')
            .removePrefix("www.")
            .trimEnd('.')
        return cleaned
    }
}
