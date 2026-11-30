package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.source.AdhkarLocalDataSource
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.AdhkarDtoMapper
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import com.sadaqahcode.muslimlauncher.domain.repository.AdhkarRepository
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
class AdhkarRepositoryImpl @Inject constructor(
    private val localDataSource: AdhkarLocalDataSource,
    private val apiService: ApiService,
    private val dtoMapper: AdhkarDtoMapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AdhkarRepository {

    private companion object {
        const val TAG = "AdhkarRepo"

        const val ERROR_NETWORK_NO_CACHE =
            "Failed to connect to the network & no adhkar data is available."

        const val ERROR_NO_CACHE =
            "No adhkar data is available."

        const val ERROR_REFRESH_FAILED =
            "Failed to load adhkar data & no cache is available."
    }

    // ──────────────────────────────────────────────
    // Get adhkar
    // ──────────────────────────────────────────────

    override fun getAdhkar(
        tryOnlineFirst: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<List<Adhkar>>> = flow {

        dlog.d(
            TAG,
            "getAdhkar: onlineFirst=$tryOnlineFirst",
        )

        // Online-first

        if (tryOnlineFirst) {
            emit(Result.Loading)

            val result = fetchAndCacheWithFallback(
                errorMessage = ERROR_NETWORK_NO_CACHE,
            )

            emit(result)

            return@flow
        }

        // Cache-first

        val cachedData = loadFromCache()

        val isCacheValid = if (cachedData != null) {
            checkCacheValidity(cacheValiditySeconds)
        } else {
            false
        }

        // Valid cache

        if (cachedData != null && isCacheValid) {
            dlog.i(
                TAG,
                "Valid cache hit: ${cachedData.size} items",
            )

            emit(Result.Success(cachedData))

            return@flow
        }

        // Stale or missing cache

        if (cachedData != null) {
            dlog.i(
                TAG,
                "Emitting stale cache: ${cachedData.size} items",
            )

            emit(Result.Success(cachedData))
        } else {
            emit(Result.Loading)
        }

        // Network refresh

        val freshData = try {
            fetchAndCache()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(
                TAG,
                "Network refresh failed: ${e.message}",
            )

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

    override suspend fun refreshAdhkar():
            Result<List<Adhkar>> = withContext(dispatcher) {

        dlog.d(TAG, "refreshAdhkar")

        fetchAndCacheWithFallback(
            errorMessage = ERROR_REFRESH_FAILED,
        )
    }

    // ──────────────────────────────────────────────
    // Cache only
    // ──────────────────────────────────────────────

    override suspend fun getCachedOnly():
            Result<List<Adhkar>> = withContext(dispatcher) {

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
    ): Result<List<Adhkar>> {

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

    private suspend fun fetchAndCache(): List<Adhkar> {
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

    private suspend fun fetchFromNetwork(): List<Adhkar> {
        dlog.d(TAG, "Fetching from API")

        val startTime = System.currentTimeMillis()

        val response = apiService.getAdhkar()
        val items = dtoMapper.toDomain(response)

        require(items.isNotEmpty()) {
            "API returned empty adhkar items"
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

    private suspend fun loadFromCache(): List<Adhkar>? {
        return try {
            localDataSource
                .getCachedContent()
                .first()
                ?.takeIf { it.isNotEmpty() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(
                TAG,
                "Cache load failed: ${e.message}",
            )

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
            dlog.e(
                TAG,
                "Cache validation failed: ${e.message}",
            )

            false
        }
    }
}