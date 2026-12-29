package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.WasteEntryDao
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.entity.WasteEntryEntity
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteAggregate
import com.homemanagement.composting.model.WasteCategoryAggregate
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteMethodAggregate
import com.homemanagement.composting.model.WasteStatusAggregate
import com.homemanagement.composting.model.WasteType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WasteRepositoryImpl(
    private val wasteEntryDao: WasteEntryDao
) : WasteRepository {

    override fun observeEntries(): Flow<List<WasteEntry>> =
        wasteEntryDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getEntry(id: Long): WasteEntry? =
        wasteEntryDao.getById(id)?.toDomain()

    override suspend fun addEntry(entry: WasteEntry): Long =
        wasteEntryDao.insert(entry.toEntity())

    override suspend fun updateEntry(entry: WasteEntry) {
        wasteEntryDao.update(entry.toEntity())
    }

    override suspend fun deleteEntry(entry: WasteEntry) {
        wasteEntryDao.delete(entry.toEntity())
    }

    override suspend fun deleteEntryById(id: Long) {
        wasteEntryDao.deleteById(id)
    }

    override suspend fun clearAllEntries() {
        wasteEntryDao.deleteAll()
    }

    override fun observeAggregate(): Flow<WasteAggregate> =
        wasteEntryDao.observeAggregate()

    override fun observeLatestEntry(): Flow<WasteEntry?> =
        wasteEntryDao.observeLatest().map { it?.toDomain() }

    override fun observeAggregateByCategory(): Flow<List<WasteCategoryAggregate>> =
        wasteEntryDao.observeAggregateByCategory().map { rows ->
            rows.map { row ->
                WasteCategoryAggregate(
                    wasteType = WasteType.fromStoredValue(row.category),
                    entryCount = row.entryCount,
                    totalWeightKg = row.totalWeightKg,
                    averageWeightKg = row.averageWeightKg
                )
            }
        }

    override fun observeAggregateByStatus(): Flow<List<WasteStatusAggregate>> =
        wasteEntryDao.observeAggregateByStatus().map { rows ->
            rows.map { row ->
                WasteStatusAggregate(
                    status = WasteEntryStatus.fromStoredValue(row.category),
                    entryCount = row.entryCount,
                    totalWeightKg = row.totalWeightKg,
                    averageWeightKg = row.averageWeightKg
                )
            }
        }

    override fun observeAggregateInRange(startMillis: Long, endMillis: Long): Flow<WasteAggregate> =
        wasteEntryDao.observeAggregateInRange(startMillis, endMillis)

    override fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteCategoryAggregate>> =
        wasteEntryDao.observeAggregateByCategoryInRange(startMillis, endMillis).map { rows ->
            rows.map { row ->
                WasteCategoryAggregate(
                    wasteType = WasteType.fromStoredValue(row.category),
                    entryCount = row.entryCount,
                    totalWeightKg = row.totalWeightKg,
                    averageWeightKg = row.averageWeightKg
                )
            }
        }

    override fun observeAggregateByMethod(): Flow<List<WasteMethodAggregate>> =
        wasteEntryDao.observeAggregateByMethod().map { rows ->
            rows.map { row ->
                WasteMethodAggregate(
                    method = CompostingMethod.fromStoredValue(row.category),
                    entryCount = row.entryCount,
                    totalWeightKg = row.totalWeightKg,
                    averageWeightKg = row.averageWeightKg
                )
            }
        }

    override fun observeAggregateByMethodInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteMethodAggregate>> =
        wasteEntryDao.observeAggregateByMethodInRange(startMillis, endMillis).map { rows ->
            rows.map { row ->
                WasteMethodAggregate(
                    method = CompostingMethod.fromStoredValue(row.category),
                    entryCount = row.entryCount,
                    totalWeightKg = row.totalWeightKg,
                    averageWeightKg = row.averageWeightKg
                )
            }
        }

    override fun observeAggregateByStatusInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteStatusAggregate>> =
        wasteEntryDao.observeAggregateByStatusInRange(startMillis, endMillis).map { rows ->
            rows.map { row ->
                WasteStatusAggregate(
                    status = WasteEntryStatus.fromStoredValue(row.category),
                    entryCount = row.entryCount,
                    totalWeightKg = row.totalWeightKg,
                    averageWeightKg = row.averageWeightKg
                )
            }
        }

    override fun observeEntriesByCategory(wasteType: WasteType): Flow<List<WasteEntry>> =
        wasteEntryDao.observeByCategory(wasteType.name)
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeEntriesByStatus(status: WasteEntryStatus): Flow<List<WasteEntry>> =
        wasteEntryDao.observeByStatus(status.name)
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeCompostedWeight(): Flow<Double> =
        wasteEntryDao.observeTotalWeightByStatus(WasteEntryStatus.COMPOSTED.name)

    override suspend fun getTotalWeightInRange(startMillis: Long, endMillis: Long): Double =
        wasteEntryDao.getTotalWeightInRange(startMillis, endMillis)

    override suspend fun updateEntryStatus(id: Long, status: WasteEntryStatus) {
        wasteEntryDao.updateStatus(
            id = id,
            status = status.name,
            updatedAtMillis = System.currentTimeMillis()
        )
    }
}

private fun WasteEntryEntity.toDomain(): WasteEntry = WasteEntry(
    id = id,
    wasteType = WasteType.fromStoredValue(wasteType),
    weightKg = weightKg,
    dateMillis = dateMillis,
    notes = notes,
    createdAtMillis = createdAtMillis,
    compostingMethod = CompostingMethod.fromStoredValue(compostingMethod),
    status = WasteEntryStatus.fromStoredValue(status),
    updatedAtMillis = updatedAtMillis
)

private fun WasteEntry.toEntity(): WasteEntryEntity = WasteEntryEntity(
    id = id,
    wasteType = wasteType.name,
    weightKg = weightKg,
    dateMillis = dateMillis,
    notes = notes,
    createdAtMillis = createdAtMillis,
    compostingMethod = compostingMethod.name,
    status = status.name,
    updatedAtMillis = if (updatedAtMillis > 0L) updatedAtMillis else createdAtMillis
)
