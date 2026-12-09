package com.sadaqahcode.muslimlauncher.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalTime

class AppOpeningDayScheduleTest {
    @Test
    fun indonesianBoundariesUseTheNewPeriodAtTheExactMinute() {
        val schedule = AppOpeningDaySchedule.defaultFor(AppLanguage.Indonesian)
        val hours = listOf(0, 3, 10, 15, 18)
        AppOpeningDayPart.entries.zip(hours).forEach { (part, hour) ->
            val start = LocalTime.of(hour, 0)
            assertEquals(start, schedule.start(part))
            assertEquals(part, schedule.partAt(start))
            val previous = AppOpeningDayPart.entries[(part.ordinal + 4) % 5]
            assertEquals(previous, schedule.partAt(start.minusMinutes(1)))
        }
    }

    @Test
    fun customScheduleWrapsAtMidnightAndPersistsMinutes() {
        val original = AppOpeningDaySchedule.defaultFor(AppLanguage.Indonesian)
        val updated = requireNotNull(original.withStart(AppOpeningDayPart.EarlyHours, LocalTime.of(1, 30)))

        assertEquals(AppOpeningDayPart.Night, updated.partAt(LocalTime.MIDNIGHT))
        assertEquals(AppOpeningDayPart.Night, updated.partAt(LocalTime.of(1, 29)))
        assertEquals(AppOpeningDayPart.EarlyHours, updated.partAt(LocalTime.of(1, 30)))
        assertEquals(LocalTime.of(1, 30), updated.end(AppOpeningDayPart.Night))
        assertEquals(updated, AppOpeningDaySchedule.decode(updated.encode()))
    }

    @Test
    fun orderAndUniquenessAreValidated() {
        val schedule = AppOpeningDaySchedule.defaultFor(AppLanguage.Indonesian)
        assertNull(schedule.withStart(AppOpeningDayPart.Morning, LocalTime.of(10, 0)))
        assertNull(schedule.withStart(AppOpeningDayPart.Morning, LocalTime.of(14, 0)))
        assertNull(AppOpeningDaySchedule.decode("0,180,600,900,1440"))
        assertNull(AppOpeningDaySchedule.decode("invalid"))
    }
}
