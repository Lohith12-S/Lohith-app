package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.CompostActivityRepository
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityAggregate
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostActivityCategoryAggregate
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.MaintenanceItemType
import com.homemanagement.composting.usecase.GetMaintenanceChecklistUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class MaintenanceChecklistViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val zone: ZoneId = ZoneId.systemDefault()
    private val today: LocalDate = LocalDate.of(2026, 12, 29)

    private fun startMillis(date: LocalDate): Long =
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
    fun `logging turning check updates active batch lastTurnedDateMillis and syncs deleting`() = runTest {
        val activeBatch = CompostBatch(
            id = 1L,
            binName = "Balcony bin",
            startDateMillis = startMillis(today.minusDays(14)),
            status = CompostBatchStatus.ACTIVE
        )
        val compostRepo = FakeMaintCompostRepository(activeBatch)
        val activityRepo = FakeMaintActivityRepository()
        val vm = MaintenanceChecklistViewModel(
            GetMaintenanceChecklistUseCase(),
            compostRepo,
            activityRepo,
            todayProvider = { today },
            zoneId = zone
        )
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        val turningDef = vm.uiState.value.items.first { it.definition.type == MaintenanceItemType.TURNING }.definition
        val turnDate = startMillis(today.minusDays(2))
        vm.openLogDialog(turningDef)
        vm.onDialogDateSelected(turnDate)
        vm.onDialogNotesChange("Aerated center thoroughly")
        vm.saveDialogEntry()
        advanceUntilIdle()

        assertEquals(turnDate, compostRepo.getActiveBatch()?.lastTurnedDateMillis)
        assertEquals(1, vm.uiState.value.completedCount)
        assertEquals(1, vm.uiState.value.history.size)

        // Delete turning entry -> clears lastTurnedDateMillis cleanly
        val savedEntry = vm.uiState.value.history.single()
        vm.requestDelete(savedEntry)
        vm.confirmDelete()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.history.isEmpty())
        assertNull(compostRepo.getActiveBatch()?.lastTurnedDateMillis)

        job.cancel()
    }

    @Test
    fun `quick complete, edit, filter and validation work as expected`() = runTest {
        val activeBatch = CompostBatch(
            id = 1L,
            binName = "Terrace pot",
            startDateMillis = startMillis(today.minusDays(10)),
            status = CompostBatchStatus.ACTIVE
        )
        val compostRepo = FakeMaintCompostRepository(activeBatch)
        val activityRepo = FakeMaintActivityRepository()
        val vm = MaintenanceChecklistViewModel(
            GetMaintenanceChecklistUseCase(),
            compostRepo,
            activityRepo,
            todayProvider = { today },
            zoneId = zone
        )
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        val moistureDef = vm.uiState.value.items.first { it.definition.type == MaintenanceItemType.MOISTURE }.definition
        val airflowDef = vm.uiState.value.items.first { it.definition.type == MaintenanceItemType.AIRFLOW }.definition

        // Reject future date for Completed check
        vm.openLogDialog(moistureDef)
        vm.onDialogStatusSelected(CompostActivityStatus.COMPLETED)
        vm.onDialogDateSelected(startMillis(today.plusDays(1)))
        vm.saveDialogEntry()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.dialogDateError)
        assertTrue(vm.uiState.value.history.isEmpty())

        // Valid quick completes
        vm.dismissDialog()
        vm.quickComplete(moistureDef)
        vm.quickComplete(airflowDef)
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.completedCount)
        assertEquals(2, vm.uiState.value.history.size)

        // Filter by moisture
        vm.onFilterSelected(MaintenanceItemType.MOISTURE)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.filteredHistory.size)

        // Edit moisture entry to Skipped -> completed count drops to 1
        val moistureEntry = vm.uiState.value.filteredHistory.single()
        vm.openEditDialog(moistureEntry)
        vm.onDialogStatusSelected(CompostActivityStatus.SKIPPED)
        vm.onDialogNotesChange("Skipped during rain")
        vm.saveDialogEntry()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.completedCount)
        assertEquals("Skipped during rain", vm.uiState.value.filteredHistory.single().notes)

        job.cancel()
    }

    private class FakeMaintCompostRepository(initialActive: CompostBatch?) : CompostRepository {
        private val active = MutableStateFlow(initialActive)
        override fun observeActiveBatch(): Flow<CompostBatch?> = active
        override fun observeCompletedBatches(): Flow<List<CompostBatch>> = MutableStateFlow(emptyList())
        override fun observeAllBatches(): Flow<List<CompostBatch>> = active.map { listOfNotNull(it) }
        override suspend fun getActiveBatch(): CompostBatch? = active.value
        override suspend fun addBatch(batch: CompostBatch): Long = 1L
        override suspend fun updateBatch(batch: CompostBatch) {
            active.value = batch
        }
        override suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage) {}
        override suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?) {
            active.update { it?.copy(lastTurnedDateMillis = dateMillis) }
        }
        override suspend fun completeBatch(batchId: Long, completedDateMillis: Long, completedWeightKg: Double) {}
        override suspend fun deleteBatch(batchId: Long) {}
        override suspend fun clearAllBatches() {}
    }

    private class FakeMaintActivityRepository : CompostActivityRepository {
        private val items = MutableStateFlow<List<CompostActivity>>(emptyList())
        private var nextId = 1L

        override fun observeActivities(): Flow<List<CompostActivity>> = items
        override fun observeActivitiesForBatch(batchId: Long): Flow<List<CompostActivity>> =
            items.map { list -> list.filter { it.batchId == batchId } }
        override fun observeActivitiesByCategory(category: CompostActivityCategory): Flow<List<CompostActivity>> = items
        override fun observeActivitiesByStatus(status: CompostActivityStatus): Flow<List<CompostActivity>> = items
        override fun observeActivitiesInRange(startMillis: Long, endMillis: Long): Flow<List<CompostActivity>> = items
        override suspend fun getActivity(id: Long): CompostActivity? = items.value.firstOrNull { it.id == id }
        override suspend fun addActivity(activity: CompostActivity): Long {
            val saved = activity.copy(id = nextId++)
            items.update { it + saved }
            return saved.id
        }
        override suspend fun addActivities(activities: List<CompostActivity>): List<Long> =
            activities.map { addActivity(it) }
        override suspend fun updateActivity(activity: CompostActivity) {
            items.update { list -> list.map { if (it.id == activity.id) activity else it } }
        }
        override suspend fun updateActivityStatus(id: Long, status: CompostActivityStatus) {}
        override suspend fun deleteActivity(activity: CompostActivity) {}
        override suspend fun deleteActivityById(id: Long) {
            items.update { list -> list.filterNot { it.id == id } }
        }
        override suspend fun deleteActivitiesForBatch(batchId: Long) {
            items.update { list -> list.filterNot { it.batchId == batchId } }
        }
        override suspend fun clearAllActivities() {
            items.value = emptyList()
        }
        override fun observeAggregate(): Flow<CompostActivityAggregate> = MutableStateFlow(CompostActivityAggregate())
        override fun observeAggregateInRange(startMillis: Long, endMillis: Long): Flow<CompostActivityAggregate> =
            MutableStateFlow(CompostActivityAggregate())
        override fun observeAggregateByCategory(): Flow<List<CompostActivityCategoryAggregate>> =
            MutableStateFlow(emptyList())
        override fun observeAggregateByCategoryInRange(
            startMillis: Long,
            endMillis: Long
        ): Flow<List<CompostActivityCategoryAggregate>> = MutableStateFlow(emptyList())
        override suspend fun getTotalQuantityInRange(startMillis: Long, endMillis: Long): Double = 0.0
    }
}
