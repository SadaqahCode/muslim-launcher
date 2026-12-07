package com.sadaqahcode.muslimlauncher.util

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.domain.model.DefaultLauncherStatus

object DefaultLauncherDetector {

    fun detect(context: Context): DefaultLauncherStatus {
        val appContext = context.applicationContext

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return resolveHomeActivity(appContext)
        }

        val roleStatus = detectHomeRole(appContext)
        if (roleStatus == DefaultLauncherStatus.Default) return roleStatus

        val resolvedHome = resolveHomeActivity(appContext)
        val confirmed = confirmHomeRole(roleStatus, resolvedHome)
        debugPrint.d(
            "DefaultLauncherDetector",
            "role=$roleStatus resolvedHome=$resolvedHome confirmed=$confirmed",
        )
        return confirmed
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun detectHomeRole(context: Context): DefaultLauncherStatus = try {
        val roleManager = context.getSystemService(RoleManager::class.java)
        when {
            roleManager == null || !roleManager.isRoleAvailable(RoleManager.ROLE_HOME) ->
                DefaultLauncherStatus.Unknown

            roleManager.isRoleHeld(RoleManager.ROLE_HOME) -> DefaultLauncherStatus.Default
            else -> DefaultLauncherStatus.NotDefault
        }
    } catch (_: Exception) {
        DefaultLauncherStatus.Unknown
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

internal fun confirmHomeRole(
    roleStatus: DefaultLauncherStatus,
    resolvedHome: DefaultLauncherStatus,
): DefaultLauncherStatus = when {
    roleStatus == DefaultLauncherStatus.Default -> DefaultLauncherStatus.Default
    roleStatus == DefaultLauncherStatus.NotDefault && resolvedHome == DefaultLauncherStatus.NotDefault ->
        DefaultLauncherStatus.NotDefault

    else -> DefaultLauncherStatus.Unknown
}
