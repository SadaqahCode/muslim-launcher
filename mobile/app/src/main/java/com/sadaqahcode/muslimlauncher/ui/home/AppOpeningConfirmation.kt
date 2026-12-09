package com.sadaqahcode.muslimlauncher.ui.home

import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.repository.ActiveCalendarData
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDayPart
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningMessageStyle
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.ui.calendar.calendarZone
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

private val PRAYER_CONTEXT_WINDOW = Duration.ofMinutes(15)
private const val MILLIS_PER_MINUTE = 60_000L

internal data class AppOpeningConfirmation(
    val app: LauncherApp,
    val messagesRes: Int,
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

internal fun AppCategory.openingMessagesRes(style: AppOpeningMessageStyle): Int = when (style) {
    AppOpeningMessageStyle.Brief -> when (this) {
        AppCategory.DEEN -> R.array.app_opening_messages_brief_deen
        AppCategory.DUNYA_NECESSARY -> R.array.app_opening_messages_brief_necessary
        AppCategory.DUNYA_OPTIONAL -> R.array.app_opening_messages_brief_optional
        AppCategory.FITNAH_RISK -> R.array.app_opening_messages_brief_fitnah
    }

    AppOpeningMessageStyle.Islamic -> when (this) {
        AppCategory.DEEN -> R.array.app_opening_messages_deen
        AppCategory.DUNYA_NECESSARY -> R.array.app_opening_messages_necessary
        AppCategory.DUNYA_OPTIONAL -> R.array.app_opening_messages_optional
        AppCategory.FITNAH_RISK -> R.array.app_opening_messages_fitnah
    }

    AppOpeningMessageStyle.Casual -> when (this) {
        AppCategory.DEEN -> R.array.app_opening_messages_casual_deen
        AppCategory.DUNYA_NECESSARY -> R.array.app_opening_messages_casual_necessary
        AppCategory.DUNYA_OPTIONAL -> R.array.app_opening_messages_casual_optional
        AppCategory.FITNAH_RISK -> R.array.app_opening_messages_casual_fitnah
    }
}

internal class AppOpeningMessageStyleMix(private val random: Random = Random.Default) {
    private var preferredMessagesRemaining = random.nextInt(8, 10)

    fun next(preferred: AppOpeningMessageStyle): AppOpeningMessageStyle {
        if (preferred == AppOpeningMessageStyle.Casual) return preferred
        if (preferredMessagesRemaining > 0) {
            preferredMessagesRemaining--
            return preferred
        }

        preferredMessagesRemaining = random.nextInt(8, 10)
        return AppOpeningMessageStyle.Casual
    }
}

internal class AppOpeningMessageRotation(private val random: Random = Random.Default) {
    private val remaining = ArrayDeque<Int>()
    private var previous: Int? = null
    private var messageCount = 0

    fun next(count: Int): Int {
        require(count > 0)
        if (remaining.isEmpty() || count != messageCount) {
            val shuffled = (0 until count).toMutableList()
            shuffled.shuffle(random)
            if (count > 1 && shuffled.first() == previous) {
                val swapIndex = random.nextInt(1, count)
                val first = shuffled[0]
                shuffled[0] = shuffled[swapIndex]
                shuffled[swapIndex] = first
            }
            remaining.clear()
            remaining.addAll(shuffled)
            messageCount = count
        }

        val next = remaining.removeFirst()
        previous = next
        return next
    }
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
