package com.sadaqahcode.muslimlauncher.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.repository.CalendarRefreshResult
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import com.sadaqahcode.muslimlauncher.ui.calendar.CalendarSetupScreen
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import com.sadaqahcode.muslimlauncher.ui.home.HomeScreen
import com.sadaqahcode.muslimlauncher.ui.home.HomeViewModel
import com.sadaqahcode.muslimlauncher.ui.home.components.AppOpeningConfirmationDialog
import com.sadaqahcode.muslimlauncher.ui.ibadah.DndFailure
import com.sadaqahcode.muslimlauncher.ui.ibadah.IbadahDndScreen
import com.sadaqahcode.muslimlauncher.ui.ibadah.IbadahHomeScreen
import com.sadaqahcode.muslimlauncher.ui.ibadah.IbadahModeViewModel
import com.sadaqahcode.muslimlauncher.ui.ibadah.IbadahToolsScreen
import com.sadaqahcode.muslimlauncher.ui.location.LocationSetupRoute
import com.sadaqahcode.muslimlauncher.ui.settings.AppCategoriesScreen
import com.sadaqahcode.muslimlauncher.ui.settings.LicensesScreen
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsScreen
import com.sadaqahcode.muslimlauncher.ui.tools.detail.ToolDetailActivity
import com.sadaqahcode.muslimlauncher.ui.update.AppUpdateDialog
import com.sadaqahcode.muslimlauncher.ui.update.AppUpdateViewModel
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun AppNavHost(
    homePressCount: StateFlow<Long>,
    appUpdateViewModel: AppUpdateViewModel,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val homeSnackbar = remember { SnackbarHostState() }
    val toolLaunchSurfaceColor = MaterialTheme.colorScheme.surface.toArgb()

    val navController = rememberNavController()
    val ibadahViewModel: IbadahModeViewModel = hiltViewModel()
    val ibadahSettings by ibadahViewModel.settings.collectAsStateWithLifecycle()
    val homeStateHolder = rememberSaveableStateHolder()
    var dismissedUpdateRelease by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(ibadahViewModel, context) {
        ibadahViewModel.failures.collect {
            Toast.makeText(context, R.string.ibadah_mode_update_failed, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(ibadahViewModel, context, resources) {
        ibadahViewModel.dndFailures.collect { failure ->
            when (failure) {
                DndFailure.Update -> Toast.makeText(
                    context,
                    resources.getString(R.string.ibadah_dnd_update_failed),
                    Toast.LENGTH_SHORT,
                ).show()
                DndFailure.Cleanup -> homeSnackbar.showLauncherSnackbar(
                    message = resources.getString(R.string.ibadah_dnd_cleanup_failed),
                    type = LauncherSnackbarType.Warning,
                    actionLabel = resources.getString(R.string.accessibility_dialog_open_settings),
                    duration = SnackbarDuration.Long,
                    onAction = { context.openIbadahSettings("android.settings.ZEN_MODE_SETTINGS") },
                )
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        ibadahViewModel.refreshSystemStatus()
    }

    // ──────────────────────────────────────────
    // System HOME intent
    // ──────────────────────────────────────────

    LaunchedEffect(
        navController,
        homePressCount,
    ) {

        var lastSeen = homePressCount.value

        homePressCount.collect { count ->

            if (count != lastSeen) {

                lastSeen = count

                navController.popBackStack(
                    AppRoutes.HOME,
                    inclusive = false,
                )
            }
        }
    }

    // ──────────────────────────────────────────
    // Launcher navigation
    // ──────────────────────────────────────────

    NavHost(
        navController = navController,

        startDestination = AppRoutes.HOME,

        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background,
            ),

        enterTransition = {
            fadeIn(
                animationSpec = tween(220),
            ) + slideInHorizontally(
                animationSpec = tween(
                    260,
                    easing = FastOutSlowInEasing,
                ),
                initialOffsetX = { it / 12 },
            )
        },

        exitTransition = {
            fadeOut(
                animationSpec = tween(180),
            )
        },

        popEnterTransition = {
            fadeIn(
                animationSpec = tween(220),
            )
        },

        popExitTransition = {
            fadeOut(
                animationSpec = tween(200),
            ) + slideOutHorizontally(
                animationSpec = tween(
                    260,
                    easing = FastOutSlowInEasing,
                ),
                targetOffsetX = { it / 12 },
            )
        },
    ) {

        // ──────────────────────────────────────
        // Home
        // ──────────────────────────────────────

        composable(
            AppRoutes.HOME,
        ) {

            val vm: HomeViewModel =
                hiltViewModel()

            val mode = ibadahSettings
            val openingConfirmation by vm.appOpeningConfirmation.collectAsStateWithLifecycle()
            val updateCheck by appUpdateViewModel.state.collectAsStateWithLifecycle()
            val deferredRelease by appUpdateViewModel.deferredRequiredRelease.collectAsStateWithLifecycle()
            val currentUpdate = updateCheck
            val updateRelease = currentUpdate?.update?.decision?.release
            val requiresUpdate = currentUpdate?.promptPolicy == AppUpdatePolicy.Required &&
                updateRelease != deferredRelease
            val updateReleaseKey = updateRelease?.let {
                "${it.version}:${it.ptVersion}"
            }
            val optionalUpdate = currentUpdate?.takeIf {
                it.promptPolicy == AppUpdatePolicy.Optional && updateReleaseKey != dismissedUpdateRelease
            }

            LaunchedEffect(requiresUpdate) {
                if (requiresUpdate) vm.cancelAppOpening()
            }
            DisposableEffect(vm, mode?.active) {
                onDispose { vm.cancelAppOpening() }
            }
            LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                vm.cancelAppOpening()
            }
            LaunchedEffect(context, vm) {
                vm.appLaunchFailures.collect {
                    Toast.makeText(context, R.string.app_opening_launch_failed, Toast.LENGTH_SHORT).show()
                }
            }

            LaunchedEffect(vm, resources) {
                vm.calendarRefreshFeedback.collect { (kind, result) ->
                    val isSalat = kind == CalendarKind.Salat
                    val message = when (result) {
                        CalendarRefreshResult.NeedsLocation -> R.string.calendar_location_required
                        CalendarRefreshResult.LocationNotResolved -> R.string.calendar_salat_location_not_resolved
                        CalendarRefreshResult.NeedsProvider ->
                            if (isSalat) R.string.prayer_hero_salat_setup_needed else R.string.prayer_hero_hijri_setup_needed
                        CalendarRefreshResult.UnsupportedYear -> R.string.calendar_refresh_unsupported_year
                        CalendarRefreshResult.NoCoverage -> R.string.calendar_refresh_no_coverage
                        CalendarRefreshResult.Failed ->
                            if (isSalat) R.string.calendar_salat_apply_error else R.string.calendar_apply_error
                        CalendarRefreshResult.Updated -> return@collect
                    }
                    val needsLocation = result == CalendarRefreshResult.NeedsLocation ||
                        result == CalendarRefreshResult.LocationNotResolved
                    val actionLabel = when {
                        needsLocation -> R.string.location_setup_title
                        result == CalendarRefreshResult.Failed -> R.string.location_setup_retry
                        else -> R.string.calendar_change_source
                    }
                    homeSnackbar.showLauncherSnackbar(
                        message = resources.getString(message),
                        type = LauncherSnackbarType.Warning,
                        actionLabel = resources.getString(actionLabel),
                        duration = SnackbarDuration.Long,
                        onAction = {
                            when {
                                needsLocation -> navController.navigate(AppRoutes.LOCATION_SETUP) { launchSingleTop = true }
                                result == CalendarRefreshResult.Failed -> vm.retryCalendar(kind)
                                else -> navController.navigate("${AppRoutes.CALENDAR_SETUP}/${kind.name}") {
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }
            }

            when {
                mode == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                mode.active -> {
                    val hero by vm.heroState.collectAsStateWithLifecycle()
                    val apps by vm.ibadahApps.collectAsStateWithLifecycle()
                    val settings by vm.settings.collectAsStateWithLifecycle()
                    val systemStatus by ibadahViewModel.systemStatus.collectAsStateWithLifecycle()
                    IbadahHomeScreen(
                        hero = hero,
                        apps = apps,
                        snackbarHostState = homeSnackbar,
                        appKeys = mode.appKeys,
                        appSelectionInitialized = mode.appSelectionInitialized,
                        showGuide = !mode.onboardingDone && !requiresUpdate && openingConfirmation == null,
                        onGuideComplete = ibadahViewModel::completeOnboarding,
                        textScale = settings.textSize,
                        clockFormat = settings.clockFormat,
                        systemStatus = systemStatus,
                        onDndClick = {
                            if (systemStatus.dndAccessGranted) {
                                ibadahViewModel.toggleDnd()
                            } else {
                                navController.navigate(AppRoutes.IBADAH_DND) { launchSingleTop = true }
                            }
                        },
                        onBatterySaverClick = {
                            context.openIbadahSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                        },
                        onOpenSalatSetup = {
                            navController.navigate("${AppRoutes.CALENDAR_SETUP}/${CalendarKind.Salat.name}") {
                                launchSingleTop = true
                            }
                        },
                        onRetrySalat = { vm.retryCalendar(CalendarKind.Salat) },
                        onOpenTools = {
                            navController.navigate(AppRoutes.IBADAH_TOOLS) { launchSingleTop = true }
                        },
                        onLaunchApp = vm::launch,
                        onToggleApp = ibadahViewModel::toggleApp,
                        onSeedDefaultApps = ibadahViewModel::seedDefaultApps,
                        onEnd = { ibadahViewModel.setActive(false) },
                    )
                }

                else -> homeStateHolder.SaveableStateProvider("normal_home") {
                    HomeScreen(
                        viewModel = vm,
                        snackbarHostState = homeSnackbar,
                        onStartIbadah = { ibadahViewModel.setActive(true) },
                        optionalUpdateContent = {
                            if (optionalUpdate != null && openingConfirmation == null) {
                                AppUpdateDialog(
                                    check = optionalUpdate,
                                    onRefresh = appUpdateViewModel::refresh,
                                    onDismiss = { dismissedUpdateRelease = updateReleaseKey },
                                )
                            }
                        },

                        onOpenSettings = {

                            navController.navigate(
                                AppRoutes.SETTINGS,
                            ) {

                                launchSingleTop = true
                            }
                        },

                        onOpenSalatSetup = {
                            navController.navigate("${AppRoutes.CALENDAR_SETUP}/${CalendarKind.Salat.name}") {
                                launchSingleTop = true
                            }
                        },

                        onOpenHijriSetup = {
                            navController.navigate("${AppRoutes.CALENDAR_SETUP}/${CalendarKind.Hijri.name}") {
                                launchSingleTop = true
                            }
                        },

                        onOpenTool = {
                                toolId,
                                wallpaperIsDark,
                                wallpaperTextMode,
                                needsHalo,
                                adaptToWallpaper ->

                            ToolDetailActivity.open(
                                context = context,

                                toolId = toolId,

                                wallpaperIsDark =
                                    wallpaperIsDark,

                                wallpaperTextMode =
                                    wallpaperTextMode,

                                needsHalo =
                                    needsHalo,

                                adaptToWallpaper =
                                    adaptToWallpaper,
                                launchSurfaceColor = toolLaunchSurfaceColor,
                            )
                        },
                    )
                }
            }

            if (requiresUpdate && currentUpdate != null) {
                AppUpdateDialog(
                    check = currentUpdate,
                    onRefresh = appUpdateViewModel::refresh,
                    onDismiss = { updateRelease?.let(appUpdateViewModel::deferRequiredUpdate) },
                )
            } else if (mode != null) {
                openingConfirmation?.let { request ->
                    val settings by vm.settings.collectAsStateWithLifecycle()
                    AppOpeningConfirmationDialog(
                        request = request,
                        textScale = settings.textSize,
                        onDismiss = { vm.dismissAppOpening(request) },
                        onOpen = { vm.confirmAppOpening(request) },
                    )
                }
            }
        }

        // ──────────────────────────────────────
        // Settings
        // ──────────────────────────────────────

        composable(AppRoutes.IBADAH_TOOLS) { entry ->
            when (ibadahSettings?.active) {
                null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                false -> LaunchedEffect(entry) {
                    navController.popBackStack(AppRoutes.HOME, inclusive = false)
                }

                true -> {
                    val homeEntry = remember(entry) { navController.getBackStackEntry(AppRoutes.HOME) }
                    val vm: HomeViewModel = hiltViewModel(homeEntry)
                    val settings by vm.settings.collectAsStateWithLifecycle()
                    val wallpaperIsDark by vm.wallpaperIsDark.collectAsStateWithLifecycle()
                    IbadahToolsScreen(
                        textScale = settings.textSize,
                        onBack = { navController.popBackStack() },
                        onOpenTool = { toolId ->
                            ToolDetailActivity.open(
                                context = context,
                                toolId = toolId,
                                wallpaperIsDark = wallpaperIsDark,
                                wallpaperTextMode = settings.wallpaperTextMode,
                                needsHalo = settings.wallpaperMode == WallpaperMode.Image,
                                adaptToWallpaper = settings.wallpaperMode != WallpaperMode.System,
                                launchSurfaceColor = toolLaunchSurfaceColor,
                            )
                        },
                    )
                }
            }
        }

        composable(AppRoutes.IBADAH_DND) { entry ->
            when (ibadahSettings?.active) {
                null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                false -> LaunchedEffect(entry) {
                    navController.popBackStack(AppRoutes.HOME, inclusive = false)
                }

                true -> {
                    val homeEntry = remember(entry) { navController.getBackStackEntry(AppRoutes.HOME) }
                    val vm: HomeViewModel = hiltViewModel(homeEntry)
                    val settings by vm.settings.collectAsStateWithLifecycle()
                    val status by ibadahViewModel.systemStatus.collectAsStateWithLifecycle()
                    IbadahDndScreen(
                        status = status,
                        textScale = settings.textSize,
                        onBack = { navController.popBackStack() },
                        onOpenAccessSettings = {
                            context.openIbadahSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                        },
                        onToggleDnd = { ibadahViewModel.toggleDnd() },
                    )
                }
            }
        }

        composable("${AppRoutes.CALENDAR_SETUP}/{kind}") {
            CalendarSetupScreen(
                onBack = { navController.popBackStack() },
                onOpenLocation = {
                    navController.navigate(AppRoutes.LOCATION_SETUP) { launchSingleTop = true }
                },
            )
        }

        composable(AppRoutes.LOCATION_SETUP) {
            LocationSetupRoute(onBack = { navController.popBackStack() })
        }

        composable(
            AppRoutes.SETTINGS,
        ) {

            SettingsScreen(
                onOpenAppCategories = {
                    navController.navigate(AppRoutes.APP_CATEGORIES) { launchSingleTop = true }
                },
                onClose = {

                    navController.popBackStack()
                },

                onOpenLicenses = {

                    navController.navigate(
                        AppRoutes.LICENSES,
                    ) {

                        launchSingleTop = true
                    }
                },
            )
        }

        composable(AppRoutes.APP_CATEGORIES) { entry ->
            val homeEntry = remember(entry) { navController.getBackStackEntry(AppRoutes.HOME) }
            val viewModel: HomeViewModel = hiltViewModel(homeEntry)
            val apps by viewModel.appsWithPrefs.collectAsStateWithLifecycle()
            val loading by viewModel.loading.collectAsStateWithLifecycle()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            AppCategoriesScreen(
                apps = apps,
                loading = loading,
                settings = settings,
                onBack = { navController.popBackStack() },
                onMoveApps = viewModel::setAppCategories,
            )
        }

        // ──────────────────────────────────────
        // Open source licenses
        // ──────────────────────────────────────

        composable(
            AppRoutes.LICENSES,
        ) {

            LicensesScreen(
                onBack = {

                    navController.popBackStack()
                },
            )
        }
    }
}

private fun Context.openIbadahSettings(action: String) {
    try {
        startActivity(Intent(action))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.ibadah_system_settings_unavailable, Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(this, R.string.ibadah_system_settings_unavailable, Toast.LENGTH_SHORT).show()
    }
}