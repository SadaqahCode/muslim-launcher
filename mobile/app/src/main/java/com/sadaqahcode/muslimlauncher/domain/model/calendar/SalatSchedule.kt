package com.sadaqahcode.muslimlauncher.domain.model.calendar

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

@ConsistentCopyVisibility
data class SalatSchedule internal constructor(
    val provider: String,
    val referenceKey: String,
    val timezone: ZoneId,
    val year: Int,
    val coverage: AnnualCoverage,
    val checksum: String,
    val revision: Int,
    val prayerKeys: List<String>,
    private val months: Map<YearMonth, List<List<Int?>>>,
    val calculationMethod: String? = null,
) {
    fun timesOn(date: LocalDate): Map<String, ZonedDateTime>? {
        if (date !in coverage) return null
        val month = YearMonth.from(date)
        val rows = months[month] ?: return null
        val monthStart = month.atDay(1)
        // A partial first month can begin on coverage.start. A full table starts on day 1.
        val firstRowDate = if (rows.size == month.lengthOfMonth()) monthStart else maxOf(monthStart, coverage.start)
        val row = rows.getOrNull(date.dayOfMonth - firstRowDate.dayOfMonth) ?: return null
        val utcMidnight = date.atStartOfDay(ZoneOffset.UTC).toInstant()

        return buildMap {
            prayerKeys.forEachIndexed { index, prayer ->
                row[index]?.let { minutes ->
                    put(prayer, utcMidnight.plusSeconds(minutes.toLong() * 60).atZone(timezone))
                }
            }
        }
    }
}
