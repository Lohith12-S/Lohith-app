package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.model.UserSettings
import com.homemanagement.composting.usecase.GetCompostingMethodsGuideUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompostingMethodsViewModelTest {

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
    fun `loads persisted method and falls back when stored method is outside guided four`() = runTest {
        val repo = FakeUserSettingsRepository(UserSettings(defaultCompostingMethod = CompostingMethod.TERRACE))
        val vm = CompostingMethodsViewModel(GetCompostingMethodsGuideUseCase(), repo)
        val collector = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(CompostingMethod.TERRACE, vm.uiState.value.savedMethod)
        assertEquals(CompostingMethod.TERRACE, vm.uiState.value.activeDetailMethod)

        repo.updateDefaultCompostingMethod(CompostingMethod.LANDFILL)
        advanceUntilIdle()
        assertEquals(CompostingMethod.COMPOST_BIN, vm.uiState.value.savedMethod)

        collector.cancel()
    }

    @Test
    fun `inspecting method does not overwrite saved preference until explicitly selected`() = runTest {
        val repo = FakeUserSettingsRepository(UserSettings(defaultCompostingMethod = CompostingMethod.COMPOST_BIN))
        val vm = CompostingMethodsViewModel(GetCompostingMethodsGuideUseCase(), repo)
        val collector = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.inspectMethod(CompostingMethod.VERMICOMPOST)
        advanceUntilIdle()
        assertEquals(CompostingMethod.VERMICOMPOST, vm.uiState.value.activeDetailMethod)
        assertEquals(CompostingMethod.COMPOST_BIN, vm.uiState.value.savedMethod)
        assertEquals(CompostingMethod.COMPOST_BIN, repo.getSettings().defaultCompostingMethod)

        vm.selectPreferredMethod(CompostingMethod.VERMICOMPOST)
        advanceUntilIdle()
        assertEquals(CompostingMethod.VERMICOMPOST, vm.uiState.value.savedMethod)
        assertEquals(CompostingMethod.VERMICOMPOST, repo.getSettings().defaultCompostingMethod)
        assertNotNull(vm.uiState.value.message)

        vm.consumeMessage()
        advanceUntilIdle()
        assertNull(vm.uiState.value.message)

        collector.cancel()
    }

    private class FakeUserSettingsRepository(
        initial: UserSettings = UserSettings()
    ) : UserSettingsRepository {
        private val state = MutableStateFlow(initial)
        override val userSettings: Flow<UserSettings> = state

        override suspend fun getSettings(): UserSettings = state.value

        override suspend fun updateThemeMode(themeMode: ThemeMode) {
            state.update { it.copy(themeMode = themeMode) }
        }

        override suspend fun updateNotificationsEnabled(enabled: Boolean) {
            state.update { it.copy(notificationsEnabled = enabled) }
        }

        override suspend fun updateReminderSettings(
            enabled: Boolean,
            frequencyDays: Int,
            hourOfDay: Int,
            minuteOfHour: Int
        ) {
            state.update {
                it.copy(
                    reminderEnabled = enabled,
                    reminderFrequencyDays = frequencyDays,
                    reminderHour = hourOfDay,
                    reminderMinute = minuteOfHour
                )
            }
        }

        override suspend fun updateDefaultCompostingMethod(method: CompostingMethod) {
            state.update { it.copy(defaultCompostingMethod = method) }
        }

        override suspend fun updateMeasurementUnit(unit: MeasurementUnit) {
            state.update { it.copy(measurementUnit = unit) }
        }

        override suspend fun resetToDefaults() {
            state.value = UserSettings()
        }
    }
}
