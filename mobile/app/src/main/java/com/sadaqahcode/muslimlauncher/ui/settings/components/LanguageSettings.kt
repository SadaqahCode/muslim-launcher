package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.SetupFeedbackFooter
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel
import com.sadaqahcode.muslimlauncher.util.AppLinks
import com.sadaqahcode.muslimlauncher.util.AppUtils
import kotlinx.coroutines.launch

internal fun LazyListScope.languageSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
    snackbarHost: SnackbarHostState,
) {
    item(key = "app-language") {

        SettingsGroup(
            title = stringResource(R.string.settings_languages_available),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_language_choice),
                hint =
                    stringResource(R.string.settings_language_hint),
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

    item(key = "language-feedback") {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val linkError = stringResource(R.string.error_open_link)

        SetupFeedbackFooter(
            description = stringResource(R.string.language_feedback_description),
            actionLabel = stringResource(R.string.language_feedback_action),
            textScale = s.textSize,
            enabled = true,
            onFeedback = {
                val url = "${AppLinks.TRANSLATE}?lang=${s.language.code}"
                if (!AppUtils.openLink(context, url)) {
                    scope.launch { snackbarHost.showLauncherSnackbar(linkError, LauncherSnackbarType.Error) }
                }
            },
        )
    }
}
