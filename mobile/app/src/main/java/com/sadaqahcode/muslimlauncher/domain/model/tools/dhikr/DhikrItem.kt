package com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr

import com.sadaqahcode.muslimlauncher.util.localized


data class DhikrItem(
    val id: Long,
    val translations: Map<String, DhikrItemTranslation>,
    val position: Int,
    val entries: List<DhikrEntry>,
)

fun DhikrItem.translation(language: String): DhikrItemTranslation? =
    translations.localized(language)

fun DhikrItem.name(language: String): String =
    translation(language)?.name.orEmpty()

fun DhikrItem.text(language: String): String? =
    translation(language)?.text