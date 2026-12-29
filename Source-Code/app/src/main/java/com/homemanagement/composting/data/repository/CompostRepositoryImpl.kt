package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.CompostBatchDao
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.entity.CompostBatchEntity
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CompostRepositoryImpl(
    private val compostBatchDao: CompostBatchDao
) : CompostRepository {

    override fun observeActiveBatch(): Flow<CompostBatch?> =
        compostBatchDao.observeActiveBatch().map { it?.toDomain() }

    override fun observeCompletedBatches(): Flow<List<CompostBatch>> =
        compostBatchDao.observeCompletedBatches().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeAllBatches(): Flow<List<CompostBatch>> =
        compostBatchDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getActiveBatch(): CompostBatch? =
        compostBatchDao.getActiveBatch()?.toDomain()

    override suspend fun addBatch(batch: CompostBatch): Long =
        compostBatchDao.insert(batch.toEntity())

    override suspend fun updateBatch(batch: CompostBatch) {
        compostBatchDao.update(batch.toEntity())
    }

    override suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage) {
        compostBatchDao.updateStage(batchId, stage.name)
    }

    override suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?) {
        compostBatchDao.updateLastTurnedDate(batchId, dateMillis)
    }

    override suspend fun completeBatch(
        batchId: Long,
        completedDateMillis: Long,
        completedWeightKg: Double
    ) {
        compostBatchDao.completeBatch(batchId, completedDateMillis, completedWeightKg)
    }

    override suspend fun deleteBatch(batchId: Long) {
        compostBatchDao.deleteById(batchId)
    }

    override suspend fun clearAllBatches() {
        compostBatchDao.deleteAll()
    }
}

private fun CompostBatchEntity.toDomain(): CompostBatch = CompostBatch(
    id = id,
    binName = binName,
    binType = CompostBinType.fromStoredValue(binType),
    startDateMillis = startDateMillis,
    capacityKg = capacityKg,
    status = CompostBatchStatus.fromStoredValue(status),
    currentStage = CompostCycleStage.fromStoredValue(currentStage),
    lastTurnedDateMillis = lastTurnedDateMillis,
    completedDateMillis = completedDateMillis,
    completedWeightKg = completedWeightKg,
    createdAtMillis = createdAtMillis
)

private fun CompostBatch.toEntity(): CompostBatchEntity = CompostBatchEntity(
    id = id,
    binName = binName,
    binType = binType.name,
    startDateMillis = startDateMillis,
    capacityKg = capacityKg,
    status = status.name,
    currentStage = currentStage.name,
    lastTurnedDateMillis = lastTurnedDateMillis,
    completedDateMillis = completedDateMillis,
    completedWeightKg = completedWeightKg,
    createdAtMillis = createdAtMillis
)
