package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaItemDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaItemTranslationDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaItemsResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaTranslationDto
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.Dua
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItemTranslation
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaTranslation
import javax.inject.Inject

class DuaDtoMapper @Inject constructor() {

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    fun toDomain(
        response: DuaItemsResponseDto,
    ): List<DuaItem> {
        val items = response.duaItems

        require(items.distinctBy { it.id }.size == items.size) {
            "Duplicate dua item IDs"
        }

        require(items.distinctBy { it.slug }.size == items.size) {
            "Duplicate dua item slugs"
        }

        return items
            .map { it.toDomain() }
            .sortedBy { it.position }
    }

    // ──────────────────────────────────────────────
    // Detail
    // ──────────────────────────────────────────────

    fun toDomain(
        response: DuaDetailResponseDto,
    ): DuaDetail {
        val item = response.duaItem.toDomain()
        val duas = response.duas

        require(duas.distinctBy { it.id }.size == duas.size) {
            "Duplicate dua IDs for ${item.slug}"
        }

        require(duas.size == item.count) {
            "Dua count mismatch for ${item.slug}: " +
                    "expected=${item.count}, actual=${duas.size}"
        }

        return DuaDetail(
            duaItem = item,
            duas = duas
                .map { it.toDomain() }
                .sortedBy { it.position },
        )
    }

    // ──────────────────────────────────────────────
    // Dua item
    // ──────────────────────────────────────────────

    private fun DuaItemDto.toDomain(): DuaItem {
        require(id > 0) {
            "Invalid dua item ID: $id"
        }

        require(slug.isNotBlank()) {
            "Missing slug for dua item $id"
        }

        require(position >= 0) {
            "Invalid position for dua item $id"
        }

        require(count >= 0) {
            "Invalid count for dua item $id"
        }

        require(translations.isNotEmpty()) {
            "Missing translations for dua item $id"
        }

        return DuaItem(
            id = id,
            slug = slug,
            image = image,
            position = position,
            count = count,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )
    }

    private fun DuaItemTranslationDto.toDomain():
            DuaItemTranslation =
        DuaItemTranslation(
            title = title,
            description = description,
        )

    // ──────────────────────────────────────────────
    // Individual dua
    // ──────────────────────────────────────────────

    private fun DuaDto.toDomain(): Dua {
        require(id > 0) {
            "Invalid dua ID: $id"
        }

        require(position >= 0) {
            "Invalid position for dua $id"
        }

        require(arabic.isNotBlank()) {
            "Empty Arabic content for dua $id"
        }

        require(translations.isNotEmpty()) {
            "Missing translations for dua $id"
        }

        return Dua(
            id = id,
            position = position,
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )
    }

    private fun DuaTranslationDto.toDomain():
            DuaTranslation =
        DuaTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
            hadith = hadith,
        )
}