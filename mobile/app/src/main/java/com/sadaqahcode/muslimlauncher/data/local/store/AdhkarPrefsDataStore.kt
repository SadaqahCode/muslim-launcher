package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.sadaqahcode.muslimlauncher.di.AdhkarDataStore
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdhkarPrefsDataStore @Inject constructor(
    @AdhkarDataStore private val dataStore: DataStore<Preferences>,
) {

    private object Keys {
        val FavoriteIds =
            stringSetPreferencesKey("favorite_adhkar_ids")

        val LastTimeSlot =
            stringPreferencesKey("last_adhkar_time_slot")

        val LastMorningSelectedId =
            intPreferencesKey("last_selected_morning_adhkar_id")

        val LastEveningSelectedId =
            intPreferencesKey("last_selected_evening_adhkar_id")
    }

    private val prefsFlow: Flow<Preferences> = dataStore.data
        .catch {
            if (it is IOException) {
                emit(emptyPreferences())
            } else {
                throw it
            }
        }

    // ──────────────────────────────────────────────
    // Favorites
    // ──────────────────────────────────────────────

    val favoriteIds: Flow<Set<Int>> = prefsFlow
        .map { prefs ->
            prefs[Keys.FavoriteIds]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet()
        }
        .distinctUntilChanged()

    suspend fun toggleFavorite(id: Int) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.FavoriteIds]
                ?: emptySet()

            val key = id.toString()

            prefs[Keys.FavoriteIds] = if (key in current) {
                current - key
            } else {
                current + key
            }
        }
    }

    // ──────────────────────────────────────────────
    // Time slot
    // ──────────────────────────────────────────────

    val lastTimeSlot: Flow<AdhkarTimeSlot?> = prefsFlow
        .map { prefs ->
            when (prefs[Keys.LastTimeSlot]) {
                AdhkarTimeSlot.Morning.code ->
                    AdhkarTimeSlot.Morning

                AdhkarTimeSlot.Evening.code ->
                    AdhkarTimeSlot.Evening

                else -> null
            }
        }
        .distinctUntilChanged()

    suspend fun saveLastTimeSlot(slot: AdhkarTimeSlot) {
        require(slot != AdhkarTimeSlot.Both) {
            "Selected time slot must be morning or evening"
        }

        dataStore.edit { prefs ->
            prefs[Keys.LastTimeSlot] = slot.code
        }
    }

    // ──────────────────────────────────────────────
    // Last selected content
    // ──────────────────────────────────────────────

    val lastMorningSelectedId: Flow<Int?> = prefsFlow
        .map { it[Keys.LastMorningSelectedId] }
        .distinctUntilChanged()

    val lastEveningSelectedId: Flow<Int?> = prefsFlow
        .map { it[Keys.LastEveningSelectedId] }
        .distinctUntilChanged()

    fun lastSelectedId(slot: AdhkarTimeSlot): Flow<Int?> =
        when (slot) {
            AdhkarTimeSlot.Morning -> lastMorningSelectedId
            AdhkarTimeSlot.Evening -> lastEveningSelectedId
            AdhkarTimeSlot.Both -> throw IllegalArgumentException(
                "Selected time slot must be morning or evening"
            )
        }

    suspend fun saveLastSelected(
        slot: AdhkarTimeSlot,
        id: Int,
    ) {
        val key = when (slot) {
            AdhkarTimeSlot.Morning -> Keys.LastMorningSelectedId
            AdhkarTimeSlot.Evening -> Keys.LastEveningSelectedId
            AdhkarTimeSlot.Both -> throw IllegalArgumentException(
                "Selected time slot must be morning or evening"
            )
        }

        dataStore.edit { prefs ->
            prefs[key] = id
        }
    }
}