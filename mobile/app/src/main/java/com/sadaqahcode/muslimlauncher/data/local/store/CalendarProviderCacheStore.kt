package com.sadaqahcode.muslimlauncher.data.local.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.calendarProvidersDataStore by preferencesDataStore("calendar_providers")

internal data class CalendarProviderCacheKey(
    val kind: CalendarKind,
    val country: String,
    val language: String,
)

@Serializable
internal data class CachedCalendarProviders(
    val providers: List<CalendarProvider>,
    val fetchedAtMillis: Long,
) {
    fun isFresh(nowMillis: Long): Boolean =
        nowMillis - fetchedAtMillis in 0 until CACHE_VALIDITY_SECONDS * 1000

    companion object {
        private const val CACHE_VALIDITY_SECONDS = 3_600L
    }
}

@Singleton
internal class CalendarProviderCacheStore(
    private val store: DataStore<Preferences>,
    private val json: Json,
) {
    @Inject constructor(
        @ApplicationContext context: Context,
        json: Json,
    ) : this(context.calendarProvidersDataStore, json)

    suspend fun read(key: CalendarProviderCacheKey): CachedCalendarProviders? {
        val raw = store.data.first()[preferenceKey(key)] ?: return null
        return try {
            json.decodeFromString<CachedCalendarProviders>(raw)
        } catch (_: SerializationException) {
            null
        }
    }

    suspend fun save(key: CalendarProviderCacheKey, entry: CachedCalendarProviders) {
        val raw = json.encodeToString(entry)
        store.edit { it[preferenceKey(key)] = raw }
    }

    private fun preferenceKey(key: CalendarProviderCacheKey): Preferences.Key<String> =
        stringPreferencesKey("${key.kind.name}:${key.country}:${key.language}")
}
