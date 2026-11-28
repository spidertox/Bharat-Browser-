package com.bharat.browser.core.common

/**
 * Application-wide constants for Bharat Browser.
 */
object Constants {
    const val APP_NAME = "Bharat Browser"
    const val VERSION = "1.0.0"

    const val DATABASE_NAME = "bharat_browser.db"
    const val PREFERENCES_NAME = "bharat_browser_preferences"

    const val DEFAULT_SEARCH_ENGINE = "https://www.google.com/search?q="
    const val HOMEPAGE_URL = "about:blank"

    const val DEFAULT_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

    const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

    const val DEFAULT_LANGUAGE = "en"
    const val DEFAULT_FONT_SIZE = 100
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"
    const val THEME_SYSTEM = "system"

    val SEARCH_ENGINES: Map<String, String> = mapOf(
        "Google" to DEFAULT_SEARCH_ENGINE,
        "DuckDuckGo" to "https://duckduckgo.com/?q=",
        "Bing" to "https://www.bing.com/search?q=",
        "Startpage" to "https://www.startpage.com/sp/search?query="
    )

    val SUPPORTED_LANGUAGES: List<LanguageOption> = listOf(
        LanguageOption(code = "en", name = "English", nativeName = "English"),
        LanguageOption(code = "hi", name = "Hindi", nativeName = "हिन्दी"),
        LanguageOption(code = "bn", name = "Bengali", nativeName = "বাংলা"),
        LanguageOption(code = "te", name = "Telugu", nativeName = "తెలుగు"),
        LanguageOption(code = "mr", name = "Marathi", nativeName = "मराठी"),
        LanguageOption(code = "ta", name = "Tamil", nativeName = "தமிழ்"),
        LanguageOption(code = "gu", name = "Gujarati", nativeName = "ગુજરાતી"),
        LanguageOption(code = "kn", name = "Kannada", nativeName = "ಕನ್ನಡ"),
        LanguageOption(code = "ml", name = "Malayalam", nativeName = "മലയാളം"),
        LanguageOption(code = "pa", name = "Punjabi", nativeName = "ਪੰਜਾਬੀ"),
        LanguageOption(code = "or", name = "Odia", nativeName = "ଓଡ଼ିଆ"),
        LanguageOption(code = "as", name = "Assamese", nativeName = "অসমীয়া"),
        LanguageOption(code = "ur", name = "Urdu", nativeName = "اردو")
    )
}

data class LanguageOption(
    val code: String,
    val name: String,
    val nativeName: String
)
