package com.homemanagement.composting.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.homemanagement.composting.domain.WasteChartsData
import com.homemanagement.composting.domain.WasteReductionSummary
import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.CompostOverview
import com.homemanagement.composting.model.DashboardData
import com.homemanagement.composting.model.WasteReport
import com.homemanagement.composting.ui.screens.ChartsScreen
import com.homemanagement.composting.ui.screens.CompostProgressScreen
import com.homemanagement.composting.ui.screens.CompostingMethodsScreen
import com.homemanagement.composting.ui.screens.CompostingSetupGuideScreen
import com.homemanagement.composting.ui.screens.HomeScreen
import com.homemanagement.composting.ui.screens.MaintenanceChecklistScreen
import com.homemanagement.composting.ui.screens.RemindersScreen
import com.homemanagement.composting.ui.screens.ReportsScreen
import com.homemanagement.composting.ui.screens.SegregationScreen
import com.homemanagement.composting.ui.screens.SettingsScreen
import com.homemanagement.composting.ui.screens.TipsScreen
import com.homemanagement.composting.ui.screens.WasteReductionScreen
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.usecase.GetCompostSetupGuideUseCase
import com.homemanagement.composting.usecase.GetCompostingMethodsGuideUseCase
import com.homemanagement.composting.usecase.GetDailyTipUseCase
import com.homemanagement.composting.usecase.GetMaintenanceChecklistUseCase
import com.homemanagement.composting.usecase.GetSegregationGuideUseCase
import com.homemanagement.composting.viewmodel.ChartsUiState
import com.homemanagement.composting.viewmodel.CompostProgressUiState
import com.homemanagement.composting.viewmodel.CompostSetupGuideUiState
import com.homemanagement.composting.viewmodel.CompostingMethodsUiState
import com.homemanagement.composting.viewmodel.HomeUiState
import com.homemanagement.composting.viewmodel.MaintenanceChecklistUiState
import com.homemanagement.composting.viewmodel.RemindersUiState
import com.homemanagement.composting.viewmodel.ReportsUiState
import com.homemanagement.composting.viewmodel.SettingsUiState
import com.homemanagement.composting.viewmodel.TipsUiState
import com.homemanagement.composting.viewmodel.WasteReductionUiState
import org.junit.Rule
import org.junit.Test

class AppSmokeComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeDashboard_rendersQuickAccessAndEmptyState() {
        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                HomeScreen(
                    uiState = HomeUiState(isLoading = false, dashboard = DashboardData()),
                    onNavigateToRoute = {}
                )
            }
        }
        composeRule.onNodeWithText("Your impact").assertIsDisplayed()
        composeRule.onNodeWithText("Quick access").assertIsDisplayed()
    }

    @Test
    fun segregationAndSetupGuide_renderHeadings() {
        val segItems = GetSegregationGuideUseCase()()
        val setupSteps = GetCompostSetupGuideUseCase()()
        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                SegregationScreen(items = segItems)
            }
        }
        composeRule.onNodeWithText("Waste segregation").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                CompostingSetupGuideScreen(
                    uiState = CompostSetupGuideUiState(steps = setupSteps, expandedStepId = setupSteps.first().id),
                    onToggleExpandedStep = {},
                    onSelectStep = {},
                    onToggleChecklistItem = {},
                    onToggleStepCompletion = {},
                    onRequestReset = {},
                    onDismissReset = {},
                    onConfirmReset = {}
                )
            }
        }
        composeRule.onNodeWithText("Composting setup guide").assertIsDisplayed()
    }

    @Test
    fun methodsProgressMaintenanceTipsCalculator_renderWithoutCrashing() {
        val methodsBundle = GetCompostingMethodsGuideUseCase()()
        val tips = GetDailyTipUseCase()
        val defs = GetMaintenanceChecklistUseCase()()
        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                val snackbar = remember { SnackbarHostState() }
                CompostingMethodsScreen(
                    uiState = CompostingMethodsUiState(
                        guides = methodsBundle.guides,
                        comparisonRows = methodsBundle.comparisonRows,
                        acceptableWasteRows = methodsBundle.acceptableWasteRows
                    ),
                    onInspectMethod = {},
                    onSelectPreferredMethod = {},
                    snackbarHostState = snackbar,
                    onMessageShown = {}
                )
            }
        }
        composeRule.onNodeWithText("Composting methods").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                CompostProgressScreen(
                    uiState = CompostProgressUiState(isLoading = false, overview = CompostOverview()),
                    onNavigateToSetup = {}
                )
            }
        }
        composeRule.onNodeWithText("Composting progress").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                val snackbar = remember { SnackbarHostState() }
                MaintenanceChecklistScreen(
                    uiState = MaintenanceChecklistUiState(
                        isLoading = false,
                        items = defs.map { com.homemanagement.composting.model.MaintenanceCheckStatus(it) }
                    ),
                    onOpenProgressTracker = {},
                    onFilterSelected = {},
                    onOpenLogDialog = {},
                    onOpenEditDialog = {},
                    onDismissDialog = {},
                    onDialogStatusSelected = {},
                    onDialogDateSelected = {},
                    onDialogNotesChange = {},
                    onSaveDialog = {},
                    onQuickComplete = {},
                    onRequestDelete = {},
                    onDismissDelete = {},
                    onConfirmDelete = {},
                    snackbarHostState = snackbar,
                    onMessageShown = {}
                )
            }
        }
        composeRule.onNodeWithText("Maintenance checklist").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                TipsScreen(
                    uiState = TipsUiState(dailyTip = tips(), allTips = tips.allTips()),
                    onSelectAll = {},
                    onSelectCategory = {},
                    onToggleFavoritesFilter = {},
                    onToggleFavorite = {},
                    onOpenCompostGuide = {}
                )
            }
        }
        composeRule.onNodeWithText("Smart composting tips").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                WasteReductionScreen(
                    uiState = WasteReductionUiState(isLoading = false, summary = WasteReductionSummary()),
                    onFilterSelected = {},
                    onCustomStartDateSelected = {},
                    onCustomEndDateSelected = {},
                    onClearFilters = {},
                    onOpenWasteHistory = {}
                )
            }
        }
        composeRule.onNodeWithText("Waste reduction calculator").assertIsDisplayed()
    }

    @Test
    fun reportsChartsRemindersSettings_renderEmptyStatesCleanly() {
        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                ReportsScreen(uiState = ReportsUiState(isLoading = false, report = WasteReport()))
            }
        }
        composeRule.onNodeWithText("Reports & analytics").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                ChartsScreen(
                    uiState = ChartsUiState(isLoading = false, data = WasteChartsData()),
                    onGranularitySelected = {},
                    onOpenProgressTracker = {}
                )
            }
        }
        composeRule.onNodeWithText("Charts & visualizations").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                val snackbar = remember { SnackbarHostState() }
                RemindersScreen(
                    uiState = RemindersUiState(isLoading = false),
                    onSetGlobalEnabled = {},
                    onOpenCreateDialog = {},
                    onOpenEditDialog = {},
                    onDismissEditorDialog = {},
                    onTitleChange = {},
                    onPresetTypeSelected = {},
                    onFrequencyChange = {},
                    onTimeChanged = { _, _ -> },
                    onNotesChange = {},
                    onSaveReminder = {},
                    onToggleReminderEnabled = { _, _ -> },
                    onRequestDelete = {},
                    onDismissDelete = {},
                    onConfirmDelete = {},
                    onSendTestReminder = {},
                    snackbarHostState = snackbar,
                    onMessageShown = {}
                )
            }
        }
        composeRule.onNodeWithText("Notifications & reminders").assertIsDisplayed()

        composeRule.setContent {
            HomeManagementTheme(darkTheme = false, dynamicColor = false) {
                val snackbar = remember { SnackbarHostState() }
                SettingsScreen(
                    uiState = SettingsUiState(isLoading = false, settings = AppSettings()),
                    onThemeModeSelected = {},
                    onNotificationsEnabledChanged = {},
                    onSendTestNotification = {},
                    onClearAllWasteEntries = {},
                    snackbarHostState = snackbar,
                    onMessageShown = {}
                )
            }
        }
        composeRule.onNodeWithText("Settings & About").assertIsDisplayed()
    }
}
