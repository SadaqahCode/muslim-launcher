package com.sadaqahcode.muslimlauncher.ui.home

import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import com.sadaqahcode.muslimlauncher.domain.model.PrayerCountdownInterval
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHeroDisplay
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarChoice
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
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
