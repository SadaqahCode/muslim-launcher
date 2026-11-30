package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.SalawatDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalawatResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalawatTranslationDto
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.Salawat
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.SalawatTranslation
import javax.inject.Inject

class SalawatDtoMapper @Inject constructor() {

    fun toDomain(response: SalawatResponseDto): List<Salawat> {
        val items = response.salawats

        require(items.distinctBy { it.id }.size == items.size) {
            "Duplicate salawat IDs"
        }

        return items.map { it.toDomain() }
    }

    private fun SalawatDto.toDomain(): Salawat {
        require(arabic.isNotBlank()) {
            "Empty Arabic content for salawat $id"
        }

        require(translations.isNotEmpty()) {
            "Missing translations for salawat $id"
        }

        return Salawat(
            id = id,
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )
    }

    private fun SalawatTranslationDto.toDomain(): SalawatTranslation =
        SalawatTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
            context = context,
        )
}