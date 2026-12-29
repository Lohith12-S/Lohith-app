package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.repository.FavoriteTipsRepository
import com.homemanagement.composting.model.TipCategory
import com.homemanagement.composting.usecase.GetDailyTipUseCase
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TipsViewModelTest {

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
    fun `favouriting and category filters work cleanly`() = runTest {
        val repo = FakeFavoriteTipsRepository()
        val useCase = GetDailyTipUseCase()
        val vm = TipsViewModel(useCase, repo)
        val job = launch { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(useCase.allTips().size, vm.uiState.value.visibleTips.size)
        assertEquals(0, vm.uiState.value.favoriteCount)

        // Toggle favorite
        val moistureTip = vm.uiState.value.allTips.first { it.category == TipCategory.MOISTURE }
        vm.toggleFavorite(moistureTip.id)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isFavorite(moistureTip.id))
        assertEquals(1, vm.uiState.value.favoriteCount)

        // Filter by favorites only
        vm.toggleFavoritesFilter()
        advanceUntilIdle()
        assertEquals(listOf(moistureTip.id), vm.uiState.value.visibleTips.map { it.id })

        // Selecting a category disables favorites-only filter
        vm.selectCategory(TipCategory.HYGIENE)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.showFavoritesOnly)
        assertTrue(vm.uiState.value.visibleTips.isNotEmpty())
        assertTrue(vm.uiState.value.visibleTips.all { it.category == TipCategory.HYGIENE })

        // Select All resets filters
        vm.selectAll()
        advanceUntilIdle()
        assertEquals(useCase.allTips().size, vm.uiState.value.visibleTips.size)

        // Unfavorite
        vm.toggleFavorite(moistureTip.id)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.isFavorite(moistureTip.id))
        assertEquals(0, vm.uiState.value.favoriteCount)

        job.cancel()
    }

    private class FakeFavoriteTipsRepository : FavoriteTipsRepository {
        private val ids = MutableStateFlow<Set<String>>(emptySet())
        override val favoriteTipIds: Flow<Set<String>> = ids

        override suspend fun toggleFavorite(tipId: String) {
            ids.update { current ->
                if (tipId in current) current - tipId else current + tipId
            }
        }

        override suspend fun clearAll() {
            ids.value = emptySet()
        }
    }
}
