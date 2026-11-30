package com.sadaqahcode.muslimlauncher.ui.tools.components


import androidx.compose.ui.graphics.Color
import com.sadaqahcode.muslimlauncher.domain.model.ToolId

internal data class ToolAccent(
    val light: Color,
    val dark: Color,
) {
    fun resolve(isDark: Boolean): Color =
        if (isDark) dark else light
}

private val Blue = ToolAccent(
    light = Color(0xFF1976A3),
    dark = Color(0xFF65B6DA),
)

private val Gold = ToolAccent(
    light = Color(0xFF946B21),
    dark = Color(0xFFD8B66E),
)

private val Violet = ToolAccent(
    light = Color(0xFF7055B5),
    dark = Color(0xFFB0A0E5),
)

private val Rose = ToolAccent(
    light = Color(0xFFAB526F),
    dark = Color(0xFFE8A0B7),
)

private val Ruby = ToolAccent(
    light = Color(0xFFB54747),
    dark = Color(0xFFEE9996),
)

private val Green = ToolAccent(
    light = Color(0xFF367B50),
    dark = Color(0xFF83C49B),
)

private val Teal = ToolAccent(
    light = Color(0xFF087C77),
    dark = Color(0xFF64CEC1),
)

private val Orange = ToolAccent(
    light = Color(0xFFB45D25),
    dark = Color(0xFFF2AF76),
)

private val Indigo = ToolAccent(
    light = Color(0xFF4D5FA8),
    dark = Color(0xFF9EACF2),
)

private val Olive = ToolAccent(
    light = Color(0xFF59782E),
    dark = Color(0xFFB0CB78),
)

private val Earth = ToolAccent(
    light = Color(0xFF806047),
    dark = Color(0xFFCDB098),
)

private val Slate = ToolAccent(
    light = Color(0xFF52677D),
    dark = Color(0xFFA3B8CE),
)

internal fun toolAccent(id: ToolId): ToolAccent = when (id) {

    // Worship

    ToolId.Qibla -> Blue
    ToolId.Tasbih -> Gold
    ToolId.Salawat -> Ruby
    ToolId.Adhkar -> Green
    ToolId.DuaCollection -> Rose
    ToolId.PrayerFocus -> Indigo
    ToolId.PrayerTimes -> Blue
    ToolId.Jumuah -> Green
    ToolId.Manzil -> Teal
    ToolId.RemindMe -> Orange

    // Knowledge

    ToolId.AsmaulHusna -> Teal
    ToolId.IslamicKnowledge -> Gold
    ToolId.HadithReference -> Earth

    // Seasonal

    ToolId.Hijri -> Slate
    ToolId.IslamicCountdown -> Violet
    ToolId.RamadanPlanner -> Indigo

    // Journey

    ToolId.MasjidFinder -> Olive
    ToolId.TravelPrayerGuide -> Earth
    ToolId.HalalFoodFinder -> Green

    // Finance

    ToolId.IslamCalculator -> Orange
    ToolId.FaraidCalculator -> Teal
    ToolId.Sadaqah -> Rose
    ToolId.WasiatNotes -> Slate

    // Tracking

    ToolId.Fasting -> Violet
    ToolId.QadhaTracker -> Orange
    ToolId.QuranTracker -> Green
}
