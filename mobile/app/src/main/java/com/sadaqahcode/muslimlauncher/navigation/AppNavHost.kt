package com.sadaqahcode.muslimlauncher.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.ui.calendar.CalendarSetupScreen
import com.sadaqahcode.muslimlauncher.ui.home.HomeScreen
import com.sadaqahcode.muslimlauncher.ui.home.HomeViewModel
import com.sadaqahcode.muslimlauncher.ui.location.LocationSetupRoute
import com.sadaqahcode.muslimlauncher.ui.settings.LicensesScreen
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsScreen
import com.sadaqahcode.muslimlauncher.ui.tools.detail.ToolDetailActivity
import kotlinx.coroutines.flow.StateFlow

@Composable
fun AppNavHost(
    homePressCount: StateFlow<Long>,
) {
    val context = LocalContext.current

    val navController = rememberNavController()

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

            HomeScreen(
                viewModel = vm,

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
                    )
                },
            )
        }

        // ──────────────────────────────────────
        // Settings
        // ──────────────────────────────────────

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