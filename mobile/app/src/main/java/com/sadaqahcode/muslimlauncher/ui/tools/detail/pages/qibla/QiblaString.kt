package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla

import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components.CompassLabels
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringArrayResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.runtime.Composable

@Composable
fun statusText(state: QiblaUiState, language: String): String = when {
    state.location == null -> stringResource(R.string.qibla_set_your_location_first)
    state.atKaaba -> stringResource(R.string.qibla_you_are_right_next_to_the)
    state.qiblaBearing == null -> stringResource(R.string.qibla_working_out_the_direction)
    state.sensor == SensorStatus.Unavailable -> stringResource(R.string.qibla_missing_compass_bearing, state.qiblaBearing.toInt())
    state.sensor == SensorStatus.Checking -> stringResource(R.string.qibla_reading_the_sensor)
    !state.flat -> stringResource(R.string.qibla_hold_your_device_flat)
    state.aligned -> stringResource(R.string.qibla_facing_the_qibla)
    else -> stringResource(R.string.qibla_turn_your_device)
}

@Composable
fun compassLabels(): CompassLabels {
    val directions = stringArrayResource(R.array.qibla_compass_directions)
    return CompassLabels(directions[0], directions[2], directions[4], directions[6])
}

@Composable
fun compassName(degrees: Float): String =
    stringArrayResource(R.array.qibla_compass_directions)[QiblaCalculator.compassIndex(degrees)]
