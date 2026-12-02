package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna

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
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components.AsmaulHusnaBody

class AsmaulHusnaActions(
    val onSelect: (Int) -> Unit,
    val onSearchQueryChange: (String) -> Unit,
    val onClearSearch: () -> Unit,
    val onPrevious: () -> Unit,
    val onNext: () -> Unit,
    val onDetailRequestChanged: (Int?, String) -> Unit,
)

@Composable
internal fun AsmaulHusnaPage(
    tool: Tool,
    onClose: () -> Unit,
    screen: ScreenLayout,
    viewModel: AsmaulHusnaViewModel = hiltViewModel(),
) {
    val lcColors = LocalLegibleColors.current.scheme
    val defaultColors = MaterialTheme.colorScheme

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val language = settings.language.code

    val actions = remember(viewModel) {
        AsmaulHusnaActions(
            onSelect = viewModel::select,
            onSearchQueryChange = viewModel::setSearchQuery,
            onClearSearch = viewModel::clearSearch,
            onPrevious = viewModel::selectPrevious,
            onNext = viewModel::selectNext,
            onDetailRequestChanged = viewModel::onDetailRequestChanged,
        )
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper(
            settings = settings,
            modifier = Modifier.fillMaxSize(),
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (state.isSettingsLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = lcColors.primary,
                    )
                } else {
                    AsmaulHusnaBody(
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