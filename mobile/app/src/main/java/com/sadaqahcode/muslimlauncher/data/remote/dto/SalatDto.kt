package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class SalatProvidersResponseDto(
    val data: List<SalatProviderDto>,
)

@Serializable
data class SalatProviderDto(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerialName("source_type") val sourceType: String,
    @SerialName("location_type") val locationType: String,
    val capabilities: SalatCapabilitiesDto = SalatCapabilitiesDto(),
    @SerialName("recommended_configuration") val recommendedConfiguration: JsonObject = JsonObject(emptyMap()),
    @SerialName("configuration_options") val configurationOptions: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class SalatCapabilitiesDto(
    val annual: Boolean = false,
    val calculationMethod: Boolean = false,
    val asrMethod: Boolean = false,
    val highLatitudeRule: Boolean = false,
    val timezone: Boolean = false,
)

@Serializable
data class SalatRequestDto(
    val provider: String,
    val year: Int,
    val location: SalatRequestLocationDto,
    val configuration: JsonObject = JsonObject(emptyMap()),
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SalatRequestLocationDto(
    val latitude: Double,
    val longitude: Double,
    val countryCode: String,
    val timezone: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val county: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val state: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val city: String? = null,
)

@Serializable
data class SalatScheduleDto(
    @SerialName("schema_version") val schemaVersion: Int,
    @SerialName("source_id") val sourceId: String,
    val provider: String,
    @SerialName("source_type") val sourceType: String,
    @SerialName("reference_key") val referenceKey: String,
    @SerialName("country_code") val countryCode: String,
    val timezone: String,
    val year: Int,
    @SerialName("calculation_method") val calculationMethod: JsonPrimitive? = null,
    @SerialName("calculation_version") val calculationVersion: Int? = null,
    @SerialName("asr_method") val asrMethod: String? = null,
    @SerialName("time_encoding") val timeEncoding: String,
    @SerialName("prayer_keys") val prayerKeys: List<String>,
    @SerialName("coverage_start") val coverageStart: String,
    @SerialName("coverage_end") val coverageEnd: String,
    val complete: Boolean,
    @SerialName("day_count") val dayCount: Int,
    val months: Map<String, SalatMonthDto>,
    val checksum: String,
    val revision: Int,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class SalatMonthDto(
    @SerialName("day_count") val dayCount: Int,
    val checksum: String,
    val data: List<List<Int?>>,
)
