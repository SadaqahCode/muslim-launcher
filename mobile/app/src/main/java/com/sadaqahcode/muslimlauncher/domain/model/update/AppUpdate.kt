package com.sadaqahcode.muslimlauncher.domain.model.update

import kotlinx.serialization.Serializable

@Serializable
enum class AppUpdatePolicy {
    Required,
    Optional,
    Silent,
    Latest,
}

@Serializable
enum class AppUpdateChannel {
    GitHub,
    FDroid,
    GooglePlay,
}

@Serializable
data class AppUpdateRelease(val version: String, val ptVersion: Int)

@Serializable
data class AppUpdateDecision(
    val policy: AppUpdatePolicy,
    val release: AppUpdateRelease,
    val downloadUrls: Map<AppUpdateChannel, String> = emptyMap(),
) {
    val updateAvailable: Boolean get() = policy != AppUpdatePolicy.Latest

    val canRequireUpdate: Boolean
        get() = policy == AppUpdatePolicy.Required && downloadUrls.isNotEmpty()
}

data class AppUpdate(
    val decision: AppUpdateDecision,
    val whatsNew: List<String> = emptyList(),
)
