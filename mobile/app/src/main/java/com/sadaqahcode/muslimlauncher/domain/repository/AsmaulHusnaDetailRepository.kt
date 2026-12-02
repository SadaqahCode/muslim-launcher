package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import kotlinx.coroutines.flow.Flow

/**
 * Data access contract for localized Asmaul Husna details.
 *
 * Each detail is independently cached by ID and language.
 * The local Asmaul Husna catalogue is not managed by this repository.
 */
interface AsmaulHusnaDetailRepository {

    /**
     * Loads a detail using the selected cache policy.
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
    fun getDetail(
        id: Int,
        language: String,
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long = DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<AsmaulHusnaDetail>>

    /**
     * Removes all locally cached remote details.
     *
     * Does not affect the local Asmaul Husna catalogue.
     */
    suspend fun clearCache()

    companion object {
        /** Default cache freshness window: 1 hour. */
        const val DEFAULT_CACHE_VALIDITY_SECONDS = 3_600L
    }
}