package com.sadaqahcode.muslimlauncher.data.local.fallback

import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTranslation

/**
 * Built-in fallback available immediately before local cache
 * or network data is resolved.
 */
object DefaultAdhkarItems {

    val ALL: List<Adhkar> = listOf(
        Adhkar(
            id = 1,
            timeSlot = AdhkarTimeSlot.Both,
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ، وَأَبُوءُ لَكَ بِذَنْبِي، فَاغْفِرْ لِي، فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ",
            transliteration = "Allāhumma anta rabbī lā ilāha illā anta, khalaqtanī wa anā ʿabduka, wa anā ʿalā ʿahdika wa waʿdika mā staṭaʿtu, abūʾ(u) laka bi niʿmatika, wa abūʾ(u) laka bi dhanbī, fa ghfir lī, fa innahu lā yaghfir(u) l-dhunūb(a) illā anta, aʿūdh(u) bika min sharr(i) mā ṣanaʿtu",
            reference = "Bukhari 6323",
            translations = mapOf(
                "en" to AdhkarTranslation(
                    title = "Sayyid al-Istighfār (Narration of Shaddād bin Aws)",
                    transliteration = "Allaahumma anta rabbee laa ilaaha illaa anta, khalaqtanee wa ana 'abduka, wa ana 'alaa 'ahdika wa wa'dika maa stata'tu, aboo'u laka bi ni'matika, wa aboo'u laka bi dhanbee, fa ghfir lee, fa innahu laa yaghfirudh-dhunooba illaa anta, a'oodhu bika min sharri maa sana'tu",
                    text = "O Allah, You are my Lord, there is no god except You. You created me, and I am Your servant, and I am upon Your covenant and Your promise as far as I am able. I acknowledge to You Your favor, and I acknowledge to You my sin. So forgive me, for indeed no one forgives sins except You. I seek refuge in You from the evil of what I have done.",
                    hadith = "From Shaddād bin Aws, from the Prophet ﷺ, who said: “The master of istighfar is: ‘O Allah, You are my Lord, there is no god except You. You created me, and I am Your servant, and I am upon Your covenant and Your promise as far as I am able. I acknowledge to You Your favor, and I acknowledge to You my sin. So forgive me, for indeed no one forgives sins except You. I seek refuge in You from the evil of what I have done.’ If he says (it) when he enters the evening, then dies, he enters Paradise, or he is among the people of Paradise, and if he says (it) when he enters the morning, then dies during his day, the same applies.”",
                ),
                "id" to AdhkarTranslation(
                    title = "Sayyid al-Istighfār (Riwayat Shaddād bin Aws)",
                    transliteration = "Allaahumma anta rabbii laa ilaaha illaa anta, khalaqtanii wa ana 'abduka, wa ana 'alaa 'ahdika wa wa'dika maa stata'tu, abuu'u laka bi ni'matika, wa abuu'u laka bi dzanbii, fa ghfir lii, fa innahu laa yaghfirudz-dzunuuba illaa anta, a'uudzu bika min syarri maa sana'tu",
                    text = "Ya Allah, Engkau Tuhanku, tidak ada tuhan selain Engkau. Engkau telah menciptakanku, dan aku hamba-Mu, dan aku (berada) di atas perjanjian-Mu dan janji-Mu semampuku. Aku mengakui kepada-Mu nikmat-Mu, dan aku mengakui kepada-Mu dosaku. Maka ampunilah aku, karena sesungguhnya tidak (ada yang) mengampuni dosa-dosa selain Engkau. Aku berlindung kepada-Mu dari keburukan apa yang aku perbuat.",
                    hadith = "Dari Shaddād bin Aws, dari Nabi ﷺ, ia berkata: “Penghulu istigfar (yaitu): Ya Allah, Engkau Tuhanku, tidak ada tuhan selain Engkau. Engkau telah menciptakanku, dan aku hamba-Mu, dan aku (berada) di atas perjanjian-Mu dan janji-Mu semampuku. Aku mengakui kepada-Mu nikmat-Mu, dan aku mengakui kepada-Mu dosaku. Maka ampunilah aku, karena sesungguhnya tidak (ada yang) mengampuni dosa-dosa selain Engkau. Aku berlindung kepada-Mu dari keburukan apa yang aku perbuat. Apabila ia mengucapkan (doa itu) ketika memasuki sore, lalu mati, (maka) ia masuk surga, atau ia termasuk penghuni surga, dan apabila ia mengucapkan (doa itu) ketika memasuki pagi, lalu mati pada harinya, (maka) semisalnya.”",
                ),
            ),
        ),
    )
}