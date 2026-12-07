package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.LocationDirectoryDto
import com.sadaqahcode.muslimlauncher.domain.model.location.DirectoryLocation
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationDirectory
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

internal fun LocationDirectoryDto.toDomain(countryCode: String): LocationDirectory {
    require(country.equals(countryCode, ignoreCase = true)) {
        "Location directory country does not match the request"
    }

    return LocationDirectory(
        countryCode = countryCode,
        regions = regions,
        timezones = timezones,
        locations = locations.mapIndexed { index, row ->
            require(row.size == 5) { "Invalid location directory row at index $index" }
            val name = (row[0] as? JsonPrimitive)?.takeIf { it.isString }?.content
            val region = row[1].number()?.intOrNull?.let(regions::getOrNull)
            val latitude = row[2].number()?.doubleOrNull
            val longitude = row[3].number()?.doubleOrNull
            val timezone = row[4].number()?.intOrNull?.let(timezones::getOrNull)
            require(
                !name.isNullOrBlank() && region != null && timezone != null &&
                    latitude != null && latitude in -90.0..90.0 &&
                    longitude != null && longitude in -180.0..180.0,
            ) {
                "Invalid location directory row at index $index"
            }

            DirectoryLocation(
                name = name,
                region = region,
                latitude = latitude,
                longitude = longitude,
                timezone = timezone,
            )
        },
    )
}

private fun JsonElement.number(): JsonPrimitive? =
    (this as? JsonPrimitive)?.takeUnless { it.isString }
