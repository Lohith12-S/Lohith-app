package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.repository.CompostActivityRepository
import com.homemanagement.composting.domain.repository.CompostReminderRepository
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.domain.repository.FavoriteTipsRepository
import com.homemanagement.composting.domain.repository.SetupChecklistRepository
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.notifications.NotificationHelper
import com.homemanagement.composting.notifications.ReminderScheduler
import com.homemanagement.composting.usecase.ClearWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetAppSettingsUseCase
import com.homemanagement.composting.usecase.SetNotificationsEnabledUseCase
import com.homemanagement.composting.usecase.SetThemeModeUseCase
import com.homemanagement.composting.utils.safeSuspendRunCatching
import com.homemanagement.composting.utils.toFriendlyMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    getAppSettings: GetAppSettingsUseCase,
    private val userSettingsRepository: UserSettingsRepository,
    private val setThemeMode: SetThemeModeUseCase,
    private val setNotificationsEnabled: SetNotificationsEnabledUseCase,
    private val clearWasteEntries: ClearWasteEntriesUseCase,
    private val compostRepository: CompostRepository? = null,
    private val activityRepository: CompostActivityRepository? = null,
    private val reminderRepository: CompostReminderRepository? = null,
    private val setupChecklistRepository: SetupChecklistRepository? = null,
    private val favoriteTipsRepository: FavoriteTipsRepository? = null,
    private val reminderScheduler: ReminderScheduler? = null,
    private val notificationHelper: NotificationHelper? = null
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)
    private val isResetting = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        getAppSettings(),
        userSettingsRepository.userSettings,
        isResetting,
        message
    ) { appSettings, userSettings, resetting, currentMessage ->
        SettingsUiState(
            isLoading = false,
            settings = appSettings,
            selectedMethod = userSettings.defaultCompostingMethod,
            measurementUnit = userSettings.measurementUnit,
            isResetting = resetting,
            message = currentMessage
        )
    }
        .catch { throwable ->
            emit(
                SettingsUiState(
                    isLoading = false,
                    message = throwable.toFriendlyMessage("Unable to load settings.")
                )
            )
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launch {
            safeSuspendRunCatching {
                setThemeMode(themeMode)
            }.onFailure { throwable ->
                message.value = throwable.toFriendlyMessage("Could not update theme preference.")
            }
        }
    }

    fun onNotificationsEnabledChanged(enabled: Boolean) {
        viewModelScope.launch {
            safeSuspendRunCatching {
                setNotificationsEnabled(enabled)
                val reminders = reminderRepository?.observeReminders()?.first().orEmpty()
                if (enabled) {
                    reminderScheduler?.rescheduleAll(reminders)
                } else {
                    reminderScheduler?.cancelAll(reminders.map { it.id })
                }
            }.onFailure { throwable ->
                message.value = throwable.toFriendlyMessage("Could not update notification settings.")
            }
        }
    }

    fun reportNotificationPermissionDenied() {
        message.value = "Notification permission denied. Enable it in system settings to receive reminders."
    }

    fun onDefaultMethodSelected(method: CompostingMethod) {
        viewModelScope.launch {
            runCatching {
                userSettingsRepository.updateDefaultCompostingMethod(method)
            }.onSuccess {
                message.value = "Preferred composting method set to ${method.displayName}."
            }.onFailure {
                message.value = "Could not update composting method."
            }
        }
    }

    fun onMeasurementUnitSelected(unit: MeasurementUnit) {
        viewModelScope.launch {
            runCatching {
                userSettingsRepository.updateMeasurementUnit(unit)
            }.onSuccess {
                message.value = "Display unit set to ${unit.displayName}."
            }.onFailure {
                message.value = "Could not update measurement unit."
            }
        }
    }

    fun sendTestNotification() {
        val currentSettings = uiState.value.settings
        val helper = notificationHelper
        when {
            !currentSettings.notificationsEnabled -> {
                message.value = "Turn on reminders before sending a test notification."
            }
            helper == null || !helper.canPostNotifications() -> {
                message.value = "Notification permission is not granted."
            }
            else -> {
                helper.createNotificationChannel()
                helper.showReminderNotification(
                    title = "Compost reminder",
                    message = "It's a good time to turn your compost pile and keep it balanced."
                )
                message.value = "Test reminder sent."
            }
        }
    }

    fun clearAllWasteEntries() {
        viewModelScope.launch {
            clearWasteEntries()
                .onSuccess { message.value = "All waste entries cleared." }
                .onFailure { message.value = "Could not clear waste entries." }
        }
    }

    /**
     * Full explicit reset: cancels all scheduled WorkManager reminders, clears every
     * Room table (waste entries, compost activities, reminders, batches), clears local
     * DataStore checklists & favourite tips, and restores default user preferences.
     */
    fun resetAllAppData() {
        if (isResetting.value) return
        viewModelScope.launch {
            isResetting.value = true
            safeSuspendRunCatching {
                val reminderIds = reminderRepository?.observeReminders()?.first()?.map { it.id }.orEmpty()
                reminderScheduler?.cancelAll(reminderIds)
                clearWasteEntries().getOrThrow()
                activityRepository?.clearAllActivities()
                reminderRepository?.clearAllReminders()
                compostRepository?.clearAllBatches()
                setupChecklistRepository?.resetAll()
                favoriteTipsRepository?.clearAll()
                userSettingsRepository.resetToDefaults()
            }.onSuccess {
                message.value = "All app data cleared and preferences reset to defaults."
            }.onFailure { throwable ->
                message.value = throwable.toFriendlyMessage("Could not complete full reset. Please try again.")
            }
            isResetting.value = false
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    getAppSettings = container.getAppSettingsUseCase,
                    userSettingsRepository = container.userSettingsRepository,
                    setThemeMode = container.setThemeModeUseCase,
                    setNotificationsEnabled = container.setNotificationsEnabledUseCase,
                    clearWasteEntries = container.clearWasteEntriesUseCase,
                    compostRepository = container.compostRepository,
                    activityRepository = container.compostActivityRepository,
                    reminderRepository = container.compostReminderRepository,
                    setupChecklistRepository = container.setupChecklistRepository,
                    favoriteTipsRepository = container.favoriteTipsRepository,
                    reminderScheduler = container.reminderScheduler,
                    notificationHelper = container.notificationHelper
                )
            }
        }
    }
}
