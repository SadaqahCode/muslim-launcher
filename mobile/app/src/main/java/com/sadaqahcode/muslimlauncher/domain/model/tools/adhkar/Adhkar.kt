package com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar

import com.sadaqahcode.muslimlauncher.util.localized

/**
 * A single remembrance for morning, evening, or both.
 */
data class Adhkar(
    val id: Int,
    val timeSlot: AdhkarTimeSlot,
    val arabic: String,
    val transliteration: String?,
    val reference: String?,
    val translations: Map<String, AdhkarTranslation>,
)

fun Adhkar.translation(language: String): AdhkarTranslation? =
    translations.localized(language)

fun Adhkar.title(language: String): String =
    translation(language)?.title.orEmpty()

fun Adhkar.text(language: String): String? =
    translation(language)?.text

fun Adhkar.hadith(language: String): String? =
    translation(language)?.hadith

fun Adhkar.transliteration(language: String): String? =
    translation(language)?.transliteration
        ?.takeIf { it.isNotBlank() }
        ?: transliteration

fun Adhkar.displayTitle(language: String): String =
    title(language).ifBlank { arabic }

fun Adhkar.latinText(language: String): String =
    transliteration(language).orEmpty()

fun Adhkar.referenceText(): String =
    reference.orEmpty()

fun List<Adhkar>.forTimeSlot(
    slot: AdhkarTimeSlot,
): List<Adhkar> =
    filter { it.timeSlot.matches(slot) }