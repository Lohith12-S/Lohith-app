package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.WasteEntry
import kotlinx.coroutines.flow.Flow

/**
 * Domain-facing contract for waste entry storage.
 * Implementations live in the data layer.
 */
interface WasteRepository {
    fun observeEntries(): Flow<List<WasteEntry>>

    suspend fun getEntry(id: Long): WasteEntry?

    suspend fun addEntry(entry: WasteEntry): Long

    suspend fun updateEntry(entry: WasteEntry)

    suspend fun deleteEntry(entry: WasteEntry)

    suspend fun deleteEntryById(id: Long)

    suspend fun clearAllEntries()
}
