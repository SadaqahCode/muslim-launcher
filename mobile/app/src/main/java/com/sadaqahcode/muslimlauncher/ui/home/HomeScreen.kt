package com.sadaqahcode.muslimlauncher.ui.home

import android.annotation.SuppressLint
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.MainActivity
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus
import com.sadaqahcode.muslimlauncher.domain.model.ToolId
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenTopPadding
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.components.AppContextMenu
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarHost
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import com.sadaqahcode.muslimlauncher.ui.drawer.AppDrawer
import com.sadaqahcode.muslimlauncher.ui.drawer.rememberDrawerSheetState
import com.sadaqahcode.muslimlauncher.ui.home.helper.ScreenLockAccess
import com.sadaqahcode.muslimlauncher.ui.home.components.AccessibilityFallbackDialog
import com.sadaqahcode.muslimlauncher.ui.home.components.BottomBar
import com.sadaqahcode.muslimlauncher.ui.home.components.HomeContentLandscape
import com.sadaqahcode.muslimlauncher.ui.home.components.HomeContentPortrait
import com.sadaqahcode.muslimlauncher.ui.home.helper.ShadeOpenResult
import com.sadaqahcode.muslimlauncher.ui.home.helper.openNotificationShade
import com.sadaqahcode.muslimlauncher.ui.home.helper.shadeSwipeGesture
import com.sadaqahcode.muslimlauncher.ui.home.strings.rememberHomeSnackbarStrings
import com.sadaqahcode.muslimlauncher.ui.theme.ProvideLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import com.sadaqahcode.muslimlauncher.ui.tools.ToolsPage
import com.sadaqahcode.muslimlauncher.ui.widgets.WidgetPage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private enum class HomePage { Widgets, Home, Tools }

private val SHADE_SWIPE_THRESHOLD = 80.dp
private const val SHEET_PROGRESS_EPSILON = 0.01f
private const val DEFAULT_LAUNCHER_PROMPT_DELAY_MS = 400L

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onOpenSettings: () -> Unit,
    onStartIbadah: () -> Unit,
    onOpenSalatSetup: () -> Unit,
    onOpenHijriSetup: () -> Unit,
    onOpenTool: (
        toolId: ToolId,
        wallpaperIsDark: Boolean,
        wallpaperTextMode: WallpaperTextMode,
        needsHalo: Boolean,
        adaptToWallpaper: Boolean,
    ) -> Unit,
    optionalUpdateContent: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val context = LocalContext.current
    val shadeStartingMessage = stringResource(R.string.home_shade_starting)
    val deviceAdminExplanation = stringResource(R.string.home_device_admin_explanation)
    val lockSetupError = stringResource(R.string.double_tap_lock_setup_error)
    val scope = rememberCoroutineScope()

    val screen = rememberScreenLayout()
    val compactHome = !screen.isLargeLandscape && screen.shortSide < 600f
    val heroTopPadding = (screen.heightDp * 0.035f).dp.coerceIn(16.dp, 36.dp)

    val heroState by viewModel.heroState.collectAsStateWithLifecycle()
    val homeApps by viewModel.homeApps.collectAsStateWithLifecycle()
    val dockApps by viewModel.dockAppList.collectAsStateWithLifecycle()
    val drawerApps by viewModel.drawerApps.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val userSettings by viewModel.settings.collectAsStateWithLifecycle()
    val wallpaperIsDark by viewModel.wallpaperIsDark.collectAsStateWithLifecycle()

    val showDialog by viewModel.showAccessibilityDialog.collectAsState()
    val dialogKind by viewModel.dialogKind.collectAsState()
    val accessibilityEnabled by viewModel.accessibilityEnabled.collectAsState()
    val deviceAdminEnabled by viewModel.deviceAdminEnabled.collectAsState()

    val drawerVisible by viewModel.drawerVisible.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedApp by viewModel.selectedApp.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    val hasWorkProfile by viewModel.hasWorkProfile.collectAsStateWithLifecycle()
    val isWorkPaused by viewModel.isWorkPaused.collectAsStateWithLifecycle()
    val workApps by viewModel.workApps.collectAsStateWithLifecycle()
    val personalApps by viewModel.personalApps.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val isResumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    val defaultLauncherStatus by viewModel.defaultLauncherStatus
        .collectAsStateWithLifecycle()

    var defaultLauncherPromptShown by rememberSaveable {
        androidx.compose.runtime.mutableStateOf(false)
    }

    val sheet = rememberDrawerSheetState(
        open = drawerVisible,
        onOpenRequested = viewModel::openDrawer,
        onCloseRequested = viewModel::closeDrawer,
    )
    val drawerShown by remember { derivedStateOf { sheet.progress > 0f } }
    val drawerModal = drawerShown || drawerVisible

    val screenTopPadding = ScreenTopPadding.resolve(screen)

    LaunchedEffect(screen.widthDp, screen.heightDp) {
        viewModel.onScreenSizeChanged(screen.widthDp, screen.heightDp)
    }

    val languageCode = userSettings.language.code
    val onDoubleTapHome = (viewModel::onDoubleTapHome).takeIf { userSettings.doubleTapLockEnabled }
    val widgetsInPager = userSettings.widgetPageEnabled && !screen.isLargeLandscape
    val toolsInHome = !userSettings.widgetPageEnabled && screen.isLargeLandscape
    val pages = remember(widgetsInPager, toolsInHome) {
        buildList {
            if (widgetsInPager) add(HomePage.Widgets)
            add(HomePage.Home)
            if (!toolsInHome) add(HomePage.Tools)
        }
    }
    val homePageIndex = pages.indexOf(HomePage.Home)
    var selectedPage by rememberSaveable {
        androidx.compose.runtime.mutableStateOf(HomePage.Home)
    }
    val pagerState = key(pages.size) {
        rememberPagerState(
            initialPage = pages.indexOf(selectedPage).takeIf { it >= 0 } ?: homePageIndex,
            pageCount = { pages.size },
        )
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pages.getOrNull(pagerState.settledPage) }
            .collect { if (it != null) selectedPage = it }
    }

    // i18n
    val snackbarStrings = rememberHomeSnackbarStrings()
    val currentSnackbarStrings by rememberUpdatedState(snackbarStrings)

    val messageText = message?.let {
        if (it.maxPinned == null) stringResource(it.resId)
        else stringResource(it.resId, it.maxPinned)
    }
    LaunchedEffect(message, messageText) {
        messageText?.let {
            snackbarHostState.showLauncherSnackbar(it, LauncherSnackbarType.Info)
            viewModel.consumeMessage()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshAccessibilityState()
        viewModel.refreshWorkProfileState()
        viewModel.refreshDefaultLauncherState()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.invalidateDefaultLauncherState()
    }

    val activity = LocalActivity.current as? MainActivity
    val defaultLauncherPromptAllowed =
        activity?.defaultLauncherPromptAllowed?.collectAsStateWithLifecycle()?.value == true
    val homePressCount = activity?.homePressCount?.collectAsStateWithLifecycle()?.value ?: 0L
    var lastHandledHomePress by remember { mutableLongStateOf(homePressCount) }

    LaunchedEffect(homePressCount) {
        if (homePressCount > lastHandledHomePress) {
            lastHandledHomePress = homePressCount
            if (viewModel.drawerVisible.value || sheet.progress > 0f) sheet.close()
            if (viewModel.selectedApp.value != null) viewModel.dismissMenu()
            if (pagerState.currentPage != homePageIndex) pagerState.scrollToPage(homePageIndex)
        }
    }

    // Offer setup when the user opens the app from the launcher icon.
    LaunchedEffect(
        isResumed,
        defaultLauncherPromptAllowed,
        defaultLauncherStatus,
        pagerState.currentPage,
        homePageIndex,
        drawerVisible,
        drawerShown,
        selectedApp,
        showDialog,
    ) {
        if (defaultLauncherStatus == DefaultLauncherStatus.Default) {
            defaultLauncherPromptShown = false
            return@LaunchedEffect
        }

        if (activity == null || !isResumed ||
            !defaultLauncherPromptAllowed ||
            defaultLauncherStatus != DefaultLauncherStatus.NotDefault ||
            pagerState.currentPage != homePageIndex ||
            drawerVisible ||
            drawerShown ||
            selectedApp != null ||
            showDialog ||
            defaultLauncherPromptShown
        ) return@LaunchedEffect

        delay(DEFAULT_LAUNCHER_PROMPT_DELAY_MS.milliseconds)

        // Check live values again after the delay.
        if (!activity.defaultLauncherPromptAllowed.value ||
            !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        ) {
            return@LaunchedEffect
        }

        if (pagerState.currentPage != homePageIndex ||
            viewModel.drawerVisible.value ||
            sheet.progress > SHEET_PROGRESS_EPSILON ||
            viewModel.selectedApp.value != null ||
            viewModel.showAccessibilityDialog.value
        ) return@LaunchedEffect

        if (viewModel.detectDefaultLauncher() != DefaultLauncherStatus.NotDefault) {
            viewModel.refreshDefaultLauncherState()
            return@LaunchedEffect
        }

        if (snackbarHostState.currentSnackbarData != null) return@LaunchedEffect

        defaultLauncherPromptShown = true

        snackbarHostState.showLauncherSnackbar(
            message = currentSnackbarStrings.defaultLauncherMsg,
            actionLabel = currentSnackbarStrings.defaultLauncherAction,
            onAction = {
                if (activity.defaultLauncherPromptAllowed.value &&
                    lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
                    viewModel.detectDefaultLauncher() == DefaultLauncherStatus.NotDefault
                ) {
                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
            },
        )
    }

    BackHandler(enabled = true) {
        when {
            selectedApp != null -> viewModel.dismissMenu()
            drawerModal -> sheet.close()
            pagerState.currentPage != homePageIndex ->
                scope.launch { pagerState.animateScrollToPage(homePageIndex) }
            else -> {
                // Unknown or transient results must not background the launcher.
                if (viewModel.defaultLauncherStatus.value == DefaultLauncherStatus.NotDefault &&
                    viewModel.detectDefaultLauncher() == DefaultLauncherStatus.NotDefault
                ) {
                    activity?.moveTaskToBack(true)
                }
            }
        }
    }

    val homeNestedScroll = remember(sheet, pagerState, pages) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (pages.getOrNull(pagerState.currentPage) == HomePage.Tools) return Offset.Zero
                if (source == NestedScrollSource.UserInput &&
                    available.y < 0f &&
                    sheet.progress < 1f
                ) {
                    val used = sheet.dragBy(-available.y)
                    return Offset(0f, -used)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity,
            ): Velocity {
                if (pages.getOrNull(pagerState.currentPage) == HomePage.Tools) return Velocity.Zero
                if (sheet.progress > 0f) {
                    sheet.settle(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val homeGestures = Modifier
        .nestedScroll(homeNestedScroll)
        .shadeSwipeGesture(
            threshold = SHADE_SWIPE_THRESHOLD,
            isGatingOk = {
                pages.getOrNull(pagerState.currentPage) != HomePage.Tools &&
                        !drawerVisible &&
                        selectedApp == null &&
                        sheet.progress <= SHEET_PROGRESS_EPSILON
            },
            onSwipeTriggered = {
                when (openNotificationShade(context)) {
                    ShadeOpenResult.OpenedSilently,
                    ShadeOpenResult.OpenedViaAccessibility -> Unit

                    ShadeOpenResult.NeedsAccessibilityPermission,
                    ShadeOpenResult.Failed -> {
                        viewModel.requestShadeAccessibility()
                    }

                    ShadeOpenResult.EnabledButNotBound -> {
                        scope.launch {
                            snackbarHostState.showLauncherSnackbar(
                                shadeStartingMessage,
                                LauncherSnackbarType.Warning,
                            )
                        }
                    }
                }
            }
        )
    val homePaneGestures = if (toolsInHome) homeGestures else Modifier

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { sheet.heightPx = it.height.toFloat() }
            .then(if (toolsInHome) Modifier else homeGestures)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .then(
                    if (drawerModal) {
                        Modifier.focusProperties { canFocus = false }
                            .semantics { hideFromAccessibility() }
                    } else Modifier,
                )
                .graphicsLayer {
                    val p = sheet.progress
                    val s = 1f - p * 0.04f
                    scaleX = s
                    scaleY = s
                    translationY = p * 12.dp.toPx()
                    clip = p > 0f
                    shape = RoundedCornerShape((p * 24).dp)
                }
        ) {
            Wallpaper(settings = userSettings, modifier = Modifier.fillMaxSize())

            Scaffold(containerColor = Color.Transparent) { innerPadding ->
                val contentModifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)

                BoxWithConstraints(contentModifier) {
                    val boxWidth = maxWidth
                    val showBottomBar = pages.getOrNull(pagerState.currentPage) != HomePage.Tools

                    val barHorizontalShift = when {
                        screen.isLandscape && !screen.isLargeLandscape &&
                                pagerState.currentPage == homePageIndex ->
                            boxWidth * 0.15f
                        screen.isLandscape && screen.isLargeLandscape ->
                            boxWidth * 0.25f
                        else -> 0.dp
                    }
                    val barWidthFraction =
                        if (screen.isLandscape && pagerState.currentPage == homePageIndex) 0.25f else 0.85f

                    Box(Modifier.fillMaxSize()) {
                        HomePager(pagerState, pages) { page, destination ->
                            ProvideLegibleColors(
                                wallpaperIsDark = wallpaperIsDark,
                                mode = userSettings.wallpaperTextMode,
                                needsHalo = userSettings.wallpaperMode == WallpaperMode.Image,
                                adaptToWallpaper = userSettings.wallpaperMode != WallpaperMode.System,
                            ) {
                                val toolsContent: @Composable (Boolean) -> Unit = { embedded ->
                                    ToolsPage(
                                        textScale = userSettings.textSize,
                                        paddingTop = screenTopPadding,
                                        paddingTopEnabled = userSettings.paddingTopEnabled,
                                        languageCode = languageCode,
                                        useCollapsingBar = !screen.isLandscape || screen.isLargeLandscape,
                                        onBack = if (embedded) null else {
                                            { scope.launch { pagerState.animateScrollToPage(homePageIndex) } }
                                        },
                                        onDoubleTapHome = onDoubleTapHome,
                                        onOpenTool = { toolId ->
                                            onOpenTool(
                                                toolId,
                                                wallpaperIsDark,
                                                userSettings.wallpaperTextMode,
                                                userSettings.wallpaperMode == WallpaperMode.Image,
                                                userSettings.wallpaperMode != WallpaperMode.System,
                                            )
                                        },
                                        pageActive = pagerState.currentPage == page,
                                    )
                                }

                                when (destination) {
                                    HomePage.Home -> {
                                        val content = if (screen.isLandscape) {
                                            @Composable {
                                                HomeContentLandscape(
                                                    modifier = Modifier.fillMaxSize(),
                                                    compact = compactHome,
                                                    maxWidth = screen.contentMaxWidth,
                                                    heroTopPadding = heroTopPadding,
                                                    heroState = heroState,
                                                    homeApps = homeApps,
                                                    dockApps = dockApps,
                                                    loading = loading,
                                                    settings = userSettings,
                                                    onDoubleTapHome = onDoubleTapHome,
                                                    onOpenSettings = onOpenSettings,
                                                    onStartIbadah = onStartIbadah,
                                                    onOpenSalatSetup = onOpenSalatSetup,
                                                    onOpenHijriSetup = onOpenHijriSetup,
                                                    onRetryCalendar = viewModel::retryCalendar,
                                                    onLaunch = viewModel::launch,
                                                    onAppLongClick = viewModel::selectAppForMenu,
                                                    onOpenDrawer = viewModel::openDrawer,
                                                    isGatingOk = {
                                                        selectedApp == null &&
                                                                !drawerVisible &&
                                                                pagerState.currentPage == homePageIndex
                                                    },
                                                    homePaneModifier = homePaneGestures,
                                                    startPaneContent = when {
                                                        toolsInHome -> (@Composable { toolsContent(true) })
                                                        screen.isLargeLandscape -> (@Composable {
                                                            WidgetPage(
                                                                onBack = {},
                                                                paddingTop = screenTopPadding,
                                                                paddingTopEnabled = userSettings.paddingTopEnabled,
                                                                useCollapsingBar = !(screen.isLandscape && !screen.isLargeLandscape),
                                                                showIconBack = false,
                                                                onDoubleTapHome = onDoubleTapHome,
                                                                topTransparent = screen.topTransparent,
                                                                pageActive = pagerState.currentPage == homePageIndex,
                                                            )
                                                        })
                                                        else -> null
                                                    },
                                                )
                                            }
                                        } else {
                                            @Composable {
                                                HomeContentPortrait(
                                                    modifier = Modifier.fillMaxSize(),
                                                    compact = compactHome,
                                                    maxWidth = screen.contentMaxWidth,
                                                    heroTopPadding = heroTopPadding,
                                                    heroState = heroState,
                                                    homeApps = homeApps,
                                                    dockApps = dockApps,
                                                    loading = loading,
                                                    settings = userSettings,
                                                    onDoubleTapHome = onDoubleTapHome,
                                                    onOpenSettings = onOpenSettings,
                                                    onStartIbadah = onStartIbadah,
                                                    onOpenSalatSetup = onOpenSalatSetup,
                                                    onOpenHijriSetup = onOpenHijriSetup,
                                                    onRetryCalendar = viewModel::retryCalendar,
                                                    onLaunch = viewModel::launch,
                                                    onAppLongClick = viewModel::selectAppForMenu,
                                                    onOpenDrawer = viewModel::openDrawer,
                                                    isGatingOk = {
                                                        selectedApp == null &&
                                                                !drawerVisible &&
                                                                pagerState.currentPage == homePageIndex
                                                    },
                                                )
                                            }
                                        }
                                        val homeAlpha by animateFloatAsState(
                                            targetValue = if (drawerVisible) 0f else 1f,
                                            animationSpec = tween(250),
                                            label = "homeAlpha",
                                        )

                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .alpha(homeAlpha)
                                        ) {
                                            content()
                                        }
                                    }

                                    HomePage.Tools -> toolsContent(false)

                                    HomePage.Widgets -> {
                                        val widgetAlpha by animateFloatAsState(
                                            targetValue = if (drawerVisible) 0f else 1f,
                                            animationSpec = tween(250),
                                            label = "widgetAlpha",
                                        )

                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .alpha(widgetAlpha)
                                        ) {
                                            WidgetPage(
                                                onBack = {
                                                    scope.launch { pagerState.animateScrollToPage(homePageIndex) }
                                                },
                                                paddingTop = screenTopPadding,
                                                topTransparent = screen.topTransparent,
                                                paddingTopEnabled = userSettings.paddingTopEnabled,
                                                useCollapsingBar = !(screen.isLandscape && !screen.isLargeLandscape),
                                                onDoubleTapHome = onDoubleTapHome,
                                                pageActive = pagerState.currentPage == page,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showBottomBar) {
                            ProvideLegibleColors(
                                wallpaperIsDark = wallpaperIsDark,
                                mode = userSettings.wallpaperTextMode,
                                needsHalo = userSettings.wallpaperMode == WallpaperMode.Image,
                                adaptToWallpaper = userSettings.wallpaperMode != WallpaperMode.System,
                            ) {
                                BottomBar(
                                    onOpenDrawer = viewModel::openDrawer,
                                    animate = !drawerShown,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .offset(x = barHorizontalShift)
                                        .fillMaxWidth(barWidthFraction)
                                        .padding(bottom = if (compactHome) 8.dp else 16.dp)
                                        .height(22.dp)
                                        .then(homePaneGestures),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (drawerModal) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.commons_close),
                        onClick = sheet::close,
                    ),
            )
        }

        if (drawerShown) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = (1f - sheet.progress) * size.height
                        alpha = (sheet.progress * 3f).coerceIn(0f, 1f)
                    }
            ) {
                ProvideLegibleColors(
                    wallpaperIsDark = wallpaperIsDark,
                    mode = userSettings.wallpaperTextMode,
                    needsHalo = userSettings.wallpaperMode == WallpaperMode.Image,
                    adaptToWallpaper = userSettings.wallpaperMode != WallpaperMode.System,
                ) {
                    AppDrawer(
                        apps = drawerApps,
                        query = searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onAppClick = viewModel::launch,
                        onAppLongClick = viewModel::selectAppForMenu,
                        onClose = sheet::close,
                        sheet = sheet,
                        settings = userSettings,
                        hasWorkProfile = hasWorkProfile,
                        isWorkPaused = isWorkPaused,
                        workApps = workApps,
                        personalApps = personalApps,
                        topTransparent = screen.topTransparent,
                        onToggleWorkPaused = viewModel::toggleWorkPaused,
                    )
                }
            }
        }

        selectedApp?.let { app ->
            AppContextMenu(
                app = app,
                isFavorite = app.isPinned,
                isInDock = app.isDocked,
                onDismiss = viewModel::dismissMenu,
                settings = userSettings,
                onToggleFavorite = { viewModel.toggleFavorite(app) },
                onToggleDock = { viewModel.toggleDock(app) },
                onCategorySelect = { cat -> viewModel.setCategory(app, cat) },
                onAppInfo = { viewModel.openAppInfo(app) },
                onUninstall = { viewModel.requestUninstall(app) },
            )
        }

        LauncherSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 52.dp)
                .zIndex(100f),
        )
    }

    if (showDialog) {
        AccessibilityFallbackDialog(
            onDismiss = { viewModel.dismissAccessibilityDialog() },
            onOpenSettings = { viewModel.onAccessibilityDialogConfirm() },
            onConfigureLock = { method ->
                viewModel.setScreenLockMethod(method)
                if (!ScreenLockAccess.openSetup(context, method, deviceAdminExplanation)) {
                    Toast.makeText(context, lockSetupError, Toast.LENGTH_SHORT).show()
                }
            },
            kind = dialogKind,
            lockMethod = ScreenLockAccess.preferredMethod(
                userSettings.screenLockMethod,
                accessibilityEnabled,
                deviceAdminEnabled,
            ),
            isAccessibilityEnabled = accessibilityEnabled,
            isDeviceAdminEnabled = deviceAdminEnabled,
        )
    }

    if (isResumed && !drawerModal && !showDialog && selectedApp == null &&
        pagerState.settledPage == homePageIndex && !pagerState.isScrollInProgress
    ) {
        optionalUpdateContent()
    }
}

@Composable
private fun HomePager(
    state: PagerState,
    pages: List<HomePage>,
    content: @Composable (Int, HomePage) -> Unit,
) {
    // Recreate the pager layout with its state so its key map uses the same page list.
    key(pages.size) {
        HorizontalPager(
            state = state,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = pages.lastIndex,
            key = { pages[it].name },
            userScrollEnabled = pages.size > 1,
            flingBehavior = PagerDefaults.flingBehavior(
                state = state,
                snapAnimationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 700f,
                    visibilityThreshold = 0.001f,
                ),
            ),
        ) { page ->
            content(page, pages[page])
        }
    }
}