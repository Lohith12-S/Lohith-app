package com.homemanagement.composting.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderScheduleCalculatorTest {

    private val zone: ZoneId = ZoneId.of("UTC")

    @Test
    fun `computeNextTriggerMillis keeps today when time is upcoming and rolls forward when past`() {
        val now = ZonedDateTime.of(LocalDate.of(2026, 12, 29), LocalTime.of(8, 0), zone)
            .toInstant().toEpochMilli()

        // 09:00 today is in the future
        val upcoming = ReminderScheduleCalculator.computeNextTriggerMillis(
            hour = 9,
            minute = 0,
            frequencyDays = 7,
            nowMillis = now,
            zoneId = zone
        )
        val expectedToday = ZonedDateTime.of(LocalDate.of(2026, 12, 29), LocalTime.of(9, 0), zone)
            .toInstant().toEpochMilli()
        assertEquals(expectedToday, upcoming)

        // 07:00 today already passed -> rolls forward by frequencyDays (3)
        val rolled = ReminderScheduleCalculator.computeNextTriggerMillis(
            hour = 7,
            minute = 0,
            frequencyDays = 3,
            nowMillis = now,
            zoneId = zone
        )
        val expectedLater = ZonedDateTime.of(LocalDate.of(2027, 1, 1), LocalTime.of(7, 0), zone)
            .toInstant().toEpochMilli()
        assertEquals(expectedLater, rolled)
    }

    @Test
    fun `shouldFire prevents duplicate notifications inside guard window`() {
        val now = 1_700_000_000_000L
        assertTrue(ReminderScheduleCalculator.shouldFire(null, now, 7))
        assertFalse(ReminderScheduleCalculator.shouldFire(now - 5 * 60_000L, now, 7)) // 5 min ago
        assertTrue(ReminderScheduleCalculator.shouldFire(now - 45 * 60_000L, now, 7)) // 45 min ago
        assertFalse(ReminderScheduleCalculator.shouldFire(now + 10_000L, now, 7)) // clock skew future
    }

    @Test
    fun `notificationId and workName are unique and stable per reminder`() {
        assertEquals(ReminderScheduleCalculator.notificationId(5L), ReminderScheduleCalculator.notificationId(5L))
        assertNotEquals(ReminderScheduleCalculator.notificationId(5L), ReminderScheduleCalculator.notificationId(6L))
        assertEquals("compost_reminder_12", ReminderScheduleCalculator.workName(12L))
        assertEquals("9:05 AM", ReminderScheduleCalculator.formatTime(9, 5))
        assertEquals("12:00 AM", ReminderScheduleCalculator.formatTime(0, 0))
        assertEquals("1:30 PM", ReminderScheduleCalculator.formatTime(13, 30))
    }
}
