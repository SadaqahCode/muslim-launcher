
package com.sadaqahcode.muslimlauncher.ui.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.sadaqahcode.muslimlauncher.R

// ══════════════════════════════════════════════════════════════════════
// FONT FAMILIES
// ══════════════════════════════════════════════════════════════════════

private val SupportsVariableFonts =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O

private val DisplayWeight = FontWeight(350)

// Source Sans 3
// Functional typography for everyday interaction.

@OptIn(ExperimentalTextApi::class)
private fun sourceSansFont(weight: FontWeight): Font =
    Font(
        resId = R.font.source_sans3_variable,
        weight = weight,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(weight.weight),
        ),
    )

private val SourceSans =
    if (SupportsVariableFonts) {
        FontFamily(
            sourceSansFont(FontWeight.Light),
            sourceSansFont(FontWeight.Normal),
            sourceSansFont(FontWeight.Medium),
            sourceSansFont(FontWeight.SemiBold),
            sourceSansFont(FontWeight.Bold),
        )
    } else {
        FontFamily.SansSerif
    }

// Source Serif 4
// Expressive typography for reflection and meaningful moments.

@OptIn(ExperimentalTextApi::class)
private fun sourceSerifFamily(
    weight: FontWeight,
    opticalSize: TextUnit,
): FontFamily =
    if (SupportsVariableFonts) {
        FontFamily(
            Font(
                resId = R.font.source_serif4_variable,
                weight = weight,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(weight.weight),
                    FontVariation.opticalSizing(opticalSize),
                ),
            ),
        )
    } else {
        FontFamily.Serif
    }

// Display — large optical sizes.

private val SerifDisplayLarge =
    sourceSerifFamily(DisplayWeight, 56.sp)

private val SerifDisplayMedium =
    sourceSerifFamily(DisplayWeight, 48.sp)

private val SerifDisplaySmall =
    sourceSerifFamily(DisplayWeight, 36.sp)

// Headlines — balanced optical sizes.

private val SerifHeadlineLarge =
    sourceSerifFamily(FontWeight.Normal, 32.sp)

private val SerifHeadlineMedium =
    sourceSerifFamily(FontWeight.Normal, 28.sp)

private val SerifHeadlineSmall =
    sourceSerifFamily(FontWeight.Normal, 24.sp)

// Titles — compact optical size.

private val SerifTitle =
    sourceSerifFamily(FontWeight.Medium, 22.sp)

// ══════════════════════════════════════════════════════════════════════
// MATERIAL 3 TYPOGRAPHY
// ══════════════════════════════════════════════════════════════════════

val Typography = Typography(

    // ── DISPLAY ──────────────────────────────────────────────────────
    // Prayer moments, prominent statements, and large time displays.

    displayLarge = TextStyle(
        fontFamily = SerifDisplayLarge,
        fontWeight = DisplayWeight,
        fontSize = 56.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.75f).sp,
    ),

    displayMedium = TextStyle(
        fontFamily = SerifDisplayMedium,
        fontWeight = DisplayWeight,
        fontSize = 48.sp,
        lineHeight = 56.sp,
        letterSpacing = (-0.5f).sp,
    ),

    displaySmall = TextStyle(
        fontFamily = SerifDisplaySmall,
        fontWeight = DisplayWeight,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.25f).sp,
    ),

    // ── HEADLINE ─────────────────────────────────────────────────────
    // Reflective headings and meaningful section introductions.

    headlineLarge = TextStyle(
        fontFamily = SerifHeadlineLarge,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.25f).sp,
    ),

    headlineMedium = TextStyle(
        fontFamily = SerifHeadlineMedium,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),

    headlineSmall = TextStyle(
        fontFamily = SerifHeadlineSmall,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
    ),

    // ── TITLE ────────────────────────────────────────────────────────
    // Serif page titles and functional sans-serif titles.

    titleLarge = TextStyle(
        fontFamily = SerifTitle,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),

    titleMedium = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
    ),

    titleSmall = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),

    // ── BODY ─────────────────────────────────────────────────────────
    // Quiet, readable typography for everyday information.

    bodyLarge = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),

    bodyMedium = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
    ),

    bodySmall = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),

    // ── LABEL ────────────────────────────────────────────────────────
    // Buttons, navigation, metadata, and compact controls.

    labelLarge = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),

    labelMedium = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
    ),

    labelSmall = TextStyle(
        fontFamily = SourceSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
    ),
)
