package com.sadaqahcode.muslimlauncher.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.SettingsPageIntroduction
import com.sadaqahcode.muslimlauncher.ui.settings.components.appearanceSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.iconSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.languageSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.layoutSettings
import com.sadaqahcode.muslimlauncher.ui.settings.components.settingsOverview
import com.sadaqahcode.muslimlauncher.ui.settings.components.wallpaperSettings
import my.nanihadesuka.compose.LazyColumnScrollbar

private val ScreenGutter = 16.dp

// ──────────────────────────────────────────────
// Settings destinations
// ──────────────────────────────────────────────

internal enum class SettingsDestination(
    val title: String,
    val description: String,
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
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val s by viewModel.settings.collectAsStateWithLifecycle()

    val wallpaperApplying by viewModel.wallpaperApplying
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var destination by rememberSaveable {
        mutableStateOf(SettingsDestination.Overview)
    }

    val isOverview =
        destination == SettingsDestination.Overview

    val overviewListState = rememberLazyListState()

    val detailListState = key(destination) {
        rememberLazyListState()
    }

    val listState = if (isOverview) {
        overviewListState
    } else {
        detailListState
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

        if (isOverview) {
            onClose()
        } else {
            destination = SettingsDestination.Overview
        }
    }

    BackHandler(
        enabled = !isOverview,
    ) {
        destination = SettingsDestination.Overview
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {

        Scaffold(
            modifier = Modifier
                .widthIn(max = PageMaxWidthScreen)
                .fillMaxSize(),
            containerColor = colors.background,
            contentColor = colors.onBackground,
            topBar = {

                TopAppBar(
                    title = {
                        Text(
                            text = destination.title,
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    navigationIcon = {

                        if (!isOverview) {

                            IconButton(
                                onClick = onBack,
                            ) {
                                Icon(
                                    imageVector =
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Back",
                                )
                            }
                        }
                    },
                    actions = {

                        if (isOverview) {

                            IconButton(
                                onClick = onClose,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close settings",
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        scrolledContainerColor = colors.background,
                        titleContentColor = colors.onBackground,
                        navigationIconContentColor = colors.onBackground,
                        actionIconContentColor = colors.onBackground,
                    ),
                )
            },
        ) { innerPadding ->

            key(destination) {

                LazyColumnScrollbar(
                    state = listState,
                    settings = scrollbar,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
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
                                    description = destination.description,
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
                                wallpaperApplying = wallpaperApplying,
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
