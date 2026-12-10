package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown

import com.sadaqahcode.muslimlauncher.data.local.defaults.HijriMonthDefaults
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.util.normalizeLanguage
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.runtime.Composable
import androidx.annotation.StringRes
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

data class CountdownUiState(
    val calendars: List<CountdownCalendar> = emptyList(),
    val selectedCalendarId: String? = null,
    val detail: CountdownDetail? = null,
    val today: LocalDate? = null,

    val isCalendarsLoading: Boolean = true,
    val isDetailLoading: Boolean = false,
    val isRefreshing: Boolean = false,

    @StringRes val calendarsError: Int? = null,
    @StringRes val detailError: Int? = null,

    val isSettingsLoading: Boolean = true,
    val isPrefsLoading: Boolean = true,
) {
    val selectedCalendar: CountdownCalendar?
        get() = calendars.firstOrNull { it.id == selectedCalendarId }

    val events: List<CountdownEvent>
        get() = detail?.events.orEmpty()
            .filterNot { it.event == "dhul-hijjah-start" }

    val isLoading: Boolean
        get() = isSettingsLoading || isPrefsLoading ||
                isCalendarsLoading || isDetailLoading

    val isEmpty: Boolean
        get() = !isLoading && detail != null && events.isEmpty()

    // Events

    val todayEvents: List<CountdownEvent>
        get() {
            val date = today ?: return emptyList()
            return events.filter { it.date == date }
        }

    val upcomingEvents: List<CountdownEvent>
        get() {
            val date = today ?: return emptyList()
            return events.filter { !it.date.isBefore(date) }
                .sortedBy { it.date }
        }

    val nextEvent: CountdownEvent?
        get() = upcomingEvents.firstOrNull()

    val remainingUpcomingEvents: List<CountdownEvent>
        get() = upcomingEvents.drop(1)

    val pastEvents: List<CountdownEvent>
        get() {
            val date = today ?: return emptyList()
            return events.filter { it.date.isBefore(date) }
                .sortedByDescending { it.date }
        }

    // Countdown

    fun daysRemaining(event: CountdownEvent): Long? {
        val date = today ?: return null
        return ChronoUnit.DAYS.between(date, event.date)
    }

    val nextEventDaysRemaining: Long?
        get() = nextEvent?.let { daysRemaining(it) }

    // Localized date presentation

    fun hijriMonthName(event: CountdownEvent, language: String): String? =
        HijriMonthDefaults.getName(event.hijriMonth, language)

    @Composable
    fun hijriDateText(event: CountdownEvent, language: String): String? {
        val month = hijriMonthName(event, language) ?: return null
        val day = numberText(event.hijriDay.toLong(), language)
        val year = numberText(event.hijriYear.toLong(), language)
        val era = stringResource(R.string.countdown_ah)
        return "$day $month $year $era"
    }

    fun gregorianDateText(event: CountdownEvent, language: String): String =
        event.date.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                .withLocale(locale(language))
                .withDecimalStyle(DecimalStyle.of(locale(language))),
        )

    fun gregorianMonthName(event: CountdownEvent, language: String): String =
        event.date.format(DateTimeFormatter.ofPattern("MMM", locale(language)))

    fun numberText(value: Long, language: String): String =
        NumberFormat.getIntegerInstance(locale(language)).apply {
            isGroupingUsed = false
        }.format(value)

    private fun locale(language: String): Locale =
        Locale.forLanguageTag(
            language.normalizeLanguage().takeIf {
                it in setOf("en", "id", "ar", "ms", "ur", "hi")
            } ?: "en",
        )
}
