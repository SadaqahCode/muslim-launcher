package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.AnnualDataResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriPatchResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriProvidersResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatProvidersResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatRequestDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatScheduleDto
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriDate
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class AnnualCalendarDtoMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun keepsNumericAndStringProviderOptions() {
        val salat = json.decodeFromString<SalatProvidersResponseDto>(
            """
            {"data":[{
              "id":"aladhan","name":"AlAdhan","source_type":"calculated","location_type":"coordinates",
              "capabilities":{"annual":true,"calculationMethod":true},
              "recommended_configuration":{"method":20,"asrMethod":"standard"},
              "configuration_options":{"method":[{"id":20,"name":"Kemenag"}],
                                       "asrMethod":[{"id":"standard","name":"Standar"}]}
            }]}
            """.trimIndent(),
        ).data.single()

        val hijri = json.decodeFromString<HijriProvidersResponseDto>(
            """
            {"data":[{
              "id":"aladhan","name":"AlAdhan","calendar_method":"UAQ","scope":"global",
              "recommended_configuration":{"method":"UAQ"},
              "configuration_options":{"method":[{"id":"UAQ","name":"Ummul Qura","min_year":1938,"max_year":2076}]}
            }]}
            """.trimIndent(),
        ).data.single()

        assertTrue(salat.capabilities.calculationMethod)
        assertEquals(JsonPrimitive(20), salat.recommendedConfiguration["method"])
        assertEquals(JsonPrimitive("standard"), salat.recommendedConfiguration["asrMethod"])
        assertEquals(
            JsonPrimitive(20),
            salat.configurationOptions.getValue("method").jsonArray.single().jsonObject["id"],
        )
        assertEquals(
            JsonPrimitive(2076),
            hijri.configurationOptions.getValue("method").jsonArray.single().jsonObject["max_year"],
        )
    }

    @Test
    fun sendsDirectoryNamesAndProviderSpecificFields() {
        val jember = LocationPreference(
            method = LocationSetupMethod.Manual,
            point = GeoPoint(-8.431097, 113.552787),
            name = "Jember",
            region = "Jawa Timur",
            countryCode = "ID",
            timezone = "Asia/Jakarta",
        )
        val johorBahru = jember.copy(
            point = GeoPoint(1.4927, 103.7414),
            countryCode = "MY",
            name = "Johor Bahru",
            region = "Johor",
            timezone = "Asia/Kuala_Lumpur",
        )

        val myQuran = json.parseToJsonElement(
            json.encodeToString(SalatRequestDto("myquran", 2027, jember.toSalatRequestLocation("myquran"))),
        ).jsonObject.getValue("location").jsonObject
        val jakim = johorBahru.toSalatRequestLocation("jakim")

        assertEquals(JsonPrimitive("Jember"), myQuran["county"])
        assertEquals(JsonPrimitive(-8.431097), myQuran["latitude"])
        assertFalse("state" in myQuran)
        assertFalse("city" in myQuran)
        assertEquals("Johor", jakim.state)
        assertEquals("Johor Bahru", jakim.city)
        assertNull(jakim.county)
        assertNull(jember.copy(method = LocationSetupMethod.Gps).toSalatRequestLocation("myquran").county)
    }

    @Test
    fun decodesSignedMinutesAndKeepsPrayerKeyOrder() {
        val payload = salatPayload("Asia/Jakarta", -193)
        val date = LocalDate.parse("2027-01-01")
        val times = requireNotNull(payload.toDomain().timesOn(date))
        val fajr = times.getValue("Fajr")
        val dhuha = times.getValue("Dhuha")

        assertNull(payload.calculationMethod)
        assertNull(payload.calculationVersion)
        assertNull(payload.asrMethod)
        assertEquals(listOf("Fajr", "Imsak", "Dhuha"), times.keys.toList())
        assertEquals(Instant.parse("2026-12-31T20:47:00Z"), fajr.toInstant())
        assertEquals(LocalTime.of(3, 47), fajr.toLocalTime())
        assertEquals(Instant.parse("2027-01-02T01:00:00Z"), dhuha.toInstant())
        assertEquals(date.plusDays(1), dhuha.toLocalDate())
        assertEquals(
            LocalTime.of(5, 54),
            salatPayload("Asia/Kuala_Lumpur", -126).toDomain().timesOn(date)?.get("Fajr")?.toLocalTime(),
        )
    }

    @Test
    fun decodesHijriUsingBoundaryFromPreviousGregorianYear() {
        val calendar = json.decodeFromString<AnnualDataResponseDto<HijriCalendarDto>>(
            """
            {"data":{
              "schema_version":1,"provider":"aladhan","year":2027,"configuration":{"method":"UAQ"},
              "calendar_method":"UAQ","reference_key":"aladhan:UAQ","data_encoding":"hijri_month_boundaries",
              "coverage_start":"2027-01-01","coverage_end":"2027-12-31","complete":true,"day_count":365,
              "data":[[1448,7,"2026-12-10",30],[1448,8,"2027-01-09",30]],"checksum":"checksum","revision":1
            },"meta":{"stale":false,"unchanged":false}}
            """.trimIndent(),
        ).data!!.toDomain()

        assertEquals(HijriDate(1448, 7, 23), calendar.dateOn(LocalDate.parse("2027-01-01")))
        assertEquals(HijriDate(1448, 8, 1), calendar.dateOn(LocalDate.parse("2027-01-09")))
        assertNull(calendar.dateOn(LocalDate.parse("2026-12-31")))
    }

    @Test
    fun decodesEmptyAndPopulatedHijriPatches() {
        fun decode(patches: String) = json.decodeFromString<HijriPatchResponseDto>(
            """
            {"data":{"country":"ID","provider":"muhammadiyah","calendar_method":"khgt_default",
                     "year":2026,"patches":$patches,"checksum":"checksum"}}
            """.trimIndent(),
        ).data.toDomain()

        val patch = decode(
            """
            [{"calendar_id":"id-muhammadiyah","event_id":"eid-al-fitr","hijri_year":1447,"hijri_month":10,
              "gregorian_start":"2026-03-20","status":"confirmed","updated_at":"2026-12-05 14:07:43"}]
            """.trimIndent(),
        ).patches.single()

        assertTrue(decode("[]").patches.isEmpty())
        assertEquals("eid-al-fitr", patch.eventId)
        assertEquals(LocalDate.parse("2026-03-20"), patch.gregorianStart)
    }

    @Test
    fun acceptsUnchangedEnvelopeWithoutPayload() {
        val response = json.decodeFromString<AnnualDataResponseDto<SalatScheduleDto>>(
            """{"meta":{"unchanged":true,"stale":false}}""",
        )

        assertNull(response.data)
        assertTrue(response.meta.unchanged)
    }

    @Test
    fun decodesNumericAndTextCalculationMethods() {
        val numeric = salatPayload("Asia/Jakarta", -193, JsonPrimitive(20))
        val textual = salatPayload("Asia/Jakarta", -193, JsonPrimitive("default"))

        assertEquals(JsonPrimitive(20), numeric.calculationMethod)
        assertEquals("20", numeric.toDomain().calculationMethod)
        assertEquals("default", textual.toDomain().calculationMethod)
        assertNull(salatPayload("Asia/Jakarta", -193).toDomain().calculationMethod)
    }

    private fun salatPayload(
        zone: String,
        fajr: Int,
        calculationMethod: JsonPrimitive? = null,
    ): SalatScheduleDto =
        json.decodeFromString(
            """
            {
              "schema_version":1,"source_id":"myquran","provider":"myquran","source_type":"published",
              "reference_key":"myquran:sample","country_code":"ID","year":2027,"timezone":"$zone",
              "calculation_method":$calculationMethod,"calculation_version":null,"asr_method":null,
              "time_encoding":"utc_relative_minutes","prayer_keys":["Fajr","Imsak","Dhuha"],
              "coverage_start":"2027-01-01","coverage_end":"2027-01-01","complete":false,"day_count":1,
              "months":{"2027-01":{"day_count":1,"checksum":"month","data":[[$fajr,-203,1500]]}},
              "checksum":"annual","revision":1
            }
            """.trimIndent(),
        )
}
