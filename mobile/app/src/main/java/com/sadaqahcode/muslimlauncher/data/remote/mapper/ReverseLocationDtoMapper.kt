package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.ReverseAdministrativeAreaDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.ReverseLocationDto
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.ReverseLocation
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.util.Locale

internal fun ReverseLocationDto.toDomain(): ReverseLocation =
    ReverseLocation(
        name = name,
        city = city,
        locality = locality,
        district = district,
        county = county,
        state = state,
        country = country,
        countryCode = countryCode?.trim()?.uppercase(Locale.ROOT)?.takeIf { code ->
            code.length == 2 && code.all { it in 'A'..'Z' }
        },
        point = if (
            latitude != null && latitude in -90.0..90.0 &&
            longitude != null && longitude in -180.0..180.0
        ) {
            GeoPoint(lat = latitude, lon = longitude)
        } else {
            null
        },
        timezone = timezone?.trim()?.takeIf { it.isNotEmpty() },
        administrativeAreas = administrativeAreas.orEmpty().map { it.toDomain() },
        resolution = resolution,
        source = source?.let {
            ReverseLocation.Source(
                provider = it.provider,
                method = it.method,
                id = it.id,
                attribution = it.attribution.toAttribution(),
            )
        },
    )

private fun ReverseAdministrativeAreaDto.toDomain(): ReverseLocation.AdministrativeArea =
    ReverseLocation.AdministrativeArea(
        name = name,
        level = level,
        code = code,
        id = id,
        geonameId = geonameId,
        wikidataId = wikidataId,
    )

private fun JsonElement?.toAttribution(): ReverseLocation.Attribution? =
    when (this) {
        is JsonObject -> ReverseLocation.Attribution.Details(
            provider = this["provider"].textOrNull(),
            data = this["data"].textOrNull(),
            license = this["license"].textOrNull(),
            url = this["url"].textOrNull(),
        )

        else -> textOrNull()?.let { ReverseLocation.Attribution.Text(it) }
    }

private fun JsonElement?.textOrNull(): String? =
    (this as? JsonPrimitive)?.takeIf { it.isString }?.content
