package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WasteUseCasesTest {

    private val sampleEntries = listOf(
        WasteEntry(
            id = 1L,
            wasteType = WasteType.VEGETABLE_SCRAPS,
            weightKg = 1.25,
            dateMillis = 1_000L
        ),
        WasteEntry(
            id = 2L,
            wasteType = WasteType.FRUIT_PEELS,
            weightKg = 0.75,
            dateMillis = 2_000L
        )
    )

    @Test
    fun `getWasteSummary aggregates count total weight and latest entry`() = runTest {
        val repository = FakeWasteRepository(sampleEntries)
        val useCase = GetWasteSummaryUseCase(repository)

        val summary = useCase().first()

        assertEquals(2, summary.entryCount)
        assertEquals(2.0, summary.totalWeightKg, 0.0001)
        assertEquals(2L, summary.latestEntry?.id)
    }

    @Test
    fun `addWasteEntry rejects non positive weight`() = runTest {
        val repository = FakeWasteRepository()
        val useCase = AddWasteEntryUseCase(repository)

        val result = useCase(
            WasteEntry(
                wasteType = WasteType.COOKED_FOOD,
                weightKg = 0.0,
                dateMillis = 5_000L
            )
        )

        assertTrue(result.isFailure)
        assertTrue(repository.addedEntries.isEmpty())
    }

    @Test
    fun `addWasteEntry saves valid entry and emits it`() = runTest {
        val repository = FakeWasteRepository()
        val useCase = AddWasteEntryUseCase(repository)
        val entry = WasteEntry(
            wasteType = WasteType.EGG_SHELLS,
            weightKg = 0.4,
            dateMillis = 5_000L
        )

        val result = useCase(entry)

        assertTrue(result.isSuccess)
        assertEquals(1, repository.addedEntries.size)
        assertNotNull(repository.observeEntries().first().firstOrNull { it.id == result.getOrNull() })
    }

    @Test
    fun `addWasteEntry preserves fermenting method and entry status`() = runTest {
        val repository = FakeWasteRepository()
        val useCase = AddWasteEntryUseCase(repository)
        val entry = WasteEntry(
            wasteType = WasteType.COFFEE_GROUNDS,
            weightKg = 0.6,
            dateMillis = 5_000L,
            notes = "Bokashi bucket",
            compostingMethod = CompostingMethod.BOKASHI,
            status = WasteEntryStatus.COMPOSTING
        )

        val result = useCase(entry)

        assertTrue(result.isSuccess)
        val saved = repository.getEntry(result.getOrThrow())
        assertEquals(CompostingMethod.BOKASHI, saved?.compostingMethod)
        assertEquals(WasteEntryStatus.COMPOSTING, saved?.status)
        assertEquals("Bokashi bucket", saved?.notes)
    }

    @Test
    fun `waste repository exposes aggregates status updates and range totals`() = runTest {
        val repository = FakeWasteRepository(sampleEntries)

        val aggregate = repository.observeAggregate().first()
        assertEquals(2, aggregate.entryCount)
        assertEquals(2.0, aggregate.totalWeightKg, 0.0001)
        assertEquals(1.0, aggregate.averageWeightKg, 0.0001)
        assertEquals(0.75, aggregate.minWeightKg, 0.0001)
        assertEquals(1.25, aggregate.maxWeightKg, 0.0001)

        val categories = repository.observeAggregateByCategory().first()
        assertEquals(
            listOf(WasteType.VEGETABLE_SCRAPS, WasteType.FRUIT_PEELS),
            categories.map { it.wasteType }
        )

        repository.updateEntryStatus(1L, WasteEntryStatus.COMPOSTED)
        assertEquals(
            WasteEntryStatus.COMPOSTED,
            repository.observeEntriesByStatus(WasteEntryStatus.COMPOSTED).first().single().status
        )

        assertEquals(0.75, repository.getTotalWeightInRange(1_500L, 2_500L), 0.0001)
        assertEquals(1.25, repository.getTotalWeightInRange(1_000L, 2_000L), 0.0001)
    }

    @Test
    fun `deleteWasteEntry removes existing entry`() = runTest {
        val repository = FakeWasteRepository(sampleEntries)
        val useCase = DeleteWasteEntryUseCase(repository)

        val result = useCase(1L)

        assertTrue(result.isSuccess)
        assertEquals(listOf(2L), repository.observeEntries().first().map { it.id })
    }

    @Test
    fun `deleteWasteEntry rejects invalid id`() = runTest {
        val repository = FakeWasteRepository(sampleEntries)
        val useCase = DeleteWasteEntryUseCase(repository)

        val result = useCase(0L)

        assertTrue(result.isFailure)
        assertEquals(2, repository.observeEntries().first().size)
    }

    @Test
    fun `updateWasteEntry saves edits trims notes and preserves creation timestamp`() = runTest {
        val original = WasteEntry(
            id = 7L,
            wasteType = WasteType.VEGETABLE_SCRAPS,
            weightKg = 0.4,
            dateMillis = 1_000L,
            notes = "Old note",
            createdAtMillis = 123_456L,
            compostingMethod = CompostingMethod.COMPOST_BIN,
            status = WasteEntryStatus.LOGGED,
            updatedAtMillis = 123_456L
        )
        val repository = FakeWasteRepository(listOf(original))
        val useCase = UpdateWasteEntryUseCase(repository)

        val result = useCase(
            original.copy(
                wasteType = WasteType.TEA_LEAVES,
                weightKg = 0.75,
                dateMillis = 2_000L,
                notes = "  Updated note  ",
                createdAtMillis = 999L,
                compostingMethod = CompostingMethod.TERRACE,
                status = WasteEntryStatus.COMPOSTED
            )
        )

        assertTrue(result.isSuccess)
        val saved = repository.getEntry(7L)!!
        assertEquals(WasteType.TEA_LEAVES, saved.wasteType)
        assertEquals(0.75, saved.weightKg, 0.0001)
        assertEquals(2_000L, saved.dateMillis)
        assertEquals("Updated note", saved.notes)
        assertEquals(CompostingMethod.TERRACE, saved.compostingMethod)
        assertEquals(WasteEntryStatus.COMPOSTED, saved.status)
        assertEquals(123_456L, saved.createdAtMillis)
        assertTrue(saved.updatedAtMillis > 123_456L)
        assertEquals("Updated note", result.getOrThrow().notes)
    }

    @Test
    fun `updateWasteEntry rejects invalid edits and missing entries`() = runTest {
        val original = WasteEntry(
            id = 7L,
            wasteType = WasteType.VEGETABLE_SCRAPS,
            weightKg = 0.4,
            dateMillis = 1_000L,
            notes = "Old note",
            createdAtMillis = 123_456L
        )
        val repository = FakeWasteRepository(listOf(original))
        val useCase = UpdateWasteEntryUseCase(repository)

        val invalidEdits = listOf(
            original.copy(id = 0L),
            original.copy(id = 999L),
            original.copy(weightKg = 0.0),
            original.copy(weightKg = -1.0),
            original.copy(weightKg = Double.NaN),
            original.copy(dateMillis = 0L),
            original.copy(notes = "x".repeat(AddWasteEntryUseCase.MAX_NOTES_LENGTH + 1))
        )

        invalidEdits.forEach { edit ->
            assertTrue("Expected failure for $edit", useCase(edit).isFailure)
        }
        val unchanged = repository.getEntry(7L)!!
        assertEquals(0.4, unchanged.weightKg, 0.0001)
        assertEquals("Old note", unchanged.notes)
        assertEquals(1_000L, unchanged.dateMillis)
    }

    @Test
    fun `getWasteReport groups entries by waste type sorted by weight`() = runTest {
        val repository = FakeWasteRepository(
            sampleEntries + WasteEntry(
                id = 3L,
                wasteType = WasteType.VEGETABLE_SCRAPS,
                weightKg = 0.75,
                dateMillis = 3_000L
            )
        )
        val useCase = GetWasteReportUseCase(repository)

        val report = useCase().first()

        assertEquals(3, report.entryCount)
        assertEquals(2.75, report.totalWeightKg, 0.0001)
        assertEquals(2, report.breakdown.size)
        assertEquals(WasteType.VEGETABLE_SCRAPS, report.breakdown.first().wasteType)
        assertEquals(2.0, report.breakdown.first().totalWeightKg, 0.0001)
        assertEquals(2, report.breakdown.first().entryCount)
        assertEquals(2.0 / 2.75, report.breakdown.first().shareOfTotal.toDouble(), 0.001)
    }

    @Test
    fun `summary exposes weight of successfully composted entries only`() = runTest {
        val repository = FakeWasteRepository(
            listOf(
                WasteEntry(
                    id = 1L,
                    wasteType = WasteType.VEGETABLE_SCRAPS,
                    weightKg = 1.25,
                    dateMillis = 1_000L,
                    status = WasteEntryStatus.LOGGED
                ),
                WasteEntry(
                    id = 2L,
                    wasteType = WasteType.FRUIT_PEELS,
                    weightKg = 0.75,
                    dateMillis = 2_000L,
                    status = WasteEntryStatus.COMPOSTED
                ),
                WasteEntry(
                    id = 3L,
                    wasteType = WasteType.EGG_SHELLS,
                    weightKg = 0.5,
                    dateMillis = 3_000L,
                    status = WasteEntryStatus.COMPOSTED
                )
            )
        )

        val summary = GetWasteSummaryUseCase(repository)().first()

        assertEquals(3, summary.entryCount)
        assertEquals(2.5, summary.totalWeightKg, 0.0001)
        assertEquals(1.25, summary.compostedWeightKg, 0.0001)
        assertEquals(1.25, repository.observeCompostedWeight().first(), 0.0001)
    }

    @Test
    fun `addWasteEntry rejects negative and non finite weights`() = runTest {
        val repository = FakeWasteRepository()
        val useCase = AddWasteEntryUseCase(repository)

        assertTrue(
            useCase(
                WasteEntry(
                    wasteType = WasteType.DRY_LEAVES,
                    weightKg = -0.5,
                    dateMillis = 5_000L
                )
            ).isFailure
        )
        assertTrue(
            useCase(
                WasteEntry(
                    wasteType = WasteType.DRY_LEAVES,
                    weightKg = Double.NaN,
                    dateMillis = 5_000L
                )
            ).isFailure
        )
        assertTrue(
            useCase(
                WasteEntry(
                    wasteType = WasteType.DRY_LEAVES,
                    weightKg = 0.5,
                    dateMillis = 5_000L,
                    notes = "x".repeat(AddWasteEntryUseCase.MAX_NOTES_LENGTH + 1)
                )
            ).isFailure
        )
        assertTrue(repository.addedEntries.isEmpty())
    }

    @Test
    fun `addWasteEntry trims notes before saving`() = runTest {
        val repository = FakeWasteRepository()
        val useCase = AddWasteEntryUseCase(repository)

        val result = useCase(
            WasteEntry(
                wasteType = WasteType.TEA_LEAVES,
                weightKg = 0.3,
                dateMillis = 5_000L,
                notes = "  Used tea leaves  ",
                compostingMethod = CompostingMethod.TERRACE
            )
        )

        assertTrue(result.isSuccess)
        val saved = repository.getEntry(result.getOrThrow())
        assertEquals("Used tea leaves", saved?.notes)
        assertEquals(CompostingMethod.TERRACE, saved?.compostingMethod)
    }

    @Test
    fun `waste categories cover every requested organic waste type`() {
        val requiredNames = listOf(
            "VEGETABLE_SCRAPS",
            "FRUIT_PEELS",
            "COFFEE_GROUNDS",
            "TEA_LEAVES",
            "EGG_SHELLS",
            "DRY_LEAVES",
            "GARDEN_WASTE",
            "OTHER"
        )
        val actualNames = WasteType.entries.map { it.name }
        assertTrue(actualNames.containsAll(requiredNames))
        assertEquals("Vegetable peels", WasteType.VEGETABLE_SCRAPS.displayName)
        assertEquals("Fruit peels", WasteType.FRUIT_PEELS.displayName)
        assertEquals("Coffee grounds", WasteType.COFFEE_GROUNDS.displayName)
        assertEquals("Tea leaves", WasteType.TEA_LEAVES.displayName)
        assertEquals("Eggshells", WasteType.EGG_SHELLS.displayName)
        assertEquals("Dry leaves", WasteType.DRY_LEAVES.displayName)
        assertEquals("Garden waste", WasteType.GARDEN_WASTE.displayName)
        assertEquals("Other organic waste", WasteType.OTHER.displayName)
        assertEquals(WasteType.TEA_LEAVES, WasteType.fromStoredValue("TEA_LEAVES"))
        assertEquals(WasteType.DRY_LEAVES, WasteType.fromStoredValue("DRY_LEAVES"))
    }

    @Test
    fun `composting methods support bin bucket vermicomposting and terrace`() {
        assertEquals(
            listOf("Compost bin", "Bucket", "Vermicomposting", "Terrace"),
            CompostingMethod.entries.take(4).map { it.displayName }
        )
        assertEquals(CompostingMethod.BUCKET, CompostingMethod.fromStoredValue("BUCKET"))
        assertEquals(CompostingMethod.TERRACE, CompostingMethod.fromStoredValue("TERRACE"))
        assertEquals(
            CompostingMethod.VERMICOMPOST,
            CompostingMethod.fromStoredValue("VERMICOMPOST")
        )
        assertEquals(CompostingMethod.COMPOST_BIN, CompostingMethod.fromStoredValue(null))
    }

    @Test
    fun `clearWasteEntries removes every entry`() = runTest {
        val repository = FakeWasteRepository(sampleEntries)
        val useCase = ClearWasteEntriesUseCase(repository)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertTrue(repository.observeEntries().first().isEmpty())
    }

    @Test
    fun `compost guide provides useful topics`() {
        val topics = GetCompostGuideUseCase()()

        assertTrue(topics.size >= 4)
        assertTrue(topics.all { it.title.isNotBlank() && it.tips.isNotEmpty() })
    }
}

private class FakeWasteRepository(
    initialEntries: List<WasteEntry> = emptyList()
) : WasteRepository {

    private val entries = MutableStateFlow(initialEntries)
    private var nextId = (initialEntries.maxOfOrNull { it.id } ?: 0L) + 1L
    val addedEntries = mutableListOf<WasteEntry>()

    override fun observeEntries(): Flow<List<WasteEntry>> = entries

    override suspend fun getEntry(id: Long): WasteEntry? =
        entries.value.firstOrNull { it.id == id }

    override suspend fun addEntry(entry: WasteEntry): Long {
        val newEntry = entry.copy(id = nextId++)
        addedEntries += newEntry
        entries.value = entries.value + newEntry
        return newEntry.id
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
