package com.bharat.browser.feature.languages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharat.browser.core.datastore.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Represents a selectable display language option in Bharat Browser.
 */
data class LanguageOption(
    val code: String,
    val name: String,
    val nativeName: String
)

/**
 * ViewModel for managing Bharat Browser's display language selection.
 */
@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val languages: List<LanguageOption> = listOf(
        LanguageOption(code = "en", name = "English", nativeName = "English"),
        LanguageOption(code = "hi", name = "Hindi", nativeName = "हिन्दी"),
        LanguageOption(code = "bho", name = "Bhojpuri", nativeName = "भोजपुरी"),
        LanguageOption(code = "mai", name = "Maithili", nativeName = "मैथिली"),
        LanguageOption(code = "bn", name = "Bengali", nativeName = "বাংলা"),
        LanguageOption(code = "mr", name = "Marathi", nativeName = "मराठी"),
        LanguageOption(code = "ta", name = "Tamil", nativeName = "தமிழ்"),
        LanguageOption(code = "te", name = "Telugu", nativeName = "తెలుగు")
    )

    val selectedLanguage: StateFlow<String> = preferencesManager.selectedLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = "en"
        )

    fun selectLanguage(code: String) {
        viewModelScope.launch {
            preferencesManager.setSelectedLanguage(code)
        }
    }
}
