package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.LocationDirectoryResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.location.DirectoryLocation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationDirectoryDtoMapperTest {

    private val directory = Json.decodeFromString<LocationDirectoryResponseDto>(
        """
        {
          "data": {
            "country": "ID",
            "regions": ["Jawa Tengah", "Papua"],
            "timezones": ["Asia/Jakarta", "Asia/Jayapura"],
            "locations": [
              ["Abepura", 1, -2.5964, 140.6324, 1],
              ["Adiwerna", 0, -6.9375, 109.1325, 0]
            ]
          }
        }
        """.trimIndent(),
    ).data

    @Test
    fun decodesCompactRowsUsingTheLookupTables() {
        assertEquals(
            listOf(
                DirectoryLocation("Abepura", "Papua", -2.5964, 140.6324, "Asia/Jayapura"),
                DirectoryLocation("Adiwerna", "Jawa Tengah", -6.9375, 109.1325, "Asia/Jakarta"),
            ),
            directory.toDomain("ID").locations,
        )
    }

    @Test
    fun acceptsAnEmptyDirectory() {
        assertTrue(directory.copy(locations = emptyList()).toDomain("ID").locations.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsAnIndexOutsideTheLookupTable() {
        val row = directory.locations.first().toMutableList()
        row[4] = JsonPrimitive(2)

        directory.copy(locations = listOf(JsonArray(row))).toDomain("ID")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsAResponseForADifferentCountry() {
        directory.toDomain("MY")
    }
}
