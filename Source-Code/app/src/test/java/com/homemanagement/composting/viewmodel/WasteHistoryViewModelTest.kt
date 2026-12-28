package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetWasteReportUseCase
import com.homemanagement.composting.usecase.GetWasteSummaryUseCase
import com.homemanagement.composting.usecase.UpdateWasteEntryUseCase
import com.homemanagement.composting.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

@OptIn(ExperimentalCoroutinesApi::class)
class WasteHistoryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val today: LocalDate = LocalDate.of(2026, 12, 28)
    private lateinit var repository: HistoryFakeWasteRepository
    private lateinit var viewModel: WasteHistoryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = HistoryFakeWasteRepository()
        viewModel = createViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): WasteHistoryViewModel = WasteHistoryViewModel(
        getWasteEntries = GetWasteEntriesUseCase(repository),
        updateWasteEntry = UpdateWasteEntryUseCase(repository),
        deleteWasteEntry = DeleteWasteEntryUseCase(repository),
        todayProvider = { today }
    )

    private fun day(offsetDays: Long): Long =
        DateUtils.startOfDayMillis(today.plusDays(offsetDays))

    private fun entry(
        id: Long,
        wasteType: WasteType,
        weightKg: Double,
        dateMillis: Long,
        method: CompostingMethod = CompostingMethod.COMPOST_BIN,
        status: WasteEntryStatus = WasteEntryStatus.LOGGED,
        notes: String = "",
        createdAtMillis: Long = 1_000L + id
    ): WasteEntry = WasteEntry(
        id = id,
        wasteType = wasteType,
        weightKg = weightKg,
        dateMillis = dateMillis,
        notes = notes,
        createdAtMillis = createdAtMillis,
        compostingMethod = method,
        status = status,
        updatedAtMillis = createdAtMillis
    )

    private fun sampleEntries(): List<WasteEntry> = listOf(
        entry(
            id = 1L,
            wasteType = WasteType.VEGETABLE_SCRAPS,
            weightKg = 1.2,
            dateMillis = day(-10),
            method = CompostingMethod.COMPOST_BIN,
            status = WasteEntryStatus.LOGGED,
            notes = "Peels from lunch"
        ),
        entry(
            id = 2L,
            wasteType = WasteType.TEA_LEAVES,
            weightKg = 0.3,
            dateMillis = day(0),
            method = CompostingMethod.VERMICOMPOST,
            status = WasteEntryStatus.COMPOSTED,
            notes = "Used tea leaves"
        ),
        entry(
            id = 3L,
            wasteType = WasteType.FRUIT_PEELS,
            weightKg = 0.6,
            dateMillis = day(-2),
            method = CompostingMethod.BUCKET,
            status = WasteEntryStatus.COMPOSTING,
            notes = "Banana peels"
        ),
        entry(
            id = 4L,
            wasteType = WasteType.COFFEE_GROUNDS,
            weightKg = 0.2,
            dateMillis = day(-40),
            method = CompostingMethod.TERRACE,
            status = WasteEntryStatus.LOGGED,
            notes = ""
        ),
        entry(
            id = 5L,
            wasteType = WasteType.EGG_SHELLS,
            weightKg = 0.1,
            dateMillis = day(-35),
            method = CompostingMethod.COMPOST_BIN,
            status = WasteEntryStatus.COMPOSTED,
            notes = "Crushed shells"
        )
    )

    private suspend fun currentState(): WasteHistoryUiState =
        viewModel.uiState.first { !it.isLoading }

    @Test
    fun `history lists all fields sorted newest first`() = runTest(testDispatcher) {
        repository.seed(sampleEntries())

        val state = currentState()

        assertFalse(state.isLoading)
        assertEquals(5, state.totalEntryCount)
        assertEquals(listOf(2L, 3L, 1L, 5L, 4L), state.entries.map { it.id })
        assertEquals(WasteHistorySortOrder.NEWEST_FIRST, state.sortOrder)
        assertFalse(state.hasActiveFilters)

        val newest = state.entries.first()
        assertEquals(WasteType.TEA_LEAVES, newest.wasteType)
        assertEquals(0.3, newest.weightKg, 0.0001)
        assertEquals(day(0), newest.dateMillis)
        assertEquals(CompostingMethod.VERMICOMPOST, newest.compostingMethod)
        assertEquals(WasteEntryStatus.COMPOSTED, newest.status)
        assertEquals("Used tea leaves", newest.notes)

        val oldest = state.entries.last()
        assertEquals(WasteType.COFFEE_GROUNDS, oldest.wasteType)
        assertEquals("", oldest.notes)
        assertEquals(CompostingMethod.TERRACE, oldest.compostingMethod)
    }

    @Test
    fun `date sort toggles between newest and oldest first`() = runTest(testDispatcher) {
        repository.seed(sampleEntries())

        assertEquals(listOf(2L, 3L, 1L, 5L, 4L), currentState().entries.map { it.id })

        viewModel.toggleSortOrder()
        var state = currentState()
        assertEquals(WasteHistorySortOrder.OLDEST_FIRST, state.sortOrder)
        assertEquals(listOf(4L, 5L, 1L, 3L, 2L), state.entries.map { it.id })

        viewModel.toggleSortOrder()
        state = currentState()
        assertEquals(WasteHistorySortOrder.NEWEST_FIRST, state.sortOrder)
        assertEquals(listOf(2L, 3L, 1L, 5L, 4L), state.entries.map { it.id })
    }

    @Test
    fun `category search matches display names case insensitively and clears`() =
        runTest(testDispatcher) {
            repository.seed(sampleEntries())

            viewModel.onSearchQueryChange("  TEA ")
            var state = currentState()
            assertEquals("  TEA ", state.searchQuery)
            assertEquals(listOf(2L), state.entries.map { it.id })
            assertEquals(5, state.totalEntryCount)
            assertTrue(state.hasActiveFilters)

            viewModel.onSearchQueryChange("peels")
            state = currentState()
            assertEquals(listOf(3L, 1L), state.entries.map { it.id })

            viewModel.onSearchQueryChange("not-a-category")
            state = currentState()
            assertTrue(state.entries.isEmpty())
            assertEquals(5, state.totalEntryCount)

            viewModel.onSearchQueryChange("x".repeat(80))
            assertEquals(60, currentState().searchQuery.length)

            viewModel.clearFilters()
            state = currentState()
            assertEquals("", state.searchQuery)
            assertEquals(5, state.entries.size)
            assertFalse(state.hasActiveFilters)
        }

    @Test
    fun `category and quick date filters combine and clear`() = runTest(testDispatcher) {
        repository.seed(sampleEntries())

        viewModel.onCategorySelected(WasteType.EGG_SHELLS)
        var state = currentState()
        assertEquals(WasteType.EGG_SHELLS, state.selectedCategory)
        assertEquals(listOf(5L), state.entries.map { it.id })

        viewModel.onCategorySelected(WasteType.FRUIT_PEELS)
        viewModel.onDateFilterSelected(WasteHistoryDateFilter.TODAY)
        state = currentState()
        assertEquals(WasteHistoryDateFilter.TODAY, state.dateFilter)
        assertTrue(state.entries.isEmpty())

        viewModel.onDateFilterSelected(WasteHistoryDateFilter.LAST_7_DAYS)
        state = currentState()
        assertEquals(listOf(3L), state.entries.map { it.id })
        assertTrue(state.hasActiveFilters)

        viewModel.onCategorySelected(null)
        viewModel.onDateFilterSelected(WasteHistoryDateFilter.LAST_30_DAYS)
        state = currentState()
        assertNull(state.selectedCategory)
        assertEquals(listOf(2L, 3L, 1L), state.entries.map { it.id })

        viewModel.onDateFilterSelected(WasteHistoryDateFilter.LAST_7_DAYS)
        assertEquals(listOf(2L, 3L), currentState().entries.map { it.id })

        viewModel.onDateFilterSelected(WasteHistoryDateFilter.ALL)
        state = currentState()
        assertEquals(5, state.entries.size)
        assertFalse(state.hasActiveFilters)
    }

    @Test
    fun `custom date range is inclusive normalizes dates and flags reversed ranges`() =
        runTest(testDispatcher) {
            repository.seed(
                listOf(
                    entry(1L, WasteType.TEA_LEAVES, 1.0, day(-10)),
                    entry(2L, WasteType.DRY_LEAVES, 2.0, day(-9)),
                    entry(3L, WasteType.GARDEN_WASTE, 3.0, day(-8)),
                    entry(4L, WasteType.FRUIT_PEELS, 4.0, day(0))
                )
            )

            viewModel.onCustomStartDateSelected(day(-10) + 3_600_000L)
            viewModel.onCustomEndDateSelected(day(-8))
            var state = currentState()
            assertEquals(WasteHistoryDateFilter.CUSTOM, state.dateFilter)
            assertEquals(day(-10), state.customStartDateMillis)
            assertEquals(day(-8), state.customEndDateMillis)
            assertNull(state.customDateError)
            assertEquals(listOf(3L, 2L, 1L), state.entries.map { it.id })

            viewModel.onCustomStartDateSelected(day(-1))
            state = currentState()
            assertNotNull(state.customDateError)
            assertTrue(state.entries.isEmpty())

            viewModel.onCustomEndDateSelected(day(0))
            state = currentState()
            assertNull(state.customDateError)
            assertEquals(listOf(4L), state.entries.map { it.id })

            viewModel.clearFilters()
            state = currentState()
            assertNull(state.customStartDateMillis)
            assertNull(state.customEndDateMillis)
            assertNull(state.customDateError)
            assertEquals(WasteHistoryDateFilter.ALL, state.dateFilter)
            assertEquals(4, state.entries.size)
        }

    @Test
    fun `edit form saves changes and refreshes history reports and summary`() =
        runTest(testDispatcher) {
            val original = entry(
                id = 7L,
                wasteType = WasteType.VEGETABLE_SCRAPS,
                weightKg = 1.2,
                dateMillis = day(-3),
                method = CompostingMethod.COMPOST_BIN,
                status = WasteEntryStatus.LOGGED,
                notes = "Old note",
                createdAtMillis = 555L
            )
            repository.seed(original)

            viewModel.onEditEntry(original)
            var state = currentState()
            val openedForm = state.editForm
            assertNotNull(openedForm)
            assertEquals(7L, openedForm!!.entryId)
            assertEquals(WasteType.VEGETABLE_SCRAPS, openedForm.wasteType)
            assertEquals("1.2", openedForm.quantityInput)
            assertEquals(day(-3), openedForm.dateMillis)
            assertEquals(CompostingMethod.COMPOST_BIN, openedForm.compostingMethod)
            assertEquals(WasteEntryStatus.LOGGED, openedForm.status)
            assertEquals("Old note", openedForm.notesInput)
            assertEquals(555L, openedForm.originalCreatedAtMillis)

            viewModel.onEditWasteTypeSelected(WasteType.TEA_LEAVES)
            viewModel.onEditQuantityChange("0.75")
            viewModel.onEditDateSelected(day(-1))
            viewModel.onEditCompostingMethodSelected(CompostingMethod.TERRACE)
            viewModel.onEditStatusSelected(WasteEntryStatus.COMPOSTED)
            viewModel.onEditNotesChange("  Updated note  ")
            viewModel.saveEdit()
            advanceUntilIdle()

            state = currentState()
            assertNull(state.editForm)
            assertEquals("Waste entry updated.", state.message)

            val saved = repository.entries.value.single()
            assertEquals(WasteType.TEA_LEAVES, saved.wasteType)
            assertEquals(0.75, saved.weightKg, 0.0001)
            assertEquals(day(-1), saved.dateMillis)
            assertEquals(CompostingMethod.TERRACE, saved.compostingMethod)
            assertEquals(WasteEntryStatus.COMPOSTED, saved.status)
            assertEquals("Updated note", saved.notes)
            assertEquals(555L, saved.createdAtMillis)
            assertTrue(saved.updatedAtMillis > 555L)

            val listed = state.entries.single()
            assertEquals(WasteType.TEA_LEAVES, listed.wasteType)
            assertEquals(0.75, listed.weightKg, 0.0001)
            assertEquals(WasteEntryStatus.COMPOSTED, listed.status)
            assertEquals("Updated note", listed.notes)

            val report = GetWasteReportUseCase(repository)().first()
            assertEquals(1, report.entryCount)
            assertEquals(0.75, report.totalWeightKg, 0.0001)
            assertEquals(WasteType.TEA_LEAVES, report.breakdown.single().wasteType)
            assertEquals(0.75, report.breakdown.single().totalWeightKg, 0.0001)

            val summary = GetWasteSummaryUseCase(repository)().first()
            assertEquals(1, summary.entryCount)
            assertEquals(0.75, summary.totalWeightKg, 0.0001)
            assertEquals(0.75, summary.compostedWeightKg, 0.0001)
        }

    @Test
    fun `edit form blocks negative invalid quantities and future dates`() =
        runTest(testDispatcher) {
            val original = entry(
                id = 3L,
                wasteType = WasteType.DRY_LEAVES,
                weightKg = 1.0,
                dateMillis = day(-2),
                notes = "Original"
            )
            repository.seed(original)
            viewModel.onEditEntry(original)
            assertEquals("1", currentState().editForm!!.quantityInput)

            viewModel.onEditQuantityChange("-2.5")
            var form = currentState().editForm!!
            assertEquals("", form.quantityInput)
            assertEquals("Quantity cannot be negative.", form.quantityError)

            viewModel.onEditQuantityChange("1.2.3kg")
            form = currentState().editForm!!
            assertEquals("1.23", form.quantityInput)
            assertNull(form.quantityError)

            viewModel.onEditQuantityChange("0")
            viewModel.saveEdit()
            advanceUntilIdle()
            form = currentState().editForm!!
            assertEquals("Quantity must be greater than zero.", form.quantityError)
            assertEquals(1.0, repository.entries.value.single().weightKg, 0.0001)

            viewModel.onEditQuantityChange("150")
            viewModel.saveEdit()
            advanceUntilIdle()
            assertEquals("Quantity cannot exceed 100 kg.", currentState().editForm!!.quantityError)

            viewModel.onEditQuantityChange("0.001")
            viewModel.saveEdit()
            advanceUntilIdle()
            assertEquals(
                "Quantity must be at least 0.01 kg.",
                currentState().editForm!!.quantityError
            )

            viewModel.onEditQuantityChange("")
            viewModel.saveEdit()
            advanceUntilIdle()
            assertEquals("Quantity is required.", currentState().editForm!!.quantityError)

            viewModel.onEditQuantityChange("2.0")
            viewModel.onEditDateSelected(day(1))
            viewModel.saveEdit()
            advanceUntilIdle()
            form = currentState().editForm!!
            assertEquals("Waste date cannot be in the future.", form.dateError)
            assertEquals(1.0, repository.entries.value.single().weightKg, 0.0001)
            assertEquals(day(-2), repository.entries.value.single().dateMillis)

            viewModel.onEditDismiss()
            assertNull(currentState().editForm)
            assertEquals("Original", repository.entries.value.single().notes)
        }

    @Test
    fun `edit save failure keeps form open with an error`() = runTest(testDispatcher) {
        val original = entry(
            id = 4L,
            wasteType = WasteType.COFFEE_GROUNDS,
            weightKg = 0.5,
            dateMillis = day(-1)
        )
        repository.seed(original)
        repository.failUpdates = true
        viewModel.onEditEntry(original)
        viewModel.onEditQuantityChange("0.8")
        viewModel.onEditNotesChange("Attempted edit")

        viewModel.saveEdit()
        advanceUntilIdle()

        val state = currentState()
        val form = state.editForm
        assertNotNull(form)
        assertFalse(form!!.isSaving)
        assertEquals("Database update failed.", form.saveError)
        assertNull(state.message)
        assertEquals(0.5, repository.entries.value.single().weightKg, 0.0001)
        assertEquals("", repository.entries.value.single().notes)
    }

    @Test
    fun `delete waits for confirmation and refreshes history and reports`() =
        runTest(testDispatcher) {
            val first = entry(
                id = 1L,
                wasteType = WasteType.VEGETABLE_SCRAPS,
                weightKg = 1.5,
                dateMillis = day(-2),
                notes = "First"
            )
            val second = entry(
                id = 2L,
                wasteType = WasteType.TEA_LEAVES,
                weightKg = 0.5,
                dateMillis = day(-1),
                status = WasteEntryStatus.COMPOSTED,
                notes = "Second"
            )
            repository.seed(listOf(first, second))
            assertEquals(2, currentState().entries.size)

            viewModel.onEditEntry(first)
            viewModel.requestDelete(first)
            var state = currentState()
            assertEquals(1L, state.pendingDelete?.id)
            assertEquals(2, repository.entries.value.size)

            viewModel.dismissDelete()
            state = currentState()
            assertNull(state.pendingDelete)
            assertEquals(2, repository.entries.value.size)
            assertNotNull(state.editForm)

            viewModel.requestDelete(first)
            viewModel.confirmDelete()
            advanceUntilIdle()

            state = currentState()
            assertNull(state.pendingDelete)
            assertNull(state.editForm)
            assertEquals("Waste entry deleted.", state.message)
            assertEquals(listOf(2L), repository.entries.value.map { it.id })
            assertEquals(1, state.totalEntryCount)
            assertEquals(listOf(2L), state.entries.map { it.id })

            val report = GetWasteReportUseCase(repository)().first()
            assertEquals(1, report.entryCount)
            assertEquals(0.5, report.totalWeightKg, 0.0001)
            assertEquals(WasteType.TEA_LEAVES, report.breakdown.single().wasteType)

            val summary = GetWasteSummaryUseCase(repository)().first()
            assertEquals(1, summary.entryCount)
            assertEquals(0.5, summary.totalWeightKg, 0.0001)
            assertEquals(0.5, summary.compostedWeightKg, 0.0001)
        }

    @Test
    fun `delete failure reports an error and keeps the entry`() = runTest(testDispatcher) {
        val original = entry(
            id = 5L,
            wasteType = WasteType.GARDEN_WASTE,
            weightKg = 1.0,
            dateMillis = day(0)
        )
        repository.seed(original)
        repository.failDeletes = true

        viewModel.requestDelete(original)
        viewModel.confirmDelete()
        advanceUntilIdle()

        val state = currentState()
        assertNull(state.pendingDelete)
        assertEquals("Database delete failed.", state.message)
        assertEquals(listOf(5L), state.entries.map { it.id })
        assertEquals(1, repository.entries.value.size)
    }

    @Test
    fun `a recreated view model restores persisted history and edits`() =
        runTest(testDispatcher) {
            val original = entry(
                id = 9L,
                wasteType = WasteType.FRUIT_PEELS,
                weightKg = 0.4,
                dateMillis = day(-4),
                notes = "Before edit",
                createdAtMillis = 777L
            )
            repository.seed(original)
            viewModel.onEditEntry(original)
            viewModel.onEditWasteTypeSelected(WasteType.OTHER)
            viewModel.onEditQuantityChange("2.5")
            viewModel.onEditCompostingMethodSelected(CompostingMethod.BUCKET)
            viewModel.onEditStatusSelected(WasteEntryStatus.COMPOSTED)
            viewModel.onEditNotesChange("Persisted edit")
            viewModel.saveEdit()
            advanceUntilIdle()

            val recreated = createViewModel()
            val restored = recreated.uiState.first { !it.isLoading }

            assertEquals(1, restored.totalEntryCount)
            val entry = restored.entries.single()
            assertEquals(9L, entry.id)
            assertEquals(WasteType.OTHER, entry.wasteType)
            assertEquals(2.5, entry.weightKg, 0.0001)
            assertEquals(day(-4), entry.dateMillis)
            assertEquals(CompostingMethod.BUCKET, entry.compostingMethod)
            assertEquals(WasteEntryStatus.COMPOSTED, entry.status)
            assertEquals("Persisted edit", entry.notes)
            assertEquals(777L, entry.createdAtMillis)
        }
}

private class HistoryFakeWasteRepository(
    initialEntries: List<WasteEntry> = emptyList()
) : WasteRepository {

    private val _entries = MutableStateFlow(initialEntries)
    private var nextId = (initialEntries.maxOfOrNull { it.id } ?: 0L) + 1L
    val entries: MutableStateFlow<List<WasteEntry>> = _entries
    var failUpdates = false
    var failDeletes = false

    fun seed(entries: List<WasteEntry>) {
        _entries.value = entries
        nextId = (entries.maxOfOrNull { it.id } ?: 0L) + 1L
    }

    fun seed(vararg entries: WasteEntry) {
        seed(entries.toList())
    }

    override fun observeEntries(): Flow<List<WasteEntry>> = _entries

    override suspend fun getEntry(id: Long): WasteEntry? =
        _entries.value.firstOrNull { it.id == id }

    override suspend fun addEntry(entry: WasteEntry): Long {
        val saved = entry.copy(id = nextId++)
        _entries.value = _entries.value + saved
        return saved.id
    }

    override suspend fun updateEntry(entry: WasteEntry) {
        if (failUpdates) error("Database update failed.")
        _entries.value = _entries.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun deleteEntry(entry: WasteEntry) {
        if (failDeletes) error("Database delete failed.")
        _entries.value = _entries.value.filterNot { it.id == entry.id }
    }

    override suspend fun deleteEntryById(id: Long) {
        if (failDeletes) error("Database delete failed.")
        _entries.value = _entries.value.filterNot { it.id == id }
    }

    override suspend fun clearAllEntries() {
        _entries.value = emptyList()
    }
}
