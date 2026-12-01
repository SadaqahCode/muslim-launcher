package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DuaDetailResponseDto(
    @SerialName("dua_item")
    val duaItem: DuaItemDto,

    val duas: List<DuaDto>,
)

@Serializable
data class DuaDto(
    val id: Int,
    val position: Int,
    val arabic: String,
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, DuaTranslationDto>,
)

@Serializable
data class DuaTranslationDto(
    val title: String,
    val text: String,
    val transliteration: String? = null,
    val hadith: String? = null,
)