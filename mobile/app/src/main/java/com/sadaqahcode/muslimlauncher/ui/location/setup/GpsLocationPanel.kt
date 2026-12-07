package com.sadaqahcode.muslimlauncher.ui.location.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationDisabled
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import com.sadaqahcode.muslimlauncher.ui.theme.glass

@Composable
internal fun GpsSelection(
    state: LocationSetupUiState,
    textScale: AppTextSize,
    permissionBlocked: Boolean,
    onAction: () -> Unit,
    onRetryReverseLocation: () -> Unit,
    onSelectManual: () -> Unit,
) {
    val selection = state.selection?.takeIf { it.method == LocationSetupMethod.Gps }
    val issue = state.gpsIssue
    val enabled = !state.isSaving
    val chooseManual = GpsPanelAction(stringResource(R.string.location_setup_gps_choose_manual), onSelectManual)
    val refresh = GpsPanelAction(stringResource(R.string.location_setup_refresh_gps), onAction)

    when {
        state.isGpsLoading -> GpsPanel(
            title = stringResource(R.string.location_setup_finding_device),
            textScale = textScale,
            loading = true,
        )

        state.isReverseLocationLoading -> GpsPanel(
            title = stringResource(R.string.location_setup_resolving_place),
            textScale = textScale,
            loading = true,
        )

        issue != null -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val title = when (issue) {
                GpsLocationIssue.PermissionRequired -> R.string.location_setup_permission_title
                GpsLocationIssue.LocationDisabled -> R.string.location_setup_gps_disabled_title
                GpsLocationIssue.Unavailable -> R.string.location_setup_gps_error
            }
            val message = when (issue) {
                GpsLocationIssue.PermissionRequired -> {
                    if (permissionBlocked) R.string.location_setup_gps_permission_blocked
                    else R.string.location_setup_permission_rationale
                }
                GpsLocationIssue.LocationDisabled -> R.string.location_setup_location_disabled
                GpsLocationIssue.Unavailable -> R.string.location_setup_gps_unavailable_hint
            }
            val action = when (issue) {
                GpsLocationIssue.PermissionRequired -> {
                    if (permissionBlocked) R.string.location_setup_open_settings
                    else R.string.location_setup_allow_location
                }
                GpsLocationIssue.LocationDisabled -> R.string.location_setup_open_settings
                GpsLocationIssue.Unavailable -> R.string.location_setup_retry
            }
            val icon = when (issue) {
                GpsLocationIssue.PermissionRequired -> Icons.Outlined.MyLocation
                GpsLocationIssue.LocationDisabled -> Icons.Outlined.LocationDisabled
                GpsLocationIssue.Unavailable -> Icons.Outlined.LocationOff
            }
            GpsPanel(
                title = stringResource(title),
                description = stringResource(message),
                textScale = textScale,
                icon = icon,
                warning = issue != GpsLocationIssue.PermissionRequired,
                primaryAction = GpsPanelAction(stringResource(action), onAction),
                secondaryAction = chooseManual,
                enabled = enabled,
            )
            if (selection != null) {
                GpsResultPanel(selection, textScale)
            }
        }

        selection == null -> GpsPanel(
            title = stringResource(R.string.location_setup_gps_device_title),
            textScale = textScale,
            primaryAction = GpsPanelAction(stringResource(R.string.location_setup_gps_find_action), onAction),
            secondaryAction = chooseManual,
            enabled = enabled,
        )

        state.reverseLocationLoadFailed -> GpsPanel(
            title = stringResource(R.string.location_setup_gps_area_unavailable_title),
            description = stringResource(R.string.location_setup_reverse_error),
            detail = selection.coordinatesLabel(),
            textScale = textScale,
            icon = Icons.Outlined.LocationOff,
            warning = true,
            primaryAction = GpsPanelAction(stringResource(R.string.location_setup_retry), onRetryReverseLocation),
            secondaryAction = refresh,
            enabled = enabled,
        )

        selection.timezone == null -> GpsResultPanel(
            selection = selection,
            textScale = textScale,
            warning = stringResource(R.string.location_setup_missing_timezone),
            action = refresh,
            enabled = enabled,
        )

        else -> GpsResultPanel(
            selection = selection,
            textScale = textScale,
            action = refresh,
            enabled = enabled,
        )
    }
}

@Composable
private fun GpsResultPanel(
    selection: LocationPreference,
    textScale: AppTextSize,
    warning: String? = null,
    action: GpsPanelAction? = null,
    enabled: Boolean = true,
) {
    val area = listOfNotNull(selection.region, selection.countryName)
        .filter { it.isNotBlank() && it != selection.name }
        .distinct()
        .joinToString(", ")
        .takeIf { it.isNotBlank() }
    GpsPanel(
        title = selection.name ?: selection.coordinatesLabel(),
        description = area,
        detail = warning ?: selection.timezone,
        textScale = textScale,
        icon = Icons.Outlined.Place,
        warning = warning != null,
        secondaryAction = action,
        enabled = enabled,
    )
}

@Composable
private fun LocationPreference.coordinatesLabel(): String =
    stringResource(R.string.location_setup_coordinates, point.lat, point.lon)

private data class GpsPanelAction(val label: String, val onClick: () -> Unit)

@Composable
private fun GpsPanel(
    title: String,
    textScale: AppTextSize,
    description: String? = null,
    detail: String? = null,
    icon: ImageVector = Icons.Outlined.MyLocation,
    loading: Boolean = false,
    warning: Boolean = false,
    primaryAction: GpsPanelAction? = null,
    secondaryAction: GpsPanelAction? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .glass()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (warning) colors.tertiaryContainer else colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = colors.onPrimaryContainer,
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = if (warning) colors.onTertiaryContainer else colors.onPrimaryContainer,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = textScale.scaled(typography.titleLarge),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = textScale.scaled(typography.bodyMedium),
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                if (!detail.isNullOrBlank()) {
                    Text(
                        text = detail,
                        style = textScale.scaled(typography.bodySmall),
                        color = if (warning) colors.tertiary else colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (primaryAction != null || secondaryAction != null) {
                val actionStyle = textScale.scaled(typography.labelLarge)
                val actionModifier = Modifier.widthIn(max = 280.dp).fillMaxWidth().heightIn(min = 48.dp)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (primaryAction != null) {
                        Button(onClick = primaryAction.onClick, enabled = enabled, modifier = actionModifier) {
                            Text(primaryAction.label, style = actionStyle, textAlign = TextAlign.Center)
                        }
                    }
                    if (secondaryAction != null) {
                        if (primaryAction == null) {
                            OutlinedButton(onClick = secondaryAction.onClick, enabled = enabled, modifier = actionModifier) {
                                Text(secondaryAction.label, style = actionStyle, textAlign = TextAlign.Center)
                            }
                        } else {
                            TextButton(onClick = secondaryAction.onClick, enabled = enabled, modifier = actionModifier) {
                                Text(secondaryAction.label, style = actionStyle, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}
