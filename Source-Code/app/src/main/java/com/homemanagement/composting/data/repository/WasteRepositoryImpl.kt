package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.WasteEntryDao
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.entity.WasteEntryEntity
import com.homemanagement.composting.model.WasteEntry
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
}

private fun WasteEntryEntity.toDomain(): WasteEntry = WasteEntry(
    id = id,
    wasteType = WasteType.fromStoredValue(wasteType),
    weightKg = weightKg,
    dateMillis = dateMillis,
    notes = notes,
    createdAtMillis = createdAtMillis
)

private fun WasteEntry.toEntity(): WasteEntryEntity = WasteEntryEntity(
    id = id,
    wasteType = wasteType.name,
    weightKg = weightKg,
    dateMillis = dateMillis,
    notes = notes,
    createdAtMillis = createdAtMillis
)
