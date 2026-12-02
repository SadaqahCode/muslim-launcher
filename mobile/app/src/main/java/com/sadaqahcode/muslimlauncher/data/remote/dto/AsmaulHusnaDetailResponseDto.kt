package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AsmaulHusnaDetailResponseDto(
    @SerialName("asmaul_husna_id")
    val asmaulHusnaId: Int,
    val language: String,
    val description: String,
    val references: List<String> = emptyList(),
)