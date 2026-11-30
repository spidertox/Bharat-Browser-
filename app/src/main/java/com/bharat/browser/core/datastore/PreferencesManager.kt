package com.bharat.browser.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bharat.browser.core.common.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = Constants.PREFERENCES_NAME
)

/**
 * Manages user and browser settings persisted via Jetpack Preferences DataStore.
 */
class PreferencesManager(context: Context) {

    private val appContext: Context = context.applicationContext
    private val dataStore: DataStore<Preferences> = appContext.dataStore

    private object Keys {
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val IS_AD_BLOCK_ENABLED = booleanPreferencesKey("is_ad_block_enabled")
        val IS_DATA_SAVER_ENABLED = booleanPreferencesKey("is_data_saver_enabled")
        val IS_INCOGNITO_MODE = booleanPreferencesKey("is_incognito_mode")
        val HOMEPAGE_URL = stringPreferencesKey("homepage_url")
        val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
        val FONT_SIZE = intPreferencesKey("font_size")
        val BLOCK_THIRD_PARTY_COOKIES = booleanPreferencesKey("block_third_party_cookies")
        val BLOCK_IMAGES = booleanPreferencesKey("block_images")
        val UPDATE_LAST_CHECK_TIME = longPreferencesKey("update_last_check_time")
        val UPDATE_LATEST_VERSION = stringPreferencesKey("update_latest_version")
        val UPDATE_DOWNLOAD_URL = stringPreferencesKey("update_download_url")
        val UPDATE_RELEASE_NOTES = stringPreferencesKey("update_release_notes")
        val UPDATE_SKIPPED_VERSION = stringPreferencesKey("update_skipped_version")
    }

    private val preferencesFlow: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    private fun <T> observe(key: Preferences.Key<T>, defaultValue: T): Flow<T> =
        preferencesFlow.map { preferences -> preferences[key] ?: defaultValue }

    private suspend fun <T> update(key: Preferences.Key<T>, value: T) {
        dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    val selectedLanguage: Flow<String> = observe(Keys.SELECTED_LANGUAGE, Constants.DEFAULT_LANGUAGE)
    val themeMode: Flow<String> = observe(Keys.THEME_MODE, Constants.THEME_SYSTEM)
    val searchEngine: Flow<String> = observe(Keys.SEARCH_ENGINE, Constants.DEFAULT_SEARCH_ENGINE)
    val isAdBlockEnabled: Flow<Boolean> = observe(Keys.IS_AD_BLOCK_ENABLED, true)
    val isDataSaverEnabled: Flow<Boolean> = observe(Keys.IS_DATA_SAVER_ENABLED, false)
    val isIncognitoMode: Flow<Boolean> = observe(Keys.IS_INCOGNITO_MODE, false)
    val homepageUrl: Flow<String> = observe(Keys.HOMEPAGE_URL, Constants.HOMEPAGE_URL)
    val homepage: Flow<String> = homepageUrl
    val isFirstLaunch: Flow<Boolean> = observe(Keys.IS_FIRST_LAUNCH, true)
    val fontSize: Flow<Int> = observe(Keys.FONT_SIZE, Constants.DEFAULT_FONT_SIZE)
    val blockThirdPartyCookies: Flow<Boolean> = observe(Keys.BLOCK_THIRD_PARTY_COOKIES, true)
    val blockImages: Flow<Boolean> = observe(Keys.BLOCK_IMAGES, false)
    val updateLastCheckTime: Flow<Long> = observe(Keys.UPDATE_LAST_CHECK_TIME, 0L)
    val updateLatestVersion: Flow<String> = observe(Keys.UPDATE_LATEST_VERSION, "")
    val updateDownloadUrl: Flow<String> = observe(Keys.UPDATE_DOWNLOAD_URL, "")
    val updateReleaseNotes: Flow<String> = observe(Keys.UPDATE_RELEASE_NOTES, "")
    val updateSkippedVersion: Flow<String> = observe(Keys.UPDATE_SKIPPED_VERSION, "")

    suspend fun setSelectedLanguage(languageCode: String) {
        update(Keys.SELECTED_LANGUAGE, languageCode)
        // Mirror synchronously for Activity.attachBaseContext startup locale resolution
        appContext.getSharedPreferences(LOCALE_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LOCALE_CACHE, languageCode)
            .apply()
    }

    suspend fun setThemeMode(mode: String) {
        val normalized = when (mode.lowercase()) {
            Constants.THEME_LIGHT, Constants.THEME_DARK, Constants.THEME_SYSTEM -> mode.lowercase()
            else -> Constants.THEME_SYSTEM
        }
        update(Keys.THEME_MODE, normalized)
    }

    suspend fun setSearchEngine(urlOrName: String) =
        update(Keys.SEARCH_ENGINE, urlOrName)

    suspend fun setAdBlockEnabled(enabled: Boolean) =
        update(Keys.IS_AD_BLOCK_ENABLED, enabled)

    suspend fun setDataSaverEnabled(enabled: Boolean) =
        update(Keys.IS_DATA_SAVER_ENABLED, enabled)

    suspend fun setIncognitoMode(enabled: Boolean) =
        update(Keys.IS_INCOGNITO_MODE, enabled)

    suspend fun setHomepageUrl(url: String) =
        update(Keys.HOMEPAGE_URL, url)

    suspend fun setHomepage(url: String) =
        setHomepageUrl(url)

    suspend fun setFirstLaunch(isFirst: Boolean) =
        update(Keys.IS_FIRST_LAUNCH, isFirst)

    suspend fun setFontSize(size: Int) =
        update(Keys.FONT_SIZE, size)

    suspend fun setBlockThirdPartyCookies(block: Boolean) =
        update(Keys.BLOCK_THIRD_PARTY_COOKIES, block)

    suspend fun setBlockImages(block: Boolean) =
        update(Keys.BLOCK_IMAGES, block)

    suspend fun setUpdateLastCheckTime(time: Long) =
        update(Keys.UPDATE_LAST_CHECK_TIME, time)

    suspend fun setUpdateLatestVersion(version: String) =
        update(Keys.UPDATE_LATEST_VERSION, version)

    suspend fun setUpdateDownloadUrl(url: String) =
        update(Keys.UPDATE_DOWNLOAD_URL, url)

    suspend fun setUpdateReleaseNotes(notes: String) =
        update(Keys.UPDATE_RELEASE_NOTES, notes)

    suspend fun setUpdateSkippedVersion(version: String) =
        update(Keys.UPDATE_SKIPPED_VERSION, version)

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }

    companion object {
        const val LOCALE_PREFS = "bharat_locale_cache"
        const val KEY_LOCALE_CACHE = "cached_language"
    }
}
