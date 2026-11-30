package com.sadaqahcode.muslimlauncher.data.local.fallback

import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.Salawat
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.SalawatTranslation

/**
 * Built-in fallback available immediately before local cache
 * or network data is resolved.
 */
object DefaultSalawatItems {

    val ALL: List<Salawat> = listOf(
        Salawat(
            id = 1,
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            transliteration = "Allāhumma ṣalli ʿalā Muḥammad(in) wa ʿalā āl(i) Muḥammad(in), kamā ṣallayta ʿalā āl(i) Ibrāhīm(a), innaka ḥamīd(un) majīd(un). Allāhumma bārik ʿalā Muḥammad(in) wa ʿalā āl(i) Muḥammad(in), kamā bārakta ʿalā āl(i) Ibrāhīm(a), innaka ḥamīd(un) majīd(un)",
            reference = "Muslim 406a",
            translations = mapOf(
                "en" to SalawatTranslation(
                    title = "Salawat Ibrahimiyyah (Narration of Kaʿb bin ʿUjrah)",
                    transliteration = "Allaahumma salli 'alaa Muhammadin wa 'alaa aali Muhammad, kamaa sallayta 'alaa aali Ibraaheem, innaka hameedun majeed. Allaahumma baarik 'alaa Muhammadin wa 'alaa aali Muhammad, kamaa baarakta 'alaa aali Ibraaheem, innaka hameedun majeed",
                    text = "O Allah, (send) salawat upon Muhammad and upon the family of Muhammad, as You (have sent) salawat upon the family of Ibrahim. Indeed, You are Praiseworthy, Glorious. O Allah, (send) blessings upon Muhammad and upon the family of Muhammad, as You (have sent) blessings upon the family of Ibrahim. Indeed, You are Praiseworthy, Glorious.",
                    context = "Kaʿb bin ʿUjrah offered Ibn Abī Laylā a gift by sharing the salawat taught by the Prophet ﷺ when the companions asked how to send salawat after learning how to greet him.",
                ),
                "id" to SalawatTranslation(
                    title = "Shalawat Ibrahimiyah (Riwayat Kaʿb bin ʿUjrah)",
                    transliteration = "Allaahumma salli 'alaa Muhammadin wa 'alaa aali Muhammad, kamaa sallayta 'alaa aali Ibraahiim, innaka hamiidun majiid. Allaahumma baarik 'alaa Muhammadin wa 'alaa aali Muhammad, kamaa baarakta 'alaa aali Ibraahiim, innaka hamiidun majiid",
                    text = "Ya Allah, (berilah) shalawat atas Muhammad dan atas keluarga Muhammad, sebagaimana Engkau (telah memberi) shalawat atas keluarga Ibrahim. Sesungguhnya Engkau Maha Terpuji, Maha Mulia. Ya Allah, (berilah) berkah atas Muhammad dan atas keluarga Muhammad, sebagaimana Engkau (telah memberi) berkah atas keluarga Ibrahim. Sesungguhnya Engkau Maha Terpuji, Maha Mulia.",
                    context = "Kaʿb bin ʿUjrah menawarkan kepada Ibn Abī Laylā sebuah hadiah berupa pengajaran salawat yang diajarkan Nabi ﷺ ketika para sahabat bertanya bagaimana bershalawat setelah mengetahui cara mengucapkan salam.",
                ),
            ),
        ),
    )
}