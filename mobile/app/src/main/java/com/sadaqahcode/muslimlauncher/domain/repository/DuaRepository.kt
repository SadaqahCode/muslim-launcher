package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import kotlinx.coroutines.flow.Flow

/**
 * Data access contract for the multilingual dua catalogue
 * and independently loaded dua group details.
 *
 * Cache-first policy:
 * - Fresh cache: return cached data.
 * - Stale cache: emit cache, then refresh.
 * - Missing cache: emit Loading, then fetch.
 *
 * Online-first policy:
 * - Fetch from network.
 * - Fall back to cache on failure.
 *
 * Cache validity:
 * - Positive: maximum cache age in seconds.
 * - Zero: always stale.
 * - Negative: compatible cache does not expire.
 */
interface DuaRepository {

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    fun getDuaItems(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<DuaItem>>>

    suspend fun refreshDuaItems():
            Result<List<DuaItem>>

    suspend fun getCachedItemsOnly():
            Result<List<DuaItem>>

    // ──────────────────────────────────────────────
    // Detail
    // ──────────────────────────────────────────────

    fun getDuaDetail(
        slug: String,
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<DuaDetail>>

    suspend fun refreshDuaDetail(
        slug: String,
    ): Result<DuaDetail>

    suspend fun getCachedDetailOnly(
        slug: String,
    ): Result<DuaDetail>

    // ──────────────────────────────────────────────
    // Cache management
    // ──────────────────────────────────────────────

    suspend fun getCachedDetailSlugs(): Set<String>

    suspend fun clearItemsCache()

    suspend fun clearDetailCache(slug: String)

    suspend fun clearAllDetailsCache()

    suspend fun clearCache()

    companion object {
        const val DEFAULT_CACHE_VALIDITY_SECONDS =
            3_600L
    }
}