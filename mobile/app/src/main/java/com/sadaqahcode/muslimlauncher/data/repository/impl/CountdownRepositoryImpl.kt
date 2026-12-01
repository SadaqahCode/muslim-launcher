package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.source.CountdownLocalDataSource
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.CountdownDtoMapper
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDateRange
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDetail
import com.sadaqahcode.muslimlauncher.domain.repository.CountdownRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountdownRepositoryImpl @Inject constructor(
    private val localDataSource: CountdownLocalDataSource,
    private val apiService: ApiService,
    private val dtoMapper: CountdownDtoMapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : CountdownRepository {

    private companion object {
        const val TAG = "CountdownRepo"
    }

    private val calendarsMutex = Mutex()
    private val detailMutex = Mutex()

    // ──────────────────────────────────────────────
    // Calendar catalogue
    // ──────────────────────────────────────────────

    override fun getCalendars(
        forceRefresh: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<List<CountdownCalendar>>> =
        getContent(
            label = "calendars",
            forceRefresh = forceRefresh,
            mutex = calendarsMutex,

            loadCache = {
                localDataSource
                    .getCachedCalendars()
                    .first()
            },

            isCacheValid = {
                localDataSource.isCalendarsCacheValid(
                    cacheValiditySeconds,
                )
            },

            fetch = {

                val response =
                    apiService.getCountdownCalendars()

                val items =
                    dtoMapper.toDomain(response)

                require(items.isNotEmpty()) {
                    "API returned empty countdown calendars"
                }

                require(
                    items.distinctBy { it.id }.size ==
                            items.size
                ) {
                    "API returned duplicate calendar IDs"
                }

                items
            },

            saveCache = {
                localDataSource.saveCalendars(it)
            },
        )

    // ──────────────────────────────────────────────
    // Calendar detail
    // ──────────────────────────────────────────────

    override fun getDetail(
        calendarId: String,
        range: CountdownDateRange,
        forceRefresh: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<CountdownDetail>> =
        getContent(
            label = "detail:$calendarId:" +
                    "${range.startDate}:${range.endDate}",

            forceRefresh = forceRefresh,

            mutex = detailMutex,

            loadCache = {
                localDataSource
                    .getCachedDetail(
                        calendarId = calendarId,
                        range = range,
                    )
                    .first()
            },

            isCacheValid = {
                localDataSource.isDetailCacheValid(
                    calendarId = calendarId,
                    range = range,
                    maxAgeSeconds = cacheValiditySeconds,
                )
            },

            fetch = {

                val response =
                    apiService.getCountdownDetail(
                        calendar = calendarId,
                        startDate = range.startDate.toString(),
                        endDate = range.endDate.toString(),
                    )

                val detail =
                    dtoMapper.toDomain(response)

                require(detail.calendar.id == calendarId) {
                    "Unexpected countdown calendar ID"
                }

                require(detail.range == range) {
                    "Unexpected countdown date range"
                }

                require(
                    detail.events.all { it.date in range }
                ) {
                    "Countdown event outside requested range"
                }

                require(
                    detail.events.distinctBy { it.id }.size ==
                            detail.events.size
                ) {
                    "API returned duplicate countdown events"
                }

                detail
            },

            saveCache = {
                localDataSource.saveDetail(it)
            },
        )

    // ──────────────────────────────────────────────
    // Cache-first pipeline
    // ──────────────────────────────────────────────

    private fun <T : Any> getContent(
        label: String,
        forceRefresh: Boolean,
        mutex: Mutex,
        loadCache: suspend () -> T?,
        isCacheValid: suspend () -> Boolean,
        fetch: suspend () -> T,
        saveCache: suspend (T) -> Unit,
    ): Flow<Result<T>> = flow {

        dlog.d(
            TAG,
            "getContent: $label, forceRefresh=$forceRefresh",
        )

        // Read cache first.

        val cachedData = readCache(
            label = label,
            loadCache = loadCache,
        )

        if (cachedData != null) {

            emit(Result.Success(cachedData))

        } else {

            emit(Result.Loading)
        }

        // Skip network when cache is still valid.

        if (
            cachedData != null &&
            !forceRefresh &&
            checkCacheValidity(label, isCacheValid)
        ) {
            dlog.i(TAG, "Valid cache: $label")

            return@flow
        }

        // Refresh from network.
        //
        // Serialize requests to avoid concurrent cache writes.

        val freshData = try {

            mutex.withLock {

                // Another request may have already refreshed
                // the cache while this request was waiting.

                if (!forceRefresh) {

                    val latestCache = readCache(
                        label = label,
                        loadCache = loadCache,
                    )

                    if (
                        latestCache != null &&
                        checkCacheValidity(
                            label,
                            isCacheValid,
                        )
                    ) {
                        return@withLock latestCache
                    }
                }

                dlog.d(TAG, "Fetching API: $label")

                val startTime =
                    System.currentTimeMillis()

                val data = fetch()

                val duration =
                    System.currentTimeMillis() - startTime

                dlog.i(
                    TAG,
                    "API completed in ${duration}ms: $label",
                )

                try {

                    saveCache(data)

                    dlog.i(TAG, "Cache updated: $label")

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {

                    dlog.e(
                        TAG,
                        "Cache write failed: $label, ${e.message}",
                    )
                }

                data
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Refresh failed: $label, ${e.message}",
            )

            if (cachedData == null) {

                // Another request may have populated the
                // cache before the current request failed.

                val fallback = readCache(
                    label = label,
                    loadCache = loadCache,
                )

                if (fallback != null) {

                    emit(Result.Success(fallback))

                } else {

                    emit(
                        Result.Error(
                            e,
                            "Failed to load countdown data " +
                                    "& no cache is available.",
                        ),
                    )
                }

            } else {

                dlog.i(TAG, "Keeping stale cache: $label")
            }

            return@flow
        }

        if (freshData != cachedData) {
            emit(Result.Success(freshData))
        }

    }.flowOn(dispatcher)

    // ──────────────────────────────────────────────
    // Cache helpers
    // ──────────────────────────────────────────────

    private suspend fun <T : Any> readCache(
        label: String,
        loadCache: suspend () -> T?,
    ): T? =
        try {

            loadCache()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Cache read failed: $label, ${e.message}",
            )

            null
        }

    private suspend fun checkCacheValidity(
        label: String,
        isCacheValid: suspend () -> Boolean,
    ): Boolean =
        try {

            isCacheValid()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Cache validation failed: $label, ${e.message}",
            )

            false
        }

    // ──────────────────────────────────────────────
    // Clear cache
    // ──────────────────────────────────────────────

    override suspend fun clearCache() =
        withContext(dispatcher) {

            calendarsMutex.withLock {
                detailMutex.withLock {
                    localDataSource.clearCache()
                }
            }

            dlog.i(TAG, "Countdown cache cleared")
        }
}