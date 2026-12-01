package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DuaItemsResponseDto(
    @SerialName("dua_items")
    val duaItems: List<DuaItemDto>,
)

@Serializable
data class DuaItemDto(
    val id: Int,
    val slug: String,
    val image: String? = null,
    val position: Int,
    val count: Int,
    val translations: Map<String, DuaItemTranslationDto>,
)

@Serializable
data class DuaItemTranslationDto(
    val title: String,
    val description: String? = null,
)