package com.sadaqahcode.muslimlauncher.data.local.mapper

import com.sadaqahcode.muslimlauncher.data.local.entity.SalawatCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.SalawatCacheItem
import com.sadaqahcode.muslimlauncher.data.local.entity.SalawatTranslationCache
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.Salawat
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.SalawatTranslation
import javax.inject.Inject

class SalawatCacheMapper @Inject constructor() {

    fun toEntity(
        items: List<Salawat>,
        lastUpdated: Long = System.currentTimeMillis(),
    ): SalawatCacheEntity = SalawatCacheEntity(
        items = items.map { it.toCache() },
        lastUpdated = lastUpdated,
        schemaVersion = SalawatCacheEntity.CURRENT_SCHEMA_VERSION,
    )

    fun toDomain(entity: SalawatCacheEntity): List<Salawat> =
        entity.items.map { it.toDomain() }

    // ──────────────────────────────────────────────
    // Domain -> Cache
    // ──────────────────────────────────────────────

    private fun Salawat.toCache(): SalawatCacheItem =
        SalawatCacheItem(
            id = id,
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toCache()
            },
        )

    private fun SalawatTranslation.toCache(): SalawatTranslationCache =
        SalawatTranslationCache(
            title = title,
            text = text,
            transliteration = transliteration,
            context = context,
        )

    // ──────────────────────────────────────────────
    // Cache -> Domain
    // ──────────────────────────────────────────────

    private fun SalawatCacheItem.toDomain(): Salawat =
        Salawat(
            id = id,
            arabic = arabic,
            transliteration = transliteration ?: latin,
            reference = reference,
            translations = resolveTranslations(),
        )

    private fun SalawatTranslationCache.toDomain(): SalawatTranslation =
        SalawatTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
            context = context,
        )

    // ──────────────────────────────────────────────
    // Legacy cache compatibility
    // ──────────────────────────────────────────────

    private fun SalawatCacheItem.resolveTranslations():
            Map<String, SalawatTranslation> {

        if (translations.isNotEmpty()) {
            return translations.mapValues {
                it.value.toDomain()
            }
        }

        val languages =
            titles.keys + texts.keys + contexts.keys

        return languages.associateWith { language ->
            SalawatTranslation(
                title = titles[language]
                    ?: titles["en"]
                    ?: titles.values.firstOrNull()
                        .orEmpty(),

                text = texts[language]
                    ?: texts["en"]
                    ?: texts.values.firstOrNull()
                        .orEmpty(),

                transliteration = null,

                context = contexts[language]
                    ?: contexts["en"]
                    ?: contexts.values.firstOrNull(),
            )
        }
    }
}