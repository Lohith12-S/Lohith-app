package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.CompostActivityDao
import com.homemanagement.composting.domain.repository.CompostActivityRepository
import com.homemanagement.composting.entity.CompostActivityEntity
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityAggregate
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostActivityCategoryAggregate
import com.homemanagement.composting.model.CompostActivityMethod
import com.homemanagement.composting.model.CompostActivityStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CompostActivityRepositoryImpl(
    private val compostActivityDao: CompostActivityDao
) : CompostActivityRepository {

    override fun observeActivities(): Flow<List<CompostActivity>> =
        compostActivityDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeActivitiesForBatch(batchId: Long): Flow<List<CompostActivity>> =
        compostActivityDao.observeByBatch(batchId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeActivitiesByCategory(
        category: CompostActivityCategory
    ): Flow<List<CompostActivity>> =
        compostActivityDao.observeByCategory(category.name).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeActivitiesByStatus(
        status: CompostActivityStatus
    ): Flow<List<CompostActivity>> =
        compostActivityDao.observeByStatus(status.name).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeActivitiesInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CompostActivity>> =
        compostActivityDao.observeInRange(startMillis, endMillis).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getActivity(id: Long): CompostActivity? =
        compostActivityDao.getById(id)?.toDomain()

    override suspend fun addActivity(activity: CompostActivity): Long =
        compostActivityDao.insert(activity.toEntity())

    override suspend fun addActivities(activities: List<CompostActivity>): List<Long> =
        compostActivityDao.insertAll(activities.map { it.toEntity() })

    override suspend fun updateActivity(activity: CompostActivity) {
        compostActivityDao.update(activity.toEntity())
    }

    override suspend fun updateActivityStatus(id: Long, status: CompostActivityStatus) {
        compostActivityDao.updateStatus(
            id = id,
            status = status.name,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun deleteActivity(activity: CompostActivity) {
        compostActivityDao.delete(activity.toEntity())
    }

    override suspend fun deleteActivityById(id: Long) {
        compostActivityDao.deleteById(id)
    }

    override suspend fun deleteActivitiesForBatch(batchId: Long) {
        compostActivityDao.deleteByBatch(batchId)
    }

    override suspend fun clearAllActivities() {
        compostActivityDao.deleteAll()
    }

    override fun observeAggregate(): Flow<CompostActivityAggregate> =
        compostActivityDao.observeAggregate()

    override fun observeAggregateInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<CompostActivityAggregate> =
        compostActivityDao.observeAggregateInRange(startMillis, endMillis)

    override fun observeAggregateByCategory(): Flow<List<CompostActivityCategoryAggregate>> =
        compostActivityDao.observeAggregateByCategory().map { rows ->
            rows.map { row ->
                CompostActivityCategoryAggregate(
                    category = CompostActivityCategory.fromStoredValue(row.category),
                    activityCount = row.activityCount,
                    totalQuantityKg = row.totalQuantityKg
                )
            }
        }

    override fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CompostActivityCategoryAggregate>> =
        compostActivityDao.observeAggregateByCategoryInRange(startMillis, endMillis).map { rows ->
            rows.map { row ->
                CompostActivityCategoryAggregate(
                    category = CompostActivityCategory.fromStoredValue(row.category),
                    activityCount = row.activityCount,
                    totalQuantityKg = row.totalQuantityKg
                )
            }
        }

    override suspend fun getTotalQuantityInRange(
        startMillis: Long,
        endMillis: Long
    ): Double = compostActivityDao.getTotalQuantityInRange(startMillis, endMillis)
}

private fun CompostActivityEntity.toDomain(): CompostActivity = CompostActivity(
    id = id,
    batchId = batchId,
    category = CompostActivityCategory.fromStoredValue(category),
    quantityKg = quantityKg,
    dateMillis = dateMillis,
    method = CompostActivityMethod.fromStoredValue(method),
    notes = notes,
    status = CompostActivityStatus.fromStoredValue(status),
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

private fun CompostActivity.toEntity(): CompostActivityEntity = CompostActivityEntity(
    id = id,
    batchId = batchId,
    category = category.name,
    quantityKg = quantityKg,
    dateMillis = dateMillis,
    method = method.name,
    notes = notes,
    status = status.name,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = if (updatedAtMillis > 0L) updatedAtMillis else createdAtMillis
)
