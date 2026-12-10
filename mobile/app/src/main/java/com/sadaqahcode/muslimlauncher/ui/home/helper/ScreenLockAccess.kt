package com.sadaqahcode.muslimlauncher.ui.home.helper

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.sadaqahcode.muslimlauncher.domain.model.ScreenLockMethod
import com.sadaqahcode.muslimlauncher.service.LauncherAccessibilityService
import com.sadaqahcode.muslimlauncher.service.LauncherDeviceAdminReceiver

internal object ScreenLockAccess {
    val supportsAccessibility = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

    fun preferredMethod(
        selected: ScreenLockMethod?,
        accessibilityGranted: Boolean,
        deviceAdminGranted: Boolean,
    ): ScreenLockMethod = when {
        !supportsAccessibility -> ScreenLockMethod.DeviceAdmin
        selected != null -> selected
        !accessibilityGranted && deviceAdminGranted -> ScreenLockMethod.DeviceAdmin
        else -> ScreenLockMethod.Accessibility
    }

    fun isGranted(context: Context, method: ScreenLockMethod): Boolean = when (method) {
        ScreenLockMethod.Accessibility -> supportsAccessibility && (
            LauncherAccessibilityService.instance != null ||
                isAccessibilityServiceEnabled(context, LauncherAccessibilityService::class.java)
            )
        ScreenLockMethod.DeviceAdmin -> context.getSystemService(DevicePolicyManager::class.java)
            ?.isAdminActive(adminComponent(context)) == true
    }

    fun lock(context: Context, method: ScreenLockMethod): Boolean = try {
        when (method) {
            ScreenLockMethod.Accessibility -> LauncherAccessibilityService.lockScreen()
            ScreenLockMethod.DeviceAdmin -> {
                val manager = context.getSystemService(DevicePolicyManager::class.java)
                if (manager != null && manager.isAdminActive(adminComponent(context))) {
                    manager.lockNow()
                    true
                } else {
                    false
                }
            }
        }
    } catch (_: SecurityException) {
        false
    }

    fun openSetup(context: Context, method: ScreenLockMethod, explanation: String): Boolean {
        val intent = when (method) {
            ScreenLockMethod.Accessibility -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            ScreenLockMethod.DeviceAdmin -> Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent(context))
                .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, explanation)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun adminComponent(context: Context) =
        ComponentName(context, LauncherDeviceAdminReceiver::class.java)
}
