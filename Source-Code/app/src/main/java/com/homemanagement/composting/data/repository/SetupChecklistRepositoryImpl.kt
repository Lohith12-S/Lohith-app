package com.homemanagement.composting.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.homemanagement.composting.domain.repository.SetupChecklistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.setupChecklistDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "compost_setup_checklist"
)

class SetupChecklistRepositoryImpl(
    private val context: Context
) : SetupChecklistRepository {

    override val checkedItemIds: Flow<Set<String>> = context.setupChecklistDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[CHECKED_ITEM_IDS_KEY].orEmpty()
        }

    override suspend fun toggleItem(itemId: String) {
        context.setupChecklistDataStore.edit { preferences ->
            val current = preferences[CHECKED_ITEM_IDS_KEY].orEmpty()
            preferences[CHECKED_ITEM_IDS_KEY] = if (itemId in current) {
                current - itemId
            } else {
                current + itemId
            }
        }
    }

    override suspend fun setStepCompleted(itemIds: Collection<String>, completed: Boolean) {
        context.setupChecklistDataStore.edit { preferences ->
            val current = preferences[CHECKED_ITEM_IDS_KEY].orEmpty()
            preferences[CHECKED_ITEM_IDS_KEY] = if (completed) {
                current + itemIds
            } else {
                current - itemIds.toSet()
            }
        }
    }

    override suspend fun resetAll() {
        context.setupChecklistDataStore.edit { preferences ->
            preferences.remove(CHECKED_ITEM_IDS_KEY)
        }
    }

    private companion object {
        val CHECKED_ITEM_IDS_KEY = stringSetPreferencesKey("checked_item_ids")
    }
}
