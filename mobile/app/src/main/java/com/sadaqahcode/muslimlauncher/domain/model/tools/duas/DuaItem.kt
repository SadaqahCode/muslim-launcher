package com.sadaqahcode.muslimlauncher.domain.model.tools.duas

import com.sadaqahcode.muslimlauncher.util.localized


/**
 * A group of supplications in the dua catalogue.
 *
 * Contains metadata only. Individual supplications
 * are loaded separately through the detail endpoint.
 */
data class DuaItem(
    val id: Int,
    val slug: String,
    val image: String?,
    val position: Int,
    val count: Int,
    val translations: Map<String, DuaItemTranslation>,
)

fun DuaItem.translation(language: String): DuaItemTranslation? =
    translations.localized(language)

fun DuaItem.title(language: String): String =
    translation(language)?.title.orEmpty()

fun DuaItem.description(language: String): String? =
    translation(language)?.description

fun DuaItem.displayTitle(language: String): String =
    title(language).ifBlank { slug }