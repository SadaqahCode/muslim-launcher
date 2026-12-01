package com.sadaqahcode.muslimlauncher.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CountdownCalendarsResponseDto(
    val calendars: List<CountdownCalendarDto>,
)

@Serializable
data class CountdownCalendarDto(
    val id: String,
    val name: String,
    val authority: String? = null,

    @SerialName("country_code")
    val countryCode: String? = null,

    val method: String,
    val website: String? = null,

    @SerialName("default_timezone")
    val defaultTimezone: String,

    val position: Int,
)

@Serializable
data class CountdownDetailResponseDto(
    val calendar: CountdownCalendarDto,

    @SerialName("start_date")
    val startDate: String,

    @SerialName("end_date")
    val endDate: String,

    val events: List<CountdownEventDto>,
)

@Serializable
data class CountdownEventDto(
    val event: String,

    @SerialName("hijri_year")
    val hijriYear: Int,

    @SerialName("hijri_month")
    val hijriMonth: Int,

    @SerialName("hijri_day")
    val hijriDay: Int,

    val date: String,
    val status: String,

    @SerialName("source_url")
    val sourceUrl: String? = null,

    val notes: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,
)