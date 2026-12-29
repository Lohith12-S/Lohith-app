package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostCycleStage
import kotlinx.coroutines.flow.Flow

interface CompostRepository {
    fun observeActiveBatch(): Flow<CompostBatch?>

    fun observeCompletedBatches(): Flow<List<CompostBatch>>

    fun observeAllBatches(): Flow<List<CompostBatch>>

    suspend fun getActiveBatch(): CompostBatch?

    suspend fun addBatch(batch: CompostBatch): Long

    suspend fun updateBatch(batch: CompostBatch)

    suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage)

    suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?)

    suspend fun completeBatch(
        batchId: Long,
        completedDateMillis: Long,
        completedWeightKg: Double
    )

    suspend fun deleteBatch(batchId: Long)

    suspend fun clearAllBatches()
}
