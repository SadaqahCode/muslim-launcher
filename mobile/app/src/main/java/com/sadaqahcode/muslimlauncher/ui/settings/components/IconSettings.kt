package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.lazy.LazyListScope
import com.sadaqahcode.muslimlauncher.domain.model.AppIconShape
import com.sadaqahcode.muslimlauncher.domain.model.AppIconSize
import com.sadaqahcode.muslimlauncher.domain.model.AppItemLayout
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel

internal fun LazyListScope.iconSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
) {
    item(key = "label-preview") {

        SettingsGroup(
            title = "Label position illustration",
        ) {

            AppLabelPreview(
                layout = s.itemLayout,
            )
        }
    }

    item(key = "app-icons") {

        SettingsGroup(
            title = "App icons",
        ) {

            ChoiceRow(
                title = "Icon size",
                hint =
                    "Changes app icon size on the home screen, dock and app drawer.",
                options = AppIconSize.entries,
                selected = s.iconSize,
                label = {
                    it.name.humanize()
                },
                compact = true,
                onSelect =
                    viewModel::setIconSize,
            )

            RowDivider()

            ChoiceRow(
                title = "Icon shape",
                hint =
                    "Changes the outline used to clip app icons.",
                options = AppIconShape.entries,
                selected = s.iconShape,
                label = {
                    it.name.humanize()
                },
                compact = true,
                onSelect =
                    viewModel::setIconShape,
            )
        }
    }

    item(key = "app-labels") {

        SettingsGroup(
            title = "App labels",
        ) {

            ChoiceRow(
                title = "Text size",
                hint =
                    "Changes the size of app names below or beside icons.",
                options = AppTextSize.entries,
                selected = s.textSize,
                label = {
                    it.name.humanize()
                },
                compact = true,
                onSelect =
                    viewModel::setTextSize,
            )

            RowDivider()

            ChoiceRow(
                title = "Label position",
                hint =
                    "Choose where app names appear relative to their icons.",
                options = AppItemLayout.entries,
                selected = s.itemLayout,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {

                        AppItemLayout.TextBelow ->
                            "Show the app name below its icon."

                        AppItemLayout.TextBeside ->
                            "Show the app name beside its icon."

                        AppItemLayout.IconOnly ->
                            "Hide the app name."
                    }
                },
                onSelect =
                    viewModel::setItemLayout,
            )
        }
    }
}
