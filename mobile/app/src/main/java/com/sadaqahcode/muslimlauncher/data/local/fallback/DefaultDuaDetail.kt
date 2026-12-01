package com.sadaqahcode.muslimlauncher.data.local.fallback

import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.Dua
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaTranslation

/**
 * Built-in detail fallback for the default dua catalogue item.
 *
 * Content mirrors the complete backend detail response for
 * "goodness-world-hereafter".
 *
 * Catalogue metadata is shared with DefaultDuaItems to avoid
 * duplicate definitions and inconsistent content.
 */
object DefaultDuaDetail {

    val GOODNESS_WORLD_HEREAFTER = DuaDetail(
        duaItem = DefaultDuaItems.GOODNESS_WORLD_HEREAFTER,
        duas = listOf(
            Dua(
                id = 1,
                position = 0,
                arabic = "اللَّهُمَّ آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                transliteration = "Allāhumma ātinā fī l-dunyā ḥasana(tan) wa fī l-ākhira(ti) ḥasana(tan) wa qinā ʿadhāb(a) l-nār(i)",
                reference = "Muslim 2690a",
                translations = mapOf(
                    "en" to DuaTranslation(
                        title = "O Allah (2690a)",
                        transliteration = "Allaahumma aatinaa feed-dunyaa hasanatan wa fee l-aakhirati hasanatan wa qinaa 'adhaaban-naar",
                        text = "O Allah, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
                        hadith = "Qatāda asked Anas which supplication the Prophet ﷺ recited most often. Anas identified this prayer and included it in his supplications.",
                    ),
                    "id" to DuaTranslation(
                        title = "Ya Allah (2690a)",
                        transliteration = "Allaahumma aatinaa fiid-dunyaa hasanatan wa fii l-aakhirati hasanatan wa qinaa 'adzaaban-naar",
                        text = "Ya Allah, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari azab neraka.",
                        hadith = "Qatāda bertanya kepada Anas tentang doa yang paling sering dibaca Nabi ﷺ. Anas menyebutkan doa ini dan menyertakannya ketika berdoa.",
                    ),
                ),
            ),
            Dua(
                id = 2,
                position = 1,
                arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                transliteration = "Rabbanā ātinā fī l-dunyā ḥasana(tan) wa fī l-ākhira(ti) ḥasana(tan) wa qinā ʿadhāb(a) l-nār(i)",
                reference = "Muslim 2690b; Quran 2:201 (supplication excerpt)",
                translations = mapOf(
                    "en" to DuaTranslation(
                        title = "Our Lord (2690b)",
                        transliteration = "Rabbanaa aatinaa feed-dunyaa hasanatan wa fee l-aakhirati hasanatan wa qinaa 'adhaaban-naar",
                        text = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
                        hadith = "Anas reports this supplication from the Messenger of Allah ﷺ.",
                    ),
                    "id" to DuaTranslation(
                        title = "Tuhan kami (2690b)",
                        transliteration = "Rabbanaa aatinaa fiid-dunyaa hasanatan wa fii l-aakhirati hasanatan wa qinaa 'adzaaban-naar",
                        text = "Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari azab neraka.",
                        hadith = "Anas meriwayatkan doa ini dari Rasulullah ﷺ.",
                    ),
                ),
            ),
            Dua(
                id = 7,
                position = 2,
                arabic = "اللَّهُمَّ أَصْلِحْ لِي دِينِيَ الَّذِي هُوَ عِصْمَةُ أَمْرِي وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي وَأَصْلِحْ لِي آخِرَتِيَ الَّتِي فِيهَا مَعَادِي وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ",
                transliteration = "Allāhumma aṣliḥ lī dīniya l-ladhī huwa ʿiṣma(tu) amrī wa aṣliḥ lī dunyāya l-latī fīhā maʿāshī wa aṣliḥ lī ākhiratiya l-latī fīhā maʿādī wa jʿali l-ḥayā(ta) ziyāda(tan) lī fī kull(i) khayr(in) wa jʿali l-mawt(a) rāḥa(tan) lī min kull(i) sharr(in)",
                reference = "Muslim 2720",
                translations = mapOf(
                    "en" to DuaTranslation(
                        title = "Seeking goodness in this world and the Hereafter",
                        transliteration = "Allaahumma aslih lee deeniyal-ladhee huwa 'ismatu amree wa aslih lee dunyaayal-latee feehaa ma'aashee wa aslih lee aakhiratiyal-latee feehaa ma'aadee wa j'ali l-hayaata ziyaadatan lee fee kulli khayrin wa j'ali l-mawta raahatan lee min kulli sharr",
                        text = "O Allah, set right for me my religion, which safeguards my affairs, and set right for me my world, in which is my livelihood, and set right for me my Hereafter, in which is my return, and make life an increase for me in every good, and make death a rest for me from every evil.",
                        hadith = "Abū Hurayra reports a supplication regularly recited by the Prophet ﷺ.",
                    ),
                    "id" to DuaTranslation(
                        title = "Memohon kebaikan dunia dan akhirat",
                        transliteration = "Allaahumma aslih lii diiniyal-ladzii huwa 'ismatu amrii wa aslih lii dunyaayal-latii fiihaa ma'aasyii wa aslih lii aakhiratiyal-latii fiihaa ma'aadii wa j'ali l-hayaata ziyaadatan lii fii kulli khayrin wa j'ali l-mawta raahatan lii min kulli syarr",
                        text = "Ya Allah, perbaikilah untukku agamaku yang merupakan penjaga urusanku, dan perbaikilah untukku duniaku yang di dalamnya terdapat penghidupanku, dan perbaikilah untukku akhiratku yang di dalamnya terdapat tempat kembaliku, dan jadikanlah kehidupan sebagai tambahan bagiku dalam setiap kebaikan, dan jadikanlah kematian sebagai peristirahatan bagiku dari setiap keburukan.",
                        hadith = "Abū Hurayra meriwayatkan doa yang biasa dibaca Nabi ﷺ.",
                    ),
                ),
            ),
        ),
    )

    private val detailsBySlug: Map<String, DuaDetail> = mapOf(
        GOODNESS_WORLD_HEREAFTER.slug to GOODNESS_WORLD_HEREAFTER,
    )

    fun get(slug: String): DuaDetail? =
        detailsBySlug[slug]

    fun contains(slug: String): Boolean =
        detailsBySlug.containsKey(slug)
}