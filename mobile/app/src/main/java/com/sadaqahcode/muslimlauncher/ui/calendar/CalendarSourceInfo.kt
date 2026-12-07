package com.sadaqahcode.muslimlauncher.ui.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId

data class CalendarSourceInfo(
    val authority: String,
    val method: String? = null,
    val prayerZone: String? = null,
)

internal val ActiveCalendarData.calendarZone: ZoneId
    get() = location?.timezone?.let {
        try {
            ZoneId.of(it)
        } catch (_: DateTimeException) {
            null
        }
    } ?: ZoneId.systemDefault()

internal fun ActiveCalendarData.salatSourceOn(date: LocalDate): CalendarSourceInfo? {
    val schedule = salat[date.year]?.takeIf { it.timesOn(date)?.isNotEmpty() == true } ?: return null
    val choice = salatChoice?.takeIf { it.provider == schedule.provider }
    val method = choice?.methodName ?: schedule.calculationMethod?.takeUnless {
        it.isBlank() || it.equals("default", ignoreCase = true)
    }
    val prayerZone = schedule.referenceKey.takeIf { schedule.provider == "jakim" && it.startsWith("jakim:") }
        ?.removePrefix("jakim:")?.takeIf { JAKIM_ZONE.matches(it) }
    return CalendarSourceInfo(choice?.name ?: schedule.provider, method, prayerZone)
}

internal fun ActiveCalendarData.hijriSourceOn(date: LocalDate): CalendarSourceInfo? {
    val calendar = hijri[date.year] ?: return null
    if (calendar.dateOn(date, patches[calendar.calendarMethod].orEmpty()) == null) return null
    val choice = hijriChoice?.takeIf { it.provider == calendar.provider }
    return CalendarSourceInfo(choice?.name ?: calendar.provider, choice?.methodName ?: calendar.calendarMethod)
}

@Composable
internal fun CalendarSourceInfo.localizedLabel(): String {
    val zone = prayerZone?.let { stringResource(R.string.prayer_hero_prayer_zone, it) }
    val details = listOfNotNull(authority, method, zone).distinct().joinToString(" · ")
    return stringResource(R.string.prayer_hero_source, details)
}

private val JAKIM_ZONE = Regex("[A-Z]{3}[0-9]{2}")
