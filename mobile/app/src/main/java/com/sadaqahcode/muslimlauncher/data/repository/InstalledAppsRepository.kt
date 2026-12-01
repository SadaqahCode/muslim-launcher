package com.sadaqahcode.muslimlauncher.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.data.local.icon.shapeFor
import com.sadaqahcode.muslimlauncher.data.local.icon.toShapedBitmap
import com.sadaqahcode.muslimlauncher.domain.model.AppIconShape
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class InstalledAppsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private companion object {
        const val TAG = "InstalledAppsRepository"
        const val ICON_RENDER_DP = 96
    }

    // ──────────────────────────────────────────────
    // Cache models
    // ──────────────────────────────────────────────

    private data class IconConfig(
        val shape: AppIconShape,
        val sizePx: Int,
        val density: Float,
        val densityDpi: Int,
    )

    private data class IconKey(
        val packageName: String,
        val userId: Int,
        val componentName: String,
    )

    private data class CatalogueSnapshot(
        val apps: List<LauncherApp>,
        val config: IconConfig,
        val source: CatalogueSource,
    )

    private enum class CatalogueSource {
        LauncherApps,
        PackageManager,
    }

    private data class CatalogueResult(
        val apps: List<LauncherApp>,
        val source: CatalogueSource,
    )

    // ──────────────────────────────────────────────
    // Memory cache
    // ──────────────────────────────────────────────

    private val cacheLock = Any()

    private val iconCache =
        mutableMapOf<IconKey, ImageBitmap>()

    private var cachedIconConfig: IconConfig? = null

    private var catalogueSnapshot:
            CatalogueSnapshot? = null

    // ──────────────────────────────────────────────
    // Public catalogue API
    // ──────────────────────────────────────────────

    /**
     * Returns the last successfully loaded catalogue.
     *
     * Memory-only: survives ViewModel recreation,
     * but not process death.
     */
    fun getCachedApps(): List<LauncherApp>? =
        synchronized(cacheLock) {
            catalogueSnapshot?.apps
        }

    /**
     * Loads and reconciles installed launcher apps.
     *
     * Throws when refreshing an existing catalogue
     * fails, allowing the caller to retain old data.
     *
     * Must be called from a background dispatcher.
     */
    fun loadLaunchableApps(
        shape: AppIconShape,
        density: Density,
    ): List<LauncherApp> =
        synchronized(cacheLock) {

            val config = IconConfig(
                shape = shape,
                sizePx = (
                        ICON_RENDER_DP * density.density
                        ).roundToInt().coerceAtLeast(1),
                density = density.density,
                densityDpi = context.resources
                    .displayMetrics
                    .densityDpi,
            )

            prepareIconCache(config)

            val composeShape = shapeFor(shape)

            val previous = catalogueSnapshot

            debugPrint.d(
                TAG,
                "load start: " +
                        "previous=${previous?.apps?.size ?: 0} " +
                        "icons=${iconCache.size} " +
                        "sizePx=${config.sizePx}",
            )

            val result = try {

                CatalogueResult(
                    apps = loadViaLauncherApps(
                        config = config,
                        density = density,
                        composeShape = composeShape,
                    ),
                    source = CatalogueSource.LauncherApps,
                )

            } catch (e: Exception) {

                debugPrint.e(
                    TAG,
                    "LauncherApps query failed: " +
                            "${e.javaClass.simpleName}: " +
                            e.message,
                )

                // Do not silently replace an existing
                // multi-profile catalogue with a
                // personal-only fallback.
                if (
                    previous?.source ==
                    CatalogueSource.LauncherApps
                ) {
                    throw e
                }

                debugPrint.d(
                    TAG,
                    "using PackageManager fallback",
                )

                CatalogueResult(
                    apps = loadViaPackageManager(
                        config = config,
                        density = density,
                        composeShape = composeShape,
                    ),
                    source = CatalogueSource.PackageManager,
                )
            }

            val apps = result.apps.toList()

            pruneIconCache(apps)

            catalogueSnapshot = CatalogueSnapshot(
                apps = apps,
                config = config,
                source = result.source,
            )

            debugPrint.d(
                TAG,
                "load success: " +
                        "source=${result.source} " +
                        "apps=${apps.size} " +
                        "icons=${iconCache.size}",
            )

            apps
        }

    // ──────────────────────────────────────────────
    // Cache invalidation
    // ──────────────────────────────────────────────

    private fun prepareIconCache(
        config: IconConfig,
    ) {
        if (cachedIconConfig == config) {
            return
        }

        iconCache.clear()
        cachedIconConfig = config

        debugPrint.d(
            TAG,
            "icon cache reset: config=$config",
        )
    }

    /**
     * Invalidates icons belonging to one package.
     *
     * If userId is null, invalidates the package
     * across all accessible profiles.
     */
    fun invalidatePackage(
        packageName: String,
        userId: Int? = null,
    ) {
        synchronized(cacheLock) {

            iconCache.keys.removeAll { key ->
                key.packageName == packageName &&
                        (
                                userId == null ||
                                        key.userId == userId
                                )
            }

            debugPrint.d(
                TAG,
                "icon invalidated: " +
                        "package=$packageName " +
                        "user=$userId",
            )
        }
    }

    /**
     * Invalidates multiple packages within one profile.
     */
    fun invalidatePackages(
        packageNames: Collection<String>,
        userId: Int? = null,
    ) {
        if (packageNames.isEmpty()) {
            return
        }

        val packages = packageNames.toHashSet()

        synchronized(cacheLock) {

            iconCache.keys.removeAll { key ->
                key.packageName in packages &&
                        (
                                userId == null ||
                                        key.userId == userId
                                )
            }
        }
    }

    /**
     * Clears rendered icons without removing
     * the existing catalogue snapshot.
     */
    fun clearIconCache() {
        synchronized(cacheLock) {
            iconCache.clear()
            cachedIconConfig = null
        }
    }

    /**
     * Clears all repository memory state.
     *
     * Do not call during normal activity resume.
     */
    fun clearCache() {
        synchronized(cacheLock) {
            iconCache.clear()
            cachedIconConfig = null
            catalogueSnapshot = null
        }
    }

    private fun pruneIconCache(
        apps: List<LauncherApp>,
    ) {
        val activeKeys = apps.mapTo(HashSet()) { app ->
            IconKey(
                packageName = app.packageName,
                userId = app.userId,
                componentName = app.componentName,
            )
        }

        iconCache.keys.retainAll(activeKeys)
    }

    // ──────────────────────────────────────────────
    // LauncherApps primary source
    // ──────────────────────────────────────────────

    private fun loadViaLauncherApps(
        config: IconConfig,
        density: Density,
        composeShape: Shape,
    ): List<LauncherApp> {

        val launcherApps = context.getSystemService(
            Context.LAUNCHER_APPS_SERVICE,
        ) as? LauncherApps
            ?: error("LauncherApps service unavailable")

        val userManager = context.getSystemService(
            Context.USER_SERVICE,
        ) as? UserManager
            ?: error("UserManager service unavailable")

        val profiles = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            launcherApps.profiles
        } else {
            userManager.userProfiles
        }

        val result = mutableListOf<LauncherApp>()

        for (profile in profiles) {

            val userId = profile.hashCode()

            val isWork = isWorkProfile(
                userManager = userManager,
                profile = profile,
                userId = userId,
            )

            // Do not silently skip failed profile queries.
            // A partial catalogue must not replace a
            // previously successful catalogue.
            val activities = launcherApps.getActivityList(
                null,
                profile,
            )

            debugPrint.d(
                TAG,
                "profile query: " +
                        "user=$userId " +
                        "work=$isWork " +
                        "activities=${activities.size}",
            )

            for (info in activities) {

                val component = info.componentName

                val packageName = component.packageName

                if (packageName == context.packageName) {
                    continue
                }

                val componentName =
                    component.flattenToString()

                val cacheKey = IconKey(
                    packageName = packageName,
                    userId = userId,
                    componentName = componentName,
                )

                val icon = iconCache.getOrPut(cacheKey) {

                    info
                        .getBadgedIcon(config.densityDpi)
                        .toShapedBitmap(
                            config.sizePx,
                            composeShape,
                            density,
                        )
                }

                result.add(
                    LauncherApp(
                        packageName = packageName,
                        label = info.label.toString(),
                        icon = icon,
                        userId = userId,
                        isWork = isWork,
                        componentName = componentName,
                        userHandle = profile,
                    ),
                )
            }
        }

        return normalizeCatalogue(result)
    }

    // ──────────────────────────────────────────────
    // PackageManager fallback
    // ──────────────────────────────────────────────

    private fun loadViaPackageManager(
        config: IconConfig,
        density: Density,
        composeShape: Shape,
    ): List<LauncherApp> {

        val pm = context.packageManager

        val profile = Process.myUserHandle()

        val userId = profile.hashCode()

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolved = if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(
                    PackageManager.MATCH_ALL.toLong(),
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(
                intent,
                PackageManager.MATCH_ALL,
            )
        }

        val apps = resolved
            .asSequence()
            .filter {
                it.activityInfo.packageName !=
                        context.packageName
            }
            .map { info ->

                val activity = info.activityInfo

                val packageName =
                    activity.packageName

                val componentName =
                    android.content.ComponentName(
                        packageName,
                        activity.name,
                    ).flattenToString()

                val cacheKey = IconKey(
                    packageName = packageName,
                    userId = userId,
                    componentName = componentName,
                )

                val icon = iconCache.getOrPut(cacheKey) {

                    activity
                        .loadIcon(pm)
                        .toShapedBitmap(
                            config.sizePx,
                            composeShape,
                            density,
                        )
                }

                LauncherApp(
                    packageName = packageName,
                    label = info.loadLabel(pm).toString(),
                    icon = icon,
                    userId = userId,
                    isWork = false,
                    componentName = componentName,
                    userHandle = profile,
                )
            }
            .toList()

        return normalizeCatalogue(apps)
    }

    // ──────────────────────────────────────────────
    // Catalogue normalization
    // ──────────────────────────────────────────────

    private fun normalizeCatalogue(
        apps: List<LauncherApp>,
    ): List<LauncherApp> =
        apps
            .distinctBy {
                IconKey(
                    packageName = it.packageName,
                    userId = it.userId,
                    componentName = it.componentName,
                )
            }
            .sortedWith(
                compareBy<LauncherApp> {
                    it.label.lowercase(Locale.ROOT)
                }.thenBy {
                    it.packageName
                }.thenBy {
                    it.userId
                }.thenBy {
                    it.componentName
                },
            )

    // ──────────────────────────────────────────────
    // Work profile detection
    // ──────────────────────────────────────────────

    /**
     * Preserves the existing profile detection
     * strategy for minimum API 24.
     */
    private fun isWorkProfile(
        userManager: UserManager,
        profile: UserHandle,
        userId: Int,
    ): Boolean {

        if (profile == Process.myUserHandle()) {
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
}