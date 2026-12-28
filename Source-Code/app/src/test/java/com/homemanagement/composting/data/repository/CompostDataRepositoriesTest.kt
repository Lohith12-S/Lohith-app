package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.CompostActivityDao
import com.homemanagement.composting.dao.CompostReminderDao
import com.homemanagement.composting.entity.CompostActivityEntity
import com.homemanagement.composting.entity.CompostReminderEntity
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityAggregate
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostActivityGroupAggregate
import com.homemanagement.composting.model.CompostActivityMethod
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.CompostReminderAggregate
import com.homemanagement.composting.model.CompostReminderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CompostDataRepositoriesTest {

    @Test
    fun `activity repository supports insert retrieval update status and delete`() = runTest {
        val repository = CompostActivityRepositoryImpl(FakeCompostActivityDao())
        val activityId = repository.addActivity(
            CompostActivity(
                batchId = 7L,
                category = CompostActivityCategory.TURNED_PILE,
                quantityKg = 1.5,
                dateMillis = 1_000L,
                method = CompostActivityMethod.TOOL_ASSISTED,
                notes = "Turned the pile",
                status = CompostActivityStatus.COMPLETED,
                createdAtMillis = 100L,
                updatedAtMillis = 200L
            )
        )

        val loaded = repository.getActivity(activityId)
        assertNotNull(loaded)
        assertEquals(7L, loaded?.batchId)
        assertEquals(CompostActivityCategory.TURNED_PILE, loaded?.category)
        assertEquals(CompostActivityMethod.TOOL_ASSISTED, loaded?.method)
        assertEquals(CompostActivityStatus.COMPLETED, loaded?.status)
        assertEquals("Turned the pile", loaded?.notes)
        assertEquals(1, repository.observeActivities().first().size)
        assertEquals(7L, repository.observeActivitiesForBatch(7L).first().single().batchId)

        repository.updateActivityStatus(activityId, CompostActivityStatus.SKIPPED)
        assertEquals(CompostActivityStatus.SKIPPED, repository.getActivity(activityId)?.status)

        val updated = loaded!!.copy(notes = "Retried later", method = CompostActivityMethod.MANUAL)
        repository.updateActivity(updated)
        val reloaded = repository.getActivity(activityId)
        assertEquals("Retried later", reloaded?.notes)
        assertEquals(CompostActivityMethod.MANUAL, reloaded?.method)

        val deleted = repository.getActivity(activityId)!!
        repository.deleteActivity(deleted)
        assertNull(repository.getActivity(activityId))
        assertTrue(repository.observeActivities().first().isEmpty())
    }

    @Test
    fun `activity repository supports batch insert filtering and batch delete`() = runTest {
        val repository = CompostActivityRepositoryImpl(FakeCompostActivityDao())
        val ids = repository.addActivities(
            listOf(
                CompostActivity(
                    batchId = 3L,
                    category = CompostActivityCategory.ADDED_WASTE,
                    quantityKg = 2.0,
                    dateMillis = 1_000L,
                    status = CompostActivityStatus.COMPLETED
                ),
                CompostActivity(
                    batchId = 4L,
                    category = CompostActivityCategory.HARVESTED,
                    quantityKg = 3.5,
                    dateMillis = 2_000L,
                    status = CompostActivityStatus.COMPLETED
                )
            )
        )

        assertEquals(2, ids.size)
        assertEquals(
            1,
            repository.observeActivitiesByCategory(CompostActivityCategory.ADDED_WASTE).first().size
        )
        assertEquals(
            2,
            repository.observeActivitiesByStatus(CompostActivityStatus.COMPLETED).first().size
        )
        assertEquals(1, repository.observeActivitiesInRange(1_500L, 2_500L).first().size)

        repository.deleteActivitiesForBatch(3L)

        assertNull(repository.getActivity(ids.first()))
        assertEquals(1, repository.observeActivities().first().size)
        repository.clearAllActivities()
        assertTrue(repository.observeActivities().first().isEmpty())
    }

    @Test
    fun `activity repository maps aggregate queries to domain categories`() = runTest {
        val repository = CompostActivityRepositoryImpl(FakeCompostActivityDao())
        repository.addActivities(
            listOf(
                CompostActivity(
                    batchId = 1L,
                    category = CompostActivityCategory.TURNED_PILE,
                    quantityKg = 1.0,
                    dateMillis = 1_000L,
                    status = CompostActivityStatus.COMPLETED
                ),
                CompostActivity(
                    batchId = 1L,
                    category = CompostActivityCategory.TURNED_PILE,
                    quantityKg = 2.0,
                    dateMillis = 2_000L,
                    status = CompostActivityStatus.COMPLETED
                ),
                CompostActivity(
                    batchId = 1L,
                    category = CompostActivityCategory.HARVESTED,
                    quantityKg = 4.0,
                    dateMillis = 3_000L,
                    status = CompostActivityStatus.PLANNED
                )
            )
        )

        val aggregate = repository.observeAggregate().first()
        assertEquals(3, aggregate.activityCount)
        assertEquals(2, aggregate.completedCount)
        assertEquals(7.0, aggregate.totalQuantityKg, 0.0001)

        val rangeAggregate = repository.observeAggregateInRange(1_500L, 3_500L).first()
        assertEquals(2, rangeAggregate.activityCount)
        assertEquals(1, rangeAggregate.completedCount)
        assertEquals(6.0, rangeAggregate.totalQuantityKg, 0.0001)

        val categories = repository.observeAggregateByCategory().first()
        assertEquals(2, categories.size)
        assertEquals(CompostActivityCategory.TURNED_PILE, categories.first().category)
        assertEquals(2, categories.first().activityCount)
        assertEquals(3.0, categories.first().totalQuantityKg, 0.0001)

        val rangeCategories = repository.observeAggregateByCategoryInRange(1_500L, 3_500L).first()
        assertEquals(2, rangeCategories.size)
        assertEquals(6.0, repository.getTotalQuantityInRange(1_500L, 3_500L), 0.0001)
    }

    @Test
    fun `reminder repository persists toggles triggers and aggregates`() = runTest {
        val repository = CompostReminderRepositoryImpl(FakeCompostReminderDao())
        val activeId = repository.addReminder(
            CompostReminder(
                batchId = 9L,
                title = "Turn the pile",
                activityType = CompostActivityCategory.TURNED_PILE,
                frequencyDays = 3,
                reminderHour = 9,
                reminderMinute = 0,
                startDateMillis = 1_000L,
                nextTriggerMillis = 5_000L,
                enabled = true,
                notes = "Check moisture too",
                status = CompostReminderStatus.ACTIVE
            )
        )
        val pausedId = repository.addReminder(
            CompostReminder(
                batchId = 9L,
                title = "Check temperature",
                activityType = CompostActivityCategory.CHECKED_TEMPERATURE,
                frequencyDays = 7,
                reminderHour = 18,
                reminderMinute = 30,
                startDateMillis = 2_000L,
                enabled = false,
                status = CompostReminderStatus.PAUSED
            )
        )

        val loaded = repository.getReminder(activeId)
        assertNotNull(loaded)
        assertEquals("Turn the pile", loaded?.title)
        assertEquals(CompostActivityCategory.TURNED_PILE, loaded?.activityType)
        assertEquals(9L, loaded?.batchId)
        assertEquals("Check moisture too", loaded?.notes)
        assertEquals(listOf(activeId, pausedId), repository.observeReminders().first().map { it.id })
        assertEquals(listOf(activeId), repository.observeEnabledReminders().first().map { it.id })
        assertEquals(listOf(activeId), repository.observeUpcomingReminders(4_000L).first().map { it.id })
        assertTrue(repository.observeUpcomingReminders(6_000L).first().isEmpty())
        assertEquals(2, repository.observeRemindersForBatch(9L).first().size)
        assertEquals(
            1,
            repository.observeRemindersByStatus(CompostReminderStatus.PAUSED).first().size
        )

        repository.setReminderEnabled(activeId, false)
        val disabled = repository.getReminder(activeId)
        assertFalse(disabled!!.enabled)
        assertEquals(CompostReminderStatus.PAUSED, disabled.status)

        repository.setReminderEnabled(activeId, true)
        assertEquals(CompostReminderStatus.ACTIVE, repository.getReminder(activeId)?.status)

        repository.markReminderTriggered(activeId, 6_000L, 7_000L)
        val triggered = repository.getReminder(activeId)
        assertEquals(6_000L, triggered?.lastTriggeredMillis)
        assertEquals(7_000L, triggered?.nextTriggerMillis)

        val aggregate = repository.observeAggregate().first()
        assertEquals(2, aggregate.totalCount)
        assertEquals(1, aggregate.enabledCount)
        assertEquals(1, aggregate.activeCount)
        assertEquals(1, aggregate.pausedCount)
        assertEquals(1, repository.observeActiveCount().first())

        repository.updateReminder(triggered!!.copy(title = "Turn pile again"))
        assertEquals("Turn pile again", repository.getReminder(activeId)?.title)

        repository.deleteReminderById(activeId)
        assertNull(repository.getReminder(activeId))
        assertEquals(1, repository.observeReminders().first().size)
        repository.clearAllReminders()
        assertTrue(repository.observeReminders().first().isEmpty())
    }
}

private class FakeCompostActivityDao : CompostActivityDao {

    private val state = MutableStateFlow<List<CompostActivityEntity>>(emptyList())
    private var nextId = 1L

    private fun ordered(list: List<CompostActivityEntity>): List<CompostActivityEntity> =
        list.sortedWith(
            compareByDescending<CompostActivityEntity> { it.dateMillis }.thenByDescending { it.id }
        )

    override fun observeAll(): Flow<List<CompostActivityEntity>> =
        state.map { ordered(it) }

    override fun observeByBatch(batchId: Long): Flow<List<CompostActivityEntity>> =
        state.map { entities -> ordered(entities.filter { it.batchId == batchId }) }

    override fun observeByCategory(category: String): Flow<List<CompostActivityEntity>> =
        state.map { entities -> ordered(entities.filter { it.category == category }) }

    override fun observeByStatus(status: String): Flow<List<CompostActivityEntity>> =
        state.map { entities -> ordered(entities.filter { it.status == status }) }

    override fun observeInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CompostActivityEntity>> =
        state.map { entities ->
            ordered(entities.filter { it.dateMillis >= startMillis && it.dateMillis < endMillis })
        }

    override suspend fun getById(id: Long): CompostActivityEntity? =
        state.value.firstOrNull { it.id == id }

    override suspend fun insert(entity: CompostActivityEntity): Long {
        val saved = entity.copy(id = nextId++)
        state.value = state.value + saved
        return saved.id
    }

    override suspend fun insertAll(entities: List<CompostActivityEntity>): List<Long> =
        entities.map { insert(it) }

    override suspend fun update(entity: CompostActivityEntity) {
        state.value = state.value.map { if (it.id == entity.id) entity else it }
    }

    override suspend fun updateStatus(id: Long, status: String, updatedAtMillis: Long) {
        state.value = state.value.map { entity ->
            if (entity.id == id) {
                entity.copy(status = status, updatedAtMillis = updatedAtMillis)
            } else {
                entity
            }
        }
    }

    override suspend fun delete(entity: CompostActivityEntity) {
        deleteById(entity.id)
    }

    override suspend fun deleteById(id: Long) {
        state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun deleteByBatch(batchId: Long) {
        state.value = state.value.filterNot { it.batchId == batchId }
    }

    override suspend fun deleteAll() {
        state.value = emptyList()
    }

    private fun aggregate(list: List<CompostActivityEntity>): CompostActivityAggregate =
        CompostActivityAggregate(
            activityCount = list.size,
            completedCount = list.count { it.status == CompostActivityStatus.COMPLETED.name },
            totalQuantityKg = list.sumOf { it.quantityKg ?: 0.0 }
        )

    private fun grouped(
        list: List<CompostActivityEntity>
    ): List<CompostActivityGroupAggregate> =
        list.groupBy { it.category }
            .map { (category, items) ->
                CompostActivityGroupAggregate(
                    category = category,
                    activityCount = items.size,
                    totalQuantityKg = items.sumOf { it.quantityKg ?: 0.0 }
                )
            }
            .sortedWith(
                compareByDescending<CompostActivityGroupAggregate> { it.activityCount }
                    .thenBy { it.category }
            )

    override fun observeAggregate(): Flow<CompostActivityAggregate> =
        state.map { aggregate(it) }

    override fun observeAggregateInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<CompostActivityAggregate> =
        state.map { entities ->
            aggregate(entities.filter { it.dateMillis >= startMillis && it.dateMillis < endMillis })
        }

    override fun observeAggregateByCategory(): Flow<List<CompostActivityGroupAggregate>> =
        state.map { grouped(it) }

    override fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CompostActivityGroupAggregate>> =
        state.map { entities ->
            grouped(entities.filter { it.dateMillis >= startMillis && it.dateMillis < endMillis })
        }

    override suspend fun getTotalQuantityInRange(startMillis: Long, endMillis: Long): Double =
        state.value
            .filter { it.dateMillis >= startMillis && it.dateMillis < endMillis }
            .sumOf { it.quantityKg ?: 0.0 }
}

private class FakeCompostReminderDao : CompostReminderDao {

    private val state = MutableStateFlow<List<CompostReminderEntity>>(emptyList())
    private var nextId = 1L

    private fun ordered(list: List<CompostReminderEntity>): List<CompostReminderEntity> =
        list.sortedWith(
            compareByDescending<CompostReminderEntity> { it.enabled }
                .thenBy { it.nextTriggerMillis ?: it.startDateMillis }
                .thenBy { it.id }
        )

    override fun observeAll(): Flow<List<CompostReminderEntity>> =
        state.map { ordered(it) }

    override fun observeEnabled(): Flow<List<CompostReminderEntity>> =
        state.map { entities -> ordered(entities.filter { it.enabled }) }

    override fun observeUpcoming(nowMillis: Long): Flow<List<CompostReminderEntity>> =
        state.map { entities ->
            entities.filter { entity ->
                entity.enabled &&
                    entity.status == CompostReminderStatus.ACTIVE.name &&
                    entity.nextTriggerMillis != null &&
                    entity.nextTriggerMillis >= nowMillis
            }.sortedWith(compareBy<CompostReminderEntity> { it.nextTriggerMillis }.thenBy { it.id })
        }

    override fun observeByBatch(batchId: Long): Flow<List<CompostReminderEntity>> =
        state.map { entities ->
            entities.filter { it.batchId == batchId }
                .sortedWith(compareBy<CompostReminderEntity> { it.startDateMillis }.thenBy { it.id })
        }

    override fun observeByStatus(status: String): Flow<List<CompostReminderEntity>> =
        state.map { entities ->
            entities.filter { it.status == status }
                .sortedWith(compareBy<CompostReminderEntity> { it.startDateMillis }.thenBy { it.id })
        }

    override suspend fun getById(id: Long): CompostReminderEntity? =
        state.value.firstOrNull { it.id == id }

    override suspend fun insert(entity: CompostReminderEntity): Long {
        val saved = entity.copy(id = nextId++)
        state.value = state.value + saved
        return saved.id
    }

    override suspend fun insertAll(entities: List<CompostReminderEntity>): List<Long> =
        entities.map { insert(it) }

    override suspend fun update(entity: CompostReminderEntity) {
        state.value = state.value.map { if (it.id == entity.id) entity else it }
    }

    override suspend fun setEnabled(
        id: Long,
        enabled: Boolean,
        status: String,
        updatedAtMillis: Long
    ) {
        state.value = state.value.map { entity ->
            if (entity.id == id) {
                entity.copy(enabled = enabled, status = status, updatedAtMillis = updatedAtMillis)
            } else {
                entity
            }
        }
    }

    override suspend fun markTriggered(
        id: Long,
        triggeredAtMillis: Long,
        nextTriggerMillis: Long?,
        updatedAtMillis: Long
    ) {
        state.value = state.value.map { entity ->
            if (entity.id == id) {
                entity.copy(
                    lastTriggeredMillis = triggeredAtMillis,
                    nextTriggerMillis = nextTriggerMillis,
                    updatedAtMillis = updatedAtMillis
                )
            } else {
                entity
            }
        }
    }

    override suspend fun delete(entity: CompostReminderEntity) {
        deleteById(entity.id)
    }

    override suspend fun deleteById(id: Long) {
        state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun deleteAll() {
        state.value = emptyList()
    }

    override fun observeAggregate(): Flow<CompostReminderAggregate> =
        state.map { entities ->
            CompostReminderAggregate(
                totalCount = entities.size,
                enabledCount = entities.count { it.enabled },
                activeCount = entities.count { it.status == CompostReminderStatus.ACTIVE.name },
                pausedCount = entities.count { it.status == CompostReminderStatus.PAUSED.name }
            )
        }

    override fun observeActiveCount(): Flow<Int> =
        state.map { entities ->
            entities.count {
                it.enabled && it.status == CompostReminderStatus.ACTIVE.name
            }
        }
}
