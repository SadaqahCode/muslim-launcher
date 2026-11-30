package com.sadaqahcode.muslimlauncher.data.local.fallback

import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.Dhikr
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrEntry
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItemTranslation
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrTranslation

/**
 * Built-in dhikr catalogue available before local cache
 * or network data is resolved.
 *
 * Core phrase IDs and content follow the backend catalogue.
 */
object DefaultDhikrItems {

    private val istighfar = Dhikr(
        id = 1,
        arabic = "أَسْتَغْفِرُ اللَّهَ",
        transliteration = "Astaghfir(u) llāh(a)",
        reference = "Muslim 591; Muslim 2702a",
        translations = mapOf(
            "en" to DhikrTranslation(
                title = "Istighfar",
                text = "I seek forgiveness from Allah.",
                transliteration = "Astaghfiru llaah",
            ),
            "id" to DhikrTranslation(
                title = "Istighfar",
                text = "Aku memohon ampun kepada Allah.",
                transliteration = "Astaghfiru llaah",
            ),
            "ar" to DhikrTranslation(
                title = "الاستغفار",
                text = "أستغفر الله",
                transliteration = null,
            ),
            "ms" to DhikrTranslation(
                title = "Istighfar",
                text = "Aku memohon keampunan daripada Allah",
                transliteration = null,
            ),
            "ur" to DhikrTranslation(
                title = "استغفار",
                text = "میں اللہ سے بخشش مانگتا ہوں",
                transliteration = null,
            ),
            "hi" to DhikrTranslation(
                title = "इस्तिग़फ़ार",
                text = "मैं अल्लाह से माफ़ी माँगता हूँ",
                transliteration = null,
            ),
        ),
    )

    private val tasbih = Dhikr(
        id = 2,
        arabic = "سُبْحَانَ اللَّهِ",
        transliteration = "Subḥān(a) llāh(i)",
        reference = "Muslim 597a; Muslim 596a; Bukhari 843; Abu Dawud 5065",
        translations = mapOf(
            "en" to DhikrTranslation(
                title = "Tasbih",
                text = "Glory be to Allah.",
                transliteration = "Subhaana llaah",
            ),
            "id" to DhikrTranslation(
                title = "Tasbih",
                text = "Maha Suci Allah.",
                transliteration = "Subhaana llaah",
            ),
            "ar" to DhikrTranslation(
                title = "التسبيح",
                text = "سبحان الله",
                transliteration = null,
            ),
            "ms" to DhikrTranslation(
                title = "Tasbih",
                text = "Maha Suci Allah",
                transliteration = null,
            ),
            "ur" to DhikrTranslation(
                title = "تسبیح",
                text = "اللہ پاک ہے",
                transliteration = null,
            ),
            "hi" to DhikrTranslation(
                title = "तस्बीह",
                text = "अल्लाह पवित्र है",
                transliteration = null,
            ),
        ),
    )

    private val tahmid = Dhikr(
        id = 3,
        arabic = "ٱلْحَمْدُ لِلَّهِ",
        transliteration = "Al-ḥamd(u) lillāh(i)",
        reference = "Muslim 597a; Muslim 596a; Bukhari 843; Abu Dawud 5065",
        translations = mapOf(
            "en" to DhikrTranslation(
                title = "Tahmid",
                text = "All praise is due to Allah.",
                transliteration = "Al-hamdu lillaah",
            ),
            "id" to DhikrTranslation(
                title = "Tahmid",
                text = "Segala puji bagi Allah.",
                transliteration = "Al-hamdu lillaah",
            ),
            "ar" to DhikrTranslation(
                title = "التحميد",
                text = "الحمد لله",
                transliteration = null,
            ),
            "ms" to DhikrTranslation(
                title = "Tahmid",
                text = "Segala puji bagi Allah",
                transliteration = null,
            ),
            "ur" to DhikrTranslation(
                title = "تحمید",
                text = "تمام تعریفیں اللہ کے لیے ہیں",
                transliteration = null,
            ),
            "hi" to DhikrTranslation(
                title = "तहमीद",
                text = "सारी प्रशंसा अल्लाह के लिए है",
                transliteration = null,
            ),
        ),
    )

    private val takbir = Dhikr(
        id = 4,
        arabic = "اللَّهُ أَكْبَرُ",
        transliteration = "Allāh(u) akbar(u)",
        reference = "Muslim 597a; Muslim 596a; Bukhari 843; Abu Dawud 5065",
        translations = mapOf(
            "en" to DhikrTranslation(
                title = "Takbir",
                text = "Allah is the Greatest.",
                transliteration = "Allaahu akbar",
            ),
            "id" to DhikrTranslation(
                title = "Takbir",
                text = "Allah Maha Besar.",
                transliteration = "Allaahu akbar",
            ),
            "ar" to DhikrTranslation(
                title = "التكبير",
                text = "الله أكبر",
                transliteration = null,
            ),
            "ms" to DhikrTranslation(
                title = "Takbir",
                text = "Allah Maha Besar",
                transliteration = null,
            ),
            "ur" to DhikrTranslation(
                title = "تکبیر",
                text = "اللہ سب سے بڑا ہے",
                transliteration = null,
            ),
            "hi" to DhikrTranslation(
                title = "तकबीर",
                text = "अल्लाह सबसे बड़ा है",
                transliteration = null,
            ),
        ),
    )

    val ALL: List<DhikrItem> = listOf(
        DhikrItem(
            id = 1L,
            position = 0,
            translations = mapOf(
                "en" to DhikrItemTranslation(
                    name = "Daily istighfar 100 times",
                    text = "Al-Agharr al-Muzanī reports that the Prophet ﷺ sought Allah’s forgiveness a hundred times daily. Muslim 2702a.",
                ),
                "id" to DhikrItemTranslation(
                    name = "Istigfar harian 100 kali",
                    text = "Al-Agharr al-Muzanī meriwayatkan bahwa Nabi ﷺ memohon ampun kepada Allah seratus kali sehari. Muslim 2702a.",
                ),
            ),
            entries = listOf(
                DhikrEntry(
                    dhikr = istighfar,
                    repetitions = 100,
                ),
            ),
        ),

        DhikrItem(
            id = 5L,
            position = 4,
            translations = mapOf(
                "en" to DhikrItemTranslation(
                    name = "Dhikr after prayer (4)",
                    text = "Kaʿb bin ʿUjra reports 33 tasbih, 33 tahmid and 34 takbir after obligatory prayer. Muslim 596a.",
                ),
                "id" to DhikrItemTranslation(
                    name = "Zikir sesudah salat (4)",
                    text = "Kaʿb bin ʿUjra meriwayatkan tasbih 33, tahmid 33 dan takbir 34 kali sesudah salat wajib. Muslim 596a.",
                ),
            ),
            entries = listOf(
                DhikrEntry(
                    dhikr = tasbih,
                    repetitions = 33,
                ),
                DhikrEntry(
                    dhikr = tahmid,
                    repetitions = 33,
                ),
                DhikrEntry(
                    dhikr = takbir,
                    repetitions = 34,
                ),
            ),
        ),
    )
}