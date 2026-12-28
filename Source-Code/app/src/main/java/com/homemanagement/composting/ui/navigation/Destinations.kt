package com.homemanagement.composting.ui.navigation

/**
 * Central list of navigation routes used by the app's NavHost.
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
}
