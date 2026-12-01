package com.sadaqahcode.muslimlauncher.domain.model.tools.countdown

import java.time.LocalDate

data class CountdownDateRange(
    val startDate: LocalDate,
    val endDate: LocalDate,
) {

    init {
        require(!endDate.isBefore(startDate)) {
            "End date must not be before start date"
        }
    }

    operator fun contains(date: LocalDate): Boolean =
        !date.isBefore(startDate) &&
                !date.isAfter(endDate)
}