package com.sadaqahcode.muslimlauncher.data.local.fallback

import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItemTranslation

/**
 * Built-in catalogue fallback available immediately before
 * local cache or network data is resolved.
 *
 * Content mirrors dua item ID 1 from the backend catalogue.
 */
object DefaultDuaItems {

    val GOODNESS_WORLD_HEREAFTER = DuaItem(
        id = 1,
        slug = "goodness-world-hereafter",
        image = null,
        position = 0,
        count = 3,
        translations = mapOf(
            "en" to DuaItemTranslation(
                title = "Seeking goodness in this world and the Hereafter",
                description = null,
            ),
            "id" to DuaItemTranslation(
                title = "Memohon kebaikan dunia dan akhirat",
                description = null,
            ),
        ),
    )

    val ALL: List<DuaItem> = listOf(
        GOODNESS_WORLD_HEREAFTER,
    )
}