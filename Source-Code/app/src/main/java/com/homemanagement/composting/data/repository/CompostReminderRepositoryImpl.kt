package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.CompostReminderDao
import com.homemanagement.composting.domain.repository.CompostReminderRepository
import com.homemanagement.composting.entity.CompostReminderEntity
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.CompostReminderAggregate
import com.homemanagement.composting.model.CompostReminderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CompostReminderRepositoryImpl(
    private val compostReminderDao: CompostReminderDao
) : CompostReminderRepository {

    override fun observeReminders(): Flow<List<CompostReminder>> =
        compostReminderDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeEnabledReminders(): Flow<List<CompostReminder>> =
        compostReminderDao.observeEnabled().map { entities -> entities.map { it.toDomain() } }

    override fun observeUpcomingReminders(nowMillis: Long): Flow<List<CompostReminder>> =
        compostReminderDao.observeUpcoming(nowMillis).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeRemindersForBatch(batchId: Long): Flow<List<CompostReminder>> =
        compostReminderDao.observeByBatch(batchId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeRemindersByStatus(
        status: CompostReminderStatus
    ): Flow<List<CompostReminder>> =
        compostReminderDao.observeByStatus(status.name).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getReminder(id: Long): CompostReminder? =
        compostReminderDao.getById(id)?.toDomain()

    override suspend fun addReminder(reminder: CompostReminder): Long =
        compostReminderDao.insert(reminder.toEntity())

    override suspend fun addReminders(reminders: List<CompostReminder>): List<Long> =
        compostReminderDao.insertAll(reminders.map { it.toEntity() })

    override suspend fun updateReminder(reminder: CompostReminder) {
        compostReminderDao.update(reminder.toEntity())
    }

    override suspend fun setReminderEnabled(id: Long, enabled: Boolean) {
        compostReminderDao.setEnabled(
            id = id,
            enabled = enabled,
            status = if (enabled) {
                CompostReminderStatus.ACTIVE.name
            } else {
                CompostReminderStatus.PAUSED.name
            },
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun markReminderTriggered(
        id: Long,
        triggeredAtMillis: Long,
        nextTriggerMillis: Long?
    ) {
        compostReminderDao.markTriggered(
            id = id,
            triggeredAtMillis = triggeredAtMillis,
            nextTriggerMillis = nextTriggerMillis,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun deleteReminder(reminder: CompostReminder) {
        compostReminderDao.delete(reminder.toEntity())
    }

    override suspend fun deleteReminderById(id: Long) {
        compostReminderDao.deleteById(id)
    }

    override suspend fun clearAllReminders() {
        compostReminderDao.deleteAll()
    }

    override fun observeAggregate(): Flow<CompostReminderAggregate> =
        compostReminderDao.observeAggregate()

    override fun observeActiveCount(): Flow<Int> =
        compostReminderDao.observeActiveCount()
}

private fun CompostReminderEntity.toDomain(): CompostReminder = CompostReminder(
    id = id,
    batchId = batchId,
    title = title,
    activityType = CompostActivityCategory.fromStoredValue(activityType),
    frequencyDays = frequencyDays,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    startDateMillis = startDateMillis,
    nextTriggerMillis = nextTriggerMillis,
    lastTriggeredMillis = lastTriggeredMillis,
    enabled = enabled,
    notes = notes,
    status = CompostReminderStatus.fromStoredValue(status),
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

private fun CompostReminder.toEntity(): CompostReminderEntity = CompostReminderEntity(
    id = id,
    batchId = batchId,
    title = title,
    activityType = activityType.name,
    frequencyDays = frequencyDays,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    startDateMillis = startDateMillis,
    nextTriggerMillis = nextTriggerMillis,
    lastTriggeredMillis = lastTriggeredMillis,
    enabled = enabled,
    notes = notes,
    status = status.name,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = if (updatedAtMillis > 0L) updatedAtMillis else createdAtMillis
)
