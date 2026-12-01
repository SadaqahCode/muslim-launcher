package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.domain.model.Tool
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components.CountdownBody

class CountdownActions(
    val onSelectCalendar: (String) -> Unit,
    val onRefresh: () -> Unit,
    val onRetryCalendars: () -> Unit,
    val onRetryDetail: () -> Unit,
)

@Composable
internal fun CountdownPage(
    tool: Tool,
    onClose: () -> Unit,
    screen: ScreenLayout,
    viewModel: CountdownViewModel = hiltViewModel(),
) {
    val lcColors = LocalLegibleColors.current.scheme
    val defaultColors = MaterialTheme.colorScheme

    val userSettings by viewModel.settings.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val language = userSettings.language.code

    val actions = remember(viewModel) {
        CountdownActions(
            onSelectCalendar = viewModel::selectCalendar,
            onRefresh = viewModel::refresh,
            onRetryCalendars = viewModel::retryCalendars,
            onRetryDetail = viewModel::retryDetail,
        )
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper(
            settings = userSettings,
            modifier = Modifier.fillMaxSize(),
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (
                    state.isSettingsLoading ||
                    state.isPrefsLoading
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = lcColors.primary,
                    )
                } else {
                    CountdownBody(
                        toolTitle = stringResource(tool.titleRes),
                        state = state,
                        language = language,
                        actions = actions,
                        onClose = onClose,
                        screen = screen,
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                    )
                }
            }
        }
    }
}