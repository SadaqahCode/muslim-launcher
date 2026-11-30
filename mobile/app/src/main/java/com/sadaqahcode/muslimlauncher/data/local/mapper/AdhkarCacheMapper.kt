package com.sadaqahcode.muslimlauncher.data.local.mapper

import com.sadaqahcode.muslimlauncher.data.local.entity.AdhkarCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.AdhkarCacheItem
import com.sadaqahcode.muslimlauncher.data.local.entity.AdhkarTranslationCache
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTranslation
import javax.inject.Inject

class AdhkarCacheMapper @Inject constructor() {

    fun toEntity(
        items: List<Adhkar>,
        lastUpdated: Long = System.currentTimeMillis(),
    ): AdhkarCacheEntity = AdhkarCacheEntity(
        items = items.map { it.toCache() },
        lastUpdated = lastUpdated,
        schemaVersion = AdhkarCacheEntity.CURRENT_SCHEMA_VERSION,
    )

    fun toDomain(entity: AdhkarCacheEntity): List<Adhkar> =
        entity.items.map { it.toDomain() }

    // Domain -> Cache

    private fun Adhkar.toCache(): AdhkarCacheItem =
        AdhkarCacheItem(
            id = id,
            timeSlot = timeSlot.code,
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toCache()
            },
        )

    private fun AdhkarTranslation.toCache(): AdhkarTranslationCache =
        AdhkarTranslationCache(
            title = title,
            text = text,
            transliteration = transliteration,
            hadith = hadith,
        )

    // Cache -> Domain

    private fun AdhkarCacheItem.toDomain(): Adhkar =
        Adhkar(
            id = id,
            timeSlot = AdhkarTimeSlot.fromCode(timeSlot),
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )

    private fun AdhkarTranslationCache.toDomain(): AdhkarTranslation =
        AdhkarTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
            hadith = hadith,
        )
}