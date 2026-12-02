package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthLargeScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarMode
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarRoute
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.SalawatActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.SalawatUiState

@Composable
fun SalawatBody(
    toolTitle: String,
    state: SalawatUiState,
    language: String,
    actions: SalawatActions,
    onClose: () -> Unit,
    screen: ScreenLayout,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    var route by rememberSaveable {
        mutableStateOf(AdaptiveSidebarRoute.List)
    }

    val isTablet = screen.isTablet
    val isSplit = screen.isSplit
    val isLargeLandscape = screen.isLargeLandscape

    val expanded =
        isTablet && isLargeLandscape

    val contentMaxWidth = if (isLargeLandscape) {
        PageMaxWidthLargeScreen
    } else {
        PageMaxWidthScreen
    }

    val onPick: (Int) -> Unit = { id ->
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
                isTablet = isTablet,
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
                    SalawatListContent(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        expanded = expanded,
                        onPick = onPick,
                        onToggleFavorite =
                            actions.onToggleFavorite,
                        onToggleFavoritesOnly =
                            actions.onToggleFavoritesOnly,
                        onClose = onClose,
                        modifier = Modifier.fillMaxSize(),
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                    )
                },

                content = {
                    SalawatDetailPane(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        showSidebar = expanded,
                        onToggleFavorite =
                            actions.onToggleFavorite,
                        onRefresh = actions.onRefresh,
                        onClose = onDetailBack,
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding(),
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                        split = isTablet || isSplit,
                    )
                },
            )
        }
    }
}