package com.sadaqahcode.muslimlauncher.domain.model.tools.countdown

import java.time.LocalDate

data class CountdownEvent(
    val event: String,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val date: LocalDate,
    val status: CountdownEventStatus,
    val sourceUrl: String?,
    val notes: String?,
    val updatedAt: String?,
) {

    val type: CountdownEventType
        get() = CountdownEventType.fromKey(event)

    val id: String
        get() = "$event:$hijriYear:$hijriMonth:$hijriDay"

    val isConfirmed: Boolean
        get() = status == CountdownEventStatus.Confirmed

    val isScheduled: Boolean
        get() = status == CountdownEventStatus.Scheduled

    val isEstimated: Boolean
        get() = status == CountdownEventStatus.Estimated
}