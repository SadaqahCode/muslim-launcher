package com.sadaqahcode.muslimlauncher.domain.model

import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.util.Locale

enum class ClockFormat(private val pattern: String) {
    TwentyFourHour("HH:mm"),
    TwelveHour("h:mm a");

    fun formatter(locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern(pattern, locale).withDecimalStyle(DecimalStyle.of(locale))
}
