package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthLargeScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarMode
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarRoute
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.AdhkarActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.AdhkarUiState

internal data class AdhkarScrollRequest(
    val id: Int,
    val timeSlot: AdhkarTimeSlot,
    val generation: Long,
)

@Composable
fun AdhkarBody(
    toolTitle: String,
    state: AdhkarUiState,
    language: String,
    actions: AdhkarActions,
    onClose: () -> Unit,
    screen: ScreenLayout,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    var route by rememberSaveable {
        mutableStateOf(AdaptiveSidebarRoute.List)
    }

    var scrollRequest by remember {
        mutableStateOf<AdhkarScrollRequest?>(null)
    }

    var scrollGeneration by remember {
        mutableLongStateOf(0L)
    }

    val isTablet = screen.isTablet

    val expanded = isTablet && screen.isLargeLandscape

    val contentMaxWidth = if (screen.isLargeLandscape) {
        PageMaxWidthLargeScreen
    } else {
        PageMaxWidthScreen
    }

    val onSelectTimeSlot: (AdhkarTimeSlot) -> Unit = { slot ->
        if (slot != state.timeSlot) {
            scrollRequest = null
            actions.onSelectTimeSlot(slot)
        }
    }

    val onPick: (Int) -> Unit = { id ->
        actions.onSelect(id)

        scrollGeneration += 1L

        scrollRequest = AdhkarScrollRequest(
            id = id,
            timeSlot = state.timeSlot,
            generation = scrollGeneration,
        )

        route = AdaptiveSidebarRoute.Detail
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
                drawerOpen = false,
                onDrawerClose = {},
                gesturesEnabled = false,
                mode = AdaptiveSidebarMode.ListDetail,
                route = route,
                onRouteChange = { route = it },
                sidebarWidth = 320.dp,
                sidebarWindowInsets = WindowInsets.systemBars,
                contentWindowInsets = WindowInsets(0),

                sidebarContent = {
                    AdhkarListContent(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        onPick = onPick,
                        onSelectTimeSlot = onSelectTimeSlot,
                        onToggleFavorite = actions.onToggleFavorite,
                        onToggleFavoritesOnly =
                            actions.onToggleFavoritesOnly,
                        expanded = expanded,
                        onRefresh = actions.onRefresh,
                        onClose = onClose,
                        modifier = Modifier.fillMaxSize(),
                        colors = if (expanded) defaultColors else lcColors,
                        glassColors = defaultColors,
                    )
                },

                content = {
                    AdhkarDetailPane(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        showSidebar = expanded,
                        scrollRequest = scrollRequest,
                        onScrollRequestConsumed = { request ->
                            if (scrollRequest == request) {
                                scrollRequest = null
                            }
                        },
                        onToggleFavorite = actions.onToggleFavorite,
                        onRefresh = actions.onRefresh,
                        onClose = {
                            if (expanded) onClose() else route = AdaptiveSidebarRoute.List
                        },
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