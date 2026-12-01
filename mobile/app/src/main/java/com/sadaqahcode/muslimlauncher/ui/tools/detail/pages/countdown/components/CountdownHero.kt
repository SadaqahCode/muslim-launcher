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
import com.sadaqahcode.muslimlauncher.util.tr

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
                text = tr(
                    language = language,
                    en = "No upcoming events",
                    id = "Belum ada hari penting mendatang",
                    ar = "لا توجد مناسبات قادمة",
                    ms = "Tiada acara akan datang",
                    ur = "کوئی آنے والی مناسبت نہیں",
                    hi = "कोई आने वाला ख़ास दिन नहीं है",
                ),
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
            text = tr(
                language = language,
                en = "Next event",
                id = "Hari penting terdekat",
                ar = "المناسبة القادمة",
                ms = "Acara terdekat",
                ur = "اگلی مناسبت",
                hi = "अगला ख़ास दिन",
            ),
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
                tr(
                    language = language,
                    en = "Today",
                    id = "Hari ini",
                    ar = "اليوم",
                    ms = "Hari ini",
                    ur = "آج",
                    hi = "आज",
                )
            } else {
                tr(
                    language = language,
                    en = if (remaining == 1L) {
                        "day remaining"
                    } else {
                        "days remaining"
                    },
                    id = "hari lagi",
                    ar = "الأيام المتبقية",
                    ms = "hari lagi",
                    ur = "دن باقی",
                    hi = "दिन बाक़ी",
                )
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
                text = tr(
                    language = language,
                    en = "Event information",
                    id = "Informasi hari penting",
                    ar = "معلومات المناسبة",
                    ms = "Maklumat acara",
                    ur = "مناسبت کی معلومات",
                    hi = "ख़ास दिन की जानकारी",
                ),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
            )
        }
    }
}