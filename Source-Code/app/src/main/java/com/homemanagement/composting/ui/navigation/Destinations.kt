package com.homemanagement.composting.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.homemanagement.composting.R
import com.homemanagement.composting.ui.components.icons.AppIcons

/**
 * Central list of navigation routes used by the app's NavHost.
 */
object Routes {
    const val HOME = "home"
    const val WASTE_ENTRY = "waste_entry"
    const val COMPOST_GUIDE = "compost_guide"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"

    // Secondary destinations opened from Home dashboard quick-access cards.
    const val SEGREGATION = "segregation"
    const val COMPOST_SETUP = "compost_setup"
    const val COMPOST_SETUP_GUIDE = "compost_setup_guide"
    const val COMPOSTING_METHODS = "composting_methods"
    const val PROGRESS = "progress"
    const val MAINTENANCE_CHECKLIST = "maintenance_checklist"
    const val TIPS = "tips"
    const val WASTE_HISTORY = "waste_history"
    const val WASTE_REDUCTION = "waste_reduction"
    const val CHARTS = "charts"
    const val REMINDERS = "reminders"
}

/**
 * Bottom-navigation destinations with their route, labels and icons.
 */
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @StringRes val titleRes: Int,
    val icon: ImageVector
) {
    HOME(
        route = Routes.HOME,
        labelRes = R.string.nav_home,
        titleRes = R.string.app_name,
        icon = AppIcons.Home
    ),
    WASTE_ENTRY(
        route = Routes.WASTE_ENTRY,
        labelRes = R.string.nav_waste_entry,
        titleRes = R.string.nav_waste_entry,
        icon = AppIcons.EditNote
    ),
    COMPOST_GUIDE(
        route = Routes.COMPOST_GUIDE,
        labelRes = R.string.nav_compost_guide,
        titleRes = R.string.nav_compost_guide,
        icon = AppIcons.Compost
    ),
    REPORTS(
        route = Routes.REPORTS,
        labelRes = R.string.nav_reports,
        titleRes = R.string.nav_reports,
        icon = AppIcons.BarChart
    ),
    SETTINGS(
        route = Routes.SETTINGS,
        labelRes = R.string.nav_settings,
        titleRes = R.string.nav_settings,
        icon = AppIcons.Settings
    );

    companion object {
        fun fromRoute(route: String?): TopLevelDestination =
            entries.firstOrNull { it.route == route } ?: HOME

        fun isTopLevelRoute(route: String?): Boolean =
            entries.any { it.route == route }
    }
}

/**
 * Resolves the top app bar title for secondary routes that are not part of the bottom bar.
 */
@StringRes
fun secondaryRouteTitleRes(route: String?): Int? = when (route) {
    Routes.SEGREGATION -> R.string.segregation_title
    Routes.COMPOST_SETUP -> R.string.compost_setup_title
    Routes.COMPOST_SETUP_GUIDE -> R.string.setup_guide_title
    Routes.COMPOSTING_METHODS -> R.string.methods_title
    Routes.PROGRESS -> R.string.progress_title
    Routes.MAINTENANCE_CHECKLIST -> R.string.maintenance_title
    Routes.TIPS -> R.string.tips_title
    Routes.WASTE_HISTORY -> R.string.waste_history_title
    Routes.WASTE_REDUCTION -> R.string.reduction_title
    Routes.CHARTS -> R.string.charts_title
    Routes.REMINDERS -> R.string.reminders_title
    else -> null
}

/**
 * Navigates to a bottom-navigation destination while saving and restoring each tab's state,
 * and keeping a single Home entry at the bottom of the back stack.
 */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
