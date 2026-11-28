package com.bharat.browser.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.bharat.browser.R
import com.bharat.browser.core.design.Saffron
import com.bharat.browser.core.design.SaffronContainerLight

private data class BottomNavItem(
    @StringRes val labelRes: Int,
    val emoji: String,
    val route: String
)

private val bottomNavItems = listOf(
    BottomNavItem(labelRes = R.string.nav_home, emoji = "\uD83C\uDFE0", route = Screen.Home.route),
    BottomNavItem(labelRes = R.string.nav_gov_hub, emoji = "\uD83C\uDFDB\uFE0F", route = Screen.Government.route),
    BottomNavItem(labelRes = R.string.nav_student, emoji = "\uD83D\uDCDA", route = Screen.Student.route),
    BottomNavItem(labelRes = R.string.nav_farmer, emoji = "\uD83C\uDF3E", route = Screen.Farmer.route),
    BottomNavItem(labelRes = R.string.nav_settings, emoji = "\u2699\uFE0F", route = Screen.Settings.route)
)

@Composable
fun BharatBottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Text(
                        text = item.emoji,
                        fontSize = 20.sp
                    )
                },
                label = {
                    Text(
                        text = stringResource(id = item.labelRes),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Saffron,
                    selectedTextColor = Saffron,
                    indicatorColor = SaffronContainerLight,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
