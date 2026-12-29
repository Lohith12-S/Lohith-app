package com.homemanagement.composting.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.homemanagement.composting.HomeManagementApplication
import kotlinx.coroutines.CancellationException

/**
 * WorkManager worker that posts a local compost reminder notification if enabled,
 * respecting global settings, runtime permission, duplicate-delivery guards, and
 * retryable database error handling.
 */
class CompostReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getLong(KEY_REMINDER_ID, -1L)
        if (reminderId <= 0L) return Result.success()

        val app = applicationContext as? HomeManagementApplication ?: return Result.success()
        val container = app.appContainer

        return try {
            val settings = container.userSettingsRepository.getSettings()
            if (!settings.notificationsEnabled) return Result.success()

            val reminder = container.compostReminderRepository.getReminder(reminderId)
                ?: return Result.success()
            if (!reminder.enabled) return Result.success()

            val now = System.currentTimeMillis()
            if (!ReminderScheduleCalculator.shouldFire(reminder.lastTriggeredMillis, now, reminder.frequencyDays)) {
                return Result.success()
            }

            val helper = container.notificationHelper
            helper.createNotificationChannel()
            if (helper.canPostNotifications()) {
                val message = reminder.notes.trim().ifBlank {
                    "Scheduled ${reminder.activityType.displayName.lowercase()} reminder for your compost."
                }
                helper.showReminderNotification(
                    title = reminder.title.ifBlank { reminder.activityType.displayName },
                    message = message,
                    notificationId = ReminderScheduleCalculator.notificationId(reminder.id)
                )
            }

            val nextTrigger = ReminderScheduleCalculator.computeNextTriggerMillis(
                hour = reminder.reminderHour,
                minute = reminder.reminderMinute,
                frequencyDays = reminder.frequencyDays,
                nowMillis = now + 60_000L
            )
            container.compostReminderRepository.markReminderTriggered(
                id = reminder.id,
                triggeredAtMillis = now,
                nextTriggerMillis = nextTrigger
            )
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
        private const val MAX_RETRY_ATTEMPTS = 3
    }
}
