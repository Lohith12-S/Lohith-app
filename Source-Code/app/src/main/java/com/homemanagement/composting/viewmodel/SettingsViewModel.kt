package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.notifications.NotificationHelper
import com.homemanagement.composting.usecase.ClearWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetAppSettingsUseCase
import com.homemanagement.composting.usecase.SetNotificationsEnabledUseCase
import com.homemanagement.composting.usecase.SetThemeModeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    getAppSettings: GetAppSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setNotificationsEnabled: SetNotificationsEnabledUseCase,
    private val clearWasteEntries: ClearWasteEntriesUseCase,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        getAppSettings(),
        message
    ) { settings, currentMessage ->
        SettingsUiState(
            isLoading = false,
            settings = settings,
            message = currentMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launch {
            setThemeMode(themeMode)
        }
    }

    fun onNotificationsEnabledChanged(enabled: Boolean) {
        viewModelScope.launch {
            setNotificationsEnabled(enabled)
        }
    }

    fun sendTestNotification() {
        val currentSettings = uiState.value.settings
        when {
            !currentSettings.notificationsEnabled -> {
                message.value = "Turn on reminders before sending a test notification."
            }
            !notificationHelper.canPostNotifications() -> {
                message.value = "Notification permission is not granted."
            }
            else -> {
                notificationHelper.showReminderNotification(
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

    fun consumeMessage() {
        message.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    getAppSettings = container.getAppSettingsUseCase,
                    setThemeMode = container.setThemeModeUseCase,
                    setNotificationsEnabled = container.setNotificationsEnabledUseCase,
                    clearWasteEntries = container.clearWasteEntriesUseCase,
                    notificationHelper = container.notificationHelper
                )
            }
        }
    }
}
