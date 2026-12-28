package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityAggregate
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostActivityCategoryAggregate
import com.homemanagement.composting.model.CompostActivityStatus
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for storing and aggregating composting activities.
 */
interface CompostActivityRepository {

    fun observeActivities(): Flow<List<CompostActivity>>

    fun observeActivitiesForBatch(batchId: Long): Flow<List<CompostActivity>>

    fun observeActivitiesByCategory(category: CompostActivityCategory): Flow<List<CompostActivity>>

    fun observeActivitiesByStatus(status: CompostActivityStatus): Flow<List<CompostActivity>>

    fun observeActivitiesInRange(startMillis: Long, endMillis: Long): Flow<List<CompostActivity>>

    suspend fun getActivity(id: Long): CompostActivity?

    suspend fun addActivity(activity: CompostActivity): Long

    suspend fun addActivities(activities: List<CompostActivity>): List<Long>

    suspend fun updateActivity(activity: CompostActivity)

    suspend fun updateActivityStatus(id: Long, status: CompostActivityStatus)

    suspend fun deleteActivity(activity: CompostActivity)

    suspend fun deleteActivityById(id: Long)

    suspend fun deleteActivitiesForBatch(batchId: Long)

    suspend fun clearAllActivities()

    fun observeAggregate(): Flow<CompostActivityAggregate>

    fun observeAggregateInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<CompostActivityAggregate>

    fun observeAggregateByCategory(): Flow<List<CompostActivityCategoryAggregate>>

    fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CompostActivityCategoryAggregate>>

    suspend fun getTotalQuantityInRange(startMillis: Long, endMillis: Long): Double
}
