package com.sadaqahcode.muslimlauncher.data.local.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector
import com.sadaqahcode.muslimlauncher.domain.model.ToolId

fun toolIcon(id: ToolId): ImageVector = when (id) {

    // Worship

    ToolId.Qibla -> Icons.Outlined.Explore
    ToolId.Tasbih -> Icons.Outlined.TouchApp
    ToolId.Salawat -> Icons.Outlined.Favorite
    ToolId.Adhkar -> Icons.AutoMirrored.Outlined.MenuBook
    ToolId.DuaCollection -> Icons.Outlined.VolunteerActivism
    ToolId.PrayerFocus -> Icons.Outlined.DoNotDisturbOn
    ToolId.PrayerTimes -> Icons.Outlined.AccessTime
    ToolId.Jumuah -> Icons.Outlined.Groups
    ToolId.Manzil -> Icons.Outlined.Shield
    ToolId.RemindMe -> Icons.Outlined.Alarm

    // Knowledge

    ToolId.AsmaulHusna -> Icons.Outlined.AutoStories
    ToolId.IslamicKnowledge -> Icons.Outlined.Lightbulb
    ToolId.HadithReference -> Icons.AutoMirrored.Outlined.LibraryBooks

    // Seasonal

    ToolId.Hijri -> Icons.Outlined.CalendarMonth
    ToolId.IslamicCountdown -> Icons.Outlined.HourglassBottom
    ToolId.RamadanPlanner -> Icons.AutoMirrored.Outlined.EventNote

    // Journey

    ToolId.MasjidFinder -> Icons.Outlined.Mosque
    ToolId.TravelPrayerGuide -> Icons.Outlined.Luggage
    ToolId.HalalFoodFinder -> Icons.Outlined.Restaurant

    // Finance

    ToolId.IslamCalculator -> Icons.Outlined.Calculate
    ToolId.FaraidCalculator -> Icons.Outlined.AccountTree
    ToolId.Sadaqah -> Icons.Outlined.Handshake
    ToolId.WasiatNotes -> Icons.Outlined.Description

    // Tracking

    ToolId.Fasting -> Icons.Outlined.DarkMode
    ToolId.QadhaTracker -> Icons.Outlined.History
    ToolId.QuranTracker -> Icons.Outlined.BookmarkBorder
}