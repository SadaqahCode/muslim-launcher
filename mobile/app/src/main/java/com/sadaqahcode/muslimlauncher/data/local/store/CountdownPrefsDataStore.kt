package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.di.CountdownDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountdownPrefsDataStore @Inject constructor(
    @CountdownDataStore
    private val dataStore: DataStore<Preferences>,
) {

    private object Keys {
        val SelectedCalendarId =
            stringPreferencesKey("selected_countdown_calendar_id")
    }

    private val prefsFlow: Flow<Preferences> =
        dataStore.data.catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    val selectedCalendarId: Flow<String?> = prefsFlow
        .map { prefs ->
            prefs[Keys.SelectedCalendarId]
                ?.takeIf { it.isNotBlank() }
        }
        .distinctUntilChanged()

    suspend fun saveSelectedCalendar(
        calendarId: String,
    ) {
        require(calendarId.isNotBlank()) {
            "Calendar ID must not be blank"
        }

        dataStore.edit { prefs ->
            prefs[Keys.SelectedCalendarId] = calendarId
        }
    }

    suspend fun clearSelectedCalendar() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.SelectedCalendarId)
        }
    }
}