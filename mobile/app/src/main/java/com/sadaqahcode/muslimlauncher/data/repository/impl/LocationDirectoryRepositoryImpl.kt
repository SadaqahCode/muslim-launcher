package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.source.CachedLocationDirectory
import com.sadaqahcode.muslimlauncher.data.local.source.LocationDirectoryLocalDataSource
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.toDomain
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationDirectory
import com.sadaqahcode.muslimlauncher.domain.repository.LocationDirectoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

class LocationDirectoryRepositoryImpl @Inject constructor(
    private val localDataSource: LocationDirectoryLocalDataSource,
    private val apiService: ApiService,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : LocationDirectoryRepository {

    private val countryLocks = ConcurrentHashMap<String, Mutex>()

    override fun getDirectory(
        countryCode: String,
        forceRefresh: Boolean,
    ): Flow<Result<LocationDirectory>> = flow {
        val requestedCountry = countryCode.trim()
        if (!COUNTRY_CODE.matches(requestedCountry)) {
            emit(Result.Error(IllegalArgumentException("Expected a two-letter country code")))
            return@flow
        }

        val country = requestedCountry.uppercase(Locale.ROOT)
        val lock = countryLocks.computeIfAbsent(country) { Mutex() }
        val cached = lock.withLock { readCache(country) }
        emit(cached?.let { Result.Success(it.directory) } ?: Result.Loading)

        if (!forceRefresh && cached?.isFresh() == true) return@flow

        val refreshed = try {
            lock.withLock {
                // A concurrent request may have filled the cache while this one was waiting.
                if (!forceRefresh) {
                    val latest = readCache(country)
                    if (latest?.isFresh() == true) return@withLock latest.directory
                }

                val response = apiService.getLocationDirectory(country).data
                val directory = response.toDomain(country)
                try {
                    localDataSource.save(
                        country,
                        CachedLocationDirectory(response, System.currentTimeMillis()),
                    )
                } catch (error: Exception) {
                    dlog.e(TAG, "Cache write failed for $country: ${error.message}")
                }
                directory
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            dlog.e(TAG, "Refresh failed for $country: ${error.message}")
            if (cached == null) {
                val fallback = lock.withLock { readCache(country) }
                emit(fallback?.let { Result.Success(it.directory) } ?: Result.Error(error))
            }
            return@flow
        }

        if (refreshed != cached?.directory) emit(Result.Success(refreshed))
    }.flowOn(dispatcher)

    private fun readCache(country: String): Snapshot? = try {
        localDataSource.read(country)?.let {
            Snapshot(it.directory.toDomain(country), it.fetchedAtMillis)
        }
    } catch (error: Exception) {
        dlog.e(TAG, "Cache read failed for $country: ${error.message}")
        null
    }

    private data class Snapshot(
        val directory: LocationDirectory,
        val fetchedAtMillis: Long,
    ) {
        fun isFresh(): Boolean =
            System.currentTimeMillis() - fetchedAtMillis in 0 until CACHE_VALIDITY_MILLIS
    }

    private companion object {
        const val TAG = "LocationDirectoryRepo"
        const val CACHE_VALIDITY_MILLIS = 7L * 24 * 60 * 60 * 1000
        val COUNTRY_CODE = Regex("[A-Za-z]{2}")
    }
}
