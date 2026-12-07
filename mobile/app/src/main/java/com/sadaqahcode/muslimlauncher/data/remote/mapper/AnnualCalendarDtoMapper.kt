package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriPatchSetDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatRequestLocationDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatScheduleDto
import com.sadaqahcode.muslimlauncher.domain.model.calendar.AnnualCoverage
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriCalendar
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriMonthBoundary
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriPatch
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriPatchSet
import com.sadaqahcode.muslimlauncher.domain.model.calendar.SalatSchedule
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

internal fun LocationPreference.toSalatRequestLocation(provider: String): SalatRequestLocationDto {
    // A manual selection carries the directory's city name. A GPS label can represent a broader area.
    val directoryName = name.takeIf { method == LocationSetupMethod.Manual }
    return SalatRequestLocationDto(
        latitude = point.lat,
        longitude = point.lon,
        countryCode = requireNotNull(countryCode) { "Missing country code for the salat location" },
        timezone = requireNotNull(timezone) { "Missing timezone for the salat location" },
        county = directoryName.takeIf { provider == "myquran" },
        state = region.takeIf { provider == "jakim" },
        city = directoryName.takeIf { provider == "jakim" },
    )
}

internal fun SalatScheduleDto.toDomain(): SalatSchedule {
    require(timeEncoding == "utc_relative_minutes") { "Unsupported salat time encoding: $timeEncoding" }
    require(prayerKeys.isNotEmpty() && prayerKeys.distinct().size == prayerKeys.size) {
        "Missing or duplicate prayer keys"
    }

    return SalatSchedule(
        provider = provider,
        referenceKey = referenceKey,
        timezone = ZoneId.of(timezone),
        year = year,
        coverage = AnnualCoverage(LocalDate.parse(coverageStart), LocalDate.parse(coverageEnd), complete, dayCount),
        checksum = checksum,
        revision = revision,
        prayerKeys = prayerKeys,
        calculationMethod = calculationMethod?.contentOrNull,
        months = months.entries.associate { (key, month) ->
            val yearMonth = YearMonth.parse(key)
            require(month.dayCount == month.data.size && month.dayCount <= yearMonth.lengthOfMonth()) {
                "Invalid salat day count for $key"
            }
            require(month.data.all { it.size == prayerKeys.size }) {
                "Salat rows for $key do not match prayer keys"
            }
            yearMonth to month.data
        },
    )
}

internal fun HijriCalendarDto.toDomain(): HijriCalendar {
    require(dataEncoding == "hijri_month_boundaries") { "Unsupported Hijri encoding: $dataEncoding" }

    val months = data.mapIndexed { index, row ->
        require(row.size == 4) { "Invalid Hijri month row at index $index" }
        val hijriYear = row[0].integerOrNull()
        val hijriMonth = row[1].integerOrNull()
        val start = (row[2] as? JsonPrimitive)?.takeIf { it.isString }?.content
        val length = row[3].integerOrNull()
        require(hijriYear != null && hijriYear > 0 && hijriMonth != null && hijriMonth in 1..12 &&
            start != null && length != null && length > 0
        ) {
            "Invalid Hijri month row at index $index"
        }

        HijriMonthBoundary(hijriYear, hijriMonth, LocalDate.parse(start), length)
    }.sortedBy { it.gregorianStart }

    return HijriCalendar(
        provider = provider,
        calendarMethod = calendarMethod,
        referenceKey = referenceKey,
        year = year,
        coverage = AnnualCoverage(LocalDate.parse(coverageStart), LocalDate.parse(coverageEnd), complete, dayCount),
        checksum = checksum,
        revision = revision,
        months = months,
    )
}

internal fun HijriPatchSetDto.toDomain(): HijriPatchSet =
    HijriPatchSet(
        countryCode = country,
        provider = provider,
        calendarMethod = calendarMethod,
        year = year,
        checksum = checksum,
        patches = patches.map {
            HijriPatch(
                calendarId = it.calendarId,
                eventId = it.eventId,
                hijriYear = it.hijriYear,
                hijriMonth = it.hijriMonth,
                gregorianStart = LocalDate.parse(it.gregorianStart),
                status = it.status,
                sourceUrl = it.sourceUrl,
                updatedAt = it.updatedAt,
            )
        },
    )

private fun JsonElement.integerOrNull(): Int? =
    (this as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
