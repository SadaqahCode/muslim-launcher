package com.sadaqahcode.muslimlauncher.util

import java.util.Locale

fun String.normalizeLanguage(): String =
    when (
        val code = trim()
            .substringBefore('-')
            .substringBefore('_')
            .lowercase(Locale.ROOT)
    ) {
        "in" -> "id"
        else -> code
    }

fun <T> Map<String, T>.localized(
    language: String,
    fallback: String = "en",
): T? =
    this[language.normalizeLanguage()]
        ?: this[fallback.normalizeLanguage()]
        ?: values.firstOrNull()