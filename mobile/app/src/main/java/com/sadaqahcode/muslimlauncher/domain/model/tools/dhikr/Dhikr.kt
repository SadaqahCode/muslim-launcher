package com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr

import com.sadaqahcode.muslimlauncher.util.localized


data class Dhikr(
    val id: Int,
    val arabic: String,
    val transliteration: String?,
    val reference: String?,
    val translations: Map<String, DhikrTranslation>,
)

fun Dhikr.translation(language: String): DhikrTranslation? =
    translations.localized(language)

fun Dhikr.title(language: String): String =
    translation(language)?.title.orEmpty()

fun Dhikr.text(language: String): String? =
    translation(language)?.text

fun Dhikr.transliteration(language: String): String? =
    translation(language)?.transliteration
        ?: transliteration

fun Dhikr.displayTitle(language: String): String =
    title(language).ifBlank { arabic }

fun Dhikr.latinText(language: String): String =
    transliteration(language).orEmpty()

fun Dhikr.referenceText(): String =
    reference.orEmpty()