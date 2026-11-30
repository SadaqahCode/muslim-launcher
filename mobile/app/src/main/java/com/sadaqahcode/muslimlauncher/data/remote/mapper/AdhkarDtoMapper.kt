package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.AdhkarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AdhkarResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AdhkarTranslationDto
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTranslation
import javax.inject.Inject

class AdhkarDtoMapper @Inject constructor() {

    fun toDomain(response: AdhkarResponseDto): List<Adhkar> {
        val items = response.adhkar

        require(items.distinctBy { it.id }.size == items.size) {
            "Duplicate adhkar IDs"
        }

        return items.map { it.toDomain() }
    }

    private fun AdhkarDto.toDomain(): Adhkar {
        require(arabic.isNotBlank()) {
            "Empty Arabic content for adhkar $id"
        }

        require(translations.isNotEmpty()) {
            "Missing translations for adhkar $id"
        }

        return Adhkar(
            id = id,
            timeSlot = AdhkarTimeSlot.fromCode(timeSlot),
            arabic = arabic,
            transliteration = transliteration,
            reference = reference,
            translations = translations.mapValues {
                it.value.toDomain()
            },
        )
    }

    private fun AdhkarTranslationDto.toDomain(): AdhkarTranslation =
        AdhkarTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
            hadith = hadith,
        )
}