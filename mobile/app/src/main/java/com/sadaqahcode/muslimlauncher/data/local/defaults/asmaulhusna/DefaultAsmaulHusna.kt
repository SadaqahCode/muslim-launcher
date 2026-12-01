package com.sadaqahcode.muslimlauncher.data.local.defaults.asmaulhusna

import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaTranslation

/**
 * Bundled Asmaul Husna catalogue.
 *
 * Position represents application display order,
 * not religious ranking.
 *
 * Translation and transliteration content must
 * undergo Arabic and native-language review.
 */
object DefaultAsmaulHusna {

    val ALL: List<AsmaulHusna> = listOf(

        // 01 — al-Raḥmān
        name(
            id = 1, position = 1,
            arabic = "الرَّحْمَٰن",
            transliteration = "al-Raḥmān",
            en = "The Most Compassionate",
            idMeaning = "Maha Pengasih",
            ar = "ذُو الرَّحْمَةِ الْوَاسِعَةِ",
            ms = "Maha Pemurah",
            ur = "بہت مہربان",
            hi = "बेहद मेहरबान",
            references = listOf("Quran 59:22", "Quran 1:3"),
        ),

        // 02 — al-Raḥīm
        name(
            id = 2, position = 2,
            arabic = "الرَّحِيم",
            transliteration = "al-Raḥīm",
            en = "The Most Merciful",
            idMeaning = "Maha Penyayang",
            ar = "كَثِيرُ الرَّحْمَةِ",
            ms = "Maha Penyayang",
            ur = "بہت رحم کرنے والا",
            hi = "बहुत रहम करने वाला",
            references = listOf("Quran 59:22", "Quran 1:3"),
        ),

        // 03 — al-Malik
        name(
            id = 3, position = 3,
            arabic = "الْمَلِك",
            transliteration = "al-Malik",
            en = "The King",
            idMeaning = "Maha Merajai",
            ar = "ذُو الْمُلْكِ",
            ms = "Maha Raja",
            ur = "بادشاہ",
            hi = "बादशाह",
            references = listOf("Quran 59:23", "Quran 62:1"),
        ),

        // 04 — al-Quddūs
        name(
            id = 4, position = 4,
            arabic = "الْقُدُّوس",
            transliteration = "al-Quddūs",
            en = "The Most Holy",
            idMeaning = "Maha Suci",
            ar = "الْمُنَزَّهُ عَنِ النَّقَائِصِ",
            ms = "Maha Suci",
            ur = "ہر نقص سے پاک",
            hi = "हर ऐब से पाक",
            references = listOf("Quran 59:23", "Quran 62:1"),
        ),

        // 05 — al-Salām
        name(
            id = 5, position = 5,
            arabic = "السَّلَام",
            transliteration = "al-Salām",
            en = "The Source of Peace",
            idMeaning = "Maha Pemberi Keselamatan",
            ar = "السَّالِمُ مِنْ كُلِّ نَقْصٍ",
            ms = "Maha Pemberi Kesejahteraan",
            ur = "سلامتی عطا کرنے والا",
            hi = "सलामती देने वाला",
            references = listOf("Quran 59:23"),
        ),

        // 06 — al-Muʾmin
        name(
            id = 6, position = 6,
            arabic = "الْمُؤْمِن",
            transliteration = "al-Muʾmin",
            en = "The Giver of Security",
            idMeaning = "Maha Pemberi Keamanan",
            ar = "الْمُؤَمِّنُ مِنَ الْخَوْفِ",
            ms = "Maha Pemberi Keamanan",
            ur = "امن عطا کرنے والا",
            hi = "अमन देने वाला",
            references = listOf("Quran 59:23"),
        ),

        // 07 — al-Muhaymin
        name(
            id = 7, position = 7,
            arabic = "الْمُهَيْمِن",
            transliteration = "al-Muhaymin",
            en = "The Guardian",
            idMeaning = "Maha Menjaga",
            ar = "الرَّقِيبُ الْحَافِظُ",
            ms = "Maha Pelindung",
            ur = "سب کا نگہبان",
            hi = "सबकी हिफ़ाज़त करने वाला",
            references = listOf("Quran 59:23"),
        ),

        // 08 — al-ʿAzīz
        name(
            id = 8, position = 8,
            arabic = "الْعَزِيز",
            transliteration = "al-ʿAzīz",
            en = "The Almighty",
            idMeaning = "Maha Perkasa",
            ar = "الْغَالِبُ الَّذِي لَا يُغْلَبُ",
            ms = "Maha Perkasa",
            ur = "سب پر غالب",
            hi = "सब पर ग़ालिब",
            references = listOf("Quran 59:23", "Quran 59:24"),
        ),

        // 09 — al-Jabbār
        name(
            id = 9, position = 9,
            arabic = "الْجَبَّار",
            transliteration = "al-Jabbār",
            en = "The Irresistible",
            idMeaning = "Maha Gagah",
            ar = "الْقَاهِرُ الْجَابِرُ",
            ms = "Maha Gagah",
            ur = "زبردست قدرت والا",
            hi = "ज़बरदस्त क़ुदरत वाला",
            references = listOf("Quran 59:23"),
        ),

        // 10 — al-Mutakabbir
        name(
            id = 10, position = 10,
            arabic = "الْمُتَكَبِّر",
            transliteration = "al-Mutakabbir",
            en = "The Supremely Great",
            idMeaning = "Maha Memiliki Kebesaran",
            ar = "ذُو الْكِبْرِيَاءِ",
            ms = "Maha Memiliki Kebesaran",
            ur = "عظمت و کبریائی والا",
            hi = "बड़ाई वाला",
            references = listOf("Quran 59:23"),
        ),

        // 11 — al-Khāliq
        name(
            id = 11, position = 11,
            arabic = "الْخَالِق",
            transliteration = "al-Khāliq",
            en = "The Creator",
            idMeaning = "Maha Pencipta",
            ar = "خَالِقُ كُلِّ شَيْءٍ",
            ms = "Maha Pencipta",
            ur = "پیدا کرنے والا",
            hi = "पैदा करने वाला",
            references = listOf("Quran 59:24", "Quran 39:62"),
        ),

        // 12 — al-Bāriʾ
        name(
            id = 12, position = 12,
            arabic = "الْبَارِئ",
            transliteration = "al-Bāriʾ",
            en = "The Maker",
            idMeaning = "Maha Mengadakan",
            ar = "الْمُوجِدُ لِلْخَلْقِ",
            ms = "Maha Menjadikan",
            ur = "وجود میں لانے والا",
            hi = "वजूद में लाने वाला",
            references = listOf("Quran 59:24"),
        ),

        // 13 — al-Muṣawwir
        name(
            id = 13, position = 13,
            arabic = "الْمُصَوِّر",
            transliteration = "al-Muṣawwir",
            en = "The Giver of Form",
            idMeaning = "Maha Membentuk Rupa",
            ar = "الْمُعْطِي لِكُلِّ مَخْلُوقٍ صُورَتَهُ",
            ms = "Maha Membentuk Rupa",
            ur = "صورت عطا کرنے والا",
            hi = "सूरत देने वाला",
            references = listOf("Quran 59:24"),
        ),

        // 14 — al-Ghaffār
        name(
            id = 14, position = 14,
            arabic = "الْغَفَّار",
            transliteration = "al-Ghaffār",
            en = "The Ever-Forgiving",
            idMeaning = "Maha Pengampun",
            ar = "كَثِيرُ الْمَغْفِرَةِ",
            ms = "Maha Pengampun",
            ur = "بار بار بخشنے والا",
            hi = "बार-बार बख़्शने वाला",
            references = listOf("Quran 20:82", "Quran 38:66"),
        ),

        // 15 — al-Qahhār
        name(
            id = 15, position = 15,
            arabic = "الْقَهَّار",
            transliteration = "al-Qahhār",
            en = "The All-Prevailing",
            idMeaning = "Maha Menaklukkan",
            ar = "الْقَاهِرُ لِكُلِّ شَيْءٍ",
            ms = "Maha Menundukkan",
            ur = "سب پر غلبہ رکھنے والا",
            hi = "सबको अपने क़ाबू में रखने वाला",
            references = listOf("Quran 13:16", "Quran 39:4"),
        ),

        // 16 — al-Wahhāb
        name(
            id = 16, position = 16,
            arabic = "الْوَهَّاب",
            transliteration = "al-Wahhāb",
            en = "The Generous Giver",
            idMeaning = "Maha Pemberi Karunia",
            ar = "كَثِيرُ الْهِبَاتِ",
            ms = "Maha Pemberi Kurnia",
            ur = "بے حساب عطا کرنے والا",
            hi = "बेशुमार अता करने वाला",
            references = listOf("Quran 3:8", "Quran 38:35"),
        ),

        // 17 — al-Razzāq
        name(
            id = 17, position = 17,
            arabic = "الرَّزَّاق",
            transliteration = "al-Razzāq",
            en = "The Provider",
            idMeaning = "Maha Pemberi Rezeki",
            ar = "كَثِيرُ الرِّزْقِ لِخَلْقِهِ",
            ms = "Maha Pemberi Rezeki",
            ur = "رزق عطا کرنے والا",
            hi = "रोज़ी देने वाला",
            references = listOf("Quran 51:58"),
        ),

        // 18 — al-Fattāḥ
        name(
            id = 18, position = 18,
            arabic = "الْفَتَّاح",
            transliteration = "al-Fattāḥ",
            en = "The Opener",
            idMeaning = "Maha Pembuka",
            ar = "الْفَاتِحُ الْحَاكِمُ بِالْحَقِّ",
            ms = "Maha Pembuka",
            ur = "کشادگی عطا کرنے والا",
            hi = "खोलने वाला",
            references = listOf("Quran 34:26"),
        ),

        // 19 — al-ʿAlīm
        name(
            id = 19, position = 19,
            arabic = "الْعَلِيم",
            transliteration = "al-ʿAlīm",
            en = "The All-Knowing",
            idMeaning = "Maha Mengetahui",
            ar = "الْمُحِيطُ عِلْمًا بِكُلِّ شَيْءٍ",
            ms = "Maha Mengetahui",
            ur = "سب کچھ جاننے والا",
            hi = "सब कुछ जानने वाला",
            references = listOf("Quran 2:32", "Quran 34:26"),
        ),

        // 20 — al-Qābiḍ
        name(
            id = 20, position = 20,
            arabic = "الْقَابِض",
            transliteration = "al-Qābiḍ",
            en = "The Withholder",
            idMeaning = "Maha Menyempitkan",
            ar = "الَّذِي يَقْبِضُ مَا يَشَاءُ",
            ms = "Maha Menyempitkan",
            ur = "تنگ کرنے والا",
            hi = "तंगी करने वाला",
            references = listOf("Abu Dawud 3451"),
        ),

        // 21 — al-Bāsiṭ
        name(
            id = 21, position = 21,
            arabic = "الْبَاسِط",
            transliteration = "al-Bāsiṭ",
            en = "The Expander",
            idMeaning = "Maha Melapangkan",
            ar = "الَّذِي يَبْسُطُ مَا يَشَاءُ",
            ms = "Maha Melapangkan",
            ur = "کشادگی دینے والا",
            hi = "कुशादगी देने वाला",
            references = listOf("Abu Dawud 3451"),
        ),

        // 22 — al-Khāfiḍ
        name(
            id = 22, position = 22,
            arabic = "الْخَافِض",
            transliteration = "al-Khāfiḍ",
            en = "The Lowerer",
            idMeaning = "Maha Merendahkan",
            ar = "الَّذِي يَخْفِضُ مَنْ يَشَاءُ",
            ms = "Maha Merendahkan",
            ur = "پست کرنے والا",
            hi = "नीचा करने वाला",
            references = emptyList(),
        ),

        // 23 — al-Rāfiʿ
        name(
            id = 23, position = 23,
            arabic = "الرَّافِع",
            transliteration = "al-Rāfiʿ",
            en = "The Exalter",
            idMeaning = "Maha Meninggikan",
            ar = "الَّذِي يَرْفَعُ مَنْ يَشَاءُ",
            ms = "Maha Meninggikan",
            ur = "بلند کرنے والا",
            hi = "बुलंद करने वाला",
            references = emptyList(),
        ),

        // 24 — al-Muʿizz
        name(
            id = 24, position = 24,
            arabic = "الْمُعِزّ",
            transliteration = "al-Muʿizz",
            en = "The Giver of Honour",
            idMeaning = "Maha Memuliakan",
            ar = "الَّذِي يُعِزُّ مَنْ يَشَاءُ",
            ms = "Maha Memuliakan",
            ur = "عزت دینے والا",
            hi = "इज़्ज़त देने वाला",
            references = emptyList(),
        ),

        // 25 — al-Mudhill
        name(
            id = 25, position = 25,
            arabic = "الْمُذِلّ",
            transliteration = "al-Mudhill",
            en = "The Humbler",
            idMeaning = "Maha Menghinakan",
            ar = "الَّذِي يُذِلُّ مَنْ يَشَاءُ",
            ms = "Maha Menghinakan",
            ur = "ذلت دینے والا",
            hi = "ज़िल्लत देने वाला",
            references = emptyList(),
        ),

        // 26 — al-Samīʿ
        name(
            id = 26, position = 26,
            arabic = "السَّمِيع",
            transliteration = "al-Samīʿ",
            en = "The All-Hearing",
            idMeaning = "Maha Mendengar",
            ar = "السَّامِعُ لِكُلِّ شَيْءٍ",
            ms = "Maha Mendengar",
            ur = "سب کچھ سننے والا",
            hi = "सब कुछ सुनने वाला",
            references = listOf("Quran 42:11", "Quran 2:127"),
        ),

        // 27 — al-Baṣīr
        name(
            id = 27, position = 27,
            arabic = "الْبَصِير",
            transliteration = "al-Baṣīr",
            en = "The All-Seeing",
            idMeaning = "Maha Melihat",
            ar = "الْمُبْصِرُ لِكُلِّ شَيْءٍ",
            ms = "Maha Melihat",
            ur = "سب کچھ دیکھنے والا",
            hi = "सब कुछ देखने वाला",
            references = listOf("Quran 42:11"),
        ),

        // 28 — al-Ḥakam
        name(
            id = 28, position = 28,
            arabic = "الْحَكَم",
            transliteration = "al-Ḥakam",
            en = "The Judge",
            idMeaning = "Maha Menetapkan Hukum",
            ar = "الْحَاكِمُ بِالْحَقِّ",
            ms = "Maha Menetapkan Hukum",
            ur = "فیصلہ کرنے والا",
            hi = "फ़ैसला करने वाला",
            references = listOf("Abu Dawud 4955"),
        ),

        // 29 — al-ʿAdl
        name(
            id = 29, position = 29,
            arabic = "الْعَدْل",
            transliteration = "al-ʿAdl",
            en = "The Utterly Just",
            idMeaning = "Maha Adil",
            ar = "الَّذِي لَا يَظْلِمُ أَحَدًا",
            ms = "Maha Adil",
            ur = "کامل انصاف کرنے والا",
            hi = "पूरा इंसाफ़ करने वाला",
            references = emptyList(),
        ),

        // 30 — al-Laṭīf
        name(
            id = 30, position = 30,
            arabic = "اللَّطِيف",
            transliteration = "al-Laṭīf",
            en = "The Subtle and Gentle",
            idMeaning = "Maha Lembut",
            ar = "الرَّفِيقُ الْعَالِمُ بِالدَّقَائِقِ",
            ms = "Maha Lemah Lembut",
            ur = "نہایت لطف و مہربانی والا",
            hi = "बेहद नर्म और बारीकियों का जानने वाला",
            references = listOf("Quran 6:103", "Quran 67:14"),
        ),

        // 31 — al-Khabīr
        name(
            id = 31, position = 31,
            arabic = "الْخَبِير",
            transliteration = "al-Khabīr",
            en = "The All-Aware",
            idMeaning = "Maha Mengetahui Segala Keadaan",
            ar = "الْعَالِمُ بِبَوَاطِنِ الْأُمُورِ",
            ms = "Maha Mengetahui Segala Keadaan",
            ur = "ہر بات سے باخبر",
            hi = "हर बात से बाख़बर",
            references = listOf("Quran 6:103", "Quran 67:14"),
        ),

        // 32 — al-Ḥalīm
        name(
            id = 32, position = 32,
            arabic = "الْحَلِيم",
            transliteration = "al-Ḥalīm",
            en = "The Most Forbearing",
            idMeaning = "Maha Penyantun",
            ar = "الَّذِي لَا يُعَاجِلُ بِالْعُقُوبَةِ",
            ms = "Maha Penyantun",
            ur = "نہایت بردبار",
            hi = "बहुत सहनशील",
            references = listOf("Quran 2:235", "Quran 17:44"),
        ),

        // 33 — al-ʿAẓīm
        name(
            id = 33, position = 33,
            arabic = "الْعَظِيم",
            transliteration = "al-ʿAẓīm",
            en = "The Magnificent",
            idMeaning = "Maha Agung",
            ar = "ذُو الْعَظَمَةِ",
            ms = "Maha Agung",
            ur = "عظمت والا",
            hi = "बेहद अज़मत वाला",
            references = listOf("Quran 2:255", "Quran 42:4"),
        ),

        // 34 — al-Ghafūr
        name(
            id = 34, position = 34,
            arabic = "الْغَفُور",
            transliteration = "al-Ghafūr",
            en = "The Most Forgiving",
            idMeaning = "Maha Pengampun",
            ar = "وَاسِعُ الْمَغْفِرَةِ",
            ms = "Maha Pengampun",
            ur = "بہت بخشنے والا",
            hi = "बहुत बख़्शने वाला",
            references = listOf("Quran 39:53", "Quran 67:2"),
        ),

        // 35 — al-Shakūr
        name(
            id = 35, position = 35,
            arabic = "الشَّكُور",
            transliteration = "al-Shakūr",
            en = "The Most Appreciative",
            idMeaning = "Maha Menghargai Amal",
            ar = "الَّذِي يُجْزِي عَلَى الْعَمَلِ الصَّالِحِ",
            ms = "Maha Menghargai Amal",
            ur = "نیک اعمال کی قدر کرنے والا",
            hi = "नेक कामों की क़द्र करने वाला",
            references = listOf("Quran 35:30", "Quran 42:23"),
        ),

        // 36 — al-ʿAliyy
        name(
            id = 36, position = 36,
            arabic = "الْعَلِيّ",
            transliteration = "al-ʿAliyy",
            en = "The Most High",
            idMeaning = "Maha Tinggi",
            ar = "ذُو الْعُلُوِّ",
            ms = "Maha Tinggi",
            ur = "سب سے بلند",
            hi = "सबसे बुलंद",
            references = listOf("Quran 2:255", "Quran 42:4"),
        ),

        // 37 — al-Kabīr
        name(
            id = 37, position = 37,
            arabic = "الْكَبِير",
            transliteration = "al-Kabīr",
            en = "The Greatest",
            idMeaning = "Maha Besar",
            ar = "ذُو الْكِبَرِ وَالْعَظَمَةِ",
            ms = "Maha Besar",
            ur = "سب سے بڑا",
            hi = "सबसे बड़ा",
            references = listOf("Quran 13:9", "Quran 22:62"),
        ),

        // 38 — al-Ḥafīẓ
        name(
            id = 38, position = 38,
            arabic = "الْحَفِيظ",
            transliteration = "al-Ḥafīẓ",
            en = "The Preserver",
            idMeaning = "Maha Memelihara",
            ar = "الْحَافِظُ لِكُلِّ شَيْءٍ",
            ms = "Maha Memelihara",
            ur = "حفاظت کرنے والا",
            hi = "सबकी हिफ़ाज़त करने वाला",
            references = listOf("Quran 11:57", "Quran 34:21"),
        ),

        // 39 — al-Muqīt
        name(
            id = 39, position = 39,
            arabic = "الْمُقِيت",
            transliteration = "al-Muqīt",
            en = "The Sustainer",
            idMeaning = "Maha Pemberi Kecukupan",
            ar = "الْمُعْطِي لِكُلِّ مَخْلُوقٍ قُوتَهُ",
            ms = "Maha Pemberi Kecukupan",
            ur = "قوت پہنچانے والا",
            hi = "गुज़ारे का सामान देने वाला",
            references = listOf("Quran 4:85"),
        ),

        // 40 — al-Ḥasīb
        name(
            id = 40, position = 40,
            arabic = "الْحَسِيب",
            transliteration = "al-Ḥasīb",
            en = "The Reckoner",
            idMeaning = "Maha Memperhitungkan",
            ar = "الْمُحَاسِبُ الْكَافِي",
            ms = "Maha Menghitung",
            ur = "حساب لینے والا",
            hi = "हिसाब लेने वाला",
            references = listOf("Quran 4:86", "Quran 33:39"),
        ),

        // 41 — al-Jalīl
        name(
            id = 41, position = 41,
            arabic = "الْجَلِيل",
            transliteration = "al-Jalīl",
            en = "The Majestic",
            idMeaning = "Maha Luhur",
            ar = "ذُو الْجَلَالِ",
            ms = "Maha Luhur",
            ur = "جلال والا",
            hi = "जलाल वाला",
            references = emptyList(),
        ),

        // 42 — al-Karīm
        name(
            id = 42, position = 42,
            arabic = "الْكَرِيم",
            transliteration = "al-Karīm",
            en = "The Most Generous",
            idMeaning = "Maha Pemurah",
            ar = "كَثِيرُ الْكَرَمِ",
            ms = "Maha Pemurah",
            ur = "نہایت کرم کرنے والا",
            hi = "बेहद करम करने वाला",
            references = listOf("Quran 82:6", "Quran 27:40"),
        ),

        // 43 — al-Raqīb
        name(
            id = 43, position = 43,
            arabic = "الرَّقِيب",
            transliteration = "al-Raqīb",
            en = "The Watchful",
            idMeaning = "Maha Mengawasi",
            ar = "الْمُرَاقِبُ لِكُلِّ شَيْءٍ",
            ms = "Maha Mengawasi",
            ur = "ہر چیز پر نگاہ رکھنے والا",
            hi = "हर चीज़ पर नज़र रखने वाला",
            references = listOf("Quran 4:1", "Quran 5:117"),
        ),

        // 44 — al-Mujīb
        name(
            id = 44, position = 44,
            arabic = "الْمُجِيب",
            transliteration = "al-Mujīb",
            en = "The Responsive",
            idMeaning = "Maha Mengabulkan Doa",
            ar = "الْمُجِيبُ لِلدُّعَاءِ",
            ms = "Maha Memperkenankan Doa",
            ur = "دعا قبول کرنے والا",
            hi = "दुआ क़बूल करने वाला",
            references = listOf("Quran 11:61"),
        ),

        // 45 — al-Wāsiʿ
        name(
            id = 45, position = 45,
            arabic = "الْوَاسِع",
            transliteration = "al-Wāsiʿ",
            en = "The All-Encompassing",
            idMeaning = "Maha Luas",
            ar = "وَاسِعُ الصِّفَاتِ وَالْفَضْلِ",
            ms = "Maha Luas",
            ur = "لامحدود وسعت والا",
            hi = "बेपनाह वुसअत वाला",
            references = listOf("Quran 2:115", "Quran 2:261"),
        ),

        // 46 — al-Ḥakīm
        name(
            id = 46, position = 46,
            arabic = "الْحَكِيم",
            transliteration = "al-Ḥakīm",
            en = "The All-Wise",
            idMeaning = "Maha Bijaksana",
            ar = "ذُو الْحِكْمَةِ الْكَامِلَةِ",
            ms = "Maha Bijaksana",
            ur = "کامل حکمت والا",
            hi = "पूरी हिकमत वाला",
            references = listOf("Quran 2:32", "Quran 59:24"),
        ),

        // 47 — al-Wadūd
        name(
            id = 47, position = 47,
            arabic = "الْوَدُود",
            transliteration = "al-Wadūd",
            en = "The Most Loving",
            idMeaning = "Maha Mencintai",
            ar = "كَثِيرُ الْوُدِّ وَالْمَحَبَّةِ",
            ms = "Maha Mengasihi",
            ur = "بہت محبت کرنے والا",
            hi = "बहुत मोहब्बत करने वाला",
            references = listOf("Quran 11:90", "Quran 85:14"),
        ),

        // 48 — al-Majīd
        name(
            id = 48, position = 48,
            arabic = "الْمَجِيد",
            transliteration = "al-Majīd",
            en = "The Glorious",
            idMeaning = "Maha Mulia",
            ar = "ذُو الْمَجْدِ الْعَظِيمِ",
            ms = "Maha Mulia",
            ur = "بڑی شان والا",
            hi = "बड़ी शान वाला",
            references = listOf("Quran 11:73"),
        ),

        // 49 — al-Bāʿith
        name(
            id = 49, position = 49,
            arabic = "الْبَاعِث",
            transliteration = "al-Bāʿith",
            en = "The Resurrector",
            idMeaning = "Maha Membangkitkan",
            ar = "الَّذِي يَبْعَثُ الْمَوْتَى",
            ms = "Maha Membangkitkan",
            ur = "مردوں کو اٹھانے والا",
            hi = "मुरदों को फिर ज़िंदा करने वाला",
            references = emptyList(),
        ),

        // 50 — al-Shahīd
        name(
            id = 50, position = 50,
            arabic = "الشَّهِيد",
            transliteration = "al-Shahīd",
            en = "The Witness",
            idMeaning = "Maha Menyaksikan",
            ar = "الشَّاهِدُ عَلَى كُلِّ شَيْءٍ",
            ms = "Maha Menyaksikan",
            ur = "ہر چیز پر گواہ",
            hi = "हर चीज़ का गवाह",
            references = listOf("Quran 4:79", "Quran 41:53"),
        ),

        // 51 — al-Ḥaqq
        name(
            id = 51, position = 51,
            arabic = "الْحَقّ",
            transliteration = "al-Ḥaqq",
            en = "The Absolute Truth",
            idMeaning = "Maha Benar",
            ar = "الثَّابِتُ الَّذِي لَا شَكَّ فِيهِ",
            ms = "Maha Benar",
            ur = "حق اور برحق",
            hi = "हक़",
            references = listOf("Quran 22:6", "Quran 24:25"),
        ),

        // 52 — al-Wakīl
        name(
            id = 52, position = 52,
            arabic = "الْوَكِيل",
            transliteration = "al-Wakīl",
            en = "The Trustee",
            idMeaning = "Maha Mengurus Segala Urusan",
            ar = "الْمُتَكَفِّلُ بِأُمُورِ خَلْقِهِ",
            ms = "Maha Mengurus Segala Urusan",
            ur = "کارساز",
            hi = "कारसाज़",
            references = listOf("Quran 3:173", "Quran 39:62"),
        ),

        // 53 — al-Qawiyy
        name(
            id = 53, position = 53,
            arabic = "الْقَوِيّ",
            transliteration = "al-Qawiyy",
            en = "The All-Strong",
            idMeaning = "Maha Kuat",
            ar = "ذُو الْقُوَّةِ الْكَامِلَةِ",
            ms = "Maha Kuat",
            ur = "کامل قوت والا",
            hi = "बेहद ताक़तवर",
            references = listOf("Quran 22:40", "Quran 42:19"),
        ),

        // 54 — al-Matīn
        name(
            id = 54, position = 54,
            arabic = "الْمَتِين",
            transliteration = "al-Matīn",
            en = "The Unshakable",
            idMeaning = "Maha Kokoh",
            ar = "شَدِيدُ الْقُوَّةِ",
            ms = "Maha Kukuh",
            ur = "نہایت مضبوط قوت والا",
            hi = "अटल ताक़त वाला",
            references = listOf("Quran 51:58"),
        ),

        // 55 — al-Waliyy
        name(
            id = 55, position = 55,
            arabic = "الْوَلِيّ",
            transliteration = "al-Waliyy",
            en = "The Protecting Friend",
            idMeaning = "Maha Pelindung",
            ar = "النَّاصِرُ وَالْمُتَوَلِّي لِأُمُورِ عِبَادِهِ",
            ms = "Maha Pelindung",
            ur = "حامی اور مددگار",
            hi = "हामी और मददगार",
            references = listOf("Quran 2:257", "Quran 42:28"),
        ),

        // 56 — al-Ḥamīd
        name(
            id = 56, position = 56,
            arabic = "الْحَمِيد",
            transliteration = "al-Ḥamīd",
            en = "The Praiseworthy",
            idMeaning = "Maha Terpuji",
            ar = "الْمُسْتَحِقُّ لِلْحَمْدِ",
            ms = "Maha Terpuji",
            ur = "ہر تعریف کے لائق",
            hi = "हर तारीफ़ के लायक़",
            references = listOf("Quran 11:73", "Quran 35:15"),
        ),

        // 57 — al-Muḥṣī
        name(
            id = 57, position = 57,
            arabic = "الْمُحْصِي",
            transliteration = "al-Muḥṣī",
            en = "The All-Counting",
            idMeaning = "Maha Menghitung Segala Sesuatu",
            ar = "الْمُحِيطُ بِعَدَدِ كُلِّ شَيْءٍ",
            ms = "Maha Menghitung Segala Sesuatu",
            ur = "ہر چیز کا شمار رکھنے والا",
            hi = "हर चीज़ का हिसाब रखने वाला",
            references = emptyList(),
        ),

        // 58 — al-Mubdiʾ
        name(
            id = 58, position = 58,
            arabic = "الْمُبْدِئ",
            transliteration = "al-Mubdiʾ",
            en = "The Initiator",
            idMeaning = "Maha Memulai Penciptaan",
            ar = "الَّذِي يُبْدِئُ الْخَلْقَ",
            ms = "Maha Memulakan Penciptaan",
            ur = "پہلی بار پیدا کرنے والا",
            hi = "पहली बार पैदा करने वाला",
            references = emptyList(),
        ),

        // 59 — al-Muʿīd
        name(
            id = 59, position = 59,
            arabic = "الْمُعِيد",
            transliteration = "al-Muʿīd",
            en = "The Restorer",
            idMeaning = "Maha Mengembalikan",
            ar = "الَّذِي يُعِيدُ الْخَلْقَ",
            ms = "Maha Mengembalikan",
            ur = "دوبارہ پیدا کرنے والا",
            hi = "दोबारा पैदा करने वाला",
            references = emptyList(),
        ),

        // 60 — al-Muḥyī
        name(
            id = 60, position = 60,
            arabic = "الْمُحْيِي",
            transliteration = "al-Muḥyī",
            en = "The Giver of Life",
            idMeaning = "Maha Menghidupkan",
            ar = "الْمُعْطِي لِلْحَيَاةِ",
            ms = "Maha Menghidupkan",
            ur = "زندگی عطا کرنے والا",
            hi = "ज़िंदगी देने वाला",
            references = listOf("Quran 30:50", "Quran 41:39"),
        ),

        // 61 — al-Mumīt
        name(
            id = 61, position = 61,
            arabic = "الْمُمِيت",
            transliteration = "al-Mumīt",
            en = "The Bringer of Death",
            idMeaning = "Maha Mematikan",
            ar = "الَّذِي يُمِيتُ مَنْ يَشَاءُ",
            ms = "Maha Mematikan",
            ur = "موت دینے والا",
            hi = "मौत देने वाला",
            references = emptyList(),
        ),

        // 62 — al-Ḥayy
        name(
            id = 62, position = 62,
            arabic = "الْحَيّ",
            transliteration = "al-Ḥayy",
            en = "The Ever-Living",
            idMeaning = "Maha Hidup Kekal",
            ar = "الَّذِي لَا يَمُوتُ",
            ms = "Maha Hidup Kekal",
            ur = "ہمیشہ زندہ رہنے والا",
            hi = "हमेशा ज़िंदा रहने वाला",
            references = listOf("Quran 2:255", "Quran 25:58"),
        ),

        // 63 — al-Qayyūm
        name(
            id = 63, position = 63,
            arabic = "الْقَيُّوم",
            transliteration = "al-Qayyūm",
            en = "The Self-Sustaining Sustainer of All",
            idMeaning = "Maha Berdiri Sendiri dan Menopang Segala Sesuatu",
            ar = "الْقَائِمُ بِنَفْسِهِ الْمُقِيمُ لِغَيْرِهِ",
            ms = "Maha Berdiri Sendiri dan Menopang Segala Sesuatu",
            ur = "خود قائم اور سب کو قائم رکھنے والا",
            hi = "ख़ुद क़ायम और सबको क़ायम रखने वाला",
            references = listOf("Quran 2:255", "Quran 3:2"),
        ),

        // 64 — al-Wājid
        name(
            id = 64, position = 64,
            arabic = "الْوَاجِد",
            transliteration = "al-Wājid",
            en = "The One Who Lacks Nothing",
            idMeaning = "Maha Berkecukupan",
            ar = "الَّذِي لَا يَفْتَقِرُ إِلَى شَيْءٍ",
            ms = "Maha Berkecukupan",
            ur = "جسے کسی چیز کی کمی نہیں",
            hi = "जिसे किसी चीज़ की कमी नहीं",
            references = emptyList(),
        ),

        // 65 — al-Mājid
        name(
            id = 65, position = 65,
            arabic = "الْمَاجِد",
            transliteration = "al-Mājid",
            en = "The Noble",
            idMeaning = "Maha Luhur",
            ar = "ذُو الْمَجْدِ وَالشَّرَفِ",
            ms = "Maha Luhur",
            ur = "بزرگی اور شرف والا",
            hi = "बुज़ुर्गी और शरफ़ वाला",
            references = emptyList(),
        ),

        // 66 — al-Wāḥid
        name(
            id = 66, position = 66,
            arabic = "الْوَاحِد",
            transliteration = "al-Wāḥid",
            en = "The One",
            idMeaning = "Maha Tunggal",
            ar = "الْمُنْفَرِدُ بِلَا شَرِيكٍ",
            ms = "Maha Tunggal",
            ur = "بے شریک ایک",
            hi = "एक, जिसका कोई शरीक नहीं",
            references = listOf("Quran 13:16", "Quran 39:4"),
        ),

        // 67 — al-Aḥad
        name(
            id = 67, position = 67,
            arabic = "الْأَحَد",
            transliteration = "al-Aḥad",
            en = "The Unique One",
            idMeaning = "Maha Esa",
            ar = "الَّذِي لَا نَظِيرَ لَهُ",
            ms = "Maha Esa",
            ur = "یکتا",
            hi = "यकता",
            references = listOf("Quran 112:1"),
        ),

        // 68 — al-Ṣamad
        name(
            id = 68, position = 68,
            arabic = "الصَّمَد",
            transliteration = "al-Ṣamad",
            en = "The One on Whom All Depend",
            idMeaning = "Tempat Bergantung Segala Sesuatu",
            ar = "الَّذِي تَصْمُدُ إِلَيْهِ الْخَلَائِقُ فِي حَوَائِجِهَا",
            ms = "Tempat Bergantung Segala Sesuatu",
            ur = "سب کا سہارا اور سب سے بے نیاز",
            hi = "जिस पर सब निर्भर हैं",
            references = listOf("Quran 112:2"),
        ),

        // 69 — al-Qādir
        name(
            id = 69, position = 69,
            arabic = "الْقَادِر",
            transliteration = "al-Qādir",
            en = "The All-Capable",
            idMeaning = "Maha Berkuasa",
            ar = "ذُو الْقُدْرَةِ",
            ms = "Maha Berkuasa",
            ur = "قدرت رکھنے والا",
            hi = "पूरी क़ुदरत वाला",
            references = listOf("Quran 6:65", "Quran 86:8"),
        ),

        // 70 — al-Muqtadir
        name(
            id = 70, position = 70,
            arabic = "الْمُقْتَدِر",
            transliteration = "al-Muqtadir",
            en = "The All-Powerful",
            idMeaning = "Maha Memiliki Kekuasaan Sempurna",
            ar = "كَامِلُ الْقُدْرَةِ",
            ms = "Maha Memiliki Kekuasaan Sempurna",
            ur = "کامل قدرت والا",
            hi = "कामिल क़ुदरत वाला",
            references = listOf("Quran 18:45", "Quran 54:55"),
        ),

        // 71 — al-Muqaddim
        name(
            id = 71, position = 71,
            arabic = "الْمُقَدِّم",
            transliteration = "al-Muqaddim",
            en = "The One Who Brings Forward",
            idMeaning = "Maha Mendahulukan",
            ar = "الَّذِي يُقَدِّمُ مَا يَشَاءُ",
            ms = "Maha Mendahulukan",
            ur = "آگے کرنے والا",
            hi = "आगे करने वाला",
            references = listOf("Muslim 771a"),
        ),

        // 72 — al-Muʾakhkhir
        name(
            id = 72, position = 72,
            arabic = "الْمُؤَخِّر",
            transliteration = "al-Muʾakhkhir",
            en = "The One Who Delays",
            idMeaning = "Maha Mengakhirkan",
            ar = "الَّذِي يُؤَخِّرُ مَا يَشَاءُ",
            ms = "Maha Mengakhirkan",
            ur = "پیچھے کرنے والا",
            hi = "पीछे करने वाला",
            references = listOf("Muslim 771a"),
        ),

        // 73 — al-Awwal
        name(
            id = 73, position = 73,
            arabic = "الْأَوَّل",
            transliteration = "al-Awwal",
            en = "The First",
            idMeaning = "Maha Awal",
            ar = "الَّذِي لَيْسَ قَبْلَهُ شَيْءٌ",
            ms = "Maha Awal",
            ur = "سب سے پہلے",
            hi = "सबसे पहला",
            references = listOf("Quran 57:3", "Muslim 2713a"),
        ),

        // 74 — al-Ākhir
        name(
            id = 74, position = 74,
            arabic = "الْآخِر",
            transliteration = "al-Ākhir",
            en = "The Last",
            idMeaning = "Maha Akhir",
            ar = "الَّذِي لَيْسَ بَعْدَهُ شَيْءٌ",
            ms = "Maha Akhir",
            ur = "سب کے بعد باقی رہنے والا",
            hi = "सबसे आख़िरी",
            references = listOf("Quran 57:3", "Muslim 2713a"),
        ),

        // 75 — al-Ẓāhir
        name(
            id = 75, position = 75,
            arabic = "الظَّاهِر",
            transliteration = "al-Ẓāhir",
            en = "The Manifest",
            idMeaning = "Maha Nyata",
            ar = "الَّذِي لَيْسَ فَوْقَهُ شَيْءٌ",
            ms = "Maha Nyata",
            ur = "سب سے ظاہر",
            hi = "ज़ाहिर",
            references = listOf("Quran 57:3", "Muslim 2713a"),
        ),

        // 76 — al-Bāṭin
        name(
            id = 76, position = 76,
            arabic = "الْبَاطِن",
            transliteration = "al-Bāṭin",
            en = "The Hidden",
            idMeaning = "Maha Tersembunyi",
            ar = "الَّذِي لَيْسَ دُونَهُ شَيْءٌ",
            ms = "Maha Tersembunyi",
            ur = "سب سے پوشیدہ",
            hi = "पोशीदा",
            references = listOf("Quran 57:3", "Muslim 2713a"),
        ),

        // 77 — al-Wālī
        name(
            id = 77, position = 77,
            arabic = "الْوَالِي",
            transliteration = "al-Wālī",
            en = "The Ruler",
            idMeaning = "Maha Mengatur",
            ar = "الْمُتَوَلِّي لِتَدْبِيرِ الْأُمُورِ",
            ms = "Maha Mengatur",
            ur = "تمام امور کا انتظام کرنے والا",
            hi = "सारे काम चलाने वाला",
            references = emptyList(),
        ),

        // 78 — al-Mutaʿālī
        name(
            id = 78, position = 78,
            arabic = "الْمُتَعَالِي",
            transliteration = "al-Mutaʿālī",
            en = "The Supremely Exalted",
            idMeaning = "Maha Luhur",
            ar = "الْمُتَعَالِي عَنْ كُلِّ نَقْصٍ",
            ms = "Maha Tinggi",
            ur = "سب سے برتر",
            hi = "सबसे बरतर",
            references = listOf("Quran 13:9"),
        ),

        // 79 — al-Barr
        name(
            id = 79, position = 79,
            arabic = "الْبَرّ",
            transliteration = "al-Barr",
            en = "The Most Benevolent",
            idMeaning = "Maha Melimpahkan Kebaikan",
            ar = "كَثِيرُ الْبِرِّ وَالْإِحْسَانِ",
            ms = "Maha Melimpahkan Kebaikan",
            ur = "بہت بھلائی کرنے والا",
            hi = "बहुत भलाई करने वाला",
            references = listOf("Quran 52:28"),
        ),

        // 80 — al-Tawwāb
        name(
            id = 80, position = 80,
            arabic = "التَّوَّاب",
            transliteration = "al-Tawwāb",
            en = "The Ever-Accepting of Repentance",
            idMeaning = "Maha Penerima Taubat",
            ar = "كَثِيرُ الْقَبُولِ لِلتَّوْبَةِ",
            ms = "Maha Penerima Taubat",
            ur = "بار بار توبہ قبول کرنے والا",
            hi = "बार-बार तौबा क़बूल करने वाला",
            references = listOf("Quran 2:37", "Quran 49:12"),
        ),

        // 81 — al-Muntaqim
        name(
            id = 81, position = 81,
            arabic = "الْمُنْتَقِم",
            transliteration = "al-Muntaqim",
            en = "The Avenger",
            idMeaning = "Maha Pemberi Balasan",
            ar = "الَّذِي يَنْتَقِمُ مِنَ الْمُجْرِمِينَ",
            ms = "Maha Pemberi Balasan",
            ur = "مجرموں سے بدلہ لینے والا",
            hi = "गुनाहगारों को सज़ा देने वाला",
            references = emptyList(),
        ),

        // 82 — al-ʿAfuww
        name(
            id = 82, position = 82,
            arabic = "الْعَفُوّ",
            transliteration = "al-ʿAfuww",
            en = "The Pardoner",
            idMeaning = "Maha Pemaaf",
            ar = "كَثِيرُ الْعَفْوِ",
            ms = "Maha Pemaaf",
            ur = "بہت معاف کرنے والا",
            hi = "बहुत माफ़ करने वाला",
            references = listOf("Quran 4:99", "Quran 4:149"),
        ),

        // 83 — al-Raʾūf
        name(
            id = 83, position = 83,
            arabic = "الرَّؤُوف",
            transliteration = "al-Raʾūf",
            en = "The Most Compassionate",
            idMeaning = "Maha Penyantun",
            ar = "شَدِيدُ الرَّأْفَةِ",
            ms = "Maha Belas Kasihan",
            ur = "نہایت شفقت کرنے والا",
            hi = "बेहद शफ़क़त करने वाला",
            references = listOf("Quran 2:143", "Quran 59:10"),
        ),

        // 84 — Mālik al-Mulk
        name(
            id = 84, position = 84,
            arabic = "مَالِكُ الْمُلْك",
            transliteration = "Mālik(u) l-Mulk",
            en = "The Owner of Sovereignty",
            idMeaning = "Maha Pemilik Kerajaan",
            ar = "الْمَالِكُ لِجَمِيعِ الْمُلْكِ",
            ms = "Maha Pemilik Kerajaan",
            ur = "تمام بادشاہی کا مالک",
            hi = "सारी बादशाहत का मालिक",
            references = listOf("Quran 3:26"),
        ),

        // 85 — Dhū l-Jalāl wa l-Ikrām
        name(
            id = 85, position = 85,
            arabic = "ذُو الْجَلَالِ وَالْإِكْرَام",
            transliteration = "Dhū l-Jalāl(i) wa l-Ikrām",
            en = "The Possessor of Majesty and Honour",
            idMeaning = "Pemilik Keagungan dan Kemuliaan",
            ar = "صَاحِبُ الْجَلَالِ وَالْإِكْرَامِ",
            ms = "Pemilik Keagungan dan Kemuliaan",
            ur = "جلال اور بزرگی والا",
            hi = "जलाल और इज़्ज़त वाला",
            references = listOf("Quran 55:27"),
        ),

        // 86 — al-Muqsiṭ
        name(
            id = 86, position = 86,
            arabic = "الْمُقْسِط",
            transliteration = "al-Muqsiṭ",
            en = "The Equitable",
            idMeaning = "Maha Menegakkan Keadilan",
            ar = "الَّذِي يَحْكُمُ بِالْقِسْطِ",
            ms = "Maha Menegakkan Keadilan",
            ur = "انصاف قائم کرنے والا",
            hi = "इंसाफ़ क़ायम करने वाला",
            references = emptyList(),
        ),

        // 87 — al-Jāmiʿ
        name(
            id = 87, position = 87,
            arabic = "الْجَامِع",
            transliteration = "al-Jāmiʿ",
            en = "The Gatherer",
            idMeaning = "Maha Mengumpulkan",
            ar = "الَّذِي يَجْمَعُ مَا يَشَاءُ",
            ms = "Maha Menghimpunkan",
            ur = "جمع کرنے والا",
            hi = "जमा करने वाला",
            references = listOf("Quran 3:9"),
        ),

        // 88 — al-Ghaniyy
        name(
            id = 88, position = 88,
            arabic = "الْغَنِيّ",
            transliteration = "al-Ghaniyy",
            en = "The Self-Sufficient",
            idMeaning = "Maha Kaya",
            ar = "الْمُسْتَغْنِي عَنْ كُلِّ شَيْءٍ",
            ms = "Maha Kaya",
            ur = "سب سے بے نیاز",
            hi = "सबसे बेनियाज़",
            references = listOf("Quran 35:15", "Quran 47:38"),
        ),

        // 89 — al-Mughnī
        name(
            id = 89, position = 89,
            arabic = "الْمُغْنِي",
            transliteration = "al-Mughnī",
            en = "The Enricher",
            idMeaning = "Maha Pemberi Kekayaan",
            ar = "الَّذِي يُغْنِي مَنْ يَشَاءُ",
            ms = "Maha Pemberi Kekayaan",
            ur = "غنا عطا کرنے والا",
            hi = "मालदार बनाने वाला",
            references = emptyList(),
        ),

        // 90 — al-Māniʿ
        name(
            id = 90, position = 90,
            arabic = "الْمَانِع",
            transliteration = "al-Māniʿ",
            en = "The Preventer",
            idMeaning = "Maha Mencegah",
            ar = "الَّذِي يَمْنَعُ مَا يَشَاءُ",
            ms = "Maha Mencegah",
            ur = "روکنے والا",
            hi = "रोकने वाला",
            references = emptyList(),
        ),

        // 91 — al-Ḍārr
        name(
            id = 91, position = 91,
            arabic = "الضَّارّ",
            transliteration = "al-Ḍārr",
            en = "The One Who Decrees Harm",
            idMeaning = "Maha Menetapkan Kemudaratan",
            ar = "الَّذِي يُقَدِّرُ الضَّرَّ",
            ms = "Maha Menetapkan Kemudaratan",
            ur = "نقصان مقدر کرنے والا",
            hi = "नुक़सान मुक़द्दर करने वाला",
            references = emptyList(),
        ),

        // 92 — al-Nāfiʿ
        name(
            id = 92, position = 92,
            arabic = "النَّافِع",
            transliteration = "al-Nāfiʿ",
            en = "The Giver of Benefit",
            idMeaning = "Maha Pemberi Manfaat",
            ar = "الَّذِي يَنْفَعُ مَنْ يَشَاءُ",
            ms = "Maha Pemberi Manfaat",
            ur = "نفع عطا کرنے والا",
            hi = "फ़ायदा देने वाला",
            references = emptyList(),
        ),

        // 93 — al-Nūr
        name(
            id = 93, position = 93,
            arabic = "النُّور",
            transliteration = "al-Nūr",
            en = "The Light",
            idMeaning = "Cahaya",
            ar = "نُورُ السَّمَاوَاتِ وَالْأَرْضِ",
            ms = "Cahaya",
            ur = "نور",
            hi = "नूर",
            references = listOf("Quran 24:35"),
        ),

        // 94 — al-Hādī
        name(
            id = 94, position = 94,
            arabic = "الْهَادِي",
            transliteration = "al-Hādī",
            en = "The Guide",
            idMeaning = "Maha Pemberi Petunjuk",
            ar = "الَّذِي يَهْدِي مَنْ يَشَاءُ",
            ms = "Maha Pemberi Petunjuk",
            ur = "ہدایت دینے والا",
            hi = "हिदायत देने वाला",
            references = listOf("Quran 25:31", "Quran 22:54"),
        ),

        // 95 — al-Badīʿ
        name(
            id = 95, position = 95,
            arabic = "الْبَدِيع",
            transliteration = "al-Badīʿ",
            en = "The Incomparable Originator",
            idMeaning = "Maha Pencipta Tanpa Contoh",
            ar = "الْمُبْدِعُ لِلْخَلْقِ بِلَا مِثَالٍ سَابِقٍ",
            ms = "Maha Pencipta Tanpa Contoh",
            ur = "بغیر نمونے کے پیدا کرنے والا",
            hi = "बिना मिसाल के पैदा करने वाला",
            references = listOf("Quran 2:117", "Quran 6:101"),
        ),

        // 96 — al-Bāqī
        name(
            id = 96, position = 96,
            arabic = "الْبَاقِي",
            transliteration = "al-Bāqī",
            en = "The Everlasting",
            idMeaning = "Maha Kekal",
            ar = "الَّذِي لَا يَفْنَى",
            ms = "Maha Kekal",
            ur = "ہمیشہ باقی رہنے والا",
            hi = "हमेशा बाक़ी रहने वाला",
            references = emptyList(),
        ),

        // 97 — al-Wārith
        name(
            id = 97, position = 97,
            arabic = "الْوَارِث",
            transliteration = "al-Wārith",
            en = "The Inheritor",
            idMeaning = "Maha Pewaris",
            ar = "الَّذِي يَبْقَى بَعْدَ فَنَاءِ خَلْقِهِ",
            ms = "Maha Pewaris",
            ur = "سب کا وارث",
            hi = "सबका वारिस",
            references = listOf("Quran 15:23"),
        ),

        // 98 — al-Rashīd
        name(
            id = 98, position = 98,
            arabic = "الرَّشِيد",
            transliteration = "al-Rashīd",
            en = "The Guide to Right Conduct",
            idMeaning = "Maha Membimbing kepada Kebenaran",
            ar = "الْمُرْشِدُ إِلَى الرَّشَادِ",
            ms = "Maha Membimbing kepada Kebenaran",
            ur = "راہِ راست دکھانے والا",
            hi = "सही राह दिखाने वाला",
            references = emptyList(),
        ),

        // 99 — al-Ṣabūr
        name(
            id = 99, position = 99,
            arabic = "الصَّبُور",
            transliteration = "al-Ṣabūr",
            en = "The Most Patient",
            idMeaning = "Maha Sabar",
            ar = "الَّذِي لَا يُعَاجِلُ الْعُصَاةَ بِالْعُقُوبَةِ",
            ms = "Maha Sabar",
            ur = "نہایت صبر کرنے والا",
            hi = "बहुत सब्र वाला",
            references = emptyList(),
        ),
    )

    private val byId = ALL.associateBy { it.id }

    fun get(id: Int): AsmaulHusna? =
        byId[id]

    private fun name(
        id: Int,
        position: Int,
        arabic: String,
        transliteration: String,
        en: String,
        idMeaning: String,
        ar: String,
        ms: String,
        ur: String,
        hi: String,
        references: List<String>,
    ): AsmaulHusna =
        AsmaulHusna(
            id = id,
            position = position,
            arabic = arabic,
            transliteration = transliteration,
            localizedTransliterations =
                AsmaulHusnaLocale.localizedTransliterations(
                    transliteration,
                ),
            translations = mapOf(
                "en" to AsmaulHusnaTranslation(en),
                "id" to AsmaulHusnaTranslation(idMeaning),
                "ar" to AsmaulHusnaTranslation(ar),
                "ms" to AsmaulHusnaTranslation(ms),
                "ur" to AsmaulHusnaTranslation(ur),
                "hi" to AsmaulHusnaTranslation(hi),
            ),
            references = references,
        )
}