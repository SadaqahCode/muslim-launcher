package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdhkarResponseDto(
    val adhkar: List<AdhkarDto>,
)

@Serializable
data class AdhkarDto(
    val id: Int,

    @SerialName("time_slot")
    val timeSlot: String,

    val arabic: String,
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, AdhkarTranslationDto>,
)

@Serializable
data class AdhkarTranslationDto(
    val title: String,
    val text: String,
    val transliteration: String? = null,
    val hadith: String? = null,
)