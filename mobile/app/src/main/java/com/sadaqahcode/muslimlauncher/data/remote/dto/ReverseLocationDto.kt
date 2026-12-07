package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ReverseLocationResponseDto(
    val data: ReverseLocationDto,
)

@Serializable
data class ReverseLocationDto(
    val name: String? = null,
    val city: String? = null,
    val locality: String? = null,
    val district: String? = null,
    val county: String? = null,
    val state: String? = null,
    val country: String? = null,
    val countryCode: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    val administrativeAreas: List<ReverseAdministrativeAreaDto>? = null,
    val resolution: String? = null,
    val source: ReverseLocationSourceDto? = null,
)

@Serializable
data class ReverseAdministrativeAreaDto(
    val name: String? = null,
    val level: Int? = null,
    val code: String? = null,
    val id: String? = null,
    val geonameId: Long? = null,
    val wikidataId: String? = null,
)

@Serializable
data class ReverseLocationSourceDto(
    val provider: String? = null,
    val method: String? = null,
    val id: String? = null,
    // Providers can return a string, an object, or null.
    val attribution: JsonElement? = null,
)
