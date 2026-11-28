package com.bharat.browser.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.datastore.PreferencesManager
import com.bharat.browser.data.local.SearchEngines
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel exposing browser settings backed by [PreferencesManager].
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val themeMode: StateFlow<String> = preferencesManager.themeMode
        .map { mode ->
            when (mode.lowercase()) {
                Constants.THEME_LIGHT -> THEME_LIGHT
                Constants.THEME_DARK -> THEME_DARK
                else -> THEME_SYSTEM
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = THEME_SYSTEM
        )

    val searchEngine: StateFlow<String> = preferencesManager.searchEngine
        .map { raw -> SearchEngines.findByName(raw).name }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SearchEngines.defaultEngine.name
        )

    val isAdBlockEnabled: StateFlow<Boolean> = preferencesManager.isAdBlockEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = true
        )

    val isDataSaverEnabled: StateFlow<Boolean> = preferencesManager.isDataSaverEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = false
        )

    /**
     * Exposed as discrete slider step index (0 = Small/85%, 1 = Medium/100%, 2 = Large/115%, 3 = XL/130%).
     */
    val fontSize: StateFlow<Int> = preferencesManager.fontSize
        .map { zoom -> zoomToIndex(zoom) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = FONT_MEDIUM
        )

    val selectedLanguage: StateFlow<String> = preferencesManager.selectedLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = Constants.DEFAULT_LANGUAGE
        )

    val homepage: StateFlow<String> = preferencesManager.homepage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = Constants.HOMEPAGE_URL
        )

    val blockThirdPartyCookies: StateFlow<Boolean> = preferencesManager.blockThirdPartyCookies
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = true
        )

    val blockImages: StateFlow<Boolean> = preferencesManager.blockImages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = false
        )

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            preferencesManager.setThemeMode(mode)
        }
    }

    fun setSearchEngine(engineName: String) {
        val resolved = SearchEngines.findByName(engineName)
        viewModelScope.launch {
            preferencesManager.setSearchEngine(resolved.searchUrl)
        }
    }

    fun setAdBlockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setAdBlockEnabled(enabled)
        }
    }

    fun toggleAdBlock() {
        setAdBlockEnabled(!isAdBlockEnabled.value)
    }

    fun setDataSaverEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setDataSaverEnabled(enabled)
        }
    }

    fun toggleDataSaver() {
        setDataSaverEnabled(!isDataSaverEnabled.value)
    }

    fun setFontSize(sizeIndex: Int) {
        val clamped = sizeIndex.coerceIn(FONT_SMALL, FONT_XL)
        viewModelScope.launch {
            preferencesManager.setFontSize(indexToZoom(clamped))
        }
    }

    fun setHomepage(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        val normalized = when {
            trimmed.equals(Constants.HOMEPAGE_URL, ignoreCase = true) -> Constants.HOMEPAGE_URL
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
        viewModelScope.launch {
            preferencesManager.setHomepage(normalized)
        }
    }

    fun setBlockThirdPartyCookies(block: Boolean) {
        viewModelScope.launch {
            preferencesManager.setBlockThirdPartyCookies(block)
        }
    }

    fun setBlockImages(block: Boolean) {
        viewModelScope.launch {
            preferencesManager.setBlockImages(block)
        }
    }

    private fun zoomToIndex(zoom: Int): Int = when {
        zoom <= 90 -> FONT_SMALL
        zoom <= 105 -> FONT_MEDIUM
        zoom <= 120 -> FONT_LARGE
        else -> FONT_XL
    }

    private fun indexToZoom(index: Int): Int = when (index) {
        FONT_SMALL -> 85
        FONT_LARGE -> 115
        FONT_XL -> 130
        else -> Constants.DEFAULT_FONT_SIZE
    }

    companion object {
        const val THEME_LIGHT = "Light"
        const val THEME_DARK = "Dark"
        const val THEME_SYSTEM = "System"

        const val FONT_SMALL = 0
        const val FONT_MEDIUM = 1
        const val FONT_LARGE = 2
        const val FONT_XL = 3
    }
}
