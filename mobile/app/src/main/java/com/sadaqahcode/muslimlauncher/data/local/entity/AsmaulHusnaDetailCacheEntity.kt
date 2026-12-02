package com.sadaqahcode.muslimlauncher.data.local.entity

import kotlinx.serialization.Serializable

/**
 * Persistent cache for a single localized Asmaul Husna detail.
 *
 * Each ID and language combination has an independent cache lifecycle.
 */
@Serializable
data class AsmaulHusnaDetailCacheEntity(
    val asmaulHusnaId: Int,
    val language: String,
    val description: String,
    val references: List<String> = emptyList(),
    val lastUpdated: Long = 0L,
    val schemaVersion: Int = 1,
) {

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}