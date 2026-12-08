package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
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
                "Make Muslim Launcher look and work the way you prefer.",
        )
    }

    item(key = "personalization") {

        SettingsGroup(
            title = "Personalization",
        ) {

            SettingsNavigationRow(
                icon = Icons.Outlined.Palette,
                title = "Appearance",
                description =
                    "Theme and interface colors",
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
                title = "Wallpaper",
                description =
                    "Background, blur and text contrast",
                summary =
                    s.wallpaperMode.settingsLabel(),
                onClick = {
                    onNavigate(SettingsDestination.Wallpaper)
                },
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.GridView,
                title = "Home & app drawer",
                description =
                    "App arrangement and screen spacing",
                summary =
                    s.drawerLayout.settingsLabel(),
                onClick = {
                    onNavigate(SettingsDestination.Layout)
                },
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.Apps,
                title = "Icons & labels",
                description =
                    "Icon size, shape and app names",
                summary =
                    "${s.iconSize.name.humanize()} · " +
                            s.iconShape.name.humanize(),
                onClick = {
                    onNavigate(SettingsDestination.Icons)
                },
            )
        }
    }

    item(key = "general") {

        SettingsGroup(
            title = "General",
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
                title = "Language",
                description =
                    "Language used in the app",
                summary = s.language.nativeName,
                onClick = {
                    onNavigate(SettingsDestination.Language)
                },
            )
        }
    }

    item(key = "about") {

        SettingsGroup(
            title = "About",
        ) {

            SettingsNavigationRow(
                icon = Icons.Default.Policy,
                title = "Open source licenses",
                description =
                    "Libraries and software licenses",
                onClick = onOpenLicenses,
            )
        }
    }

    item(key = "footer") {

        Text(
            text =
                "Your launcher preferences are stored on this device.",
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
