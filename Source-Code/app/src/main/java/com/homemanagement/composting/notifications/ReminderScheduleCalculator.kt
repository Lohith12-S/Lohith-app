package com.homemanagement.composting.notifications

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs

/**
 * Pure scheduling, deduplication and ID helpers for local compost reminders.
 */
object ReminderScheduleCalculator {

    private const val MIN_DEDUPE_WINDOW_MILLIS = 60_000L * 30L // 30 minutes safety guard
    private const val WORK_PREFIX = "compost_reminder_"

    fun workName(reminderId: Long): String = "$WORK_PREFIX$reminderId"

    /**
     * Generates a stable, collision-resistant notification ID for each reminder so
     * distinct reminders appear separately while duplicate firings replace cleanly.
     */
    fun notificationId(reminderId: Long): Int =
        2000 + abs((reminderId % 100_000L).toInt())

    /**
     * Computes the next scheduled epoch millis at [hour]:[minute] in [zoneId].
     * If today's time is still in the future relative to [nowMillis], returns today;
     * otherwise rolls forward by [frequencyDays].
     */
    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        frequencyDays: Int,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val safeFrequency = frequencyDays.coerceAtLeast(1).toLong()

        val now = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
        val todayCandidate = ZonedDateTime.of(
            LocalDate.from(now),
            LocalTime.of(safeHour, safeMinute),
            zoneId
        )
        val target = if (todayCandidate.toInstant().toEpochMilli() > nowMillis) {
            todayCandidate
        } else {
            todayCandidate.plusDays(safeFrequency)
        }
        return target.toInstant().toEpochMilli()
    }

    /**
     * Computes non-negative initial delay in milliseconds for WorkManager.
     */
    fun computeInitialDelayMillis(
        nextTriggerMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Long = (nextTriggerMillis - nowMillis).coerceAtLeast(0L)

    /**
     * Prevents duplicate notifications if WorkManager retries or executes close to a
     * previous delivery for the same reminder.
     */
    fun shouldFire(
        lastTriggeredMillis: Long?,
        nowMillis: Long,
        frequencyDays: Int
    ): Boolean {
        if (lastTriggeredMillis == null || lastTriggeredMillis <= 0L) return true
        val elapsed = nowMillis - lastTriggeredMillis
        if (elapsed < 0L) return false
        val halfCycleMillis = (frequencyDays.coerceAtLeast(1).toLong() * 86_400_000L) / 2L
        val guardMillis = minOf(MIN_DEDUPE_WINDOW_MILLIS, halfCycleMillis)
        return elapsed >= guardMillis
    }

    fun formatTime(hour: Int, minute: Int): String {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val period = if (safeHour < 12) "AM" else "PM"
        val hour12 = when {
            safeHour == 0 -> 12
            safeHour > 12 -> safeHour - 12
            else -> safeHour
        }
        return String.format("%d:%02d %s", hour12, safeMinute, period)
    }
}
