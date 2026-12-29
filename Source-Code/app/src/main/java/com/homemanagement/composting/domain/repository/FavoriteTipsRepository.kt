package com.homemanagement.composting.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Persists locally favourited composting tip IDs offline.
 */
interface FavoriteTipsRepository {
    val favoriteTipIds: Flow<Set<String>>

    suspend fun toggleFavorite(tipId: String)

    suspend fun clearAll()
}
