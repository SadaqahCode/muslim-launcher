package com.sadaqahcode.muslimlauncher.data.local.mapper

import com.sadaqahcode.muslimlauncher.data.local.entity.CountdownCalendarCacheItem
import com.sadaqahcode.muslimlauncher.data.local.entity.CountdownCalendarsCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.CountdownDetailCacheEntity
import com.sadaqahcode.muslimlauncher.data.local.entity.CountdownEventCacheItem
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
class CountdownCacheMapper @Inject constructor() {

    // Calendar catalogue

    fun toEntity(
        items: List<CountdownCalendar>,
    ): CountdownCalendarsCacheEntity =
        CountdownCalendarsCacheEntity(
            lastUpdated = System.currentTimeMillis(),
            items = items.map { toEntity(it) },
        )

    fun toDomain(
        entity: CountdownCalendarsCacheEntity,
    ): List<CountdownCalendar> =
        entity.items
            .map { toDomain(it) }
            .sortedBy { it.position }

    // Calendar detail

    fun toEntity(
        detail: CountdownDetail,
    ): CountdownDetailCacheEntity =
        CountdownDetailCacheEntity(
            lastUpdated = System.currentTimeMillis(),
            calendar = toEntity(detail.calendar),
            startDate = detail.range.startDate.toString(),
            endDate = detail.range.endDate.toString(),
            events = detail.events.map { toEntity(it) },
        )

    fun toDomain(
        entity: CountdownDetailCacheEntity,
    ): CountdownDetail =
        CountdownDetail(
            calendar = toDomain(entity.calendar),
            range = CountdownDateRange(
                startDate = LocalDate.parse(entity.startDate),
                endDate = LocalDate.parse(entity.endDate),
            ),
            events = entity.events
                .map { toDomain(it) }
                .sortedBy { it.date },
        )

    // Calendar item

    private fun toEntity(
        item: CountdownCalendar,
    ): CountdownCalendarCacheItem =
        CountdownCalendarCacheItem(
            id = item.id,
            name = item.name,
            authority = item.authority,
            countryCode = item.countryCode,
            method = item.method,
            website = item.website,
            defaultTimezone = item.defaultTimezone.id,
            position = item.position,
        )

    private fun toDomain(
        item: CountdownCalendarCacheItem,
    ): CountdownCalendar =
        CountdownCalendar(
            id = item.id,
            name = item.name,
            authority = item.authority,
            countryCode = item.countryCode,
            method = item.method,
            website = item.website,
            defaultTimezone = ZoneId.of(item.defaultTimezone),
            position = item.position,
        )

    // Event item

    private fun toEntity(
        item: CountdownEvent,
    ): CountdownEventCacheItem =
        CountdownEventCacheItem(
            event = item.event,
            hijriYear = item.hijriYear,
            hijriMonth = item.hijriMonth,
            hijriDay = item.hijriDay,
            date = item.date.toString(),
            status = item.status.key,
            sourceUrl = item.sourceUrl,
            notes = item.notes,
            updatedAt = item.updatedAt,
        )

    private fun toDomain(
        item: CountdownEventCacheItem,
    ): CountdownEvent =
        CountdownEvent(
            event = item.event,
            hijriYear = item.hijriYear,
            hijriMonth = item.hijriMonth,
            hijriDay = item.hijriDay,
            date = LocalDate.parse(item.date),
            status = CountdownEventStatus.fromKey(item.status),
            sourceUrl = item.sourceUrl,
            notes = item.notes,
            updatedAt = item.updatedAt,
        )
}