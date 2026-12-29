package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.CompostReminderRepository
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.CompostReminderAggregate
import com.homemanagement.composting.model.CompostReminderStatus
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.model.UserSettings
import com.homemanagement.composting.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `create, toggle, global pause, edit and delete keep Room and scheduler in sync`() = runTest {
        val reminderRepo = FakeReminderRepository()
        val settingsRepo = FakeReminderSettingsRepository()
        val scheduler = FakeReminderScheduler()
        var testSentCount = 0

        val vm = RemindersViewModel(
            reminderRepository = reminderRepo,
            userSettingsRepository = settingsRepo,
            reminderScheduler = scheduler,
            sendTestNotificationAction = {
                testSentCount += 1
                true
            },
            nowProvider = { 1_700_000_000_000L },
            zoneId = ZoneId.of("UTC")
        )
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        // Create reminder with invalid frequency -> validation error
        vm.openCreateDialog(ReminderPresetType.MOISTURE)
        vm.onFrequencyChange("0")
        vm.saveReminder()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.frequencyError)
        assertTrue(vm.uiState.value.reminders.isEmpty())

        // Valid save -> persists & schedules once
        vm.onFrequencyChange("3")
        vm.onTimeChanged(10, 30)
        vm.saveReminder()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.reminders.size)
        val saved = vm.uiState.value.reminders.single()
        assertTrue(saved.id in scheduler.scheduledIds)

        // Disable reminder -> cancels schedule
        vm.toggleReminderEnabled(saved, false)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.reminders.single().enabled)
        assertFalse(saved.id in scheduler.scheduledIds)

        // Re-enable -> reschedules
        vm.toggleReminderEnabled(saved, true)
        advanceUntilIdle()
        assertTrue(saved.id in scheduler.scheduledIds)

        // Global toggle off -> cancels all
        vm.setGlobalNotificationsEnabled(false)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.notificationsEnabled)
        assertTrue(scheduler.scheduledIds.isEmpty())

        // Global toggle on -> reschedules enabled reminders
        vm.setGlobalNotificationsEnabled(true)
        advanceUntilIdle()
        assertTrue(saved.id in scheduler.scheduledIds)

        // Edit reminder
        vm.openEditDialog(vm.uiState.value.reminders.single())
        vm.onTitleChange("Evening moisture check")
        vm.onFrequencyChange("4")
        vm.saveReminder()
        advanceUntilIdle()
        assertEquals("Evening moisture check", vm.uiState.value.reminders.single().title)
        assertEquals(4, vm.uiState.value.reminders.single().frequencyDays)

        // Test reminder
        vm.sendTestReminder()
        advanceUntilIdle()
        assertEquals(1, testSentCount)

        // Delete with confirmation
        vm.requestDelete(vm.uiState.value.reminders.single())
        vm.confirmDelete()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.reminders.isEmpty())
        assertTrue(scheduler.scheduledIds.isEmpty())

        job.cancel()
    }

    private class FakeReminderScheduler : ReminderScheduler {
        val scheduledIds = mutableSetOf<Long>()
        override fun schedule(reminder: CompostReminder) {
            if (reminder.enabled) scheduledIds.add(reminder.id) else scheduledIds.remove(reminder.id)
        }
        override fun cancel(reminderId: Long) {
            scheduledIds.remove(reminderId)
        }
        override fun rescheduleAll(reminders: List<CompostReminder>) {
            scheduledIds.clear()
            reminders.filter { it.enabled }.forEach { scheduledIds.add(it.id) }
        }
        override fun cancelAll(reminderIds: Collection<Long>) {
            scheduledIds.removeAll(reminderIds.toSet())
        }
    }

    private class FakeReminderRepository : CompostReminderRepository {
        private val items = MutableStateFlow<List<CompostReminder>>(emptyList())
        private var nextId = 1L

        override fun observeReminders(): Flow<List<CompostReminder>> = items
        override fun observeEnabledReminders(): Flow<List<CompostReminder>> =
            items.map { list -> list.filter { it.enabled } }
        override fun observeUpcomingReminders(nowMillis: Long): Flow<List<CompostReminder>> = items
        override fun observeRemindersForBatch(batchId: Long): Flow<List<CompostReminder>> = items
        override fun observeRemindersByStatus(status: CompostReminderStatus): Flow<List<CompostReminder>> = items
        override suspend fun getReminder(id: Long): CompostReminder? = items.value.firstOrNull { it.id == id }
        override suspend fun addReminder(reminder: CompostReminder): Long {
            val saved = reminder.copy(id = nextId++)
            items.update { it + saved }
            return saved.id
        }
        override suspend fun addReminders(reminders: List<CompostReminder>): List<Long> =
            reminders.map { addReminder(it) }
        override suspend fun updateReminder(reminder: CompostReminder) {
            items.update { list -> list.map { if (it.id == reminder.id) reminder else it } }
        }
        override suspend fun setReminderEnabled(id: Long, enabled: Boolean) {
            items.update { list -> list.map { if (it.id == id) it.copy(enabled = enabled) else it } }
        }
        override suspend fun markReminderTriggered(id: Long, triggeredAtMillis: Long, nextTriggerMillis: Long?) {}
        override suspend fun deleteReminder(reminder: CompostReminder) {
            deleteReminderById(reminder.id)
        }
        override suspend fun deleteReminderById(id: Long) {
            items.update { list -> list.filterNot { it.id == id } }
        }
        override suspend fun clearAllReminders() {
            items.value = emptyList()
        }
        override fun observeAggregate(): Flow<CompostReminderAggregate> =
            MutableStateFlow(CompostReminderAggregate())
        override fun observeActiveCount(): Flow<Int> = items.map { list -> list.count { it.enabled } }
    }

    private class FakeReminderSettingsRepository : UserSettingsRepository {
        private val state = MutableStateFlow(UserSettings(notificationsEnabled = true))
        override val userSettings: Flow<UserSettings> = state
        override suspend fun getSettings(): UserSettings = state.value
        override suspend fun updateThemeMode(themeMode: ThemeMode) {}
        override suspend fun updateNotificationsEnabled(enabled: Boolean) {
            state.update { it.copy(notificationsEnabled = enabled) }
        }
        override suspend fun updateReminderSettings(
            enabled: Boolean,
            frequencyDays: Int,
            hourOfDay: Int,
            minuteOfHour: Int
        ) {}
        override suspend fun updateDefaultCompostingMethod(method: CompostingMethod) {}
        override suspend fun updateMeasurementUnit(unit: MeasurementUnit) {}
        override suspend fun resetToDefaults() {}
    }
}
