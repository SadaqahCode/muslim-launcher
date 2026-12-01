package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.sadaqahcode.muslimlauncher.di.DuaDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuaPrefsDataStore @Inject constructor(
    @DuaDataStore
    private val dataStore: DataStore<Preferences>,
) {

    private object Keys {
        val FavoriteIds =
            stringSetPreferencesKey("favorite_dua_item_ids")

        val LastSelectedSlug =
            stringPreferencesKey("last_selected_dua_slug")
    }

    private val prefsFlow: Flow<Preferences> =
        dataStore.data.catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    // ──────────────────────────────────────────────
    // Favorites
    // ──────────────────────────────────────────────

    val favoriteIds: Flow<Set<Int>> = prefsFlow
        .map { prefs ->
            prefs[Keys.FavoriteIds]
                ?.mapNotNull { it.toIntOrNull() }
                ?.filter { it > 0 }
                ?.toSet()
                ?: emptySet()
        }
        .distinctUntilChanged()

    suspend fun toggleFavorite(
        id: Int,
    ) {
        require(id > 0) {
            "Invalid dua item ID"
        }

        dataStore.edit { prefs ->
            val current = prefs[Keys.FavoriteIds]
                ?: emptySet()

            val key = id.toString()

            prefs[Keys.FavoriteIds] =
                if (key in current) {
                    current - key
                } else {
                    current + key
                }
        }
    }

    suspend fun setFavorite(
        id: Int,
        favorite: Boolean,
    ) {
        require(id > 0) {
            "Invalid dua item ID"
        }

        dataStore.edit { prefs ->
            val current = prefs[Keys.FavoriteIds]
                ?: emptySet()

            val key = id.toString()

            prefs[Keys.FavoriteIds] =
                if (favorite) {
                    current + key
                } else {
                    current - key
                }
        }
    }

    // ──────────────────────────────────────────────
    // Last selected group
    // ──────────────────────────────────────────────

    val lastSelectedSlug: Flow<String?> = prefsFlow
        .map { prefs ->
            prefs[Keys.LastSelectedSlug]
                ?.takeIf { it.isNotBlank() }
        }
        .distinctUntilChanged()

    suspend fun saveLastSelected(
        slug: String,
    ) {
        require(slug.isNotBlank()) {
            "Dua slug must not be blank"
        }

        dataStore.edit { prefs ->
            prefs[Keys.LastSelectedSlug] = slug
        }
    }

    suspend fun clearLastSelected() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.LastSelectedSlug)
        }
    }
}