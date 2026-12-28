package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetWasteSummaryUseCase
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
class WasteEntryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: ViewModelFakeWasteRepository
    private lateinit var viewModel: WasteEntryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = ViewModelFakeWasteRepository()
        viewModel = WasteEntryViewModel(
            getWasteEntries = GetWasteEntriesUseCase(repository),
            addWasteEntry = AddWasteEntryUseCase(repository),
            deleteWasteEntry = DeleteWasteEntryUseCase(repository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun currentState(): WasteEntryUiState =
        viewModel.uiState.first { !it.isLoading }

    @Test
    fun `form starts with today default method and unchecked composted box`() = runTest(testDispatcher) {
        val state = currentState()

        assertEquals(WasteType.VEGETABLE_SCRAPS, state.selectedWasteType)
        assertEquals(CompostingMethod.COMPOST_BIN, state.selectedCompostingMethod)
        assertEquals(DateUtils.startOfDayMillis(LocalDate.now()), state.selectedDateMillis)
        assertFalse(state.successfullyComposted)
        assertTrue(state.entries.isEmpty())
        assertNull(state.weightError)
        assertNull(state.dateError)
    }

    @Test
    fun `weight input prevents negative values and keeps a single decimal point`() =
        runTest(testDispatcher) {
            viewModel.onWeightChange("-2.5")
            var state = currentState()
            assertEquals("", state.weightInput)
            assertEquals("Quantity cannot be negative.", state.weightError)

            viewModel.saveEntry()
            advanceUntilIdle()
            assertTrue(repository.entries.value.isEmpty())

            viewModel.onWeightChange("1.2.3kg")
            state = currentState()
            assertEquals("1.23", state.weightInput)
            assertNull(state.weightError)
        }

    @Test
    fun `save stores category quantity date method notes and composted status`() =
        runTest(testDispatcher) {
            val selectedDate = DateUtils.startOfDayMillis(LocalDate.now().minusDays(2))
            viewModel.onWasteTypeSelected(WasteType.TEA_LEAVES)
            viewModel.onWeightChange("0.45")
            viewModel.onDateSelected(selectedDate)
            viewModel.onCompostingMethodSelected(CompostingMethod.VERMICOMPOST)
            viewModel.onNotesChange("  Used tea leaves  ")
            viewModel.onSuccessfullyCompostedChange(true)

            viewModel.saveEntry()
            advanceUntilIdle()

            val saved = repository.entries.value.single()
            assertEquals(WasteType.TEA_LEAVES, saved.wasteType)
            assertEquals(0.45, saved.weightKg, 0.0001)
            assertEquals(selectedDate, saved.dateMillis)
            assertEquals(CompostingMethod.VERMICOMPOST, saved.compostingMethod)
            assertEquals("Used tea leaves", saved.notes)
            assertEquals(WasteEntryStatus.COMPOSTED, saved.status)

            val state = currentState()
            assertEquals("", state.weightInput)
            assertEquals("", state.notesInput)
            assertFalse(state.successfullyComposted)
            assertEquals("Waste entry saved as successfully composted.", state.message)
            assertEquals(1, state.entries.size)
            assertEquals(1, state.entries.single().id)

            val summary = GetWasteSummaryUseCase(repository)().first()
            assertEquals(1, summary.entryCount)
            assertEquals(0.45, summary.totalWeightKg, 0.0001)
            assertEquals(0.45, summary.compostedWeightKg, 0.0001)
        }

    @Test
    fun `save without checkbox stores entry as logged and keeps method selection`() =
        runTest(testDispatcher) {
            viewModel.onWasteTypeSelected(WasteType.DRY_LEAVES)
            viewModel.onWeightChange("1.25")
            viewModel.onCompostingMethodSelected(CompostingMethod.TERRACE)

            viewModel.saveEntry()
            advanceUntilIdle()

            val saved = repository.entries.value.single()
            assertEquals(WasteType.DRY_LEAVES, saved.wasteType)
            assertEquals(1.25, saved.weightKg, 0.0001)
            assertEquals(CompostingMethod.TERRACE, saved.compostingMethod)
            assertEquals(WasteEntryStatus.LOGGED, saved.status)
            assertEquals("Waste entry saved.", currentState().message)

            val state = currentState()
            assertEquals("", state.weightInput)
            assertEquals(CompostingMethod.TERRACE, state.selectedCompostingMethod)
            val summary = GetWasteSummaryUseCase(repository)().first()
            assertEquals(0.0, summary.compostedWeightKg, 0.0001)
        }

    @Test
    fun `save rejects blank zero too small too large and future dated input`() =
        runTest(testDispatcher) {
            viewModel.saveEntry()
            assertEquals("Quantity is required.", currentState().weightError)

            viewModel.onWeightChange("0")
            viewModel.saveEntry()
            assertEquals("Quantity must be greater than zero.", currentState().weightError)

            viewModel.onWeightChange("0.001")
            viewModel.saveEntry()
            assertEquals("Quantity must be at least 0.01 kg.", currentState().weightError)

            viewModel.onWeightChange("150")
            viewModel.saveEntry()
            assertEquals("Quantity cannot exceed 100 kg.", currentState().weightError)

            viewModel.onWeightChange("0.5")
            viewModel.onDateSelected(DateUtils.startOfDayMillis(LocalDate.now().plusDays(1)))
            viewModel.saveEntry()
            assertEquals("Waste date cannot be in the future.", currentState().dateError)

            viewModel.onDateSelected(0L)
            viewModel.saveEntry()
            assertEquals("Select a valid waste date.", currentState().dateError)

            advanceUntilIdle()
            assertTrue(repository.entries.value.isEmpty())
        }

    @Test
    fun `notes are limited and message can be consumed`() = runTest(testDispatcher) {
        viewModel.onNotesChange("x".repeat(300))
        assertEquals(240, currentState().notesInput.length)

        viewModel.onWeightChange("0.5")
        viewModel.saveEntry()
        advanceUntilIdle()
        assertNotNull(currentState().message)

        viewModel.consumeMessage()
        assertNull(currentState().message)
    }

    @Test
    fun `delete removes saved entry from the list and updates summary`() =
        runTest(testDispatcher) {
            viewModel.onWasteTypeSelected(WasteType.EGG_SHELLS)
            viewModel.onWeightChange("0.2")
            viewModel.saveEntry()
            advanceUntilIdle()
            val savedId = repository.entries.value.single().id

            viewModel.deleteEntry(savedId)
            advanceUntilIdle()

            assertTrue(repository.entries.value.isEmpty())
            assertTrue(currentState().entries.isEmpty())
            assertEquals("Waste entry deleted.", currentState().message)
            assertEquals(0, GetWasteSummaryUseCase(repository)().first().entryCount)
        }
}

private class ViewModelFakeWasteRepository : WasteRepository {

    private val _entries = MutableStateFlow<List<WasteEntry>>(emptyList())
    private var nextId = 1L
    val entries: MutableStateFlow<List<WasteEntry>> = _entries

    override fun observeEntries(): Flow<List<WasteEntry>> = _entries

    override suspend fun getEntry(id: Long): WasteEntry? =
        _entries.value.firstOrNull { it.id == id }

    override suspend fun addEntry(entry: WasteEntry): Long {
        val saved = entry.copy(id = nextId++)
        _entries.value = (_entries.value + saved)
            .sortedWith(compareByDescending<WasteEntry> { it.dateMillis }.thenByDescending { it.id })
        return saved.id
    }

    override suspend fun updateEntry(entry: WasteEntry) {
        _entries.value = _entries.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun deleteEntry(entry: WasteEntry) {
        _entries.value = _entries.value.filterNot { it.id == entry.id }
    }

    override suspend fun deleteEntryById(id: Long) {
        _entries.value = _entries.value.filterNot { it.id == id }
    }

    override suspend fun clearAllEntries() {
        _entries.value = emptyList()
    }
}
