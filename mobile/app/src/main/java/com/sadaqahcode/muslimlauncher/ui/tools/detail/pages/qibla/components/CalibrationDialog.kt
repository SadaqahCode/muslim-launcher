package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.SensorStatus
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R


@Composable
internal fun CalibrationDialog(
    language: String,
    sensor: SensorStatus,
    onDismiss: () -> Unit,
    defaultScheme: ColorScheme,
) {
    val unavailable = sensor == SensorStatus.Unavailable

    ScrimDialog(
        onDismiss = onDismiss,
        maxWidth = 340.dp,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = defaultScheme.surface,
            contentColor = defaultScheme.onSurface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (unavailable) {
                        stringResource(R.string.qibla_compass_not_available)
                    } else {
                        stringResource(R.string.qibla_calibrate_your_compass)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = defaultScheme.onSurface,
                )

                if (unavailable) {
                    Text(
                        text = stringResource(R.string.qibla_no_compass_reading_from_this_phone),
                        style = MaterialTheme.typography.bodyMedium,
                        color = defaultScheme.onSurfaceVariant,
                    )
                } else {
                    FigureEightDemo(scheme = defaultScheme)
                    Text(
                        text = stringResource(R.string.qibla_1_keep_your_phone_away_from),
                        style = MaterialTheme.typography.bodyMedium,
                        color = defaultScheme.onSurfaceVariant,
                    )
                    Text(
                        text = when (sensor) {
                            SensorStatus.Checking -> stringResource(R.string.qibla_reading_the_sensor)
                            SensorStatus.NeedsCalibration -> stringResource(R.string.qibla_accuracy_is_still_low)
                            else -> stringResource(R.string.qibla_the_sensor_is_not_reporting_low)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = defaultScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.qibla_not_every_phone_has_a_compass),
                        style = MaterialTheme.typography.bodySmall,
                        color = defaultScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.qibla_got_it))
                    }
                }
            }
        }
    }
}