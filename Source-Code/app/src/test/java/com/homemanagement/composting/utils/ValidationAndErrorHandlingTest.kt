package com.homemanagement.composting.utils

import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.usecase.AddCompostBatchUseCase
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.CompleteCompostBatchUseCase
import com.homemanagement.composting.usecase.UpdateWasteEntryUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ValidationAndErrorHandlingTest {

    @Test(expected = CancellationException::class)
    fun `safeSuspendRunCatching rethrows CancellationException`() = runTest {
        safeSuspendRunCatching {
            throw CancellationException("Cancelled")
        }
    }

    @Test
    fun `safeSuspendRunCatching captures regular exceptions`() = runTest {
        val result = safeSuspendRunCatching<Int> {
            throw IllegalStateException("Disk full")
        }
        assertTrue(result.isFailure)
        assertEquals("Disk full", result.exceptionOrNull()?.message)
    }

    @Test
    fun `toFriendlyMessage masks raw SQLite and exception names`() {
        assertEquals(
            "Unable to save entry.",
            RuntimeException("SQLiteConstraintException: UNIQUE failed").toFriendlyMessage("Unable to save entry.")
        )
        assertEquals(
            "Unable to save entry.",
            RuntimeException("NullPointerException").toFriendlyMessage("Unable to save entry.")
        )
        assertEquals(
            "Unable to save entry.",
            RuntimeException("").toFriendlyMessage("Unable to save entry.")
        )
        assertEquals(
            "Quantity must be greater than zero.",
            IllegalArgumentException("Quantity must be greater than zero.").toFriendlyMessage("Fallback")
        )
    }

    @Test
    fun `waste and batch use cases reject non-finite quantities, out-of-range weights and invalid dates`() = runTest {
        val wasteRepo = InMemoryWasteRepo()
        val addWaste = AddWasteEntryUseCase(wasteRepo)
        val updateWaste = UpdateWasteEntryUseCase(wasteRepo)

        val validDate = LocalDate.of(2026, 12, 29).atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()

        assertTrue(addWaste(WasteEntry(weightKg = Double.NaN, dateMillis = validDate)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = Double.POSITIVE_INFINITY, dateMillis = validDate)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = -1.0, dateMillis = validDate)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = 0.0, dateMillis = validDate)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = 0.001, dateMillis = validDate)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = 100.5, dateMillis = validDate)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = 1.0, dateMillis = 0L)).isFailure)
        assertTrue(addWaste(WasteEntry(weightKg = 1.0, dateMillis = validDate, notes = "a".repeat(241))).isFailure)

        val id = addWaste(WasteEntry(weightKg = 2.0, dateMillis = validDate)).getOrThrow()
        assertTrue(updateWaste(WasteEntry(id = id, weightKg = Double.NaN, dateMillis = validDate)).isFailure)
        assertTrue(updateWaste(WasteEntry(id = id, weightKg = 150.0, dateMillis = validDate)).isFailure)
        assertTrue(updateWaste(WasteEntry(id = id, weightKg = 2.5, dateMillis = -5L)).isFailure)

        val compostRepo = InMemoryCompostRepo()
        val addBatch = AddCompostBatchUseCase(compostRepo)
        val completeBatch = CompleteCompostBatchUseCase(compostRepo)
        val today = LocalDate.of(2026, 12, 29)
        val zone = ZoneId.of("UTC")

        assertTrue(addBatch(CompostBatch(binName = "Bin", capacityKg = Double.NaN, startDateMillis = validDate), today, zone).isFailure)
        assertTrue(addBatch(CompostBatch(binName = "Bin", capacityKg = 20.0, startDateMillis = 0L), today, zone).isFailure)
        assertTrue(completeBatch(1L, Double.NaN, validDate).isFailure)
        assertTrue(completeBatch(1L, 5.0, 0L).isFailure)
    }

    private class InMemoryWasteRepo : WasteRepository {
        private val items = MutableStateFlow<List<WasteEntry>>(emptyList())
        private var nextId = 1L
        override fun observeEntries(): Flow<List<WasteEntry>> = items
        override suspend fun getEntry(id: Long): WasteEntry? = items.value.firstOrNull { it.id == id }
        override suspend fun addEntry(entry: WasteEntry): Long {
            val saved = entry.copy(id = nextId++)
            items.value = items.value + saved
            return saved.id
        }
        override suspend fun updateEntry(entry: WasteEntry) {
            items.value = items.value.map { if (it.id == entry.id) entry else it }
        }
        override suspend fun deleteEntry(entry: WasteEntry) {}
        override suspend fun deleteEntryById(id: Long) {}
        override suspend fun clearAllEntries() {
            items.value = emptyList()
        }
    }

    private class InMemoryCompostRepo : CompostRepository {
        override fun observeActiveBatch(): Flow<CompostBatch?> = MutableStateFlow(null)
        override fun observeCompletedBatches(): Flow<List<CompostBatch>> = MutableStateFlow(emptyList())
        override fun observeAllBatches(): Flow<List<CompostBatch>> = MutableStateFlow(emptyList())
        override suspend fun getActiveBatch(): CompostBatch? = null
        override suspend fun addBatch(batch: CompostBatch): Long = 1L
        override suspend fun updateBatch(batch: CompostBatch) {}
        override suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage) {}
        override suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?) {}
        override suspend fun completeBatch(batchId: Long, completedDateMillis: Long, completedWeightKg: Double) {}
        override suspend fun deleteBatch(batchId: Long) {}
        override suspend fun clearAllBatches() {}
    }
}
