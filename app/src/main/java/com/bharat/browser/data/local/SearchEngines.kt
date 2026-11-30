package com.bharat.browser.data.local

import com.bharat.browser.R
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Represents a supported web search engine.
 */
data class SearchEngine(
    val name: String,
    val searchUrl: String,
    val iconEmoji: String,
    val logoResId: Int? = null,
)

/**
 * Registry of default search engines and helper to construct query URLs.
 */
object SearchEngines {

    val engines: List<SearchEngine> = listOf(
        SearchEngine(
            name = "Google",
            searchUrl = "https://www.google.com/search?q=%s",
            iconEmoji = "🔍",
            logoResId = R.drawable.google_search,
        ),
        SearchEngine(
            name = "DuckDuckGo",
            searchUrl = "https://duckduckgo.com/?q=%s",
            iconEmoji = "🦆",
            logoResId = R.drawable.duckduckgo_search,
        ),
        SearchEngine(
            name = "Bing",
            searchUrl = "https://www.bing.com/search?q=%s",
            iconEmoji = "🅱️",
            logoResId = R.drawable.bing_search,
        ),
        SearchEngine(
            name = "Yahoo",
            searchUrl = "https://search.yahoo.com/search?p=%s",
            iconEmoji = "🟣",
            logoResId = R.drawable.yahoo_search,
        ),
        SearchEngine(
            name = "Ecosia",
            searchUrl = "https://www.ecosia.org/search?q=%s",
            iconEmoji = "🌱",
            logoResId = R.drawable.ecosia_search,
        )
    )

    val defaultEngine: SearchEngine = engines.first()

    fun findByName(nameOrUrl: String): SearchEngine {
        val trimmed = nameOrUrl.trim()
        return engines.firstOrNull { engine ->
            engine.name.equals(trimmed, ignoreCase = true) ||
                engine.searchUrl.equals(trimmed, ignoreCase = true) ||
                engine.searchUrl.removeSuffix("%s").equals(trimmed, ignoreCase = true)
        } ?: defaultEngine
    }

    fun getSearchUrl(engine: SearchEngine, query: String): String {
        val encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
        return if (engine.searchUrl.contains("%s")) {
            engine.searchUrl.replace("%s", encodedQuery)
        } else {
            "${engine.searchUrl}$encodedQuery"
        }
    }

    fun getSearchUrl(engineNameOrUrl: String, query: String): String {
        return getSearchUrl(findByName(engineNameOrUrl), query)
    }
}
