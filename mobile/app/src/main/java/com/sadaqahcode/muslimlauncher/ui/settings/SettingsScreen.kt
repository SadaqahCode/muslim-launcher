@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.sadaqahcode.muslimlauncher.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.domain.model.AppIconShape
import com.sadaqahcode.muslimlauncher.domain.model.AppIconSize
import com.sadaqahcode.muslimlauncher.domain.model.AppItemLayout
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

private val ScreenGutter = 16.dp
private val RowGutter = 16.dp
private val GroupShape = RoundedCornerShape(24.dp)

// ──────────────────────────────────────────────
// Settings destinations
// ──────────────────────────────────────────────

private enum class SettingsDestination(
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

                            // ──────────────────────────────
                            // Settings overview
                            // ──────────────────────────────

                            SettingsDestination.Overview -> {

                                item(key = "overview-intro") {

                                    SettingsPageIntroduction(
                                        description =
                                            "Make Muslim Launcher look and work the way you prefer.",
                                    )
                                }

                                item(key = "personalization") {

                                    SettingsGroup(
                                        title = "Personalization",
                                    ) {

                                        SettingsNavigationRow(
                                            icon = Icons.Outlined.Palette,
                                            title = "Appearance",
                                            description =
                                                "Theme and interface colors",
                                            summary =
                                                "${s.darkMode.settingsLabel()} · " +
                                                        s.colorSource.settingsLabel(),
                                            onClick = {
                                                destination =
                                                    SettingsDestination.Appearance
                                            },
                                        )

                                        RowDivider()

                                        SettingsNavigationRow(
                                            icon = Icons.Outlined.Image,
                                            title = "Wallpaper",
                                            description =
                                                "Background, blur and text contrast",
                                            summary =
                                                s.wallpaperMode.settingsLabel(),
                                            onClick = {
                                                destination =
                                                    SettingsDestination.Wallpaper
                                            },
                                        )

                                        RowDivider()

                                        SettingsNavigationRow(
                                            icon = Icons.Outlined.GridView,
                                            title = "Home & app drawer",
                                            description =
                                                "App arrangement and screen spacing",
                                            summary =
                                                s.drawerLayout.settingsLabel(),
                                            onClick = {
                                                destination =
                                                    SettingsDestination.Layout
                                            },
                                        )

                                        RowDivider()

                                        SettingsNavigationRow(
                                            icon = Icons.Outlined.Apps,
                                            title = "Icons & labels",
                                            description =
                                                "Icon size, shape and app names",
                                            summary =
                                                "${s.iconSize.name.humanize()} · " +
                                                        s.iconShape.name.humanize(),
                                            onClick = {
                                                destination =
                                                    SettingsDestination.Icons
                                            },
                                        )
                                    }
                                }

                                item(key = "general") {

                                    SettingsGroup(
                                        title = "General",
                                    ) {

                                        SettingsNavigationRow(
                                            icon = Icons.Outlined.Language,
                                            title = "Language",
                                            description =
                                                "Language used in the app",
                                            summary = s.language.nativeName,
                                            onClick = {
                                                destination =
                                                    SettingsDestination.Language
                                            },
                                        )
                                    }
                                }

                                item(key = "about") {

                                    SettingsGroup(
                                        title = "About",
                                    ) {

                                        SettingsNavigationRow(
                                            icon = Icons.Default.Policy,
                                            title = "Open source licenses",
                                            description =
                                                "Libraries and software licenses",
                                            onClick = onOpenLicenses,
                                        )
                                    }
                                }

                                item(key = "footer") {

                                    Text(
                                        text =
                                            "Your launcher preferences are stored on this device.",
                                        style =
                                            MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp),
                                    )
                                }
                            }

                            // ──────────────────────────────
                            // Appearance
                            // ──────────────────────────────

                            SettingsDestination.Appearance -> {

                                item(key = "appearance-preview") {

                                    SettingsGroup(
                                        title = "Current appearance",
                                    ) {
                                        AppearancePreview()
                                    }
                                }

                                item(key = "theme") {

                                    SettingsGroup(
                                        title = "Theme",
                                    ) {

                                        ChoiceRow(
                                            title = "Light and dark mode",
                                            hint =
                                                "Changes the brightness of screens, cards and menus.",
                                            options = DarkMode.entries,
                                            selected = s.darkMode,
                                            label = {
                                                it.settingsLabel()
                                            },
                                            optionDescription = {
                                                when (it) {
                                                    DarkMode.Auto ->
                                                        "Follow your device theme."

                                                    DarkMode.Light ->
                                                        "Use light backgrounds."

                                                    DarkMode.Dark ->
                                                        "Use dark backgrounds."
                                                }
                                            },
                                            onSelect = viewModel::setDarkMode,
                                        )
                                    }
                                }

                                item(key = "color-source") {

                                    SettingsGroup(
                                        title = "Interface colors",
                                    ) {

                                        ChoiceRow(
                                            title = "Color source",
                                            hint =
                                                "Changes the palette used by buttons, cards and other interface elements.",
                                            options =
                                                ColorSource.entries.filter {
                                                    it != ColorSource.AdaptivePhone ||
                                                            atLeastAndroid12
                                                },
                                            selected = s.colorSource,
                                            label = {
                                                it.settingsLabel()
                                            },
                                            optionDescription = {
                                                when (it) {
                                                    ColorSource.LauncherDefault ->
                                                        "Use the Muslim Launcher palette."

                                                    ColorSource.AdaptivePhone ->
                                                        "Follow your device's Material You colors."

                                                    ColorSource.CustomColor ->
                                                        "Create a palette from a color you choose."
                                                }
                                            },
                                            onSelect =
                                                viewModel::setColorSource,
                                        )

                                        if (
                                            s.colorSource ==
                                            ColorSource.CustomColor
                                        ) {

                                            RowDivider()

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(RowGutter),
                                                verticalArrangement =
                                                    Arrangement.spacedBy(12.dp),
                                            ) {

                                                RowText(
                                                    title = "Base color",
                                                    hint =
                                                        "Used to generate the interface color palette.",
                                                )

                                                ColorSwatchGrid(
                                                    presets =
                                                        ColorPalletePresets,
                                                    selectedHex =
                                                        s.customSeedColor,
                                                    onSelect =
                                                        viewModel::setCustomSeedColor,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // ──────────────────────────────
                            // Wallpaper
                            // ──────────────────────────────

                            SettingsDestination.Wallpaper -> {

                                item(key = "wallpaper-preview") {

                                    SettingsGroup(
                                        title = "Current wallpaper",
                                    ) {

                                        SettingsWallpaperPreview(
                                            applying = wallpaperApplying,
                                        ) {
                                            Wallpaper(
                                                settings = s,
                                                modifier =
                                                    Modifier.fillMaxSize(),
                                            )
                                        }

                                        Text(
                                            text =
                                                "Changes are applied as you customize your wallpaper.",
                                            style =
                                                MaterialTheme.typography.bodySmall,
                                            color =
                                                colors.onSurfaceVariant,
                                            modifier = Modifier.padding(
                                                start = RowGutter,
                                                end = RowGutter,
                                                bottom = 16.dp,
                                            ),
                                        )
                                    }
                                }

                                item(key = "wallpaper-source") {

                                    SettingsGroup(
                                        title = "Background",
                                    ) {

                                        ChoiceRow(
                                            title = "Wallpaper source",
                                            hint =
                                                "Choose what appears behind your launcher content.",
                                            options = WallpaperMode.entries,
                                            selected = s.wallpaperMode,
                                            label = {
                                                it.settingsLabel()
                                            },
                                            optionDescription = {
                                                when (it) {

                                                    WallpaperMode.System ->
                                                        "Use your device's wallpaper."

                                                    WallpaperMode.Color ->
                                                        "Use a single solid color."

                                                    WallpaperMode.Gradient ->
                                                        "Blend two colors vertically."

                                                    WallpaperMode.Image ->
                                                        "Use a photo from your gallery."
                                                }
                                            },
                                            onSelect = { mode ->
                                                viewModel.setWallpaperMode(
                                                    mode,
                                                    schemeBackground,
                                                )
                                            },
                                        )
                                    }
                                }

                                when (s.wallpaperMode) {

                                    WallpaperMode.System -> Unit

                                    WallpaperMode.Color -> {

                                        item(key = "wallpaper-color") {

                                            SettingsGroup(
                                                title = "Wallpaper color",
                                            ) {

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(RowGutter),
                                                    verticalArrangement =
                                                        Arrangement.spacedBy(12.dp),
                                                ) {

                                                    RowText(
                                                        title = "Solid color",
                                                        hint =
                                                            "Choose a background color. The theme also adjusts to its brightness.",
                                                    )

                                                    ColorSwatchGrid(
                                                        presets = ColorPresets,
                                                        selectedHex =
                                                            s.wallpaperColor,
                                                        onSelect =
                                                            viewModel::setWallpaperColor,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    WallpaperMode.Gradient -> {

                                        item(key = "wallpaper-gradient") {

                                            SettingsGroup(
                                                title = "Wallpaper gradient",
                                            ) {

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(RowGutter),
                                                    verticalArrangement =
                                                        Arrangement.spacedBy(12.dp),
                                                ) {

                                                    RowText(
                                                        title = "Color gradient",
                                                        hint =
                                                            "Choose a top-to-bottom color combination. The theme adjusts to its average brightness.",
                                                    )

                                                    GradientSwatchGrid(
                                                        presets = GradientPresets,
                                                        selectedStart =
                                                            s.wallpaperGradientStart,
                                                        selectedEnd =
                                                            s.wallpaperGradientEnd,
                                                        onSelect = { start, end ->

                                                            viewModel.setWallpaperGradient(
                                                                start,
                                                                end,
                                                            )
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    WallpaperMode.Image -> {

                                        item(key = "wallpaper-image") {

                                            SettingsGroup(
                                                title = "Wallpaper image",
                                            ) {

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(RowGutter),
                                                    verticalArrangement =
                                                        Arrangement.spacedBy(12.dp),
                                                ) {

                                                    RowText(
                                                        title = "Choose a photo",
                                                        hint =
                                                            "Use an image from your device as the launcher background.",
                                                    )

                                                    FlowRow(
                                                        horizontalArrangement =
                                                            Arrangement.spacedBy(8.dp),
                                                        verticalArrangement =
                                                            Arrangement.spacedBy(8.dp),
                                                    ) {

                                                        Button(
                                                            onClick = {

                                                                imagePicker.launch(
                                                                    PickVisualMediaRequest(
                                                                        ActivityResultContracts
                                                                            .PickVisualMedia
                                                                            .ImageOnly,
                                                                    ),
                                                                )
                                                            },
                                                        ) {

                                                            Icon(
                                                                imageVector =
                                                                    Icons.Outlined.Image,
                                                                contentDescription = null,
                                                                modifier =
                                                                    Modifier.size(18.dp),
                                                            )

                                                            Spacer(
                                                                Modifier.width(8.dp),
                                                            )

                                                            Text(
                                                                text = if (
                                                                    s.wallpaperImageUri == null
                                                                ) {
                                                                    "Pick image"
                                                                } else {
                                                                    "Change image"
                                                                },
                                                            )
                                                        }

                                                        if (
                                                            s.wallpaperImageUri != null
                                                        ) {

                                                            OutlinedButton(
                                                                onClick = {
                                                                    viewModel
                                                                        .setWallpaperImageUri(null)
                                                                },
                                                            ) {

                                                                Icon(
                                                                    imageVector =
                                                                        Icons.Outlined.Delete,
                                                                    contentDescription = null,
                                                                    modifier =
                                                                        Modifier.size(18.dp),
                                                                )

                                                                Spacer(
                                                                    Modifier.width(8.dp),
                                                                )

                                                                Text("Remove")
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        item(key = "wallpaper-blur") {

                                            SettingsGroup(
                                                title = "Image effects",
                                            ) {

                                                SwitchRow(
                                                    title = "Blur wallpaper",
                                                    subtitle = if (
                                                        atLeastAndroid12
                                                    ) {
                                                        "Softens background details to make foreground content easier to see."
                                                    } else {
                                                        "Requires Android 12 or newer."
                                                    },
                                                    checked =
                                                        s.wallpaperBlurEnabled &&
                                                                atLeastAndroid12,
                                                    enabled =
                                                        atLeastAndroid12,
                                                    onCheckedChange =
                                                        viewModel::setWallpaperBlurEnabled,
                                                )

                                                if (
                                                    atLeastAndroid12 &&
                                                    s.wallpaperBlurEnabled
                                                ) {

                                                    RowDivider()

                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(RowGutter),
                                                        verticalArrangement =
                                                            Arrangement.spacedBy(8.dp),
                                                    ) {

                                                        Row(
                                                            verticalAlignment =
                                                                Alignment.CenterVertically,
                                                        ) {

                                                            Text(
                                                                text = "Blur intensity",
                                                                style =
                                                                    MaterialTheme
                                                                        .typography
                                                                        .bodyLarge,
                                                                modifier =
                                                                    Modifier.weight(1f),
                                                            )

                                                            Text(
                                                                text =
                                                                    "${s.wallpaperBlurRadius} dp",
                                                                style =
                                                                    MaterialTheme
                                                                        .typography
                                                                        .bodyMedium,
                                                                color =
                                                                    colors.onSurfaceVariant,
                                                            )
                                                        }

                                                        Slider(
                                                            value =
                                                                s.wallpaperBlurRadius
                                                                    .toFloat(),
                                                            onValueChange = {
                                                                viewModel
                                                                    .setWallpaperBlurRadius(
                                                                        it.toInt(),
                                                                    )
                                                            },
                                                            valueRange = 1f..50f,
                                                            steps = 48,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "wallpaper-text") {

                                    SettingsGroup(
                                        title = "Readability",
                                    ) {

                                        ChoiceRow(
                                            title = "Text over wallpaper",
                                            hint =
                                                "Changes labels, icons and text placed directly over the wallpaper.",
                                            options =
                                                WallpaperTextMode.entries,
                                            selected =
                                                s.wallpaperTextMode,
                                            label = {
                                                it.settingsLabel()
                                            },
                                            optionDescription = {
                                                when (it) {

                                                    WallpaperTextMode.Auto ->
                                                        "Choose based on wallpaper brightness."

                                                    WallpaperTextMode.Light ->
                                                        "Use light foreground text and icons."

                                                    WallpaperTextMode.Dark ->
                                                        "Use dark foreground text and icons."
                                                }
                                            },
                                            onSelect =
                                                viewModel::setWallpaperTextMode,
                                        )
                                    }
                                }
                            }

                            // ──────────────────────────────
                            // Home and app drawer
                            // ──────────────────────────────

                            SettingsDestination.Layout -> {

                                item(key = "drawer-preview") {

                                    SettingsGroup(
                                        title = "Layout illustration",
                                    ) {

                                        DrawerLayoutPreview(
                                            layout = s.drawerLayout,
                                        )
                                    }
                                }

                                item(key = "drawer-layout") {

                                    SettingsGroup(
                                        title = "App drawer",
                                    ) {

                                        ChoiceRow(
                                            title = "Drawer layout",
                                            hint =
                                                "Changes how your installed apps are arranged in the app drawer.",
                                            options = DrawerLayout.entries,
                                            selected = s.drawerLayout,
                                            label = {
                                                it.settingsLabel()
                                            },
                                            optionDescription = {
                                                when (it) {

                                                    DrawerLayout.List ->
                                                        "Display apps in a vertical list."

                                                    DrawerLayout.Grid ->
                                                        "Arrange apps in rows and columns."

                                                    DrawerLayout.HorizontalScroll ->
                                                        "Browse apps horizontally."
                                                }
                                            },
                                            onSelect =
                                                viewModel::setDrawerLayout,
                                        )
                                    }
                                }

                                item(key = "screen-spacing") {

                                    SettingsGroup(
                                        title = "Screen spacing",
                                    ) {

                                        SwitchRow(
                                            title = "Extra top spacing",
                                            subtitle =
                                                "Adds more space above content on supported screens.",
                                            checked =
                                                s.paddingTopEnabled,
                                            onCheckedChange =
                                                viewModel::setPaddingTopEnabled,
                                        )
                                    }
                                }
                            }

                            // ──────────────────────────────
                            // Icons and labels
                            // ──────────────────────────────

                            SettingsDestination.Icons -> {

                                item(key = "label-preview") {

                                    SettingsGroup(
                                        title = "Label position illustration",
                                    ) {

                                        AppLabelPreview(
                                            layout = s.itemLayout,
                                        )
                                    }
                                }

                                item(key = "app-icons") {

                                    SettingsGroup(
                                        title = "App icons",
                                    ) {

                                        ChoiceRow(
                                            title = "Icon size",
                                            hint =
                                                "Changes app icon size on the home screen, dock and app drawer.",
                                            options = AppIconSize.entries,
                                            selected = s.iconSize,
                                            label = {
                                                it.name.humanize()
                                            },
                                            compact = true,
                                            onSelect =
                                                viewModel::setIconSize,
                                        )

                                        RowDivider()

                                        ChoiceRow(
                                            title = "Icon shape",
                                            hint =
                                                "Changes the outline used to clip app icons.",
                                            options = AppIconShape.entries,
                                            selected = s.iconShape,
                                            label = {
                                                it.name.humanize()
                                            },
                                            compact = true,
                                            onSelect =
                                                viewModel::setIconShape,
                                        )
                                    }
                                }

                                item(key = "app-labels") {

                                    SettingsGroup(
                                        title = "App labels",
                                    ) {

                                        ChoiceRow(
                                            title = "Text size",
                                            hint =
                                                "Changes the size of app names below or beside icons.",
                                            options = AppTextSize.entries,
                                            selected = s.textSize,
                                            label = {
                                                it.name.humanize()
                                            },
                                            compact = true,
                                            onSelect =
                                                viewModel::setTextSize,
                                        )

                                        RowDivider()

                                        ChoiceRow(
                                            title = "Label position",
                                            hint =
                                                "Choose where app names appear relative to their icons.",
                                            options = AppItemLayout.entries,
                                            selected = s.itemLayout,
                                            label = {
                                                it.settingsLabel()
                                            },
                                            optionDescription = {
                                                when (it) {

                                                    AppItemLayout.TextBelow ->
                                                        "Show the app name below its icon."

                                                    AppItemLayout.TextBeside ->
                                                        "Show the app name beside its icon."

                                                    AppItemLayout.IconOnly ->
                                                        "Hide the app name."
                                                }
                                            },
                                            onSelect =
                                                viewModel::setItemLayout,
                                        )
                                    }
                                }
                            }

                            // ──────────────────────────────
                            // Language
                            // ──────────────────────────────

                            SettingsDestination.Language -> {

                                item(key = "language-preview") {

                                    SettingsGroup(
                                        title = "Language preview",
                                    ) {

                                        LanguagePreview(
                                            language = s.language,
                                        )
                                    }
                                }

                                item(key = "app-language") {

                                    SettingsGroup(
                                        title = "Available languages",
                                    ) {

                                        ChoiceRow(
                                            title = "App language",
                                            hint =
                                                "Changes the language of supported interface text and Islamic content. Language names are shown in their native form.",
                                            options = AppLanguage.entries,
                                            selected = s.language,
                                            label = {
                                                it.nativeName
                                            },
                                            onSelect =
                                                viewModel::setLanguage,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Page introduction
// ──────────────────────────────────────────────

@Composable
private fun SettingsPageIntroduction(
    description: String,
) {
    Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            horizontal = 4.dp,
        ),
    )
}

// ──────────────────────────────────────────────
// Settings navigation row
// ──────────────────────────────────────────────

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    summary: String? = null,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = RowGutter,
                vertical = 16.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(14.dp),
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(4.dp),
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            if (!summary.isNullOrBlank()) {

                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        }

        Icon(
            imageVector =
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ──────────────────────────────────────────────
// Settings group
// ──────────────────────────────────────────────

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = RowGutter,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(GroupShape)
                .clip(GroupShape)
                .animateContentSize(),
            content = content,
        )
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(
            horizontal = RowGutter,
        ),
        color = MaterialTheme.colorScheme
            .outlineVariant.copy(alpha = 0.5f),
    )
}

// ──────────────────────────────────────────────
// Row text
// ──────────────────────────────────────────────

@Composable
private fun RowText(
    title: String,
    hint: String?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
        )

        if (!hint.isNullOrBlank()) {

            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Choice row
// ──────────────────────────────────────────────

@Composable
private fun <T> ChoiceRow(
    title: String,
    hint: String?,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    optionDescription: ((T) -> String)? = null,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = RowGutter,
                vertical = 16.dp,
            ),
        verticalArrangement =
            Arrangement.spacedBy(12.dp),
    ) {

        RowText(
            title = title,
            hint = hint,
        )

        if (compact && optionDescription == null) {

            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),
                verticalArrangement =
                    Arrangement.spacedBy(4.dp),
            ) {

                options.forEach { option ->

                    FilterChip(
                        selected = option == selected,
                        onClick = {
                            onSelect(option)
                        },
                        label = {
                            Text(label(option))
                        },
                    )
                }
            }

        } else {

            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement =
                    Arrangement.spacedBy(6.dp),
            ) {

                options.forEach { option ->

                    val isSelected =
                        option == selected

                    val shape =
                        RoundedCornerShape(16.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(shape)
                            .background(
                                if (isSelected) {
                                    colors.primaryContainer.copy(
                                        alpha = 0.55f,
                                    )
                                } else {
                                    Color.Transparent
                                },
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = {
                                    onSelect(option)
                                },
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 12.dp,
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp),
                        ) {

                            Text(
                                text = label(option),
                                style =
                                    MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = colors.onSurface,
                            )

                            optionDescription
                                ?.invoke(option)
                                ?.let { description ->

                                    Text(
                                        text = description,
                                        style =
                                            MaterialTheme.typography.bodySmall,
                                        color =
                                            colors.onSurfaceVariant,
                                    )
                                }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Switch row
// ──────────────────────────────────────────────

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme

    val alpha = if (enabled) {
        1f
    } else {
        0.5f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(
                horizontal = RowGutter,
                vertical = 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(16.dp),
    ) {

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(4.dp),
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface.copy(
                    alpha = alpha,
                ),
            )

            if (!subtitle.isNullOrBlank()) {

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(
                        alpha = alpha,
                    ),
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
    }
}

// ──────────────────────────────────────────────
// Appearance preview
// ──────────────────────────────────────────────

@Composable
private fun AppearancePreview() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter),
        verticalArrangement =
            Arrangement.spacedBy(16.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.background)
                .border(
                    width = 1.dp,
                    color = colors.outlineVariant,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {

            Text(
                text = "Interface preview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
            )

            Text(
                text = "Sample text on the current background.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackground,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryContainer)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {

                    Text(
                        text = "Card",
                        style =
                            MaterialTheme.typography.labelLarge,
                        color = colors.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceContainerHigh)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {

                    Text(
                        text = "Surface",
                        style =
                            MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.primary)
                    .padding(
                        horizontal = 24.dp,
                        vertical = 12.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {

                Text(
                    text = "Primary action",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color = colors.onPrimary,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(8.dp),
        ) {

            PalettePreviewSwatch(
                label = "Primary",
                color = colors.primary,
                modifier = Modifier.weight(1f),
            )

            PalettePreviewSwatch(
                label = "Secondary",
                color = colors.secondary,
                modifier = Modifier.weight(1f),
            )

            PalettePreviewSwatch(
                label = "Tertiary",
                color = colors.tertiary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PalettePreviewSwatch(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement =
            Arrangement.spacedBy(6.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally,
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color),
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// ──────────────────────────────────────────────
// Wallpaper preview
// ──────────────────────────────────────────────

@Composable
private fun SettingsWallpaperPreview(
    applying: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .height(200.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceContainer),
        contentAlignment = Alignment.Center,
    ) {

        content()

        if (applying) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        colors.scrim.copy(alpha = 0.45f),
                    ),
                contentAlignment = Alignment.Center,
            ) {

                Text(
                    text = "Applying…",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

// ──────────────────────────────────────────────
// Drawer layout illustration
// ──────────────────────────────────────────────

@Composable
private fun DrawerLayoutPreview(
    layout: DrawerLayout,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter),
        verticalArrangement =
            Arrangement.spacedBy(12.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceContainer)
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {

            when (layout) {

                DrawerLayout.List -> {

                    repeat(3) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp),
                        ) {

                            PreviewAppIcon()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        colors.onSurfaceVariant.copy(
                                            alpha = 0.2f,
                                        ),
                                    ),
                            )
                        }
                    }
                }

                DrawerLayout.Grid -> {

                    repeat(2) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceEvenly,
                        ) {

                            repeat(3) {

                                Column(
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.spacedBy(6.dp),
                                ) {

                                    PreviewAppIcon()

                                    Box(
                                        modifier = Modifier
                                            .width(30.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                colors.onSurfaceVariant.copy(
                                                    alpha = 0.2f,
                                                ),
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                DrawerLayout.HorizontalScroll -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceEvenly,
                    ) {

                        repeat(3) {
                            PreviewAppIcon()
                        }

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Text(
            text = layout.settingsLabel(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ──────────────────────────────────────────────
// App label illustration
// ──────────────────────────────────────────────

@Composable
private fun AppLabelPreview(
    layout: AppItemLayout,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter)
            .heightIn(min = 140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceContainer)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {

        when (layout) {

            AppItemLayout.TextBelow -> {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp),
                ) {

                    PreviewAppIcon(
                        modifier = Modifier.size(52.dp),
                    )

                    Text(
                        text = "App name",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }

            AppItemLayout.TextBeside -> {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),
                ) {

                    PreviewAppIcon(
                        modifier = Modifier.size(52.dp),
                    )

                    Text(
                        text = "App name",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }

            AppItemLayout.IconOnly -> {

                PreviewAppIcon(
                    modifier = Modifier.size(52.dp),
                )
            }
        }
    }
}

@Composable
private fun PreviewAppIcon(
    modifier: Modifier = Modifier.size(40.dp),
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {

        Icon(
            imageVector = Icons.Outlined.Apps,
            contentDescription = null,
            tint = colors.onPrimaryContainer,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ──────────────────────────────────────────────
// Language preview
// ──────────────────────────────────────────────

@Composable
private fun LanguagePreview(
    language: AppLanguage,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceContainer)
            .padding(20.dp),
        verticalArrangement =
            Arrangement.spacedBy(12.dp),
    ) {

        Text(
            text = language.nativeName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.primary,
        )

        HorizontalDivider(
            color = colors.outlineVariant,
        )

        Text(
            text = tr(
                language = language.code,
                en = "Prayer times",
                id = "Waktu salat",
                ar = "مواقيت الصلاة",
                ms = "Waktu solat",
                ur = "نماز کے اوقات",
                hi = "नमाज़ के समय",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurface,
        )

        Text(
            text = tr(
                language = language.code,
                en = "Islamic Calculator",
                id = "Kalkulator Islami",
                ar = "الحاسبة الإسلامية",
                ms = "Kalkulator Islam",
                ur = "اسلامی کیلکولیٹر",
                hi = "इस्लामी कैलकुलेटर",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurface,
        )

        Text(
            text = tr(
                language = language.code,
                en = "Settings",
                id = "Pengaturan",
                ar = "الإعدادات",
                ms = "Tetapan",
                ur = "ترتیبات",
                hi = "सेटिंग्स",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurface,
        )
    }
}

// ──────────────────────────────────────────────
// Color swatch picker
// ──────────────────────────────────────────────

@Composable
private fun ColorSwatchGrid(
    presets: List<ColorPreset>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement =
            Arrangement.spacedBy(4.dp),
        verticalArrangement =
            Arrangement.spacedBy(4.dp),
    ) {

        presets.forEachIndexed { index, preset ->

            val color = runCatching {
                Color(preset.hex.toColorInt())
            }.getOrNull()
                ?: return@forEachIndexed

            SwatchFrame(
                selected = preset.hex.equals(
                    selectedHex,
                    ignoreCase = true,
                ),
                description =
                    "Color ${index + 1} of ${presets.size}",
                outerShape = CircleShape,
                innerShape = CircleShape,
                fill = Modifier.background(color),
                onClick = {
                    onSelect(preset.hex)
                },
            )
        }
    }
}

// ──────────────────────────────────────────────
// Gradient swatch picker
// ──────────────────────────────────────────────

@Composable
private fun GradientSwatchGrid(
    presets: List<GradientPreset>,
    selectedStart: String,
    selectedEnd: String,
    onSelect: (String, String) -> Unit,
) {
    FlowRow(
        horizontalArrangement =
            Arrangement.spacedBy(4.dp),
        verticalArrangement =
            Arrangement.spacedBy(4.dp),
    ) {

        presets.forEachIndexed { index, preset ->

            val start = runCatching {
                Color(preset.start.toColorInt())
            }.getOrNull()
                ?: return@forEachIndexed

            val end = runCatching {
                Color(preset.end.toColorInt())
            }.getOrNull()
                ?: return@forEachIndexed

            SwatchFrame(
                selected =
                    preset.start.equals(
                        selectedStart,
                        ignoreCase = true,
                    ) &&
                            preset.end.equals(
                                selectedEnd,
                                ignoreCase = true,
                            ),
                description =
                    "Gradient ${index + 1} of ${presets.size}",
                outerShape = RoundedCornerShape(16.dp),
                innerShape = RoundedCornerShape(11.dp),
                fill = Modifier.background(
                    Brush.verticalGradient(
                        listOf(start, end),
                    ),
                ),
                onClick = {
                    onSelect(
                        preset.start,
                        preset.end,
                    )
                },
            )
        }
    }
}

@Composable
private fun SwatchFrame(
    selected: Boolean,
    description: String,
    outerShape: Shape,
    innerShape: Shape,
    fill: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(outerShape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .semantics {
                contentDescription = description
            }
            .then(
                if (selected) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = outerShape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(6.dp)
            .clip(innerShape)
            .then(fill),
    )
}

// ──────────────────────────────────────────────
// Display labels
// ──────────────────────────────────────────────

private fun DarkMode.settingsLabel(): String =
    when (this) {
        DarkMode.Auto -> "System default"
        DarkMode.Light -> "Light"
        DarkMode.Dark -> "Dark"
    }

private fun ColorSource.settingsLabel(): String =
    when (this) {
        ColorSource.LauncherDefault -> "Launcher"
        ColorSource.AdaptivePhone -> "Adaptive"
        ColorSource.CustomColor -> "Custom"
    }

private fun WallpaperMode.settingsLabel(): String =
    when (this) {
        WallpaperMode.System -> "System wallpaper"
        WallpaperMode.Color -> "Solid color"
        WallpaperMode.Gradient -> "Gradient"
        WallpaperMode.Image -> "Image"
    }

private fun WallpaperTextMode.settingsLabel(): String =
    when (this) {
        WallpaperTextMode.Auto -> "Automatic"
        WallpaperTextMode.Light -> "Light"
        WallpaperTextMode.Dark -> "Dark"
    }

private fun DrawerLayout.settingsLabel(): String =
    when (this) {
        DrawerLayout.List -> "List"
        DrawerLayout.Grid -> "Grid"
        DrawerLayout.HorizontalScroll -> "Horizontal"
    }

private fun AppItemLayout.settingsLabel(): String =
    when (this) {
        AppItemLayout.TextBelow -> "Below icon"
        AppItemLayout.TextBeside -> "Beside icon"
        AppItemLayout.IconOnly -> "Icon only"
    }

private fun String.humanize(): String =
    replace(
        Regex("(?<=[a-z])(?=[A-Z])"),
        " ",
    )
        .replace('_', ' ')
        .lowercase()
        .replaceFirstChar {
            it.uppercase()
        }