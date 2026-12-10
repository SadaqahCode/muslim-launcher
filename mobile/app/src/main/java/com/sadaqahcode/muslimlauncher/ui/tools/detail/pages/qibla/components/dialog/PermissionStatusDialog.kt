package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.LocationPrecision
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.LocationProblem
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.PermissionState
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
fun PermissionStatusDialog(
    language: String,
    gpsEnabled: Boolean,
    permission: PermissionState,
    precision: LocationPrecision,
    locationProblem: LocationProblem,
    onRequestCoarse: () -> Unit,
    onRequestFine: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    defaultScheme: ColorScheme,
) {
    val fine: PermissionState = when {
        permission != PermissionState.Granted -> permission
        precision == LocationPrecision.Fine   -> PermissionState.Granted
        else                                  -> PermissionState.NotGranted
    }

    val gpsOff         = !gpsEnabled
    val locationFailed = locationProblem == LocationProblem.Failed
    val allGood        = !gpsOff && !locationFailed &&
            permission == PermissionState.Granted &&
            fine   == PermissionState.Granted

    ScrimDialog(onDismiss = onDismiss, maxWidth = 400.dp) {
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
                    text = stringResource(R.string.qibla_location_permissions),
                    style = MaterialTheme.typography.titleLarge,
                    color = defaultScheme.onSurface,
                )
                Text(
                    text = if (allGood) {
                        stringResource(R.string.qibla_everything_is_ready_the_compass_can)
                    } else {
                        stringResource(R.string.qibla_qibla_needs_location_turned_on_and)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = defaultScheme.onSurfaceVariant,
                )

                /* 1. Location service — always shown, always tappable */
                if (gpsOff) {
                    StatusRow(
                        title = stringResource(R.string.qibla_location_is_off),
                        subtitle = stringResource(R.string.qibla_tap_to_turn_on),
                        leadingIcon = Icons.Outlined.LocationOff,
                        leadingTint = defaultScheme.error,
                        trailingIcon = Icons.Outlined.Warning,
                        trailingTint = defaultScheme.error,
                        onClick = onOpenLocationSettings,
                        defaultScheme = defaultScheme,
                    )
                } else {
                    StatusRow(
                        title = stringResource(R.string.qibla_location_is_on),
                        subtitle = stringResource(R.string.qibla_tap_to_open_settings),
                        leadingIcon = Icons.Outlined.LocationOn,
                        leadingTint = defaultScheme.primary,
                        trailingIcon = Icons.Outlined.CheckCircle,
                        trailingTint = defaultScheme.primary,
                        onClick = onOpenLocationSettings,
                        defaultScheme = defaultScheme,
                    )
                }

                /* 2. Approximate permission — always tappable */
                StatusRow(
                    title = stringResource(R.string.qibla_approximate_location),
                    subtitle = when (permission) {
                        PermissionState.Granted    ->
                            stringResource(R.string.qibla_granted_tap_for_settings)
                        PermissionState.NotGranted ->
                            stringResource(R.string.qibla_tap_to_request_permission)
                        PermissionState.Blocked    ->
                            stringResource(R.string.qibla_blocked_open_settings)
                    },
                    leadingIcon = Icons.Outlined.MyLocation,
                    leadingTint = defaultScheme.primary,
                    trailingIcon = permission.indicator(),
                    trailingTint = permission.indicatorTint(defaultScheme),
                    onClick = permission.action(onRequestCoarse, onOpenAppSettings),
                    defaultScheme = defaultScheme,
                )

                /* 3. Precise permission — always tappable */
                StatusRow(
                    title = stringResource(R.string.qibla_precise_location),
                    subtitle = when {
                        fine == PermissionState.Granted ->
                            stringResource(R.string.qibla_granted_tap_for_settings)
                        fine == PermissionState.Blocked ->
                            stringResource(R.string.qibla_blocked_open_settings)
                        permission != PermissionState.Granted ->
                            stringResource(R.string.qibla_needs_approximate_permission_first)
                        else ->
                            stringResource(R.string.qibla_tap_to_request_permission)
                    },
                    leadingIcon = Icons.Outlined.MyLocation,
                    leadingTint = when {
                        fine == PermissionState.Granted  -> defaultScheme.primary
                        fine == PermissionState.Blocked  -> defaultScheme.error
                        permission == PermissionState.Granted -> defaultScheme.primary
                        else                             -> defaultScheme.outline
                    },
                    trailingIcon = fine.indicator(),
                    trailingTint = fine.indicatorTint(defaultScheme),
                    onClick = when {
                        // Coarse not yet granted — nothing to request; open settings anyway.
                        permission != PermissionState.Granted -> onOpenAppSettings
                        else -> fine.action(onRequestFine, onOpenAppSettings)
                    },
                    defaultScheme = defaultScheme,
                )

                /* 4. Location lookup failed — retry */
                if (locationFailed) {
                    StatusRow(
                        title = stringResource(R.string.qibla_location_lookup_failed),
                        subtitle = stringResource(R.string.qibla_tap_to_try_again),
                        leadingIcon = Icons.Outlined.Warning,
                        leadingTint = defaultScheme.error,
                        trailingIcon = Icons.Outlined.Warning,
                        trailingTint = defaultScheme.error,
                        onClick = onRetry,
                        defaultScheme = defaultScheme,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.commons_close))
                    }
                    TextButton(onClick = onOpenAppSettings) {
                        Text(stringResource(R.string.qibla_app_settings))
                    }
                }
            }
        }
    }
}

/* ── Row primitive — always clickable ───────────────────────────── */

@Composable
private fun StatusRow(
    title: String,
    subtitle: String,
    leadingIcon: ImageVector,
    leadingTint: Color,
    trailingIcon: ImageVector,
    trailingTint: Color,
    onClick: () -> Unit,
    defaultScheme: ColorScheme,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = defaultScheme.surfaceVariant,
        contentColor = defaultScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingTint,
                modifier = Modifier.size(24.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = defaultScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = defaultScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = trailingTint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/* ── PermissionState helpers ─────────────────────────────────────── */

private fun PermissionState.indicator(): ImageVector = when (this) {
    PermissionState.Granted    -> Icons.Outlined.CheckCircle
    PermissionState.NotGranted -> Icons.Outlined.Cancel
    PermissionState.Blocked    -> Icons.Outlined.Lock
}

private fun PermissionState.indicatorTint(scheme: ColorScheme) = when (this) {
    PermissionState.Granted    -> scheme.primary
    PermissionState.NotGranted -> scheme.onSurfaceVariant
    PermissionState.Blocked    -> scheme.error
}

/**
 * Every state is tappable:
 *   Granted    → open app settings (inspect/revoke)
 *   NotGranted → request the permission
 *   Blocked    → open app settings
 */
private fun PermissionState.action(
    request: () -> Unit,
    openSettings: () -> Unit,
): () -> Unit = when (this) {
    PermissionState.Granted    -> openSettings
    PermissionState.NotGranted -> request
    PermissionState.Blocked    -> openSettings
}