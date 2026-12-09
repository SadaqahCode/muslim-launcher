package com.sadaqahcode.muslimlauncher.ui.home

import com.sadaqahcode.muslimlauncher.data.local.defaults.HijriMonthDefaults
import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.HeroPrayer
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHighlightDuration
import com.sadaqahcode.muslimlauncher.domain.model.PrayerCountdownInterval
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHeroDisplay
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import com.sadaqahcode.muslimlauncher.ui.calendar.CalendarSourceInfo
import com.sadaqahcode.muslimlauncher.ui.calendar.calendarZone
import com.sadaqahcode.muslimlauncher.ui.calendar.hijriSourceOn
import com.sadaqahcode.muslimlauncher.ui.calendar.salatSourceOn
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

enum class HeroCalendarStatus { Loading, NeedsSetup, Ready, Unavailable }

data class RecentlyStartedPrayer(
    val name: String,
    val time: String,
    val minutesElapsed: Long,
    val showUntil: Instant,
)

data class PrayerHeroState(
    val hijriDate: String? = null,
    val gregorianDate: String = "",
    val nextPrayerName: String? = null,
    val nextPrayerTime: String = "",
    val minutesRemaining: Long? = null,
    val currentWindow: String = "",
    val prayerTimes: List<Pair<String, String>> = emptyList(),
    val locationName: String? = null,
    val salatSource: CalendarSourceInfo? = null,
    val hijriSource: CalendarSourceInfo? = null,
    val nextPrayerAt: Instant? = null,
    val salatStatus: HeroCalendarStatus = HeroCalendarStatus.Loading,
    val hijriStatus: HeroCalendarStatus = HeroCalendarStatus.Loading,
    val recentlyStartedPrayer: RecentlyStartedPrayer? = null,
)

private val heroPrayersByKey = HeroPrayer.entries.associateBy { it.key }
internal val heroPrayers = heroPrayersByKey.keys

internal fun ActiveCalendarData.toHeroState(
    now: Instant,
    language: String,
    display: PrayerHeroDisplay,
    refreshing: Set<CalendarKind> = emptySet(),
    clockFormat: ClockFormat = ClockFormat.TwentyFourHour,
    highlightDurations: Map<HeroPrayer, PrayerHighlightDuration> = emptyMap(),
): PrayerHeroState {
    val localDate = now.atZone(calendarZone).toLocalDate()
    val tomorrow = localDate.plusDays(1)
    val locale = Locale.forLanguageTag(language)
    val times = clockFormat.formatter(locale)
    val gregorian = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
    val todayPrayers = salat[localDate.year]?.timesOn(localDate).orEmpty().filterKeys { it in heroPrayers }
    val tomorrowPrayers = salat[tomorrow.year]?.timesOn(tomorrow).orEmpty().filterKeys { it in heroPrayers }
    val next = (todayPrayers.entries + tomorrowPrayers.entries)
        .filter { it.value.toInstant().isAfter(now) }
        .minByOrNull { it.value.toInstant() }
    val current = todayPrayers.entries.filter { !it.value.toInstant().isAfter(now) }
        .maxByOrNull { it.value.toInstant() }
    // A prayer just before midnight can remain in the hero after the date changes.
    val latestDate = if (current == null) localDate.minusDays(1) else localDate
    val latest = current ?: salat[latestDate.year]?.timesOn(latestDate).orEmpty().entries
        .filter { it.key in heroPrayers && !it.value.toInstant().isAfter(now) }
        .maxByOrNull { it.value.toInstant() }
    val recentlyStartedPrayer = latest?.let { prayer ->
        val startedAt = prayer.value.toInstant()
        val kind = heroPrayersByKey.getValue(prayer.key)
        val duration = highlightDurations[kind] ?: kind.defaultHighlightDuration
        // Keep the selected elapsed minute visible until the next minute begins.
        val durationEnd = startedAt.plusSeconds((duration.minutes + 1L) * 60)
        val sunrise = if (kind == HeroPrayer.Fajr) {
            salat[latestDate.year]?.timesOn(latestDate)?.get("Sunrise")?.toInstant()
                ?.takeIf { it.isAfter(startedAt) }
        } else {
            null
        }
        val showUntil = minOf(durationEnd, sunrise ?: durationEnd, next?.value?.toInstant() ?: durationEnd)
        if (now.isBefore(showUntil)) {
            RecentlyStartedPrayer(
                name = prayer.key,
                time = prayer.value.format(times),
                minutesElapsed = Duration.between(startedAt, now).toMinutes(),
                showUntil = showUntil,
            )
        } else {
            null
        }
    }
    val calendar = hijri[localDate.year]
    val hijriDate = calendar?.dateOn(localDate, patches[calendar.calendarMethod].orEmpty())?.let {
        val numbers = NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false }
        val month = HijriMonthDefaults.getName(it.month, language) ?: return@let null
        "${numbers.format(it.day)} $month ${numbers.format(it.year)}"
    }

    val nextPrayerAt = next?.value?.toInstant()
    val showSource = display == PrayerHeroDisplay.Detailed
    val salatSourceDate = when {
        recentlyStartedPrayer != null -> latestDate
        next != null && next in tomorrowPrayers.entries -> tomorrow
        else -> localDate
    }
    return PrayerHeroState(
        hijriDate = hijriDate,
        gregorianDate = localDate.format(gregorian),
        nextPrayerName = next?.key,
        nextPrayerTime = next?.value?.format(times).orEmpty(),
        minutesRemaining = nextPrayerAt?.let { (Duration.between(now, it).toMillis() + 59_999L) / 60_000L },
        currentWindow = current?.key.orEmpty(),
        prayerTimes = todayPrayers.map { (prayer, time) -> prayer to time.format(times) },
        locationName = location?.heroLabel(locale),
        salatSource = if (showSource) salatSourceOn(salatSourceDate) else null,
        hijriSource = if (showSource && hijriDate != null) hijriSourceOn(localDate) else null,
        nextPrayerAt = nextPrayerAt,
        recentlyStartedPrayer = recentlyStartedPrayer,
        salatStatus = heroCalendarStatus(
            ready = recentlyStartedPrayer != null || next != null,
            configured = salatChoice?.supports(localDate.year) == true,
            refreshing = CalendarKind.Salat in refreshing,
        ),
        hijriStatus = heroCalendarStatus(
            ready = hijriDate != null,
            configured = hijriChoice?.supports(localDate.year) == true,
            refreshing = CalendarKind.Hijri in refreshing,
        ),
    )
}

private fun heroCalendarStatus(ready: Boolean, configured: Boolean, refreshing: Boolean) = when {
    ready -> HeroCalendarStatus.Ready
    refreshing -> HeroCalendarStatus.Loading
    configured -> HeroCalendarStatus.Unavailable
    else -> HeroCalendarStatus.NeedsSetup
}

internal fun nextHeroRefreshMillis(
    now: Instant,
    zone: ZoneId,
    interval: PrayerCountdownInterval,
    nextPrayerAt: Instant?,
    recentPrayerUntil: Instant? = null,
): Long {
    val midnight = now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
    val midnightDelay = Duration.between(now, midnight).toMillis()
    val nextTransition = listOfNotNull(nextPrayerAt, recentPrayerUntil).minOrNull()
        ?: return midnightDelay.coerceAtLeast(1L)

    val intervalMillis = interval.minutes * 60_000L
    val intervalDelay = intervalMillis - Math.floorMod(now.toEpochMilli(), intervalMillis)
    val prayerDelay = Duration.between(now, nextTransition).toMillis()
    return minOf(intervalDelay, prayerDelay, midnightDelay).coerceAtLeast(1L)
}

internal fun LocationPreference.heroLabel(locale: Locale): String? {
    val region = region?.trim()?.takeIf { it.isNotEmpty() }
    val countryLabel = countryCode?.trim().orEmpty().takeIf { it.matches(ISO_REGION) }?.let {
        Locale.Builder().setRegion(it).build().getDisplayCountry(locale).takeUnless { name ->
            name.equals(it, ignoreCase = true)
        }
    } ?: countryName?.trim()?.takeIf { it.isNotEmpty() }
    val locality = name?.trim()?.takeIf { it.isNotEmpty() }?.takeUnless {
        method == LocationSetupMethod.Gps && (
            it.equals(region, ignoreCase = true) ||
                it.equals(countryName?.trim(), ignoreCase = true) ||
                it.equals(countryLabel, ignoreCase = true)
        )
    } ?: return countryLabel

    return if (region == null || locality.equals(region, ignoreCase = true) ||
        locality.substringAfterLast(',').trim().equals(region, ignoreCase = true)
    ) {
        locality
    } else {
        "$locality, $region"
    }
}

private val ISO_REGION = Regex("[A-Za-z]{2}")
