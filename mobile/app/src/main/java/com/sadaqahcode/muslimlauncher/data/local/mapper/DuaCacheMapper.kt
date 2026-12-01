package com.sadaqahcode.muslimlauncher.data.local.mapper

import com.sadaqahcode.muslimlauncher.data.local.entity.DuaCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaCacheSchema
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaDetailCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaItemCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaItemTranslationCache
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaItemsCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.DuaTranslationCache
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.Dua
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItemTranslation
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaTranslation
import javax.inject.Inject

class DuaCacheMapper @Inject constructor() {

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    fun toEntity(
        items: List<DuaItem>,
        lastUpdated: Long = System.currentTimeMillis(),
    ): DuaItemsCacheEntity =
        DuaItemsCacheEntity(
            items = items.map { it.toCache() },
            lastUpdated = lastUpdated,
            schemaVersion = DuaCacheSchema.CURRENT_VERSION,
        )

    fun toDomain(
        entity: DuaItemsCacheEntity,
    ): List<DuaItem> =
        entity.items
            .map { it.toDomain() }
            .sortedBy { it.position }

    // ──────────────────────────────────────────────
    // Detail
    // ──────────────────────────────────────────────

    fun toEntity(
        detail: DuaDetail,
        lastUpdated: Long = System.currentTimeMillis(),
    ): DuaDetailCacheEntity =
        DuaDetailCacheEntity(
            duaItem = detail.duaItem.toCache(),
            duas = detail.duas.map { it.toCache() },
            lastUpdated = lastUpdated,
            schemaVersion = DuaCacheSchema.CURRENT_VERSION,
        )

    fun toDomain(
        entity: DuaDetailCacheEntity,
    ): DuaDetail =
        DuaDetail(
            duaItem = entity.duaItem.toDomain(),
            duas = entity.duas
                .map { it.toDomain() }
                .sortedBy { it.position },
        )

    // ──────────────────────────────────────────────
    // Domain -> Cache
    // ──────────────────────────────────────────────

    private fun DuaItem.toCache(): DuaItemCache =
        DuaItemCache(
            id = id,
            slug = slug,
            image = image,
            position = position,
            count = count,
            translations = translations.mapValues {
                it.value.toCache()
            },
        )

    private fun DuaItemTranslation.toCache():
            DuaItemTranslationCache =
        DuaItemTranslationCache(
            title = title,
            description = description,
        )

    private fun Dua.toCache(): DuaCache =
        DuaCache(
            id = id,
            position = position,
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toCache()
            },
        )

    private fun DuaTranslation.toCache():
            DuaTranslationCache =
        DuaTranslationCache(
            title = title,
            text = text,
            transliteration = transliteration,
            hadith = hadith,
        )

    // ──────────────────────────────────────────────
    // Cache -> Domain
    // ──────────────────────────────────────────────

    private fun DuaItemCache.toDomain(): DuaItem =
        DuaItem(
            id = id,
            slug = slug,
            image = image,
            position = position,
            count = count,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )

    private fun DuaItemTranslationCache.toDomain():
            DuaItemTranslation =
        DuaItemTranslation(
            title = title,
            description = description,
        )

    private fun DuaCache.toDomain(): Dua =
        Dua(
            id = id,
            position = position,
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )

    private fun DuaTranslationCache.toDomain():
            DuaTranslation =
        DuaTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
            hadith = hadith,
        )
}