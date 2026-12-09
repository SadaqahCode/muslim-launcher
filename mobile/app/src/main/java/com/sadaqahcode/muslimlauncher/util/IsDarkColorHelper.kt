package com.sadaqahcode.muslimlauncher.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import com.flagodna.debugprint.debugPrint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt


private const val TAG = "IsDarkModeHelper"
private const val DARK_LUMINANCE_THRESHOLD = 0.45f
private const val TEXT_REGION_FRACTION = 0.40f

internal fun isDarkColor(hex: String): Boolean {
    val parsed = runCatching { hex.toColorInt() }.getOrNull()
        ?: return false
    return ColorUtils.calculateLuminance(parsed) < DARK_LUMINANCE_THRESHOLD
}

internal fun isDarkGradient(start: String, end: String): Boolean {
    val startL = runCatching {
        ColorUtils.calculateLuminance(start.toColorInt())
    }.getOrNull() ?: return false
    val endL = runCatching {
        ColorUtils.calculateLuminance(end.toColorInt())
    }.getOrNull() ?: return false
    return (startL + endL) / 2f < DARK_LUMINANCE_THRESHOLD
}

internal suspend fun isDarkImage(context: Context, uriString: String, darkenAlpha: Float): Boolean =
    withContext(Dispatchers.IO) {
        runCatching {
            val uri = uriString.toUri()
            val opts = BitmapFactory.Options().apply { inSampleSize = 8 }
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return@runCatching true

            val sampleHeight = (bmp.height * TEXT_REGION_FRACTION)
                .toInt()
                .coerceAtLeast(1)

            val pixels = IntArray(bmp.width * sampleHeight)
            bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, sampleHeight)
            debugPrint.d("$TAG: sampled ${bmp.width}×$sampleHeight = ${pixels.size} px")
            bmp.recycle()

            if (pixels.isEmpty()) return@runCatching true

            val overlay = ColorUtils.setAlphaComponent(Color.BLACK, (darkenAlpha * 255).roundToInt())
            val avg = pixels.sumOf { pixel ->
                val darkened = ColorUtils.compositeColors(overlay, pixel)
                ColorUtils.calculateLuminance(darkened)
            } / pixels.size
            val isDark = avg < DARK_LUMINANCE_THRESHOLD
            debugPrint.d(
                "$TAG: avg=${"%.4f".format(avg)} " +
                        "threshold=$DARK_LUMINANCE_THRESHOLD → isDark=$isDark"
            )
            isDark
        }.getOrElse { e ->
            debugPrint.e("$TAG: ${e::class.simpleName}: ${e.message} → default dark")
            true
        }
    }
