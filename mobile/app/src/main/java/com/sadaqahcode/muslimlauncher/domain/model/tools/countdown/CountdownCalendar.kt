package com.sadaqahcode.muslimlauncher.domain.model.tools.countdown

import java.time.ZoneId

data class CountdownCalendar(
    val id: String,
    val name: String,
    val authority: String?,
    val countryCode: String?,
    val method: String,
    val website: String?,
    val defaultTimezone: ZoneId,
    val position: Int,
)