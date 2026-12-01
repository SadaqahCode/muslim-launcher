package com.sadaqahcode.muslimlauncher.data.local.source

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.data.local.entity.CountdownCalendarsCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.CountdownDetailCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.mapper.CountdownCacheMapper
import com.sadaqahcode.muslimlauncher.di.CountdownDataStore
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDateRange
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountdownLocalDataSource @Inject constructor(
    @CountdownDataStore
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
    private val cacheMapper: CountdownCacheMapper,
) {

    private companion object {

        val CALENDARS_CACHE_KEY =
            stringPreferencesKey("countdown_calendars_cache")

        const val DETAIL_CACHE_PREFIX =
            "countdown_detail_cache:"
    }

    // ──────────────────────────────────────────────
    // Calendar catalogue
    // ──────────────────────────────────────────────

    fun getCachedCalendars(): Flow<List<CountdownCalendar>?> =
        dataStore.data.map { prefs ->
            decodeCalendars(prefs[CALENDARS_CACHE_KEY])
                ?.let { cacheMapper.toDomain(it) }
                ?.takeIf { it.isNotEmpty() }
        }

    suspend fun saveCalendars(
        items: List<CountdownCalendar>,
    ) {
        require(items.isNotEmpty()) {
            "Cannot cache empty countdown calendars"
        }

        val entity = cacheMapper.toEntity(items)

        val raw = json.encodeToString(
            CountdownCalendarsCacheEntity.serializer(),
            entity,
        )

        dataStore.edit { prefs ->
            prefs[CALENDARS_CACHE_KEY] = raw
        }
    }

    suspend fun isCalendarsCacheValid(
        maxAgeSeconds: Long,
    ): Boolean {

        val prefs = dataStore.data.first()

        val entity = decodeCalendars(
            prefs[CALENDARS_CACHE_KEY],
        ) ?: return false

        return entity.items.isNotEmpty() &&
                isCacheValid(
                    lastUpdated = entity.lastUpdated,
                    maxAgeSeconds = maxAgeSeconds,
                )
    }

    // ──────────────────────────────────────────────
    // Calendar detail
    // ──────────────────────────────────────────────

    fun getCachedDetail(
        calendarId: String,
        range: CountdownDateRange,
    ): Flow<CountdownDetail?> {

        val key = detailKey(calendarId, range)

        return dataStore.data.map { prefs ->

            val entity = decodeDetail(prefs[key])
                ?: return@map null

            cacheMapper.toDomain(entity).takeIf {
                it.calendar.id == calendarId &&
                        it.range == range
            }
        }
    }

    suspend fun saveDetail(
        detail: CountdownDetail,
    ) {
        val entity = cacheMapper.toEntity(detail)

        val key = detailKey(
            calendarId = detail.calendar.id,
            range = detail.range,
        )

        val raw = json.encodeToString(
            CountdownDetailCacheEntity.serializer(),
            entity,
        )

        dataStore.edit { prefs ->
            prefs[key] = raw
        }
    }

    suspend fun isDetailCacheValid(
        calendarId: String,
        range: CountdownDateRange,
        maxAgeSeconds: Long,
    ): Boolean {

        val prefs = dataStore.data.first()

        val entity = decodeDetail(
            prefs[detailKey(calendarId, range)],
        ) ?: return false

        if (
            entity.calendar.id != calendarId ||
            entity.startDate != range.startDate.toString() ||
            entity.endDate != range.endDate.toString()
        ) {
            return false
        }

        return isCacheValid(
            lastUpdated = entity.lastUpdated,
            maxAgeSeconds = maxAgeSeconds,
        )
    }

    // ──────────────────────────────────────────────
    // Cache management
    // ──────────────────────────────────────────────

    suspend fun clearCache() {
        dataStore.edit { prefs ->

            prefs.remove(CALENDARS_CACHE_KEY)

            prefs.asMap()
                .keys
                .filter {
                    it.name.startsWith(DETAIL_CACHE_PREFIX)
                }
                .forEach {
                    prefs.remove(it)
                }
        }
    }

    private fun detailKey(
        calendarId: String,
        range: CountdownDateRange,
    ): Preferences.Key<String> =
        stringPreferencesKey(
            "$DETAIL_CACHE_PREFIX" +
                    "$calendarId:" +
                    "${range.startDate}:" +
                    "${range.endDate}",
        )

    private fun isCacheValid(
        lastUpdated: Long,
        maxAgeSeconds: Long,
    ): Boolean {

        val elapsed =
            System.currentTimeMillis() - lastUpdated

        if (elapsed < 0L) return false
        if (maxAgeSeconds < 0L) return true
        if (maxAgeSeconds == 0L) return false

        return elapsed / 1000 < maxAgeSeconds
    }

    // ──────────────────────────────────────────────
    // Decode cache
    // ──────────────────────────────────────────────

    private fun decodeCalendars(
        raw: String?,
    ): CountdownCalendarsCacheEntity? {

        if (raw.isNullOrBlank()) return null

        return try {

            json.decodeFromString<CountdownCalendarsCacheEntity>(
                raw,
            ).takeIf {
                it.schemaVersion ==
                        CountdownCalendarsCacheEntity
                            .CURRENT_SCHEMA_VERSION
            }

        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private fun decodeDetail(
        raw: String?,
    ): CountdownDetailCacheEntity? {

        if (raw.isNullOrBlank()) return null

        return try {

            json.decodeFromString<CountdownDetailCacheEntity>(
                raw,
            ).takeIf {
                it.schemaVersion ==
                        CountdownDetailCacheEntity
                            .CURRENT_SCHEMA_VERSION
            }

        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}