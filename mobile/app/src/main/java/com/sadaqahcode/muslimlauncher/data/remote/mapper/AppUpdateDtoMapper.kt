package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdate
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateChannel
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateDecision
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateRelease
import java.net.URI
import java.net.URISyntaxException

internal fun AppUpdateResponseDto.toDomain(): AppUpdate? {
    val updatePolicy = when (policy) {
        "required" -> AppUpdatePolicy.Required
        "optional" -> AppUpdatePolicy.Optional
        "silent" -> AppUpdatePolicy.Silent
        "latest" -> AppUpdatePolicy.Latest
        else -> return null
    }

    val version = currentVersion.trim()
    if (version.isEmpty() || ptVersion < 0 || updateAvailable != (updatePolicy != AppUpdatePolicy.Latest)) {
        return null
    }

    val downloadUrls = distribution.mapNotNull { (id, channel) ->
        val kind = when (id) {
            "github" -> AppUpdateChannel.GitHub
            "fdroid" -> AppUpdateChannel.FDroid
            "google_play" -> AppUpdateChannel.GooglePlay
            else -> return@mapNotNull null
        }
        val url = channel.url?.trim()
        if (channel.enabled && url != null && url.isHttpsDownloadUrl()) kind to url else null
    }.toMap()

    return AppUpdate(
        decision = AppUpdateDecision(
            policy = updatePolicy,
            release = AppUpdateRelease(version, ptVersion),
            downloadUrls = downloadUrls,
        ),
        whatsNew = whatsNew,
    )
}

private fun String.isHttpsDownloadUrl(): Boolean = try {
    val uri = URI(this)
    uri.scheme.equals("https", ignoreCase = true) && uri.host != null && uri.userInfo == null
} catch (_: URISyntaxException) {
    false
}
