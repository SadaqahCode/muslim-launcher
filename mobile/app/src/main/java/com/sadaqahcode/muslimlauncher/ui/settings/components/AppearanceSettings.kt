package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.settings.ColorPalletePresets
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel

internal fun LazyListScope.appearanceSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
    atLeastAndroid12: Boolean,
) {
    item(key = "appearance-preview") {

        SettingsGroup(
            title = stringResource(R.string.settings_appearance_current),
        ) {
            AppearancePreview()
        }
    }

    item(key = "theme") {

        SettingsGroup(
            title = stringResource(R.string.settings_theme),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_theme_mode),
                hint =
                    stringResource(R.string.settings_theme_mode_hint),
                options = DarkMode.entries,
                selected = s.darkMode,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {
                        DarkMode.Auto ->
                            stringResource(R.string.settings_theme_system_hint)

                        DarkMode.Light ->
                            stringResource(R.string.settings_theme_light_hint)

                        DarkMode.Dark ->
                            stringResource(R.string.settings_theme_dark_hint)
                    }
                },
                onSelect = viewModel::setDarkMode,
            )
        }
    }

    item(key = "color-source") {

        SettingsGroup(
            title = stringResource(R.string.settings_interface_colors),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_color_source),
                hint =
                    stringResource(R.string.settings_color_source_hint),
                options =
                    ColorSource.entries.filter {
                        it != ColorSource.AdaptivePhone ||
                                atLeastAndroid12
                    },
                selected = s.colorSource,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {
                        ColorSource.LauncherDefault ->
                            stringResource(R.string.settings_color_launcher_hint)

                        ColorSource.AdaptivePhone ->
                            stringResource(R.string.settings_color_adaptive_hint)

                        ColorSource.CustomColor ->
                            stringResource(R.string.settings_color_custom_hint)
                    }
                },
                onSelect =
                    viewModel::setColorSource,
            )

            if (
                s.colorSource ==
                ColorSource.CustomColor
            ) {

                RowDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(RowGutter),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),
                ) {

                    RowText(
                        title = stringResource(R.string.settings_base_color),
                        hint =
                            stringResource(R.string.settings_base_color_hint),
                    )

                    ColorSwatchGrid(
                        presets =
                            ColorPalletePresets,
                        selectedHex =
                            s.customSeedColor,
                        onSelect =
                            viewModel::setCustomSeedColor,
                    )
                }
            }
        }
    }
}
