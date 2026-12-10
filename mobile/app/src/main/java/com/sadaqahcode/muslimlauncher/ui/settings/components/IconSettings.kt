package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppIconShape
import com.sadaqahcode.muslimlauncher.domain.model.AppIconSize
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel

internal fun LazyListScope.iconSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
) {
    item(key = "label-preview") {

        SettingsGroup(
            title = stringResource(R.string.settings_icon_preview),
        ) {

            AppLabelPreview(settings = s)
        }
    }

    item(key = "app-icons") {

        SettingsGroup(
            title = stringResource(R.string.settings_icons),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_icon_size),
                hint =
                    stringResource(R.string.settings_icon_size_hint),
                options = AppIconSize.entries,
                selected = s.iconSize,
                label = {
                    it.settingsLabel()
                },
                compact = true,
                onSelect =
                    viewModel::setIconSize,
            )

            RowDivider()

            ChoiceRow(
                title = stringResource(R.string.settings_icon_shape),
                hint =
                    stringResource(R.string.settings_icon_shape_hint),
                options = AppIconShape.entries,
                selected = s.iconShape,
                label = {
                    it.settingsLabel()
                },
                compact = true,
                onSelect =
                    viewModel::setIconShape,
            )
        }
    }

    item(key = "app-labels") {

        SettingsGroup(
            title = stringResource(R.string.settings_labels),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_text_size),
                hint =
                    stringResource(R.string.settings_text_size_hint),
                options = AppTextSize.entries,
                selected = s.textSize,
                label = {
                    it.settingsLabel()
                },
                compact = true,
                onSelect =
                    viewModel::setTextSize,
            )
        }
    }
}
