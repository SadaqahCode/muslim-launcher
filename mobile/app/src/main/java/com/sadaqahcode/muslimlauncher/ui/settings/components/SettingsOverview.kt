package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsDestination

internal fun LazyListScope.settingsOverview(
    s: UserSettings,
    onNavigate: (SettingsDestination) -> Unit,
    onOpenLicenses: () -> Unit,
    colors: ColorScheme,
) {
    item(key = "overview-intro") {

        SettingsPageIntroduction(
            description =
                stringResource(R.string.settings_intro),
        )
    }

    item(key = "personalization") {

        SettingsGroup(
            title = stringResource(R.string.settings_personalization),
        ) {

            SettingsNavigationRow(
                icon = Icons.Outlined.Palette,
                title = stringResource(R.string.settings_appearance),
                description =
                    stringResource(R.string.settings_appearance_summary),
                summary =
                    "${s.darkMode.settingsLabel()} · " +
                            s.colorSource.settingsLabel(),
                onClick = {
                    onNavigate(SettingsDestination.Appearance)
                },
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.Image,
                title = stringResource(R.string.settings_wallpaper),
                description =
                    stringResource(R.string.settings_wallpaper_summary),
                summary =
                    s.wallpaperMode.settingsLabel(),
                onClick = {
                    onNavigate(SettingsDestination.Wallpaper)
                },
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.GridView,
                title = stringResource(R.string.settings_layout),
                description =
                    stringResource(R.string.settings_layout_summary),
                summary =
                    s.drawerLayout.settingsLabel(),
                onClick = {
                    onNavigate(SettingsDestination.Layout)
                },
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.Apps,
                title = stringResource(R.string.settings_icons_and_labels),
                description =
                    stringResource(R.string.settings_icons_summary),
                summary =
                    "${s.iconSize.settingsLabel()} · " +
                            s.iconShape.settingsLabel(),
                onClick = {
                    onNavigate(SettingsDestination.Icons)
                },
            )
        }
    }

    item(key = "general") {

        SettingsGroup(
            title = stringResource(R.string.settings_general),
        ) {

            SettingsNavigationRow(
                icon = Icons.AutoMirrored.Outlined.Rule,
                title = stringResource(R.string.app_opening_settings_title),
                description = stringResource(R.string.app_opening_overview_hint),
                summary = null,
                onClick = { onNavigate(SettingsDestination.AppOpening) },
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.Language,
                title = stringResource(R.string.settings_language),
                description =
                    stringResource(R.string.settings_language_summary),
                summary = s.language.nativeName,
                onClick = {
                    onNavigate(SettingsDestination.Language)
                },
            )
        }
    }

    item(key = "about") {
        SettingsAbout(onOpenLicenses = onOpenLicenses)
    }

    item(key = "footer") {

        Text(
            text =
                stringResource(R.string.settings_local_preferences),
            style =
                MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
    }
}
