package com.sadaqahcode.muslimlauncher

import android.app.WallpaperManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.lifecycleScope
import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.wallpaper.SystemWallpaperState
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.navigation.AppNavHost
import com.sadaqahcode.muslimlauncher.ui.onboarding.WelcomeScreen
import com.sadaqahcode.muslimlauncher.ui.theme.MuslimLauncherTheme
import com.sadaqahcode.muslimlauncher.ui.theme.NightColorScheme
import com.sadaqahcode.muslimlauncher.ui.theme.ParchmentColorScheme
import com.sadaqahcode.muslimlauncher.ui.theme.rememberColorSchemeFromSeed
import com.sadaqahcode.muslimlauncher.ui.update.AppUpdateViewModel
import com.sadaqahcode.muslimlauncher.ui.widgets.LauncherAppWidgetHost
import com.sadaqahcode.muslimlauncher.util.DefaultLauncherDetector
import com.sadaqahcode.muslimlauncher.util.applySystemBarIconContrast
import com.sadaqahcode.muslimlauncher.util.applyTransparentSystemBars
import com.sadaqahcode.muslimlauncher.util.i18n.rememberLocalizedContext
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        private const val APPWIDGET_HOST_ID = 0x1001
        private const val WALLPAPER_DEBOUNCE_MS = 400L

        @Volatile
        lateinit var appWidgetHost: AppWidgetHost
            private set

        @Volatile
        lateinit var appWidgetManager: AppWidgetManager
            private set
    }

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    private val appUpdateViewModel: AppUpdateViewModel by viewModels()

    private val _homePressCount = MutableStateFlow(0L)
    val homePressCount: StateFlow<Long> = _homePressCount.asStateFlow()

    private val _defaultLauncherPromptAllowed = MutableStateFlow(false)
    internal val defaultLauncherPromptAllowed = _defaultLauncherPromptAllowed.asStateFlow()

    private val _wallpaperVersion = MutableStateFlow(0L)
    val wallpaperVersion: StateFlow<Long> = _wallpaperVersion.asStateFlow()

    private enum class WelcomeEntry { Checking, Welcome, Home }

    private var welcomeEntry by mutableStateOf(WelcomeEntry.Home)
    private var welcomeLanguage: AppLanguage? = null
    private var welcomeChecked = false
    private var welcomeCheck: Job? = null
    private var welcomeCompletion: Job? = null
    private val homeSettingsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            lifecycleScope.launch {
                val isDefault = withContext(Dispatchers.IO) {
                    DefaultLauncherDetector.detect(this@MainActivity) == DefaultLauncherStatus.Default
                }
                if (isDefault) {
                    welcomeCheck?.join()
                    completeWelcome()
                }
            }
        }

    private var wallpaperDebounceJob: Job? = null
    private var systemBarsDarkTheme: Boolean? = null

    private fun logLifecycle(event: String, details: String = "") {
        debugPrint.d(
            TAG,
            "$event: pid=${Process.myPid()} " +
                    "activity=${System.identityHashCode(this)} " +
                    "taskId=$taskId $details",
        )
    }

    private val wallpaperColorsListener: WallpaperManager.OnColorsChangedListener? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            WallpaperManager.OnColorsChangedListener { colors, which ->
                if (which and WallpaperManager.FLAG_SYSTEM != 0) {
                    SystemWallpaperState.update(colors)
                }
                debugPrint.d(TAG, "wallpaper colors changed, scheduling debounce")
                wallpaperDebounceJob?.cancel()
                wallpaperDebounceJob = lifecycleScope.launch {
                    delay(WALLPAPER_DEBOUNCE_MS)
                    debugPrint.d(TAG, "debounce elapsed, bumping version")
                    _wallpaperVersion.update { it + 1 }
                }
            }
        } else null

    private fun isSystemDark(): Boolean {
        return (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateDefaultLauncherPromptEntry(intent)
        if (intent.isWelcomeEntry()) checkWelcome(startingActivity = true)

        logLifecycle(
            "onCreate",
            "restored=${savedInstanceState != null} " +
                    "homeIntent=${intent?.action == Intent.ACTION_MAIN && intent?.hasCategory(Intent.CATEGORY_HOME) == true}",
        )

        applyTransparentSystemBars(darkTheme = isSystemDark())
        window.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        appWidgetManager = AppWidgetManager.getInstance(applicationContext)
        appWidgetHost = LauncherAppWidgetHost(applicationContext, APPWIDGET_HOST_ID)
        debugPrint.d(TAG, "host initialized id=$APPWIDGET_HOST_ID")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            wallpaperColorsListener?.let {
                WallpaperManager.getInstance(applicationContext)
                    .addOnColorsChangedListener(it, Handler(Looper.getMainLooper()))
            }
            SystemWallpaperState.tryInit(applicationContext)
        }

        setContent {
            // LocalContext stays the Activity — hiltViewModel() needs it.
            val context = LocalContext.current
            val view = LocalView.current
            val settings by settingsDataStore.settings.collectAsState(initial = UserSettings())

            // Context bound to the user's chosen language. Used only for resources.
            val language = if (welcomeEntry == WelcomeEntry.Welcome) {
                welcomeLanguage ?: settings.language
            } else {
                settings.language
            }
            val localizedContext = rememberLocalizedContext(language)
            val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            val currentWallpaperVersion by wallpaperVersion.collectAsState()

            val darkTheme = when (settings.darkMode) {
                DarkMode.Auto -> isSystemInDarkTheme()
                DarkMode.Light -> false
                DarkMode.Dark -> true
            }

            val colorScheme: ColorScheme = when (settings.colorSource) {
                ColorSource.LauncherDefault -> {
                    if (darkTheme) NightColorScheme else ParchmentColorScheme
                }

                ColorSource.AdaptivePhone -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        remember(currentWallpaperVersion, darkTheme) {
                            if (darkTheme) dynamicDarkColorScheme(context)
                            else dynamicLightColorScheme(context)
                        }
                    } else {
                        if (darkTheme) NightColorScheme else ParchmentColorScheme
                    }
                }

                ColorSource.CustomColor -> {
                    val seed = remember(settings.customSeedColor) {
                        runCatching {
                            android.graphics.Color.parseColor(settings.customSeedColor)
                        }.getOrNull()
                    }
                    if (seed != null) {
                        rememberColorSchemeFromSeed(seed, darkTheme)
                    } else {
                        if (darkTheme) NightColorScheme else ParchmentColorScheme
                    }
                }
            }

            // Update system bar icons when the user's dark mode changes.
            SideEffect {
                if (!view.isInEditMode) {
                    systemBarsDarkTheme = darkTheme
                    applySystemBarIconContrast(darkTheme)
                }
            }

            CompositionLocalProvider(
                LocalResources provides localizedContext.resources,
                LocalLayoutDirection provides layoutDirection,
            ) {
                MuslimLauncherTheme(
                    colorScheme = colorScheme,
                    darkTheme = darkTheme,
                ) {
                    when (welcomeEntry) {
                        WelcomeEntry.Checking -> Surface(Modifier.fillMaxSize()) {}
                        WelcomeEntry.Welcome -> {
                            val settingsError = stringResource(R.string.welcome_home_settings_error)
                            WelcomeScreen(
                                textScale = settings.textSize,
                                onContinue = { completeWelcome() },
                                onSetDefault = { openHomeSettings(settingsError) },
                            )
                        }
                        WelcomeEntry.Home -> AppNavHost(
                            homePressCount = homePressCount,
                            appUpdateViewModel = appUpdateViewModel,
                        )
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applySystemBarIconContrast(systemBarsDarkTheme ?: isSystemDark())
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateDefaultLauncherPromptEntry(intent)

        val isHomeIntent = intent.action == Intent.ACTION_MAIN &&
                intent.hasCategory(Intent.CATEGORY_HOME)

        logLifecycle("onNewIntent", "homeIntent=$isHomeIntent")

        if (isHomeIntent) {
            welcomeCheck?.cancel()
            welcomeEntry = WelcomeEntry.Home
            _homePressCount.update { it + 1 }
            debugPrint.d(TAG, "HOME intent received, count=${_homePressCount.value}")
        } else if (intent.isWelcomeEntry()) {
            checkWelcome(startingActivity = false)
        }
    }

    private fun updateDefaultLauncherPromptEntry(intent: Intent?) {
        _defaultLauncherPromptAllowed.value = intent?.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_LAUNCHER) &&
            !intent.hasCategory(Intent.CATEGORY_HOME)
    }

    private fun Intent?.isWelcomeEntry(): Boolean {
        val entry = this ?: return false
        if (entry.hasCategory(Intent.CATEGORY_HOME) || entry.data != null) return false
        if (entry.action == Intent.ACTION_MAIN && entry.hasCategory(Intent.CATEGORY_LAUNCHER)) return true

        // Android Studio can start the activity explicitly without a launcher category.
        return entry.component != null && entry.categories.isNullOrEmpty() &&
            (entry.action == null || entry.action == Intent.ACTION_MAIN)
    }

    private fun checkWelcome(startingActivity: Boolean) {
        if (welcomeChecked || welcomeCheck?.isActive == true) return

        if (startingActivity) welcomeEntry = WelcomeEntry.Checking
        welcomeCheck = lifecycleScope.launch {
            val shouldShow = try {
                when {
                    settingsDataStore.welcomeCompleted.first() -> {
                        debugPrint.d(TAG, "Welcome skipped: already completed")
                        false
                    }
                    // Run from Android Studio often replaces the installed debug APK.
                    BuildConfig.DEBUG -> true
                    else -> withContext(Dispatchers.IO) {
                        @Suppress("DEPRECATION")
                        val app = packageManager.getPackageInfo(packageName, 0)
                        val freshInstall = app.firstInstallTime == app.lastUpdateTime
                        if (!freshInstall) debugPrint.d(TAG, "Welcome skipped: existing installation")
                        freshInstall
                    }
                }
            } catch (e: IOException) {
                debugPrint.e(TAG, "Unable to read welcome preference: ${e.message}")
                false
            }
            welcomeChecked = true
            if (shouldShow) {
                val deviceLanguage = detectDeviceLanguage()
                welcomeLanguage = try {
                    settingsDataStore.initializeLanguage(deviceLanguage)
                } catch (e: IOException) {
                    debugPrint.e(TAG, "Unable to save device language: ${e.message}")
                    deviceLanguage
                }
                debugPrint.d(TAG, "Showing welcome")
                _defaultLauncherPromptAllowed.value = false
            }
            welcomeEntry = if (shouldShow) WelcomeEntry.Welcome else WelcomeEntry.Home
        }
    }

    private fun detectDeviceLanguage(): AppLanguage {
        val locales = Resources.getSystem().configuration.locales
        for (index in 0 until locales.size()) {
            val code = locales[index].language
            val normalizedCode = if (code == "in") "id" else code
            AppLanguage.entries.firstOrNull { it.code == normalizedCode }?.let { return it }
        }
        return AppLanguage.English
    }

    private fun completeWelcome() {
        if (welcomeCompletion?.isActive == true) return
        welcomeCompletion = lifecycleScope.launch {
            try {
                settingsDataStore.completeWelcome()
            } catch (e: IOException) {
                debugPrint.e(TAG, "Unable to save welcome preference: ${e.message}")
            }
            if (welcomeEntry == WelcomeEntry.Welcome) {
                _defaultLauncherPromptAllowed.value = false
                welcomeEntry = WelcomeEntry.Home
            }
        }
    }

    private fun openHomeSettings(errorMessage: String) {
        try {
            homeSettingsLauncher.launch(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart()
        logLifecycle("onStart")

        runCatching {
            appWidgetHost.startListening()
        }.onSuccess {
            debugPrint.d(TAG, "host listening")
        }.onFailure {
            debugPrint.e(TAG, "onStart: startListening failed: ${it.message}")
        }
    }

    override fun onRestart() {
        super.onRestart()
        logLifecycle("onRestart")
    }

    override fun onResume() {
        super.onResume()
        logLifecycle("onResume")
        appUpdateViewModel.setForeground(true)
    }

    override fun onPause() {
        appUpdateViewModel.setForeground(false)
        logLifecycle("onPause")
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
        logLifecycle("onStop", "finishing=$isFinishing")

        runCatching {
            appWidgetHost.stopListening()
        }.onSuccess {
            debugPrint.d(TAG, "host stopped")
        }.onFailure {
            debugPrint.e(TAG, "onStop: stopListening failed: ${it.message}")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        logLifecycle("onSaveInstanceState")
    }

    override fun onDestroy() {
        logLifecycle(
            "onDestroy",
            "finishing=$isFinishing changingConfigurations=$isChangingConfigurations",
        )

        wallpaperDebounceJob?.cancel()
        wallpaperDebounceJob = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            wallpaperColorsListener?.let {
                WallpaperManager.getInstance(applicationContext)
                    .removeOnColorsChangedListener(it)
            }
        }
        super.onDestroy()
    }
}