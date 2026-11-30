package com.sadaqahcode.muslimlauncher.domain.model.tools.duas

import com.sadaqahcode.muslimlauncher.util.localized

/**
 * A single supplication within a dua group.
 *
 * Position represents its reading order within
 * the associated group.
 */
data class Dua(
    val id: Int,
    val position: Int,
    val arabic: String,
    val transliteration: String?,
    val reference: String?,
    val translations: Map<String, DuaTranslation>,
)

fun Dua.translation(language: String): DuaTranslation? =
    translations.localized(language)

fun Dua.title(language: String): String =
    translation(language)?.title.orEmpty()

fun Dua.text(language: String): String? =
    translation(language)?.text

fun Dua.hadith(language: String): String? =
    translation(language)?.hadith

fun Dua.transliteration(language: String): String? =
    translation(language)?.transliteration
        ?.takeIf { it.isNotBlank() }
        ?: transliteration

fun Dua.displayTitle(language: String): String =
    title(language).ifBlank { arabic }

fun Dua.latinText(language: String): String =
    transliteration(language).orEmpty()

fun Dua.referenceText(): String =
    reference.orEmpty()