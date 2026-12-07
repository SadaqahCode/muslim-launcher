package com.sadaqahcode.muslimlauncher.ui.settings.components

import com.sadaqahcode.muslimlauncher.domain.model.AppItemLayout
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode

internal fun DarkMode.settingsLabel(): String =
    when (this) {
        DarkMode.Auto -> "System default"
        DarkMode.Light -> "Light"
        DarkMode.Dark -> "Dark"
    }

internal fun ColorSource.settingsLabel(): String =
    when (this) {
        ColorSource.LauncherDefault -> "Launcher"
        ColorSource.AdaptivePhone -> "Adaptive"
        ColorSource.CustomColor -> "Custom"
    }

internal fun WallpaperMode.settingsLabel(): String =
    when (this) {
        WallpaperMode.System -> "System wallpaper"
        WallpaperMode.Color -> "Solid color"
        WallpaperMode.Gradient -> "Gradient"
        WallpaperMode.Image -> "Image"
    }

internal fun WallpaperTextMode.settingsLabel(): String =
    when (this) {
        WallpaperTextMode.Auto -> "Automatic"
        WallpaperTextMode.Light -> "Light"
        WallpaperTextMode.Dark -> "Dark"
    }

internal fun DrawerLayout.settingsLabel(): String =
    when (this) {
        DrawerLayout.List -> "List"
        DrawerLayout.Grid -> "Grid"
        DrawerLayout.HorizontalScroll -> "Horizontal"
    }

internal fun AppItemLayout.settingsLabel(): String =
    when (this) {
        AppItemLayout.TextBelow -> "Below icon"
        AppItemLayout.TextBeside -> "Beside icon"
        AppItemLayout.IconOnly -> "Icon only"
    }

internal fun String.humanize(): String =
    replace(
        Regex("(?<=[a-z])(?=[A-Z])"),
        " ",
    )
        .replace('_', ' ')
        .lowercase()
        .replaceFirstChar {
            it.uppercase()
        }
