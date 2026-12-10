package com.sadaqahcode.muslimlauncher.data.local.store

import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateDecision
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateRelease
import kotlinx.serialization.Serializable

private const val FRESHNESS_MILLIS = 60 * 60 * 1_000L

@Serializable
internal data class CachedAppUpdateDecision(
    val installedVersionCode: Long,
    val fetchedAtMillis: Long,
    val decision: AppUpdateDecision,
) {
    val expiresAtMillis: Long get() = fetchedAtMillis + FRESHNESS_MILLIS

    fun isForInstalledVersion(versionCode: Long): Boolean = installedVersionCode == versionCode

    fun isFresh(versionCode: Long, nowMillis: Long): Boolean =
        isForInstalledVersion(versionCode) && nowMillis - fetchedAtMillis in 0 until FRESHNESS_MILLIS

    fun isUsableOffline(versionCode: Long, nowMillis: Long): Boolean =
        isFresh(versionCode, nowMillis) ||
            (isForInstalledVersion(versionCode) && decision.policy == AppUpdatePolicy.Required)

}

@Serializable
internal data class CachedAppUpdateNotes(
    val release: AppUpdateRelease,
    val language: String,
    val whatsNew: List<String>,
)
