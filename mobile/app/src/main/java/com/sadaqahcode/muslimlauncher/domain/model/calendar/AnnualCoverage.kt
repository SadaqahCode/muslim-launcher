package com.sadaqahcode.muslimlauncher.domain.model.calendar

import java.time.LocalDate

data class AnnualCoverage(
    val start: LocalDate,
    val end: LocalDate,
    val complete: Boolean,
    val dayCount: Int,
) {
    init {
        require(!end.isBefore(start)) { "Invalid annual coverage range" }
    }

    operator fun contains(date: LocalDate): Boolean = date in start..end
}
