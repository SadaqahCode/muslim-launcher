package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Normalized dhikr API response.
 *
 * Dhikr items reference phrases by their IDs.
 * Localized content is keyed by language code.
 */
@Serializable
data class DhikrResponseDto(
    val dhikrs: List<DhikrDto>,

    @SerialName("dhikr_items")
    val dhikrItems: List<DhikrItemDto>,
)

@Serializable
data class DhikrDto(
    val id: Int,
    val arabic: String,
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, DhikrTranslationDto>,
)

@Serializable
data class DhikrTranslationDto(
    val title: String,
    val text: String,
    val transliteration: String? = null,
)

@Serializable
data class DhikrItemDto(
    val id: Long,
    val position: Int,
    val translations: Map<String, DhikrItemTranslationDto>,

    @SerialName("dhikr_ids")
    val dhikrIds: List<Int>,

    val repetitions: List<Int>,
)

@Serializable
data class DhikrItemTranslationDto(
    val name: String,
    val text: String,
)