package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.CountdownUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.countdownEventTitle
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.countdownEventStatusLabel
import com.sadaqahcode.muslimlauncher.util.tr
import java.net.URI

@Composable
fun CountdownEventInfo(
    event: CountdownEvent,
    calendar: CountdownCalendar?,
    state: CountdownUiState,
    language: String,
    onDismiss: () -> Unit,
    colors: ColorScheme,
) {
    val uriHandler = LocalUriHandler.current

    var sourceError by remember(event.sourceUrl) {
        mutableStateOf(false)
    }

    val sourceUrl = remember(event.sourceUrl) {
        event.sourceUrl
            ?.takeIf { it.isNotBlank() }
            ?.takeIf { url ->
                runCatching {
                    val uri = URI(url)

                    val validScheme =
                        uri.scheme.equals(
                            "https",
                            ignoreCase = true,
                        ) || uri.scheme.equals(
                            "http",
                            ignoreCase = true,
                        )

                    validScheme &&
                            !uri.host.isNullOrBlank()
                }.getOrDefault(false)
            }
    }

    ScrimDialog(
        onDismiss = onDismiss,
        maxWidth = 480.dp,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(vertical = 16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surface,
            contentColor = colors.onSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {

                // ──────────────────────────────────────
                // Title
                // ──────────────────────────────────────

                Text(
                    text = countdownEventTitle(
                        event = event,
                        language = language,
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )

                // ──────────────────────────────────────
                // Scrollable content
                // ──────────────────────────────────────

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(
                            rememberScrollState(),
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Gregorian and Hijri dates

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = state.gregorianDateText(
                                event = event,
                                language = language,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )

                        state.hijriDateText(
                            event = event,
                            language = language,
                        )?.let { hijriDate ->
                            Text(
                                text = hijriDate,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    HorizontalDivider(
                        color = colors.outlineVariant,
                    )

                    // Calendar

                    calendar?.let {
                        CountdownInfoField(
                            label = tr(
                                language = language,
                                en = "Calendar",
                                id = "Kalender",
                                ar = "التقويم",
                                ms = "Kalendar",
                                ur = "کیلنڈر",
                                hi = "कैलेंडर",
                            ),
                            value = it.name,
                            colors = colors,
                        )

                        it.authority
                            ?.takeIf { authority ->
                                authority.isNotBlank() &&
                                        authority != it.name
                            }
                            ?.let { authority ->
                                CountdownInfoField(
                                    label = tr(
                                        language = language,
                                        en = "Authority",
                                        id = "Otoritas",
                                        ar = "الجهة المسؤولة",
                                        ms = "Pihak berkuasa",
                                        ur = "متعلقہ ادارہ",
                                        hi = "संबंधित संस्था",
                                    ),
                                    value = authority,
                                    colors = colors,
                                )
                            }
                    }

                    // Event status

                    CountdownInfoField(
                        label = tr(
                            language = language,
                            en = "Status",
                            id = "Status",
                            ar = "الحالة",
                            ms = "Status",
                            ur = "حیثیت",
                            hi = "स्थिति",
                        ),
                        value = countdownEventStatusLabel(
                            status = event.status,
                            language = language,
                        ),
                        colors = colors,
                    )

                    // Notes supplied by the API

                    event.notes
                        ?.takeIf { it.isNotBlank() }
                        ?.let { notes ->
                            CountdownInfoField(
                                label = tr(
                                    language = language,
                                    en = "Notes",
                                    id = "Catatan",
                                    ar = "ملاحظات",
                                    ms = "Catatan",
                                    ur = "نوٹس",
                                    hi = "टिप्पणी",
                                ),
                                value = notes,
                                colors = colors,
                            )
                        }

                    // Source supplied by the API

                    if (sourceUrl != null) {
                        TextButton(
                            onClick = {
                                sourceError = false

                                try {
                                    uriHandler.openUri(sourceUrl)
                                } catch (_: Exception) {
                                    sourceError = true
                                }
                            },
                        ) {
                            Text(
                                text = tr(
                                    language = language,
                                    en = "View source",
                                    id = "Lihat sumber",
                                    ar = "عرض المصدر",
                                    ms = "Lihat sumber",
                                    ur = "ماخذ دیکھیں",
                                    hi = "स्रोत देखें",
                                ),
                                color = colors.primary,
                            )
                        }
                    }

                    if (sourceError) {
                        Text(
                            text = tr(
                                language = language,
                                en = "Unable to open source",
                                id = "Tidak dapat membuka sumber",
                                ar = "تعذر فتح المصدر",
                                ms = "Sumber tidak dapat dibuka",
                                ur = "ماخذ نہیں کھل سکا",
                                hi = "स्रोत नहीं खुल सका",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                        )
                    }
                }

                // ──────────────────────────────────────
                // Actions
                // ──────────────────────────────────────

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = tr(
                                language = language,
                                en = "Close",
                                id = "Tutup",
                                ar = "إغلاق",
                                ms = "Tutup",
                                ur = "بند کریں",
                                hi = "बंद करें",
                            ),
                            color = colors.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownInfoField(
    label: String,
    value: String,
    colors: ColorScheme,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                textDirection = TextDirection.Content,
            ),
            color = colors.onSurface,
        )
    }
}