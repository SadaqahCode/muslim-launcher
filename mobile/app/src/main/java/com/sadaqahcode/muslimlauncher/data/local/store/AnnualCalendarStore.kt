package com.sadaqahcode.muslimlauncher.data.local.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriPatchSetDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatScheduleDto
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarChoice
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.annualCalendarDataStore by preferencesDataStore("annual_calendar")

@Serializable
internal data class CachedCalendar<T>(val requestKey: String, val data: T)

internal data class CalendarSnapshot(
    val salatChoice: CalendarChoice?,
    val hijriChoice: CalendarChoice?,
    val salat: Map<Int, CachedCalendar<SalatScheduleDto>>,
    val hijri: Map<Int, CachedCalendar<HijriCalendarDto>>,
    val patches: Map<Int, HijriPatchSetDto>,
    val patchChecks: Map<Int, String>,
) {
    fun choice(kind: CalendarKind): CalendarChoice? = when (kind) {
        CalendarKind.Salat -> salatChoice
        CalendarKind.Hijri -> hijriChoice
    }
}

@Singleton
internal class AnnualCalendarStore(
    private val store: DataStore<Preferences>,
    private val json: Json,
) {
    @Inject constructor(
        @ApplicationContext context: Context,
        json: Json,
    ) : this(context.annualCalendarDataStore, json)

    val snapshots: Flow<CalendarSnapshot> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            CalendarSnapshot(
                read(prefs[choiceKey(CalendarKind.Salat)]),
                read(prefs[choiceKey(CalendarKind.Hijri)]),
                readYears(prefs, "salat_"),
                readYears(prefs, "hijri_"),
                readYears(prefs, "patch_"),
                readYears(prefs, "patch_check_"),
            )
        }.distinctUntilChanged()

    suspend fun saveSalat(year: Int, value: CachedCalendar<SalatScheduleDto>, choice: CalendarChoice? = null) {
        saveYear(CalendarKind.Salat, "salat_", year, json.encodeToString(value), choice)
    }

    suspend fun saveHijri(year: Int, value: CachedCalendar<HijriCalendarDto>, choice: CalendarChoice? = null) {
        saveYear(CalendarKind.Hijri, "hijri_", year, json.encodeToString(value), choice)
    }

    suspend fun savePatch(value: HijriPatchSetDto, checkKey: String) {
        store.edit { prefs ->
            prefs[stringPreferencesKey("patch_check_${value.year}")] = json.encodeToString(checkKey)
            trim(prefs, "patch_check_", value.year)
            if (value.patches.isEmpty()) return@edit
            val key = stringPreferencesKey("patch_${value.year}")
            val previous: HijriPatchSetDto? = read(prefs[key])
            val sameScope = previous?.takeIf {
                it.country == value.country && it.provider == value.provider &&
                    it.calendarMethod == value.calendarMethod
            }
            if (sameScope?.checksum == value.checksum) return@edit
            val patches = (sameScope?.patches.orEmpty() + value.patches)
                .sortedBy { it.updatedAt.orEmpty() }
                .associateBy { listOf(it.calendarId, it.eventId, it.hijriYear, it.hijriMonth) }
            prefs[key] = json.encodeToString(value.copy(patches = patches.values.toList()))
            trim(prefs, "patch_", value.year)
        }
    }

    private suspend fun saveYear(
        kind: CalendarKind,
        prefix: String,
        year: Int,
        raw: String,
        choice: CalendarChoice?,
    ) {
        store.edit { prefs ->
            if (choice != null) prefs[choiceKey(kind)] = json.encodeToString(choice)
            prefs[stringPreferencesKey("$prefix$year")] = raw
            trim(prefs, prefix, year)
        }
    }

    private fun trim(prefs: MutablePreferences, prefix: String, retainedYear: Int) {
        prefs.asMap().keys.mapNotNull { key ->
            key.name.takeIf { it.startsWith(prefix) }?.removePrefix(prefix)?.toIntOrNull()
        }.filter { it != retainedYear }.sortedDescending().drop(1).forEach { year ->
            prefs.remove(stringPreferencesKey("$prefix$year"))
        }
    }

    private fun choiceKey(kind: CalendarKind) = stringPreferencesKey("choice_${kind.name}")

    private inline fun <reified T> readYears(prefs: Preferences, prefix: String): Map<Int, T> =
        prefs.asMap().entries.mapNotNull { (key, value) ->
            val year = key.name.takeIf { it.startsWith(prefix) }?.removePrefix(prefix)?.toIntOrNull()
                ?: return@mapNotNull null
            read<T>(value as? String)?.let { year to it }
        }.toMap()

    private inline fun <reified T> read(value: String?): T? =
        value?.let {
            try {
                json.decodeFromString<T>(it)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
}
