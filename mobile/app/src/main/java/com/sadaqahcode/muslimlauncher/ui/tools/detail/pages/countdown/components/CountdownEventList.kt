package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.CountdownUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.countdownEventTitle
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.countdownEventStatusLabel
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
fun CountdownEventList(
    state: CountdownUiState,
    language: String,
    compact: Boolean,
    pastExpanded: Boolean,
    onTogglePast: () -> Unit,
    onEventClick: (CountdownEvent) -> Unit,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val upcoming = state.remainingUpcomingEvents
    val past = state.pastEvents

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 12.dp else 20.dp,
        ),
    ) {
        // ──────────────────────────────────────
        // Upcoming events
        // ──────────────────────────────────────

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = tr(
                    language = language,
                    en = "Upcoming events",
                    id = "Hari penting mendatang",
                    ar = "المناسبات القادمة",
                    ms = "Acara akan datang",
                    ur = "آنے والی مناسبتیں",
                    hi = "आने वाले ख़ास दिन",
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = lcColors.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            if (upcoming.isEmpty()) {
                Text(
                    text = if (state.nextEvent == null) {
                        tr(
                            language = language,
                            en = "No upcoming events",
                            id = "Belum ada hari penting mendatang",
                            ar = "لا توجد مناسبات قادمة",
                            ms = "Tiada acara akan datang",
                            ur = "کوئی آنے والی مناسبت نہیں",
                            hi = "कोई आने वाला ख़ास दिन नहीं है",
                        )
                    } else {
                        tr(
                            language = language,
                            en = "No other upcoming events",
                            id = "Belum ada hari penting lainnya",
                            ar = "لا توجد مناسبات قادمة أخرى",
                            ms = "Tiada acara lain yang akan datang",
                            ur = "کوئی اور آنے والی مناسبت نہیں",
                            hi = "कोई और आने वाला ख़ास दिन नहीं है",
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = lcColors.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = 4.dp,
                        vertical = 8.dp,
                    ),
                )
            } else {
                CountdownEventGroup(
                    events = upcoming,
                    state = state,
                    language = language,
                    compact = compact,
                    showCountdown = true,
                    onEventClick = onEventClick,
                    colors = defaultColors,
                )
            }
        }

        // ──────────────────────────────────────
        // Past events
        // ──────────────────────────────────────

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(
                        enabled = past.isNotEmpty(),
                        role = Role.Button,
                        onClick = onTogglePast,
                    )
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = tr(
                        language = language,
                        en = "Past events",
                        id = "Hari penting sebelumnya",
                        ar = "المناسبات السابقة",
                        ms = "Acara yang lalu",
                        ur = "گزشتہ مناسبتیں",
                        hi = "गुज़रे हुए ख़ास दिन",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = lcColors.onSurface,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = state.numberText(
                        value = past.size.toLong(),
                        language = language,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = lcColors.onSurfaceVariant,
                )

                if (past.isNotEmpty()) {
                    Icon(
                        imageVector = if (pastExpanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = if (pastExpanded) {
                            tr(
                                language = language,
                                en = "Hide past events",
                                id = "Sembunyikan hari penting sebelumnya",
                                ar = "إخفاء المناسبات السابقة",
                                ms = "Sembunyikan acara yang lalu",
                                ur = "گزشتہ مناسبتیں چھپائیں",
                                hi = "गुज़रे हुए ख़ास दिन छिपाएँ",
                            )
                        } else {
                            tr(
                                language = language,
                                en = "Show past events",
                                id = "Tampilkan hari penting sebelumnya",
                                ar = "عرض المناسبات السابقة",
                                ms = "Paparkan acara yang lalu",
                                ur = "گزشتہ مناسبتیں دکھائیں",
                                hi = "गुज़रे हुए ख़ास दिन दिखाएँ",
                            )
                        },
                        tint = lcColors.onSurfaceVariant,
                    )
                }
            }

            if (pastExpanded && past.isNotEmpty()) {
                CountdownEventGroup(
                    events = past,
                    state = state,
                    language = language,
                    compact = compact,
                    showCountdown = false,
                    onEventClick = onEventClick,
                    colors = defaultColors,
                )
            }
        }

        // ──────────────────────────────────────
        // Calendar notice
        // ──────────────────────────────────────

        Text(
            text = tr(
                language = language,
                en = "Dates follow the selected calendar. Unconfirmed dates may change.",
                id = "Tanggal mengikuti kalender yang dipilih. Tanggal yang belum ditetapkan dapat berubah.",
                ar = "تتبع التواريخ التقويم المحدد، وقد تتغير التواريخ غير المؤكدة.",
                ms = "Tarikh mengikut kalendar yang dipilih. Tarikh yang belum disahkan mungkin berubah.",
                ur = "تاریخیں منتخب کردہ کیلنڈر کے مطابق ہیں۔ غیر تصدیق شدہ تاریخیں بدل سکتی ہیں۔",
                hi = "तारीख़ें चुने गए कैलेंडर के अनुसार हैं। जिन तारीख़ों की पुष्टि नहीं हुई है, वे बदल सकती हैं।",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = lcColors.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = 4.dp,
                vertical = 4.dp,
            ),
        )
    }
}

// ──────────────────────────────────────────────
// Grouped glass container
// ──────────────────────────────────────────────

@Composable
private fun CountdownEventGroup(
    events: List<CountdownEvent>,
    state: CountdownUiState,
    language: String,
    compact: Boolean,
    showCountdown: Boolean,
    onEventClick: (CountdownEvent) -> Unit,
    colors: ColorScheme,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(20.dp),
                emphasis = GlassEmphasis.Regular,
            ),
    ) {
        events.forEachIndexed { index, event ->

            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                    ),
                    color = colors.outlineVariant.copy(
                        alpha = 0.5f,
                    ),
                )
            }

            CountdownEventRow(
                event = event,
                state = state,
                language = language,
                compact = compact,
                showCountdown = showCountdown,
                onClick = {
                    onEventClick(event)
                },
                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Event row
// ──────────────────────────────────────────────

@Composable
private fun CountdownEventRow(
    event: CountdownEvent,
    state: CountdownUiState,
    language: String,
    compact: Boolean,
    showCountdown: Boolean,
    onClick: () -> Unit,
    colors: ColorScheme,
) {
    val remaining = if (showCountdown) {
        state.daysRemaining(event)
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 48.dp)
            .padding(
                horizontal = if (compact) 10.dp else 16.dp,
                vertical = if (compact) 10.dp else 16.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 12.dp,
        ),
    ) {
        // Gregorian date

        Column(
            modifier = Modifier.widthIn(
                min = if (compact) 32.dp else 42.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = state.gregorianMonthName(
                    event = event,
                    language = language,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Text(
                text = state.numberText(
                    value = event.date.dayOfMonth.toLong(),
                    language = language,
                ),
                style = if (compact) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )

            if (!showCountdown) {
                Text(
                    text = state.numberText(
                        value = event.date.year.toLong(),
                        language = language,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        VerticalDivider(
            modifier = Modifier.height(
                if (compact) 32.dp else 44.dp,
            ),
            color = colors.outlineVariant.copy(
                alpha = 0.5f,
            ),
        )

        // Event title, Hijri date and status

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = countdownEventTitle(
                    event = event,
                    language = language,
                ),
                style = if (compact) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleMedium
                },
                fontWeight = FontWeight.Medium,
                color = colors.onSurface,
            )

            state.hijriDateText(
                event = event,
                language = language,
            )?.let { hijriDate ->
                Text(
                    text = hijriDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Text(
                text = countdownEventStatusLabel(
                    status = event.status,
                    language = language,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }

        // Remaining days

        if (remaining != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = state.numberText(
                        value = remaining,
                        language = language,
                    ),
                    style = if (compact) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.headlineSmall
                    },
                    fontWeight = FontWeight.Medium,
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
                            en = if (remaining == 1L) "day" else "days",
                            id = "hari",
                            ar = "يوم",
                            ms = "hari",
                            ur = "دن",
                            hi = "दिन",
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}