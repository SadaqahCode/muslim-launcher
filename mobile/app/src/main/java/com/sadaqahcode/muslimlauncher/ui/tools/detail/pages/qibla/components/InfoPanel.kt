package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.LocationOrigin
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.LocationProblem
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.PermissionState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.QiblaUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.SensorStatus
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.statusText
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
fun InfoPanel(
    state: QiblaUiState,
    language: String,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onShowCalibration: () -> Unit,
    lsScheme: ColorScheme,
    defaultScheme: ColorScheme,
    modifier: Modifier,
) {
    val distance = state.distanceKm

    Column(
        modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = statusText(state, language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = lsScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (distance != null && distance > 0) {
            Text(
                text = stringResource(R.string.qibla_distance_from_kaaba, NumberFormat.getIntegerInstance().format(distance)),
                style = MaterialTheme.typography.bodyMedium,
                color = lsScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        when (state.sensor) {
            SensorStatus.NeedsCalibration -> NoticeCard(
                text = stringResource(R.string.qibla_the_compass_is_not_accurate_tap),
                onClick = onShowCalibration,
                scheme = defaultScheme,
            )

            SensorStatus.Unavailable -> NoticeCard(
                text = stringResource(R.string.qibla_no_compass_reading_tap_for_details),
                onClick = onShowCalibration,
                scheme = defaultScheme,
            )

            SensorStatus.Checking, SensorStatus.Ok -> Unit
        }

        LocationCard(
            state = state,
            language = language,
            onRequestPermission = onRequestPermission,
            onOpenSettings = onOpenSettings,
            onRefresh = onRefresh,
            onEdit = onEdit,
            defaultScheme = defaultScheme,
        )
    }
}

@Composable
private fun NoticeCard(
    text: String,
    onClick: () -> Unit,
    scheme: ColorScheme,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = scheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    )
}

@Composable
private fun LocationCard(
    state: QiblaUiState,
    language: String,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    defaultScheme: ColorScheme,
) {
    val location = state.location

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (location != null) {
            val p = location.point
            Text(
                text = location.label ?: String.format(Locale.US, "%.4f°, %.4f°", p.lat, p.lon),
                style = MaterialTheme.typography.titleSmall,
                color = defaultScheme.onSurface,
            )
            val source = when (location.origin) {
                LocationOrigin.Device -> stringResource(R.string.qibla_from_your_device)
                LocationOrigin.Manual -> stringResource(R.string.qibla_entered_manually)
            }
            val timeFormatted = remember(location.savedAtMillis) {
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM)
                    .format(Date(location.savedAtMillis))
            }

            val label = remember(source, timeFormatted) {
                buildAnnotatedString {
                    append(source)
                    append(" · ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(timeFormatted)
                    }
                }
            }

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = defaultScheme.onSurfaceVariant,
            )

        } else {
            Text(
                text = stringResource(R.string.qibla_location_needed),
                style = MaterialTheme.typography.titleSmall,
                color = defaultScheme.onSurface,
            )
            Text(
                text = when {
                    state.locationBusy -> stringResource(R.string.qibla_finding_your_location)
                    state.permission == PermissionState.Blocked -> stringResource(R.string.qibla_location_permission_was_denied_enable_it)
                    state.permission == PermissionState.NotGranted -> stringResource(R.string.qibla_approximate_location_is_used_to_work)
                    else -> stringResource(R.string.qibla_could_not_get_your_location_try)
                },
                style = MaterialTheme.typography.bodySmall,
                color = defaultScheme.onSurfaceVariant,
            )
        }

        val problem = when (state.locationProblem) {
            LocationProblem.LocationOff ->
                stringResource(R.string.qibla_location_services_are_turned_off)

            LocationProblem.Failed ->
                stringResource(R.string.qibla_could_not_get_a_new_location)

            LocationProblem.None -> null
        }
        if (problem != null) {
            Text(
                text = problem,
                style = MaterialTheme.typography.bodySmall,
                color = defaultScheme.onSurfaceVariant,
            )
        }

        // ── buttons row ────────────────────────────────────────────────
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val primary = Modifier.weight(1f)
            when (state.permission) {
                PermissionState.Granted -> SmallButton(
                    label = when {
                        state.locationBusy -> stringResource(R.string.qibla_finding)
                        location != null -> stringResource(R.string.qibla_refresh)
                        else -> stringResource(R.string.qibla_try_again)
                    },
                    filled = true,
                    enabled = !state.locationBusy,
                    onClick = onRefresh,
                    scheme = defaultScheme,
                    modifier = primary,
                )

                PermissionState.NotGranted -> SmallButton(
                    label = stringResource(R.string.qibla_allow_location),
                    filled = true,
                    onClick = onRequestPermission,
                    scheme = defaultScheme,
                    modifier = primary,
                )

                PermissionState.Blocked -> SmallButton(
                    label = stringResource(R.string.qibla_open_settings),
                    filled = true,
                    onClick = onOpenSettings,
                    scheme = defaultScheme,
                    modifier = primary,
                )
            }
        }

        if (location != null && state.permission != PermissionState.Granted) {
            Text(
                text = stringResource(R.string.qibla_location_permission_is_off_your_saved),
                style = MaterialTheme.typography.bodySmall,
                color = defaultScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SmallButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    scheme: ColorScheme,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    // A disabled button uses the tonal style, so its text stays readable.
    val solid = filled && enabled
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(if (solid) scheme.onSurface else scheme.onSurface.copy(alpha = 0.08f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = when {
                !enabled -> scheme.onSurfaceVariant.copy(alpha = 0.6f)
                solid -> scheme.background
                else -> scheme.onSurface
            },
            maxLines = 1,
        )
    }
}