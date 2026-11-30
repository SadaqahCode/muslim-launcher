package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.Salawat
import kotlinx.coroutines.flow.Flow

/**
 * Data access contract for multilingual salawat content.
 *
 * Language resolution is handled at the presentation layer.
 * A single cache serves all supported locales.
 */
interface SalawatRepository {

    /**
     * Loads salawat using the selected cache policy.
     *
     * Cache-first:
     * - Valid cache: skip network.
     * - Stale cache: emit cache, then refresh.
     * - Missing cache: emit Loading, then fetch.
     *
     * Online-first:
     * - Fetch from network, falling back to cache on failure.
     *
     * @param cacheValiditySeconds Cache freshness threshold:
     *   - Positive: maximum cache age in seconds.
     *   - Zero: always stale.
     *   - Negative: no expiration for a compatible cache.
     */
    fun getSalawat(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long = DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<Salawat>>>

    /**
     * Forces a network refresh while preserving existing cache
     * until fresh content is successfully saved.
     */
    suspend fun refreshSalawat(): Result<List<Salawat>>

    /**
     * Reads cached content without accessing the network.
     */
    suspend fun getCachedOnly(): Result<List<Salawat>>

    /**
     * Removes all locally cached salawat content.
     */
    suspend fun clearCache()

    companion object {
        /** Default cache freshness window: 1 hour. */
        const val DEFAULT_CACHE_VALIDITY_SECONDS = 3_600L
    }
}