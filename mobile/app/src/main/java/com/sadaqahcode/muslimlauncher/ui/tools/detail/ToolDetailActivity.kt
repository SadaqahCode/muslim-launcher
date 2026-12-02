package com.sadaqahcode.muslimlauncher.ui.tools.detail

import android.app.ActivityManager
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.MainActivity
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.wallpaper.SystemWallpaperState
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.ToolId
import com.sadaqahcode.muslimlauncher.domain.model.ToolRegistry
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode
import com.sadaqahcode.muslimlauncher.ui.theme.MuslimLauncherTheme
import com.sadaqahcode.muslimlauncher.ui.theme.NightColorScheme
import com.sadaqahcode.muslimlauncher.ui.theme.ParchmentColorScheme
import com.sadaqahcode.muslimlauncher.ui.theme.rememberColorSchemeFromSeed
import com.sadaqahcode.muslimlauncher.util.applyTransparentSystemBars
import com.sadaqahcode.muslimlauncher.util.i18n.rememberLocalizedContext
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

private const val TAG = "ToolDetailActivity"
private const val SHOW_LOG = false

private object ToolDetailLog {

    fun d(tag: String, message: String) {
        if (SHOW_LOG) {
            debugPrint.d(tag, message)
        }
    }

    fun e(tag: String, message: String) {
        if (SHOW_LOG) {
            debugPrint.e(tag, message)
        }
    }
}

@AndroidEntryPoint
class ToolDetailActivity : ComponentActivity() {

    companion object {

        private const val URI_SCHEME = "muslimlauncher"
        private const val URI_AUTHORITY = "tools"

        private const val EXTRA_WALLPAPER_IS_DARK =
            "wallpaper_is_dark"

        private const val EXTRA_WALLPAPER_TEXT_MODE =
            "wallpaper_text_mode"

        private const val EXTRA_NEEDS_HALO =
            "needs_halo"

        private const val EXTRA_ADAPT_TO_WALLPAPER =
            "adapt_to_wallpaper"

        private const val WALLPAPER_DEBOUNCE_MS = 400L

        /**
         * Opens a tool in a dedicated Android task.
         *
         * Only one tool task is maintained.
         * Opening a tool replaces the previous tool session.
         */
        fun open(
            context: Context,
            toolId: ToolId,
            wallpaperIsDark: Boolean,
            wallpaperTextMode: WallpaperTextMode,
            needsHalo: Boolean,
            adaptToWallpaper: Boolean,
        ) {
            val toolUri = Uri.Builder()
                .scheme(URI_SCHEME)
                .authority(URI_AUTHORITY)
                .appendPath(toolId.key)
                .build()

            val intent = Intent(
                context,
                ToolDetailActivity::class.java,
            ).apply {

                action = Intent.ACTION_VIEW

                data = toolUri

                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK,
                )

                putExtra(
                    EXTRA_WALLPAPER_IS_DARK,
                    wallpaperIsDark,
                )

                putExtra(
                    EXTRA_WALLPAPER_TEXT_MODE,
                    wallpaperTextMode.name,
                )

                putExtra(
                    EXTRA_NEEDS_HALO,
                    needsHalo,
                )

                putExtra(
                    EXTRA_ADAPT_TO_WALLPAPER,
                    adaptToWallpaper,
                )
            }

            ToolDetailLog.d(
                TAG,
                "open: tool=${toolId.key}, " +
                        "uri=$toolUri, " +
                        "flags=0x${intent.flags.toString(16)}",
            )

            context.startActivity(intent)
        }
    }

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    private var launchRequest by mutableStateOf<ToolLaunchRequest?>(
        null,
    )

    private val wallpaperVersion =
        MutableStateFlow(0L)

    private var wallpaperDebounceJob: Job? = null

    private var wallpaperListenerRegistered = false

    private var isClosing = false

    // ──────────────────────────────────────────
    // Diagnostic logging
    // ──────────────────────────────────────────

    private fun logLifecycle(
        event: String,
        details: String = "",
    ) {
        if (!SHOW_LOG) return

        ToolDetailLog.d(
            TAG,
            "$event: " +
                    "pid=${Process.myPid()}, " +
                    "activity=${System.identityHashCode(this)}, " +
                    "taskId=$taskId, " +
                    "tool=${launchRequest?.toolId?.key}, " +
                    "isTaskRoot=$isTaskRoot, " +
                    "isFinishing=$isFinishing, " +
                    "isClosing=$isClosing, " +
                    details,
        )
    }

    @Suppress("DEPRECATION")
    private fun resolveTaskId(
        info: ActivityManager.RecentTaskInfo,
    ): Int {

        return if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.Q
        ) {
            info.taskId
        } else {
            info.persistentId
        }
    }

    private fun logAppTasks(
        event: String,
    ) {
        val activityManager =
            getSystemService(ActivityManager::class.java)

        if (activityManager == null) {

            ToolDetailLog.e(
                TAG,
                "$event: ActivityManager unavailable",
            )

            return
        }

        runCatching {

            val tasks = activityManager.appTasks

            ToolDetailLog.d(
                TAG,
                "$event: appTasks count=${tasks.size}",
            )

            tasks.forEachIndexed { index, task ->

                runCatching {

                    val info = task.taskInfo

                    if (info != null) {

                        ToolDetailLog.d(
                            TAG,
                            "$event: task[$index] " +
                                    "id=${resolveTaskId(info)}, " +
                                    "component=${info.baseIntent.component}, " +
                                    "action=${info.baseIntent.action}",
                        )
                    }

                }.onFailure {

                    ToolDetailLog.e(
                        TAG,
                        "$event: failed to inspect task[$index]: " +
                                "${it.message}",
                    )
                }
            }

        }.onFailure {

            ToolDetailLog.e(
                TAG,
                "$event: failed to inspect appTasks: ${it.message}",
            )
        }
    }

    private fun findAppTask(
        targetTaskId: Int,
    ): ActivityManager.AppTask? {

        val activityManager =
            getSystemService(ActivityManager::class.java)
                ?: return null

        return runCatching {

            activityManager.appTasks.firstOrNull { task ->

                runCatching {

                    val info = task.taskInfo

                    info != null &&
                            resolveTaskId(info) == targetTaskId

                }.getOrDefault(false)
            }

        }.onFailure {

            ToolDetailLog.e(
                TAG,
                "findAppTask: taskId=$targetTaskId, " +
                        "error=${it.message}",
            )

        }.getOrNull()
    }

    // ──────────────────────────────────────────
    // Wallpaper observation
    // ──────────────────────────────────────────

    private val wallpaperColorsListener:
            WallpaperManager.OnColorsChangedListener? =

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O_MR1
        ) {

            WallpaperManager.OnColorsChangedListener {
                    colors,
                    which ->

                if (
                    which and WallpaperManager.FLAG_SYSTEM != 0
                ) {

                    SystemWallpaperState.update(colors)

                    ToolDetailLog.d(
                        TAG,
                        "wallpaperColorsChanged: " +
                                "taskId=$taskId, scheduling debounce",
                    )

                    wallpaperDebounceJob?.cancel()

                    wallpaperDebounceJob =
                        lifecycleScope.launch {

                            delay(
                                WALLPAPER_DEBOUNCE_MS.milliseconds,
                            )

                            wallpaperVersion.update {
                                it + 1
                            }

                            ToolDetailLog.d(
                                TAG,
                                "wallpaperVersion updated: " +
                                        "${wallpaperVersion.value}",
                            )
                        }
                }
            }

        } else {
            null
        }

    // ──────────────────────────────────────────
    // Activity creation
    // ──────────────────────────────────────────

    override fun onCreate(
        savedInstanceState: Bundle?,
    ) {
        super.onCreate(savedInstanceState)

        logLifecycle(
            event = "onCreate",
            details = "restored=${savedInstanceState != null}, " +
                    "intentData=${intent?.data}",
        )

        val request = parseIntent(intent)

        if (request == null) {

            ToolDetailLog.e(
                TAG,
                "onCreate: invalid tool intent, " +
                        "removing taskId=$taskId",
            )

            finishAndRemoveTask()

            return
        }

        launchRequest = request

        ToolDetailLog.d(
            TAG,
            "onCreate: resolved tool=${request.toolId.key}",
        )

        applyTransparentSystemBars(
            darkTheme = isSystemDark(),
        )

        window.setBackgroundDrawable(
            Color.TRANSPARENT.toDrawable(),
        )

        configureRecentsPrivacy(
            request.toolId,
        )

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O_MR1
        ) {
            SystemWallpaperState.tryInit(
                applicationContext,
            )
        }

        logAppTasks(
            event = "onCreate",
        )

        // ──────────────────────────────────────
        // Compose content
        // ──────────────────────────────────────

        setContent {

            val currentRequest = launchRequest

            val tool = currentRequest?.let {
                ToolRegistry.byId[it.toolId]
            }

            if (
                currentRequest != null &&
                tool != null
            ) {

                val context = LocalContext.current
                val view = LocalView.current

                val settings by settingsDataStore
                    .settings
                    .collectAsState(
                        initial = UserSettings(),
                    )

                val localizedContext =
                    rememberLocalizedContext(
                        settings.language,
                    )

                val layoutDirection =
                    if (settings.language.isRtl) {
                        LayoutDirection.Rtl
                    } else {
                        LayoutDirection.Ltr
                    }

                val currentWallpaperVersion by
                wallpaperVersion.collectAsState()

                // ──────────────────────────────
                // Dark mode
                // ──────────────────────────────

                val darkTheme = when (
                    settings.darkMode
                ) {

                    DarkMode.Auto ->
                        isSystemInDarkTheme()

                    DarkMode.Light ->
                        false

                    DarkMode.Dark ->
                        true
                }

                // ──────────────────────────────
                // Color scheme
                // ──────────────────────────────

                val colorScheme: ColorScheme =
                    when (settings.colorSource) {

                        ColorSource.LauncherDefault -> {

                            if (darkTheme) {
                                NightColorScheme
                            } else {
                                ParchmentColorScheme
                            }
                        }

                        ColorSource.AdaptivePhone -> {

                            if (
                                Build.VERSION.SDK_INT >=
                                Build.VERSION_CODES.S
                            ) {

                                remember(
                                    context,
                                    currentWallpaperVersion,
                                    darkTheme,
                                ) {

                                    if (darkTheme) {

                                        dynamicDarkColorScheme(
                                            context,
                                        )

                                    } else {

                                        dynamicLightColorScheme(
                                            context,
                                        )
                                    }
                                }

                            } else {

                                if (darkTheme) {
                                    NightColorScheme
                                } else {
                                    ParchmentColorScheme
                                }
                            }
                        }

                        ColorSource.CustomColor -> {

                            val seed = remember(
                                settings.customSeedColor,
                            ) {

                                runCatching {

                                    settings.customSeedColor
                                        .toColorInt()

                                }.getOrNull()
                            }

                            if (seed != null) {

                                rememberColorSchemeFromSeed(
                                    seed,
                                    darkTheme,
                                )

                            } else {

                                if (darkTheme) {
                                    NightColorScheme
                                } else {
                                    ParchmentColorScheme
                                }
                            }
                        }
                    }

                // ──────────────────────────────
                // System bars
                // ──────────────────────────────

                SideEffect {

                    if (!view.isInEditMode) {

                        WindowCompat
                            .getInsetsController(
                                window,
                                view,
                            )
                            .apply {

                                isAppearanceLightStatusBars =
                                    !darkTheme

                                isAppearanceLightNavigationBars =
                                    !darkTheme
                            }
                    }
                }

                // ──────────────────────────────
                // Localized Recents title
                // ──────────────────────────────

                val taskLabel =
                    localizedContext.resources.getString(
                        tool.titleRes,
                    )

                LaunchedEffect(taskLabel) {

                    updateTaskDescription(
                        taskLabel,
                    )
                }

                // ──────────────────────────────
                // Tool content
                // ──────────────────────────────

                CompositionLocalProvider(

                    LocalResources provides
                            localizedContext.resources,

                    LocalLayoutDirection provides
                            layoutDirection,
                ) {

                    MuslimLauncherTheme(
                        colorScheme = colorScheme,
                        darkTheme = darkTheme,
                    ) {

                        BackHandler {

                            closeTool(
                                source = "system_back",
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    MaterialTheme
                                        .colorScheme
                                        .background,
                                ),
                        ) {

                            ToolDetailScreen(
                                tool = tool,

                                onClose = {

                                    closeTool(
                                        source = "ui_close",
                                    )
                                },

                                wallpaperIsDark =
                                    currentRequest.wallpaperIsDark,

                                wallpaperTextMode =
                                    currentRequest.wallpaperTextMode,

                                needsHalo =
                                    currentRequest.needsHalo,

                                adaptToWallpaper =
                                    currentRequest.adaptToWallpaper,
                            )
                        }
                    }
                }
            }
        }
    }

    // ──────────────────────────────────────────
    // Close tool and remove task
    // ──────────────────────────────────────────

    private fun closeTool(
        source: String,
    ) {

        logLifecycle(
            event = "closeTool requested",
            details = "source=$source",
        )

        if (isFinishing || isClosing) {

            ToolDetailLog.d(
                TAG,
                "closeTool ignored: " +
                        "source=$source, " +
                        "isFinishing=$isFinishing, " +
                        "isClosing=$isClosing",
            )

            return
        }

        isClosing = true

        val closingTaskId = taskId

        logAppTasks(
            event = "closeTool BEFORE",
        )

        val currentTask = findAppTask(
            targetTaskId = closingTaskId,
        )

        ToolDetailLog.d(
            TAG,
            "closeTool: " +
                    "source=$source, " +
                    "closingTaskId=$closingTaskId, " +
                    "taskFound=${currentTask != null}",
        )

        // Return to the previous launcher page.
        //
        // Do not dispatch ACTION_MAIN + CATEGORY_HOME,
        // because that would reset the launcher pager.

        val returnIntent = Intent(
            this,
            MainActivity::class.java,
        ).apply {

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK,
            )
        }

        try {

            ToolDetailLog.d(
                TAG,
                "closeTool: bringing MainActivity to foreground",
            )

            startActivity(returnIntent)

            ToolDetailLog.d(
                TAG,
                "closeTool: MainActivity start requested",
            )

        } catch (e: RuntimeException) {

            isClosing = false

            ToolDetailLog.e(
                TAG,
                "closeTool: failed to return to MainActivity: " +
                        "${e.message}",
            )

            return
        }

        // Explicitly remove only the tool task.

        if (currentTask != null) {

            val removalRequested = runCatching {

                ToolDetailLog.d(
                    TAG,
                    "closeTool: calling " +
                            "AppTask.finishAndRemoveTask() " +
                            "for taskId=$closingTaskId",
                )

                currentTask.finishAndRemoveTask()

            }.onFailure {

                ToolDetailLog.e(
                    TAG,
                    "closeTool: AppTask removal failed: " +
                            "${it.message}",
                )

            }.isSuccess

            if (removalRequested) {

                ToolDetailLog.d(
                    TAG,
                    "closeTool: AppTask removal requested " +
                            "for taskId=$closingTaskId",
                )

            } else {

                ToolDetailLog.d(
                    TAG,
                    "closeTool: using Activity removal fallback",
                )

                finishAndRemoveTask()
            }

        } else {

            ToolDetailLog.d(
                TAG,
                "closeTool: task not found, " +
                        "using Activity.finishAndRemoveTask()",
            )

            finishAndRemoveTask()
        }

        logLifecycle(
            event = "closeTool removal requested",
            details = "source=$source, closingTaskId=$closingTaskId",
        )

        logAppTasks(
            event = "closeTool AFTER",
        )
    }

    // ──────────────────────────────────────────
    // Existing task intent
    // ──────────────────────────────────────────

    override fun onNewIntent(
        intent: Intent,
    ) {
        super.onNewIntent(intent)

        logLifecycle(
            event = "onNewIntent",
            details = "intentData=${intent.data}",
        )

        val request = parseIntent(intent)

        if (request == null) {

            ToolDetailLog.e(
                TAG,
                "onNewIntent: invalid tool intent",
            )

            return
        }

        if (
            launchRequest?.toolId != request.toolId
        ) {

            ToolDetailLog.e(
                TAG,
                "onNewIntent: unexpected tool identity, " +
                        "current=${launchRequest?.toolId?.key}, " +
                        "requested=${request.toolId.key}",
            )

            return
        }

        setIntent(intent)

        launchRequest = request

        ToolDetailLog.d(
            TAG,
            "onNewIntent: request updated, " +
                    "tool=${request.toolId.key}",
        )
    }

    // ──────────────────────────────────────────
    // Activity lifecycle
    // ──────────────────────────────────────────

    override fun onStart() {
        super.onStart()

        logLifecycle("onStart")

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O_MR1
        ) {

            if (!wallpaperListenerRegistered) {

                wallpaperColorsListener?.let {

                    WallpaperManager
                        .getInstance(applicationContext)
                        .addOnColorsChangedListener(
                            it,
                            Handler(
                                Looper.getMainLooper(),
                            ),
                        )

                    wallpaperListenerRegistered = true

                    ToolDetailLog.d(
                        TAG,
                        "onStart: wallpaper listener registered",
                    )
                }
            }

            SystemWallpaperState.tryInit(
                applicationContext,
            )
        }

        wallpaperVersion.update {
            it + 1
        }
    }

    override fun onRestart() {
        super.onRestart()

        logLifecycle("onRestart")
    }

    override fun onResume() {
        super.onResume()

        logLifecycle("onResume")

        logAppTasks(
            event = "onResume",
        )
    }

    override fun onPause() {

        logLifecycle("onPause")

        super.onPause()
    }

    override fun onStop() {

        logLifecycle("onStop")

        stopWallpaperObservation()

        super.onStop()
    }

    override fun onSaveInstanceState(
        outState: Bundle,
    ) {
        super.onSaveInstanceState(outState)

        logLifecycle("onSaveInstanceState")
    }

    override fun onDestroy() {

        logLifecycle(
            event = "onDestroy",
            details =
                "changingConfigurations=$isChangingConfigurations",
        )

        stopWallpaperObservation()

        logAppTasks(
            event = "onDestroy",
        )

        super.onDestroy()
    }

    override fun onWindowFocusChanged(
        hasFocus: Boolean,
    ) {
        super.onWindowFocusChanged(hasFocus)

        logLifecycle(
            event = "onWindowFocusChanged",
            details = "hasFocus=$hasFocus",
        )
    }

    // ──────────────────────────────────────────
    // Stop wallpaper observation
    // ──────────────────────────────────────────

    private fun stopWallpaperObservation() {

        wallpaperDebounceJob?.cancel()
        wallpaperDebounceJob = null

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O_MR1 &&
            wallpaperListenerRegistered
        ) {

            wallpaperColorsListener?.let {

                WallpaperManager
                    .getInstance(applicationContext)
                    .removeOnColorsChangedListener(it)
            }

            wallpaperListenerRegistered = false

            ToolDetailLog.d(
                TAG,
                "stopWallpaperObservation: listener removed",
            )
        }
    }

    // ──────────────────────────────────────────
    // Recents presentation
    // ──────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun updateTaskDescription(
        label: String,
    ) {

        title = label

        val description = if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            ActivityManager.TaskDescription
                .Builder()
                .setLabel(label)
                .build()

        } else {

            ActivityManager.TaskDescription(label)
        }

        setTaskDescription(description)

        ToolDetailLog.d(
            TAG,
            "updateTaskDescription: " +
                    "taskId=$taskId, label=$label",
        )
    }

    private fun configureRecentsPrivacy(
        toolId: ToolId,
    ) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            val screenshotEnabled =
                toolId != ToolId.IslamCalculator

            setRecentsScreenshotEnabled(
                screenshotEnabled,
            )

            ToolDetailLog.d(
                TAG,
                "configureRecentsPrivacy: " +
                        "tool=${toolId.key}, " +
                        "screenshotEnabled=$screenshotEnabled",
            )
        }
    }

    // ──────────────────────────────────────────
    // Intent parsing
    // ──────────────────────────────────────────

    private fun parseIntent(
        intent: Intent?,
    ): ToolLaunchRequest? {

        if (intent == null) {
            return null
        }

        val uri = intent.data
            ?: return null

        if (
            uri.scheme != URI_SCHEME ||
            uri.authority != URI_AUTHORITY
        ) {
            return null
        }

        val toolKey =
            uri.pathSegments.singleOrNull()
                ?: return null

        val toolId = ToolId.entries.firstOrNull {
            it.key == toolKey
        } ?: return null

        if (ToolRegistry.byId[toolId] == null) {
            return null
        }

        val wallpaperTextMode = runCatching {

            WallpaperTextMode.valueOf(
                intent.getStringExtra(
                    EXTRA_WALLPAPER_TEXT_MODE,
                ) ?: WallpaperTextMode.Auto.name,
            )

        }.getOrDefault(
            WallpaperTextMode.Auto,
        )

        return ToolLaunchRequest(

            toolId = toolId,

            wallpaperIsDark =
                intent.getBooleanExtra(
                    EXTRA_WALLPAPER_IS_DARK,
                    false,
                ),

            wallpaperTextMode =
                wallpaperTextMode,

            needsHalo =
                intent.getBooleanExtra(
                    EXTRA_NEEDS_HALO,
                    true,
                ),

            adaptToWallpaper =
                intent.getBooleanExtra(
                    EXTRA_ADAPT_TO_WALLPAPER,
                    true,
                ),
        )
    }

    private fun isSystemDark(): Boolean {

        return (
                resources.configuration.uiMode and
                        Configuration.UI_MODE_NIGHT_MASK
                ) == Configuration.UI_MODE_NIGHT_YES
    }
}

private data class ToolLaunchRequest(
    val toolId: ToolId,
    val wallpaperIsDark: Boolean,
    val wallpaperTextMode: WallpaperTextMode,
    val needsHalo: Boolean,
    val adaptToWallpaper: Boolean,
)