package com.sadaqahcode.muslimlauncher.util


/**
 * Resolves localized text using English as the default fallback.
 * Supports both language codes and regional locale tags.
 */

fun tr(
    language: String,
    en: String,
    id: String? = null,
    ar: String? = null,
    ms: String? = null,
    ur: String? = null,
    hi: String? = null,
): String {
    val text = when (language.normalizeLanguage()) {
        "id" -> id
        "ar" -> ar
        "ms" -> ms
        "ur" -> ur
        "hi" -> hi
        else -> en
    }

    return text?.takeIf { it.isNotBlank() } ?: en
}