package com.sadaqahcode.muslimlauncher.data.local.source

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.data.local.entity.AsmaulHusnaDetailCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.mapper.AsmaulHusnaDetailCacheMapper
import com.sadaqahcode.muslimlauncher.di.AsmaulHusnaDetailDataStore
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AsmaulHusnaDetailLocalDataSource @Inject constructor(
    @AsmaulHusnaDetailDataStore
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
    private val cacheMapper: AsmaulHusnaDetailCacheMapper,
) {

    private companion object {
        const val CACHE_KEY_PREFIX = "asmaul_husna_detail"
    }

    /**
     * A cache snapshot containing content and freshness metadata.
     */
    data class CachedDetail(
        val detail: AsmaulHusnaDetail,
        val lastUpdated: Long,
    ) {

        fun isFresh(
            maxAgeSeconds: Long,
            now: Long = System.currentTimeMillis(),
        ): Boolean {

            if (lastUpdated <= 0L) return false

            val elapsed = now - lastUpdated

            if (elapsed < 0L) return false
            if (maxAgeSeconds < 0L) return true
            if (maxAgeSeconds == 0L) return false

            return elapsed / 1000L < maxAgeSeconds
        }
    }

    // ──────────────────────────────────────────────
    // Read cache
    // ──────────────────────────────────────────────

    suspend fun getCachedContent(
        id: Int,
        language: String,
    ): CachedDetail? {

        val prefs = dataStore.data.first()

        val entity = decodeCache(
            prefs[cacheKey(id, language)],
        ) ?: return null

        if (
            entity.asmaulHusnaId != id ||
            entity.language != language ||
            entity.description.isBlank()
        ) {
            return null
        }

        return CachedDetail(
            detail = cacheMapper.toDomain(entity),
            lastUpdated = entity.lastUpdated,
        )
    }

    // ──────────────────────────────────────────────
    // Write cache
    // ──────────────────────────────────────────────

    suspend fun saveCache(
        detail: AsmaulHusnaDetail,
    ) {

        require(detail.asmaulHusnaId in 1..99) {
            "Invalid Asmaul Husna ID"
        }

        require(detail.language.isNotBlank()) {
            "Missing Asmaul Husna detail language"
        }

        require(detail.description.isNotBlank()) {
            "Cannot cache an empty Asmaul Husna description"
        }

        val entity = cacheMapper.toEntity(detail)

        val raw = json.encodeToString(
            AsmaulHusnaDetailCacheEntity.serializer(),
            entity,
        )

        dataStore.edit { prefs ->
            prefs[
                cacheKey(
                    id = entity.asmaulHusnaId,
                    language = entity.language,
                )
            ] = raw
        }
    }

    // ──────────────────────────────────────────────
    // Clear cache
    // ──────────────────────────────────────────────

    suspend fun clearCache() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    // ──────────────────────────────────────────────
    // Internal
    // ──────────────────────────────────────────────

    private fun cacheKey(
        id: Int,
        language: String,
    ): Preferences.Key<String> =
        stringPreferencesKey(
            "$CACHE_KEY_PREFIX:$id:$language",
        )

    private fun decodeCache(
        raw: String?,
    ): AsmaulHusnaDetailCacheEntity? {

        if (raw.isNullOrBlank()) return null

        return try {

            val entity =
                json.decodeFromString<AsmaulHusnaDetailCacheEntity>(
                    raw,
                )

            entity.takeIf {
                it.schemaVersion ==
                        AsmaulHusnaDetailCacheEntity.CURRENT_SCHEMA_VERSION
            }

        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}