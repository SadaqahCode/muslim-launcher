package com.sadaqahcode.muslimlauncher.util

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import com.flagodna.debugprint.dprint

/**
 * Utilities for interacting with installed applications,
 * external links, and Android intent handlers.
 *
 * This utility does not manage launcher app state,
 * application categories, or intention confirmation.
 */
object AppUtils {

    private const val TAG = "AppUtils"

    private const val PLAY_STORE_PACKAGE =
        "com.android.vending"

    // ── PACKAGE AVAILABILITY ────────────────────────────────────────

    /**
     * Checks whether the given package is installed and visible
     * to the calling application in the current user profile.
     *
     * Results are not cached because package availability
     * may change during the launcher lifecycle.
     */
    fun isAppInstalled(
        context: Context,
        packageName: String,
    ): Boolean {
        if (packageName.isBlank()) return false

        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (error: SecurityException) {
            logFailure("Check package availability", error)
            false
        }
    }

    // ── APPLICATION LAUNCH ─────────────────────────────────────────

    /**
     * Launches an application using its main launch intent.
     *
     * @return true if the launch intent was successfully dispatched.
     */
    fun openApp(
        context: Context,
        packageName: String,
    ): Boolean {
        if (packageName.isBlank()) return false

        val intent = try {
            context.packageManager
                .getLaunchIntentForPackage(packageName)
        } catch (error: SecurityException) {
            logFailure("Resolve application launch intent", error)
            return false
        }

        if (intent == null) {
            dprint.d(TAG, "No application launch intent available")
            return false
        }

        return dispatchIntent(
            context = context,
            intent = intent,
            operation = "Launch application",
        )
    }

    /**
     * Opens an application if available.
     *
     * If the application cannot be launched, attempts to open
     * its Play Store listing instead.
     *
     * @return true if the application was launched directly.
     * Returns false if the store fallback was attempted,
     * regardless of whether the fallback succeeded.
     */
    fun openOrPlayStore(
        context: Context,
        packageName: String,
    ): Boolean {
        if (packageName.isBlank()) return false

        if (openApp(context, packageName)) {
            return true
        }

        openPlayStore(context, packageName)

        return false
    }

    // ── APPLICATION STORE ───────────────────────────────────────────

    /**
     * Opens the Play Store listing for the given package.
     *
     * Prefers the Google Play Store application and falls back
     * to an external web handler when unavailable.
     *
     * @return true if either intent was successfully dispatched.
     */
    fun openPlayStore(
        context: Context,
        packageName: String,
    ): Boolean {
        if (packageName.isBlank()) return false

        val marketUri = AppLinks.PLAY_STORE_MARKET_DETAILS
            .toUri()
            .buildUpon()
            .appendQueryParameter("id", packageName)
            .build()

        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            marketUri,
        ).apply {
            setPackage(PLAY_STORE_PACKAGE)
        }

        if (
            dispatchIntent(
                context = context,
                intent = marketIntent,
                operation = "Open Play Store",
            )
        ) {
            return true
        }

        val webUri = AppLinks.PLAY_STORE_WEB_DETAILS
            .toUri()
            .buildUpon()
            .appendQueryParameter("id", packageName)
            .build()

        return openLink(
            context = context,
            url = webUri.toString(),
        )
    }

    // ── EXTERNAL LINKS ──────────────────────────────────────────────

    /**
     * Opens a web link or deep link using an appropriate
     * Android intent handler.
     *
     * This method expects a trusted application-provided URI.
     * Untrusted external input must be validated by the caller.
     *
     * @return true if the intent was successfully dispatched.
     */
    fun openLink(
        context: Context,
        url: String,
    ): Boolean {
        if (url.isBlank()) return false

        val uri = url.trim().toUri()

        if (uri.scheme.isNullOrBlank()) {
            dprint.d(TAG, "External link has no URI scheme")
            return false
        }

        if (
            (
                    uri.scheme.equals("http", ignoreCase = true) ||
                            uri.scheme.equals("https", ignoreCase = true)
                    ) && uri.host.isNullOrBlank()
        ) {
            dprint.d(TAG, "Web link has no valid host")
            return false
        }

        val intent = Intent(
            Intent.ACTION_VIEW,
            uri.normalizeScheme(),
        )

        return dispatchIntent(
            context = context,
            intent = intent,
            operation = "Open external link",
        )
    }

    fun shareText(context: Context, text: String, chooserTitle: String): Boolean {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        return dispatchIntent(
            context = context,
            intent = Intent.createChooser(shareIntent, chooserTitle),
            operation = "Share text",
        )
    }

    // ── INTENT DISPATCH ──────────────────────────────────────────────

    /**
     * Dispatches an activity intent using the supplied context.
     *
     * Adds FLAG_ACTIVITY_NEW_TASK when an Activity context
     * is not available.
     */
    private fun dispatchIntent(
        context: Context,
        intent: Intent,
        operation: String,
    ): Boolean {
        val launchContext =
            context.findActivity() ?: context

        val launchIntent = Intent(intent).apply {
            if (launchContext !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        return try {
            launchContext.startActivity(launchIntent)
            true
        } catch (error: ActivityNotFoundException) {
            logFailure(operation, error)
            false
        } catch (error: SecurityException) {
            logFailure(operation, error)
            false
        } catch (error: IllegalArgumentException) {
            logFailure(operation, error)
            false
        }
    }

    // ── CONTEXT HELPERS ──────────────────────────────────────────────

    /**
     * Resolves an Activity from a potentially wrapped context.
     */
    private tailrec fun Context.findActivity(): Activity? =
        when (this) {
            is Activity -> this

            is ContextWrapper -> {
                val base = baseContext

                if (base == null || base === this) {
                    null
                } else {
                    base.findActivity()
                }
            }

            else -> null
        }

    // ── LOGGING ─────────────────────────────────────────────────────

    /**
     * Logs operation failures without exposing URLs,
     * package identifiers, or sensitive exception messages.
     */
    private fun logFailure(
        operation: String,
        error: Throwable,
    ) {
        dprint.e {
            "$TAG: $operation failed (${error.javaClass.simpleName})"
        }
    }
}