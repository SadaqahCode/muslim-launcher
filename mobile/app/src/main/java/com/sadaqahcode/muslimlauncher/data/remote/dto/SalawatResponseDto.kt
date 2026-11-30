package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SalawatResponseDto(
    val salawats: List<SalawatDto>,
)

@Serializable
data class SalawatDto(
    val id: Int,
    val arabic: String,
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, SalawatTranslationDto>,
)

@Serializable
data class SalawatTranslationDto(
    val title: String,
    val text: String,
    val transliteration: String? = null,
    val context: String? = null,
)