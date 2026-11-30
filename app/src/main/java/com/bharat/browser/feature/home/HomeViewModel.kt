package com.bharat.browser.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.R
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.database.dao.HistoryDao
import com.bharat.browser.core.database.entity.HistoryEntity
import com.bharat.browser.core.datastore.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Represents a quick-access website shortcut displayed on the home screen.
 */
data class QuickShortcut(
    val title: String,
    val url: String,
    val badgeText: String,
    val accentColorHex: Long,
    val logoResId: Int? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val historyDao: HistoryDao
) : ViewModel() {

    val recentHistory: StateFlow<List<HistoryEntity>> = historyDao.getRecent(RECENT_HISTORY_LIMIT)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val selectedLanguage: StateFlow<String> = preferencesManager.selectedLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = Constants.DEFAULT_LANGUAGE
        )

    val greeting: StateFlow<String> = selectedLanguage
        .map { lang -> getGreeting(lang) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = getGreeting(Constants.DEFAULT_LANGUAGE)
        )

    val quickShortcuts: List<QuickShortcut> = listOf(
        QuickShortcut(
            title = "Google",
            url = "https://www.google.com",
            badgeText = "G",
            accentColorHex = 0xFF4285F4,
            logoResId = R.drawable.shortcut_google,
        ),
        QuickShortcut(
            title = "YouTube",
            url = "https://www.youtube.com",
            badgeText = "YT",
            accentColorHex = 0xFFFF0000,
            logoResId = R.drawable.shortcut_youtube,
        ),
        QuickShortcut(
            title = "Facebook",
            url = "https://www.facebook.com",
            badgeText = "f",
            accentColorHex = 0xFF1877F2,
            logoResId = R.drawable.shortcut_facebook,
        ),
        QuickShortcut(
            title = "Wikipedia",
            url = "https://www.wikipedia.org",
            badgeText = "W",
            accentColorHex = 0xFF3366CC,
            logoResId = R.drawable.shortcut_wikipedia,
        ),
        QuickShortcut(
            title = "Amazon",
            url = "https://www.amazon.in",
            badgeText = "A",
            accentColorHex = 0xFFFF9900,
            logoResId = R.drawable.shortcut_amazon,
        ),
        QuickShortcut(
            title = "Twitter",
            url = "https://x.com",
            badgeText = "X",
            accentColorHex = 0xFF1DA1F2,
            logoResId = R.drawable.shortcut_x,
        )
    )

    /**
     * Returns a localized greeting corresponding to the given ISO language code [lang].
     */
    fun getGreeting(lang: String): String {
        return when (lang.trim().lowercase().substringBefore("-")) {
            "hi" -> "Namaste"
            "mr" -> "Namaskar"
            "bn" -> "Nomoshkar"
            "te" -> "Namaskaram"
            "ta" -> "Vanakkam"
            "gu" -> "Kem Cho"
            "kn" -> "Namaskara"
            "ml" -> "Namaskaram"
            "pa" -> "Sat Sri Akal"
            "or" -> "Namaskar"
            "as" -> "Nomoskar"
            "ur" -> "Adaab"
            "en" -> "Welcome"
            else -> "Namaste"
        }
    }

    fun deleteHistoryItem(item: HistoryEntity) {
        viewModelScope.launch {
            historyDao.delete(item)
        }
    }

    companion object {
        private const val RECENT_HISTORY_LIMIT = 10
    }
}
