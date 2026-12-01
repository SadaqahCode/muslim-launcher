package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownCalendarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownCalendarsResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownEventDto
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDateRange
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEventStatus
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountdownDtoMapper @Inject constructor() {

    fun toDomain(
        response: CountdownCalendarsResponseDto,
    ): List<CountdownCalendar> =
        response.calendars
            .map { toDomain(it) }
            .sortedBy { it.position }

    fun toDomain(
        dto: CountdownCalendarDto,
    ): CountdownCalendar =
        CountdownCalendar(
            id = dto.id,
            name = dto.name,
            authority = dto.authority,
            countryCode = dto.countryCode,
            method = dto.method,
            website = dto.website,
            defaultTimezone = ZoneId.of(dto.defaultTimezone),
            position = dto.position,
        )

    fun toDomain(
        dto: CountdownEventDto,
    ): CountdownEvent =
        CountdownEvent(
            event = dto.event,
            hijriYear = dto.hijriYear,
            hijriMonth = dto.hijriMonth,
            hijriDay = dto.hijriDay,
            date = LocalDate.parse(dto.date),
            status = CountdownEventStatus.fromKey(dto.status),
            sourceUrl = dto.sourceUrl,
            notes = dto.notes,
            updatedAt = dto.updatedAt,
        )

    fun toDomain(
        response: CountdownDetailResponseDto,
    ): CountdownDetail =
        CountdownDetail(
            calendar = toDomain(response.calendar),
            range = CountdownDateRange(
                startDate = LocalDate.parse(response.startDate),
                endDate = LocalDate.parse(response.endDate),
            ),
            events = response.events
                .map { toDomain(it) }
                .sortedBy { it.date },
        )
}