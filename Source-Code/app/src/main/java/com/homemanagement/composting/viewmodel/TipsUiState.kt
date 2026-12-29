package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.DailyTip
import com.homemanagement.composting.model.TipCategory

/**
 * UI state for the Smart Composting Tips screen.
 */
data class TipsUiState(
    val dailyTip: DailyTip,
    val allTips: List<DailyTip> = emptyList(),
    val favoriteTipIds: Set<String> = emptySet(),
    val selectedCategory: TipCategory? = null,
    val showFavoritesOnly: Boolean = false
) {
    val visibleTips: List<DailyTip>
        get() = allTips.filter { tip ->
            val matchesFav = !showFavoritesOnly || tip.id in favoriteTipIds
            val matchesCat = selectedCategory == null || tip.category == selectedCategory
            matchesFav && matchesCat
        }

    val favoriteCount: Int
        get() = allTips.count { it.id in favoriteTipIds }

    fun isFavorite(tipId: String): Boolean = tipId in favoriteTipIds
}
