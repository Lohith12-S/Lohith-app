package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.repository.FavoriteTipsRepository
import com.homemanagement.composting.model.DailyTip
import com.homemanagement.composting.model.TipCategory
import com.homemanagement.composting.usecase.GetDailyTipUseCase
import com.homemanagement.composting.utils.safeSuspendRunCatching
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TipsViewModel(
    getDailyTip: GetDailyTipUseCase,
    private val favoriteTipsRepository: FavoriteTipsRepository
) : ViewModel() {

    val dailyTip: DailyTip = getDailyTip()
    val allTips: List<DailyTip> = getDailyTip.allTips()

    private val selectedCategory = MutableStateFlow<TipCategory?>(null)
    private val showFavoritesOnly = MutableStateFlow(false)

    val uiState: StateFlow<TipsUiState> = combine(
        favoriteTipsRepository.favoriteTipIds,
        selectedCategory,
        showFavoritesOnly
    ) { favoriteIds, category, favoritesOnly ->
        TipsUiState(
            dailyTip = dailyTip,
            allTips = allTips,
            favoriteTipIds = favoriteIds,
            selectedCategory = category,
            showFavoritesOnly = favoritesOnly
        )
    }
        .catch {
            emit(TipsUiState(dailyTip = dailyTip, allTips = allTips))
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TipsUiState(dailyTip = dailyTip, allTips = allTips)
    )

    fun selectCategory(category: TipCategory?) {
        selectedCategory.value = category
        if (category != null) {
            showFavoritesOnly.value = false
        }
    }

    fun selectAll() {
        selectedCategory.value = null
        showFavoritesOnly.value = false
    }

    fun toggleFavoritesFilter() {
        val next = !showFavoritesOnly.value
        showFavoritesOnly.value = next
        if (next) {
            selectedCategory.value = null
        }
    }

    fun toggleFavorite(tipId: String) {
        viewModelScope.launch {
            safeSuspendRunCatching {
                favoriteTipsRepository.toggleFavorite(tipId)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TipsViewModel(
                    getDailyTip = container.getDailyTipUseCase,
                    favoriteTipsRepository = container.favoriteTipsRepository
                )
            }
        }
    }
}
