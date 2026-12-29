package com.homemanagement.composting.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Persists completion state for the interactive composting setup guide checklist locally.
 */
interface SetupChecklistRepository {
    val checkedItemIds: Flow<Set<String>>

    suspend fun toggleItem(itemId: String)

    suspend fun setStepCompleted(itemIds: Collection<String>, completed: Boolean)

    suspend fun resetAll()
}
