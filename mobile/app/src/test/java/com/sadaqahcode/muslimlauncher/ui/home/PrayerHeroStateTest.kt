package com.sadaqahcode.muslimlauncher.ui.home

import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.PrayerCountdownInterval
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHeroDisplay
import com.sadaqahcode.muslimlauncher.domain.model.calendar.AnnualCoverage
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarChoice
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.calendar.SalatSchedule
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

class PrayerHeroStateTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val now = Instant.parse("2026-12-07T05:01:00Z")
    private val jember = LocationPreference(
        method = LocationSetupMethod.Manual,
        point = GeoPoint(-8.17, 113.70),
        name = "Jember",
        region = "Jawa Timur",
        countryCode = "ID",
    )

    @Test
    fun freshInstallShowsSetupForBothCalendarsAndKeepsGregorianDate() {
        val state = ActiveCalendarData(location = null).toHeroState(now, "id", PrayerHeroDisplay.Clean)

        assertEquals(HeroCalendarStatus.NeedsSetup, state.salatStatus)
        assertEquals(HeroCalendarStatus.NeedsSetup, state.hijriStatus)
        assertTrue(state.gregorianDate.isNotBlank())
    }

    @Test
    fun missingCalendarCanRefreshIndependentlyOfTheOtherCalendar() {
        val data = ActiveCalendarData(
            location = jember,
            salatChoice = CalendarChoice("ID", "aladhan", "AlAdhan", JsonObject(emptyMap())),
        )

        val missing = data.toHeroState(now, "id", PrayerHeroDisplay.Clean)
        assertEquals(HeroCalendarStatus.Unavailable, missing.salatStatus)
        assertEquals(HeroCalendarStatus.NeedsSetup, missing.hijriStatus)

        val retry = data.toHeroState(now, "id", PrayerHeroDisplay.Clean, setOf(CalendarKind.Salat))
        assertEquals(HeroCalendarStatus.Loading, retry.salatStatus)
        assertEquals(HeroCalendarStatus.NeedsSetup, retry.hijriStatus)
    }

    @Test
    fun showsThePrayerForFifteenMinutesFromItsScheduledStart() {
        val start = Instant.parse("2026-12-07T08:00:00Z")
        val data = salatData("Asr" to 480, "Maghrib" to 660)

        assertNull(data.toHeroState(start.minusSeconds(1), "id", PrayerHeroDisplay.Clean).recentlyStartedPrayer)
        assertEquals(
            RecentlyStartedPrayer("Asr", "15:00", 0, start.plusSeconds(900)),
            data.toHeroState(start, "id", PrayerHeroDisplay.Clean).recentlyStartedPrayer,
        )
        val inRange = data.toHeroState(start.plusSeconds(899), "id", PrayerHeroDisplay.Clean)
        assertEquals(14L, inRange.recentlyStartedPrayer?.minutesElapsed)
        assertEquals("Maghrib", inRange.nextPrayerName)

        val expired = data.toHeroState(start.plusSeconds(900), "id", PrayerHeroDisplay.Clean)
        assertNull(expired.recentlyStartedPrayer)
        assertEquals("Maghrib", expired.nextPrayerName)
    }

    @Test
    fun twelveHourFormatAppliesToCurrentUpcomingAndDailyPrayers() {
        val start = Instant.parse("2026-12-07T08:00:00Z")
        val state = salatData("Asr" to 480, "Maghrib" to 660)
            .toHeroState(start, "en", PrayerHeroDisplay.Clean, clockFormat = ClockFormat.TwelveHour)

        assertEquals("3:00 PM", state.recentlyStartedPrayer?.time)
        assertEquals("6:00 PM", state.nextPrayerTime)
        assertEquals(listOf("Asr" to "3:00 PM", "Maghrib" to "6:00 PM"), state.prayerTimes)
        assertEquals(start.plusSeconds(10_800), state.nextPrayerAt)
    }

    @Test
    fun anotherPrayerStartingWithinFifteenMinutesTakesOver() {
        val data = salatData("Asr" to 480, "Maghrib" to 485)
        val state = data.toHeroState(Instant.parse("2026-12-07T08:05:00Z"), "id", PrayerHeroDisplay.Clean)

        assertEquals("Maghrib", state.recentlyStartedPrayer?.name)
        assertEquals(HeroCalendarStatus.Ready, state.salatStatus)
    }

    @Test
    fun aLatePrayerStaysVisibleAcrossMidnightWhileStillInRange() {
        val data = salatData("Isha" to 1015)
        val state = data.toHeroState(Instant.parse("2026-12-07T17:03:00Z"), "id", PrayerHeroDisplay.Clean)

        assertEquals("Isha", state.recentlyStartedPrayer?.name)
        assertEquals(8L, state.recentlyStartedPrayer?.minutesElapsed)
        assertTrue(state.currentWindow.isEmpty())
    }

    @Test
    fun refreshesAtTheFifteenMinuteBoundaryWithoutAnUpcomingPrayer() {
        val now = Instant.parse("2026-12-07T08:14:00Z")
        assertEquals(
            60_000L,
            nextHeroRefreshMillis(
                now,
                zone,
                PrayerCountdownInterval.TenMinutes,
                nextPrayerAt = null,
                recentPrayerUntil = now.plusSeconds(60),
            ),
        )
    }

    @Test
    fun appOpeningPrayerContextUsesItsOwnFifteenMinuteWindow() {
        val start = Instant.parse("2026-12-07T08:00:00Z")
        val data = salatData("Asr" to 480).copy(
            salatChoice = CalendarChoice("ID", "test", "Test", JsonObject(emptyMap())),
        )

        assertNull(data.appOpeningPrayerContext(start.minusSeconds(901)))
        assertEquals(AppOpeningPrayerContext("Asr", 15), data.appOpeningPrayerContext(start.minusSeconds(900)))
        assertEquals(AppOpeningPrayerContext("Asr", 1), data.appOpeningPrayerContext(start.minusSeconds(1)))
        assertEquals(AppOpeningPrayerContext("Asr", 0), data.appOpeningPrayerContext(start))
        assertEquals(AppOpeningPrayerContext("Asr", -15), data.appOpeningPrayerContext(start.plusSeconds(900)))
        assertNull(data.appOpeningPrayerContext(start.plusSeconds(901)))
        assertNull(data.copy(salatChoice = null).appOpeningPrayerContext(start))
    }

    @Test
    fun appOpeningPrayerContextUsesPreviousDayAcrossMidnightAndIgnoresSunrise() {
        val data = salatData("Isha" to 1015, "Sunrise" to 1022).copy(
            salatChoice = CalendarChoice("ID", "test", "Test", JsonObject(emptyMap())),
        )

        assertEquals(
            AppOpeningPrayerContext("Isha", -8),
            data.appOpeningPrayerContext(Instant.parse("2026-12-07T17:03:00Z")),
        )
    }

    @Test
    fun appOpeningMessagesUseEveryVariantWithoutRepeating() {
        val categories = mapOf(
            AppCategory.DEEN to 4,
            AppCategory.DUNYA_NECESSARY to 5,
            AppCategory.DUNYA_OPTIONAL to 5,
            AppCategory.FITNAH_RISK to 4,
        )
        categories.forEach { (category, expectedCount) ->
            val random = kotlin.random.Random(19)
            var previous: Int? = null
            val variants = buildSet {
                repeat(50) {
                    val next = nextAppOpeningMessageVariant(category, previous, random)
                    assertTrue(next != previous)
                    add(next)
                    previous = next
                }
            }
            assertEquals((0 until expectedCount).toSet(), variants)
        }
    }

    @Test
    fun appOpeningDayPartsCoverEveryHourInTheDay() {
        val expected = listOf(
            (0..4) to AppOpeningDayPart.EarlyHours,
            (5..10) to AppOpeningDayPart.Morning,
            (11..14) to AppOpeningDayPart.Midday,
            (15..17) to AppOpeningDayPart.LateAfternoon,
            (18..23) to AppOpeningDayPart.Night,
        )
        expected.forEach { (hours, dayPart) ->
            hours.forEach { hour -> assertEquals(dayPart, AppOpeningDayPart.forHour(hour)) }
        }
    }

    private fun salatData(vararg prayers: Pair<String, Int>): ActiveCalendarData {
        val date = LocalDate.of(2026, 12, 7)
        val schedule = SalatSchedule(
            provider = "test",
            referenceKey = "test",
            timezone = zone,
            year = date.year,
            coverage = AnnualCoverage(date, date, complete = false, dayCount = 1),
            checksum = "",
            revision = 1,
            prayerKeys = prayers.map { it.first },
            months = mapOf(YearMonth.from(date) to listOf(prayers.map { it.second })),
        )
        return ActiveCalendarData(
            location = jember.copy(timezone = zone.id),
            salat = mapOf(date.year to schedule),
        )
    }

    @Test
    fun refreshesAtTheSelectedInterval() {
        val distantPrayer = now.plusSeconds(3600)
        assertEquals(60_000L, nextHeroRefreshMillis(now, zone, PrayerCountdownInterval.OneMinute, distantPrayer))
        assertEquals(240_000L, nextHeroRefreshMillis(now, zone, PrayerCountdownInterval.FiveMinutes, distantPrayer))
        assertEquals(540_000L, nextHeroRefreshMillis(now, zone, PrayerCountdownInterval.TenMinutes, distantPrayer))
    }

    @Test
    fun refreshesAtPrayerStartEvenWithTenMinuteInterval() {
        assertEquals(
            180_000L,
            nextHeroRefreshMillis(now, zone, PrayerCountdownInterval.TenMinutes, now.plusSeconds(180)),
        )
    }

    @Test
    fun refreshesGregorianAndHijriDateAtLocalMidnight() {
        val beforeMidnight = Instant.parse("2026-12-07T16:58:00Z")
        assertEquals(
            120_000L,
            nextHeroRefreshMillis(beforeMidnight, zone, PrayerCountdownInterval.TenMinutes, null),
        )
    }

    @Test
    fun displaysCityAndProvinceOrFallsBackToCountry() {
        val locale = Locale.forLanguageTag("id")
        assertEquals("Jember, Jawa Timur", jember.heroLabel(locale))
        assertEquals("Indonesia", jember.copy(name = null).heroLabel(locale))
        assertEquals("Indonesia", jember.copy(method = LocationSetupMethod.Gps, name = jember.region).heroLabel(locale))
        assertEquals("Jember, Jawa Timur", jember.copy(name = "Jember, Jawa Timur").heroLabel(locale))
    }
}
