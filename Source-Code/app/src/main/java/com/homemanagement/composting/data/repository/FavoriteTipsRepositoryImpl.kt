package com.homemanagement.composting.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.homemanagement.composting.domain.repository.FavoriteTipsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.favoriteTipsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "favorite_composting_tips"
)

class FavoriteTipsRepositoryImpl(
    private val context: Context
) : FavoriteTipsRepository {

    override val favoriteTipIds: Flow<Set<String>> = context.favoriteTipsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[FAVORITE_TIP_IDS_KEY].orEmpty()
        }

    override suspend fun toggleFavorite(tipId: String) {
        context.favoriteTipsDataStore.edit { preferences ->
            val current = preferences[FAVORITE_TIP_IDS_KEY].orEmpty()
            preferences[FAVORITE_TIP_IDS_KEY] = if (tipId in current) {
                current - tipId
            } else {
                current + tipId
            }
        }
    }

    override suspend fun clearAll() {
        context.favoriteTipsDataStore.edit { preferences ->
            preferences.remove(FAVORITE_TIP_IDS_KEY)
        }
    }

    private companion object {
        val FAVORITE_TIP_IDS_KEY = stringSetPreferencesKey("favorite_tip_ids")
    }
}
