package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.source.SalawatLocalDataSource
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.SalawatDtoMapper
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.Salawat
import com.sadaqahcode.muslimlauncher.domain.repository.SalawatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SalawatRepositoryImpl @Inject constructor(
    private val localDataSource: SalawatLocalDataSource,
    private val apiService: ApiService,
    private val dtoMapper: SalawatDtoMapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : SalawatRepository {

    private companion object {
        const val TAG = "SalawatRepo"

        const val ERROR_NETWORK_NO_CACHE =
            "Failed to connect to the network & no salawat data is available."

        const val ERROR_NO_CACHE =
            "No salawat data is available."

        const val ERROR_REFRESH_FAILED =
            "Failed to load salawat data & no cache is available."
    }

    // ──────────────────────────────────────────────
    // Get salawat
    // ──────────────────────────────────────────────

    override fun getSalawat(
        tryOnlineFirst: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<List<Salawat>>> = flow {

        dlog.d(
            TAG,
            "getSalawat: onlineFirst=$tryOnlineFirst",
        )

        // Online-first mode

        if (tryOnlineFirst) {
            emit(Result.Loading)

            val result = fetchAndCacheWithFallback(
                errorMessage = ERROR_NETWORK_NO_CACHE,
            )

            emit(result)

            return@flow
        }

        // Cache-first mode

        val cachedData = loadFromCache()

        val isCacheValid = if (cachedData != null) {
            checkCacheValidity(cacheValiditySeconds)
        } else {
            false
        }

        // Fresh cache: skip network

        if (cachedData != null && isCacheValid) {
            dlog.i(
                TAG,
                "Valid cache hit: ${cachedData.size} items",
            )

            emit(Result.Success(cachedData))

            return@flow
        }

        // Stale cache: display immediately

        if (cachedData != null) {
            dlog.i(
                TAG,
                "Emitting stale cache: ${cachedData.size} items",
            )

            emit(Result.Success(cachedData))
        } else {
            emit(Result.Loading)
        }

        // Refresh from network

        val freshData = try {
            fetchAndCache()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(TAG, "Network refresh failed: ${e.message}")

            if (cachedData == null) {
                emit(
                    Result.Error(
                        e,
                        ERROR_NETWORK_NO_CACHE,
                    )
                )
            } else {
                dlog.i(TAG, "Keeping stale cache")
            }

            return@flow
        }

        emit(Result.Success(freshData))

    }.flowOn(dispatcher)

    // ──────────────────────────────────────────────
    // Force refresh
    // ──────────────────────────────────────────────

    override suspend fun refreshSalawat():
            Result<List<Salawat>> = withContext(dispatcher) {

        dlog.d(TAG, "refreshSalawat")

        fetchAndCacheWithFallback(
            errorMessage = ERROR_REFRESH_FAILED,
        )
    }

    // ──────────────────────────────────────────────
    // Cache only
    // ──────────────────────────────────────────────

    override suspend fun getCachedOnly():
            Result<List<Salawat>> = withContext(dispatcher) {

        val cachedData = loadFromCache()

        if (cachedData != null) {
            Result.Success(cachedData)
        } else {
            Result.Error(
                IllegalStateException(ERROR_NO_CACHE),
            )
        }
    }

    override suspend fun clearCache() = withContext(dispatcher) {
        localDataSource.clearCache()

        dlog.i(TAG, "Cache cleared")
    }

    // ──────────────────────────────────────────────
    // Network + cache
    // ──────────────────────────────────────────────

    private suspend fun fetchAndCacheWithFallback(
        errorMessage: String,
    ): Result<List<Salawat>> {

        return try {
            Result.Success(fetchAndCache())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(TAG, "Fetch failed: ${e.message}")

            val cachedData = loadFromCache()

            if (cachedData != null) {
                dlog.i(TAG, "Using cached data as fallback")

                Result.Success(cachedData)
            } else {
                Result.Error(e, errorMessage)
            }
        }
    }

    private suspend fun fetchAndCache(): List<Salawat> {
        val freshData = fetchFromNetwork()

        try {
            localDataSource.saveCache(freshData)

            dlog.i(
                TAG,
                "Cache updated: ${freshData.size} items",
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(
                TAG,
                "Failed to save cache: ${e.message}",
            )
        }

        return freshData
    }

    // ──────────────────────────────────────────────
    // Network
    // ──────────────────────────────────────────────

    private suspend fun fetchFromNetwork(): List<Salawat> {
        dlog.d(TAG, "Fetching from API")

        val startTime = System.currentTimeMillis()

        val response = apiService.getSalawat()
        val items = dtoMapper.toDomain(response)

        require(items.isNotEmpty()) {
            "API returned empty salawat items"
        }

        val duration =
            System.currentTimeMillis() - startTime

        dlog.i(
            TAG,
            "API completed in ${duration}ms, items=${items.size}",
        )

        return items
    }

    // ──────────────────────────────────────────────
    // Local cache
    // ──────────────────────────────────────────────

    private suspend fun loadFromCache(): List<Salawat>? {
        return try {
            localDataSource
                .getCachedContent()
                .first()
                ?.takeIf { it.isNotEmpty() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(TAG, "Cache load failed: ${e.message}")

            null
        }
    }

    private suspend fun checkCacheValidity(
        maxAgeSeconds: Long,
    ): Boolean {
        return try {
            localDataSource.isCacheValid(maxAgeSeconds)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(TAG, "Cache validation failed: ${e.message}")

            false
        }
    }
}