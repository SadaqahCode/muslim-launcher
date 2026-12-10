package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppIconShape
import com.sadaqahcode.muslimlauncher.domain.model.AppIconSize
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode

@Composable
internal fun DarkMode.settingsLabel(): String = stringResource(
    when (this) {
        DarkMode.Auto -> R.string.settings_mode_system
        DarkMode.Light -> R.string.settings_mode_light
        DarkMode.Dark -> R.string.settings_mode_dark
    },
)

@Composable
internal fun ColorSource.settingsLabel(): String = stringResource(
    when (this) {
        ColorSource.LauncherDefault -> R.string.settings_color_launcher
        ColorSource.AdaptivePhone -> R.string.settings_color_adaptive
        ColorSource.CustomColor -> R.string.settings_color_custom
    },
)

@Composable
internal fun WallpaperMode.settingsLabel(): String = stringResource(
    when (this) {
        WallpaperMode.System -> R.string.settings_wallpaper_system
        WallpaperMode.Color -> R.string.settings_wallpaper_solid
        WallpaperMode.Gradient -> R.string.settings_wallpaper_gradient
        WallpaperMode.Image -> R.string.settings_wallpaper_image
    },
)

@Composable
internal fun WallpaperTextMode.settingsLabel(): String = stringResource(
    when (this) {
        WallpaperTextMode.Auto -> R.string.settings_mode_auto
        WallpaperTextMode.Light -> R.string.settings_mode_light
        WallpaperTextMode.Dark -> R.string.settings_mode_dark
    },
)

@Composable
internal fun DrawerLayout.settingsLabel(): String = stringResource(
    when (this) {
        DrawerLayout.List -> R.string.settings_drawer_list
        DrawerLayout.Grid -> R.string.settings_drawer_grid
        DrawerLayout.HorizontalScroll -> R.string.settings_drawer_horizontal
    },
)

@Composable
internal fun AppIconSize.settingsLabel(): String = stringResource(
    when (this) {
        AppIconSize.Small -> R.string.settings_size_small
        AppIconSize.Medium -> R.string.settings_size_medium
        AppIconSize.Large -> R.string.settings_size_large
    },
)

@Composable
internal fun AppIconShape.settingsLabel(): String = stringResource(
    when (this) {
        AppIconShape.Default -> R.string.settings_shape_default
        AppIconShape.Box -> R.string.settings_shape_box
        AppIconShape.Rounded -> R.string.settings_shape_rounded
        AppIconShape.Circle -> R.string.settings_shape_circle
    },
)

@Composable
internal fun AppTextSize.settingsLabel(): String = stringResource(
    when (this) {
        AppTextSize.Small -> R.string.settings_size_small
        AppTextSize.Medium -> R.string.settings_size_medium
        AppTextSize.Large -> R.string.settings_size_large
        AppTextSize.ExtraLarge -> R.string.settings_size_extra_large
    },
)
