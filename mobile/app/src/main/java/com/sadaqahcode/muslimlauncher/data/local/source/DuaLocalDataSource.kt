package com.sadaqahcode.muslimlauncher.data.local.source

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaCacheSchema
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaDetailCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaItemsCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.mapper.DuaCacheMapper
import com.sadaqahcode.muslimlauncher.di.DuaDataStore
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A cached value and its associated update timestamp.
 *
 * Both values originate from the same DataStore snapshot.
 */
data class DuaCacheSnapshot<T>(
    val data: T,
    val lastUpdated: Long,
) {
    fun isValid(
        maxAgeSeconds: Long,
        now: Long = System.currentTimeMillis(),
    ): Boolean {
        if (lastUpdated <= 0L) return false
        if (now < lastUpdated) return false

        if (maxAgeSeconds < 0L) return true
        if (maxAgeSeconds == 0L) return false

        val ageSeconds = (now - lastUpdated) / 1000L

        return ageSeconds < maxAgeSeconds
    }
}

@Singleton
class DuaLocalDataSource @Inject constructor(
    @DuaDataStore
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
    private val cacheMapper: DuaCacheMapper,
) {

    private companion object {
        val ITEMS_CACHE_KEY =
            stringPreferencesKey("dua_items_cache")

        const val DETAIL_CACHE_PREFIX =
            "dua_detail_cache_"
    }

    private fun detailCacheKey(
        slug: String,
    ): Preferences.Key<String> {
        require(slug.isNotBlank()) {
            "Dua slug must not be blank"
        }

        return stringPreferencesKey(
            "$DETAIL_CACHE_PREFIX$slug"
        )
    }

    // ──────────────────────────────────────────────
    // Catalogue cache
    // ──────────────────────────────────────────────

    suspend fun getCachedItems():
            DuaCacheSnapshot<List<DuaItem>>? {

        val prefs = dataStore.data.first()

        val entity = decode<DuaItemsCacheEntity>(
            prefs[ITEMS_CACHE_KEY]
        ) ?: return null

        if (
            entity.schemaVersion !=
            DuaCacheSchema.CURRENT_VERSION
        ) {
            return null
        }

        if (entity.items.isEmpty()) return null

        val items = cacheMapper.toDomain(entity)

        return DuaCacheSnapshot(
            data = items,
            lastUpdated = entity.lastUpdated,
        )
    }

    suspend fun saveItemsCache(
        items: List<DuaItem>,
    ) {
        require(items.isNotEmpty()) {
            "Cannot cache an empty dua catalogue"
        }

        val entity = cacheMapper.toEntity(items)

        val raw = json.encodeToString(
            DuaItemsCacheEntity.serializer(),
            entity,
        )

        dataStore.edit { prefs ->
            prefs[ITEMS_CACHE_KEY] = raw
        }
    }

    suspend fun clearItemsCache() {
        dataStore.edit { prefs ->
            prefs.remove(ITEMS_CACHE_KEY)
        }
    }

    // ──────────────────────────────────────────────
    // Detail cache
    // ──────────────────────────────────────────────

    suspend fun getCachedDetail(
        slug: String,
    ): DuaCacheSnapshot<DuaDetail>? {

        val key = detailCacheKey(slug)
        val prefs = dataStore.data.first()

        val entity = decode<DuaDetailCacheEntity>(
            prefs[key]
        ) ?: return null

        if (
            entity.schemaVersion !=
            DuaCacheSchema.CURRENT_VERSION
        ) {
            return null
        }

        if (entity.duaItem.slug != slug) return null
        if (entity.duas.isEmpty()) return null

        if (entity.duas.size != entity.duaItem.count) {
            return null
        }

        val detail = cacheMapper.toDomain(entity)

        return DuaCacheSnapshot(
            data = detail,
            lastUpdated = entity.lastUpdated,
        )
    }

    suspend fun saveDetailCache(
        detail: DuaDetail,
    ) {
        require(detail.duas.isNotEmpty()) {
            "Cannot cache empty dua detail"
        }

        require(detail.duaItem.count == detail.duas.size) {
            "Dua detail count mismatch"
        }

        val key = detailCacheKey(detail.slug)
        val entity = cacheMapper.toEntity(detail)

        val raw = json.encodeToString(
            DuaDetailCacheEntity.serializer(),
            entity,
        )

        dataStore.edit { prefs ->
            prefs[key] = raw
        }
    }

    suspend fun clearDetailCache(
        slug: String,
    ) {
        val key = detailCacheKey(slug)

        dataStore.edit { prefs ->
            prefs.remove(key)
        }
    }

    // ──────────────────────────────────────────────
    // Cache management
    // ──────────────────────────────────────────────

    suspend fun getCachedDetailSlugs(): Set<String> {
        val prefs = dataStore.data.first()

        return prefs.asMap()
            .keys
            .map { it.name }
            .filter {
                it.startsWith(DETAIL_CACHE_PREFIX)
            }
            .map {
                it.removePrefix(DETAIL_CACHE_PREFIX)
            }
            .toSet()
    }

    suspend fun clearAllDetailsCache() {
        dataStore.edit { prefs ->

            val keys = prefs.asMap()
                .keys
                .filter {
                    it.name.startsWith(
                        DETAIL_CACHE_PREFIX
                    )
                }

            keys.forEach { key ->
                prefs.remove(key)
            }
        }
    }

    /**
     * Removes catalogue and detail cache without
     * deleting user preferences such as favorites.
     */
    suspend fun clearCache() {
        dataStore.edit { prefs ->
            prefs.remove(ITEMS_CACHE_KEY)

            val detailKeys = prefs.asMap()
                .keys
                .filter {
                    it.name.startsWith(
                        DETAIL_CACHE_PREFIX
                    )
                }

            detailKeys.forEach { key ->
                prefs.remove(key)
            }
        }
    }

    // ──────────────────────────────────────────────
    // Serialization
    // ──────────────────────────────────────────────

    private inline fun <reified T> decode(
        raw: String?,
    ): T? {
        if (raw.isNullOrBlank()) return null

        return try {
            json.decodeFromString<T>(raw)
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}