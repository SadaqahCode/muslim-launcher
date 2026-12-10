package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.text.BidiFormatter
import androidx.core.text.TextDirectionHeuristicsCompat
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDayPart
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDaySchedule
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import java.time.LocalTime

@Composable
internal fun AppOpeningDayPeriodSettings(
    settings: UserSettings,
    onChange: (AppOpeningDayPart, LocalTime) -> Unit,
    onReset: () -> Unit,
) {
    val schedule = settings.appOpeningDaySchedule
        ?: AppOpeningDaySchedule.defaultFor(settings.language)
    val locale = LocalResources.current.configuration.locales[0]
    val formatter = settings.clockFormat.formatter(locale)
    val bidi = BidiFormatter.getInstance(locale)
    var editing by rememberSaveable { mutableStateOf<AppOpeningDayPart?>(null) }

    SettingsGroup(title = stringResource(R.string.app_opening_day_period_heading)) {
        AppOpeningDayPart.entries.forEachIndexed { index, period ->
            if (index > 0) RowDivider()
            val start = schedule.start(period).format(formatter)
            val end = schedule.end(period).format(formatter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { editing = period }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RowText(
                    title = dayPeriodLabel(period),
                    hint = bidi.unicodeWrap("$start–$end", TextDirectionHeuristicsCompat.LTR),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        RowDivider()
        TextButton(
            onClick = onReset,
            enabled = settings.appOpeningDaySchedule != null,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(stringResource(R.string.app_opening_reset))
        }
    }

    editing?.let { period ->
        DayPeriodTimePicker(
            period = period,
            schedule = schedule,
            is24Hour = settings.clockFormat == ClockFormat.TwentyFourHour,
            onDismiss = { editing = null },
            onSave = { time ->
                onChange(period, time)
                editing = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayPeriodTimePicker(
    period: AppOpeningDayPart,
    schedule: AppOpeningDaySchedule,
    is24Hour: Boolean,
    onDismiss: () -> Unit,
    onSave: (LocalTime) -> Unit,
) {
    val start = schedule.start(period)
    val picker = rememberTimePickerState(start.hour, start.minute, is24Hour)
    val selected = LocalTime.of(picker.hour, picker.minute)
    val isValid = schedule.withStart(period, selected) != null

    ScrimDialog(onDismiss = onDismiss, maxWidth = 580.dp) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(dayPeriodLabel(period), style = MaterialTheme.typography.titleLarge)
                TimePicker(state = picker)

                if (!isValid) {
                    Text(
                        text = stringResource(R.string.app_opening_day_period_invalid),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.settings_cancel))
                    }
                    TextButton(onClick = { onSave(selected) }, enabled = isValid) {
                        Text(stringResource(R.string.app_opening_day_period_save))
                    }
                }
            }
        }
    }
}

@Composable
private fun dayPeriodLabel(period: AppOpeningDayPart): String = stringResource(
    when (period) {
        AppOpeningDayPart.EarlyHours -> R.string.app_opening_day_period_early_hours
        AppOpeningDayPart.Morning -> R.string.app_opening_day_period_morning
        AppOpeningDayPart.Midday -> R.string.app_opening_day_period_midday
        AppOpeningDayPart.LateAfternoon -> R.string.app_opening_day_period_late_afternoon
        AppOpeningDayPart.Night -> R.string.app_opening_day_period_night
    },
)
