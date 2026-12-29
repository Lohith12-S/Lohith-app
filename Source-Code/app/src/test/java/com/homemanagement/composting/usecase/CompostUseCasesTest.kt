package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.CompostProgressCalculator
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostProgress
import com.homemanagement.composting.model.CompostStage
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class CompostUseCasesTest {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val today: LocalDate = LocalDate.of(2026, 12, 28)

    private fun startMillis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    private fun activeBatch(
        id: Long = 1L,
        startedDaysAgo: Long = 20L,
        binName: String = "Balcony bin"
    ) = CompostBatch(
        id = id,
        binName = binName,
        binType = CompostBinType.OUTDOOR_BIN,
        startDateMillis = startMillis(today.minusDays(startedDaysAgo)),
        capacityKg = 30.0,
        status = CompostBatchStatus.ACTIVE
    )

    private fun completedBatch(
        id: Long,
        weightKg: Double?,
        binName: String = "Finished bin"
    ) = CompostBatch(
        id = id,
        binName = binName,
        binType = CompostBinType.BOKASHI_BIN,
        startDateMillis = startMillis(today.minusDays(90)),
        capacityKg = 15.0,
        status = CompostBatchStatus.COMPLETED,
        completedDateMillis = startMillis(today.minusDays(30)),
        completedWeightKg = weightKg
    )

    private fun progressForElapsedDays(days: Long): CompostProgress =
        CompostProgressCalculator.calculate(
            activeBatch = activeBatch(startedDaysAgo = days),
            today = today,
            zoneId = zone
        )

    @Test
    fun `progress calculator returns not started without active batch`() {
        val progress = CompostProgressCalculator.calculate(null, today, zone)

        assertEquals(0, progress.elapsedDays)
        assertEquals(CompostStage.NOT_STARTED, progress.stage)
        assertEquals(0f, progress.progress, 0.0001f)
    }

    @Test
    fun `progress calculator maps elapsed days to composting stages`() {
        assertEquals(CompostStage.STARTING, progressForElapsedDays(0).stage)
        assertEquals(CompostStage.STARTING, progressForElapsedDays(3).stage)
        assertEquals(CompostStage.HEATING_UP, progressForElapsedDays(4).stage)
        assertEquals(CompostStage.HEATING_UP, progressForElapsedDays(14).stage)
        assertEquals(CompostStage.DECOMPOSING, progressForElapsedDays(15).stage)
        assertEquals(CompostStage.DECOMPOSING, progressForElapsedDays(30).stage)
        assertEquals(CompostStage.MATURING, progressForElapsedDays(31).stage)
        assertEquals(CompostStage.MATURING, progressForElapsedDays(59).stage)

        val lateWithoutConfirmation = progressForElapsedDays(60)
        assertEquals(CompostStage.MATURING, lateWithoutConfirmation.stage)
        assertTrue(lateWithoutConfirmation.progress < 1f)

        val veryLateWithoutConfirmation = progressForElapsedDays(95)
        assertEquals(CompostStage.MATURING, veryLateWithoutConfirmation.stage)
        assertEquals(95, veryLateWithoutConfirmation.elapsedDays)
        assertTrue(veryLateWithoutConfirmation.progress < 1f)

        val confirmedReady = CompostProgressCalculator.calculate(
            activeBatch = activeBatch(startedDaysAgo = 45).copy(
                currentStage = CompostCycleStage.READY_FOR_USE
            ),
            today = today,
            zoneId = zone
        )
        assertEquals(CompostStage.READY_TO_HARVEST, confirmedReady.stage)
        assertEquals(1f, confirmedReady.progress, 0.0001f)
    }

    @Test
    fun `progress calculator clamps future start dates to zero`() {
        val progress = CompostProgressCalculator.calculate(
            activeBatch = activeBatch(startedDaysAgo = -5L),
            today = today,
            zoneId = zone
        )

        assertEquals(0, progress.elapsedDays)
        assertEquals(CompostStage.STARTING, progress.stage)
        assertEquals(0f, progress.progress, 0.0001f)
    }

    @Test
    fun `compost overview combines active batch progress and completed batches`() = runTest {
        val active = activeBatch(startedDaysAgo = 20L)
        val completed = listOf(
            completedBatch(id = 2L, weightKg = 2.5),
            completedBatch(id = 3L, weightKg = 1.25),
            completedBatch(id = 4L, weightKg = null)
        )
        val useCase = GetCompostOverviewUseCase(
            FakeCompostRepository(initialActive = active, initialCompleted = completed)
        )

        val overview = useCase(today = today, zoneId = zone).first()

        assertEquals(active.id, overview.activeBatch?.id)
        assertEquals(3, overview.completedBatches.size)
        assertEquals(20, overview.elapsedDays)
        assertEquals(CompostStage.DECOMPOSING, overview.stage)
        assertEquals(20f / 60f, overview.progress, 0.0001f)
        assertEquals(3.75, overview.totalCompostedWeightKg, 0.0001)
    }

    @Test
    fun `addCompostBatch trims name and normalizes start date`() = runTest {
        val repository = FakeCompostRepository()
        val useCase = AddCompostBatchUseCase(repository)

        val result = useCase(
            CompostBatch(
                binName = "  Balcony bin  ",
                binType = CompostBinType.OUTDOOR_BIN,
                startDateMillis = startMillis(today.minusDays(2)) + 3_600_000L,
                capacityKg = 30.0
            ),
            today = today,
            zoneId = zone
        )

        assertTrue(result.isSuccess)
        val saved = repository.observeAllBatches().first().single()
        assertEquals("Balcony bin", saved.binName)
        assertEquals(startMillis(today.minusDays(2)), saved.startDateMillis)
        assertEquals(CompostBatchStatus.ACTIVE, saved.status)
    }

    @Test
    fun `addCompostBatch rejects invalid input and duplicate active batch`() = runTest {
        val repository = FakeCompostRepository()
        val useCase = AddCompostBatchUseCase(repository)
        val validBatch = CompostBatch(
            binName = "Kitchen bin",
            startDateMillis = startMillis(today),
            capacityKg = 20.0
        )

        assertTrue(useCase(validBatch.copy(binName = "  "), today, zone).isFailure)
        assertTrue(useCase(validBatch.copy(capacityKg = 0.1), today, zone).isFailure)
        assertTrue(useCase(validBatch.copy(capacityKg = 600.0), today, zone).isFailure)
        assertTrue(
            useCase(
                validBatch.copy(startDateMillis = startMillis(today.plusDays(1))),
                today,
                zone
            ).isFailure
        )
        assertTrue(repository.observeAllBatches().first().isEmpty())

        assertTrue(useCase(validBatch, today, zone).isSuccess)
        assertTrue(useCase(validBatch.copy(binName = "Second bin"), today, zone).isFailure)
        assertEquals(1, repository.observeAllBatches().first().size)
    }

    @Test
    fun `completeCompostBatch validates weight and moves batch to history`() = runTest {
        val active = activeBatch()
        val repository = FakeCompostRepository(initialActive = active)
        val useCase = CompleteCompostBatchUseCase(repository)

        assertTrue(useCase(0L, 2.0).isFailure)
        assertTrue(useCase(active.id, 0.0).isFailure)
        assertTrue(useCase(active.id, 501.0).isFailure)
        assertNotNull(repository.observeActiveBatch().first())

        val result = useCase(active.id, 4.2, completedDateMillis = 1_234L)

        assertTrue(result.isSuccess)
        assertNull(repository.observeActiveBatch().first())
        val completed = repository.observeCompletedBatches().first().single()
        assertEquals(CompostBatchStatus.COMPLETED, completed.status)
        assertEquals(4.2, completed.completedWeightKg ?: 0.0, 0.0001)
        assertEquals(1_234L, completed.completedDateMillis)
    }

    @Test
    fun `deleteCompostBatch removes existing batch and rejects invalid id`() = runTest {
        val finished = completedBatch(id = 2L, weightKg = 1.5)
        val repository = FakeCompostRepository(initialCompleted = listOf(finished))
        val useCase = DeleteCompostBatchUseCase(repository)

        assertTrue(useCase(0L).isFailure)
        assertTrue(useCase(finished.id).isSuccess)
        assertTrue(repository.observeCompletedBatches().first().isEmpty())
        assertTrue(repository.observeAllBatches().first().isEmpty())
    }

    @Test
    fun `dashboard reports zero and empty states for empty database`() = runTest {
        val dashboard = buildDashboardUseCase(
            entries = emptyList(),
            compostRepository = FakeCompostRepository()
        )(today).first()

        assertEquals(0.0, dashboard.totalKitchenWasteKg, 0.0001)
        assertEquals(0.0, dashboard.compostedWasteKg, 0.0001)
        assertEquals(0.0, dashboard.landfillDivertedKg, 0.0001)
        assertEquals(0, dashboard.entryCount)
        assertFalse(dashboard.hasEntries)
        assertNull(dashboard.latestEntry)
        assertNull(dashboard.activeBatch)
        assertTrue(dashboard.completedBatches.isEmpty())
        assertEquals(0, dashboard.elapsedDays)
        assertEquals(CompostStage.NOT_STARTED, dashboard.stage)
        assertEquals(0f, dashboard.progress, 0.0001f)
        assertNotNull(dashboard.dailyTip)
    }

    @Test
    fun `dashboard combines room waste entries with compost progress`() = runTest {
        val entries = listOf(
            WasteEntry(
                id = 1L,
                wasteType = WasteType.VEGETABLE_SCRAPS,
                weightKg = 1.5,
                dateMillis = 1_000L
            ),
            WasteEntry(
                id = 2L,
                wasteType = WasteType.FRUIT_PEELS,
                weightKg = 0.75,
                dateMillis = 2_000L
            )
        )
        val active = activeBatch(startedDaysAgo = 20L)
        val completed = listOf(completedBatch(id = 2L, weightKg = 3.75))
        val dashboard = buildDashboardUseCase(
            entries = entries,
            compostRepository = FakeCompostRepository(
                initialActive = active,
                initialCompleted = completed
            )
        )(today).first()

        assertEquals(2.25, dashboard.totalKitchenWasteKg, 0.0001)
        assertEquals(2.25, dashboard.landfillDivertedKg, 0.0001)
        assertEquals(3.75, dashboard.compostedWasteKg, 0.0001)
        assertEquals(2, dashboard.entryCount)
        assertTrue(dashboard.hasEntries)
        assertEquals(2L, dashboard.latestEntry?.id)
        assertEquals(active.id, dashboard.activeBatch?.id)
        assertEquals(1, dashboard.completedBatches.size)
        assertEquals(20, dashboard.elapsedDays)
        assertEquals(CompostStage.DECOMPOSING, dashboard.stage)
        assertEquals(20f / 60f, dashboard.progress, 0.0001f)
        assertNotNull(dashboard.dailyTip)
    }

    @Test
    fun `dashboard recalculates automatically after waste entries are edited and deleted`() =
        runTest {
            val wasteRepository = DashboardFakeWasteRepository(
                listOf(
                    WasteEntry(
                        id = 1L,
                        wasteType = WasteType.TEA_LEAVES,
                        weightKg = 1.0,
                        dateMillis = 1_000L,
                        status = WasteEntryStatus.COMPOSTED
                    ),
                    WasteEntry(
                        id = 2L,
                        wasteType = WasteType.DRY_LEAVES,
                        weightKg = 2.0,
                        dateMillis = 2_000L,
                        status = WasteEntryStatus.LOGGED
                    )
                )
            )
            val useCase = GetDashboardDataUseCase(
                getWasteSummary = GetWasteSummaryUseCase(wasteRepository),
                getCompostOverview = GetCompostOverviewUseCase(FakeCompostRepository()),
                getDailyTip = GetDailyTipUseCase()
            )

            var dashboard = useCase(today).first()
            assertEquals(3.0, dashboard.totalKitchenWasteKg, 0.0001)
            assertEquals(1.0, dashboard.compostedWasteKg, 0.0001)
            assertEquals(2, dashboard.entryCount)
            assertEquals(2L, dashboard.latestEntry?.id)

            val edited = wasteRepository.getEntry(1L)!!.copy(
                weightKg = 4.5,
                dateMillis = 3_000L,
                status = WasteEntryStatus.LOGGED
            )
            wasteRepository.updateEntry(edited)
            dashboard = useCase(today).first()
            assertEquals(6.5, dashboard.totalKitchenWasteKg, 0.0001)
            assertEquals(6.5, dashboard.landfillDivertedKg, 0.0001)
            assertEquals(0.0, dashboard.compostedWasteKg, 0.0001)
            assertEquals(2, dashboard.entryCount)
            assertEquals(1L, dashboard.latestEntry?.id)
            assertEquals(4.5, dashboard.latestEntry?.weightKg ?: 0.0, 0.0001)

            wasteRepository.deleteEntryById(2L)
            dashboard = useCase(today).first()
            assertEquals(4.5, dashboard.totalKitchenWasteKg, 0.0001)
            assertEquals(1, dashboard.entryCount)
            assertEquals(1L, dashboard.latestEntry?.id)
        }

    @Test
    fun `dashboard adds successfully composted entries to batch compost total`() = runTest {
        val entries = listOf(
            WasteEntry(
                id = 1L,
                wasteType = WasteType.TEA_LEAVES,
                weightKg = 1.0,
                dateMillis = 1_000L,
                status = WasteEntryStatus.COMPOSTED
            ),
            WasteEntry(
                id = 2L,
                wasteType = WasteType.DRY_LEAVES,
                weightKg = 2.0,
                dateMillis = 2_000L,
                status = WasteEntryStatus.LOGGED
            )
        )
        val completed = listOf(completedBatch(id = 2L, weightKg = 3.0))

        val dashboard = buildDashboardUseCase(
            entries = entries,
            compostRepository = FakeCompostRepository(initialCompleted = completed)
        )(today).first()

        assertEquals(3.0, dashboard.totalKitchenWasteKg, 0.0001)
        assertEquals(3.0, dashboard.landfillDivertedKg, 0.0001)
        assertEquals(4.0, dashboard.compostedWasteKg, 0.0001)
        assertEquals(2, dashboard.entryCount)
        assertTrue(dashboard.hasEntries)
        assertEquals(2L, dashboard.latestEntry?.id)
    }

    private fun buildDashboardUseCase(
        entries: List<WasteEntry>,
        compostRepository: CompostRepository
    ): GetDashboardDataUseCase = GetDashboardDataUseCase(
        getWasteSummary = GetWasteSummaryUseCase(DashboardFakeWasteRepository(entries)),
        getCompostOverview = GetCompostOverviewUseCase(compostRepository),
        getDailyTip = GetDailyTipUseCase()
    )
}

private class FakeCompostRepository(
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
        val saved = batch.copy(id = nextId)
        nextId += 1L
        active.value = saved
        all.value = all.value + saved
        return saved.id
    }

    override suspend fun updateBatch(batch: CompostBatch) {
        all.value = all.value.map { if (it.id == batch.id) batch else it }
        if (batch.status == CompostBatchStatus.COMPLETED) {
            active.value = active.value?.takeIf { it.id != batch.id }
            completed.value = completed.value.filterNot { it.id == batch.id } + batch
        } else if (active.value?.id == batch.id) {
            active.value = batch
        }
    }

    override suspend fun updateBatchStage(batchId: Long, stage: CompostCycleStage) {
        val existing = all.value.firstOrNull { it.id == batchId } ?: return
        updateBatch(existing.copy(currentStage = stage))
    }

    override suspend fun updateLastTurnedDate(batchId: Long, dateMillis: Long?) {
        val existing = all.value.firstOrNull { it.id == batchId } ?: return
        updateBatch(existing.copy(lastTurnedDateMillis = dateMillis))
    }

    override suspend fun completeBatch(
        batchId: Long,
        completedDateMillis: Long,
        completedWeightKg: Double
    ) {
        val batch = all.value.firstOrNull { it.id == batchId } ?: return
        val completedBatch = batch.copy(
            status = CompostBatchStatus.COMPLETED,
            completedDateMillis = completedDateMillis,
            completedWeightKg = completedWeightKg
        )
        active.value = active.value?.takeIf { it.id != batchId }
        completed.value = completed.value.filterNot { it.id == batchId } + completedBatch
        all.value = all.value.map { if (it.id == batchId) completedBatch else it }
    }

    override suspend fun deleteBatch(batchId: Long) {
        active.value = active.value?.takeIf { it.id != batchId }
        completed.value = completed.value.filterNot { it.id == batchId }
        all.value = all.value.filterNot { it.id == batchId }
    }

    override suspend fun clearAllBatches() {
        active.value = null
        completed.value = emptyList()
        all.value = emptyList()
    }
}

private class DashboardFakeWasteRepository(
    initialEntries: List<WasteEntry> = emptyList()
) : WasteRepository {

    private val entries = MutableStateFlow(initialEntries)

    override fun observeEntries(): Flow<List<WasteEntry>> = entries

    override suspend fun getEntry(id: Long): WasteEntry? =
        entries.value.firstOrNull { it.id == id }

    override suspend fun addEntry(entry: WasteEntry): Long {
        val saved = entry.copy(id = (entries.value.maxOfOrNull { it.id } ?: 0L) + 1L)
        entries.value = entries.value + saved
        return saved.id
    }

    override suspend fun updateEntry(entry: WasteEntry) {
        entries.value = entries.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun deleteEntry(entry: WasteEntry) {
        entries.value = entries.value.filterNot { it.id == entry.id }
    }

    override suspend fun deleteEntryById(id: Long) {
        entries.value = entries.value.filterNot { it.id == id }
    }

    override suspend fun clearAllEntries() {
        entries.value = emptyList()
    }
}
