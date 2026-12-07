package com.sadaqahcode.muslimlauncher.domain.model.calendar

import java.time.LocalDate

data class HijriPatchSet(
    val countryCode: String,
    val provider: String,
    val calendarMethod: String,
    val year: Int,
    val patches: List<HijriPatch>,
    val checksum: String,
)

data class HijriPatch(
    val calendarId: String,
    val eventId: String,
    val hijriYear: Int,
    val hijriMonth: Int,
    val gregorianStart: LocalDate,
    val status: String,
    val sourceUrl: String?,
    val updatedAt: String?,
)
