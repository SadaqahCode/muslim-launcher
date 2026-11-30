package com.sadaqahcode.muslimlauncher.data.local.entity

import kotlinx.serialization.Serializable

@Serializable
data class AdhkarCacheEntity(
    val items: List<AdhkarCacheItem> = emptyList(),
    val lastUpdated: Long = 0L,
    val schemaVersion: Int = 1,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class AdhkarCacheItem(
    val id: Int,
    val timeSlot: String,
    val arabic: String,
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, AdhkarTranslationCache>,
)

@Serializable
data class AdhkarTranslationCache(
    val title: String,
    val text: String,
    val transliteration: String? = null,
    val hadith: String? = null,
)