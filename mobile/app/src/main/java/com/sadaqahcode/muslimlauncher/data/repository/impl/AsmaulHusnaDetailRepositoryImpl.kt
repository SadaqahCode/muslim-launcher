package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.source.AsmaulHusnaDetailLocalDataSource
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.AsmaulHusnaDetailDtoMapper
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import com.sadaqahcode.muslimlauncher.domain.repository.AsmaulHusnaDetailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AsmaulHusnaDetailRepositoryImpl @Inject constructor(
    private val localDataSource: AsmaulHusnaDetailLocalDataSource,
    private val apiService: ApiService,
    private val dtoMapper: AsmaulHusnaDetailDtoMapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AsmaulHusnaDetailRepository {

    private companion object {

        const val TAG = "AsmaulHusnaDetailRepo"

        const val ERROR_INVALID_REQUEST =
            "Invalid Asmaul Husna detail request."

        const val ERROR_NO_CACHE =
            "Failed to load Asmaul Husna detail & no cache is available."

        val SUPPORTED_LANGUAGES = setOf(
            "en",
            "id",
            "ar",
            "ms",
            "ur",
            "hi",
        )
    }

    // ──────────────────────────────────────────────
    // Get detail
    // ──────────────────────────────────────────────

    override fun getDetail(
        id: Int,
        language: String,
        tryOnlineFirst: Boolean,
        cacheValiditySeconds: Long,
    ): Flow<Result<AsmaulHusnaDetail>> = flow {

        val normalizedLanguage = normalizeLanguage(language)

        if (
            id !in 1..99 ||
            normalizedLanguage !in SUPPORTED_LANGUAGES
        ) {

            emit(
                Result.Error(
                    IllegalArgumentException(ERROR_INVALID_REQUEST),
                    ERROR_INVALID_REQUEST,
                )
            )

            return@flow
        }

        dlog.d(
            TAG,
            "getDetail: id=$id, lang=$normalizedLanguage, " +
                    "onlineFirst=$tryOnlineFirst",
        )

        // Online-first mode

        if (tryOnlineFirst) {

            emit(Result.Loading)

            emit(
                fetchAndCacheWithFallback(
                    id = id,
                    language = normalizedLanguage,
                )
            )

            return@flow
        }

        // Cache-first mode

        val cached = loadFromCache(
            id = id,
            language = normalizedLanguage,
        )

        // Fresh cache: skip network

        if (
            cached != null &&
            cached.isFresh(cacheValiditySeconds)
        ) {

            dlog.i(
                TAG,
                "Valid cache hit: id=$id, lang=$normalizedLanguage",
            )

            emit(Result.Success(cached.detail))

            return@flow
        }

        // Stale cache: display immediately

        if (cached != null) {

            dlog.i(
                TAG,
                "Emitting stale cache: id=$id, lang=$normalizedLanguage",
            )

            emit(Result.Success(cached.detail))

        } else {
            emit(Result.Loading)
        }

        // Refresh from network

        val freshDetail = try {

            fetchAndCache(
                id = id,
                language = normalizedLanguage,
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Network refresh failed: ${e.message}",
            )

            if (cached == null) {

                emit(
                    Result.Error(
                        e,
                        ERROR_NO_CACHE,
                    )
                )

            } else {
                dlog.i(TAG, "Keeping stale cache")
            }

            return@flow
        }

        emit(Result.Success(freshDetail))

    }.flowOn(dispatcher)

    // ──────────────────────────────────────────────
    // Clear cache
    // ──────────────────────────────────────────────

    override suspend fun clearCache() {
        withContext(dispatcher) {

            localDataSource.clearCache()

            dlog.i(TAG, "Cache cleared")
        }
    }

    // ──────────────────────────────────────────────
    // Network + cache
    // ──────────────────────────────────────────────

    private suspend fun fetchAndCacheWithFallback(
        id: Int,
        language: String,
    ): Result<AsmaulHusnaDetail> {

        return try {

            Result.Success(
                fetchAndCache(
                    id = id,
                    language = language,
                )
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Fetch failed: ${e.message}",
            )

            val cached = loadFromCache(
                id = id,
                language = language,
            )

            if (cached != null) {

                dlog.i(
                    TAG,
                    "Using cached detail as fallback",
                )

                Result.Success(cached.detail)

            } else {

                Result.Error(
                    e,
                    ERROR_NO_CACHE,
                )
            }
        }
    }

    private suspend fun fetchAndCache(
        id: Int,
        language: String,
    ): AsmaulHusnaDetail {

        val freshDetail = fetchFromNetwork(
            id = id,
            language = language,
        )

        try {

            localDataSource.saveCache(freshDetail)

            dlog.i(
                TAG,
                "Cache updated: id=$id, lang=$language",
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            dlog.e(
                TAG,
                "Failed to save cache: ${e.message}",
            )
        }

        return freshDetail
    }

    // ──────────────────────────────────────────────
    // Network
    // ──────────────────────────────────────────────

    private suspend fun fetchFromNetwork(
        id: Int,
        language: String,
    ): AsmaulHusnaDetail {

        dlog.d(
            TAG,
            "Fetching from API: id=$id, lang=$language",
        )

        val startTime = System.currentTimeMillis()

        val response = apiService.getAsmaulHusnaDetail(
            id = id,
            language = language,
        )

        val detail = dtoMapper.toDomain(response)

        require(detail.asmaulHusnaId == id) {
            "Asmaul Husna detail ID does not match request"
        }

        require(detail.language == language) {
            "Asmaul Husna detail language does not match request"
        }

        val duration =
            System.currentTimeMillis() - startTime

        dlog.i(
            TAG,
            "API completed in ${duration}ms, " +
                    "id=$id, lang=$language",
        )

        return detail
    }

    // ──────────────────────────────────────────────
    // Local cache
    // ──────────────────────────────────────────────

    private suspend fun loadFromCache(
        id: Int,
        language: String,
    ): AsmaulHusnaDetailLocalDataSource.CachedDetail? {

        return try {

            localDataSource.getCachedContent(
                id = id,
                language = language,
            )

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

    // ──────────────────────────────────────────────
    // Language
    // ──────────────────────────────────────────────

    private fun normalizeLanguage(
        language: String,
    ): String =
        language.trim()
            .replace('_', '-')
            .substringBefore('-')
            .lowercase(Locale.ROOT)
            .let {
                if (it == "in") "id" else it
            }
}