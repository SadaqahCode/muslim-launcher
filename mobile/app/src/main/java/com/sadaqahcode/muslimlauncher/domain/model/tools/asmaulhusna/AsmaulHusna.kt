package com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna

import java.util.Locale

data class AsmaulHusnaTranslation(
    val meaning: String,
    val description: String? = null,
)

data class AsmaulHusna(
    val id: Int,
    val position: Int,
    val arabic: String,

    // Canonical transliteration from Arabic.
    val transliteration: String,

    // Locale-specific reading forms.
    val localizedTransliterations: Map<String, String> =
        emptyMap(),

    // Localized meanings and optional explanations.
    val translations: Map<String, AsmaulHusnaTranslation>,

    // Quran or Hadith references.
    val references: List<String> = emptyList(),
)

private fun normalizeLanguage(language: String): String =
    language
        .trim()
        .replace('_', '-')
        .substringBefore('-')
        .lowercase(Locale.ROOT)
        .let {
            if (it == "in") "id" else it
        }

fun AsmaulHusna.translation(
    language: String,
): AsmaulHusnaTranslation? {
    val locale = normalizeLanguage(language)

    return translations[locale]
        ?.takeIf { it.meaning.isNotBlank() }
        ?: translations["en"]
            ?.takeIf { it.meaning.isNotBlank() }
}

fun AsmaulHusna.meaning(
    language: String,
): String =
    translation(language)?.meaning.orEmpty()

fun AsmaulHusna.description(
    language: String,
): String? {
    val locale = normalizeLanguage(language)

    return translations[locale]
        ?.description
        ?.takeIf { it.isNotBlank() }
        ?: translations["en"]
            ?.description
            ?.takeIf { it.isNotBlank() }
}

fun AsmaulHusna.transliteration(
    language: String,
): String {
    val locale = normalizeLanguage(language)

    return localizedTransliterations[locale]
        ?.takeIf { it.isNotBlank() }
        ?: transliteration
}

fun AsmaulHusna.hasLocalizedTransliteration(
    language: String,
): Boolean {
    val locale = normalizeLanguage(language)

    return !localizedTransliterations[locale]
        .isNullOrBlank()
}

fun AsmaulHusna.displayTitle(
    language: String,
): String =
    if (normalizeLanguage(language) == "ar") {
        arabic
    } else {
        transliteration(language)
    }