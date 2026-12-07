package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

@Serializable
data class HijriProvidersResponseDto(
    val data: List<HijriProviderDto>,
)

@Serializable
data class HijriProviderDto(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerialName("calendar_method") val calendarMethod: String,
    val scope: String,
    @SerialName("recommended_configuration") val recommendedConfiguration: JsonObject = JsonObject(emptyMap()),
    @SerialName("configuration_options") val configurationOptions: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class HijriCalendarRequestDto(
    val provider: String,
    val year: Int,
    val configuration: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class HijriCalendarDto(
    @SerialName("schema_version") val schemaVersion: Int,
    val provider: String,
    val year: Int,
    val configuration: JsonObject = JsonObject(emptyMap()),
    @SerialName("calendar_method") val calendarMethod: String,
    @SerialName("reference_key") val referenceKey: String,
    @SerialName("data_encoding") val dataEncoding: String,
    @SerialName("coverage_start") val coverageStart: String,
    @SerialName("coverage_end") val coverageEnd: String,
    val complete: Boolean,
    @SerialName("day_count") val dayCount: Int,
    // Rows contain the Hijri year, Hijri month, Gregorian start, and the length in days.
    val data: List<JsonArray>,
    val checksum: String,
    val revision: Int,
)

@Serializable
data class HijriPatchResponseDto(
    val data: HijriPatchSetDto,
)

@Serializable
data class HijriPatchSetDto(
    val country: String,
    val provider: String,
    @SerialName("calendar_method") val calendarMethod: String,
    val year: Int,
    val patches: List<HijriPatchDto>,
    val checksum: String,
)

@Serializable
data class HijriPatchDto(
    @SerialName("calendar_id") val calendarId: String,
    @SerialName("event_id") val eventId: String,
    @SerialName("hijri_year") val hijriYear: Int,
    @SerialName("hijri_month") val hijriMonth: Int,
    @SerialName("gregorian_start") val gregorianStart: String,
    val status: String,
    @SerialName("source_url") val sourceUrl: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)
