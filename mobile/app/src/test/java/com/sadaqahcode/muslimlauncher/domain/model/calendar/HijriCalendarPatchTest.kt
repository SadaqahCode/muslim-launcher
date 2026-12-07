package com.sadaqahcode.muslimlauncher.domain.model.calendar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HijriCalendarPatchTest {
    private val monthStart = LocalDate.parse("2026-03-19")
    private val patchedStart = monthStart.plusDays(1)
    private val calendar = HijriCalendar(
        provider = "muhammadiyah",
        calendarMethod = "khgt_default",
        referenceKey = "muhammadiyah:khgt_default",
        year = 2026,
        coverage = AnnualCoverage(LocalDate.parse("2026-01-01"), LocalDate.parse("2026-12-31"), true, 365),
        checksum = "base",
        revision = 1,
        months = listOf(
            HijriMonthBoundary(1447, 9, monthStart.minusDays(29), 29),
            HijriMonthBoundary(1447, 10, monthStart, 30),
        ),
    )
    private val patch = HijriPatch(
        calendarId = "id-muhammadiyah",
        eventId = "eid-al-fitr",
        hijriYear = 1447,
        hijriMonth = 10,
        gregorianStart = patchedStart,
        status = "confirmed",
        sourceUrl = null,
        updatedAt = "2026-03-19 18:00:00",
    )

    @Test
    fun confirmedPatchMovesTheStartOfShawwal() {
        assertEquals(HijriDate(1447, 9, 30), calendar.dateOn(monthStart, listOf(patch)))
        assertEquals(HijriDate(1447, 10, 1), calendar.dateOn(patchedStart, listOf(patch)))
    }

    @Test
    fun estimatedPatchKeepsTheBaseCalendar() {
        assertEquals(HijriDate(1447, 10, 1), calendar.dateOn(monthStart, listOf(patch.copy(status = "estimated"))))
    }
}
