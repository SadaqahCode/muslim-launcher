package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.DhikrDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DhikrItemTranslationDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DhikrResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DhikrTranslationDto
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.Dhikr
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrEntry
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItemTranslation
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrTranslation
import javax.inject.Inject

/**
 * Resolves normalized API data into denormalized domain models.
 */
class DhikrDtoMapper @Inject constructor() {

    fun toDomain(dto: DhikrResponseDto): List<DhikrItem> {
        val byId: Map<Int, Dhikr> =
            dto.dhikrs.associate { it.id to it.toDomain() }

        require(byId.size == dto.dhikrs.size) {
            "Duplicate dhikr IDs"
        }

        require(dto.dhikrItems.distinctBy { it.id }.size == dto.dhikrItems.size) {
            "Duplicate dhikr item IDs"
        }

        return dto.dhikrItems
            .map { item ->

                require(item.dhikrIds.isNotEmpty()) {
                    "Dhikr item ${item.id} has no entries"
                }

                require(item.dhikrIds.size == item.repetitions.size) {
                    "Invalid repetitions count for dhikr item ${item.id}"
                }

                val entries = item.dhikrIds.mapIndexed { index, dhikrId ->
                    val dhikr = requireNotNull(byId[dhikrId]) {
                        "Dhikr $dhikrId not found for item ${item.id}"
                    }

                    val repetitions = item.repetitions[index]

                    require(repetitions > 0) {
                        "Invalid repetitions for dhikr $dhikrId"
                    }

                    DhikrEntry(
                        dhikr = dhikr,
                        repetitions = repetitions,
                    )
                }

                DhikrItem(
                    id = item.id,
                    translations = item.translations.mapValues {
                        it.value.toDomain()
                    },
                    position = item.position,
                    entries = entries,
                )
            }
            .sortedBy { it.position }
    }

    private fun DhikrDto.toDomain(): Dhikr = Dhikr(
        id = id,
        arabic = arabic,
        transliteration = transliteration,
        reference = reference,
        translations = translations.mapValues {
            it.value.toDomain()
        },
    )

    private fun DhikrTranslationDto.toDomain(): DhikrTranslation =
        DhikrTranslation(
            title = title,
            text = text,
            transliteration = transliteration,
        )

    private fun DhikrItemTranslationDto.toDomain(): DhikrItemTranslation =
        DhikrItemTranslation(
            name = name,
            text = text,
        )
}