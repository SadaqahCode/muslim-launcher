package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppUpdateResponseDto(
    @SerialName("update_available") val updateAvailable: Boolean,
    val policy: String,
    @SerialName("current_version") val currentVersion: String,
    @SerialName("pt_version") val ptVersion: Int,
    val distribution: Map<String, AppUpdateDistributionDto> = emptyMap(),
    @SerialName("whats_new") val whatsNew: List<String> = emptyList(),
)

@Serializable
data class AppUpdateDistributionDto(
    val enabled: Boolean = false,
    val url: String? = null,
)
