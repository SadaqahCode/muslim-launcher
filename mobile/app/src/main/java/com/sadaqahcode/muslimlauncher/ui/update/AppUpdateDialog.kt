package com.sadaqahcode.muslimlauncher.ui.update

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.sadaqahcode.muslimlauncher.BuildConfig
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateCheck
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateRefreshStatus
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateChannel
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import com.sadaqahcode.muslimlauncher.util.AppUtils

@Composable
internal fun AppUpdateDialog(
    check: AppUpdateCheck,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val update = check.update ?: return
    val required = check.promptPolicy == AppUpdatePolicy.Required
    val refreshing = check.refreshStatus == AppUpdateRefreshStatus.Checking
    val context = LocalContext.current
    val installationChannel = remember(context) { context.installationChannel() }
    val channels = update.decision.downloadUrls
    val directUrl = channels[installationChannel] ?: channels.values.singleOrNull()
    var choosingChannel by remember { mutableStateOf(false) }
    val release = update.decision.release
    var linkFailed by rememberSaveable(release) { mutableStateOf(false) }
    var awaitingReturn by rememberSaveable(release) { mutableStateOf(false) }
    var triedDownload by rememberSaveable(release) { mutableStateOf(false) }
    val canDeferRequired = required && (
        linkFailed || check.refreshStatus == AppUpdateRefreshStatus.Failed || triedDownload
    )

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (awaitingReturn) {
            awaitingReturn = false
            onRefresh()
        }
    }

    fun openDownload(url: String) {
        choosingChannel = false
        linkFailed = !AppUtils.openLink(context, url)
        triedDownload = true
        awaitingReturn = !linkFailed
    }

    AlertDialog(
        onDismissRequest = { if (!required) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !required,
            dismissOnClickOutside = !required,
        ),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (required) R.string.app_update_required else R.string.app_update_available,
                    ),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onRefresh, enabled = !refreshing) {
                    if (refreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.app_update_check_again),
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VersionRow(stringResource(R.string.app_update_installed_version), BuildConfig.VERSION_NAME)
                    VersionRow(stringResource(R.string.app_update_available_version), update.decision.release.version)
                }
                if (check.refreshStatus == AppUpdateRefreshStatus.Failed || linkFailed) {
                    Text(
                        text = stringResource(
                            if (linkFailed) R.string.error_open_link else R.string.app_update_refresh_failed,
                        ),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (update.whatsNew.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = stringResource(R.string.app_update_whats_new),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        update.whatsNew.forEach { note -> Text(note) }
                    }
                }
            }
        },
        confirmButton = {
            if (channels.isNotEmpty()) {
                Box {
                    Button(onClick = {
                        if (directUrl != null) openDownload(directUrl) else choosingChannel = true
                    }) {
                        Text(stringResource(R.string.app_update_install))
                    }
                    if (directUrl == null) {
                        DropdownMenu(expanded = choosingChannel, onDismissRequest = { choosingChannel = false }) {
                            channels.forEach { (channel, url) ->
                                DropdownMenuItem(text = { Text(channel.displayName) }, onClick = { openDownload(url) })
                            }
                        }
                    }
                }
            }
        },
        dismissButton = if (!required || canDeferRequired) {
            {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(
                        if (required) R.string.app_update_continue_for_now else R.string.app_update_later,
                    ))
                }
            }
        } else null,
    )
}

@Composable
private fun VersionRow(label: String, version: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = version,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private val AppUpdateChannel.displayName: String
    get() = when (this) {
        AppUpdateChannel.GitHub -> "GitHub"
        AppUpdateChannel.FDroid -> "F-Droid"
        AppUpdateChannel.GooglePlay -> "Google Play"
    }

@Suppress("DEPRECATION")
private fun Context.installationChannel(): AppUpdateChannel? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        packageManager.getInstallSourceInfo(packageName).installingPackageName
    } else {
        packageManager.getInstallerPackageName(packageName)
    }
}.getOrNull().let { installer ->
    when (installer) {
        "com.android.vending" -> AppUpdateChannel.GooglePlay
        "org.fdroid.fdroid" -> AppUpdateChannel.FDroid
        else -> null
    }
}
