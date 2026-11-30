package com.sadaqahcode.muslimlauncher.domain.model.tools.salawat

import com.sadaqahcode.muslimlauncher.util.localized

/**
 * A single salawat with multilingual translations.
 */
data class Salawat(
    val id: Int,
    val arabic: String,
    val transliteration: String?,
    val reference: String?,
    val translations: Map<String, SalawatTranslation>,
)

fun Salawat.translation(language: String): SalawatTranslation? =
    translations.localized(language)

fun Salawat.title(language: String): String =
    translation(language)?.title.orEmpty()

fun Salawat.text(language: String): String? =
    translation(language)?.text

fun Salawat.context(language: String): String? =
    translation(language)?.context

fun Salawat.transliteration(language: String): String? =
    translation(language)?.transliteration
        ?.takeIf { it.isNotBlank() }
        ?: transliteration

fun Salawat.displayTitle(language: String): String =
    title(language).ifBlank { arabic }

fun Salawat.latinText(language: String): String =
    transliteration(language).orEmpty()

fun Salawat.referenceText(): String =
    reference.orEmpty()