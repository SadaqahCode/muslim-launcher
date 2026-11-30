package com.sadaqahcode.muslimlauncher.data.local.entity

import kotlinx.serialization.Serializable

/**
 * Denormalized persistent dhikr cache.
 *
 * Version 1: flat localized maps.
 * Version 2: nested translations.
 */
@Serializable
data class DhikrCacheEntity(
    val items: List<DhikrItemCache> = emptyList(),
    val lastUpdated: Long = 0L,
    val schemaVersion: Int = 1,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Serializable
data class DhikrItemCache(
    val id: Long,
    val translations: Map<String, DhikrItemTranslationCache> = emptyMap(),
    val position: Int = 0,
    val entries: List<DhikrEntryCache> = emptyList(),

    // Legacy cache compatibility
    val names: Map<String, String> = emptyMap(),
    val texts: Map<String, String> = emptyMap(),
)

@Serializable
data class DhikrEntryCache(
    val dhikr: DhikrPhraseCache,
    val repetitions: Int = 1,
)

@Serializable
data class DhikrPhraseCache(
    val id: Int,
    val arabic: String = "",
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, DhikrTranslationCache> = emptyMap(),

    // Legacy cache compatibility
    val titles: Map<String, String> = emptyMap(),
    val texts: Map<String, String> = emptyMap(),
    val latin: String? = null,
)

@Serializable
data class DhikrTranslationCache(
    val title: String,
    val text: String,
    val transliteration: String? = null,
)

@Serializable
data class DhikrItemTranslationCache(
    val name: String,
    val text: String,
)