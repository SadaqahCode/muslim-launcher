package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.lazy.LazyListScope
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel

internal fun LazyListScope.languageSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
) {
    item(key = "app-language") {

        SettingsGroup(
            title = "Available languages",
        ) {

            ChoiceRow(
                title = "App language",
                hint =
                    "Changes the language of supported interface text and Islamic content. Language names are shown in their native form.",
                options = AppLanguage.entries,
                selected = s.language,
                label = {
                    it.nativeName
                },
                onSelect =
                    viewModel::setLanguage,
            )
        }
    }
}
