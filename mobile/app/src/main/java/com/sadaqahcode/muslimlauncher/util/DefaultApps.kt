package com.sadaqahcode.muslimlauncher.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import android.telecom.TelecomManager
import androidx.core.net.toUri

internal data class DefaultApps(
    val phone: String?,
    val sms: String?,
    val browser: String?,
) {
    val packageNames: List<String>
        get() = listOfNotNull(phone, sms, browser).distinct()
}

internal fun getDefaultApps(context: Context): DefaultApps = DefaultApps(
    phone = getDefaultPhonePackage(context),
    sms = getDefaultSmsPackage(context),
    browser = context.packageManager.resolveDefaultBrowser(),
)

internal fun getDefaultPhonePackage(context: Context): String? = try {
    context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
} catch (_: SecurityException) {
    null
}

internal fun getDefaultSmsPackage(context: Context): String? = try {
    Telephony.Sms.getDefaultSmsPackage(context)
} catch (_: SecurityException) {
    null
}

private fun PackageManager.resolveDefaultBrowser(): String? {
    // A generic URL avoids matching a real site's app links. It is only resolved locally.
    val intent = Intent(Intent.ACTION_VIEW, "https://example.invalid".toUri())
        .addCategory(Intent.CATEGORY_BROWSABLE)
    val defaultOnly = PackageManager.MATCH_DEFAULT_ONLY

    val (resolved, candidates) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val flags = PackageManager.ResolveInfoFlags.of(defaultOnly.toLong())
        resolveActivity(intent, flags) to queryIntentActivities(intent, flags)
    } else {
        @Suppress("DEPRECATION")
        val resolved = resolveActivity(intent, defaultOnly)
        @Suppress("DEPRECATION")
        val candidates = queryIntentActivities(intent, defaultOnly)
        resolved to candidates
    }

    val activity = resolved?.activityInfo ?: return null
    // The system's chooser is not an application that can handle the web intent.
    return activity.packageName.takeIf { packageName ->
        candidates.any { candidate ->
            candidate.activityInfo?.let { it.packageName == packageName && it.name == activity.name } == true
        }
    }
}
