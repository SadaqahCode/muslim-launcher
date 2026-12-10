package com.sadaqahcode.muslimlauncher.data.repository

import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.BuildConfig
import com.sadaqahcode.muslimlauncher.data.local.store.AppUpdateCacheSnapshot
import com.sadaqahcode.muslimlauncher.data.local.store.AppUpdateCacheStore
import com.sadaqahcode.muslimlauncher.data.local.store.CachedAppUpdateDecision
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.mapper.toDomain
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdate
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal enum class AppUpdateRefreshStatus { Checking, Ready, Failed }

internal data class AppUpdateCheck(
    val update: AppUpdate?,
    val refreshStatus: AppUpdateRefreshStatus,
    val promptPolicy: AppUpdatePolicy?,
    val nextCheckAtMillis: Long? = null,
)

@Singleton
internal class AppUpdateRepository(
    private val fetchUpdate: suspend (String) -> AppUpdateResponseDto,
    private val cache: AppUpdateCacheStore,
    private val installedVersionCode: Long,
    private val nowMillis: () -> Long,
    private val ioDispatcher: CoroutineDispatcher,
) {
    @Inject constructor(
        api: ApiService,
        cache: AppUpdateCacheStore,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ) : this(
        fetchUpdate = { api.getAppUpdate(it) },
        cache = cache,
        installedVersionCode = BuildConfig.VERSION_CODE.toLong(),
        nowMillis = System::currentTimeMillis,
        ioDispatcher = ioDispatcher,
    )

    private val refreshLock = Mutex()

    fun check(language: AppLanguage, forceRefresh: Boolean = false): Flow<AppUpdateCheck> = flow {
        val cached = readCache(language)
        if (!forceRefresh && cached.isFreshForLanguage()) {
            emit(cached.toCheck(AppUpdateRefreshStatus.Ready))
            return@flow
        }

        emit(cached.toCheck(AppUpdateRefreshStatus.Checking))
        emit(refreshLock.withLock {
            val latest = readCache(language)
            if (!forceRefresh && latest.isFreshForLanguage()) {
                latest.toCheck(AppUpdateRefreshStatus.Ready)
            } else {
                refresh(language, latest ?: cached)
            }
        })
    }.flowOn(ioDispatcher)

    private suspend fun refresh(language: AppLanguage, cached: AppUpdateCacheSnapshot?): AppUpdateCheck {
        val update = try {
            requireNotNull(fetchUpdate(language.code).toDomain()) { "Invalid app update response" }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            debugPrint.w("AppUpdateRepository", "Update check failed: ${error.javaClass.simpleName}")
            return cached.toCheck(AppUpdateRefreshStatus.Failed)
        }

        val entry = CachedAppUpdateDecision(installedVersionCode, nowMillis(), update.decision)
        try {
            cache.save(entry, language, update.whatsNew)
        } catch (error: IOException) {
            debugPrint.w("AppUpdateRepository", "Update cache write failed: ${error.javaClass.simpleName}")
        }
        return AppUpdateCheck(
            update = update,
            refreshStatus = AppUpdateRefreshStatus.Ready,
            promptPolicy = update.promptPolicy(),
            nextCheckAtMillis = entry.expiresAtMillis,
        )
    }

    private suspend fun readCache(language: AppLanguage): AppUpdateCacheSnapshot? = try {
        cache.read(language)?.takeIf { it.entry.isForInstalledVersion(installedVersionCode) }
    } catch (error: IOException) {
        debugPrint.w("AppUpdateRepository", "Update cache read failed: ${error.javaClass.simpleName}")
        null
    }

    private fun AppUpdateCacheSnapshot?.isFreshForLanguage(): Boolean =
        this != null && entry.isFresh(installedVersionCode, nowMillis()) &&
            (!entry.decision.updateAvailable || notes != null)

    private fun AppUpdateCacheSnapshot?.toCheck(status: AppUpdateRefreshStatus): AppUpdateCheck {
        val cachedUpdate = this?.update
        val promptPolicy = if (this != null && entry.isUsableOffline(installedVersionCode, nowMillis())) {
            cachedUpdate?.promptPolicy()
        } else {
            null
        }
        val nextCheckAtMillis = when (status) {
            AppUpdateRefreshStatus.Checking -> null
            AppUpdateRefreshStatus.Ready -> this?.entry?.expiresAtMillis
            AppUpdateRefreshStatus.Failed -> nowMillis() + RETRY_DELAY_MILLIS
        }
        return AppUpdateCheck(cachedUpdate, status, promptPolicy, nextCheckAtMillis)
    }

    private fun AppUpdate.promptPolicy(): AppUpdatePolicy? = when {
        decision.canRequireUpdate -> AppUpdatePolicy.Required
        decision.policy == AppUpdatePolicy.Optional -> AppUpdatePolicy.Optional
        else -> null
    }

    private companion object {
        const val RETRY_DELAY_MILLIS = 10 * 60 * 1_000L
    }
}
