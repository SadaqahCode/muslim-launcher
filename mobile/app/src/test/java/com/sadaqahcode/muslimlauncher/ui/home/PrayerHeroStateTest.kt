package com.sadaqahcode.muslimlauncher.ui.home

import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningMessageStyle
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.HeroPrayer
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHighlightDuration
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
    fun subuhStaysHighlightedAtFiveWithoutSunriseData() {
        val start = Instant.parse("2026-12-06T21:00:00Z")
        val data = salatData("Fajr" to -180, "Dhuhr" to 300)

        assertNull(data.toHeroState(start.minusSeconds(1), "id", PrayerHeroDisplay.Clean).recentlyStartedPrayer)
        assertEquals(
            RecentlyStartedPrayer("Fajr", "04:00", 60, start.plusSeconds(61 * 60)),
            data.toHeroState(start.plusSeconds(3600), "id", PrayerHeroDisplay.Clean).recentlyStartedPrayer,
        )
        val expired = data.toHeroState(start.plusSeconds(61 * 60), "id", PrayerHeroDisplay.Clean)
        assertNull(expired.recentlyStartedPrayer)
        assertEquals("Dhuhr", expired.nextPrayerName)
    }

    @Test
    fun sunriseEndsSubuhHighlightEvenWithALongerPreference() {
        val sunrise = Instant.parse("2026-12-06T22:30:00Z")
        val data = salatData("Fajr" to -180, "Sunrise" to -90, "Dhuhr" to 300)
        val durations = mapOf(HeroPrayer.Fajr to PrayerHighlightDuration.OneHundredTwentyMinutes)

        val active = data.toHeroState(
            sunrise.minusSeconds(1), "id", PrayerHeroDisplay.Clean, highlightDurations = durations,
        )
        assertEquals(sunrise, active.recentlyStartedPrayer?.showUntil)
        val expired = data.toHeroState(
            sunrise, "id", PrayerHeroDisplay.Clean, highlightDurations = durations,
        )
        assertNull(expired.recentlyStartedPrayer)
        assertEquals("Dhuhr", expired.nextPrayerName)
    }

    @Test
    fun highlightUsesThePreferenceForThePrayerThatStarted() {
        val start = Instant.parse("2026-12-07T08:00:00Z")
        val data = salatData("Asr" to 480, "Maghrib" to 660)
        val durations = mapOf(
            HeroPrayer.Asr to PrayerHighlightDuration.FifteenMinutes,
            HeroPrayer.Maghrib to PrayerHighlightDuration.NinetyMinutes,
        )
        val active = data.toHeroState(
            start.plusSeconds(15 * 60), "id", PrayerHeroDisplay.Clean, highlightDurations = durations,
        )
        assertEquals(15L, active.recentlyStartedPrayer?.minutesElapsed)
        val expired = data.toHeroState(
            start.plusSeconds(16 * 60), "id", PrayerHeroDisplay.Clean, highlightDurations = durations,
        )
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
    fun anotherPrayerStartingWithinTheHighlightDurationTakesOver() {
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
    fun refreshesAtTheHighlightBoundaryWithoutAnUpcomingPrayer() {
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
    fun casualMessagesOccasionallyInterruptOtherStyles() {
        val preferences = listOf(AppOpeningMessageStyle.Brief, AppOpeningMessageStyle.Islamic)
        for (preferred in preferences) {
            val mix = AppOpeningMessageStyleMix(kotlin.random.Random(19))
            val casualPositions = List(100) { mix.next(preferred) }
                .mapIndexedNotNull { index, style ->
                    assertTrue(style == preferred || style == AppOpeningMessageStyle.Casual)
                    index.takeIf { style == AppOpeningMessageStyle.Casual }
                }
            assertTrue(casualPositions.first() in 8..9)
            assertTrue(casualPositions.zipWithNext().all { (first, next) -> next - first in 9..10 })
        }
    }

    @Test
    fun casualPreferenceAlwaysUsesCasualMessages() {
        val mix = AppOpeningMessageStyleMix(kotlin.random.Random(19))
        repeat(30) {
            assertEquals(AppOpeningMessageStyle.Casual, mix.next(AppOpeningMessageStyle.Casual))
        }
    }

    @Test
    fun appOpeningMessagesUseEveryVariantOncePerCycle() {
        for (count in listOf(20, 30)) {
            val rotation = AppOpeningMessageRotation(kotlin.random.Random(19))
            val variants = List(count * 5) { rotation.next(count) }

            variants.chunked(count).forEach { cycle ->
                assertEquals((0 until count).toSet(), cycle.toSet())
            }
            assertTrue(variants.zipWithNext().all { (first, next) -> first != next })
        }
    }

    @Test
    fun appOpeningMessageRotationUsesNewRangeWhenMessageCountChanges() {
        val rotation = AppOpeningMessageRotation(kotlin.random.Random(19))
        rotation.next(30)

        assertEquals((0 until 20).toSet(), List(20) { rotation.next(20) }.toSet())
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
