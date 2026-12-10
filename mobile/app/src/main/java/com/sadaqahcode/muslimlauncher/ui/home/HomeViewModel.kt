package com.sadaqahcode.muslimlauncher.ui.home

import android.app.Activity
import android.app.Application
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import androidx.compose.ui.unit.Density
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.repository.AppPreferencesRepository
import com.sadaqahcode.muslimlauncher.data.repository.CalendarRepository
import com.sadaqahcode.muslimlauncher.data.repository.InstalledAppsRepository
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDaySchedule
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicy
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.HeroPrayer
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHighlightDuration
import com.sadaqahcode.muslimlauncher.domain.model.PrayerCountdownInterval
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHeroDisplay
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.usecase.ResolveAppOpeningPolicyUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.SetCategoryUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.ToggleDockUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.TogglePinUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.ToggleResult
import com.sadaqahcode.muslimlauncher.service.LauncherAccessibilityService
import com.sadaqahcode.muslimlauncher.service.LauncherDeviceAdminReceiver
import com.sadaqahcode.muslimlauncher.service.NotificationShadeService
import com.sadaqahcode.muslimlauncher.ui.calendar.calendarZone
import com.sadaqahcode.muslimlauncher.ui.home.components.AccessibilityDialogKind
import com.sadaqahcode.muslimlauncher.ui.home.helper.AutoHomeLayout
import com.sadaqahcode.muslimlauncher.ui.home.helper.ShadeOpenResult
import com.sadaqahcode.muslimlauncher.ui.home.helper.isAccessibilityServiceEnabled
import com.sadaqahcode.muslimlauncher.util.DefaultLauncherDetector
import com.sadaqahcode.muslimlauncher.util.isDarkColor
import com.sadaqahcode.muslimlauncher.util.isDarkGradient
import com.sadaqahcode.muslimlauncher.util.isDarkImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject
import com.sadaqahcode.muslimlauncher.R

// ──────────────────────────────────────────────────
// Prayer hero
// ──────────────────────────────────────────────────



private const val TAG = "HomeViewModel"

private const val APPS_RELOAD_DEBOUNCE_MS = 450L

private const val DEFAULT_LAUNCHER_CONFIRMATION_MS = 600L

private data class HeroPreferences(
    val language: String,
    val interval: PrayerCountdownInterval,
    val display: PrayerHeroDisplay,
    val clockFormat: ClockFormat,
    val highlightDurations: Map<HeroPrayer, PrayerHighlightDuration>,
)

@HiltViewModel
class HomeViewModel @Inject internal constructor(
    app: Application,
    private val appRepository: InstalledAppsRepository,
    prefsRepository: AppPreferencesRepository,
    private val settingsDs: SettingsDataStore,
    private val calendarRepository: CalendarRepository,
    private val resolveAppOpeningPolicy: ResolveAppOpeningPolicyUseCase,
) : AndroidViewModel(app) {

    // ──────────────────────────────────────────────
    // Use cases
    // ──────────────────────────────────────────────

    private val togglePinUseCase =
        TogglePinUseCase(prefsRepository)

    private val toggleDockUseCase =
        ToggleDockUseCase(prefsRepository)

    private val setCategoryUseCase =
        SetCategoryUseCase(prefsRepository)

    // ──────────────────────────────────────────────
    // Prayer hero
    // ──────────────────────────────────────────────

    private val refreshingCalendars = MutableStateFlow(emptySet<CalendarKind>())
    private val activeCalendars = calendarRepository.activeData.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(replayExpirationMillis = 0),
        initialValue = null,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val heroState = combine(
        activeCalendars.filterNotNull(),
        settingsDs.settings.map {
            HeroPreferences(
                it.language.code, it.prayerCountdownInterval, it.prayerHeroDisplay, it.clockFormat,
                it.prayerHighlightDurations,
            )
        }.distinctUntilChanged(),
        refreshingCalendars,
    ) { data, preferences, refreshing -> Triple(data, preferences, refreshing) }
        .flatMapLatest { (data, preferences, refreshing) ->
            val (language, interval, display, clockFormat, highlightDurations) = preferences
            flow {
                val zone = data.calendarZone
                while (true) {
                    val now = Instant.now()
                    val state = data.toHeroState(now, language, display, refreshing, clockFormat, highlightDurations)
                    emit(state)
                    delay(
                        nextHeroRefreshMillis(
                            now = now,
                            zone = zone,
                            interval = interval,
                            nextPrayerAt = state.nextPrayerAt,
                            recentPrayerUntil = state.recentlyStartedPrayer?.showUntil,
                        ),
                    )
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), PrayerHeroState())

    fun retryCalendar(kind: CalendarKind) {
        if (kind in refreshingCalendars.value) return
        refreshingCalendars.value += kind
        viewModelScope.launch {
            try {
                calendarRepository.refreshCurrent(kind)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.w(TAG, "Could not refresh ${kind.name} calendar: ${error.javaClass.simpleName}")
            } finally {
                refreshingCalendars.value -= kind
            }
        }
    }

    // ──────────────────────────────────────────────
    // Installed apps
    // ──────────────────────────────────────────────

    private val initialAppsSnapshot =
        appRepository.getCachedApps()

    private val _installedApps =
        MutableStateFlow<List<LauncherApp>>(
            initialAppsSnapshot.orEmpty(),
        )

    private val personalUserId = Process.myUserHandle().hashCode()
    internal val ibadahApps = _installedApps
        .map { apps -> apps.filter { it.userId == personalUserId } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = _installedApps.value.filter { it.userId == personalUserId },
        )

    /**
     * Loading is reserved for the initial catalogue load.
     *
     * Once the catalogue has loaded successfully,
     * background refreshes must not hide existing apps.
     */
    private val _loading = MutableStateFlow(
        initialAppsSnapshot == null,
    )

    val loading: StateFlow<Boolean> =
        _loading.asStateFlow()

    /**
     * Indicates an active background catalogue refresh.
     *
     * This state must not replace readable home content
     * with a full loading screen.
     */
    private val _refreshing = MutableStateFlow(false)

    val refreshing: StateFlow<Boolean> =
        _refreshing.asStateFlow()

    private val _hasLoadedApps = MutableStateFlow(
        initialAppsSnapshot != null,
    )

    val hasLoadedApps: StateFlow<Boolean> =
        _hasLoadedApps.asStateFlow()

    private val _appsLoadError =
        MutableStateFlow<String?>(null)

    val appsLoadError: StateFlow<String?> =
        _appsLoadError.asStateFlow()

    private val pendingIconInvalidations =
        mutableSetOf<Pair<String, Int>>()

    // All reload requests are coordinated here.
    private var appsReloadJob: Job? = null

    private var appsReloadGeneration = 0L

    private val appsReloadMutex = Mutex()

    // ──────────────────────────────────────────────
    // Drawer and interaction state
    // ──────────────────────────────────────────────

    private val _drawerVisible =
        MutableStateFlow(false)

    private val _searchQuery =
        MutableStateFlow("")

    private val _selectedApp =
        MutableStateFlow<LauncherApp?>(null)

    private val _message =
        MutableStateFlow<HomeMessage?>(null)

    val drawerVisible: StateFlow<Boolean> =
        _drawerVisible.asStateFlow()

    val searchQuery: StateFlow<String> =
        _searchQuery.asStateFlow()

    val selectedApp: StateFlow<LauncherApp?> =
        _selectedApp.asStateFlow()

    val message: StateFlow<HomeMessage?> =
        _message.asStateFlow()

    // ──────────────────────────────────────────────
    // Default launcher
    // ──────────────────────────────────────────────

    private val _defaultLauncherStatus =
        MutableStateFlow(
            DefaultLauncherStatus.Unknown,
        )

    val defaultLauncherStatus: StateFlow<DefaultLauncherStatus> =
        _defaultLauncherStatus.asStateFlow()

    private var defaultLauncherCheckJob: Job? = null

    // ──────────────────────────────────────────────
    // Accessibility and device administration
    // ──────────────────────────────────────────────

    private val _showAccessibilityDialog =
        MutableStateFlow(false)

    private val _dialogKind =
        MutableStateFlow(AccessibilityDialogKind.Shade)

    private val _accessibilityEnabled =
        MutableStateFlow(false)

    private val _deviceAdminEnabled =
        MutableStateFlow(false)

    private val _notificationShadeReady =
        MutableStateFlow(false)

    private val _shadeAccessibilityEnabled =
        MutableStateFlow(false)

    val showAccessibilityDialog: StateFlow<Boolean> =
        _showAccessibilityDialog.asStateFlow()

    val dialogKind: StateFlow<AccessibilityDialogKind> =
        _dialogKind.asStateFlow()

    val accessibilityEnabled: StateFlow<Boolean> =
        _accessibilityEnabled.asStateFlow()

    val deviceAdminEnabled: StateFlow<Boolean> =
        _deviceAdminEnabled.asStateFlow()

    val shadeAccessibilityEnabled: StateFlow<Boolean> =
        _shadeAccessibilityEnabled.asStateFlow()

    // ──────────────────────────────────────────────
    // Work profile
    // ──────────────────────────────────────────────

    private val _hasWorkProfile =
        MutableStateFlow(false)

    private val _isWorkPaused =
        MutableStateFlow(false)

    val hasWorkProfile: StateFlow<Boolean> =
        _hasWorkProfile.asStateFlow()

    val isWorkPaused: StateFlow<Boolean> =
        _isWorkPaused.asStateFlow()

    // ──────────────────────────────────────────────
    // Screen layout
    // ──────────────────────────────────────────────

    private data class ScreenSize(
        val widthDp: Int = 360,
        val heightDp: Int = 720,
    )

    private val _screenSize =
        MutableStateFlow(ScreenSize())

    fun onScreenSizeChanged(
        widthDp: Int,
        heightDp: Int,
    ) {
        if (widthDp <= 0 || heightDp <= 0) {
            return
        }

        _screenSize.value = ScreenSize(
            widthDp = widthDp,
            heightDp = heightDp,
        )
    }

    // ──────────────────────────────────────────────
    // Wallpaper state
    // ──────────────────────────────────────────────

    private val _imageIsDark =
        MutableStateFlow<Boolean?>(null)

    // ──────────────────────────────────────────────
    // Package listener
    // ──────────────────────────────────────────────

    private var launcherAppsCallback:
            LauncherApps.Callback? = null

    // ──────────────────────────────────────────────
    // Settings
    // ──────────────────────────────────────────────

    /**
     * Keep core launcher settings active for the
     * lifetime of this ViewModel.
     */
    val settings: StateFlow<UserSettings> = combine(
        settingsDs.settings,
        _screenSize,
    ) { raw, size ->

        val layout = AutoHomeLayout.resolve(
            raw,
            size.widthDp,
            size.heightDp,
        )

        raw.copy(
            homeColumns = layout.homeColumns,
            drawerColumns = layout.drawerColumns,
            maxPinned = layout.maxPinned,
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    // ──────────────────────────────────────────────
    // Shared app catalogue with preferences
    // ──────────────────────────────────────────────

    /**
     * Merge installed apps and preferences once.
     *
     * Home, dock, drawer and profile lists all observe
     * the same shared catalogue.
     */
    internal val appsWithPrefs: StateFlow<List<LauncherApp>> =
        combine(
            _installedApps,
            prefsRepository.observeAll(),
        ) { installed, prefMap ->

            installed.map { app ->

                val pref = prefMap[
                    app.packageName to app.userId
                ]

                app.copy(
                    category = pref?.category
                        ?.let {
                            runCatching {
                                AppCategory.valueOf(it)
                            }.getOrNull()
                        }
                        ?: AppCategory.DUNYA_OPTIONAL,

                    isPinned = pref?.isPinned ?: false,

                    isDocked = pref?.isDocked ?: false,
                )
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList(),
        )

    // ──────────────────────────────────────────────
    // Home apps
    // ──────────────────────────────────────────────

    val homeApps: StateFlow<List<LauncherApp>> =
        appsWithPrefs
            .combine(
                settings
                    .map { it.maxPinned }
                    .distinctUntilChanged(),
            ) { apps, maxPinned ->

                apps
                    .filter { it.isPinned }
                    .sortedBy { it.label.lowercase() }
                    .take(maxPinned.coerceAtLeast(0))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList(),
            )

    // ──────────────────────────────────────────────
    // Dock apps
    // ──────────────────────────────────────────────

    val dockAppList: StateFlow<List<LauncherApp>> =
        appsWithPrefs
            .map { apps ->
                apps
                    .filter { it.isDocked }
                    .sortedBy { it.label.lowercase() }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList(),
            )

    // ──────────────────────────────────────────────
    // Drawer apps
    // ──────────────────────────────────────────────

    val drawerApps: StateFlow<List<LauncherApp>> =
        appsWithPrefs
            .combine(_searchQuery) { apps, query ->

                val filtered = if (query.isBlank()) {
                    apps
                } else {
                    apps.filter {
                        it.label.contains(
                            query,
                            ignoreCase = true,
                        )
                    }
                }

                filtered.sortedWith(
                    compareBy<LauncherApp> {
                        categoryRank(it.category)
                    }.thenBy {
                        it.label.lowercase()
                    },
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList(),
            )

    // ──────────────────────────────────────────────
    // Profile app lists
    // ──────────────────────────────────────────────

    val workApps: StateFlow<List<LauncherApp>> =
        appsWithPrefs
            .map { apps ->
                apps
                    .filter { it.isWork }
                    .sortedBy { it.label.lowercase() }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList(),
            )

    val personalApps: StateFlow<List<LauncherApp>> =
        appsWithPrefs
            .map { apps ->
                apps
                    .filter { !it.isWork }
                    .sortedBy { it.label.lowercase() }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList(),
            )

    // ──────────────────────────────────────────────
    // Wallpaper appearance
    // ──────────────────────────────────────────────

    val wallpaperIsDark: StateFlow<Boolean> =
        settingsDs.settings
            .combine(_imageIsDark) { settings, imageDark ->

                when (settings.wallpaperMode) {
                    WallpaperMode.Color -> {
                        isDarkColor(
                            settings.wallpaperColor,
                        )
                    }

                    WallpaperMode.Gradient -> {
                        isDarkGradient(
                            settings.wallpaperGradientStart,
                            settings.wallpaperGradientEnd,
                        )
                    }

                    WallpaperMode.Image -> {
                        imageDark ?: true
                    }

                    WallpaperMode.System -> {
                        false
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = false,
            )

    // ──────────────────────────────────────────────
    // Initialization
    // ──────────────────────────────────────────────

    init {
        debugPrint.d(
            TAG,
            "init: pid=${Process.myPid()} " +
                    "vm=${System.identityHashCode(this)}",
        )

        observeIconShape()
        observeWallpaperImage()

        startPackageListener()

        refreshAccessibilityState()
        refreshWorkProfileState()
        refreshDefaultLauncherState()
    }

    // ──────────────────────────────────────────────
    // Settings observers
    // ──────────────────────────────────────────────

    /**
     * Icon shape changes use the same reload pipeline
     * as package callbacks.
     *
     * The first emission also triggers the initial load.
     */
    private fun observeIconShape() {
        viewModelScope.launch {
            settingsDs.settings
                .map { it.iconShape }
                .distinctUntilChanged()
                .collect {
                    reloadApps(
                        immediate = true,
                        reason = "icon_shape",
                    )
                }
        }
    }

    private fun observeWallpaperImage() {
        viewModelScope.launch {
            settingsDs.settings
                .map { it.wallpaperImageUri to it.wallpaperDarkenAlpha }
                .distinctUntilChanged()
                .collectLatest { (uri, darkenAlpha) ->

                    _imageIsDark.value = if (uri != null) {
                        if (
                            Build.VERSION.SDK_INT >=
                            Build.VERSION_CODES.O_MR1
                        ) {
                            isDarkImage(
                                getApplication(),
                                uri,
                                darkenAlpha,
                            )
                        } else {
                            true
                        }
                    } else {
                        null
                    }
                }
        }
    }

    // ──────────────────────────────────────────────
    // Installed apps reload pipeline
    // ──────────────────────────────────────────────

    /**
     * Request a full installed-app catalogue refresh.
     *
     * - Package events are debounced.
     * - Superseded requests are cancelled.
     * - Repository calls are serialized.
     * - Stale results cannot overwrite current data.
     * - Existing apps remain visible during refresh.
     *
     * Called on the main thread by the settings observer,
     * package callback or UI actions.
     */
    private fun reloadApps(
        immediate: Boolean = false,
        reason: String = "package_changed",
    ) {
        val generation = ++appsReloadGeneration

        appsReloadJob?.cancel()

        appsReloadJob = viewModelScope.launch {

            try {
                if (!immediate) {
                    delay(APPS_RELOAD_DEBOUNCE_MS)
                }

                appsReloadMutex.withLock {

                    // A newer request may have arrived
                    // while this request was waiting.
                    if (generation != appsReloadGeneration) {
                        return@withLock
                    }

                    val initialLoad = !_hasLoadedApps.value

                    _loading.value = initialLoad
                    _refreshing.value = !initialLoad
                    _appsLoadError.value = null

                    debugPrint.d(
                        TAG,
                        "appsReload start: " +
                                "reason=$reason " +
                                "generation=$generation " +
                                "initial=$initialLoad " +
                                "existing=${_installedApps.value.size}",
                    )

                    // Read actual persisted settings.
                    // Do not use a default or stale icon shape.
                    val shape = settingsDs.settings
                        .first()
                        .iconShape

                    val density = Density(
                        density = getApplication<Application>()
                            .resources
                            .displayMetrics
                            .density,
                        fontScale = 1f,
                    )

                    val invalidations =
                        pendingIconInvalidations.toList()

                    val loaded = withContext(Dispatchers.IO) {

                        invalidations.forEach { (packageName, userId) ->

                            appRepository.invalidatePackage(
                                packageName = packageName,
                                userId = userId,
                            )
                        }

                        appRepository.loadLaunchableApps(shape, density)
                    }

                    if (generation != appsReloadGeneration) {
                        return@withLock
                    }

                    // Only consume invalidations after a successful,
                    // non-superseded reload.
                    pendingIconInvalidations.removeAll(
                        invalidations.toSet(),
                    )

                    // Never publish a superseded result.
                    if (generation != appsReloadGeneration) {
                        return@withLock
                    }

                    _installedApps.value = loaded
                    _hasLoadedApps.value = true

                    debugPrint.d(
                        TAG,
                        "appsReload success: " +
                                "generation=$generation " +
                                "count=${loaded.size}",
                    )
                }

                if (generation == appsReloadGeneration) {
                    refreshWorkProfileState()
                }

            } catch (e: CancellationException) {

                debugPrint.d(
                    TAG,
                    "appsReload cancelled: " +
                            "generation=$generation " +
                            "reason=$reason",
                )

                throw e

            } catch (e: Exception) {

                if (generation == appsReloadGeneration) {
                    _appsLoadError.value =
                        e.message ?: e.javaClass.simpleName
                }

                debugPrint.e(
                    TAG,
                    "appsReload failed: " +
                            "generation=$generation " +
                            "reason=$reason " +
                            "error=${e.message}",
                )

                // Preserve the previous installed-app list.
                // Do not clear existing pinned or dock apps.

            } finally {

                // An older cancelled request must not
                // change the flags of a newer request.
                if (generation == appsReloadGeneration) {
                    _loading.value = false
                    _refreshing.value = false
                }
            }
        }
    }

    /**
     * Optional manual refresh or retry.
     *
     * Do not automatically call this on every ON_RESUME.
     */
    fun refreshApps() {
        reloadApps(
            immediate = true,
            reason = "manual_refresh",
        )
    }

    fun retryApps() {
        reloadApps(
            immediate = true,
            reason = "retry",
        )
    }

    private fun onPackagesChanged(
        packageNames: Collection<String>,
        user: UserHandle,
        reason: String,
    ) {
        val userId = user.hashCode()

        packageNames.forEach { packageName ->
            pendingIconInvalidations.add(
                packageName to userId,
            )
        }

        reloadApps(reason = reason)
    }

    // ──────────────────────────────────────────────
    // Package listener
    // ──────────────────────────────────────────────

    private fun startPackageListener() {

        if (launcherAppsCallback != null) {
            return
        }

        val context = getApplication<Application>()

        val launcherApps = context.getSystemService(
            Context.LAUNCHER_APPS_SERVICE,
        ) as? LauncherApps ?: return

        val callback = object : LauncherApps.Callback() {

            override fun onPackageAdded(
                packageName: String,
                user: UserHandle,
            ) {
                onPackagesChanged(
                    packageNames = listOf(packageName),
                    user = user,
                    reason = "added:$packageName",
                )
            }

            override fun onPackageRemoved(
                packageName: String,
                user: UserHandle,
            ) {
                onPackagesChanged(
                    packageNames = listOf(packageName),
                    user = user,
                    reason = "removed:$packageName",
                )
            }

            override fun onPackageChanged(
                packageName: String,
                user: UserHandle,
            ) {
                onPackagesChanged(
                    packageNames = listOf(packageName),
                    user = user,
                    reason = "changed:$packageName",
                )
            }

            override fun onPackagesAvailable(
                packageNames: Array<String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                onPackagesChanged(
                    packageNames = packageNames.toList(),
                    user = user,
                    reason = "available:replacing=$replacing",
                )
            }

            override fun onPackagesUnavailable(
                packageNames: Array<String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                onPackagesChanged(
                    packageNames = packageNames.toList(),
                    user = user,
                    reason = "unavailable:replacing=$replacing",
                )
            }
        }

        runCatching {
            launcherApps.registerCallback(
                callback,
                Handler(Looper.getMainLooper()),
            )
        }.onSuccess {

            launcherAppsCallback = callback

            debugPrint.d(
                TAG,
                "package listener registered",
            )

        }.onFailure {

            debugPrint.e(
                TAG,
                "package listener registration failed: " +
                        it.message,
            )
        }
    }

    private fun stopPackageListener() {

        val callback = launcherAppsCallback ?: return

        launcherAppsCallback = null

        val context = getApplication<Application>()

        val launcherApps = context.getSystemService(
            Context.LAUNCHER_APPS_SERVICE,
        ) as? LauncherApps ?: return

        runCatching {
            launcherApps.unregisterCallback(callback)
        }.onFailure {
            debugPrint.e(
                TAG,
                "package listener unregister failed: " +
                        it.message,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Default launcher detection
    // ──────────────────────────────────────────────

    /**
     * Perform a fresh system-level check.
     *
     * This method does not depend on the cached UI state.
     */
    fun detectDefaultLauncher(): DefaultLauncherStatus =
        DefaultLauncherDetector.detect(
            getApplication<Application>(),
        )

    /**
     * Backward-compatible API.
     *
     * New UI code should use DefaultLauncherStatus
     * instead of negating this Boolean.
     */
    fun isDefaultLauncher(): Boolean =
        detectDefaultLauncher() ==
                DefaultLauncherStatus.Default

    /**
     * Refresh the observable default-launcher status.
     *
     * Positive results can be published immediately.
     * Negative results require a second confirmation.
     */
    fun refreshDefaultLauncherState() {

        defaultLauncherCheckJob?.cancel()

        defaultLauncherCheckJob = viewModelScope.launch {

            val first = detectDefaultLauncher()

            debugPrint.d(
                TAG,
                "defaultLauncher first=$first",
            )

            if (first == DefaultLauncherStatus.Default) {
                _defaultLauncherStatus.value = first

                return@launch
            }

            // Avoid exposing a temporary negative result.
            _defaultLauncherStatus.value =
                DefaultLauncherStatus.Unknown

            delay(DEFAULT_LAUNCHER_CONFIRMATION_MS)

            val second = detectDefaultLauncher()

            val confirmed = when {

                second == DefaultLauncherStatus.Default -> {
                    DefaultLauncherStatus.Default
                }

                first == DefaultLauncherStatus.NotDefault &&
                        second == DefaultLauncherStatus.NotDefault -> {
                    DefaultLauncherStatus.NotDefault
                }

                else -> {
                    DefaultLauncherStatus.Unknown
                }
            }

            _defaultLauncherStatus.value = confirmed

            debugPrint.d(
                TAG,
                "defaultLauncher confirmed: " +
                        "first=$first " +
                        "second=$second " +
                        "status=$confirmed",
            )
        }
    }

    /**
     * Cancel an in-flight role check when HomeScreen
     * loses its active lifecycle.
     */
    fun invalidateDefaultLauncherState() {

        defaultLauncherCheckJob?.cancel()
        defaultLauncherCheckJob = null

        _defaultLauncherStatus.value =
            DefaultLauncherStatus.Unknown
    }

    // ──────────────────────────────────────────────
    // App categories
    // ──────────────────────────────────────────────

    private fun categoryRank(
        category: AppCategory,
    ): Int = when (category) {

        AppCategory.DEEN -> 0

        AppCategory.DUNYA_NECESSARY -> 1

        AppCategory.DUNYA_OPTIONAL -> 2

        AppCategory.FITNAH_RISK -> 3
    }

    // ──────────────────────────────────────────────
    // Work profile
    // ──────────────────────────────────────────────

    fun refreshWorkProfileState() {

        val context = getApplication<Application>()

        val userManager = context.getSystemService(
            Context.USER_SERVICE,
        ) as? UserManager ?: return

        runCatching {

            val workHandle = userManager.userProfiles
                .firstOrNull {
                    isWorkProfile(userManager, it)
                }

            val hasWork = workHandle != null

            val paused = if (workHandle != null) {
                isQuietModeEnabledSafe(
                    userManager,
                    workHandle,
                )
            } else {
                false
            }

            _hasWorkProfile.value = hasWork
            _isWorkPaused.value = paused

            debugPrint.d(
                TAG,
                "workProfile: " +
                        "hasWork=$hasWork paused=$paused",
            )

        }.onFailure {

            debugPrint.e(
                TAG,
                "refreshWorkProfileState failed: " +
                        it.message,
            )
        }
    }

    fun setWorkPaused(paused: Boolean) {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _message.value =
                HomeMessage(R.string.home_pause_requires_android_9)

            return
        }

        val context = getApplication<Application>()

        val userManager = context.getSystemService(
            Context.USER_SERVICE,
        ) as? UserManager ?: return

        val workHandle = userManager.userProfiles
            .firstOrNull {
                isWorkProfile(userManager, it)
            } ?: return

        val ok = runCatching {
            requestQuietModeEnabledSafe(
                userManager,
                paused,
                workHandle,
            )
        }.getOrDefault(false)

        debugPrint.d(
            TAG,
            "setWorkPaused($paused) result=$ok",
        )

        if (ok) {
            _isWorkPaused.value = paused
        } else {

            // Do not incorrectly blame the launcher role
            // when the system request failed for another reason.
            _message.value = when (detectDefaultLauncher()) {

                DefaultLauncherStatus.NotDefault -> {
                    HomeMessage(R.string.home_pause_requires_default)
                }

                DefaultLauncherStatus.Default,
                DefaultLauncherStatus.Unknown -> {
                    HomeMessage(R.string.home_work_profile_error)
                }
            }
        }
    }

    fun toggleWorkPaused() {
        setWorkPaused(!_isWorkPaused.value)
    }

    private fun isWorkProfile(
        userManager: UserManager,
        profile: UserHandle,
    ): Boolean {

        val userId = profile.hashCode()

        if (userId == Process.myUserHandle().hashCode()) {
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return runCatching {
                UserManager::class.java
                    .getMethod(
                        "isManagedProfile",
                        Int::class.javaPrimitiveType,
                    )
                    .invoke(
                        userManager,
                        userId,
                    ) as? Boolean
            }.getOrNull() ?: (userId != 0)
        }

        return userId != 0
    }

    private fun isQuietModeEnabledSafe(
        userManager: UserManager,
        workHandle: UserHandle,
    ): Boolean {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return false
        }

        return runCatching {
            UserManager::class.java
                .getMethod(
                    "isQuietModeEnabled",
                    UserHandle::class.java,
                )
                .invoke(
                    userManager,
                    workHandle,
                ) as? Boolean
        }.getOrNull() ?: false
    }

    private fun requestQuietModeEnabledSafe(
        userManager: UserManager,
        enabled: Boolean,
        workHandle: UserHandle,
    ): Boolean {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return false
        }

        return runCatching {
            UserManager::class.java
                .getMethod(
                    "requestQuietModeEnabled",
                    Boolean::class.javaPrimitiveType,
                    UserHandle::class.java,
                )
                .invoke(
                    userManager,
                    enabled,
                    workHandle,
                ) as? Boolean
        }.getOrNull() ?: false
    }

    // ──────────────────────────────────────────────
    // Accessibility state
    // ──────────────────────────────────────────────

    fun isDeviceAdminActive(): Boolean {

        val context = getApplication<Application>()

        val component = ComponentName(
            context,
            LauncherDeviceAdminReceiver::class.java,
        )

        val dpm = context.getSystemService(
            Context.DEVICE_POLICY_SERVICE,
        ) as DevicePolicyManager

        return dpm.isAdminActive(component)
    }

    fun refreshAccessibilityState() {

        val context = getApplication<Application>()

        val lockEnabled = isAccessibilityServiceEnabled(
            context,
            LauncherAccessibilityService::class.java,
        )

        val shadeEnabled = isAccessibilityServiceEnabled(
            context,
            NotificationShadeService::class.java,
        )

        val instanceRunning =
            LauncherAccessibilityService.instance != null

        val shadeRunning =
            NotificationShadeService.instance != null

        debugPrint.d(
            TAG,
            "refresh: " +
                    "lock=$lockEnabled " +
                    "shade=$shadeEnabled " +
                    "shadeRunning=$shadeRunning",
        )

        _accessibilityEnabled.value =
            lockEnabled || instanceRunning

        _shadeAccessibilityEnabled.value =
            shadeEnabled || shadeRunning

        _deviceAdminEnabled.value =
            isDeviceAdminActive()

        _notificationShadeReady.value =
            shadeRunning
    }

    fun openAccessibilitySettings() {

        val context = getApplication<Application>()

        val intent = Intent(
            Settings.ACTION_ACCESSIBILITY_SETTINGS,
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(intent)
    }

    fun dismissAccessibilityDialog() {
        _showAccessibilityDialog.value = false
    }

    fun onAccessibilityDialogConfirm() {
        _showAccessibilityDialog.value = false

        openAccessibilitySettings()
    }

    // ──────────────────────────────────────────────
    // Device administration
    // ──────────────────────────────────────────────

    fun requestDeviceAdmin(activity: Activity, explanation: String) {

        val component = ComponentName(
            activity,
            LauncherDeviceAdminReceiver::class.java,
        )

        val dpm = activity.getSystemService(
            Context.DEVICE_POLICY_SERVICE,
        ) as DevicePolicyManager

        if (!dpm.isAdminActive(component)) {

            val intent = Intent(
                DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN,
            ).apply {

                putExtra(
                    DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                    component,
                )

                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    explanation,
                )
            }

            activity.startActivity(intent)
        }
    }

    fun lockWithDeviceAdmin(
        context: Context,
    ): Boolean {

        val component = ComponentName(
            context,
            LauncherDeviceAdminReceiver::class.java,
        )

        val dpm = context.getSystemService(
            Context.DEVICE_POLICY_SERVICE,
        ) as DevicePolicyManager

        if (!dpm.isAdminActive(component)) {
            return false
        }

        dpm.lockNow()

        return true
    }

    // ──────────────────────────────────────────────
    // Notification shade
    // ──────────────────────────────────────────────

    fun openNotificationShade(
        context: Context,
    ): ShadeOpenResult {

        if (NotificationShadeService.instance != null) {
            return if (
                NotificationShadeService.expandNotificationShade()
            ) {
                ShadeOpenResult.OpenedViaAccessibility
            } else {
                ShadeOpenResult.Failed
            }
        }

        try {
            val statusBar =
                context.getSystemService("statusbar")

            val method = statusBar
                ?.javaClass
                ?.getMethod("expandNotificationsPanel")

            if (statusBar != null && method != null) {
                method.invoke(statusBar)

                return ShadeOpenResult.OpenedSilently
            }

        } catch (e: Exception) {

            debugPrint.d(
                "Shade",
                "reflection failed: ${e::class.simpleName}",
            )
        }

        val enabled = isAccessibilityServiceEnabled(
            context,
            NotificationShadeService::class.java,
        )

        return if (enabled) {
            ShadeOpenResult.EnabledButNotBound
        } else {
            ShadeOpenResult.NeedsAccessibilityPermission
        }
    }

    // ──────────────────────────────────────────────
    // Double-tap screen lock
    // ──────────────────────────────────────────────

    fun onDoubleTapHome() {

        refreshAccessibilityState()

        debugPrint.d(
            TAG,
            "onDoubleTapHome called, " +
                    "sdk=${Build.VERSION.SDK_INT}, " +
                    "accessibility=${_accessibilityEnabled.value}, " +
                    "deviceAdmin=${_deviceAdminEnabled.value}",
        )

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            debugPrint.d(
                TAG,
                "ignored, API < 28",
            )

            return
        }

        if (_accessibilityEnabled.value) {

            debugPrint.d(
                TAG,
                "calling lockScreen() via Accessibility",
            )

            val locked =
                LauncherAccessibilityService.lockScreen()

            debugPrint.d(
                TAG,
                "lockScreen result=$locked",
            )

            if (locked) {
                return
            }
        }

        if (_deviceAdminEnabled.value) {

            debugPrint.d(
                TAG,
                "calling lockNow() via Device Admin",
            )

            val locked = lockWithDeviceAdmin(
                getApplication(),
            )

            debugPrint.d(
                TAG,
                "deviceAdmin lock result=$locked",
            )

            if (locked) {
                return
            }
        }

        debugPrint.d(
            TAG,
            "both unavailable, show dialog",
        )

        _dialogKind.value =
            AccessibilityDialogKind.Lock

        _showAccessibilityDialog.value = true
    }

    fun requestAccessibility() {
        _dialogKind.value =
            AccessibilityDialogKind.Lock

        _showAccessibilityDialog.value = true
    }

    fun requestShadeAccessibility() {
        _dialogKind.value =
            AccessibilityDialogKind.Shade

        _showAccessibilityDialog.value = true
    }

    // ──────────────────────────────────────────────
    // App preferences
    // ──────────────────────────────────────────────

    fun toggleFavorite(app: LauncherApp) {

        viewModelScope.launch {

            val max = settings.value.maxPinned

            when (val result = togglePinUseCase(app, max)) {

                is ToggleResult.Success -> Unit

                is ToggleResult.Rejected -> {
                    _message.value = HomeMessage(R.string.home_pin_full, result.maxPinned)
                }
            }

            _selectedApp.value = null
        }
    }

    fun toggleDock(app: LauncherApp) {

        viewModelScope.launch {

            when (val result = toggleDockUseCase(app)) {

                is ToggleResult.Success -> Unit

                is ToggleResult.Rejected -> {
                    _message.value = HomeMessage(R.string.home_pin_full, result.maxPinned)
                }
            }

            _selectedApp.value = null
        }
    }

    internal suspend fun setAppCategories(apps: List<LauncherApp>, category: AppCategory) {
        setCategoryUseCase(apps, category)
    }

    fun setCategory(
        app: LauncherApp,
        category: AppCategory,
    ) {
        viewModelScope.launch {

            setCategoryUseCase(
                app,
                category,
            )

            _selectedApp.value = null
        }
    }

    // ──────────────────────────────────────────────
    // Messages
    // ──────────────────────────────────────────────

    fun consumeMessage() {
        _message.value = null
    }

    // ──────────────────────────────────────────────
    // Launch app
    // ──────────────────────────────────────────────

    private val _appOpeningConfirmation = MutableStateFlow<AppOpeningConfirmation?>(null)
    internal val appOpeningConfirmation = _appOpeningConfirmation.asStateFlow()

    private val launchFailures = Channel<Unit>(Channel.CONFLATED)
    internal val appLaunchFailures = launchFailures.receiveAsFlow()

    private val openingMessageStyles = AppOpeningMessageStyleMix()
    private val openingMessageRotations = mutableMapOf<Int, AppOpeningMessageRotation>()
    private var launchRequest: Job? = null

    fun launch(app: LauncherApp) {
        if (_appOpeningConfirmation.value != null || launchRequest?.isActive == true) return

        launchRequest = viewModelScope.launch {
            val currentApp = appsWithPrefs.value.firstOrNull { it.key == app.key } ?: app
            if (resolveAppOpeningPolicy(currentApp) == AppOpeningPolicy.Direct) {
                launchApp(currentApp)
                return@launch
            }

            val category = currentApp.category
            val preferences = settings.value
            val appContext = getApplication<Application>()
            val configuration = Configuration(appContext.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(preferences.language.code))
            }
            val resources = appContext.createConfigurationContext(configuration).resources
            val style = openingMessageStyles.next(preferences.appOpeningMessageStyle)
            val messagesRes = category.openingMessagesRes(style)
            val messageCount = resources.getStringArray(messagesRes).size
            val rotation = openingMessageRotations.getOrPut(messagesRes) { AppOpeningMessageRotation() }
            val variant = rotation.next(messageCount)
            val now = Instant.now()
            val schedule = preferences.appOpeningDaySchedule
                ?: AppOpeningDaySchedule.defaultFor(preferences.language)
            _appOpeningConfirmation.value = AppOpeningConfirmation(
                app = currentApp,
                messagesRes = messagesRes,
                messageVariant = variant,
                dayPart = schedule.partAt(now.atZone(ZoneId.systemDefault()).toLocalTime()),
                prayer = activeCalendars.value?.appOpeningPrayerContext(now),
            )
        }
    }

    internal fun confirmAppOpening(request: AppOpeningConfirmation) {
        if (_appOpeningConfirmation.value !== request) return
        _appOpeningConfirmation.value = null
        launchApp(request.app)
    }

    internal fun dismissAppOpening(request: AppOpeningConfirmation) {
        if (_appOpeningConfirmation.value === request) {
            _appOpeningConfirmation.value = null
        }
    }

    internal fun cancelAppOpening() {
        launchRequest?.cancel()
        _appOpeningConfirmation.value = null
    }

    private fun launchApp(app: LauncherApp) {
        val context = getApplication<Application>()
        val launched = try {
            if (app.isWork && app.userHandle != null && app.componentName.isNotBlank()) {
                val launcherApps = context.getSystemService(LauncherApps::class.java)
                val component = ComponentName.unflattenFromString(app.componentName)
                if (launcherApps != null && component != null) {
                    launcherApps.startMainActivity(component, app.userHandle, null, null)
                    true
                } else {
                    false
                }
            } else {
                val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (intent != null) {
                    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    true
                } else {
                    false
                }
            }
        } catch (error: Exception) {
            debugPrint.d(TAG, "app launch failed: ${error.javaClass.simpleName}")
            false
        }
        if (!launched) launchFailures.trySend(Unit)
    }

    // ──────────────────────────────────────────────
    // Drawer
    // ──────────────────────────────────────────────

    fun openDrawer() {
        _drawerVisible.value = true
    }

    fun closeDrawer() {
        _drawerVisible.value = false
        _searchQuery.value = ""
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    // ──────────────────────────────────────────────
    // App context menu
    // ──────────────────────────────────────────────

    fun selectAppForMenu(app: LauncherApp) {
        _selectedApp.value = app
    }

    fun dismissMenu() {
        _selectedApp.value = null
    }

    // ──────────────────────────────────────────────
    // App information
    // ──────────────────────────────────────────────

    fun openAppInfo(app: LauncherApp) {

        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        ).apply {

            data = Uri.parse(
                "package:${app.packageName}",
            )

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK,
            )

            if (app.isWork && app.userHandle != null) {
                putExtra(
                    Intent.EXTRA_USER,
                    app.userHandle,
                )
            }
        }

        getApplication<Application>()
            .startActivity(intent)

        _selectedApp.value = null
    }

    // ──────────────────────────────────────────────
    // Uninstall
    // ──────────────────────────────────────────────

    fun requestUninstall(app: LauncherApp) {

        val intent = Intent(
            Intent.ACTION_DELETE,
        ).apply {

            data = Uri.parse(
                "package:${app.packageName}",
            )

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK,
            )

            if (app.isWork && app.userHandle != null) {
                putExtra(
                    Intent.EXTRA_USER,
                    app.userHandle,
                )
            }
        }

        getApplication<Application>()
            .startActivity(intent)

        _selectedApp.value = null
    }

    // ──────────────────────────────────────────────
    // Cleanup
    // ──────────────────────────────────────────────

    override fun onCleared() {

        debugPrint.d(
            TAG,
            "onCleared: " +
                    "pid=${Process.myPid()} " +
                    "vm=${System.identityHashCode(this)}",
        )

        // Invalidate any outstanding catalogue result.
        appsReloadGeneration++

        appsReloadJob?.cancel()
        appsReloadJob = null

        defaultLauncherCheckJob?.cancel()
        defaultLauncherCheckJob = null

        stopPackageListener()

        super.onCleared()
    }
}