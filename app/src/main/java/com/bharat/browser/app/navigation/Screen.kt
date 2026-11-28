package com.bharat.browser.app.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Home : Screen("home")

    object Browser : Screen("browser?url={url}") {
        fun createRoute(url: String = ""): String {
            return if (url.isBlank()) {
                "browser"
            } else {
                "browser?url=${Uri.encode(url)}"
            }
        }
    }

    object Tabs : Screen("tabs")
    object Bookmarks : Screen("bookmarks")
    object History : Screen("history")
    object Downloads : Screen("downloads")
    object Settings : Screen("settings")
    object Languages : Screen("languages")
    object Privacy : Screen("privacy")
    object AdBlock : Screen("adblock")
    object Government : Screen("government")
    object Student : Screen("student")

    object Notes : Screen("notes?id={id}&subject={subject}") {
        fun createRoute(id: Int = -1, subject: String? = null): String {
            val encodedSubject = Uri.encode(subject.orEmpty())
            return "notes?id=$id&subject=$encodedSubject"
        }
    }

    object Farmer : Screen("farmer")
    object Onboarding : Screen("onboarding")
}
