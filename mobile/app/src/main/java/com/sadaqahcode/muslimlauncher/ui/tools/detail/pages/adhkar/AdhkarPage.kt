package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.domain.model.Tool
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components.AdhkarBody
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components.AdhkarError

class AdhkarActions(
    val onSelect: (Int) -> Unit,
    val onSelectTimeSlot: (AdhkarTimeSlot) -> Unit,
    val onToggleFavorite: (Int) -> Unit,
    val onToggleFavoritesOnly: () -> Unit,
    val onRefresh: () -> Unit,
)

@Composable
internal fun AdhkarPage(
    tool: Tool,
    onClose: () -> Unit,
    screen: ScreenLayout,
    viewModel: AdhkarViewModel = hiltViewModel(),
) {
    val lcColors = LocalLegibleColors.current.scheme
    val defaultColors = MaterialTheme.colorScheme

    val userSettings by viewModel.settings.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val language = userSettings.language.code

    val actions = remember(viewModel) {
        AdhkarActions(
            onSelect = viewModel::select,
            onSelectTimeSlot = viewModel::selectTimeSlot,
            onToggleFavorite = viewModel::toggleFavorite,
            onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
            onRefresh = viewModel::retry,
        )
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper(
            settings = userSettings,
            modifier = Modifier.fillMaxSize(),
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                when {
                    state.isSettingsLoading ||
                            state.isPrefsLoading ||
                            state.isInitialLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = lcColors.primary,
                        )
                    }

                    state.error != null && state.items.isEmpty() -> {
                        AdhkarError(
                            message = stringResource(checkNotNull(state.error)),
                            language = language,
                            onRetry = actions.onRefresh,
                            onClose = onClose,
                            colors = lcColors,
                        )
                    }

                    else -> {
                        AdhkarBody(
                            toolTitle = stringResource(tool.titleRes),
                            state = state,
                            language = language,
                            actions = actions,
                            onClose = onClose,
                            screen = screen,
                            lcColors = lcColors,
                            defaultColors = defaultColors,
                        )

                        if (state.isRefreshing) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .height(2.dp),
                                color = lcColors.primary,
                                trackColor = lcColors.primary.copy(
                                    alpha = 0.12f,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}