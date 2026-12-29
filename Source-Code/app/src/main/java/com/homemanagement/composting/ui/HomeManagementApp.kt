package com.homemanagement.composting.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.ui.components.HomeTopAppBar
import com.homemanagement.composting.ui.navigation.HomeBottomBar
import com.homemanagement.composting.ui.navigation.HomeManagementNavHost
import com.homemanagement.composting.ui.navigation.TopLevelDestination
import com.homemanagement.composting.ui.navigation.navigateToTopLevel
import com.homemanagement.composting.ui.navigation.secondaryRouteTitleRes
import com.homemanagement.composting.viewmodel.SettingsViewModel

@Composable
fun HomeManagementApp(
    container: AppContainer,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isTopLevelRoute = currentRoute == null ||
        TopLevelDestination.isTopLevelRoute(currentRoute)
    val titleRes = when {
        currentRoute == null -> TopLevelDestination.HOME.titleRes
        TopLevelDestination.isTopLevelRoute(currentRoute) ->
            TopLevelDestination.fromRoute(currentRoute).titleRes
        else -> secondaryRouteTitleRes(currentRoute) ?: TopLevelDestination.HOME.titleRes
    }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopAppBar(
                title = stringResource(titleRes),
                onNavigateBack = if (isTopLevelRoute) {
                    null
                } else {
                    { navController.popBackStack() }
                }
            )
        },
        bottomBar = {
            if (isTopLevelRoute) {
                HomeBottomBar(
                    destinations = TopLevelDestination.entries,
                    currentDestination = currentDestination,
                    onNavigate = { destination ->
                        navController.navigateToTopLevel(destination)
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        HomeManagementNavHost(
            container = container,
            settingsViewModel = settingsViewModel,
            snackbarHostState = snackbarHostState,
            navController = navController,
            onNavigateToTopLevel = { destination ->
                navController.navigateToTopLevel(destination)
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
