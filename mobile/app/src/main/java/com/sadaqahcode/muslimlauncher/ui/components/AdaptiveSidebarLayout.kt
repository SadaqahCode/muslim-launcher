package com.sadaqahcode.muslimlauncher.ui.components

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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.drop

@Composable
fun AdaptiveSidebarLayout(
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
    modifier: Modifier = Modifier,
    gesturesEnabled: Boolean = true,
) {
    if (isTablet && permanentSidebar) {
        Row(modifier.fillMaxSize()) {
            Box(
                Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(sidebarWindowInsets),
            ) {
                sidebarContent()
            }

            Box(
                Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(
                        MaterialTheme.colorScheme.outline.copy(
                            alpha = 0.15f,
                        )
                    ),
            )

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .windowInsetsPadding(contentWindowInsets),
            ) {
                content()
            }
        }

        return
    }

    val drawerState = rememberDrawerState(
        initialValue = if (drawerOpen) {
            DrawerValue.Open
        } else {
            DrawerValue.Closed
        },
    )

    val currentDrawerOpen by rememberUpdatedState(drawerOpen)
    val currentOnClose by rememberUpdatedState(onDrawerClose)
    val currentOnOpen by rememberUpdatedState(onDrawerOpen)

    LaunchedEffect(drawerOpen) {
        if (drawerOpen) {
            drawerState.open()
        } else {
            drawerState.close()
        }
    }

    LaunchedEffect(drawerState) {
        snapshotFlow { drawerState.currentValue }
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
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(sidebarWindowInsets),
                ) {
                    sidebarContent()
                }
            }
        },
        modifier = modifier,
        content = content,
    )
}