package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.CompostActivityRepository
import com.homemanagement.composting.domain.repository.CompostReminderRepository
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.domain.repository.FavoriteTipsRepository
import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.domain.repository.SetupChecklistRepository
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityAggregate
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostActivityCategoryAggregate
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.CompostReminderAggregate
import com.homemanagement.composting.model.CompostReminderStatus
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.model.UserSettings
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.notifications.ReminderScheduler
import com.homemanagement.composting.usecase.ClearWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetAppSettingsUseCase
import com.homemanagement.composting.usecase.SetNotificationsEnabledUseCase
import com.homemanagement.composting.usecase.SetThemeModeUseCase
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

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
    fun `updates composting method and unit preferences`() = runTest {
        val userSettingsRepo = FakeFullUserSettingsRepository()
        val settingsRepo = FakeAppSettingsRepository(userSettingsRepo)
        val vm = SettingsViewModel(
            getAppSettings = GetAppSettingsUseCase(settingsRepo),
            userSettingsRepository = userSettingsRepo,
            setThemeMode = SetThemeModeUseCase(settingsRepo),
            setNotificationsEnabled = SetNotificationsEnabledUseCase(settingsRepo),
            clearWasteEntries = ClearWasteEntriesUseCase(FakeFullWasteRepository())
        )
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.onDefaultMethodSelected(CompostingMethod.VERMICOMPOST)
        vm.onMeasurementUnitSelected(MeasurementUnit.POUNDS)
        advanceUntilIdle()

        assertEquals(CompostingMethod.VERMICOMPOST, vm.uiState.value.selectedMethod)
        assertEquals(MeasurementUnit.POUNDS, vm.uiState.value.measurementUnit)

        job.cancel()
    }

    @Test
    fun `resetAllAppData clears every repository, cancels reminders and restores defaults`() = runTest {
        val userSettingsRepo = FakeFullUserSettingsRepository(
            UserSettings(
                themeMode = ThemeMode.DARK,
                notificationsEnabled = false,
                defaultCompostingMethod = CompostingMethod.TERRACE,
                measurementUnit = MeasurementUnit.POUNDS
            )
        )
        val settingsRepo = FakeAppSettingsRepository(userSettingsRepo)
        val wasteRepo = FakeFullWasteRepository(listOf(WasteEntry(id = 1L, weightKg = 2.0)))
        val compostRepo = FakeFullCompostRepository(listOf(CompostBatch(id = 1L, binName = "Bin")))
        val activityRepo = FakeFullActivityRepository(listOf(CompostActivity(id = 1L)))
        val reminderRepo = FakeFullReminderRepository(listOf(CompostReminder(id = 7L, title = "Turn")))
        val checklistRepo = FakeFullChecklistRepository(setOf("step_1"))
        val favoritesRepo = FakeFullFavoritesRepository(setOf("tip_1"))
        val scheduler = FakeFullScheduler()

        val vm = SettingsViewModel(
            getAppSettings = GetAppSettingsUseCase(settingsRepo),
            userSettingsRepository = userSettingsRepo,
            setThemeMode = SetThemeModeUseCase(settingsRepo),
            setNotificationsEnabled = SetNotificationsEnabledUseCase(settingsRepo),
            clearWasteEntries = ClearWasteEntriesUseCase(wasteRepo),
            compostRepository = compostRepo,
            activityRepository = activityRepo,
            reminderRepository = reminderRepo,
            setupChecklistRepository = checklistRepo,
            favoriteTipsRepository = favoritesRepo,
            reminderScheduler = scheduler
        )
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.resetAllAppData()
        advanceUntilIdle()

        assertEquals(listOf(7L), scheduler.cancelledIds)
        assertTrue(wasteRepo.items.value.isEmpty())
        assertTrue(compostRepo.items.value.isEmpty())
        assertTrue(activityRepo.items.value.isEmpty())
        assertTrue(reminderRepo.items.value.isEmpty())
        assertTrue(checklistRepo.ids.value.isEmpty())
        assertTrue(favoritesRepo.ids.value.isEmpty())
        assertEquals(ThemeMode.SYSTEM, userSettingsRepo.state.value.themeMode)
        assertEquals(CompostingMethod.COMPOST_BIN, userSettingsRepo.state.value.defaultCompostingMethod)
        assertEquals(MeasurementUnit.KILOGRAMS, userSettingsRepo.state.value.measurementUnit)

        job.cancel()
    }

    private class FakeFullUserSettingsRepository(
        initial: UserSettings = UserSettings()
    ) : UserSettingsRepository {
        val state = MutableStateFlow(initial)
        override val userSettings: Flow<UserSettings> = state
        override suspend fun getSettings(): UserSettings = state.value
        override suspend fun updateThemeMode(themeMode: ThemeMode) = state.update { it.copy(themeMode = themeMode) }
        override suspend fun updateNotificationsEnabled(enabled: Boolean) = state.update { it.copy(notificationsEnabled = enabled) }
        override suspend fun updateReminderSettings(enabled: Boolean, frequencyDays: Int, hourOfDay: Int, minuteOfHour: Int) {}
        override suspend fun updateDefaultCompostingMethod(method: CompostingMethod) = state.update { it.copy(defaultCompostingMethod = method) }
        override suspend fun updateMeasurementUnit(unit: MeasurementUnit) = state.update { it.copy(measurementUnit = unit) }
        override suspend fun resetToDefaults() {
            state.value = UserSettings()
        }
    }

    private class FakeAppSettingsRepository(
        private val userSettingsRepo: FakeFullUserSettingsRepository
    ) : SettingsRepository {
        override val settings: Flow<AppSettings> = userSettingsRepo.userSettings.map { it.toAppSettings() }
        override suspend fun setThemeMode(themeMode: ThemeMode) = userSettingsRepo.updateThemeMode(themeMode)
        override suspend fun setNotificationsEnabled(enabled: Boolean) = userSettingsRepo.updateNotificationsEnabled(enabled)
    }

    private class FakeFullWasteRepository(initial: List<WasteEntry> = emptyList()) : WasteRepository {
        val items = MutableStateFlow(initial)
        override fun observeEntries(): Flow<List<WasteEntry>> = items
        override suspend fun getEntry(id: Long): WasteEntry? = null
        override suspend fun addEntry(entry: WasteEntry): Long = 0L
        override suspend fun updateEntry(entry: WasteEntry) {}
        override suspend fun deleteEntry(entry: WasteEntry) {}
        override suspend fun deleteEntryById(id: Long) {}
        override suspend fun clearAllEntries() {
            items.value = emptyList()
        }
    }

    private class FakeFullCompostRepository(initial: List<CompostBatch> = emptyList()) : CompostRepository {
        val items = MutableStateFlow(initial)
        override fun observeActiveBatch(): Flow<CompostBatch?> = items.map { it.firstOrNull() }
        override fun observeCompletedBatches(): Flow<List<CompostBatch>> = MutableStateFlow(emptyList())
        override fun observeAllBatches(): Flow<List<CompostBatch>> = items
        override suspend fun getActiveBatch(): CompostBatch? = items.value.firstOrNull()
        override suspend fun addBatch(batch: CompostBatch): Long = 0L
        override suspend fun updateBatch(batch: CompostBatch) {}
        override suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage) {}
        override suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?) {}
        override suspend fun completeBatch(batchId: Long, completedDateMillis: Long, completedWeightKg: Double) {}
        override suspend fun deleteBatch(batchId: Long) {}
        override suspend fun clearAllBatches() {
            items.value = emptyList()
        }
    }

    private class FakeFullActivityRepository(initial: List<CompostActivity> = emptyList()) : CompostActivityRepository {
        val items = MutableStateFlow(initial)
        override fun observeActivities(): Flow<List<CompostActivity>> = items
        override fun observeActivitiesForBatch(batchId: Long): Flow<List<CompostActivity>> = items
        override fun observeActivitiesByCategory(category: CompostActivityCategory): Flow<List<CompostActivity>> = items
        override fun observeActivitiesByStatus(status: CompostActivityStatus): Flow<List<CompostActivity>> = items
        override fun observeActivitiesInRange(startMillis: Long, endMillis: Long): Flow<List<CompostActivity>> = items
        override suspend fun getActivity(id: Long): CompostActivity? = null
        override suspend fun addActivity(activity: CompostActivity): Long = 0L
        override suspend fun addActivities(activities: List<CompostActivity>): List<Long> = emptyList()
        override suspend fun updateActivity(activity: CompostActivity) {}
        override suspend fun updateActivityStatus(id: Long, status: CompostActivityStatus) {}
        override suspend fun deleteActivity(activity: CompostActivity) {}
        override suspend fun deleteActivityById(id: Long) {}
        override suspend fun deleteActivitiesForBatch(batchId: Long) {}
        override suspend fun clearAllActivities() {
            items.value = emptyList()
        }
        override fun observeAggregate(): Flow<CompostActivityAggregate> = MutableStateFlow(CompostActivityAggregate())
        override fun observeAggregateInRange(startMillis: Long, endMillis: Long): Flow<CompostActivityAggregate> = MutableStateFlow(CompostActivityAggregate())
        override fun observeAggregateByCategory(): Flow<List<CompostActivityCategoryAggregate>> = MutableStateFlow(emptyList())
        override fun observeAggregateByCategoryInRange(startMillis: Long, endMillis: Long): Flow<List<CompostActivityCategoryAggregate>> = MutableStateFlow(emptyList())
        override suspend fun getTotalQuantityInRange(startMillis: Long, endMillis: Long): Double = 0.0
    }

    private class FakeFullReminderRepository(initial: List<CompostReminder> = emptyList()) : CompostReminderRepository {
        val items = MutableStateFlow(initial)
        override fun observeReminders(): Flow<List<CompostReminder>> = items
        override fun observeEnabledReminders(): Flow<List<CompostReminder>> = items
        override fun observeUpcomingReminders(nowMillis: Long): Flow<List<CompostReminder>> = items
        override fun observeRemindersForBatch(batchId: Long): Flow<List<CompostReminder>> = items
        override fun observeRemindersByStatus(status: CompostReminderStatus): Flow<List<CompostReminder>> = items
        override suspend fun getReminder(id: Long): CompostReminder? = null
        override suspend fun addReminder(reminder: CompostReminder): Long = 0L
        override suspend fun addReminders(reminders: List<CompostReminder>): List<Long> = emptyList()
        override suspend fun updateReminder(reminder: CompostReminder) {}
        override suspend fun setReminderEnabled(id: Long, enabled: Boolean) {}
        override suspend fun markReminderTriggered(id: Long, triggeredAtMillis: Long, nextTriggerMillis: Long?) {}
        override suspend fun deleteReminder(reminder: CompostReminder) {}
        override suspend fun deleteReminderById(id: Long) {}
        override suspend fun clearAllReminders() {
            items.value = emptyList()
        }
        override fun observeAggregate(): Flow<CompostReminderAggregate> = MutableStateFlow(CompostReminderAggregate())
        override fun observeActiveCount(): Flow<Int> = MutableStateFlow(0)
    }

    private class FakeFullChecklistRepository(initial: Set<String> = emptySet()) : SetupChecklistRepository {
        val ids = MutableStateFlow(initial)
        override val checkedItemIds: Flow<Set<String>> = ids
        override suspend fun toggleItem(itemId: String) {}
        override suspend fun setStepCompleted(itemIds: Collection<String>, completed: Boolean) {}
        override suspend fun resetAll() {
            ids.value = emptySet()
        }
    }

    private class FakeFullFavoritesRepository(initial: Set<String> = emptySet()) : FavoriteTipsRepository {
        val ids = MutableStateFlow(initial)
        override val favoriteTipIds: Flow<Set<String>> = ids
        override suspend fun toggleFavorite(tipId: String) {}
        override suspend fun clearAll() {
            ids.value = emptySet()
        }
    }

    private class FakeFullScheduler : ReminderScheduler {
        val cancelledIds = mutableListOf<Long>()
        override fun schedule(reminder: CompostReminder) {}
        override fun cancel(reminderId: Long) {
            cancelledIds.add(reminderId)
        }
        override fun rescheduleAll(reminders: List<CompostReminder>) {}
        override fun cancelAll(reminderIds: Collection<Long>) {
            cancelledIds.addAll(reminderIds)
        }
    }
}
