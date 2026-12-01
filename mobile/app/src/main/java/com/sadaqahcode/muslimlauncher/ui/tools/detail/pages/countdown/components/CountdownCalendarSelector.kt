package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
fun CountdownCalendarSelector(
    calendars: List<CountdownCalendar>,
    selectedCalendar: CountdownCalendar?,
    language: String,
    compact: Boolean,
    onSelect: (String) -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    val calendarLabel = tr(
        language = language,
        en = "Calendar",
        id = "Kalender",
        ar = "التقويم",
        ms = "Kalendar",
        ur = "کیلنڈر",
        hi = "कैलेंडर",
    )

    val selectCalendarLabel = tr(
        language = language,
        en = "Select calendar",
        id = "Pilih kalender",
        ar = "اختر التقويم",
        ms = "Pilih kalendar",
        ur = "کیلنڈر منتخب کریں",
        hi = "कैलेंडर चुनें",
    )

    val selectedName =
        selectedCalendar?.name ?: selectCalendarLabel

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(16.dp),
                emphasis = GlassEmphasis.Regular,
            )
            .clickable(
                enabled = calendars.isNotEmpty(),
                role = Role.Button,
                onClickLabel = selectCalendarLabel,
                onClick = {
                    expanded = true
                },
            )
            .heightIn(min = 48.dp)
            .padding(
                horizontal = 16.dp,
                vertical = if (compact) 8.dp else 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (compact) {
            Text(
                text = calendarLabel,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )

            Text(
                text = selectedName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        } else {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = calendarLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )

                Text(
                    text = selectedName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )

                selectedCalendar?.let { calendar ->
                    calendar.authority
                        ?.takeIf {
                            it.isNotBlank() &&
                                    it != calendar.name
                        }
                        ?.let { authority ->
                            Text(
                                text = authority,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                }
            }
        }

        Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
        )
    }

    if (expanded) {
        CountdownCalendarDialog(
            calendars = calendars,
            selectedCalendarId = selectedCalendar?.id,
            language = language,
            title = selectCalendarLabel,
            onSelect = { calendarId ->
                expanded = false
                onSelect(calendarId)
            },
            onDismiss = {
                expanded = false
            },
            colors = colors,
        )
    }
}

// ──────────────────────────────────────────────
// Calendar selection dialog
// ──────────────────────────────────────────────

@Composable
private fun CountdownCalendarDialog(
    calendars: List<CountdownCalendar>,
    selectedCalendarId: String?,
    language: String,
    title: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    colors: ColorScheme,
) {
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
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    modifier = Modifier.padding(
                        horizontal = 24.dp,
                        vertical = 8.dp,
                    ),
                )

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .selectableGroup(),
                ) {
                    calendars.forEachIndexed { index, calendar ->

                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    horizontal = 24.dp,
                                ),
                                color = colors.outlineVariant.copy(
                                    alpha = 0.5f,
                                ),
                            )
                        }

                        CountdownCalendarOption(
                            calendar = calendar,
                            selected = calendar.id == selectedCalendarId,
                            onClick = {
                                onSelect(calendar.id)
                            },
                            colors = colors,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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

// ──────────────────────────────────────────────
// Calendar option
// ──────────────────────────────────────────────

@Composable
private fun CountdownCalendarOption(
    calendar: CountdownCalendar,
    selected: Boolean,
    onClick: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .heightIn(min = 56.dp)
            .padding(
                horizontal = 24.dp,
                vertical = 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = calendar.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                color = if (selected) {
                    colors.primary
                } else {
                    colors.onSurface
                },
            )

            calendar.authority
                ?.takeIf {
                    it.isNotBlank() &&
                            it != calendar.name
                }
                ?.let { authority ->
                    Text(
                        text = authority,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
        }

        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.primary,
            )
        }
    }
}