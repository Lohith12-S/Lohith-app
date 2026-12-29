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
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.usecase.AddCompostBatchUseCase
import com.homemanagement.composting.usecase.DeleteCompostBatchUseCase
import com.homemanagement.composting.usecase.GetCompostOverviewUseCase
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class CompostProgressViewModelTest {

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

    private fun createViewModel(
        compostRepo: FakeTrackerCompostRepository,
        activityRepo: FakeTrackerActivityRepository
    ): CompostProgressViewModel = CompostProgressViewModel(
        getCompostOverview = GetCompostOverviewUseCase(compostRepo),
        compostRepository = compostRepo,
        activityRepository = activityRepo,
        addCompostBatch = AddCompostBatchUseCase(compostRepo),
        deleteCompostBatch = DeleteCompostBatchUseCase(compostRepo),
        todayProvider = { today },
        zoneId = zone
    )

    @Test
    fun `start cycle persists batch in preparation stage and records start activity`() = runTest {
        val compostRepo = FakeTrackerCompostRepository()
        val activityRepo = FakeTrackerActivityRepository()
        val vm = createViewModel(compostRepo, activityRepo)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.openStartCycleDialog()
        vm.onNewCycleNameChange("Patio Bin")
        vm.onNewCycleBinTypeSelected(CompostBinType.OUTDOOR_BIN)
        vm.onNewCycleCapacityChange("35")
        vm.onNewCycleStartDateSelected(startMillis(today.minusDays(5)))
        vm.confirmStartCycle()
        advanceUntilIdle()

        val active = vm.uiState.value.overview.activeBatch
        assertNotNull(active)
        assertEquals("Patio Bin", active?.binName)
        assertEquals(CompostCycleStage.PREPARATION, active?.currentStage)
        assertFalse(vm.uiState.value.showStartCycleDialog)
        assertEquals(1, vm.uiState.value.activities.size)
        assertEquals(CompostActivityCategory.STARTED_BATCH, vm.uiState.value.activities.first().category)

        job.cancel()
    }

    @Test
    fun `stage never advances to ready without explicit physical sign confirmation`() = runTest {
        val oldBatch = CompostBatch(
            id = 1L,
            binName = "Long cycle",
            startDateMillis = startMillis(today.minusDays(90)),
            capacityKg = 30.0,
            status = CompostBatchStatus.ACTIVE,
            currentStage = CompostCycleStage.COMPOST_MATURATION
        )
        val compostRepo = FakeTrackerCompostRepository(initialActive = oldBatch)
        val activityRepo = FakeTrackerActivityRepository()
        val vm = createViewModel(compostRepo, activityRepo)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        // Even after 90 elapsed days, stage remains COMPOST_MATURATION
        assertEquals(CompostCycleStage.COMPOST_MATURATION, vm.uiState.value.activeCycleStage)

        // Selecting READY_FOR_USE opens confirmation dialog instead of saving directly
        vm.onStageSelected(CompostCycleStage.READY_FOR_USE)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.showReadyConfirmDialog)
        assertFalse(vm.uiState.value.canConfirmReady)
        assertEquals(CompostCycleStage.COMPOST_MATURATION, compostRepo.getActiveBatch()?.currentStage)

        // Partial checks keep confirm disabled
        vm.toggleReadinessSign("dark_color")
        vm.toggleReadinessSign("crumbly_texture")
        advanceUntilIdle()
        assertFalse(vm.uiState.value.canConfirmReady)
        vm.confirmReadyForUse()
        advanceUntilIdle()
        assertEquals(CompostCycleStage.COMPOST_MATURATION, compostRepo.getActiveBatch()?.currentStage)

        // All four physical signs checked -> confirmation succeeds
        vm.toggleReadinessSign("earthy_smell")
        vm.toggleReadinessSign("cool_and_broken_down")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.canConfirmReady)
        vm.confirmReadyForUse()
        advanceUntilIdle()

        assertEquals(CompostCycleStage.READY_FOR_USE, compostRepo.getActiveBatch()?.currentStage)
        assertEquals(CompostActivityCategory.UPDATED_STAGE, vm.uiState.value.activities.first().category)

        job.cancel()
    }

    @Test
    fun `recording turning date validates range, keeps latest date and logs activity`() = runTest {
        val batch = CompostBatch(
            id = 1L,
            binName = "Balcony bin",
            startDateMillis = startMillis(today.minusDays(10)),
            capacityKg = 25.0,
            status = CompostBatchStatus.ACTIVE
        )
        val compostRepo = FakeTrackerCompostRepository(initialActive = batch)
        val activityRepo = FakeTrackerActivityRepository()
        val vm = createViewModel(compostRepo, activityRepo)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        // Reject before start date
        vm.openTurningDialog()
        vm.onTurningDateSelected(startMillis(today.minusDays(12)))
        vm.confirmRecordTurning()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.turningDateError)
        assertNull(compostRepo.getActiveBatch()?.lastTurnedDateMillis)

        // Record recent turning date
        val recentTurn = startMillis(today.minusDays(2))
        vm.onTurningDateSelected(recentTurn)
        vm.onTurningNotesChange("Added dry leaves")
        vm.confirmRecordTurning()
        advanceUntilIdle()
        assertEquals(recentTurn, compostRepo.getActiveBatch()?.lastTurnedDateMillis)
        assertEquals(2, vm.uiState.value.daysSinceLastTurn)

        // Backfilling an older turning date logs activity but keeps latest turn date
        val olderTurn = startMillis(today.minusDays(6))
        vm.openTurningDialog()
        vm.onTurningDateSelected(olderTurn)
        vm.onTurningNotesChange("First turn")
        vm.confirmRecordTurning()
        advanceUntilIdle()
        assertEquals(recentTurn, compostRepo.getActiveBatch()?.lastTurnedDateMillis)
        assertEquals(2, vm.uiState.value.activities.size)

        job.cancel()
    }

    @Test
    fun `reset cycle requires confirmation and clears active batch and its activities only`() = runTest {
        val active = CompostBatch(
            id = 1L,
            binName = "Active bin",
            startDateMillis = startMillis(today.minusDays(10)),
            status = CompostBatchStatus.ACTIVE
        )
        val completed = CompostBatch(
            id = 2L,
            binName = "Completed bin",
            startDateMillis = startMillis(today.minusDays(90)),
            status = CompostBatchStatus.COMPLETED,
            completedDateMillis = startMillis(today.minusDays(20)),
            completedWeightKg = 5.0
        )
        val compostRepo = FakeTrackerCompostRepository(active, listOf(completed))
        val activityRepo = FakeTrackerActivityRepository()
        activityRepo.addActivity(
            CompostActivity(
                batchId = 1L,
                category = CompostActivityCategory.TURNED_PILE,
                dateMillis = startMillis(today.minusDays(3))
            )
        )
        val vm = createViewModel(compostRepo, activityRepo)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.requestResetCycle()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.showResetConfirmDialog)

        vm.dismissResetCycle()
        advanceUntilIdle()
        assertNotNull(compostRepo.getActiveBatch())

        vm.requestResetCycle()
        vm.confirmResetCycle()
        advanceUntilIdle()
        assertNull(compostRepo.getActiveBatch())
        assertTrue(vm.uiState.value.activities.isEmpty())
        assertEquals(1, vm.uiState.value.overview.completedBatches.size)

        job.cancel()
    }

    private class FakeTrackerCompostRepository(
        initialActive: CompostBatch? = null,
        initialCompleted: List<CompostBatch> = emptyList()
    ) : CompostRepository {
        private val active = MutableStateFlow(initialActive)
        private val completed = MutableStateFlow(initialCompleted)
        private val all = MutableStateFlow(listOfNotNull(initialActive) + initialCompleted)
        private var nextId = (all.value.maxOfOrNull { it.id } ?: 0L) + 1L

        override fun observeActiveBatch(): Flow<CompostBatch?> = active
        override fun observeCompletedBatches(): Flow<List<CompostBatch>> = completed
        override fun observeAllBatches(): Flow<List<CompostBatch>> = all
        override suspend fun getActiveBatch(): CompostBatch? = active.value

        override suspend fun addBatch(batch: CompostBatch): Long {
            val saved = batch.copy(id = nextId++)
            active.value = saved
            all.value = all.value + saved
            return saved.id
        }

        override suspend fun updateBatch(batch: CompostBatch) {
            all.value = all.value.map { if (it.id == batch.id) batch else it }
            if (active.value?.id == batch.id) active.value = batch
        }

        override suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage) {
            all.value.firstOrNull { it.id == batchId }?.let { updateBatch(it.copy(currentStage = stage)) }
        }

        override suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?) {
            all.value.firstOrNull { it.id == batchId }?.let { updateBatch(it.copy(lastTurnedDateMillis = dateMillis)) }
        }

        override suspend fun completeBatch(batchId: Long, completedDateMillis: Long, completedWeightKg: Double) {}

        override suspend fun deleteBatch(batchId: Long) {
            if (active.value?.id == batchId) active.value = null
            completed.value = completed.value.filterNot { it.id == batchId }
            all.value = all.value.filterNot { it.id == batchId }
        }

        override suspend fun clearAllBatches() {
            active.value = null
            completed.value = emptyList()
            all.value = emptyList()
        }
    }

    private class FakeTrackerActivityRepository : CompostActivityRepository {
        private val items = MutableStateFlow<List<CompostActivity>>(emptyList())
        private var nextId = 1L

        override fun observeActivities(): Flow<List<CompostActivity>> = items
        override fun observeActivitiesForBatch(batchId: Long): Flow<List<CompostActivity>> =
            items.map { list -> list.filter { it.batchId == batchId }.sortedByDescending { it.dateMillis } }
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

        override suspend fun updateActivity(activity: CompostActivity) {}
        override suspend fun updateActivityStatus(id: Long, status: CompostActivityStatus) {}
        override suspend fun deleteActivity(activity: CompostActivity) {}
        override suspend fun deleteActivityById(id: Long) {}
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
