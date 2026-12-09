package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AnnualDataResponseDto<T>(
    val data: T? = null,
    val meta: AnnualDataMetaDto = AnnualDataMetaDto(),
    val success: Boolean? = null,
    val code: String? = null,
)

@Serializable
data class AnnualDataMetaDto(
    val unchanged: Boolean = false,
    val stale: Boolean = false,
)
