package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.source.DuaCacheSnapshot
import com.sadaqahcode.muslimlauncher.data.local.source.DuaLocalDataSource
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.DuaDtoMapper
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.repository.DuaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuaRepositoryImpl @Inject constructor(
    private val localDataSource: DuaLocalDataSource,
    private val apiService: ApiService,
    private val dtoMapper: DuaDtoMapper,
    @IoDispatcher
    private val dispatcher: CoroutineDispatcher,
) : DuaRepository {

    private companion object {
        const val TAG = "DuaRepo"

        const val ERROR_ITEMS_UNAVAILABLE =
            "No dua catalogue is available."

        const val ERROR_DETAIL_UNAVAILABLE =
            "No dua detail is available."

        const val ERROR_ITEMS_NETWORK =
            "Failed to load dua catalogue & no cache is available."

        const val ERROR_DETAIL_NETWORK =
            "Failed to load dua detail & no cache is available."
    }

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    override fun getDuaItems(
        tryOnlineFirst: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<List<DuaItem>>> =
        loadWithCachePolicy(
            label = "catalogue",
            tryOnlineFirst = tryOnlineFirst,
            cacheValiditySeconds = cacheValiditySeconds,
            errorMessage = ERROR_ITEMS_NETWORK,
            readCache = localDataSource::getCachedItems,
            fetchNetwork = ::fetchItemsFromNetwork,
            saveCache = localDataSource::saveItemsCache,
        )

    override suspend fun refreshDuaItems():
            Result<List<DuaItem>> =
        withContext(dispatcher) {
            fetchWithFallback(
                label = "catalogue",
                errorMessage = ERROR_ITEMS_NETWORK,
                readCache = localDataSource::getCachedItems,
                fetchNetwork = ::fetchItemsFromNetwork,
                saveCache = localDataSource::saveItemsCache,
            )
        }

    override suspend fun getCachedItemsOnly():
            Result<List<DuaItem>> =
        withContext(dispatcher) {
            cachedOnly(
                label = "catalogue",
                errorMessage = ERROR_ITEMS_UNAVAILABLE,
                readCache = localDataSource::getCachedItems,
            )
        }

    // ──────────────────────────────────────────────
    // Detail
    // ──────────────────────────────────────────────

    override fun getDuaDetail(
        slug: String,
        tryOnlineFirst: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<DuaDetail>> =
        loadWithCachePolicy(
            label = "detail[$slug]",
            tryOnlineFirst = tryOnlineFirst,
            cacheValiditySeconds = cacheValiditySeconds,
            errorMessage = ERROR_DETAIL_NETWORK,
            readCache = {
                localDataSource.getCachedDetail(slug)
            },
            fetchNetwork = {
                fetchDetailFromNetwork(slug)
            },
            saveCache = localDataSource::saveDetailCache,
        )

    override suspend fun refreshDuaDetail(
        slug: String,
    ): Result<DuaDetail> =
        withContext(dispatcher) {
            fetchWithFallback(
                label = "detail[$slug]",
                errorMessage = ERROR_DETAIL_NETWORK,
                readCache = {
                    localDataSource.getCachedDetail(slug)
                },
                fetchNetwork = {
                    fetchDetailFromNetwork(slug)
                },
                saveCache = localDataSource::saveDetailCache,
            )
        }

    override suspend fun getCachedDetailOnly(
        slug: String,
    ): Result<DuaDetail> =
        withContext(dispatcher) {
            cachedOnly(
                label = "detail[$slug]",
                errorMessage = ERROR_DETAIL_UNAVAILABLE,
                readCache = {
                    localDataSource.getCachedDetail(slug)
                },
            )
        }

    // ──────────────────────────────────────────────
    // Network
    // ──────────────────────────────────────────────

    private suspend fun fetchItemsFromNetwork():
            List<DuaItem> {

        dlog.d(TAG, "Fetching catalogue from API")

        val startTime = System.currentTimeMillis()

        val response = apiService.getDuaItems()
        val items = dtoMapper.toDomain(response)

        require(items.isNotEmpty()) {
            "API returned empty dua catalogue"
        }

        val duration =
            System.currentTimeMillis() - startTime

        dlog.i(
            TAG,
            "Catalogue API completed in ${duration}ms, " +
                    "items=${items.size}",
        )

        return items
    }

    private suspend fun fetchDetailFromNetwork(
        slug: String,
    ): DuaDetail {

        require(slug.isNotBlank()) {
            "Dua slug must not be blank"
        }

        dlog.d(TAG, "Fetching detail[$slug] from API")

        val startTime = System.currentTimeMillis()

        val response = apiService.getDuaDetail(slug)
        val detail = dtoMapper.toDomain(response)

        require(detail.slug == slug) {
            "Unexpected detail slug: " +
                    "requested=$slug, received=${detail.slug}"
        }

        require(detail.duas.isNotEmpty()) {
            "API returned empty dua detail for $slug"
        }

        val duration =
            System.currentTimeMillis() - startTime

        dlog.i(
            TAG,
            "Detail[$slug] API completed in ${duration}ms, " +
                    "items=${detail.count}",
        )

        return detail
    }

    // ──────────────────────────────────────────────
    // Shared cache policy
    // ──────────────────────────────────────────────

    private fun <T> loadWithCachePolicy(
        label: String,
        tryOnlineFirst: Boolean,
        cacheValiditySeconds: Long,
        errorMessage: String,
        readCache: suspend () -> DuaCacheSnapshot<T>?,
        fetchNetwork: suspend () -> T,
        saveCache: suspend (T) -> Unit,
    ): Flow<Result<T>> = flow {

        dlog.d(
            TAG,
            "get $label: onlineFirst=$tryOnlineFirst",
        )

        // Online-first

        if (tryOnlineFirst) {
            emit(Result.Loading)

            val result = fetchWithFallback(
                label = label,
                errorMessage = errorMessage,
                readCache = readCache,
                fetchNetwork = fetchNetwork,
                saveCache = saveCache,
            )

            emit(result)

            return@flow
        }

        // Cache-first

        val cached = readCacheSafely(
            label = label,
            readCache = readCache,
        )

        // Fresh cache

        if (
            cached != null &&
            cached.isValid(cacheValiditySeconds)
        ) {
            dlog.i(TAG, "Valid cache hit: $label")

            emit(Result.Success(cached.data))

            return@flow
        }

        // Stale or missing cache

        if (cached != null) {
            dlog.i(TAG, "Emitting stale cache: $label")

            emit(Result.Success(cached.data))
        } else {
            emit(Result.Loading)
        }

        // Network refresh

        val freshData = try {
            fetchAndCache(
                label = label,
                fetchNetwork = fetchNetwork,
                saveCache = saveCache,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Network refresh failed for $label: " +
                        e.message,
            )

            if (cached == null) {
                emit(
                    Result.Error(
                        e,
                        errorMessage,
                    )
                )
            } else {
                dlog.i(
                    TAG,
                    "Keeping stale cache: $label",
                )
            }

            return@flow
        }

        emit(Result.Success(freshData))

    }.flowOn(dispatcher)

    // ──────────────────────────────────────────────
    // Fetch with cache fallback
    // ──────────────────────────────────────────────

    private suspend fun <T> fetchWithFallback(
        label: String,
        errorMessage: String,
        readCache: suspend () -> DuaCacheSnapshot<T>?,
        fetchNetwork: suspend () -> T,
        saveCache: suspend (T) -> Unit,
    ): Result<T> {

        return try {
            Result.Success(
                fetchAndCache(
                    label = label,
                    fetchNetwork = fetchNetwork,
                    saveCache = saveCache,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Fetch failed for $label: ${e.message}",
            )

            val cached = readCacheSafely(
                label = label,
                readCache = readCache,
            )

            if (cached != null) {
                dlog.i(
                    TAG,
                    "Using cache fallback: $label",
                )

                Result.Success(cached.data)
            } else {
                Result.Error(
                    e,
                    errorMessage,
                )
            }
        }
    }

    // ──────────────────────────────────────────────
    // Fetch and persist
    // ──────────────────────────────────────────────

    private suspend fun <T> fetchAndCache(
        label: String,
        fetchNetwork: suspend () -> T,
        saveCache: suspend (T) -> Unit,
    ): T {

        val freshData = fetchNetwork()

        try {
            saveCache(freshData)

            dlog.i(
                TAG,
                "Cache updated: $label",
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Cache save failed for $label: " +
                        e.message,
            )
        }

        // Fresh content remains usable even if
        // local persistence failed.
        return freshData
    }

    // ──────────────────────────────────────────────
    // Safe cache reading
    // ──────────────────────────────────────────────

    private suspend fun <T> readCacheSafely(
        label: String,
        readCache: suspend () -> DuaCacheSnapshot<T>?,
    ): DuaCacheSnapshot<T>? {

        return try {
            readCache()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Cache load failed for $label: " +
                        e.message,
            )

            null
        }
    }

    private suspend fun <T> cachedOnly(
        label: String,
        errorMessage: String,
        readCache: suspend () -> DuaCacheSnapshot<T>?,
    ): Result<T> {

        val cached = readCacheSafely(
            label = label,
            readCache = readCache,
        )

        return if (cached != null) {
            Result.Success(cached.data)
        } else {
            Result.Error(
                IllegalStateException(errorMessage),
            )
        }
    }

    // ──────────────────────────────────────────────
    // Cache management
    // ──────────────────────────────────────────────

    override suspend fun getCachedDetailSlugs():
            Set<String> =
        withContext(dispatcher) {
            localDataSource.getCachedDetailSlugs()
        }

    override suspend fun clearItemsCache() =
        withContext(dispatcher) {
            localDataSource.clearItemsCache()

            dlog.i(TAG, "Catalogue cache cleared")
        }

    override suspend fun clearDetailCache(
        slug: String,
    ) = withContext(dispatcher) {

        localDataSource.clearDetailCache(slug)

        dlog.i(TAG, "Detail cache cleared: $slug")
    }

    override suspend fun clearAllDetailsCache() =
        withContext(dispatcher) {
            localDataSource.clearAllDetailsCache()

            dlog.i(TAG, "All detail caches cleared")
        }

    override suspend fun clearCache() =
        withContext(dispatcher) {
            localDataSource.clearCache()

            dlog.i(TAG, "All dua caches cleared")
        }
}