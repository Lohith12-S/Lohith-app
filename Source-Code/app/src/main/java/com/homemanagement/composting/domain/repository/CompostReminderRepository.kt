package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.CompostReminderAggregate
import com.homemanagement.composting.model.CompostReminderStatus
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for storing and querying compost reminders.
 */
interface CompostReminderRepository {

    fun observeReminders(): Flow<List<CompostReminder>>

    fun observeEnabledReminders(): Flow<List<CompostReminder>>

    fun observeUpcomingReminders(nowMillis: Long): Flow<List<CompostReminder>>

    fun observeRemindersForBatch(batchId: Long): Flow<List<CompostReminder>>

    fun observeRemindersByStatus(status: CompostReminderStatus): Flow<List<CompostReminder>>

    suspend fun getReminder(id: Long): CompostReminder?

    suspend fun addReminder(reminder: CompostReminder): Long

    suspend fun addReminders(reminders: List<CompostReminder>): List<Long>

    suspend fun updateReminder(reminder: CompostReminder)

    suspend fun setReminderEnabled(id: Long, enabled: Boolean)

    suspend fun markReminderTriggered(
        id: Long,
        triggeredAtMillis: Long,
        nextTriggerMillis: Long?
    )

    suspend fun deleteReminder(reminder: CompostReminder)

    suspend fun deleteReminderById(id: Long)

    suspend fun clearAllReminders()

    fun observeAggregate(): Flow<CompostReminderAggregate>

    fun observeActiveCount(): Flow<Int>
}
