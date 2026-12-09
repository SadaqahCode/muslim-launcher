package com.sadaqahcode.muslimlauncher.domain.model

enum class PrayerHighlightDuration(val minutes: Int) {
    FifteenMinutes(15),
    ThirtyMinutes(30),
    SixtyMinutes(60),
    NinetyMinutes(90),
    OneHundredTwentyMinutes(120),
}

enum class HeroPrayer(val key: String, val defaultHighlightDuration: PrayerHighlightDuration) {
    Fajr("Fajr", PrayerHighlightDuration.SixtyMinutes),
    Dhuhr("Dhuhr", PrayerHighlightDuration.SixtyMinutes),
    Asr("Asr", PrayerHighlightDuration.SixtyMinutes),
    Maghrib("Maghrib", PrayerHighlightDuration.ThirtyMinutes),
    Isha("Isha", PrayerHighlightDuration.OneHundredTwentyMinutes),
}
