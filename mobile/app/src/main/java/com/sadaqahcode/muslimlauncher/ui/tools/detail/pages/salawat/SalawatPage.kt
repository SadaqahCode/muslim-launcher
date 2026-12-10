package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.components.SalawatBody
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.components.SalawatError

class SalawatActions(
    val onSelect: (Int) -> Unit,
    val onToggleFavorite: (Int) -> Unit,
    val onToggleFavoritesOnly: () -> Unit,
    val onRefresh: () -> Unit,
)

@Composable
internal fun SalawatPage(
    tool: Tool,
    onClose: () -> Unit,
    screen: ScreenLayout,
    viewModel: SalawatViewModel = hiltViewModel(),
) {
    val lc = LocalLegibleColors.current
    val lcColors = lc.scheme
    val defaultColors = MaterialTheme.colorScheme

    val userSettings by viewModel.settings.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = userSettings.language.code
    val actions = remember(viewModel) {
        SalawatActions(
            onSelect = viewModel::select,
            onToggleFavorite = viewModel::toggleFavorite,
            onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
            onRefresh = viewModel::retry,
        )
    }


    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    Box(Modifier.fillMaxSize()) {
        Wallpaper(settings = userSettings, modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { _ ->
            Box(Modifier.fillMaxSize()) {
                when {
                    // ── dependency / first-load spinner ──────────────────────
                    state.isSettingsLoading ||
                            state.isPrefsLoading ||
                            state.isLoading ||
                            state.isInitialLoading -> {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = defaultColors.primary)
                        }
                    }

                    // ── hard error with no fallback content ─────────────────
                    state.error != null && state.items.isEmpty() -> SalawatError(
                        message = stringResource(checkNotNull(state.error)),
                        language = language,
                        onRetry = viewModel::retry,
                    )

                    // ── content (fallback list is always non-empty, so we ──
                    //    can render this while a refresh is in flight)     ──
                    else -> {
                        SalawatBody(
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
                                trackColor = lcColors.primary.copy(alpha = 0.15f),
                            )
                        }
                    }
                }
            }
        }
    }
}
