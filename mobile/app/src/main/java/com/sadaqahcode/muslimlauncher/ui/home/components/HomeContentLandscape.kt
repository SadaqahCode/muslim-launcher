package com.sadaqahcode.muslimlauncher.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.ui.components.PinnedAppItem
import com.sadaqahcode.muslimlauncher.ui.home.PrayerHeroState
import com.sadaqahcode.muslimlauncher.ui.home.helper.doubleTapGesture
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors

@Composable
internal fun HomeContentLandscape(
    modifier: Modifier,
    maxWidth: Dp,
    heroTopPadding: Dp,
    compact: Boolean,
    heroState: PrayerHeroState,
    homeApps: List<LauncherApp>,
    dockApps: List<LauncherApp>,
    loading: Boolean,
    settings: UserSettings,
    onOpenSettings: () -> Unit,
    onStartIbadah: () -> Unit,
    onOpenSalatSetup: () -> Unit,
    onOpenHijriSetup: () -> Unit,
    onRetryCalendar: (CalendarKind) -> Unit,
    onLaunch: (LauncherApp) -> Unit,
    onAppLongClick: (LauncherApp) -> Unit,
    onDoubleTapHome: (() -> Unit)?,
    isGatingOk: () -> Boolean = { true },
    startPaneContent: (@Composable () -> Unit)? = null,
    homePaneModifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val lc = LocalLegibleColors.current
    val colors = MaterialTheme.colorScheme

    val heroContent: @Composable () -> Unit = {
        Box(Modifier.fillMaxWidth().padding(top = heroTopPadding)) {
            HeroSection(
                state = heroState,
                onOpenSettings = onOpenSettings,
                onStartIbadah = onStartIbadah,
                onOpenSalatSetup = onOpenSalatSetup,
                onOpenHijriSetup = onOpenHijriSetup,
                onRetryCalendar = onRetryCalendar,
                textScale = settings.textSize,
                compact = compact,
            )
        }
    }

    val pinnedContent: @Composable (Modifier) -> Unit = { gridModifier ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.homeColumns),
            state = gridState,
            modifier = gridModifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = if (compact) 12.dp else 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (loading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            } else if (homeApps.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyPinnedHint(textScale = settings.textSize,)
                }
            } else {
                items(
                    items = homeApps,
                    key = { "${it.packageName}|${it.userId}|${it.componentName}" },
                ) { app ->
                    PinnedAppItem(
                        app = app,
                        onClick = { onLaunch(app) },
                        onLongClick = { onAppLongClick(app) },
                        settings = settings,
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .widthIn(max = maxWidth)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .doubleTapGesture(onDoubleTap = onDoubleTapHome, isGatingOk = isGatingOk)
            ) {
                if (startPaneContent != null) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        startPaneContent()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(homePaneModifier)
                            .padding(horizontal = ContentGutter)
                            .padding(bottom = 12.dp),
                    ) {
                        heroContent()
                        pinnedContent(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = if (compact) 16.dp else ContentGutter)
                            .padding(bottom = 12.dp),
                    ) {
                        heroContent()
                    }

                    pinnedContent(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                if (dockApps.isNotEmpty()) {
                    DockRowLandscape(
                        modifier = homePaneModifier,
                        apps = dockApps,
                        slots = settings.dockSlots,
                        settings = settings,
                        onLaunch = onLaunch,
                        onAppLongClick = onAppLongClick,
                    )
                }
            }
        }
    }
}