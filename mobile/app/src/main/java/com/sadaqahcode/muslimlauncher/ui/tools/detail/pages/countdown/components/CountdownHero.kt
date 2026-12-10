package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.CountdownUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.countdownEventTitle
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.countdownEventStatusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
fun CountdownHero(
    state: CountdownUiState,
    language: String,
    compact: Boolean,
    onEventClick: (CountdownEvent) -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val event = state.nextEvent
    val remaining = state.nextEventDaysRemaining

    if (event == null || remaining == null) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(
                    vertical = if (compact) 16.dp else 40.dp,
                    horizontal = 8.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.countdown_no_upcoming_events),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 8.dp,
                vertical = if (compact) 4.dp else 24.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 4.dp else 8.dp,
        ),
    ) {
        Text(
            text = stringResource(R.string.countdown_next_event),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Text(
            text = countdownEventTitle(
                event = event,
                language = language,
            ),
            style = if (compact) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineMedium
            },
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )

        Text(
            text = state.numberText(
                value = remaining,
                language = language,
            ),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = if (compact) 64.sp else 104.sp,
                lineHeight = if (compact) 72.sp else 116.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2).sp,
            ),
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )

        Text(
            text = if (remaining == 0L) {
                stringResource(R.string.countdown_today)
            } else {
                pluralStringResource(R.plurals.countdown_days_remaining, remaining.toInt())
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Column(
            modifier = Modifier.padding(
                top = if (compact) 4.dp else 12.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = state.gregorianDateText(
                    event = event,
                    language = language,
                ),
                style = if (compact) {
                    MaterialTheme.typography.bodyMedium
                } else {
                    MaterialTheme.typography.titleMedium
                },
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )

            state.hijriDateText(
                event = event,
                language = language,
            )?.let { hijriDate ->
                Text(
                    text = hijriDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                text = countdownEventStatusLabel(
                    status = event.status,
                    language = language,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        TextButton(
            onClick = {
                onEventClick(event)
            },
        ) {
            Text(
                text = stringResource(R.string.countdown_event_information),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
            )
        }
    }
}