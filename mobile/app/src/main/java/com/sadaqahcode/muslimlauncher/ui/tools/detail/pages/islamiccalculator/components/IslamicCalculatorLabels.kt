package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorCategory
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.util.tr

// ──────────────────────────────────────────────
// Categories
// ──────────────────────────────────────────────

internal fun IslamicCalculatorCategory.calculatorLabel(
    language: String,
): String =
    when (this) {

        IslamicCalculatorCategory.ZAKAT ->
            tr(
                language = language,
                en = "Zakat",
                id = "Zakat",
                ar = "الزكاة",
                ms = "Zakat",
                ur = "زکوٰۃ",
                hi = "ज़कात",
            )

        IslamicCalculatorCategory.RELIGIOUS_OBLIGATIONS ->
            tr(
                language = language,
                en = "Other obligations",
                id = "Kewajiban lainnya",
                ar = "واجبات أخرى",
                ms = "Kewajipan lain",
                ur = "دیگر واجبات",
                hi = "अन्य धार्मिक दायित्व",
            )
    }

// ──────────────────────────────────────────────
// Calculator titles
// ──────────────────────────────────────────────

internal fun IslamicCalculatorType.calculatorTitle(
    language: String,
): String =
    when (this) {

        IslamicCalculatorType.INCOME_ZAKAT ->
            tr(
                language = language,
                en = "Income Zakat",
                id = "Zakat Penghasilan",
                ar = "زكاة الدخل",
                ms = "Zakat Pendapatan",
                ur = "آمدنی کی زکوٰۃ",
                hi = "आमदनी की ज़कात",
            )

        IslamicCalculatorType.WEALTH_ZAKAT ->
            tr(
                language = language,
                en = "Wealth Zakat",
                id = "Zakat Maal",
                ar = "زكاة المال",
                ms = "Zakat Harta",
                ur = "مال کی زکوٰۃ",
                hi = "माल की ज़कात",
            )

        IslamicCalculatorType.FITR_ZAKAT ->
            tr(
                language = language,
                en = "Zakat al-Fitr",
                id = "Zakat Fitrah",
                ar = "زكاة الفطر",
                ms = "Zakat Fitrah",
                ur = "زکوٰۃ الفطر",
                hi = "ज़कात-उल-फ़ित्र",
            )

        IslamicCalculatorType.FIDYA ->
            tr(
                language = language,
                en = "Fidya",
                id = "Fidyah",
                ar = "الفدية",
                ms = "Fidyah",
                ur = "فدیہ",
                hi = "फ़िदया",
            )

        IslamicCalculatorType.KAFFARAH ->
            tr(
                language = language,
                en = "Kaffarah",
                id = "Kafarat",
                ar = "الكفارة",
                ms = "Kafarah",
                ur = "کفارہ",
                hi = "कफ़्फ़ारा",
            )
    }

// ──────────────────────────────────────────────
// Calculator descriptions
// ──────────────────────────────────────────────

internal fun IslamicCalculatorType.calculatorDescription(
    language: String,
): String =
    when (this) {

        IslamicCalculatorType.INCOME_ZAKAT ->
            tr(
                language = language,
                en = "Calculate zakat on income.",
                id = "Menghitung zakat atas penghasilan.",
                ar = "حساب الزكاة على الدخل.",
                ms = "Mengira zakat atas pendapatan.",
                ur = "آمدنی پر زکوٰۃ کا حساب کریں۔",
                hi = "आमदनी पर ज़कात की गणना करें।",
            )

        IslamicCalculatorType.WEALTH_ZAKAT ->
            tr(
                language = language,
                en = "Calculate zakat on wealth.",
                id = "Menghitung zakat atas harta yang dimiliki.",
                ar = "حساب الزكاة على الأموال.",
                ms = "Mengira zakat atas harta.",
                ur = "مال پر زکوٰۃ کا حساب کریں۔",
                hi = "माल पर ज़कात की गणना करें।",
            )

        IslamicCalculatorType.FITR_ZAKAT ->
            tr(
                language = language,
                en = "Calculate zakat al-fitr.",
                id = "Menghitung kewajiban zakat fitrah.",
                ar = "حساب مقدار زكاة الفطر.",
                ms = "Mengira kewajipan zakat fitrah.",
                ur = "زکوٰۃ الفطر کی مقدار کا حساب کریں۔",
                hi = "ज़कात-उल-फ़ित्र की गणना करें।",
            )

        IslamicCalculatorType.FIDYA ->
            tr(
                language = language,
                en = "Calculate fidya for eligible missed fasts.",
                id = "Menghitung fidyah untuk puasa yang ditinggalkan sesuai ketentuan.",
                ar = "حساب الفدية عن أيام الصيام المتروكة وفق الأحكام الشرعية.",
                ms = "Mengira fidyah bagi puasa yang ditinggalkan mengikut ketetapan.",
                ur = "شرعی احکام کے مطابق چھوڑے گئے روزوں کے فدیے کا حساب کریں۔",
                hi = "छूटे हुए रोज़ों के लिए नियमों के अनुसार फ़िदया की गणना करें।",
            )

        IslamicCalculatorType.KAFFARAH ->
            tr(
                language = language,
                en = "Calculate kaffarah for supported cases.",
                id = "Menghitung kafarat untuk kondisi tertentu.",
                ar = "حساب الكفارة في الحالات المحددة.",
                ms = "Mengira kafarah bagi keadaan tertentu.",
                ur = "مخصوص صورتوں میں کفارے کا حساب کریں۔",
                hi = "विशिष्ट परिस्थितियों में कफ़्फ़ारे की गणना करें।",
            )
    }

// ──────────────────────────────────────────────
// Selection
// ──────────────────────────────────────────────

internal fun calculatorChooseLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Choose a calculator",
        id = "Pilih kalkulator",
        ar = "اختر حاسبة",
        ms = "Pilih kalkulator",
        ur = "ایک کیلکولیٹر منتخب کریں",
        hi = "एक कैलकुलेटर चुनें",
    )

// ──────────────────────────────────────────────
// Extended educational content
// ──────────────────────────────────────────────

internal fun calculatorLearnMoreLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Learn more",
        id = "Pelajari lebih lanjut",
        ar = "تعرّف على المزيد",
        ms = "Ketahui lebih lanjut",
        ur = "مزید جانیں",
        hi = "और जानें",
    )

internal fun calculatorLearnMoreDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Types, conditions, and Islamic rulings.",
        id = "Jenis, ketentuan, dan dasar hukum.",
        ar = "الأنواع والشروط والأحكام الشرعية.",
        ms = "Jenis, syarat dan hukum syarak.",
        ur = "اقسام، شرائط اور شرعی احکام۔",
        hi = "प्रकार, शर्तें और इस्लामी नियम।",
    )

internal fun calculatorExternalBrowserLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Opens in your browser",
        id = "Dibuka melalui browser",
        ar = "يفتح في المتصفح",
        ms = "Dibuka dalam pelayar",
        ur = "براؤزر میں کھلے گا",
        hi = "ब्राउज़र में खुलेगा",
    )

internal fun calculatorOpenLinkErrorLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Unable to open the link.",
        id = "Tidak dapat membuka tautan.",
        ar = "تعذر فتح الرابط.",
        ms = "Pautan tidak dapat dibuka.",
        ur = "لنک کھولا نہیں جا سکا۔",
        hi = "लिंक नहीं खोला जा सका।",
    )

// ──────────────────────────────────────────────
// Preferences
// ──────────────────────────────────────────────

internal fun calculatorPreferencesReadErrorLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Unable to load calculator preferences.",
        id = "Tidak dapat memuat preferensi kalkulator.",
        ar = "تعذر تحميل تفضيلات الحاسبة.",
        ms = "Tetapan kalkulator tidak dapat dimuatkan.",
        ur = "کیلکولیٹر کی ترجیحات لوڈ نہیں ہو سکیں۔",
        hi = "कैलकुलेटर की प्राथमिकताएँ लोड नहीं हो सकीं।",
    )

internal fun calculatorPreferencesWriteErrorLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Unable to save calculator preferences.",
        id = "Tidak dapat menyimpan preferensi kalkulator.",
        ar = "تعذر حفظ تفضيلات الحاسبة.",
        ms = "Tetapan kalkulator tidak dapat disimpan.",
        ur = "کیلکولیٹر کی ترجیحات محفوظ نہیں ہو سکیں۔",
        hi = "कैलकुलेटर की प्राथमिकताएँ सहेजी नहीं जा सकीं।",
    )

internal fun calculatorRetryLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Retry",
        id = "Coba lagi",
        ar = "إعادة المحاولة",
        ms = "Cuba lagi",
        ur = "دوبارہ کوشش کریں",
        hi = "फिर कोशिश करें",
    )

internal fun calculatorDismissLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Dismiss",
        id = "Tutup",
        ar = "إغلاق",
        ms = "Tutup",
        ur = "بند کریں",
        hi = "बंद करें",
    )

internal fun calculatorResetLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Reset",
        id = "Atur ulang",
        ar = "إعادة تعيين",
        ms = "Tetapkan semula",
        ur = "دوبارہ ترتیب دیں",
        hi = "रीसेट करें",
    )