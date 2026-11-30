package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItem
import kotlinx.coroutines.flow.Flow

/**
 * Data access contract for multilingual dhikr content.
 *
 * Each dhikr item contains localized translations and ordered
 * dhikr entries with their repetition counts.
 *
 * Language resolution is handled at the presentation layer.
 * A single cache serves all supported locales.
 */
interface DhikrRepository {

    /**
     * Observes the dhikr catalogue using the selected cache policy.
     *
     * Cache-first:
     * - Valid cache: emit immediately without a network request.
     * - Stale cache: emit immediately, then attempt a network refresh.
     * - Missing cache: emit Loading, then fetch from the network.
     * - Failed refresh: preserve existing cached content.
     *
     * Online-first:
     * - Emit Loading, then attempt a network fetch.
     * - Fall back to cached content on failure.
     * - Emit Error if no usable data is available.
     *
     * @param tryOnlineFirst Whether to prioritize the network.
     * @param cacheValiditySeconds Cache freshness threshold:
     *   - Positive: maximum cache age in seconds.
     *   - Zero: always stale.
     *   - Negative: no expiration for a compatible, non-empty cache.
     */
    fun getDhikrItems(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long = DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<DhikrItem>>>

    /**
     * Forces a network refresh regardless of cache freshness.
     *
     * Existing cache is preserved until fresh data is successfully saved.
     * Falls back to cached content if the network request fails.
     */
    suspend fun refreshDhikrItems(): Result<List<DhikrItem>>

    /**
     * Reads cached content without accessing the network.
     * Returns Error when no usable cache is available.
     */
    suspend fun getCachedOnly(): Result<List<DhikrItem>>

    /**
     * Removes all locally cached dhikr content.
     */
    suspend fun clearCache()

    companion object {
        /** Default cache freshness window: 1 hour. */
        const val DEFAULT_CACHE_VALIDITY_SECONDS = 3_600L
    }
}