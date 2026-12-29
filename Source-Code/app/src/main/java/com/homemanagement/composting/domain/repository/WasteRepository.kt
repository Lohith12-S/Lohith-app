package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteAggregate
import com.homemanagement.composting.model.WasteCategoryAggregate
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteMethodAggregate
import com.homemanagement.composting.model.WasteStatusAggregate
import com.homemanagement.composting.model.WasteType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Domain-facing contract for waste entry storage.
 *
 * Aggregate methods have in-memory fallbacks so tests and alternate storage
 * implementations stay lightweight; [com.homemanagement.composting.data.repository.WasteRepositoryImpl]
 * overrides them with Room SQL aggregate queries.
 */
interface WasteRepository {
    fun observeEntries(): Flow<List<WasteEntry>>

    suspend fun getEntry(id: Long): WasteEntry?

    suspend fun addEntry(entry: WasteEntry): Long

    suspend fun updateEntry(entry: WasteEntry)

    suspend fun deleteEntry(entry: WasteEntry)

    suspend fun deleteEntryById(id: Long)

    suspend fun clearAllEntries()

    fun observeAggregate(): Flow<WasteAggregate> = observeEntries().map { entries ->
        val totalWeight = entries.sumOf { it.weightKg }
        WasteAggregate(
            entryCount = entries.size,
            totalWeightKg = totalWeight,
            averageWeightKg = if (entries.isEmpty()) 0.0 else totalWeight / entries.size,
            minWeightKg = entries.minOfOrNull { it.weightKg } ?: 0.0,
            maxWeightKg = entries.maxOfOrNull { it.weightKg } ?: 0.0
        )
    }

    fun observeLatestEntry(): Flow<WasteEntry?> = observeEntries().map { entries ->
        entries.maxWithOrNull(
            compareBy<WasteEntry> { it.dateMillis }.thenBy { it.id }
        )
    }

    fun observeAggregateByCategory(): Flow<List<WasteCategoryAggregate>> =
        observeEntries().map { entries ->
            entries.groupBy { it.wasteType }
                .map { (wasteType, typeEntries) ->
                    val totalWeight = typeEntries.sumOf { it.weightKg }
                    WasteCategoryAggregate(
                        wasteType = wasteType,
                        entryCount = typeEntries.size,
                        totalWeightKg = totalWeight,
                        averageWeightKg = if (typeEntries.isEmpty()) {
                            0.0
                        } else {
                            totalWeight / typeEntries.size
                        }
                    )
                }
                .sortedWith(
                    compareByDescending<WasteCategoryAggregate> { it.totalWeightKg }
                        .thenBy { it.wasteType.name }
                )
        }

    fun observeAggregateByStatus(): Flow<List<WasteStatusAggregate>> =
        observeEntries().map { entries ->
            entries.groupBy { it.status }
                .map { (status, statusEntries) ->
                    val totalWeight = statusEntries.sumOf { it.weightKg }
                    WasteStatusAggregate(
                        status = status,
                        entryCount = statusEntries.size,
                        totalWeightKg = totalWeight,
                        averageWeightKg = if (statusEntries.isEmpty()) {
                            0.0
                        } else {
                            totalWeight / statusEntries.size
                        }
                    )
                }
                .sortedWith(
                    compareByDescending<WasteStatusAggregate> { it.totalWeightKg }
                        .thenBy { it.status.name }
                )
        }

    fun observeAggregateInRange(startMillis: Long, endMillis: Long): Flow<WasteAggregate> =
        observeEntries().map { entries ->
            val scoped = entries.filter {
                it.dateMillis >= startMillis && it.dateMillis < endMillis &&
                    it.status != WasteEntryStatus.ARCHIVED
            }
            val totalWeight = scoped.sumOf { it.weightKg }
            WasteAggregate(
                entryCount = scoped.size,
                totalWeightKg = totalWeight,
                averageWeightKg = if (scoped.isEmpty()) 0.0 else totalWeight / scoped.size,
                minWeightKg = scoped.minOfOrNull { it.weightKg } ?: 0.0,
                maxWeightKg = scoped.maxOfOrNull { it.weightKg } ?: 0.0
            )
        }

    fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteCategoryAggregate>> =
        observeEntries().map { entries ->
            entries.filter {
                it.dateMillis >= startMillis && it.dateMillis < endMillis &&
                    it.status != WasteEntryStatus.ARCHIVED
            }
                .groupBy { it.wasteType }
                .map { (wasteType, typeEntries) ->
                    val totalWeight = typeEntries.sumOf { it.weightKg }
                    WasteCategoryAggregate(
                        wasteType = wasteType,
                        entryCount = typeEntries.size,
                        totalWeightKg = totalWeight,
                        averageWeightKg = if (typeEntries.isEmpty()) 0.0 else totalWeight / typeEntries.size
                    )
                }
                .sortedWith(
                    compareByDescending<WasteCategoryAggregate> { it.totalWeightKg }
                        .thenBy { it.wasteType.name }
                )
        }

    fun observeAggregateByMethod(): Flow<List<WasteMethodAggregate>> =
        observeEntries().map { entries ->
            entries.filter { it.status != WasteEntryStatus.ARCHIVED }
                .groupBy { it.compostingMethod }
                .map { (method, methodEntries) ->
                    val totalWeight = methodEntries.sumOf { it.weightKg }
                    WasteMethodAggregate(
                        method = method,
                        entryCount = methodEntries.size,
                        totalWeightKg = totalWeight,
                        averageWeightKg = if (methodEntries.isEmpty()) 0.0 else totalWeight / methodEntries.size
                    )
                }
                .sortedWith(
                    compareByDescending<WasteMethodAggregate> { it.totalWeightKg }
                        .thenBy { it.method.name }
                )
        }

    fun observeAggregateByMethodInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteMethodAggregate>> =
        observeEntries().map { entries ->
            entries.filter {
                it.dateMillis >= startMillis && it.dateMillis < endMillis &&
                    it.status != WasteEntryStatus.ARCHIVED
            }
                .groupBy { it.compostingMethod }
                .map { (method, methodEntries) ->
                    val totalWeight = methodEntries.sumOf { it.weightKg }
                    WasteMethodAggregate(
                        method = method,
                        entryCount = methodEntries.size,
                        totalWeightKg = totalWeight,
                        averageWeightKg = if (methodEntries.isEmpty()) 0.0 else totalWeight / methodEntries.size
                    )
                }
                .sortedWith(
                    compareByDescending<WasteMethodAggregate> { it.totalWeightKg }
                        .thenBy { it.method.name }
                )
        }

    fun observeAggregateByStatusInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteStatusAggregate>> =
        observeEntries().map { entries ->
            entries.filter {
                it.dateMillis >= startMillis && it.dateMillis < endMillis &&
                    it.status != WasteEntryStatus.ARCHIVED
            }
                .groupBy { it.status }
                .map { (status, statusEntries) ->
                    val totalWeight = statusEntries.sumOf { it.weightKg }
                    WasteStatusAggregate(
                        status = status,
                        entryCount = statusEntries.size,
                        totalWeightKg = totalWeight,
                        averageWeightKg = if (statusEntries.isEmpty()) 0.0 else totalWeight / statusEntries.size
                    )
                }
                .sortedWith(
                    compareByDescending<WasteStatusAggregate> { it.totalWeightKg }
                        .thenBy { it.status.name }
                )
        }

    fun observeEntriesByCategory(wasteType: WasteType): Flow<List<WasteEntry>> =
        observeEntries().map { entries -> entries.filter { it.wasteType == wasteType } }

    fun observeEntriesByStatus(status: WasteEntryStatus): Flow<List<WasteEntry>> =
        observeEntries().map { entries -> entries.filter { it.status == status } }

    /**
     * Total weight of entries explicitly marked as successfully composted.
     */
    fun observeCompostedWeight(): Flow<Double> =
        observeEntries().map { entries ->
            entries
                .filter { it.status == WasteEntryStatus.COMPOSTED }
                .sumOf { it.weightKg }
        }

    suspend fun getTotalWeightInRange(startMillis: Long, endMillis: Long): Double =
        observeEntries().first()
            .filter { it.dateMillis >= startMillis && it.dateMillis < endMillis }
            .sumOf { it.weightKg }

    suspend fun updateEntryStatus(id: Long, status: WasteEntryStatus) {
        val entry = getEntry(id) ?: return
        updateEntry(entry.copy(status = status, updatedAtMillis = System.currentTimeMillis()))
    }
}
