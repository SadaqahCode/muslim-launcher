package com.sadaqahcode.muslimlauncher.domain.model.calendar

import java.time.LocalDate
import java.time.temporal.ChronoUnit

@ConsistentCopyVisibility
data class HijriCalendar internal constructor(
    val provider: String,
    val calendarMethod: String,
    val referenceKey: String,
    val year: Int,
    val coverage: AnnualCoverage,
    val checksum: String,
    val revision: Int,
    val months: List<HijriMonthBoundary>,
) {
    fun dateOn(date: LocalDate, patches: List<HijriPatch> = emptyList()): HijriDate? {
        if (date !in coverage) return null

        val corrections = patches.filter {
            it.status == "confirmed" && MONTH_START_EVENTS[it.eventId] == it.hijriMonth
        }.groupBy { it.hijriYear to it.hijriMonth }

        val boundaries = months.map { month ->
            val patch = corrections[month.hijriYear to month.hijriMonth]?.maxByOrNull { it.updatedAt.orEmpty() }
            (patch?.gregorianStart ?: month.gregorianStart) to month
        }.sortedBy { it.first }
        val index = boundaries.indexOfLast { (start, _) -> !start.isAfter(date) }
        if (index < 0) return null

        val (start, month) = boundaries[index]
        val next = boundaries.getOrNull(index + 1)
        val day = ChronoUnit.DAYS.between(start, date) + 1
        val shifted = start != month.gregorianStart || next?.let { it.first != it.second.gregorianStart } == true
        if ((!shifted || next == null) && day > month.lengthInDays) return null

        return HijriDate(month.hijriYear, month.hijriMonth, day.toInt())
    }

    private companion object {
        val MONTH_START_EVENTS = mapOf(
            "hijri-new-year" to 1,
            "ramadan-start" to 9,
            "eid-al-fitr" to 10,
            "dhul-hijjah-start" to 12,
        )
    }
}

data class HijriMonthBoundary(
    val hijriYear: Int,
    val hijriMonth: Int,
    val gregorianStart: LocalDate,
    val lengthInDays: Int,
)

data class HijriDate(val year: Int, val month: Int, val day: Int)
