package com.bharat.browser.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bharat.browser.feature.adblock.AdBlockScreen
import com.bharat.browser.feature.bookmarks.BookmarksScreen
import com.bharat.browser.feature.browser.BrowserScreen
import com.bharat.browser.feature.downloads.DownloadsScreen
import com.bharat.browser.feature.farmer.FarmerScreen
import com.bharat.browser.feature.government.GovernmentScreen
import com.bharat.browser.feature.history.HistoryScreen
import com.bharat.browser.feature.home.HomeScreen
import com.bharat.browser.feature.languages.LanguageScreen
import com.bharat.browser.feature.onboarding.OnboardingScreen
import com.bharat.browser.feature.settings.PrivacyScreen
import com.bharat.browser.feature.settings.SettingsScreen
import com.bharat.browser.feature.student.NotesScreen
import com.bharat.browser.feature.student.StudentScreen
import com.bharat.browser.feature.student.StudentViewModel
import com.bharat.browser.feature.tabs.TabsScreen

@Composable
fun BharatNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Home.route,
    initialUrl: String? = null,
    onInitialUrlConsumed: () -> Unit = {}
) {
    LaunchedEffect(initialUrl) {
        if (!initialUrl.isNullOrBlank()) {
            navController.navigate(Screen.Browser.createRoute(initialUrl)) {
                launchSingleTop = true
            }
            onInitialUrlConsumed()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute != null &&
        currentRoute != Screen.Onboarding.route &&
        !currentRoute.startsWith("browser") &&
        !currentRoute.startsWith("notes")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BharatBottomNavBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(navController = navController)
            }

            composable(
                route = Screen.Browser.route,
                arguments = listOf(
                    navArgument("url") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url").orEmpty()
                BrowserScreen(
                    navController = navController,
                    initialUrl = url.ifBlank { null }
                )
            }

            composable(Screen.Tabs.route) {
                TabsScreen(navController = navController)
            }

            composable(Screen.Bookmarks.route) {
                BookmarksScreen(
                    onNavigateToBrowser = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onNavigateToBrowser = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Downloads.route) {
                DownloadsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToLanguage = {
                        navController.navigate(Screen.Languages.route)
                    },
                    onNavigateToPrivacy = {
                        navController.navigate(Screen.Privacy.route)
                    },
                    onNavigateToAdBlock = {
                        navController.navigate(Screen.AdBlock.route)
                    }
                )
            }

            composable(Screen.Languages.route) {
                LanguageScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Privacy.route) {
                PrivacyScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AdBlock.route) {
                AdBlockScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Government.route) {
                GovernmentScreen(
                    onOpenUrl = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("government_hub") {
                GovernmentScreen(
                    onOpenUrl = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Student.route) {
                StudentScreen(
                    onOpenUrl = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onCreateNote = { subject ->
                        navController.navigate(Screen.Notes.createRoute(-1, subject))
                    },
                    onEditNote = { note ->
                        navController.navigate(Screen.Notes.createRoute(note.id.toInt(), note.subject))
                    },
                    onReadingModeClick = {
                        navController.navigate(Screen.Browser.createRoute("https://epathshala.nic.in"))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("student_mode") {
                StudentScreen(
                    onOpenUrl = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onCreateNote = { subject ->
                        navController.navigate(Screen.Notes.createRoute(-1, subject))
                    },
                    onEditNote = { note ->
                        navController.navigate(Screen.Notes.createRoute(note.id.toInt(), note.subject))
                    },
                    onReadingModeClick = {
                        navController.navigate(Screen.Browser.createRoute("https://epathshala.nic.in"))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Notes.route,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument("subject") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getInt("id") ?: -1
                val initialSubject = backStackEntry.arguments?.getString("subject").orEmpty()
                val studentViewModel: StudentViewModel = hiltViewModel()
                val notes by studentViewModel.notes.collectAsStateWithLifecycle()
                val existingNote = remember(notes, noteId) {
                    if (noteId >= 0) notes.firstOrNull { it.id.toInt() == noteId } else null
                }
                NotesScreen(
                    onBack = { navController.popBackStack() },
                    existingNote = existingNote,
                    initialSubject = initialSubject.ifBlank { null },
                    viewModel = studentViewModel
                )
            }

            composable(Screen.Farmer.route) {
                FarmerScreen(
                    onOpenUrl = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("farmer_mode") {
                FarmerScreen(
                    onOpenUrl = { url ->
                        navController.navigate(Screen.Browser.createRoute(url))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
