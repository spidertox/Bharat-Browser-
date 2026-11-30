package com.bharat.browser.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.bharat.browser.app.navigation.BharatNavHost
import com.bharat.browser.app.navigation.Screen
import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.datastore.PreferencesManager
import com.bharat.browser.core.design.BharatBrowserTheme
import com.bharat.browser.core.update.UpdateChecker
import com.bharat.browser.core.update.UpdateDialog
import com.bharat.browser.core.update.UpdateInfo
import com.bharat.browser.feature.languages.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    preferencesManager: PreferencesManager
) : ViewModel() {

    val themeMode: StateFlow<String> = preferencesManager.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = Constants.THEME_SYSTEM
        )

    /**
     * Emits `null` until DataStore reads the persisted flag, then `true` or `false`.
     */
    val isFirstLaunch: StateFlow<Boolean?> = preferencesManager.isFirstLaunch
        .map { value -> value as Boolean? }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
}

/**
 * Holds update-check state so the dialog can be shown after the nav host is ready.
 */
@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val updateChecker = UpdateChecker.getInstance(preferencesManager)

    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    fun checkForUpdate() {
        viewModelScope.launch {
            val info = updateChecker.checkForUpdate()
            _updateInfo.value = info
            val skipped = preferencesManager.updateSkippedVersion.first()
            if (info.isUpdateAvailable && info.latestVersion != skipped) {
                _showDialog.value = true
            }
            // Record check time
            preferencesManager.setUpdateLastCheckTime(System.currentTimeMillis())
            if (info.isUpdateAvailable) {
                preferencesManager.setUpdateLatestVersion(info.latestVersion)
                preferencesManager.setUpdateDownloadUrl(info.downloadUrl)
                preferencesManager.setUpdateReleaseNotes(info.releaseNotes)
            }
        }
    }

    fun dismissDialog() {
        _showDialog.value = false
    }

    fun skipUpdate() {
        viewModelScope.launch {
            _updateInfo.value?.let { version ->
                preferencesManager.setUpdateSkippedVersion(version.latestVersion)
            }
        }
        _showDialog.value = false
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()
    private val updateViewModel: UpdateViewModel by viewModels()
    private val incomingUrl = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        val langCode = LocaleHelper.getPersistedLanguageCode(newBase)
        super.attachBaseContext(LocaleHelper.setLocale(newBase, langCode))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        handleIntent(intent)

        setContent {
            val themeMode by appViewModel.themeMode.collectAsStateWithLifecycle()
            val isFirstLaunch by appViewModel.isFirstLaunch.collectAsStateWithLifecycle()
            val updateInfo by updateViewModel.updateInfo.collectAsStateWithLifecycle()
            val showDialog by updateViewModel.showDialog.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (themeMode.lowercase()) {
                Constants.THEME_LIGHT -> false
                Constants.THEME_DARK -> true
                else -> systemDark
            }

            BharatBrowserTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val launchState = isFirstLaunch
                    if (launchState != null) {
                        val startRoute = if (launchState && incomingUrl.value == null) {
                            Screen.Onboarding.route
                        } else {
                            Screen.Home.route
                        }
                        BharatNavHost(
                            startDestination = startRoute,
                            initialUrl = incomingUrl.value,
                            onInitialUrlConsumed = { incomingUrl.value = null }
                        )

                        // Check for updates once the home screen is active (not onboarding)
                        if (!launchState) {
                            LaunchedEffect(Unit) {
                                updateViewModel.checkForUpdate()
                            }
                        }

                        // Show update dialog if an update is available
                        val currentUpdateInfo = updateInfo
                        if (showDialog && currentUpdateInfo != null) {
                            UpdateDialog(
                                updateInfo = currentUpdateInfo,
                                onDismiss = { updateViewModel.dismissDialog() },
                                onSkip = { updateViewModel.skipUpdate() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val url = intent.data?.toString()
            if (!url.isNullOrBlank()) {
                incomingUrl.value = url
            }
        }
    }
}
