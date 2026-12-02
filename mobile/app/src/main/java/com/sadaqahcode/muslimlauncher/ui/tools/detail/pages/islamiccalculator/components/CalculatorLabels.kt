package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import com.sadaqahcode.muslimlauncher.util.tr
import java.math.BigDecimal

// ──────────────────────────────────────────────
// Conditions
// ──────────────────────────────────────────────

internal fun ConditionStatus.calculatorConditionLabel(
    language: String,
): String =
    when (this) {

        ConditionStatus.MET ->
            tr(
                language,
                en = "Yes",
                id = "Ya",
                ar = "نعم",
                ms = "Ya",
                ur = "ہاں",
                hi = "हाँ",
            )

        ConditionStatus.NOT_MET ->
            tr(
                language,
                en = "No",
                id = "Tidak",
                ar = "لا",
                ms = "Tidak",
                ur = "نہیں",
                hi = "नहीं",
            )

        ConditionStatus.UNKNOWN ->
            tr(
                language,
                en = "Not sure",
                id = "Tidak tahu",
                ar = "غير متأكد",
                ms = "Tidak pasti",
                ur = "یقین نہیں",
                hi = "पता नहीं",
            )
    }

// ──────────────────────────────────────────────
// Food units
// ──────────────────────────────────────────────

internal fun FoodUnit.calculatorUnitLabel(
    language: String,
): String =
    when (this) {

        FoodUnit.KILOGRAM ->
            tr(
                language,
                en = "Kilogram (kg)",
                id = "Kilogram (kg)",
                ar = "كيلوغرام",
                ms = "Kilogram (kg)",
                ur = "کلوگرام",
                hi = "किलोग्राम",
            )

        FoodUnit.LITER ->
            tr(
                language,
                en = "Liter (L)",
                id = "Liter (L)",
                ar = "لتر",
                ms = "Liter (L)",
                ur = "لیٹر",
                hi = "लीटर",
            )

        FoodUnit.SA ->
            tr(
                language,
                en = "Sa'",
                id = "Sha'",
                ar = "صاع",
                ms = "Sa'",
                ur = "صاع",
                hi = "सा",
            )

        FoodUnit.MUDD ->
            tr(
                language,
                en = "Mudd",
                id = "Mud",
                ar = "مد",
                ms = "Mud",
                ur = "مد",
                hi = "मुद",
            )
    }

internal fun FoodUnit.calculatorUnitSymbol(
    language: String,
): String =
    when (this) {

        FoodUnit.KILOGRAM -> "kg"

        FoodUnit.LITER -> "L"

        FoodUnit.SA,
        FoodUnit.MUDD,
            -> calculatorUnitLabel(language)
    }

// ──────────────────────────────────────────────
// Quantity formatting
// ──────────────────────────────────────────────

internal fun FoodQuantity.formatCalculatorQuantity(
    language: String,
): String {

    val quantity = formatCalculatorNumber(
        amount = amount,
        language = language,
    )

    val symbol = unit.calculatorUnitSymbol(
        language,
    )

    return "$quantity $symbol"
}

internal fun MonetaryAmount.formatCalculatorAmount(
    language: String,
): String =
    formatCalculatorMoney(
        amount = amount,
        currency = currency,
        language = language,
    )

internal fun Int.formatCalculatorCount(
    language: String,
): String =
    formatCalculatorNumber(
        amount = BigDecimal.valueOf(toLong()),
        language = language,
    )

// ──────────────────────────────────────────────
// Shared labels
// ──────────────────────────────────────────────

internal fun calculatorFoodLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food",
        id = "Makanan",
        ar = "الطعام",
        ms = "Makanan",
        ur = "کھانا",
        hi = "भोजन",
    )

internal fun calculatorCashLabel(
    language: String,
): String =
    tr(
        language,
        en = "Money",
        id = "Uang",
        ar = "النقود",
        ms = "Wang",
        ur = "رقم",
        hi = "राशि",
    )

internal fun calculatorFoodUnitLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food unit",
        id = "Satuan makanan",
        ar = "وحدة قياس الطعام",
        ms = "Unit makanan",
        ur = "کھانے کی اکائی",
        hi = "भोजन की इकाई",
    )

internal fun calculatorPeopleCountLabel(
    language: String,
): String =
    tr(
        language,
        en = "Number of people",
        id = "Jumlah orang",
        ar = "عدد الأشخاص",
        ms = "Bilangan orang",
        ur = "افراد کی تعداد",
        hi = "लोगों की संख्या",
    )

internal fun calculatorQuantityPerPersonLabel(
    language: String,
): String =
    tr(
        language,
        en = "Quantity per person",
        id = "Kadar per orang",
        ar = "المقدار لكل شخص",
        ms = "Kadar setiap orang",
        ur = "فی فرد مقدار",
        hi = "प्रति व्यक्ति मात्रा",
    )

internal fun calculatorAmountPerPersonLabel(
    language: String,
): String =
    tr(
        language,
        en = "Amount per person",
        id = "Nominal per orang",
        ar = "المبلغ لكل شخص",
        ms = "Amaun setiap orang",
        ur = "فی فرد رقم",
        hi = "प्रति व्यक्ति राशि",
    )

internal fun calculatorFulfillmentLabel(
    language: String,
): String =
    tr(
        language,
        en = "Form of fulfillment",
        id = "Bentuk penunaian",
        ar = "طريقة الأداء",
        ms = "Cara penunaian",
        ur = "ادائیگی کی صورت",
        hi = "अदायगी का तरीका",
    )

internal fun calculatorEstimatedCostLabel(
    language: String,
): String =
    tr(
        language,
        en = "Estimated cost",
        id = "Estimasi biaya",
        ar = "التكلفة المقدرة",
        ms = "Anggaran kos",
        ur = "تخمینی لاگت",
        hi = "अनुमानित खर्च",
    )

internal fun calculatorFoodCostNotice(
    language: String,
): String =
    tr(
        language,
        en = "The estimated food cost is not a ruling that permits payment in money.",
        id = "Estimasi biaya makanan bukan ketetapan yang membolehkan pembayaran dalam bentuk uang.",
        ar = "التكلفة المقدرة للطعام ليست حكمًا بجواز دفع قيمته نقدًا.",
        ms = "Anggaran kos makanan bukan ketetapan yang membenarkan pembayaran dalam bentuk wang.",
        ur = "کھانے کی تخمینی لاگت نقد ادائیگی کے جواز کا حکم نہیں ہے۔",
        hi = "भोजन का अनुमानित खर्च नकद अदायगी की अनुमति का नियम नहीं है।",
    )

internal fun calculatorCashPermissionLabel(
    language: String,
): String =
    tr(
        language,
        en = "Does the method you follow permit payment in money?",
        id = "Apakah metode fikih yang kamu ikuti membolehkan pembayaran dengan uang?",
        ar = "هل يجيز القول الفقهي الذي تتبعه الدفع نقدًا؟",
        ms = "Adakah kaedah fiqh yang kamu ikuti membenarkan pembayaran dengan wang?",
        ur = "کیا آپ کے اختیار کردہ فقہی طریقے میں نقد ادائیگی جائز ہے؟",
        hi = "क्या आपकी अपनाई हुई फ़िक़्ही पद्धति में नकद अदायगी की अनुमति है?",
    )

internal fun calculatorCashNotPermittedLabel(
    language: String,
): String =
    tr(
        language,
        en = "Payment in money is not permitted under the selected conditions.",
        id = "Pembayaran dengan uang tidak diperbolehkan berdasarkan ketentuan yang dipilih.",
        ar = "الدفع نقدًا غير جائز وفق الشروط المحددة.",
        ms = "Pembayaran dengan wang tidak dibenarkan berdasarkan ketetapan yang dipilih.",
        ur = "منتخب شرائط کے مطابق نقد ادائیگی جائز نہیں ہے۔",
        hi = "चुनी गई शर्तों के अनुसार नकद अदायगी की अनुमति नहीं है।",
    )

internal fun calculatorCashPermissionUnknownLabel(
    language: String,
): String =
    tr(
        language,
        en = "Confirm whether your applicable method permits payment in money.",
        id = "Pastikan terlebih dahulu apakah metode yang berlaku membolehkan pembayaran dengan uang.",
        ar = "تحقق أولًا مما إذا كان القول الفقهي المتبع يجيز الدفع نقدًا.",
        ms = "Pastikan dahulu sama ada kaedah yang berkenaan membenarkan pembayaran dengan wang.",
        ur = "پہلے تصدیق کریں کہ متعلقہ فقہی طریقے میں نقد ادائیگی جائز ہے۔",
        hi = "पहले पुष्टि करें कि लागू फ़िक़्ही पद्धति में नकद अदायगी की अनुमति है।",
    )

internal fun calculatorInvalidParametersLabel(
    language: String,
): String =
    tr(
        language,
        en = "Check the entered amounts and parameters.",
        id = "Periksa kembali nominal dan parameter yang dimasukkan.",
        ar = "تحقق من المبالغ ومعطيات الحساب المدخلة.",
        ms = "Semak semula amaun dan parameter yang dimasukkan.",
        ur = "درج کردہ رقوم اور حساب کی معلومات دوبارہ چیک کریں۔",
        hi = "दर्ज राशियों और गणना की जानकारी की दोबारा जाँच करें।",
    )