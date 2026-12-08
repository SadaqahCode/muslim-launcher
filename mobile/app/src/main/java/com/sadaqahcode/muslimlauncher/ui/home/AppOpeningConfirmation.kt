package com.sadaqahcode.muslimlauncher.ui.home

import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.ui.calendar.calendarZone
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

private val PRAYER_CONTEXT_WINDOW = Duration.ofMinutes(15)
private const val MILLIS_PER_MINUTE = 60_000L

internal data class AppOpeningConfirmation(
    val app: LauncherApp,
    val messageVariant: Int,
    val dayPart: AppOpeningDayPart,
    val prayer: AppOpeningPrayerContext?,
) {
    val openDelayMillis: Long
        get() = when (app.category) {
            AppCategory.DEEN, AppCategory.DUNYA_NECESSARY -> 500L
            AppCategory.DUNYA_OPTIONAL -> 1_000L
            AppCategory.FITNAH_RISK -> 1_500L
        }
}

internal data class AppOpeningPrayerContext(val prayer: String, val minutesUntilStart: Long)

internal enum class AppOpeningDayPart {
    EarlyHours,
    Morning,
    Midday,
    LateAfternoon,
    Night,
    ;

    companion object {
        fun forHour(hour: Int): AppOpeningDayPart = when {
            hour < 5 -> EarlyHours
            hour < 11 -> Morning
            hour < 15 -> Midday
            hour < 18 -> LateAfternoon
            else -> Night
        }
    }
}

internal fun nextAppOpeningMessageVariant(
    category: AppCategory,
    previous: Int?,
    random: Random = Random.Default,
): Int {
    val count = when (category) {
        AppCategory.DEEN, AppCategory.FITNAH_RISK -> 4
        AppCategory.DUNYA_NECESSARY, AppCategory.DUNYA_OPTIONAL -> 5
    }
    return (0 until count).filter { it != previous }.random(random)
}

internal fun ActiveCalendarData.appOpeningPrayerContext(now: Instant): AppOpeningPrayerContext? {
    if (location?.timezone == null || salatChoice == null) return null

    val date = now.atZone(calendarZone).toLocalDate()
    return sequenceOf(date.minusDays(1), date, date.plusDays(1))
        .flatMap { day -> salat[day.year]?.timesOn(day).orEmpty().asSequence() }
        .filter { it.key in heroPrayers }
        .map { (name, time) -> name to Duration.between(now, time.toInstant()) }
        .filter { (_, untilStart) -> untilStart.abs() <= PRAYER_CONTEXT_WINDOW }
        .minByOrNull { (_, untilStart) -> untilStart.abs() }
        ?.let { (name, untilStart) ->
            val minutes = if (untilStart > Duration.ZERO) {
                (untilStart.toMillis() + MILLIS_PER_MINUTE - 1)
                    .div(MILLIS_PER_MINUTE)
                    .coerceAtLeast(1)
            } else {
                untilStart.toMinutes()
            }
            AppOpeningPrayerContext(name, minutes)
        }
}
