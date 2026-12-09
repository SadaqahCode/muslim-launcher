package com.sadaqahcode.muslimlauncher.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.ui.common.layout.AppBarPage
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenTopPadding
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.SettingsPageIntroduction
import com.sadaqahcode.muslimlauncher.ui.settings.components.appOpeningSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.appearanceSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.iconSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.languageSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.layoutSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.prayerHighlightSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.settingsOverview
import com.sadaqahcode.muslimlauncher.ui.settings.components.wallpaperSettings
import com.sadaqahcode.muslimlauncher.ui.theme.ProvideLegibleColors
import my.nanihadesuka.compose.LazyColumnScrollbar

private val ScreenGutter = 16.dp

// ──────────────────────────────────────────────
// Settings destinations
// ──────────────────────────────────────────────

internal enum class SettingsDestination(
    val title: String = "",
    val description: String = "",
) {
    Overview(
        title = "Settings",
        description = "",
    ),
    Appearance(
        title = "Appearance",
        description = "Personalize the theme and colors used throughout the launcher.",
    ),
    Wallpaper(
        title = "Wallpaper",
        description = "Customize your background and the readability of content over it.",
    ),
    Layout(
        title = "Home & app drawer",
        description = "Control how apps are arranged and how screen space is used.",
    ),
    PrayerHighlight,
    AppOpening,
    Icons(
        title = "Icons & labels",
        description = "Customize the appearance of app icons and their names.",
    ),
    Language(
        title = "Language",
        description = "Choose the language used throughout supported parts of the app.",
    ),
}

// ──────────────────────────────────────────────
// Settings screen
// ──────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenAppCategories: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val s by viewModel.settings.collectAsStateWithLifecycle()
    val openingPolicies by viewModel.appOpeningPolicies.collectAsStateWithLifecycle()

    val wallpaperApplying by viewModel.wallpaperApplying
        .collectAsStateWithLifecycle()
    var wallpaperDarkenPercent by remember(s.wallpaperDarkenPercent) {
        mutableIntStateOf(s.wallpaperDarkenPercent)
    }

    val context = LocalContext.current
    LaunchedEffect(context, viewModel) {
        viewModel.appOpeningPolicyFailures.collect {
            Toast.makeText(context, R.string.app_opening_settings_failed, Toast.LENGTH_SHORT).show()
        }
    }
    val colors = MaterialTheme.colorScheme
    val screen = rememberScreenLayout()

    var destination by rememberSaveable {
        mutableStateOf(SettingsDestination.Overview)
    }

    val isOverview =
        destination == SettingsDestination.Overview

    val overviewListState = rememberLazyListState()
    val layoutListState = rememberLazyListState()

    val detailListState = key(destination) {
        rememberLazyListState()
    }

    val listState = when (destination) {
        SettingsDestination.Overview -> overviewListState
        SettingsDestination.Layout -> layoutListState
        else -> detailListState
    }

    val scrollbar = rememberSoftScrollbarSettings()

    val atLeastAndroid12 =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val schemeBackground = "#%06X".format(
        0xFFFFFF and colors.background.toArgb(),
    )

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->

        if (uri != null) {

            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }

            viewModel.setWallpaperImageUri(
                uri.toString(),
            )
        }
    }

    val onBack: () -> Unit = {
        when (destination) {
            SettingsDestination.Overview -> onClose()
            SettingsDestination.PrayerHighlight -> { destination = SettingsDestination.Layout }
            else -> { destination = SettingsDestination.Overview }
        }
    }

    BackHandler(enabled = !isOverview, onBack = onBack)

    CompositionLocalProvider(LocalContentColor provides colors.onBackground) {
        ProvideLegibleColors(wallpaperIsDark = false, adaptToWallpaper = false, needsHalo = false) {
            key(destination) {
                AppBarPage(
                    title = {
                        Text(
                            text = when (destination) {
                                SettingsDestination.AppOpening -> stringResource(R.string.app_opening_settings_title)
                                SettingsDestination.PrayerHighlight -> stringResource(R.string.prayer_highlight_title)
                                else -> destination.title
                            },
                            style = s.textSize.scaled(MaterialTheme.typography.titleLarge),
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBackIos,
                                contentDescription = stringResource(R.string.location_setup_back),
                            )
                        }
                    },
                    useCollapsingBar = !screen.isLandscape || screen.isLargeLandscape,
                    paddingTop = ScreenTopPadding.resolve(screen),
                    paddingTopEnabled = s.paddingTopEnabled,
                    wrapperModifier = Modifier.background(colors.background),
                    contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
                    showLoadingIndicator = destination == SettingsDestination.Wallpaper && wallpaperApplying,
                ) { innerPadding ->
                    LazyColumnScrollbar(
                        state = listState,
                        settings = scrollbar,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                    ) {

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = ScreenGutter,
                                end = ScreenGutter,
                                top = 8.dp,
                                bottom = 32.dp,
                            ),
                            verticalArrangement =
                                Arrangement.spacedBy(24.dp),
                        ) {

                            if (!isOverview) {

                                item(key = "introduction") {

                                    SettingsPageIntroduction(
                                        description = when (destination) {
                                            SettingsDestination.AppOpening ->
                                                stringResource(R.string.app_opening_settings_description)
                                            SettingsDestination.PrayerHighlight ->
                                                stringResource(R.string.prayer_highlight_description)
                                            else -> destination.description
                                        },
                                    )
                                }
                            }

                            when (destination) {
                                SettingsDestination.Overview -> settingsOverview(
                                    s = s,
                                    onNavigate = { destination = it },
                                    onOpenLicenses = onOpenLicenses,
                                    colors = colors,
                                )

                                SettingsDestination.Appearance -> appearanceSettings(
                                    s = s,
                                    viewModel = viewModel,
                                    atLeastAndroid12 = atLeastAndroid12,
                                )

                                SettingsDestination.Wallpaper -> wallpaperSettings(
                                    s = s,
                                    viewModel = viewModel,
                                    atLeastAndroid12 = atLeastAndroid12,
                                    darkenPercent = wallpaperDarkenPercent,
                                    onDarkenPercentChange = { wallpaperDarkenPercent = it },
                                    onDarkenPercentChangeFinished = {
                                        viewModel.setWallpaperDarkenPercent(wallpaperDarkenPercent)
                                    },
                                    schemeBackground = schemeBackground,
                                    colors = colors,
                                    onPickImage = {
                                        imagePicker.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                                            ),
                                        )
                                    },
                                )

                                SettingsDestination.Layout -> layoutSettings(
                                    s = s,
                                    viewModel = viewModel,
                                    onOpenPrayerHighlight = { destination = SettingsDestination.PrayerHighlight },
                                )

                                SettingsDestination.PrayerHighlight -> prayerHighlightSettings(
                                    durations = s.prayerHighlightDurations,
                                    onChange = viewModel::setPrayerHighlightDuration,
                                )

                                SettingsDestination.AppOpening -> appOpeningSettings(
                                    policies = openingPolicies,
                                    settings = s,
                                    onChange = viewModel::setAppOpeningPolicy,
                                    onChangeDayPart = viewModel::setAppOpeningDayPartStart,
                                    onChangeMessageStyle = viewModel::setAppOpeningMessageStyle,
                                    onResetDayParts = viewModel::resetAppOpeningDaySchedule,
                                    onReset = viewModel::resetAppOpeningPolicies,
                                    onOpenCategories = onOpenAppCategories,
                                )

                                SettingsDestination.Icons -> iconSettings(
                                    s = s,
                                    viewModel = viewModel,
                                )

                                SettingsDestination.Language -> languageSettings(
                                    s = s,
                                    viewModel = viewModel,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
