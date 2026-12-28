package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.UserSettingsDao
import com.homemanagement.composting.entity.UserSettingsEntity
import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserSettingsRepositoryTest {

    @Test
    fun `empty settings table emits complete default preferences`() = runTest {
        val repository = UserSettingsRepositoryImpl(FakeUserSettingsDao())

        val settings = repository.userSettings.first()

        assertEquals(UserSettings(), settings)
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertTrue(settings.notificationsEnabled)
        assertTrue(settings.reminderEnabled)
        assertEquals(3, settings.reminderFrequencyDays)
        assertEquals(9, settings.reminderHour)
        assertEquals(0, settings.reminderMinute)
        assertEquals(CompostingMethod.COMPOST_BIN, settings.defaultCompostingMethod)
        assertEquals(MeasurementUnit.KILOGRAMS, settings.measurementUnit)
        assertEquals(settings, repository.getSettings())
    }

    @Test
    fun `theme and notification updates persist in the singleton row`() = runTest {
        val dao = FakeUserSettingsDao()
        val repository = UserSettingsRepositoryImpl(dao)

        repository.updateThemeMode(ThemeMode.DARK)
        repository.updateNotificationsEnabled(false)

        val stored = dao.getSettings()
        assertEquals(UserSettingsEntity.SINGLETON_ID, stored?.id)
        assertEquals("DARK", stored?.themeMode)
        assertEquals(false, stored?.notificationsEnabled)
        val emitted = repository.userSettings.first()
        assertEquals(ThemeMode.DARK, emitted.themeMode)
        assertFalse(emitted.notificationsEnabled)
    }

    @Test
    fun `reminder settings are validated and persisted`() = runTest {
        val repository = UserSettingsRepositoryImpl(FakeUserSettingsDao())

        repository.updateReminderSettings(
            enabled = false,
            frequencyDays = 7,
            hourOfDay = 18,
            minuteOfHour = 45
        )

        val saved = repository.getSettings()
        assertFalse(saved.reminderEnabled)
        assertEquals(7, saved.reminderFrequencyDays)
        assertEquals(18, saved.reminderHour)
        assertEquals(45, saved.reminderMinute)

        assertTrue(
            runCatching { repository.updateReminderSettings(true, 0, 9, 0) }.isFailure
        )
        assertTrue(
            runCatching { repository.updateReminderSettings(true, 91, 9, 0) }.isFailure
        )
        assertTrue(
            runCatching { repository.updateReminderSettings(true, 3, 24, 0) }.isFailure
        )
        assertTrue(
            runCatching { repository.updateReminderSettings(true, 3, 9, 60) }.isFailure
        )
        assertEquals(7, repository.getSettings().reminderFrequencyDays)
    }

    @Test
    fun `default method measurement unit and reset preferences persist`() = runTest {
        val repository = UserSettingsRepositoryImpl(FakeUserSettingsDao())

        repository.updateDefaultCompostingMethod(CompostingMethod.VERMICOMPOST)
        repository.updateMeasurementUnit(MeasurementUnit.POUNDS)
        repository.updateThemeMode(ThemeMode.LIGHT)

        val updated = repository.getSettings()
        assertEquals(CompostingMethod.VERMICOMPOST, updated.defaultCompostingMethod)
        assertEquals(MeasurementUnit.POUNDS, updated.measurementUnit)
        assertEquals(ThemeMode.LIGHT, updated.themeMode)
        assertTrue(updated.updatedAtMillis > 0L)

        repository.resetToDefaults()

        val reset = repository.getSettings()
        assertEquals(UserSettings(), reset.copy(updatedAtMillis = 0L))
        assertTrue(reset.updatedAtMillis > 0L)
    }

    @Test
    fun `room settings adapter maps app settings and forwards updates`() = runTest {
        val userRepository = UserSettingsRepositoryImpl(FakeUserSettingsDao())
        val adapter = RoomSettingsRepository(userRepository)

        assertEquals(AppSettings(), adapter.settings.first())

        adapter.setThemeMode(ThemeMode.DARK)
        adapter.setNotificationsEnabled(false)

        assertEquals(
            AppSettings(themeMode = ThemeMode.DARK, notificationsEnabled = false),
            adapter.settings.first()
        )
        assertEquals(ThemeMode.DARK, userRepository.getSettings().themeMode)
        assertFalse(userRepository.getSettings().notificationsEnabled)
    }
}

private class FakeUserSettingsDao(
    initial: UserSettingsEntity? = null
) : UserSettingsDao {

    private val state = MutableStateFlow(initial)

    override fun observeSettings(): Flow<UserSettingsEntity?> = state

    override suspend fun getSettings(): UserSettingsEntity? = state.value

    override suspend fun upsert(settings: UserSettingsEntity) {
        state.value = settings
    }

    override suspend fun update(settings: UserSettingsEntity) {
        state.value = settings
    }

    override suspend fun delete() {
        state.value = null
    }

    override suspend fun deleteAll() {
        state.value = null
    }
}
