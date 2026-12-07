package com.sadaqahcode.muslimlauncher.domain.model.calendar

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
enum class CalendarKind { Salat, Hijri }

@Serializable
data class CalendarProvider(
    val id: String,
    val name: String,
    val description: String?,
    val calendarMethod: String? = null,
    val defaults: JsonObject,
    val options: Map<String, List<CalendarOption>>,
) {
    internal fun initialConfiguration(kind: CalendarKind, saved: JsonObject? = null): JsonObject {
        if (kind != CalendarKind.Salat || id != "aladhan") return saved ?: defaults

        val configuration = defaults + saved.orEmpty()
        val highLatitudeRule = configuration["highLatitudeRule"]
        return JsonObject(
            if (highLatitudeRule == null || highLatitudeRule == JsonNull) {
                configuration + ("highLatitudeRule" to JsonPrimitive("angle_based"))
            } else {
                configuration
            },
        )
    }
}

@Serializable
data class CalendarOption(
    val id: JsonPrimitive,
    val name: String,
    val minYear: Int? = null,
    val maxYear: Int? = null,
) {
    fun supports(year: Int): Boolean =
        (minYear == null || year >= minYear) && (maxYear == null || year <= maxYear)
}

@Serializable
data class CalendarChoice(
    val countryCode: String,
    val provider: String,
    val name: String,
    val configuration: JsonObject,
    val calendarMethod: String? = null,
    val methodName: String? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null,
) {
    fun supports(year: Int): Boolean =
        (minYear == null || year >= minYear) && (maxYear == null || year <= maxYear)
}
