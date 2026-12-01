package com.sadaqahcode.muslimlauncher.data.local.defaults

import com.sadaqahcode.muslimlauncher.util.normalizeLanguage

/**
 * Localized Hijri month names.
 *
 * Names follow common usage in each supported language rather
 * than strict academic transliteration or formal spelling standards.
 *
 * Month numbers follow the Hijri calendar order (1–12).
 * Unsupported languages fall back to English.
 */
object HijriMonthDefaults {

    private const val DEFAULT_LANGUAGE = "en"

    private val months: Map<String, List<String>> = mapOf(

        // English
        "en" to listOf(
            "Muharram",
            "Safar",
            "Rabi al-Awwal",
            "Rabi al-Thani",
            "Jumada al-Awwal",
            "Jumada al-Thani",
            "Rajab",
            "Sha'ban",
            "Ramadan",
            "Shawwal",
            "Dhul Qa'dah",
            "Dhul Hijjah",
        ),

        // Indonesian
        "id" to listOf(
            "Muharram",
            "Safar",
            "Rabiul Awal",
            "Rabiul Akhir",
            "Jumadil Awal",
            "Jumadil Akhir",
            "Rajab",
            "Sya'ban",
            "Ramadhan",
            "Syawal",
            "Dzulqa'dah",
            "Dzulhijjah",
        ),

        // Arabic
        "ar" to listOf(
            "المحرم",
            "صفر",
            "ربيع الأول",
            "ربيع الآخر",
            "جمادى الأولى",
            "جمادى الآخرة",
            "رجب",
            "شعبان",
            "رمضان",
            "شوال",
            "ذو القعدة",
            "ذو الحجة",
        ),

        // Malay
        "ms" to listOf(
            "Muharram",
            "Safar",
            "Rabiulawal",
            "Rabiulakhir",
            "Jamadilawal",
            "Jamadilakhir",
            "Rejab",
            "Syaaban",
            "Ramadan",
            "Syawal",
            "Zulkaedah",
            "Zulhijjah",
        ),

        // Urdu
        "ur" to listOf(
            "محرم",
            "صفر",
            "ربیع الاول",
            "ربیع الثانی",
            "جمادی الاول",
            "جمادی الثانی",
            "رجب",
            "شعبان",
            "رمضان",
            "شوال",
            "ذی القعدہ",
            "ذی الحجہ",
        ),

        // Hindi
        "hi" to listOf(
            "मुहर्रम",
            "सफ़र",
            "रबीउल अव्वल",
            "रबीउस सानी",
            "जमादीउल अव्वल",
            "जमादीउस सानी",
            "रजब",
            "शाबान",
            "रमज़ान",
            "शव्वाल",
            "ज़िलक़द",
            "ज़िलहिज्जा",
        ),
    )

    /**
     * Returns the localized Hijri month name.
     *
     * @param month Hijri month number (1–12).
     * @param language Language code or regional locale tag.
     * @return Localized month name, or null for an invalid month.
     */
    fun getName(
        month: Int,
        language: String = DEFAULT_LANGUAGE,
    ): String? {
        if (month !in 1..12) return null

        return getAll(language)[month - 1]
    }

    /**
     * Returns all twelve Hijri month names in chronological order.
     *
     * Unsupported languages fall back to English.
     */
    fun getAll(
        language: String = DEFAULT_LANGUAGE,
    ): List<String> {
        return months[language.normalizeLanguage()]
            ?: months.getValue(DEFAULT_LANGUAGE)
    }
}