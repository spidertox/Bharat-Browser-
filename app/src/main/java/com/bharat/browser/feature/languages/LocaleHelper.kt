package com.bharat.browser.feature.languages

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.bharat.browser.core.datastore.PreferencesManager
import java.util.Locale

/**
 * Helper object for applying and reading app locale configurations.
 * Supported locales: en, hi, bn, mr, ta, te.
 * Regional languages bho (Bhojpuri) and mai (Maithili) fall back to hi (Hindi)
 * and are explicitly disclosed in LanguageScreen.
 */
object LocaleHelper {

    private val supportedLocales = setOf("en", "hi", "bn", "mr", "ta", "te")
    private val hindiFallbackLocales = setOf("bho", "mai")

    /**
     * Resolves a requested language code to a supported Android resource locale.
     */
    fun resolveLocaleCode(langCode: String): String {
        val normalized = langCode.trim().lowercase()
        return when {
            normalized in hindiFallbackLocales -> "hi"
            normalized in supportedLocales -> normalized
            else -> "en"
        }
    }

    /**
     * Reads the cached language preference synchronously for Activity startup.
     */
    fun getPersistedLanguageCode(context: Context): String {
        val prefs = context.getSharedPreferences(
            PreferencesManager.LOCALE_PREFS,
            Context.MODE_PRIVATE
        )
        return prefs.getString(PreferencesManager.KEY_LOCALE_CACHE, "en") ?: "en"
    }

    /**
     * Applies [langCode] to a new [Context] via [Configuration.setLocale] and
     * [Context.createConfigurationContext], and caches the selection for restarts.
     */
    fun setLocale(context: Context, langCode: String): Context {
        context.applicationContext
            .getSharedPreferences(PreferencesManager.LOCALE_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(PreferencesManager.KEY_LOCALE_CACHE, langCode)
            .apply()

        val resolvedCode = resolveLocaleCode(langCode)
        val locale = Locale.forLanguageTag(resolvedCode)
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    /**
     * Returns the currently active language code from [context].
     */
    fun getCurrentLocale(context: Context): String {
        val configuration = context.resources.configuration
        val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            configuration.locale
        }
        return locale?.language?.takeIf { it.isNotBlank() } ?: "en"
    }
}
