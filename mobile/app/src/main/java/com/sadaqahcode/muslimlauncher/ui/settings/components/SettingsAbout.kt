package com.sadaqahcode.muslimlauncher.ui.settings.components

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.BuildConfig
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.util.AppLinks
import com.sadaqahcode.muslimlauncher.util.AppUtils

@Composable
internal fun SettingsAbout(onOpenLicenses: () -> Unit) {
    val context = LocalContext.current
    val errorMessage = stringResource(R.string.settings_about_action_failed)
    val shareTitle = stringResource(R.string.settings_about_share)
    val shareMessage = stringResource(R.string.settings_about_share_message, AppLinks.DOWNLOAD)

    fun showActionFailed() {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }

    fun openLink(link: String) {
        if (!AppUtils.openLink(context, link)) showActionFailed()
    }

    SettingsGroup(title = stringResource(R.string.settings_about_heading)) {
        SettingsNavigationRow(
            icon = Icons.Outlined.Info,
            title = stringResource(R.string.settings_about_app),
            summary = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
            onClick = { openLink(AppLinks.WEBSITE) },
        )

        RowDivider()

        SettingsNavigationRow(
            icon = Icons.Outlined.StarOutline,
            title = stringResource(R.string.settings_about_review),
            description = stringResource(R.string.settings_about_review_description),
            onClick = {
                if (!AppUtils.openPlayStore(context, context.packageName)) showActionFailed()
            },
        )

        RowDivider()

        SettingsNavigationRow(
            icon = Icons.Outlined.Share,
            title = shareTitle,
            onClick = {
                if (!AppUtils.shareText(context, shareMessage, shareTitle)) showActionFailed()
            },
        )

        RowDivider()

        SettingsNavigationRow(
            icon = Icons.Outlined.Groups,
            title = stringResource(R.string.settings_about_contributors),
            onClick = { openLink(AppLinks.CONTRIBUTORS) },
        )

        RowDivider()

        SettingsNavigationRow(
            icon = Icons.Outlined.VolunteerActivism,
            title = stringResource(R.string.settings_about_contribute),
            description = stringResource(R.string.settings_about_contribute_description),
            onClick = { openLink(AppLinks.CONTRIBUTE) },
        )

        RowDivider()

        SettingsNavigationRow(
            icon = Icons.Outlined.PrivacyTip,
            title = stringResource(R.string.settings_about_privacy),
            onClick = { openLink(AppLinks.PRIVACY) },
        )

        RowDivider()

        SettingsNavigationRow(
            icon = Icons.Outlined.Policy,
            title = stringResource(R.string.settings_about_licenses),
            onClick = onOpenLicenses,
        )
    }
}
