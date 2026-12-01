package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown

import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEventType
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEventStatus
import com.sadaqahcode.muslimlauncher.util.tr

// ──────────────────────────────────────────────
// Event title
// ──────────────────────────────────────────────

fun countdownEventTitle(
    event: CountdownEvent,
    language: String,
): String = when (event.type) {

    CountdownEventType.EidAlFitr -> tr(
        language = language,
        en = "Eid al-Fitr",
        id = "Idul Fitri",
        ar = "عيد الفطر",
        ms = "Hari Raya Aidilfitri",
        ur = "عید الفطر",
        hi = "ईद-उल-फ़ित्र",
    )

    CountdownEventType.EidAlAdha -> tr(
        language = language,
        en = "Eid al-Adha",
        id = "Idul Adha",
        ar = "عيد الأضحى",
        ms = "Hari Raya Aidiladha",
        ur = "عید الاضحیٰ",
        hi = "ईद-उल-अज़हा",
    )

    CountdownEventType.HijriNewYear -> tr(
        language = language,
        en = "Hijri New Year",
        id = "Tahun Baru Hijriah",
        ar = "رأس السنة الهجرية",
        ms = "Awal Muharram",
        ur = "ہجری نیا سال",
        hi = "हिजरी नया साल",
    )

    CountdownEventType.RamadanStart -> tr(
        language = language,
        en = "Start of Ramadan",
        id = "Awal Ramadhan",
        ar = "بداية رمضان",
        ms = "Awal Ramadan",
        ur = "رمضان کا آغاز",
        hi = "रमज़ान की शुरुआत",
    )

    CountdownEventType.DayOfArafah -> tr(
        language = language,
        en = "Day of Arafah",
        id = "Hari Arafah",
        ar = "يوم عرفة",
        ms = "Hari Arafah",
        ur = "یومِ عرفہ",
        hi = "अरफ़ा का दिन",
    )

    CountdownEventType.Ashura -> tr(
        language = language,
        en = "Day of Ashura",
        id = "Hari Asyura",
        ar = "يوم عاشوراء",
        ms = "Hari Asyura",
        ur = "یومِ عاشورہ",
        hi = "आशूरा का दिन",
    )

    CountdownEventType.Unknown -> event.event
}

// ──────────────────────────────────────────────
// Event status
// ──────────────────────────────────────────────

fun countdownEventStatusLabel(
    status: CountdownEventStatus,
    language: String,
): String = when (status) {

    CountdownEventStatus.Confirmed -> tr(
        language = language,
        en = "Confirmed",
        id = "Ditetapkan",
        ar = "مؤكد",
        ms = "Disahkan",
        ur = "تصدیق شدہ",
        hi = "पुष्टि हो चुकी है",
    )

    CountdownEventStatus.Scheduled -> tr(
        language = language,
        en = "Scheduled",
        id = "Terjadwal",
        ar = "مجدول",
        ms = "Dijadualkan",
        ur = "طے شدہ",
        hi = "निर्धारित",
    )

    CountdownEventStatus.Estimated -> tr(
        language = language,
        en = "Estimated",
        id = "Perkiraan",
        ar = "تقديري",
        ms = "Anggaran",
        ur = "تخمینی",
        hi = "अनुमानित",
    )

    CountdownEventStatus.Unknown -> tr(
        language = language,
        en = "Unknown",
        id = "Belum diketahui",
        ar = "غير معروف",
        ms = "Tidak diketahui",
        ur = "نامعلوم",
        hi = "अज्ञात",
    )
}