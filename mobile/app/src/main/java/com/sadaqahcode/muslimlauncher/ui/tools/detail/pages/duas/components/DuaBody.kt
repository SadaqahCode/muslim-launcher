package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.DuaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.DuaUiState

@Composable
fun DuaBody(
    toolTitle: String,
    state: DuaUiState,
    language: String,
    actions: DuaActions,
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

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val preferencesMessage = state.preferencesError?.let { stringResource(it) }
    LaunchedEffect(preferencesMessage) {
        if (preferencesMessage == null) return@LaunchedEffect
        snackbarHostState.showSnackbar(preferencesMessage)

        actions.onClearPreferencesError()
    }

    val expanded =
        screen.isTablet && screen.isLargeLandscape

    val contentMaxWidth = if (screen.isLargeLandscape) {
        PageMaxWidthLargeScreen
    } else {
        PageMaxWidthScreen
    }

    val onPick: (String) -> Unit = { slug ->
        focusManager.clearFocus()
        keyboardController?.hide()

        actions.onSelect(slug)

        route = AdaptiveSidebarRoute.Detail
    }

    val onDetailBack: () -> Unit = {
        if (expanded) {
            onClose()
        } else {
            route = AdaptiveSidebarRoute.List
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize()
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
            ) {
                val compactHeight = maxHeight < 400.dp

                AdaptiveSidebarLayout(
                    isTablet = screen.isTablet,
                    permanentSidebar = expanded,

                    // Drawer is not used in ListDetail mode.
                    drawerOpen = false,
                    onDrawerClose = {},

                    mode = AdaptiveSidebarMode.ListDetail,
                    route = route,
                    onRouteChange = { newRoute ->
                        route = newRoute
                    },

                    sidebarWidth = 320.dp,
                    sidebarWindowInsets = WindowInsets.systemBars,
                    contentWindowInsets = WindowInsets(0),
                    gesturesEnabled = false,

                    sidebarContent = {
                        DuaListContent(
                            toolTitle = toolTitle,
                            state = state,
                            language = language,
                            actions = actions,
                            expanded = expanded,
                            compact = compactHeight,
                            onPick = onPick,
                            onClose = onClose,
                            modifier = Modifier.fillMaxSize(),
                            lcColors = lcColors,
                            defaultColors = defaultColors,
                        )
                    },

                    content = {
                        DuaDetailPane(
                            toolTitle = toolTitle,
                            state = state,
                            language = language,
                            actions = actions,
                            expanded = expanded,
                            compact = compactHeight,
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

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(
                    Alignment.BottomCenter
                ),
            )
        }
    }
}