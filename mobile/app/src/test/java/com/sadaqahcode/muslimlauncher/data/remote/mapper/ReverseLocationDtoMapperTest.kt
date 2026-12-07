package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.ReverseLocationResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.ReverseLocation
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReverseLocationDtoMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun acceptsBigDataCloudWithNullableCityFields() {
        val result = decode("""
            {
              "name": "Gunungkidul", "city": null, "locality": null, "district": "Wonosari",
              "countryCode": "ID", "latitude": -7.965, "longitude": 110.6,
              "timezone": "Asia/Jakarta", "resolution": "boundary",
              "administrativeAreas": [{"name": "Indonesia", "level": 2, "geonameId": 1643084}],
              "source": {"provider": "bigdatacloud", "attribution": null}
            }
        """)

        assertEquals("Gunungkidul", result.name)
        assertNull(result.city)
        assertEquals(GeoPoint(-7.965, 110.6), result.point)
        assertEquals("ID", result.countryCode)
        assertEquals("Asia/Jakarta", result.timezone)
        assertEquals(1643084L, result.administrativeAreas.single().geonameId)
        assertNull(result.source?.attribution)
    }

    @Test
    fun acceptsBigDataCloudWithNullableDistrictAndCounty() {
        val result = decode("""
            {
              "name": "Marudi, Sarawak", "city": "Marudi, Sarawak", "locality": "Marudi, Sarawak",
              "district": null, "county": null, "timezone": "Asia/Kuching"
            }
        """)

        assertEquals("Marudi, Sarawak", result.city)
        assertNull(result.district)
        assertNull(result.county)
        assertEquals("Asia/Kuching", result.timezone)
    }

    @Test
    fun mapsGeoapifyAttributionWithoutRequiringTimezone() {
        val result = decode("""
            {
              "timezone": null,
              "administrativeAreas": [{"id": "51ab", "geonameId": null, "wikidataId": null}],
              "source": {
                "provider": "geoapify",
                "attribution": {
                  "provider": "https://www.geoapify.com/",
                  "data": "© OpenStreetMap contributors",
                  "license": "Open Database License",
                  "url": "https://www.openstreetmap.org/copyright",
                  "extra": true
                }
              }
            }
        """)

        assertNull(result.timezone)
        assertEquals("51ab", result.administrativeAreas.single().id)
        assertEquals(
            ReverseLocation.Attribution.Details(
                provider = "https://www.geoapify.com/",
                data = "© OpenStreetMap contributors",
                license = "Open Database License",
                url = "https://www.openstreetmap.org/copyright",
            ),
            result.source?.attribution,
        )
    }

    @Test
    fun preservesGeoNamesTextAndAreaCodesWithoutLevels() {
        val result = decode("""
            {
              "name": "Marudi", "state": "ဆာရာဝပ်နယ်", "country": "မလေးရှား", "countryCode": "MY",
              "administrativeAreas": [{"name": "ဆာရာဝပ်နယ်", "level": null, "code": "11"}],
              "source": {"provider": "geonames", "attribution": {"data": "GeoNames"}}
            }
        """)

        assertEquals("ဆာရာဝပ်နယ်", result.state)
        assertNull(result.administrativeAreas.single().level)
        assertEquals("11", result.administrativeAreas.single().code)
    }

    @Test
    fun acceptsApproximateLocationIqWithoutAreasOrCompleteAttribution() {
        val result = decode("""
            {
              "resolution": "approximate", "administrativeAreas": [],
              "source": {"provider": "locationiq", "attribution": {"data": "https://locationiq.com/attribution"}}
            }
        """)

        assertTrue(result.administrativeAreas.isEmpty())
        assertEquals("approximate", result.resolution)
        assertEquals(
            ReverseLocation.Attribution.Details(null, "https://locationiq.com/attribution", null, null),
            result.source?.attribution,
        )
    }

    @Test
    fun handlesTextAttributionAndMissingLocationMetadata() {
        val result = decode("""
            {
              "latitude": -7.965, "administrativeAreas": null, "providerSpecificField": {},
              "source": {"attribution": "Provider credit"}
            }
        """)

        assertNull(result.point)
        assertNull(result.countryCode)
        assertNull(result.timezone)
        assertTrue(result.administrativeAreas.isEmpty())
        assertEquals(ReverseLocation.Attribution.Text("Provider credit"), result.source?.attribution)
    }

    private fun decode(data: String): ReverseLocation =
        json.decodeFromString<ReverseLocationResponseDto>("""{"data": $data}""").data.toDomain()
}
