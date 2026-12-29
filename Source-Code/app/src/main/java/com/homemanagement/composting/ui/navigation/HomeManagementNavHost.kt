package com.homemanagement.composting.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import com.homemanagement.composting.ui.screens.ChartsScreen
import com.homemanagement.composting.ui.screens.CompostGuideScreen
import com.homemanagement.composting.ui.screens.CompostProgressScreen
import com.homemanagement.composting.ui.screens.CompostSetupScreen
import com.homemanagement.composting.ui.screens.CompostingMethodsScreen
import com.homemanagement.composting.ui.screens.CompostingSetupGuideScreen
import com.homemanagement.composting.ui.screens.HomeScreen
import com.homemanagement.composting.ui.screens.MaintenanceChecklistScreen
import com.homemanagement.composting.ui.screens.RemindersScreen
import com.homemanagement.composting.ui.screens.ReportsScreen
import com.homemanagement.composting.ui.screens.SegregationScreen
import com.homemanagement.composting.ui.screens.SettingsScreen
import com.homemanagement.composting.ui.screens.TipsScreen
import com.homemanagement.composting.ui.screens.WasteEntryScreen
import com.homemanagement.composting.ui.screens.WasteHistoryScreen
import com.homemanagement.composting.ui.screens.WasteReductionScreen
import com.homemanagement.composting.viewmodel.ChartsViewModel
import com.homemanagement.composting.viewmodel.CompostGuideViewModel
import com.homemanagement.composting.viewmodel.CompostProgressViewModel
import com.homemanagement.composting.viewmodel.CompostSetupGuideViewModel
import com.homemanagement.composting.viewmodel.CompostSetupViewModel
import com.homemanagement.composting.viewmodel.CompostingMethodsViewModel
import com.homemanagement.composting.viewmodel.HomeViewModel
import com.homemanagement.composting.viewmodel.MaintenanceChecklistViewModel
import com.homemanagement.composting.viewmodel.RemindersViewModel
import com.homemanagement.composting.viewmodel.ReportsViewModel
import com.homemanagement.composting.viewmodel.SegregationViewModel
import com.homemanagement.composting.viewmodel.SettingsViewModel
import com.homemanagement.composting.viewmodel.TipsViewModel
import com.homemanagement.composting.viewmodel.WasteEntryViewModel
import com.homemanagement.composting.viewmodel.WasteHistoryViewModel
import com.homemanagement.composting.viewmodel.WasteReductionViewModel

@Composable
fun HomeManagementNavHost(
    container: AppContainer,
    settingsViewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    navController: NavHostController,
    onNavigateToTopLevel: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val setupGuideViewModel: CompostSetupGuideViewModel = viewModel(
        factory = CompostSetupGuideViewModel.factory(container)
    )
    val setupGuideState by setupGuideViewModel.uiState.collectAsStateWithLifecycle()

    val methodsViewModel: CompostingMethodsViewModel = viewModel(
        factory = CompostingMethodsViewModel.factory(container)
    )
    val methodsState by methodsViewModel.uiState.collectAsStateWithLifecycle()
    val preferredMethodName = methodsState.savedGuide?.title ?: methodsState.savedMethod.displayName

    val maintenanceViewModel: MaintenanceChecklistViewModel = viewModel(
        factory = MaintenanceChecklistViewModel.factory(container)
    )
    val maintenanceState by maintenanceViewModel.uiState.collectAsStateWithLifecycle()

    val wasteReductionViewModel: WasteReductionViewModel = viewModel(
        factory = WasteReductionViewModel.factory(container)
    )
    val wasteReductionState by wasteReductionViewModel.uiState.collectAsStateWithLifecycle()

    val remindersViewModel: RemindersViewModel = viewModel(
        factory = RemindersViewModel.factory(container)
    )
    val remindersState by remindersViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { width -> width / 16 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { width -> -width / 16 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(180)) +
                slideOutHorizontally(animationSpec = tween(180)) { width -> width / 16 }
        }
    ) {
        composable(route = TopLevelDestination.HOME.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(container)
            )
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            HomeScreen(
                uiState = uiState,
                onNavigateToRoute = { route ->
                    val topLevel = TopLevelDestination.entries.firstOrNull { it.route == route }
                    if (topLevel != null) {
                        onNavigateToTopLevel(topLevel)
                    } else {
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                }
            )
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
                onDateSelected = wasteEntryViewModel::onDateSelected,
                onCompostingMethodSelected = wasteEntryViewModel::onCompostingMethodSelected,
                onSuccessfullyCompostedChange =
                    wasteEntryViewModel::onSuccessfullyCompostedChange,
                onNotesChange = wasteEntryViewModel::onNotesChange,
                onSaveEntry = wasteEntryViewModel::saveEntry,
                onDeleteEntry = wasteEntryViewModel::deleteEntry,
                onViewHistory = {
                    navController.navigate(Routes.WASTE_HISTORY) {
                        launchSingleTop = true
                    }
                },
                snackbarHostState = snackbarHostState,
                onMessageShown = wasteEntryViewModel::consumeMessage
            )
        }

        composable(route = Routes.WASTE_HISTORY) {
            val wasteHistoryViewModel: WasteHistoryViewModel = viewModel(
                factory = WasteHistoryViewModel.factory(container)
            )
            val uiState by wasteHistoryViewModel.uiState.collectAsStateWithLifecycle()
            WasteHistoryScreen(
                uiState = uiState,
                onSearchQueryChange = wasteHistoryViewModel::onSearchQueryChange,
                onCategorySelected = wasteHistoryViewModel::onCategorySelected,
                onDateFilterSelected = wasteHistoryViewModel::onDateFilterSelected,
                onCustomStartDateSelected = wasteHistoryViewModel::onCustomStartDateSelected,
                onCustomEndDateSelected = wasteHistoryViewModel::onCustomEndDateSelected,
                onToggleSortOrder = wasteHistoryViewModel::toggleSortOrder,
                onClearFilters = wasteHistoryViewModel::clearFilters,
                onEditEntry = wasteHistoryViewModel::onEditEntry,
                onEditDismiss = wasteHistoryViewModel::onEditDismiss,
                onEditWasteTypeSelected = wasteHistoryViewModel::onEditWasteTypeSelected,
                onEditQuantityChange = wasteHistoryViewModel::onEditQuantityChange,
                onEditDateSelected = wasteHistoryViewModel::onEditDateSelected,
                onEditCompostingMethodSelected =
                    wasteHistoryViewModel::onEditCompostingMethodSelected,
                onEditStatusSelected = wasteHistoryViewModel::onEditStatusSelected,
                onEditNotesChange = wasteHistoryViewModel::onEditNotesChange,
                onSaveEdit = wasteHistoryViewModel::saveEdit,
                onRequestDelete = wasteHistoryViewModel::requestDelete,
                onDismissDelete = wasteHistoryViewModel::dismissDelete,
                onConfirmDelete = wasteHistoryViewModel::confirmDelete,
                onLogEntry = {
                    onNavigateToTopLevel(TopLevelDestination.WASTE_ENTRY)
                },
                snackbarHostState = snackbarHostState,
                onMessageShown = wasteHistoryViewModel::consumeMessage
            )
        }

        composable(route = TopLevelDestination.COMPOST_GUIDE.route) {
            val compostGuideViewModel: CompostGuideViewModel = viewModel(
                factory = CompostGuideViewModel.factory(container)
            )
            CompostGuideScreen(
                topics = compostGuideViewModel.topics,
                setupGuideCompletedSteps = setupGuideState.completedStepsCount,
                setupGuideTotalSteps = setupGuideState.totalSteps,
                onOpenSetupGuide = {
                    navController.navigate(Routes.COMPOST_SETUP_GUIDE) {
                        launchSingleTop = true
                    }
                },
                preferredMethodName = preferredMethodName,
                onOpenMethods = {
                    navController.navigate(Routes.COMPOSTING_METHODS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = TopLevelDestination.REPORTS.route) {
            val reportsViewModel: ReportsViewModel = viewModel(
                factory = ReportsViewModel.factory(container)
            )
            val uiState by reportsViewModel.uiState.collectAsStateWithLifecycle()
            ReportsScreen(
                uiState = uiState,
                reductionMetrics = wasteReductionState.summary.total,
                onOpenWasteReduction = {
                    navController.navigate(Routes.WASTE_REDUCTION) {
                        launchSingleTop = true
                    }
                },
                onOpenCharts = {
                    navController.navigate(Routes.CHARTS) {
                        launchSingleTop = true
                    }
                },
                onPeriodSelected = reportsViewModel::onPeriodSelected,
                onCustomStartDateSelected = reportsViewModel::onCustomStartDateSelected,
                onCustomEndDateSelected = reportsViewModel::onCustomEndDateSelected,
                onResetPeriod = reportsViewModel::resetToOverall,
                onRetry = reportsViewModel::retry
            )
        }

        composable(route = Routes.CHARTS) {
            val chartsViewModel: ChartsViewModel = viewModel(
                factory = ChartsViewModel.factory(container)
            )
            val uiState by chartsViewModel.uiState.collectAsStateWithLifecycle()
            ChartsScreen(
                uiState = uiState,
                onGranularitySelected = chartsViewModel::onGranularitySelected,
                onOpenProgressTracker = {
                    navController.navigate(Routes.PROGRESS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Routes.WASTE_REDUCTION) {
            WasteReductionScreen(
                uiState = wasteReductionState,
                onFilterSelected = wasteReductionViewModel::onFilterSelected,
                onCustomStartDateSelected = wasteReductionViewModel::onCustomStartDateSelected,
                onCustomEndDateSelected = wasteReductionViewModel::onCustomEndDateSelected,
                onClearFilters = wasteReductionViewModel::clearFilters,
                onOpenWasteHistory = {
                    navController.navigate(Routes.WASTE_HISTORY) {
                        launchSingleTop = true
                    }
                }
            )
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
                onMessageShown = settingsViewModel::consumeMessage,
                activeRemindersCount = remindersState.activeCount,
                onOpenReminders = {
                    navController.navigate(Routes.REMINDERS) {
                        launchSingleTop = true
                    }
                },
                onDefaultMethodSelected = settingsViewModel::onDefaultMethodSelected,
                onMeasurementUnitSelected = settingsViewModel::onMeasurementUnitSelected,
                onOpenMethodsGuide = {
                    navController.navigate(Routes.COMPOSTING_METHODS) {
                        launchSingleTop = true
                    }
                },
                onOpenSegregationGuide = {
                    navController.navigate(Routes.SEGREGATION) {
                        launchSingleTop = true
                    }
                },
                onOpenSetupGuide = {
                    navController.navigate(Routes.COMPOST_SETUP_GUIDE) {
                        launchSingleTop = true
                    }
                },
                onOpenTips = {
                    navController.navigate(Routes.TIPS) {
                        launchSingleTop = true
                    }
                },
                onResetAllAppData = settingsViewModel::resetAllAppData,
                onNotificationPermissionDenied = settingsViewModel::reportNotificationPermissionDenied
            )
        }

        composable(route = Routes.REMINDERS) {
            RemindersScreen(
                uiState = remindersState,
                onSetGlobalEnabled = remindersViewModel::setGlobalNotificationsEnabled,
                onOpenCreateDialog = remindersViewModel::openCreateDialog,
                onOpenEditDialog = remindersViewModel::openEditDialog,
                onDismissEditorDialog = remindersViewModel::dismissEditorDialog,
                onTitleChange = remindersViewModel::onTitleChange,
                onPresetTypeSelected = remindersViewModel::onPresetTypeSelected,
                onFrequencyChange = remindersViewModel::onFrequencyChange,
                onTimeChanged = remindersViewModel::onTimeChanged,
                onNotesChange = remindersViewModel::onNotesChange,
                onSaveReminder = remindersViewModel::saveReminder,
                onToggleReminderEnabled = remindersViewModel::toggleReminderEnabled,
                onRequestDelete = remindersViewModel::requestDelete,
                onDismissDelete = remindersViewModel::dismissDelete,
                onConfirmDelete = remindersViewModel::confirmDelete,
                onSendTestReminder = remindersViewModel::sendTestReminder,
                snackbarHostState = snackbarHostState,
                onMessageShown = remindersViewModel::consumeMessage,
                onPermissionDenied = remindersViewModel::reportPermissionDenied
            )
        }

        composable(route = Routes.SEGREGATION) {
            val segregationViewModel: SegregationViewModel = viewModel(
                factory = SegregationViewModel.factory(container)
            )
            SegregationScreen(items = segregationViewModel.items)
        }

        composable(route = Routes.COMPOST_SETUP) {
            val compostSetupViewModel: CompostSetupViewModel = viewModel(
                factory = CompostSetupViewModel.factory(container)
            )
            val uiState by compostSetupViewModel.uiState.collectAsStateWithLifecycle()
            CompostSetupScreen(
                uiState = uiState,
                onBinNameChange = compostSetupViewModel::onBinNameChange,
                onBinTypeSelected = compostSetupViewModel::onBinTypeSelected,
                onCapacityChange = compostSetupViewModel::onCapacityChange,
                onStartDateSelected = compostSetupViewModel::onStartDateSelected,
                onStartBatch = compostSetupViewModel::startBatch,
                onRequestCompleteBatch = compostSetupViewModel::requestCompleteActiveBatch,
                onDismissCompleteDialog = compostSetupViewModel::dismissCompleteDialog,
                onCompostedWeightChange = compostSetupViewModel::onCompostedWeightChange,
                onConfirmCompleteBatch = compostSetupViewModel::confirmCompleteActiveBatch,
                onDeleteBatch = compostSetupViewModel::deleteBatch,
                snackbarHostState = snackbarHostState,
                onMessageShown = compostSetupViewModel::consumeMessage,
                setupGuideCompletedSteps = setupGuideState.completedStepsCount,
                setupGuideTotalSteps = setupGuideState.totalSteps,
                onOpenSetupGuide = {
                    navController.navigate(Routes.COMPOST_SETUP_GUIDE) {
                        launchSingleTop = true
                    }
                },
                preferredMethodName = preferredMethodName,
                onOpenMethods = {
                    navController.navigate(Routes.COMPOSTING_METHODS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Routes.COMPOSTING_METHODS) {
            CompostingMethodsScreen(
                uiState = methodsState,
                onInspectMethod = methodsViewModel::inspectMethod,
                onSelectPreferredMethod = methodsViewModel::selectPreferredMethod,
                snackbarHostState = snackbarHostState,
                onMessageShown = methodsViewModel::consumeMessage
            )
        }

        composable(route = Routes.COMPOST_SETUP_GUIDE) {
            CompostingSetupGuideScreen(
                uiState = setupGuideState,
                onToggleExpandedStep = setupGuideViewModel::toggleExpandedStep,
                onSelectStep = setupGuideViewModel::selectStep,
                onToggleChecklistItem = setupGuideViewModel::toggleChecklistItem,
                onToggleStepCompletion = setupGuideViewModel::toggleStepCompletion,
                onRequestReset = setupGuideViewModel::requestReset,
                onDismissReset = setupGuideViewModel::dismissReset,
                onConfirmReset = setupGuideViewModel::confirmReset
            )
        }

        composable(route = Routes.PROGRESS) {
            val compostProgressViewModel: CompostProgressViewModel = viewModel(
                factory = CompostProgressViewModel.factory(container)
            )
            val uiState by compostProgressViewModel.uiState.collectAsStateWithLifecycle()
            CompostProgressScreen(
                uiState = uiState,
                onNavigateToSetup = {
                    navController.navigate(Routes.COMPOST_SETUP) {
                        launchSingleTop = true
                    }
                },
                onOpenStartCycle = compostProgressViewModel::openStartCycleDialog,
                onDismissStartCycle = compostProgressViewModel::dismissStartCycleDialog,
                onNewCycleNameChange = compostProgressViewModel::onNewCycleNameChange,
                onNewCycleBinTypeSelected = compostProgressViewModel::onNewCycleBinTypeSelected,
                onNewCycleCapacityChange = compostProgressViewModel::onNewCycleCapacityChange,
                onNewCycleStartDateSelected = compostProgressViewModel::onNewCycleStartDateSelected,
                onConfirmStartCycle = compostProgressViewModel::confirmStartCycle,
                onStageSelected = compostProgressViewModel::onStageSelected,
                onToggleReadinessSign = compostProgressViewModel::toggleReadinessSign,
                onDismissReadyConfirm = compostProgressViewModel::dismissReadyConfirmDialog,
                onConfirmReadyForUse = compostProgressViewModel::confirmReadyForUse,
                onOpenTurningDialog = compostProgressViewModel::openTurningDialog,
                onDismissTurningDialog = compostProgressViewModel::dismissTurningDialog,
                onTurningDateSelected = compostProgressViewModel::onTurningDateSelected,
                onTurningNotesChange = compostProgressViewModel::onTurningNotesChange,
                onConfirmRecordTurning = compostProgressViewModel::confirmRecordTurning,
                onRequestResetCycle = compostProgressViewModel::requestResetCycle,
                onDismissResetCycle = compostProgressViewModel::dismissResetCycle,
                onConfirmResetCycle = compostProgressViewModel::confirmResetCycle,
                snackbarHostState = snackbarHostState,
                onMessageShown = compostProgressViewModel::consumeMessage,
                maintenanceCompletedCount = maintenanceState.completedCount,
                maintenanceTotalCount = maintenanceState.totalCount,
                onOpenMaintenance = {
                    navController.navigate(Routes.MAINTENANCE_CHECKLIST) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Routes.MAINTENANCE_CHECKLIST) {
            MaintenanceChecklistScreen(
                uiState = maintenanceState,
                onOpenProgressTracker = {
                    navController.navigate(Routes.PROGRESS) {
                        launchSingleTop = true
                    }
                },
                onFilterSelected = maintenanceViewModel::onFilterSelected,
                onOpenLogDialog = maintenanceViewModel::openLogDialog,
                onOpenEditDialog = maintenanceViewModel::openEditDialog,
                onDismissDialog = maintenanceViewModel::dismissDialog,
                onDialogStatusSelected = maintenanceViewModel::onDialogStatusSelected,
                onDialogDateSelected = maintenanceViewModel::onDialogDateSelected,
                onDialogNotesChange = maintenanceViewModel::onDialogNotesChange,
                onSaveDialog = maintenanceViewModel::saveDialogEntry,
                onQuickComplete = maintenanceViewModel::quickComplete,
                onRequestDelete = maintenanceViewModel::requestDelete,
                onDismissDelete = maintenanceViewModel::dismissDelete,
                onConfirmDelete = maintenanceViewModel::confirmDelete,
                snackbarHostState = snackbarHostState,
                onMessageShown = maintenanceViewModel::consumeMessage
            )
        }

        composable(route = Routes.TIPS) {
            val tipsViewModel: TipsViewModel = viewModel(
                factory = TipsViewModel.factory(container)
            )
            val uiState by tipsViewModel.uiState.collectAsStateWithLifecycle()
            TipsScreen(
                uiState = uiState,
                onSelectAll = tipsViewModel::selectAll,
                onSelectCategory = tipsViewModel::selectCategory,
                onToggleFavoritesFilter = tipsViewModel::toggleFavoritesFilter,
                onToggleFavorite = tipsViewModel::toggleFavorite,
                onOpenCompostGuide = {
                    onNavigateToTopLevel(TopLevelDestination.COMPOST_GUIDE)
                }
            )
        }
    }
}
