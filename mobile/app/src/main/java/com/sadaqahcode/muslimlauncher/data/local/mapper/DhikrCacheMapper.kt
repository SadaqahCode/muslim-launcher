package com.sadaqahcode.muslimlauncher.data.local.mapper

import com.sadaqahcode.muslimlauncher.data.local.entity.DhikrCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.DhikrEntryCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DhikrItemCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DhikrItemTranslationCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DhikrPhraseCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DhikrTranslationCache
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.Dhikr
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrEntry
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItemTranslation
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrTranslation
import javax.inject.Inject

class DhikrCacheMapper @Inject constructor() {

    fun toEntity(
        items: List<DhikrItem>,
        lastUpdated: Long = System.currentTimeMillis(),
    ): DhikrCacheEntity = DhikrCacheEntity(
        items = items.map { it.toCache() },
        lastUpdated = lastUpdated,
        schemaVersion = DhikrCacheEntity.CURRENT_SCHEMA_VERSION,
    )

    fun toDomain(entity: DhikrCacheEntity): List<DhikrItem> =
        entity.items.map { it.toDomain() }

    // ──────────────────────────────────────────────
    // Domain -> Cache
    // ──────────────────────────────────────────────

    private fun DhikrItem.toCache(): DhikrItemCache = DhikrItemCache(
        id = id,
        translations = translations.mapValues {
            it.value.toCache()
        },
        position = position,
        entries = entries.map { it.toCache() },
    )

    private fun DhikrEntry.toCache(): DhikrEntryCache = DhikrEntryCache(
        dhikr = dhikr.toCache(),
        repetitions = repetitions,
    )

    private fun Dhikr.toCache(): DhikrPhraseCache = DhikrPhraseCache(
        id = id,
        arabic = arabic,
        transliteration = transliteration,
        reference = reference,
        translations = translations.mapValues {
            it.value.toCache()
        },
    )

    private fun DhikrTranslation.toCache(): DhikrTranslationCache =
        DhikrTranslationCache(
            title = title,
            text = text,
            transliteration = transliteration,
        )

    private fun DhikrItemTranslation.toCache(): DhikrItemTranslationCache =
        DhikrItemTranslationCache(
            name = name,
            text = text,
        )

    // ──────────────────────────────────────────────
    // Cache -> Domain
    // ──────────────────────────────────────────────

    private fun DhikrItemCache.toDomain(): DhikrItem = DhikrItem(
        id = id,
        translations = resolveTranslations(),
        position = position,
        entries = entries.map { it.toDomain() },
    )

    private fun DhikrEntryCache.toDomain(): DhikrEntry = DhikrEntry(
        dhikr = dhikr.toDomain(),
        repetitions = repetitions,
    )

    private fun DhikrPhraseCache.toDomain(): Dhikr = Dhikr(
        id = id,
        arabic = arabic,
        transliteration = transliteration ?: latin,
        reference = reference,
        translations = resolveTranslations(),
    )

    private fun DhikrTranslationCache.toDomain(): DhikrTranslation =
        DhikrTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
        )

    private fun DhikrItemTranslationCache.toDomain(): DhikrItemTranslation =
        DhikrItemTranslation(
            name = name,
            text = text,
        )

    // ──────────────────────────────────────────────
    // Legacy cache compatibility
    // ──────────────────────────────────────────────

    private fun DhikrItemCache.resolveTranslations():
            Map<String, DhikrItemTranslation> {

        if (translations.isNotEmpty()) {
            return translations.mapValues {
                it.value.toDomain()
            }
        }

        return (names.keys + texts.keys).associateWith { language ->
            DhikrItemTranslation(
                name = names[language].orEmpty(),
                text = texts[language].orEmpty(),
            )
        }
    }

    private fun DhikrPhraseCache.resolveTranslations():
            Map<String, DhikrTranslation> {

        if (translations.isNotEmpty()) {
            return translations.mapValues {
                it.value.toDomain()
            }
        }

        return (titles.keys + texts.keys).associateWith { language ->
            DhikrTranslation(
                title = titles[language].orEmpty(),
                text = texts[language].orEmpty(),
                transliteration = null,
            )
        }
    }
}