package com.sadaqahcode.muslimlauncher.ui.location

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.ui.location.setup.GpsLocationIssue
import com.sadaqahcode.muslimlauncher.ui.location.setup.LocationSetupScreen
import com.sadaqahcode.muslimlauncher.ui.location.setup.LocationSetupViewModel

private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

@Composable
internal fun LocationSetupRoute(
    onBack: () -> Unit,
    viewModel: LocationSetupViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showRationale by rememberSaveable { mutableStateOf(false) }
    var permissionBlocked by rememberSaveable { mutableStateOf(false) }

    fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, LOCATION_PERMISSION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED

    fun shouldShowRationale(): Boolean =
        activity != null && ActivityCompat.shouldShowRequestPermissionRationale(activity, LOCATION_PERMISSION)

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionBlocked = !granted && !shouldShowRationale()
        if (granted || hasLocationPermission()) viewModel.requestGpsLocation()
    }
    val settingsLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (hasLocationPermission()) {
                permissionBlocked = false
                viewModel.requestGpsLocation()
            }
        }

    fun requestLocationPermission() {
        when {
            hasLocationPermission() -> viewModel.requestGpsLocation()
            shouldShowRationale() -> showRationale = true
            permissionBlocked -> settingsLauncher.launch(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                ),
            )
            else -> permissionLauncher.launch(LOCATION_PERMISSION)
        }
    }

    LocationSetupScreen(
        state = state,
        onBack = onBack,
        onSelectGps = {
            viewModel.selectGps()
            if (!hasLocationPermission() && !permissionBlocked) requestLocationPermission()
        },
        onSelectManual = viewModel::selectManual,
        onGpsAction = {
            when (state.gpsIssue) {
                GpsLocationIssue.PermissionRequired -> requestLocationPermission()
                GpsLocationIssue.LocationDisabled ->
                    settingsLauncher.launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                else -> viewModel.requestGpsLocation()
            }
        },
        permissionBlocked = permissionBlocked,
        onRetryReverseLocation = viewModel::retryReverseLocation,
        onSelectCountry = viewModel::selectCountry,
        onRetryDirectory = viewModel::retryDirectory,
        onSelectLocation = viewModel::selectLocation,
        onSave = viewModel::saveLocation,
    )

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text(stringResource(R.string.location_setup_permission_title)) },
            text = { Text(stringResource(R.string.location_setup_permission_rationale)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    permissionLauncher.launch(LOCATION_PERMISSION)
                }) { Text(stringResource(R.string.location_setup_allow_location)) }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
}
