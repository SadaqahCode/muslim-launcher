package com.sadaqahcode.muslimlauncher.ui.ibadah

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.local.icon.toolIcon
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.domain.model.ToolId
import com.sadaqahcode.muslimlauncher.domain.model.ToolRegistry
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.home.PrayerHeroState
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahAppLimit
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahAppPicker
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahDetailBottomPadding
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahGuideTarget
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahHomeGrid
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahHomeOnboarding
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahHomeHeader
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahSystemActions
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahIcon
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahSurface
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahTile
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.ibadahDetailTopPadding
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.ibadahTileHeight
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.ibadahTileIconSize
import com.sadaqahcode.muslimlauncher.ui.tools.ToolsViewModel
import my.nanihadesuka.compose.LazyVerticalGridScrollbar

@Composable
internal fun IbadahHomeScreen(
    hero: PrayerHeroState,
    apps: List<LauncherApp>,
    appKeys: Set<String>,
    appSelectionInitialized: Boolean,
    showGuide: Boolean,
    onGuideComplete: () -> Unit,
    textScale: AppTextSize,
    clockFormat: ClockFormat,
    systemStatus: IbadahSystemStatus,
    snackbarHostState: SnackbarHostState,
    onDndClick: () -> Unit,
    onBatterySaverClick: () -> Unit,
    onOpenSalatSetup: () -> Unit,
    onRetrySalat: () -> Unit,
    onOpenTools: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onToggleApp: (String, Set<String>, Int) -> Unit,
    onSeedDefaultApps: suspend (List<LauncherApp>, Int) -> Unit,
    onEnd: () -> Unit,
) {
    BackHandler {}
    var choosingApps by rememberSaveable { mutableStateOf(false) }
    val guideBounds = remember { mutableStateMapOf<IbadahGuideTarget, Rect>() }
    val toolsRequester = remember { BringIntoViewRequester() }
    val appsRequester = remember { BringIntoViewRequester() }

    fun guideTargetModifier(target: IbadahGuideTarget): Modifier =
        if (showGuide) {
            Modifier.onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInRoot()
                if (bounds.isEmpty) guideBounds.remove(target) else guideBounds[target] = bounds
            }
        } else {
            Modifier
        }
    val sortedApps = remember(apps) { apps.sortedBy { it.label.lowercase() } }
    val selectedApps = remember(sortedApps, appKeys) { sortedApps.filter { it.key in appKeys } }
    val typography = MaterialTheme.typography

    val availableKeys = remember(apps) { apps.mapTo(mutableSetOf()) { it.key } }
    val screen = rememberScreenLayout()
    val compact = screen.heightDp < 540

    if (!appSelectionInitialized && apps.isNotEmpty()) {
        LaunchedEffect(apps) {
            onSeedDefaultApps(apps, IbadahAppLimit)
        }
    }

    Box(Modifier.fillMaxSize()) {
        IbadahSurface(snackbarHostState = snackbarHostState) {
            IbadahSystemActions(
                status = systemStatus,
                textScale = textScale,
                onDndClick = onDndClick,
                onBatterySaverClick = onBatterySaverClick,
                dndModifier = guideTargetModifier(IbadahGuideTarget.Dnd),
                batterySaverModifier = guideTargetModifier(IbadahGuideTarget.BatterySaver),
            )
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val viewportHeight = maxHeight
                val horizontalPadding = if (maxWidth < 480.dp) 12.dp else 20.dp
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = viewportHeight)
                        .padding(horizontal = horizontalPadding, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        if (compact) 8.dp else 16.dp,
                        Alignment.CenterVertically,
                    ),
                ) {
                    IbadahHomeHeader(
                        hero = hero,
                        textScale = textScale,
                        clockFormat = clockFormat,
                        compact = compact,
                        onOpenSalatSetup = onOpenSalatSetup,
                        onRetrySalat = onRetrySalat,
                    )
                    IbadahHomeGrid(
                        apps = selectedApps,
                        textScale = textScale,
                        onOpenTools = onOpenTools,
                        onLaunchApp = onLaunchApp,
                        onEditApps = { choosingApps = true },
                        toolsModifier = guideTargetModifier(IbadahGuideTarget.Tools).bringIntoViewRequester(toolsRequester),
                        editAppsModifier = guideTargetModifier(IbadahGuideTarget.Apps).bringIntoViewRequester(appsRequester),
                    )
                }
            }

            OutlinedButton(
                onClick = onEnd,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    .then(guideTargetModifier(IbadahGuideTarget.Exit)),
            ) {
                Text(stringResource(R.string.ibadah_mode_end), style = textScale.scaled(typography.labelLarge))
            }
        }

        if (showGuide && !choosingApps) {
            IbadahHomeOnboarding(
                bounds = guideBounds,
                bringIntoView = { target ->
                    when (target) {
                        IbadahGuideTarget.Tools -> toolsRequester.bringIntoView()
                        IbadahGuideTarget.Apps -> appsRequester.bringIntoView()
                        else -> Unit
                    }
                },
                onComplete = onGuideComplete,
            )
        }
    }

    if (choosingApps) {
        IbadahAppPicker(
            apps = sortedApps,
            appKeys = appKeys,
            selectedCount = selectedApps.size,
            appLimit = IbadahAppLimit,
            textScale = textScale,
            onToggleApp = { key -> onToggleApp(key, availableKeys, IbadahAppLimit) },
            onDismiss = { choosingApps = false },
        )
    }
}

@Composable
internal fun IbadahToolsScreen(
    textScale: AppTextSize,
    onBack: () -> Unit,
    onOpenTool: (ToolId) -> Unit,
    viewModel: ToolsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val tools = remember(prefs.order) {
        (prefs.order + ToolRegistry.defaultOrder).distinct().mapNotNull(ToolRegistry.byId::get)
    }
    val state = rememberLazyGridState()
    val screen = rememberScreenLayout()
    val compactTiles = screen.shortSide < 600f
    val tileHeight = ibadahTileHeight(textScale, compactTiles)
    val typography = MaterialTheme.typography
    val scrollbar = rememberSoftScrollbarSettings()

    IbadahSurface {
        ListItem(
            headlineContent = {
                Text(stringResource(R.string.ibadah_mode_tools), style = textScale.scaled(typography.titleLarge))
            },
            leadingContent = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBackIos, stringResource(R.string.location_setup_back))
                }
            },
        )
        LazyVerticalGridScrollbar(
            state = state,
            settings = scrollbar,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (compactTiles) 120.dp else 148.dp),
                state = state,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = if (compactTiles) 16.dp else 20.dp,
                    top = ibadahDetailTopPadding(screen.heightDp),
                    end = if (compactTiles) 16.dp else 20.dp,
                    bottom = IbadahDetailBottomPadding,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(tools, key = { it.id.key }) { tool ->
                    IbadahTile(
                        label = stringResource(tool.titleRes),
                        textScale = textScale,
                        onClick = { onOpenTool(tool.id) },
                        modifier = Modifier.fillMaxWidth().height(tileHeight),
                        compact = compactTiles,
                    ) {
                        IbadahIcon(toolIcon(tool.id), size = ibadahTileIconSize(compactTiles))
                    }
                }
            }
        }
    }
}
