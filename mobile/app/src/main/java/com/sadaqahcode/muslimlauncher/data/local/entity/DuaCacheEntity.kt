package com.sadaqahcode.muslimlauncher.data.local.entity

import kotlinx.serialization.Serializable

object DuaCacheSchema {
    const val CURRENT_VERSION = 1
}

// ──────────────────────────────────────────────
// Catalogue cache
// ──────────────────────────────────────────────

@Serializable
data class DuaItemsCacheEntity(
    val items: List<DuaItemCache>,
    val lastUpdated: Long,
    val schemaVersion: Int = 1,
)

// ──────────────────────────────────────────────
// Detail cache
// ──────────────────────────────────────────────

@Serializable
data class DuaDetailCacheEntity(
    val duaItem: DuaItemCache,
    val duas: List<DuaCache>,
    val lastUpdated: Long,
    val schemaVersion: Int = 1,
)

// ──────────────────────────────────────────────
// Dua item
// ──────────────────────────────────────────────

@Serializable
data class DuaItemCache(
    val id: Int,
    val slug: String,
    val image: String? = null,
    val position: Int,
    val count: Int,
    val translations: Map<String, DuaItemTranslationCache>,
)

@Serializable
data class DuaItemTranslationCache(
    val title: String,
    val description: String? = null,
)

// ──────────────────────────────────────────────
// Individual dua
// ──────────────────────────────────────────────

@Serializable
data class DuaCache(
    val id: Int,
    val position: Int,
    val arabic: String,
    val transliteration: String? = null,
    val reference: String? = null,
    val translations: Map<String, DuaTranslationCache>,
)

@Serializable
data class DuaTranslationCache(
    val title: String,
    val text: String,
    val transliteration: String? = null,
    val hadith: String? = null,
)