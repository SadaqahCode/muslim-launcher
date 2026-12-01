package com.sadaqahcode.muslimlauncher.domain.model.tools.countdown

data class CountdownDetail(
    val calendar: CountdownCalendar,
    val range: CountdownDateRange,
    val events: List<CountdownEvent>,
) {

    val isEmpty: Boolean
        get() = events.isEmpty()

    val totalCount: Int
        get() = events.size
}