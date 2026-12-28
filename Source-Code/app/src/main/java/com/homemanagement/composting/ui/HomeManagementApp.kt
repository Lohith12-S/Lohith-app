package com.homemanagement.composting.ui

import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.ui.components.HomeTopAppBar
import com.homemanagement.composting.ui.navigation.HomeBottomBar
import com.homemanagement.composting.ui.navigation.HomeManagementNavHost
import com.homemanagement.composting.ui.navigation.TopLevelDestination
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
    val currentTopLevel = TopLevelDestination.fromRoute(currentDestination?.route)
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopAppBar(title = stringResource(currentTopLevel.titleRes))
        },
        bottomBar = {
            HomeBottomBar(
                destinations = TopLevelDestination.entries,
                currentDestination = currentDestination,
                onNavigate = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        HomeManagementNavHost(
            container = container,
            settingsViewModel = settingsViewModel,
            snackbarHostState = snackbarHostState,
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
