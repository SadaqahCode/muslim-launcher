package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthLargeScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarMode
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarRoute
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaUiState

@Composable
fun AsmaulHusnaBody(
    toolTitle: String,
    state: AsmaulHusnaUiState,
    language: String,
    actions: AsmaulHusnaActions,
    onClose: () -> Unit,
    screen: ScreenLayout,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    var route by rememberSaveable {
        mutableStateOf(AdaptiveSidebarRoute.List)
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val expanded =
        screen.isTablet && screen.isLargeLandscape

    val contentMaxWidth = if (screen.isLargeLandscape) {
        PageMaxWidthLargeScreen
    } else {
        PageMaxWidthScreen
    }

    // ──────────────────────────────────────────────
    // Remote detail lifecycle
    // ──────────────────────────────────────────────

    val isDetailVisible =
        expanded || route == AdaptiveSidebarRoute.Detail

    val detailId = state.selectedId?.takeIf {
        isDetailVisible && !state.isSettingsLoading
    }

    val onDetailRequestChanged by rememberUpdatedState(
        actions.onDetailRequestChanged,
    )

    if (detailId != null) {
        DisposableEffect(detailId, language) {

            onDetailRequestChanged(
                detailId,
                language,
            )

            onDispose {
                onDetailRequestChanged(
                    null,
                    language,
                )
            }
        }
    }

    // ──────────────────────────────────────────────
    // Navigation
    // ──────────────────────────────────────────────

    val onPick: (Int) -> Unit = { id ->
        focusManager.clearFocus()
        keyboardController?.hide()

        actions.onSelect(id)

        route = AdaptiveSidebarRoute.Detail
    }

    val onDetailBack: () -> Unit = {
        if (expanded) {
            onClose()
        } else {
            route = AdaptiveSidebarRoute.List
        }
    }

    // ──────────────────────────────────────────────
    // Content
    // ──────────────────────────────────────────────

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize(),
        ) {
            AdaptiveSidebarLayout(
                isTablet = screen.isTablet,
                permanentSidebar = expanded,

                // Not used in ListDetail mode.
                drawerOpen = false,
                onDrawerClose = {},
                gesturesEnabled = false,

                mode = AdaptiveSidebarMode.ListDetail,
                route = route,
                onRouteChange = {
                    route = it
                },

                sidebarWidth = 320.dp,

                // Edge-to-edge sidebar background.
                sidebarWindowInsets = WindowInsets.safeDrawing,

                // Detail handles its own insets.
                contentWindowInsets = WindowInsets(0),

                sidebarContent = {
                    AsmaulHusnaGrid(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        actions = actions,
                        expanded = expanded,
                        onPick = onPick,
                        onClose = onClose,
                        modifier = Modifier.fillMaxSize(),
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                    )
                },

                content = {
                    AsmaulHusnaDetailPane(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        actions = actions,
                        expanded = expanded,
                        onClose = onDetailBack,
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding(),
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                    )
                },
            )
        }
    }
}