package com.homemanagement.composting.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.homemanagement.composting.model.CompostReminder
import java.util.concurrent.TimeUnit

/**
 * Contract for scheduling and canceling recurring WorkManager compost reminders.
 */
interface ReminderScheduler {
    fun schedule(reminder: CompostReminder)

    fun cancel(reminderId: Long)

    fun rescheduleAll(reminders: List<CompostReminder>)

    fun cancelAll(reminderIds: Collection<Long>)
}

/**
 * WorkManager-backed implementation using unique periodic work names to prevent
 * duplicate scheduled jobs when reminders are updated or toggled.
 */
class WorkManagerReminderScheduler(
    private val context: Context
) : ReminderScheduler {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(context.applicationContext)

    override fun schedule(reminder: CompostReminder) {
        if (reminder.id <= 0L) return
        if (!reminder.enabled) {
            cancel(reminder.id)
            return
        }

        val now = System.currentTimeMillis()
        val nextTrigger = reminder.nextTriggerMillis?.takeIf { it > now }
            ?: ReminderScheduleCalculator.computeNextTriggerMillis(
                hour = reminder.reminderHour,
                minute = reminder.reminderMinute,
                frequencyDays = reminder.frequencyDays,
                nowMillis = now
            )
        val initialDelayMillis = ReminderScheduleCalculator.computeInitialDelayMillis(nextTrigger, now)

        val request = PeriodicWorkRequestBuilder<CompostReminderWorker>(
            repeatInterval = reminder.frequencyDays.coerceAtLeast(1).toLong(),
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(CompostReminderWorker.KEY_REMINDER_ID to reminder.id)
            )
            .addTag(TAG_COMPOST_REMINDERS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            ReminderScheduleCalculator.workName(reminder.id),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    override fun cancel(reminderId: Long) {
        if (reminderId <= 0L) return
        workManager.cancelUniqueWork(ReminderScheduleCalculator.workName(reminderId))
    }

    override fun rescheduleAll(reminders: List<CompostReminder>) {
        reminders.forEach { reminder ->
            if (reminder.enabled) {
                schedule(reminder)
            } else {
                cancel(reminder.id)
            }
        }
    }

    override fun cancelAll(reminderIds: Collection<Long>) {
        reminderIds.forEach(::cancel)
    }

    companion object {
        const val TAG_COMPOST_REMINDERS = "compost_reminders_tag"
    }
}
