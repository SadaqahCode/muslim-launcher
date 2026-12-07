package com.sadaqahcode.muslimlauncher.domain.model.calendar

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalendarProviderTest {
    private val aladhan = CalendarProvider(
        id = "aladhan",
        name = "AlAdhan",
        description = null,
        defaults = JsonObject(mapOf("method" to JsonPrimitive(20), "asrMethod" to JsonPrimitive("standard"))),
        options = emptyMap(),
    )

    @Test
    fun initializesAladhanSalatWithAllThreeSettings() {
        val configuration = aladhan.initialConfiguration(CalendarKind.Salat)

        assertEquals(JsonPrimitive(20), configuration["method"])
        assertEquals(JsonPrimitive("standard"), configuration["asrMethod"])
        assertEquals(JsonPrimitive("angle_based"), configuration["highLatitudeRule"])
    }

    @Test
    fun restoresAnOlderSelectionWhilePreservingExplicitChoices() {
        val saved = JsonObject(mapOf("method" to JsonPrimitive(5), "highLatitudeRule" to JsonNull))
        val migrated = aladhan.initialConfiguration(CalendarKind.Salat, saved)
        assertEquals(JsonPrimitive(5), migrated["method"])
        assertEquals(JsonPrimitive("angle_based"), migrated["highLatitudeRule"])

        val explicitRule = JsonPrimitive("middle_of_the_night")
        val savedRule = JsonObject(mapOf("highLatitudeRule" to explicitRule))
        assertEquals(explicitRule, aladhan.initialConfiguration(CalendarKind.Salat, savedRule)["highLatitudeRule"])
    }

    @Test
    fun appliesTheFallbackOnlyToAladhanSalat() {
        assertNull(aladhan.initialConfiguration(CalendarKind.Hijri)["highLatitudeRule"])
        assertNull(aladhan.copy(id = "myquran").initialConfiguration(CalendarKind.Salat)["highLatitudeRule"])
    }
}
