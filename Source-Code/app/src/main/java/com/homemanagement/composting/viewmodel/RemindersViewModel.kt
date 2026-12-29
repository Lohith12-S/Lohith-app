package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.repository.CompostReminderRepository
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.CompostReminderStatus
import com.homemanagement.composting.model.UserSettings
import com.homemanagement.composting.notifications.NotificationHelper
import com.homemanagement.composting.notifications.ReminderScheduleCalculator
import com.homemanagement.composting.notifications.ReminderScheduler
import com.homemanagement.composting.utils.Constants
import com.homemanagement.composting.utils.safeSuspendRunCatching
import com.homemanagement.composting.utils.toFriendlyMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId

private data class ReminderEditorOverlay(
    val isSaving: Boolean = false,
    val message: String? = null,
    val showEditorDialog: Boolean = false,
    val editingReminderId: Long? = null,
    val titleInput: String = "",
    val selectedType: ReminderPresetType = ReminderPresetType.TURNING,
    val frequencyDaysInput: String = "7",
    val selectedHour: Int = UserSettings.DEFAULT_REMINDER_HOUR,
    val selectedMinute: Int = UserSettings.DEFAULT_REMINDER_MINUTE,
    val notesInput: String = "",
    val titleError: String? = null,
    val frequencyError: String? = null,
    val pendingDeleteReminder: CompostReminder? = null
)

class RemindersViewModel(
    private val reminderRepository: CompostReminderRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    private val sendTestNotificationAction: () -> Boolean,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val overlay = MutableStateFlow(ReminderEditorOverlay())

    val uiState: StateFlow<RemindersUiState> = combine(
        userSettingsRepository.userSettings,
        reminderRepository.observeReminders(),
        overlay
    ) { settings, reminders, currentOverlay ->
        RemindersUiState(
            isLoading = false,
            notificationsEnabled = settings.notificationsEnabled,
            reminders = reminders.sortedBy { it.nextTriggerMillis ?: Long.MAX_VALUE },
            isSaving = currentOverlay.isSaving,
            message = currentOverlay.message,
            showEditorDialog = currentOverlay.showEditorDialog,
            editingReminderId = currentOverlay.editingReminderId,
            titleInput = currentOverlay.titleInput,
            selectedType = currentOverlay.selectedType,
            frequencyDaysInput = currentOverlay.frequencyDaysInput,
            selectedHour = currentOverlay.selectedHour,
            selectedMinute = currentOverlay.selectedMinute,
            notesInput = currentOverlay.notesInput,
            titleError = currentOverlay.titleError,
            frequencyError = currentOverlay.frequencyError,
            pendingDeleteReminder = currentOverlay.pendingDeleteReminder
        )
    }
        .catch { throwable ->
            emit(
                RemindersUiState(
                    isLoading = false,
                    message = throwable.toFriendlyMessage("Unable to load reminders.")
                )
            )
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RemindersUiState()
    )

    fun setGlobalNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            safeSuspendRunCatching {
                userSettingsRepository.updateNotificationsEnabled(enabled)
                val reminders = uiState.value.reminders
                if (enabled) {
                    reminderScheduler.rescheduleAll(reminders)
                } else {
                    reminderScheduler.cancelAll(reminders.map { it.id })
                }
            }.onSuccess {
                overlay.update {
                    it.copy(
                        message = if (enabled) {
                            "Compost reminders enabled."
                        } else {
                            "Compost reminders paused."
                        }
                    )
                }
            }.onFailure { throwable ->
                overlay.update {
                    it.copy(message = throwable.toFriendlyMessage("Unable to update reminder settings."))
                }
            }
        }
    }

    fun reportPermissionDenied() {
        overlay.update {
            it.copy(
                message = "Notifications permission denied. Enable it in system settings to receive reminders."
            )
        }
    }

    fun openCreateDialog(preset: ReminderPresetType = ReminderPresetType.TURNING) {
        overlay.update {
            it.copy(
                showEditorDialog = true,
                editingReminderId = null,
                selectedType = preset,
                titleInput = preset.defaultTitle,
                frequencyDaysInput = preset.defaultFrequencyDays.toString(),
                selectedHour = UserSettings.DEFAULT_REMINDER_HOUR,
                selectedMinute = UserSettings.DEFAULT_REMINDER_MINUTE,
                notesInput = preset.defaultNotes,
                titleError = null,
                frequencyError = null
            )
        }
    }

    fun openEditDialog(reminder: CompostReminder) {
        overlay.update {
            it.copy(
                showEditorDialog = true,
                editingReminderId = reminder.id,
                selectedType = ReminderPresetType.fromCategory(reminder.activityType),
                titleInput = reminder.title,
                frequencyDaysInput = reminder.frequencyDays.toString(),
                selectedHour = reminder.reminderHour,
                selectedMinute = reminder.reminderMinute,
                notesInput = reminder.notes,
                titleError = null,
                frequencyError = null
            )
        }
    }

    fun dismissEditorDialog() {
        overlay.update { it.copy(showEditorDialog = false, titleError = null, frequencyError = null) }
    }

    fun onTitleChange(input: String) {
        overlay.update { it.copy(titleInput = input.take(50), titleError = null) }
    }

    fun onPresetTypeSelected(type: ReminderPresetType) {
        overlay.update { current ->
            val updateTitle = current.editingReminderId == null &&
                (current.titleInput.isBlank() || ReminderPresetType.entries.any { it.defaultTitle == current.titleInput })
            current.copy(
                selectedType = type,
                titleInput = if (updateTitle) type.defaultTitle else current.titleInput,
                frequencyDaysInput = if (current.editingReminderId == null) {
                    type.defaultFrequencyDays.toString()
                } else {
                    current.frequencyDaysInput
                },
                notesInput = if (current.editingReminderId == null) type.defaultNotes else current.notesInput
            )
        }
    }

    fun onFrequencyChange(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(2)
        overlay.update { it.copy(frequencyDaysInput = digitsOnly, frequencyError = null) }
    }

    fun onTimeChanged(hour: Int, minute: Int) {
        overlay.update {
            it.copy(
                selectedHour = hour.coerceIn(0, 23),
                selectedMinute = minute.coerceIn(0, 59)
            )
        }
    }

    fun onNotesChange(input: String) {
        overlay.update { it.copy(notesInput = input.take(160)) }
    }

    fun saveReminder() {
        val current = overlay.value
        val trimmedTitle = current.titleInput.trim()
        val frequency = current.frequencyDaysInput.toIntOrNull()

        val titleError = if (trimmedTitle.isBlank()) "Reminder title is required." else null
        val frequencyError = if (
            frequency == null ||
            frequency !in UserSettings.MIN_REMINDER_FREQUENCY_DAYS..UserSettings.MAX_REMINDER_FREQUENCY_DAYS
        ) {
            "Enter days between ${UserSettings.MIN_REMINDER_FREQUENCY_DAYS} and ${UserSettings.MAX_REMINDER_FREQUENCY_DAYS}."
        } else {
            null
        }
        if (titleError != null || frequencyError != null) {
            overlay.update { it.copy(titleError = titleError, frequencyError = frequencyError) }
            return
        }
        if (current.isSaving) return

        viewModelScope.launch {
            overlay.update { it.copy(isSaving = true) }
            safeSuspendRunCatching {
                val now = nowProvider()
                val nextTrigger = ReminderScheduleCalculator.computeNextTriggerMillis(
                    hour = current.selectedHour,
                    minute = current.selectedMinute,
                    frequencyDays = frequency!!,
                    nowMillis = now,
                    zoneId = zoneId
                )
                val editingId = current.editingReminderId
                if (editingId == null) {
                    val draft = CompostReminder(
                        title = trimmedTitle,
                        activityType = current.selectedType.activityCategory,
                        frequencyDays = frequency,
                        reminderHour = current.selectedHour,
                        reminderMinute = current.selectedMinute,
                        startDateMillis = now,
                        nextTriggerMillis = nextTrigger,
                        enabled = true,
                        notes = current.notesInput.trim(),
                        status = CompostReminderStatus.ACTIVE,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                    val newId = reminderRepository.addReminder(draft)
                    if (uiState.value.notificationsEnabled) {
                        reminderScheduler.schedule(draft.copy(id = newId))
                    }
                } else {
                    val existing = reminderRepository.getReminder(editingId)
                    if (existing != null) {
                        val updated = existing.copy(
                            title = trimmedTitle,
                            activityType = current.selectedType.activityCategory,
                            frequencyDays = frequency,
                            reminderHour = current.selectedHour,
                            reminderMinute = current.selectedMinute,
                            nextTriggerMillis = nextTrigger,
                            notes = current.notesInput.trim(),
                            updatedAtMillis = now
                        )
                        reminderRepository.updateReminder(updated)
                        if (updated.enabled && uiState.value.notificationsEnabled) {
                            reminderScheduler.schedule(updated)
                        } else {
                            reminderScheduler.cancel(updated.id)
                        }
                    }
                }
            }.onSuccess {
                overlay.update {
                    it.copy(
                        isSaving = false,
                        showEditorDialog = false,
                        message = if (current.editingReminderId == null) {
                            "Reminder scheduled."
                        } else {
                            "Reminder updated."
                        }
                    )
                }
            }.onFailure { throwable ->
                overlay.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.message ?: "Unable to save reminder."
                    )
                }
            }
        }
    }

    fun toggleReminderEnabled(reminder: CompostReminder, enabled: Boolean) {
        viewModelScope.launch {
            safeSuspendRunCatching {
                reminderRepository.setReminderEnabled(reminder.id, enabled)
                if (enabled && uiState.value.notificationsEnabled) {
                    val nextTrigger = ReminderScheduleCalculator.computeNextTriggerMillis(
                        hour = reminder.reminderHour,
                        minute = reminder.reminderMinute,
                        frequencyDays = reminder.frequencyDays,
                        nowMillis = nowProvider(),
                        zoneId = zoneId
                    )
                    reminderScheduler.schedule(reminder.copy(enabled = true, nextTriggerMillis = nextTrigger))
                } else {
                    reminderScheduler.cancel(reminder.id)
                }
            }.onFailure { throwable ->
                overlay.update {
                    it.copy(message = throwable.toFriendlyMessage("Unable to update reminder."))
                }
            }
        }
    }

    fun requestDelete(reminder: CompostReminder) {
        overlay.update { it.copy(pendingDeleteReminder = reminder) }
    }

    fun dismissDelete() {
        overlay.update { it.copy(pendingDeleteReminder = null) }
    }

    fun confirmDelete() {
        val target = overlay.value.pendingDeleteReminder ?: return
        overlay.update { it.copy(pendingDeleteReminder = null) }
        viewModelScope.launch {
            safeSuspendRunCatching {
                reminderScheduler.cancel(target.id)
                reminderRepository.deleteReminderById(target.id)
            }.onSuccess {
                overlay.update { it.copy(message = "Reminder deleted.") }
            }.onFailure { throwable ->
                overlay.update { it.copy(message = throwable.toFriendlyMessage("Unable to delete reminder.")) }
            }
        }
    }

    fun sendTestReminder() {
        val sent = sendTestNotificationAction()
        overlay.update {
            it.copy(
                message = if (sent) {
                    "Test reminder sent."
                } else {
                    "Notification permission is required to send reminders."
                }
            )
        }
    }

    fun consumeMessage() {
        overlay.update { it.copy(message = null) }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val helper: NotificationHelper = container.notificationHelper
                RemindersViewModel(
                    reminderRepository = container.compostReminderRepository,
                    userSettingsRepository = container.userSettingsRepository,
                    reminderScheduler = container.reminderScheduler,
                    sendTestNotificationAction = {
                        helper.createNotificationChannel()
                        if (helper.canPostNotifications()) {
                            helper.showReminderNotification(
                                title = "Test compost reminder",
                                message = "Reminders are working! Check moisture and give your pile some air.",
                                notificationId = Constants.DEFAULT_NOTIFICATION_ID
                            )
                            true
                        } else {
                            false
                        }
                    }
                )
            }
        }
    }
}
