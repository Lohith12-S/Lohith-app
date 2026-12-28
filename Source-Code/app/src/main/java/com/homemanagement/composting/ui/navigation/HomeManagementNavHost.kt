package com.homemanagement.composting.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.ui.screens.CompostGuideScreen
import com.homemanagement.composting.ui.screens.HomeScreen
import com.homemanagement.composting.ui.screens.ReportsScreen
import com.homemanagement.composting.ui.screens.SettingsScreen
import com.homemanagement.composting.ui.screens.WasteEntryScreen
import com.homemanagement.composting.viewmodel.CompostGuideViewModel
import com.homemanagement.composting.viewmodel.HomeViewModel
import com.homemanagement.composting.viewmodel.ReportsViewModel
import com.homemanagement.composting.viewmodel.SettingsViewModel
import com.homemanagement.composting.viewmodel.WasteEntryViewModel

@Composable
fun HomeManagementNavHost(
    container: AppContainer,
    settingsViewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier
    ) {
        composable(route = TopLevelDestination.HOME.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(container)
            )
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            HomeScreen(uiState = uiState)
        }

        composable(route = TopLevelDestination.WASTE_ENTRY.route) {
            val wasteEntryViewModel: WasteEntryViewModel = viewModel(
                factory = WasteEntryViewModel.factory(container)
            )
            val uiState by wasteEntryViewModel.uiState.collectAsStateWithLifecycle()
            WasteEntryScreen(
                uiState = uiState,
                onWasteTypeSelected = wasteEntryViewModel::onWasteTypeSelected,
                onWeightChange = wasteEntryViewModel::onWeightChange,
                onNotesChange = wasteEntryViewModel::onNotesChange,
                onSaveEntry = wasteEntryViewModel::saveEntry,
                onDeleteEntry = wasteEntryViewModel::deleteEntry,
                snackbarHostState = snackbarHostState,
                onMessageShown = wasteEntryViewModel::consumeMessage
            )
        }

        composable(route = TopLevelDestination.COMPOST_GUIDE.route) {
            val compostGuideViewModel: CompostGuideViewModel = viewModel(
                factory = CompostGuideViewModel.factory(container)
            )
            CompostGuideScreen(topics = compostGuideViewModel.topics)
        }

        composable(route = TopLevelDestination.REPORTS.route) {
            val reportsViewModel: ReportsViewModel = viewModel(
                factory = ReportsViewModel.factory(container)
            )
            val uiState by reportsViewModel.uiState.collectAsStateWithLifecycle()
            ReportsScreen(uiState = uiState)
        }

        composable(route = TopLevelDestination.SETTINGS.route) {
            val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                uiState = uiState,
                onThemeModeSelected = settingsViewModel::onThemeModeSelected,
                onNotificationsEnabledChanged = settingsViewModel::onNotificationsEnabledChanged,
                onSendTestNotification = settingsViewModel::sendTestNotification,
                onClearAllWasteEntries = settingsViewModel::clearAllWasteEntries,
                snackbarHostState = snackbarHostState,
                onMessageShown = settingsViewModel::consumeMessage
            )
        }
    }
}
