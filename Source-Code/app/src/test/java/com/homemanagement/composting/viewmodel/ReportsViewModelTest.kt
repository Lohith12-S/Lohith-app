package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.ReportPeriod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.usecase.GetWasteReportUseCase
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val zone: ZoneId = ZoneId.of("UTC")
    private val today: LocalDate = LocalDate.of(2026, 12, 29) // Tuesday (ISO week starts Mon Dec 28)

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
    fun `switches between daily, weekly, monthly, overall and custom with accurate breakdowns`() = runTest {
        val entries = listOf(
            WasteEntry(
                id = 1,
                wasteType = WasteType.VEGETABLE_SCRAPS,
                weightKg = 2.0,
                dateMillis = millis(today),
                compostingMethod = CompostingMethod.COMPOST_BIN,
                status = WasteEntryStatus.COMPOSTED
            ),
            WasteEntry(
                id = 2,
                wasteType = WasteType.COFFEE_GROUNDS,
                weightKg = 1.0,
                dateMillis = millis(today.minusDays(1)), // Dec 28 (this ISO week)
                compostingMethod = CompostingMethod.VERMICOMPOST,
                status = WasteEntryStatus.LOGGED
            ),
            WasteEntry(
                id = 3,
                wasteType = WasteType.FRUIT_PEELS,
                weightKg = 3.0,
                dateMillis = millis(LocalDate.of(2026, 12, 10)), // this month
                compostingMethod = CompostingMethod.COMPOST_BIN,
                status = WasteEntryStatus.COMPOSTING
            ),
            WasteEntry(
                id = 4,
                wasteType = WasteType.DRY_LEAVES,
                weightKg = 4.0,
                dateMillis = millis(LocalDate.of(2026, 11, 15)), // prior month
                compostingMethod = CompostingMethod.TERRACE,
                status = WasteEntryStatus.DISPOSED
            )
        )
        val repo = FakeReportsWasteRepository(entries)
        val vm = ReportsViewModel(GetWasteReportUseCase(repo), todayProvider = { today }, zoneId = zone)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        // Overall
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.errorMessage)
        assertEquals(10.0, vm.uiState.value.report.totalWeightKg, 0.0001)
        assertEquals(2.0, vm.uiState.value.report.compostedWeightKg, 0.0001)
        assertEquals(4.0, vm.uiState.value.report.unconfirmedWeightKg, 0.0001)
        assertEquals(4.0, vm.uiState.value.report.disposedWeightKg, 0.0001)
        assertEquals(4, vm.uiState.value.report.entryCount)
        assertEquals(3, vm.uiState.value.report.methodBreakdown.size)
        assertEquals(CompostingMethod.COMPOST_BIN, vm.uiState.value.report.methodBreakdown.first().method)

        // Daily (today = Dec 29)
        vm.onPeriodSelected(ReportPeriod.DAILY)
        advanceUntilIdle()
        assertEquals(2.0, vm.uiState.value.report.totalWeightKg, 0.0001)
        assertEquals(1, vm.uiState.value.report.entryCount)

        // Weekly (ISO week Mon Dec 28 – Sun Jan 3)
        vm.onPeriodSelected(ReportPeriod.WEEKLY)
        advanceUntilIdle()
        assertEquals(3.0, vm.uiState.value.report.totalWeightKg, 0.0001)
        assertEquals(2, vm.uiState.value.report.entryCount)

        // Monthly (December 2026)
        vm.onPeriodSelected(ReportPeriod.MONTHLY)
        advanceUntilIdle()
        assertEquals(6.0, vm.uiState.value.report.totalWeightKg, 0.0001)
        assertEquals(3, vm.uiState.value.report.entryCount)

        // Custom range (Nov 1 – Nov 30)
        vm.onCustomStartDateSelected(millis(LocalDate.of(2026, 11, 1)))
        vm.onCustomEndDateSelected(millis(LocalDate.of(2026, 11, 30)))
        advanceUntilIdle()
        assertEquals(ReportPeriod.CUSTOM, vm.uiState.value.selectedPeriod)
        assertEquals(4.0, vm.uiState.value.report.totalWeightKg, 0.0001)
        assertEquals(1, vm.uiState.value.report.entryCount)

        // Reset to overall
        vm.resetToOverall()
        advanceUntilIdle()
        assertEquals(ReportPeriod.OVERALL, vm.uiState.value.selectedPeriod)
        assertEquals(4, vm.uiState.value.report.entryCount)

        job.cancel()
    }

    @Test
    fun `handles error state and recovers on retry`() = runTest {
        val repo = FakeReportsWasteRepository(emptyList(), shouldFail = true)
        val vm = ReportsViewModel(GetWasteReportUseCase(repo), todayProvider = { today }, zoneId = zone)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        assertTrue(vm.uiState.value.errorMessage != null)
        assertFalse(vm.uiState.value.isLoading)

        repo.shouldFail = false
        vm.retry()
        advanceUntilIdle()

        assertNull(vm.uiState.value.errorMessage)
        assertEquals(0, vm.uiState.value.report.entryCount)

        job.cancel()
    }

    private class FakeReportsWasteRepository(
        initial: List<WasteEntry> = emptyList(),
        var shouldFail: Boolean = false
    ) : WasteRepository {
        private val items = MutableStateFlow(initial)
        override fun observeEntries(): Flow<List<WasteEntry>> {
            if (shouldFail) {
                return kotlinx.coroutines.flow.flow { throw IllegalStateException("DB read error") }
            }
            return items
        }
        override suspend fun getEntry(id: Long): WasteEntry? = items.value.firstOrNull { it.id == id }
        override suspend fun addEntry(entry: WasteEntry): Long = entry.id
        override suspend fun updateEntry(entry: WasteEntry) {
            items.update { list -> list.map { if (it.id == entry.id) entry else it } }
        }
        override suspend fun deleteEntry(entry: WasteEntry) {}
        override suspend fun deleteEntryById(id: Long) {}
        override suspend fun clearAllEntries() {
            items.value = emptyList()
        }
    }
}
