package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.ReductionDateFilter
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class WasteReductionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val zone: ZoneId = ZoneId.of("UTC")
    private val today: LocalDate = LocalDate.of(2026, 12, 29)

    private fun millis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updates reactively after entry edit and deletion`() = runTest {
        val repo = FakeReductionWasteRepository(
            listOf(
                WasteEntry(id = 1, wasteType = WasteType.VEGETABLE_SCRAPS, weightKg = 2.0, dateMillis = millis(today), status = WasteEntryStatus.LOGGED),
                WasteEntry(id = 2, wasteType = WasteType.FRUIT_PEELS, weightKg = 2.0, dateMillis = millis(today), status = WasteEntryStatus.COMPOSTED)
            )
        )
        val vm = WasteReductionViewModel(repo, todayProvider = { today }, zoneId = zone)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(2.0, vm.uiState.value.summary.total.compostedKg, 0.0001)
        assertEquals(2.0, vm.uiState.value.summary.total.unconfirmedKg, 0.0001)
        assertEquals(50.0f, vm.uiState.value.summary.total.landfillReductionPercent ?: -1f, 0.01f)

        // Confirm entry 1 -> composted rises to 4.0 (100%)
        repo.updateEntry(repo.getEntry(1)!!.copy(status = WasteEntryStatus.COMPOSTED))
        advanceUntilIdle()
        assertEquals(4.0, vm.uiState.value.summary.total.compostedKg, 0.0001)
        assertEquals(0.0, vm.uiState.value.summary.total.unconfirmedKg, 0.0001)
        assertEquals(100.0f, vm.uiState.value.summary.total.landfillReductionPercent ?: -1f, 0.01f)

        // Delete both -> reduction percent becomes null (no valid denominator)
        repo.deleteEntryById(1)
        repo.deleteEntryById(2)
        advanceUntilIdle()
        assertNull(vm.uiState.value.summary.total.landfillReductionPercent)

        job.cancel()
    }

    @Test
    fun `custom date range auto-clamps and clearFilters resets state`() = runTest {
        val repo = FakeReductionWasteRepository()
        val vm = WasteReductionViewModel(repo, todayProvider = { today }, zoneId = zone)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        val start = millis(LocalDate.of(2026, 12, 20))
        val earlierEnd = millis(LocalDate.of(2026, 12, 10))

        vm.onCustomStartDateSelected(start)
        vm.onCustomEndDateSelected(earlierEnd)
        advanceUntilIdle()

        assertEquals(ReductionDateFilter.CUSTOM, vm.uiState.value.selectedFilter)
        assertEquals(earlierEnd, vm.uiState.value.customStartMillis)
        assertEquals(earlierEnd, vm.uiState.value.customEndMillis)

        vm.clearFilters()
        advanceUntilIdle()
        assertEquals(ReductionDateFilter.ALL_TIME, vm.uiState.value.selectedFilter)
        assertNull(vm.uiState.value.customStartMillis)
        assertNull(vm.uiState.value.customEndMillis)

        job.cancel()
    }

    private class FakeReductionWasteRepository(
        initial: List<WasteEntry> = emptyList()
    ) : WasteRepository {
        private val items = MutableStateFlow(initial)
        override fun observeEntries(): Flow<List<WasteEntry>> = items
        override suspend fun getEntry(id: Long): WasteEntry? = items.value.firstOrNull { it.id == id }
        override suspend fun addEntry(entry: WasteEntry): Long = entry.id
        override suspend fun updateEntry(entry: WasteEntry) {
            items.update { list -> list.map { if (it.id == entry.id) entry else it } }
        }
        override suspend fun deleteEntry(entry: WasteEntry) {
            items.update { list -> list.filterNot { it.id == entry.id } }
        }
        override suspend fun deleteEntryById(id: Long) {
            items.update { list -> list.filterNot { it.id == id } }
        }
        override suspend fun clearAllEntries() {
            items.value = emptyList()
        }
    }
}
