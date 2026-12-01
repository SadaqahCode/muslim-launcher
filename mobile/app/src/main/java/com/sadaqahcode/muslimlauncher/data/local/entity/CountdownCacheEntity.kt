package com.sadaqahcode.muslimlauncher.data.local.entity

import kotlinx.serialization.Serializable

@Serializable
data class CountdownCalendarsCacheEntity(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val lastUpdated: Long,
    val items: List<CountdownCalendarCacheItem>,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class CountdownDetailCacheEntity(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val lastUpdated: Long,
    val calendar: CountdownCalendarCacheItem,
    val startDate: String,
    val endDate: String,
    val events: List<CountdownEventCacheItem>,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class CountdownCalendarCacheItem(
    val id: String,
    val name: String,
    val authority: String?,
    val countryCode: String?,
    val method: String,
    val website: String?,
    val defaultTimezone: String,
    val position: Int,
)

@Serializable
data class CountdownEventCacheItem(
    val event: String,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val date: String,
    val status: String,
    val sourceUrl: String?,
    val notes: String?,
    val updatedAt: String?,
)