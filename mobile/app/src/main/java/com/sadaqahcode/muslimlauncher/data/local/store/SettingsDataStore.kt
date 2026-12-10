package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.sadaqahcode.muslimlauncher.di.UserSettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppIconShape
import com.sadaqahcode.muslimlauncher.domain.model.AppIconSize
import com.sadaqahcode.muslimlauncher.domain.model.AppItemLayout
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDayPart
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDaySchedule
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningMessageStyle
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicies
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicy
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.DEFAULT_WALLPAPER_DARKEN_PERCENT
import com.sadaqahcode.muslimlauncher.domain.model.ColorSource
import com.sadaqahcode.muslimlauncher.domain.model.DarkMode
import com.sadaqahcode.muslimlauncher.domain.model.IbadahModeSettings
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout
import com.sadaqahcode.muslimlauncher.domain.model.HeroPrayer
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHighlightDuration
import com.sadaqahcode.muslimlauncher.domain.model.PrayerCountdownInterval
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHeroDisplay
import com.sadaqahcode.muslimlauncher.domain.model.ScreenLockMethod
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore @Inject constructor(
    @UserSettingsDataStore private val dataStore: DataStore<Preferences>,
) {

    private object Keys {
        val ibadahModeActive = booleanPreferencesKey("ibadah_mode_active")
        val ibadahModeOnboardingDone = booleanPreferencesKey("ibadah_mode_onboarding_done")
        val ibadahModeApps = stringSetPreferencesKey("ibadah_mode_apps")
        val appOpeningDaySchedule = stringPreferencesKey("app_opening_day_schedule")
        val appOpeningMessageStyle = stringPreferencesKey("app_opening_message_style")
        val deenOpeningPolicy = stringPreferencesKey("deen_opening_policy")
        val necessaryOpeningPolicy = stringPreferencesKey("necessary_opening_policy")
        val language = stringPreferencesKey("language")
        val welcomeCompleted = booleanPreferencesKey("welcome_completed")
        val defaultAppCategoriesInitialized = booleanPreferencesKey("default_app_categories_initialized")
        val iconSize = stringPreferencesKey("icon_size")
        val textSize = stringPreferencesKey("text_size")
        val itemLayout = stringPreferencesKey("item_layout")
        val iconShape = stringPreferencesKey("icon_shape")
        val drawerLayout = stringPreferencesKey("drawer_layout")
        val homeColumns = intPreferencesKey("home_columns")
        val drawerColumns = intPreferencesKey("drawer_columns")
        val dockSlots = intPreferencesKey("dock_slots")
        val darkMode = stringPreferencesKey("dark_mode")
        val maxPinned = intPreferencesKey("max_pinned")
        val paddingTopEnabled = booleanPreferencesKey("padding_top_enabled")
        val widgetPageEnabled = booleanPreferencesKey("widget_page_enabled")
        val doubleTapLockEnabled = booleanPreferencesKey("double_tap_lock_enabled")
        val screenLockMethod = stringPreferencesKey("screen_lock_method")
        val prayerCountdownInterval = stringPreferencesKey("prayer_countdown_interval")
        val prayerHeroDisplay = stringPreferencesKey("prayer_hero_display")
        val prayerHighlightDurations = HeroPrayer.entries.associateWith {
            stringPreferencesKey("prayer_highlight_${it.key.lowercase()}")
        }
        val clockFormat = stringPreferencesKey("clock_format")

        // Color source
        val colorSource = stringPreferencesKey("color_source")
        val customSeedColor = stringPreferencesKey("custom_seed_color")

        // Wallpaper
        val wallpaperMode = stringPreferencesKey("wallpaper_mode")
        val wallpaperColor = stringPreferencesKey("wallpaper_color")
        val wallpaperGradientStart = stringPreferencesKey("wallpaper_gradient_start")
        val wallpaperGradientEnd = stringPreferencesKey("wallpaper_gradient_end")
        val wallpaperImageUri = stringPreferencesKey("wallpaper_image_uri")
        val wallpaperBlurEnabled = booleanPreferencesKey("wallpaper_blur_enabled")
        val wallpaperBlurRadius = intPreferencesKey("wallpaper_blur_radius")
        val wallpaperDarkenEnabled = booleanPreferencesKey("wallpaper_darken_enabled")
        val wallpaperDarkenPercent = intPreferencesKey("wallpaper_darken_percent")
        val wallpaperTextMode = stringPreferencesKey("wallpaper_text_mode")
    }

    internal val welcomeCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.welcomeCompleted] == true
    }

    internal suspend fun completeWelcome() = write { it[Keys.welcomeCompleted] = true }

    internal val defaultAppCategoriesInitialized: Flow<Boolean> = dataStore.data.map {
        it[Keys.defaultAppCategoriesInitialized] == true
    }

    internal suspend fun markDefaultAppCategoriesInitialized() =
        write { it[Keys.defaultAppCategoriesInitialized] = true }

    val settings: Flow<UserSettings> = dataStore.data.map { p ->
        UserSettings(
            language = p.enumOr(Keys.language, AppLanguage.English),
            appOpeningDaySchedule = p[Keys.appOpeningDaySchedule]?.let(AppOpeningDaySchedule::decode),
            appOpeningMessageStyle = p.enumOr(Keys.appOpeningMessageStyle, AppOpeningMessageStyle.Islamic),
            iconSize = p.enumOr(Keys.iconSize, AppIconSize.Medium),
            textSize = p.enumOr(Keys.textSize, AppTextSize.Medium),
            itemLayout = p.enumOr(Keys.itemLayout, AppItemLayout.TextBelow),
            iconShape = p.enumOr(Keys.iconShape, AppIconShape.Rounded),
            drawerLayout = p.enumOr(Keys.drawerLayout, DrawerLayout.Grid),
            homeColumns = (p[Keys.homeColumns] ?: 4).coerceIn(2, 5),
            drawerColumns = (p[Keys.drawerColumns] ?: 4).coerceIn(3, 6),
            dockSlots = (p[Keys.dockSlots] ?: 4).coerceIn(3, 8),
            maxPinned = (p[Keys.maxPinned] ?: 8).coerceIn(4, 24),
            darkMode = p.enumOr(Keys.darkMode, DarkMode.Auto),
            paddingTopEnabled = p[Keys.paddingTopEnabled] ?: true,
            widgetPageEnabled = p[Keys.widgetPageEnabled] ?: true,
            doubleTapLockEnabled = p[Keys.doubleTapLockEnabled] ?: true,
            screenLockMethod = ScreenLockMethod.entries.firstOrNull { it.name == p[Keys.screenLockMethod] },

            colorSource = p.enumOr(Keys.colorSource, ColorSource.LauncherDefault),
            customSeedColor = p[Keys.customSeedColor] ?: "#FFFF8F00",

            wallpaperMode = p.enumOr(Keys.wallpaperMode, WallpaperMode.Gradient),
            wallpaperColor = p[Keys.wallpaperColor] ?: "#FF101613",
            wallpaperGradientStart = p[Keys.wallpaperGradientStart] ?: "#FFB9F547",
            wallpaperGradientEnd = p[Keys.wallpaperGradientEnd] ?: "#FF69D6A2",
            wallpaperImageUri = p[Keys.wallpaperImageUri]?.takeIf { it.isNotBlank() },
            wallpaperBlurEnabled = p[Keys.wallpaperBlurEnabled] ?: false,
            wallpaperBlurRadius = (p[Keys.wallpaperBlurRadius] ?: 20).coerceIn(1, 50),
            wallpaperDarkenEnabled = p[Keys.wallpaperDarkenEnabled] ?: false,
            wallpaperDarkenPercent =
                (p[Keys.wallpaperDarkenPercent] ?: DEFAULT_WALLPAPER_DARKEN_PERCENT).coerceIn(0, 100),
            wallpaperTextMode = p.enumOr(Keys.wallpaperTextMode, WallpaperTextMode.Auto),
            prayerCountdownInterval = p.enumOr(Keys.prayerCountdownInterval, PrayerCountdownInterval.OneMinute),
            prayerHeroDisplay = p.enumOr(Keys.prayerHeroDisplay, PrayerHeroDisplay.Clean),
            prayerHighlightDurations = Keys.prayerHighlightDurations.mapValues { (prayer, key) ->
                p.enumOr(key, prayer.defaultHighlightDuration)
            },
            clockFormat = p.enumOr(Keys.clockFormat, ClockFormat.TwentyFourHour),
        )
    }

    internal val appOpeningPolicies: Flow<AppOpeningPolicies> = dataStore.data.map { preferences ->
        AppOpeningPolicies(
            deen = preferences.enumOr(Keys.deenOpeningPolicy, AppOpeningPolicy.Direct),
            necessary = preferences.enumOr(Keys.necessaryOpeningPolicy, AppOpeningPolicy.Confirm),
        )
    }.distinctUntilChanged()

    internal suspend fun setAppOpeningPolicy(category: AppCategory, policy: AppOpeningPolicy) {
        val key = when (category) {
            AppCategory.DEEN -> Keys.deenOpeningPolicy
            AppCategory.DUNYA_NECESSARY -> Keys.necessaryOpeningPolicy
            AppCategory.DUNYA_OPTIONAL, AppCategory.FITNAH_RISK -> return
        }
        write { it[key] = policy.name }
    }

    internal suspend fun resetAppOpeningPolicies() = write {
        it.remove(Keys.deenOpeningPolicy)
        it.remove(Keys.necessaryOpeningPolicy)
    }

    val ibadahModeSettings: Flow<IbadahModeSettings> = dataStore.data.map { preferences ->
        IbadahModeSettings(
            active = preferences[Keys.ibadahModeActive] ?: false,
            appKeys = preferences[Keys.ibadahModeApps].orEmpty(),
            appSelectionInitialized = Keys.ibadahModeApps in preferences,
            onboardingDone = preferences[Keys.ibadahModeOnboardingDone] == true,
        )
    }.distinctUntilChanged()

    suspend fun setIbadahModeActive(active: Boolean) = write { it[Keys.ibadahModeActive] = active }

    suspend fun completeIbadahModeOnboarding() =
        write { it[Keys.ibadahModeOnboardingDone] = true }

    suspend fun seedIbadahModeApps(appKeys: Set<String>) = write { preferences ->
        if (preferences[Keys.ibadahModeActive] == true && Keys.ibadahModeApps !in preferences) {
            preferences[Keys.ibadahModeApps] = appKeys
        }
    }

    suspend fun toggleIbadahModeApp(key: String, availableKeys: Set<String>, limit: Int) = write { preferences ->
        val keys = preferences[Keys.ibadahModeApps].orEmpty()
        when {
            key in keys -> preferences[Keys.ibadahModeApps] = keys - key
            key in availableKeys && keys.count { it in availableKeys } < limit ->
                preferences[Keys.ibadahModeApps] = keys + key
        }
    }

    suspend fun setPrayerCountdownInterval(value: PrayerCountdownInterval) =
        write { it[Keys.prayerCountdownInterval] = value.name }

    suspend fun setAppOpeningDayPartStart(part: AppOpeningDayPart, time: java.time.LocalTime) =
        write { preferences ->
            val current = preferences[Keys.appOpeningDaySchedule]?.let(AppOpeningDaySchedule::decode)
                ?: AppOpeningDaySchedule.defaultFor(preferences.enumOr(Keys.language, AppLanguage.English))
            current.withStart(part, time)?.let { preferences[Keys.appOpeningDaySchedule] = it.encode() }
        }

    suspend fun resetAppOpeningDaySchedule() = write { it.remove(Keys.appOpeningDaySchedule) }

    suspend fun setAppOpeningMessageStyle(style: AppOpeningMessageStyle) =
        write { it[Keys.appOpeningMessageStyle] = style.name }

    suspend fun setClockFormat(value: ClockFormat) = write { it[Keys.clockFormat] = value.name }

    suspend fun setDoubleTapLockEnabled(enabled: Boolean) =
        write { it[Keys.doubleTapLockEnabled] = enabled }

    suspend fun setScreenLockMethod(method: ScreenLockMethod) =
        write { it[Keys.screenLockMethod] = method.name }

    suspend fun setWidgetPageEnabled(enabled: Boolean) =
        write { it[Keys.widgetPageEnabled] = enabled }

    suspend fun setPrayerHighlightDuration(prayer: HeroPrayer, duration: PrayerHighlightDuration) =
        write { it[Keys.prayerHighlightDurations.getValue(prayer)] = duration.name }

    suspend fun setPrayerHeroDisplay(value: PrayerHeroDisplay) =
        write { it[Keys.prayerHeroDisplay] = value.name }

    internal suspend fun initializeLanguage(default: AppLanguage): AppLanguage =
        dataStore.edit { preferences ->
            if (preferences[Keys.language] == null) preferences[Keys.language] = default.name
        }.enumOr(Keys.language, default)

    suspend fun setLanguage(v: AppLanguage) = write { it[Keys.language] = v.name }
    suspend fun setIconSize(v: AppIconSize) = write { it[Keys.iconSize] = v.name }
    suspend fun setTextSize(v: AppTextSize) = write { it[Keys.textSize] = v.name }
    suspend fun setItemLayout(v: AppItemLayout) = write { it[Keys.itemLayout] = v.name }
    suspend fun setIconShape(v: AppIconShape) = write { it[Keys.iconShape] = v.name }
    suspend fun setDrawerLayout(v: DrawerLayout) = write { it[Keys.drawerLayout] = v.name }
    suspend fun setHomeColumns(v: Int) = write { it[Keys.homeColumns] = v.coerceIn(2, 5) }
    suspend fun setDrawerColumns(v: Int) = write { it[Keys.drawerColumns] = v.coerceIn(3, 6) }
    suspend fun setDockSlots(v: Int) = write { it[Keys.dockSlots] = v.coerceIn(3, 8) }
    suspend fun setDarkMode(v: DarkMode) = write { it[Keys.darkMode] = v.name }
    suspend fun setMaxPinned(v: Int) = write { it[Keys.maxPinned] = v.coerceIn(4, 24) }
    suspend fun setPaddingTopEnabled(v: Boolean) =
        write { it[Keys.paddingTopEnabled] = v }

    suspend fun setColorSource(v: ColorSource) =
        write { it[Keys.colorSource] = v.name }
    suspend fun setCustomSeedColor(v: String) =
        write { it[Keys.customSeedColor] = v }

    suspend fun setWallpaperMode(v: WallpaperMode) =
        write { it[Keys.wallpaperMode] = v.name }
    suspend fun setWallpaperColor(v: String) =
        write { it[Keys.wallpaperColor] = v }
    suspend fun setWallpaperGradient(start: String, end: String) = write {
        it[Keys.wallpaperGradientStart] = start
        it[Keys.wallpaperGradientEnd] = end
    }
    suspend fun setWallpaperImageUri(v: String?) =
        write { it[Keys.wallpaperImageUri] = v ?: "" }
    suspend fun setWallpaperBlurEnabled(v: Boolean) =
        write { it[Keys.wallpaperBlurEnabled] = v }
    suspend fun setWallpaperBlurRadius(v: Int) =
        write { it[Keys.wallpaperBlurRadius] = v.coerceIn(1, 50) }
    suspend fun setWallpaperDarkenEnabled(enabled: Boolean) =
        write { it[Keys.wallpaperDarkenEnabled] = enabled }

    suspend fun setWallpaperDarkenPercent(percent: Int) =
        write { it[Keys.wallpaperDarkenPercent] = percent.coerceIn(0, 100) }

    suspend fun setWallpaperTextMode(v: WallpaperTextMode) =
        write { it[Keys.wallpaperTextMode] = v.name }

    private suspend fun write(block: (MutablePreferences) -> Unit) {
        dataStore.edit { block(it) }
    }

    private inline fun <reified E : Enum<E>> Preferences.enumOr(
        key: Preferences.Key<String>,
        default: E,
    ): E = this[key]?.let { runCatching { enumValueOf<E>(it) }.getOrNull() } ?: default
}