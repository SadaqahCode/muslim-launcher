package com.sadaqahcode.muslimlauncher.ui.settings.components

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.ScreenLockMethod
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.home.helper.ScreenLockAccess
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel

@Composable
internal fun DoubleTapLockSettings(settings: UserSettings, viewModel: SettingsViewModel) {
    SwitchRow(
        title = stringResource(R.string.double_tap_lock_title),
        subtitle = stringResource(R.string.double_tap_lock_hint),
        checked = settings.doubleTapLockEnabled,
        onCheckedChange = viewModel::setDoubleTapLockEnabled,
    )
    if (!settings.doubleTapLockEnabled) return

    val context = LocalContext.current
    var resumeCount by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumeCount++ }
    val accessibilityGranted = remember(context, resumeCount) {
        ScreenLockAccess.isGranted(context, ScreenLockMethod.Accessibility)
    }
    val adminGranted = remember(context, resumeCount) {
        ScreenLockAccess.isGranted(context, ScreenLockMethod.DeviceAdmin)
    }
    val selected = ScreenLockAccess.preferredMethod(settings.screenLockMethod, accessibilityGranted, adminGranted)
    val selectedGranted = when (selected) {
        ScreenLockMethod.Accessibility -> accessibilityGranted
        ScreenLockMethod.DeviceAdmin -> adminGranted
    }

    RowDivider()
    ChoiceRow(
        title = stringResource(R.string.double_tap_lock_method),
        hint = null,
        options = if (ScreenLockAccess.supportsAccessibility) {
            ScreenLockMethod.entries
        } else {
            listOf(ScreenLockMethod.DeviceAdmin)
        },
        selected = selected,
        label = {
            stringResource(
                when (it) {
                    ScreenLockMethod.Accessibility -> R.string.accessibility_dialog_lock_accessibility_title
                    ScreenLockMethod.DeviceAdmin -> R.string.accessibility_dialog_lock_device_admin_title
                },
            )
        },
        optionDescription = {
            stringResource(
                when (it) {
                    ScreenLockMethod.Accessibility -> R.string.accessibility_lock_description
                    ScreenLockMethod.DeviceAdmin -> R.string.accessibility_dialog_lock_device_admin_desc
                },
            )
        },
        onSelect = viewModel::setScreenLockMethod,
    )

    if (!selectedGranted) {
        val explanation = stringResource(R.string.home_device_admin_explanation)
        val setupError = stringResource(R.string.double_tap_lock_setup_error)
        RowDivider()
        SettingsNavigationRow(
            icon = Icons.Outlined.Lock,
            title = stringResource(R.string.double_tap_lock_grant),
            onClick = {
                viewModel.setScreenLockMethod(selected)
                if (!ScreenLockAccess.openSetup(context, selected, explanation)) {
                    Toast.makeText(context, setupError, Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}
