package com.sadaqahcode.muslimlauncher.util

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus

object DefaultLauncherDetector {

    fun detect(context: Context): DefaultLauncherStatus {
        val appContext = context.applicationContext

        // Android 10 and above:
        // Prefer the official HOME role API.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleStatus = detectHomeRole(appContext)

            if (roleStatus != null) {
                return roleStatus
            }
        }

        // Legacy Android or unavailable RoleManager.
        return resolveHomeActivity(appContext)
    }

    private fun detectHomeRole(
        context: Context,
    ): DefaultLauncherStatus? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return null
        }

        return try {
            val roleManager = context.getSystemService(
                RoleManager::class.java,
            ) ?: return null

            if (!roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return null
            }

            if (roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                DefaultLauncherStatus.Default
            } else {
                DefaultLauncherStatus.NotDefault
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun resolveHomeActivity(
        context: Context,
    ): DefaultLauncherStatus {
        return try {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)

            val resolved = if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ) {
                context.packageManager.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(
                        PackageManager.MATCH_DEFAULT_ONLY.toLong(),
                    ),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(
                    intent,
                    PackageManager.MATCH_DEFAULT_ONLY,
                )
            }

            val packageName = resolved
                ?.activityInfo
                ?.packageName

            when {
                packageName.isNullOrBlank() -> {
                    DefaultLauncherStatus.Unknown
                }

                // Android resolver or chooser.
                packageName == "android" -> {
                    DefaultLauncherStatus.Unknown
                }

                packageName == context.packageName -> {
                    DefaultLauncherStatus.Default
                }

                else -> {
                    DefaultLauncherStatus.NotDefault
                }
            }
        } catch (_: Exception) {
            DefaultLauncherStatus.Unknown
        }
    }
}