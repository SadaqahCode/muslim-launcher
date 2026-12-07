package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray

@Serializable
data class LocationDirectoryResponseDto(
    val data: LocationDirectoryDto,
)

@Serializable
data class LocationDirectoryDto(
    val country: String,
    val regions: List<String>,
    val timezones: List<String>,
    // Each row contains a name, region index, latitude, longitude, and timezone index.
    val locations: List<JsonArray>,
)
