package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown

import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEventType
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEventStatus
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.runtime.Composable

// ──────────────────────────────────────────────
// Event title
// ──────────────────────────────────────────────

@Composable
fun countdownEventTitle(
    event: CountdownEvent,
    language: String,
): String = when (event.type) {

    CountdownEventType.EidAlFitr -> stringResource(R.string.countdown_eid_al_fitr)

    CountdownEventType.EidAlAdha -> stringResource(R.string.countdown_eid_al_adha)

    CountdownEventType.HijriNewYear -> stringResource(R.string.countdown_hijri_new_year)

    CountdownEventType.RamadanStart -> stringResource(R.string.countdown_start_of_ramadan)

    CountdownEventType.DayOfArafah -> stringResource(R.string.countdown_day_of_arafah)

    CountdownEventType.Ashura -> stringResource(R.string.countdown_day_of_ashura)

    CountdownEventType.Unknown -> event.event
}

// ──────────────────────────────────────────────
// Event status
// ──────────────────────────────────────────────

@Composable
fun countdownEventStatusLabel(
    status: CountdownEventStatus,
    language: String,
): String = when (status) {

    CountdownEventStatus.Confirmed -> stringResource(R.string.countdown_confirmed)

    CountdownEventStatus.Scheduled -> stringResource(R.string.countdown_scheduled)

    CountdownEventStatus.Estimated -> stringResource(R.string.countdown_estimated)

    CountdownEventStatus.Unknown -> stringResource(R.string.countdown_unknown)
}