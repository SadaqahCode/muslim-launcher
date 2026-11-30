package com.sadaqahcode.muslimlauncher.data.local.entity

import kotlinx.serialization.Serializable

/**
 * Persistent multilingual salawat cache.
 *
 * Version 1: flat localized maps.
 * Version 2: nested translations.
 */
@Serializable
data class SalawatCacheEntity(
    val items: List<SalawatCacheItem> = emptyList(),
    val lastUpdated: Long = 0L,
    val schemaVersion: Int = 1,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Serializable
data class SalawatCacheItem(
    val id: Int,
    val arabic: String = "",
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, SalawatTranslationCache> = emptyMap(),

    // Legacy cache compatibility
    val titles: Map<String, String> = emptyMap(),
    val texts: Map<String, String> = emptyMap(),
    val contexts: Map<String, String> = emptyMap(),
    val latin: String? = null,
)

@Serializable
data class SalawatTranslationCache(
    val title: String,
    val text: String,
    val transliteration: String? = null,
    val context: String? = null,
)