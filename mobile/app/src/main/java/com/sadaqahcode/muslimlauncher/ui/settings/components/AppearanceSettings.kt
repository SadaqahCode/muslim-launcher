package com.sadaqahcode.muslimlauncher.ui.settings.components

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
            title = "Current appearance",
        ) {
            AppearancePreview()
        }
    }

    item(key = "theme") {

        SettingsGroup(
            title = "Theme",
        ) {

            ChoiceRow(
                title = "Light and dark mode",
                hint =
                    "Changes the brightness of screens, cards and menus.",
                options = DarkMode.entries,
                selected = s.darkMode,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {
                        DarkMode.Auto ->
                            "Follow your device theme."

                        DarkMode.Light ->
                            "Use light backgrounds."

                        DarkMode.Dark ->
                            "Use dark backgrounds."
                    }
                },
                onSelect = viewModel::setDarkMode,
            )
        }
    }

    item(key = "color-source") {

        SettingsGroup(
            title = "Interface colors",
        ) {

            ChoiceRow(
                title = "Color source",
                hint =
                    "Changes the palette used by buttons, cards and other interface elements.",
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
                            "Use the Muslim Launcher palette."

                        ColorSource.AdaptivePhone ->
                            "Follow your device's Material You colors."

                        ColorSource.CustomColor ->
                            "Create a palette from a color you choose."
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
                        title = "Base color",
                        hint =
                            "Used to generate the interface color palette.",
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
