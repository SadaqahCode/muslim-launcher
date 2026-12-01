package com.sadaqahcode.muslimlauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop

enum class AdaptiveSidebarMode {
    Drawer,
    ListDetail,
}

enum class AdaptiveSidebarRoute {
    List,
    Detail,
}

@Composable
fun AdaptiveSidebarLayout(
    modifier: Modifier = Modifier,
    isTablet: Boolean,
    permanentSidebar: Boolean,
    drawerOpen: Boolean,
    onDrawerClose: () -> Unit,
    onDrawerOpen: () -> Unit = {},
    sidebarWidth: Dp = 320.dp,
    sidebarWindowInsets: WindowInsets = WindowInsets(0),
    contentWindowInsets: WindowInsets = WindowInsets(0),
    sidebarContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
    gesturesEnabled: Boolean = true,

    // Optional internal navigation.
    mode: AdaptiveSidebarMode = AdaptiveSidebarMode.Drawer,
    route: AdaptiveSidebarRoute = AdaptiveSidebarRoute.List,
    onRouteChange: ((AdaptiveSidebarRoute) -> Unit)? = null,
) {
    val expanded = isTablet && permanentSidebar

    if (mode == AdaptiveSidebarMode.ListDetail) {
        requireNotNull(onRouteChange) {
            "ListDetail mode requires onRouteChange"
        }

        AdaptiveListDetailLayout(
            expanded = expanded,
            route = route,
            onRouteChange = onRouteChange,
            sidebarWidth = sidebarWidth,
            sidebarWindowInsets = sidebarWindowInsets,
            contentWindowInsets = contentWindowInsets,
            sidebarContent = sidebarContent,
            content = content,
            modifier = modifier,
        )

        return
    }

    // Existing drawer navigation.

    if (expanded) {
        PermanentSidebarLayout(
            sidebarWidth = sidebarWidth,
            sidebarWindowInsets = sidebarWindowInsets,
            contentWindowInsets = contentWindowInsets,
            sidebarContent = sidebarContent,
            content = content,
            modifier = modifier,
        )

        return
    }

    AdaptiveModalSidebarLayout(
        drawerOpen = drawerOpen,
        onDrawerClose = onDrawerClose,
        onDrawerOpen = onDrawerOpen,
        gesturesEnabled = gesturesEnabled,
        sidebarWidth = sidebarWidth,
        sidebarWindowInsets = sidebarWindowInsets,
        contentWindowInsets = contentWindowInsets,
        sidebarContent = sidebarContent,
        content = content,
        modifier = modifier,
    )
}

// ──────────────────────────────────────────────
// Internal list-detail navigation
// ──────────────────────────────────────────────

@Composable
private fun AdaptiveListDetailLayout(
    expanded: Boolean,
    route: AdaptiveSidebarRoute,
    onRouteChange: (AdaptiveSidebarRoute) -> Unit,
    sidebarWidth: Dp,
    sidebarWindowInsets: WindowInsets,
    contentWindowInsets: WindowInsets,
    sidebarContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stateHolder = rememberSaveableStateHolder()

    val currentOnRouteChange by rememberUpdatedState(
        onRouteChange
    )

    // Consume system back only when displaying
    // a standalone detail page.
    BackHandler(
        enabled = !expanded &&
                route == AdaptiveSidebarRoute.Detail,
    ) {
        currentOnRouteChange(
            AdaptiveSidebarRoute.List
        )
    }

    if (expanded) {
        PermanentSidebarLayout(
            sidebarWidth = sidebarWidth,
            sidebarWindowInsets = sidebarWindowInsets,
            contentWindowInsets = contentWindowInsets,
            sidebarContent = {
                stateHolder.SaveableStateProvider(
                    key = AdaptiveSidebarRoute.List.name,
                ) {
                    sidebarContent()
                }
            },
            content = {
                stateHolder.SaveableStateProvider(
                    key = AdaptiveSidebarRoute.Detail.name,
                ) {
                    content()
                }
            },
            modifier = modifier,
        )

        return
    }

    // Compact screen:
    // render only the currently active route.

    when (route) {

        AdaptiveSidebarRoute.List -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        sidebarWindowInsets
                    ),
            ) {
                stateHolder.SaveableStateProvider(
                    key = AdaptiveSidebarRoute.List.name,
                ) {
                    sidebarContent()
                }
            }
        }

        AdaptiveSidebarRoute.Detail -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        contentWindowInsets
                    ),
            ) {
                stateHolder.SaveableStateProvider(
                    key = AdaptiveSidebarRoute.Detail.name,
                ) {
                    content()
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Permanent sidebar
// ──────────────────────────────────────────────

@Composable
private fun PermanentSidebarLayout(
    sidebarWidth: Dp,
    sidebarWindowInsets: WindowInsets,
    contentWindowInsets: WindowInsets,
    sidebarContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .width(sidebarWidth)
                .fillMaxHeight()
                .background(colors.background)
                .windowInsetsPadding(
                    sidebarWindowInsets
                ),
        ) {
            sidebarContent()
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(
                    colors.outline.copy(
                        alpha = 0.15f,
                    )
                ),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(
                    contentWindowInsets
                ),
        ) {
            content()
        }
    }
}

// ──────────────────────────────────────────────
// Modal sidebar — existing drawer behavior
// ──────────────────────────────────────────────

@Composable
private fun AdaptiveModalSidebarLayout(
    drawerOpen: Boolean,
    onDrawerClose: () -> Unit,
    onDrawerOpen: () -> Unit,
    gesturesEnabled: Boolean,
    sidebarWidth: Dp,
    sidebarWindowInsets: WindowInsets,
    contentWindowInsets: WindowInsets,
    sidebarContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val drawerState = rememberDrawerState(
        initialValue = if (drawerOpen) {
            DrawerValue.Open
        } else {
            DrawerValue.Closed
        },
    )

    val currentDrawerOpen by rememberUpdatedState(
        drawerOpen
    )

    val currentOnClose by rememberUpdatedState(
        onDrawerClose
    )

    val currentOnOpen by rememberUpdatedState(
        onDrawerOpen
    )

    // System back must close the drawer before
    // allowing the parent page to handle navigation.
    BackHandler(
        enabled = drawerOpen || drawerState.isOpen,
    ) {
        currentOnClose()
    }

    // Caller -> drawer.

    LaunchedEffect(drawerOpen) {
        if (drawerOpen) {
            drawerState.open()
        } else {
            drawerState.close()
        }
    }

    // Drawer -> caller.
    // Handles gesture and internal drawer dismissals.

    LaunchedEffect(drawerState) {
        snapshotFlow {
            drawerState.currentValue
        }
            .drop(1)
            .collect { value ->
                when (value) {
                    DrawerValue.Open -> {
                        if (!currentDrawerOpen) {
                            currentOnOpen()
                        }
                    }

                    DrawerValue.Closed -> {
                        if (currentDrawerOpen) {
                            currentOnClose()
                        }
                    }
                }
            }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = gesturesEnabled,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor =
                    MaterialTheme.colorScheme.background,
                windowInsets = WindowInsets(0),
                modifier = Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(
                            sidebarWindowInsets
                        ),
                ) {
                    sidebarContent()
                }
            }
        },
        modifier = modifier,
        content = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        contentWindowInsets
                    ),
            ) {
                content()
            }
        },
    )
}