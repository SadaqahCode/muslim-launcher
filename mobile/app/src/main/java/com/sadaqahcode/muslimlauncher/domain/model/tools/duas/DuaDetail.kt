package com.sadaqahcode.muslimlauncher.domain.model.tools.duas

/**
 * Complete content of a dua group.
 *
 * Combines catalogue metadata with its associated
 * supplications loaded from the detail endpoint.
 */
data class DuaDetail(
    val duaItem: DuaItem,
    val duas: List<Dua>,
) {
    val id: Int
        get() = duaItem.id

    val slug: String
        get() = duaItem.slug

    val count: Int
        get() = duas.size

    val isEmpty: Boolean
        get() = duas.isEmpty()
}