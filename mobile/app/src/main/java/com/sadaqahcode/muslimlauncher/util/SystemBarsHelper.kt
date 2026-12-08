package com.sadaqahcode.muslimlauncher.util

import android.app.Activity
import android.graphics.Color
import android.os.Build
import androidx.core.view.WindowCompat

fun Activity.applyTransparentSystemBars(darkTheme: Boolean) {
    WindowCompat.enableEdgeToEdge(window)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isNavigationBarContrastEnforced = false
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.TRANSPARENT
    }

    applySystemBarIconContrast(darkTheme)
}

internal fun Activity.applySystemBarIconContrast(darkTheme: Boolean) {
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = !darkTheme
        isAppearanceLightNavigationBars = !darkTheme
    }
}