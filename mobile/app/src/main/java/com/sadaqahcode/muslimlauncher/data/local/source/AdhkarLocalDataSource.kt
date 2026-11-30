package com.sadaqahcode.muslimlauncher.data.local.source

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.data.local.entity.AdhkarCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.mapper.AdhkarCacheMapper
import com.sadaqahcode.muslimlauncher.di.AdhkarDataStore
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdhkarLocalDataSource @Inject constructor(
    @AdhkarDataStore
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
    private val cacheMapper: AdhkarCacheMapper,
) {

    private companion object {
        val CACHE_KEY =
            stringPreferencesKey("adhkar_cache")

        val LAST_UPDATED_KEY =
            longPreferencesKey("adhkar_cache_last_updated")
    }

    fun getCachedContent(): Flow<List<Adhkar>?> =
        dataStore.data.map { prefs ->
            val entity = decodeCache(prefs[CACHE_KEY])
                ?: return@map null

            try {
                cacheMapper.toDomain(entity)
                    .takeIf { it.isNotEmpty() }
            } catch (e: IllegalArgumentException) {
                null
            }
        }

    suspend fun saveCache(items: List<Adhkar>) {
        require(items.isNotEmpty()) {
            "Cannot save empty adhkar catalogue"
        }

        val entity = cacheMapper.toEntity(items)

        val raw = json.encodeToString(
            AdhkarCacheEntity.serializer(),
            entity,
        )

        dataStore.edit { prefs ->
            prefs[CACHE_KEY] = raw
            prefs[LAST_UPDATED_KEY] = entity.lastUpdated
        }
    }

    suspend fun clearCache() {
        dataStore.edit { prefs ->
            prefs.remove(CACHE_KEY)
            prefs.remove(LAST_UPDATED_KEY)
        }
    }

    suspend fun getLastUpdated(): Long? =
        dataStore.data.first()[LAST_UPDATED_KEY]

    suspend fun getCacheAgeSeconds(): Long? {
        val lastUpdated = getLastUpdated()
            ?: return null

        return (System.currentTimeMillis() - lastUpdated) / 1000
    }

    suspend fun isCacheValid(maxAgeSeconds: Long): Boolean {
        val prefs = dataStore.data.first()

        val entity = decodeCache(prefs[CACHE_KEY])
            ?: return false

        if (entity.items.isEmpty()) return false

        val lastUpdated = prefs[LAST_UPDATED_KEY]
            ?: return false

        val elapsed = System.currentTimeMillis() - lastUpdated

        if (elapsed < 0L) return false
        if (maxAgeSeconds < 0L) return true
        if (maxAgeSeconds == 0L) return false

        return elapsed / 1000 < maxAgeSeconds
    }

    private fun decodeCache(raw: String?): AdhkarCacheEntity? {
        if (raw.isNullOrBlank()) return null

        return try {
            val entity = json.decodeFromString<AdhkarCacheEntity>(raw)

            entity.takeIf {
                it.schemaVersion ==
                        AdhkarCacheEntity.CURRENT_SCHEMA_VERSION
            }
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}