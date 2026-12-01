package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import com.sadaqahcode.muslimlauncher.util.tr
import java.util.Locale

internal fun isAsmaulHusnaArabicLocale(
    language: String,
): Boolean =
    language
        .trim()
        .replace('_', '-')
        .substringBefore('-')
        .lowercase(Locale.ROOT) == "ar"

internal fun asmaulHusnaSearchLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Search names...",
        id = "Cari nama Allah...",
        ar = "ابحث عن اسم...",
        ms = "Cari nama Allah...",
        ur = "اسماء تلاش کریں...",
        hi = "नाम खोजें...",
    )

internal fun asmaulHusnaClearSearchLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Clear search",
        id = "Hapus pencarian",
        ar = "مسح البحث",
        ms = "Kosongkan carian",
        ur = "تلاش صاف کریں",
        hi = "खोज साफ़ करें",
    )

internal fun asmaulHusnaCountLabel(
    count: Int,
    language: String,
): String =
    tr(
        language = language,
        en = if (count == 1) {
            "1 name"
        } else {
            "$count names"
        },
        id = "$count nama",
        ar = "عدد الأسماء: $count",
        ms = "$count nama",
        ur = "$count نام",
        hi = "$count नाम",
    )

internal fun asmaulHusnaResultCountLabel(
    count: Int,
    total: Int,
    language: String,
): String =
    tr(
        language = language,
        en = "$count of $total names",
        id = "$count dari $total nama",
        ar = "$count من $total اسمًا",
        ms = "$count daripada $total nama",
        ur = "$total میں سے $count نام",
        hi = "$total में से $count नाम",
    )

internal fun asmaulHusnaEmptyLabel(
    searching: Boolean,
    language: String,
): String =
    if (searching) {
        tr(
            language = language,
            en = "No matching names",
            id = "Tidak ada nama yang cocok",
            ar = "لا توجد أسماء مطابقة",
            ms = "Tiada nama yang sepadan",
            ur = "کوئی مماثل نام نہیں ملا",
            hi = "कोई मेल खाने वाला नाम नहीं मिला",
        )
    } else {
        tr(
            language = language,
            en = "No names available",
            id = "Tidak ada nama tersedia",
            ar = "لا توجد أسماء متاحة",
            ms = "Tiada nama tersedia",
            ur = "کوئی نام دستیاب نہیں",
            hi = "कोई नाम उपलब्ध नहीं है",
        )
    }

internal fun asmaulHusnaChooseLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Select a name",
        id = "Pilih salah satu nama",
        ar = "اختر اسمًا",
        ms = "Pilih salah satu nama",
        ur = "ایک نام منتخب کریں",
        hi = "एक नाम चुनें",
    )

internal fun asmaulHusnaPreviousLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Previous name",
        id = "Nama sebelumnya",
        ar = "الاسم السابق",
        ms = "Nama sebelumnya",
        ur = "پچھلا نام",
        hi = "पिछला नाम",
    )

internal fun asmaulHusnaNextLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Next name",
        id = "Nama berikutnya",
        ar = "الاسم التالي",
        ms = "Nama seterusnya",
        ur = "اگلا نام",
        hi = "अगला नाम",
    )

internal fun asmaulHusnaScrollTopLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Scroll to top",
        id = "Kembali ke atas",
        ar = "العودة إلى الأعلى",
        ms = "Kembali ke atas",
        ur = "اوپر جائیں",
        hi = "ऊपर जाएँ",
    )

internal fun asmaulHusnaDescriptionLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Explanation",
        id = "Penjelasan",
        ar = "الشرح",
        ms = "Penjelasan",
        ur = "وضاحت",
        hi = "व्याख्या",
    )

internal fun asmaulHusnaReferencesLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "References",
        id = "Referensi",
        ar = "المراجع",
        ms = "Rujukan",
        ur = "حوالہ جات",
        hi = "संदर्भ",
    )