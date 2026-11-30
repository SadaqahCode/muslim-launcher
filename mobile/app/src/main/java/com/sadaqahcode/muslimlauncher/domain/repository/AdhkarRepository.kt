package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import kotlinx.coroutines.flow.Flow

/**
 * Data access contract for multilingual morning
 * and evening remembrance content.
 *
 * A single catalogue and cache serve all time slots
 * and supported languages.
 */
interface AdhkarRepository {

    /**
     * Loads adhkar using the selected cache policy.
     *
     * Cache-first:
     * - Valid cache: skip network.
     * - Stale cache: emit cache, then refresh.
     * - Missing cache: emit Loading, then fetch.
     *
     * Online-first:
     * - Fetch from network.
     * - Fall back to cache on failure.
     *
     * @param cacheValiditySeconds Cache freshness threshold:
     *   - Positive: maximum cache age in seconds.
     *   - Zero: always stale.
     *   - Negative: no expiration for a compatible cache.
     */
    fun getAdhkar(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long = DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<Adhkar>>>

    /**
     * Forces a network refresh while preserving existing cache
     * until fresh content is successfully saved.
     */
    suspend fun refreshAdhkar(): Result<List<Adhkar>>

    /**
     * Reads cached content without accessing the network.
     */
    suspend fun getCachedOnly(): Result<List<Adhkar>>

    /**
     * Removes all locally cached adhkar content.
     */
    suspend fun clearCache()

    companion object {
        /** Default cache freshness window: 1 hour. */
        const val DEFAULT_CACHE_VALIDITY_SECONDS = 3_600L
    }
}