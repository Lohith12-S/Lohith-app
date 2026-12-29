package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.SetupChecklistRepository
import com.homemanagement.composting.usecase.GetCompostSetupGuideUseCase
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

@OptIn(ExperimentalCoroutinesApi::class)
class CompostSetupGuideViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `toggling checklist items updates progress and step completion`() = runTest {
        val repository = FakeSetupChecklistRepository()
        val useCase = GetCompostSetupGuideUseCase()
        val viewModel = CompostSetupGuideViewModel(useCase, repository)
        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val firstStep = viewModel.uiState.value.steps.first()
        assertEquals(firstStep.id, viewModel.uiState.value.expandedStepId)
        assertEquals(0, viewModel.uiState.value.completedStepsCount)

        // Check first item of step 1 (incomplete step)
        viewModel.toggleChecklistItem(firstStep.checklist.first().id)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.checkedChecklistItems)
        assertFalse(viewModel.uiState.value.isStepCompleted(firstStep))

        // Check remaining items of step 1 -> step completes
        firstStep.checklist.drop(1).forEach { item ->
            viewModel.toggleChecklistItem(item.id)
        }
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isStepCompleted(firstStep))
        assertEquals(1, viewModel.uiState.value.completedStepsCount)

        // Uncheck one item -> step is no longer complete
        viewModel.toggleChecklistItem(firstStep.checklist.first().id)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isStepCompleted(firstStep))
        assertEquals(0, viewModel.uiState.value.completedStepsCount)

        collector.cancel()
    }

    @Test
    fun `toggleStepCompletion marks whole step done and undone`() = runTest {
        val repository = FakeSetupChecklistRepository()
        val viewModel = CompostSetupGuideViewModel(GetCompostSetupGuideUseCase(), repository)
        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val secondStep = viewModel.uiState.value.steps[1]
        viewModel.toggleStepCompletion(secondStep)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isStepCompleted(secondStep))
        assertEquals(1, viewModel.uiState.value.completedStepsCount)

        viewModel.toggleStepCompletion(secondStep)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isStepCompleted(secondStep))
        assertEquals(0, viewModel.uiState.value.completedChecklistCount(secondStep))

        collector.cancel()
    }

    @Test
    fun `expand, selectStep and reset dialog work as expected`() = runTest {
        val repository = FakeSetupChecklistRepository()
        val viewModel = CompostSetupGuideViewModel(GetCompostSetupGuideUseCase(), repository)
        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val firstStep = viewModel.uiState.value.steps.first()
        val thirdStep = viewModel.uiState.value.steps[2]

        viewModel.toggleExpandedStep(firstStep.id)
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.expandedStepId)

        viewModel.selectStep(thirdStep.id)
        advanceUntilIdle()
        assertEquals(thirdStep.id, viewModel.uiState.value.expandedStepId)

        viewModel.toggleStepCompletion(thirdStep)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.completedStepsCount)

        viewModel.requestReset()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showResetDialog)

        viewModel.dismissReset()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.showResetDialog)
        assertEquals(1, viewModel.uiState.value.completedStepsCount)

        viewModel.requestReset()
        viewModel.confirmReset()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.showResetDialog)
        assertEquals(0, viewModel.uiState.value.checkedChecklistItems)
        assertEquals(0, viewModel.uiState.value.completedStepsCount)

        collector.cancel()
    }

    private fun CompostSetupGuideUiState.completedChecklistCount(
        step: com.homemanagement.composting.model.CompostSetupStep
    ): Int = completedCountForStep(step)

    private class FakeSetupChecklistRepository : SetupChecklistRepository {
        private val state = MutableStateFlow<Set<String>>(emptySet())
        override val checkedItemIds: Flow<Set<String>> = state

        override suspend fun toggleItem(itemId: String) {
            state.update { current ->
                if (itemId in current) current - itemId else current + itemId
            }
        }

        override suspend fun setStepCompleted(itemIds: Collection<String>, completed: Boolean) {
            state.update { current ->
                if (completed) current + itemIds else current - itemIds.toSet()
            }
        }

        override suspend fun resetAll() {
            state.value = emptySet()
        }
    }
}
