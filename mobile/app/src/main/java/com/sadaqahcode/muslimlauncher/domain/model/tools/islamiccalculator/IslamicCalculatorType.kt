package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

enum class IslamicCalculatorCategory {
    ZAKAT,
    RELIGIOUS_OBLIGATIONS,
}

enum class IslamicCalculatorType(
    val category: IslamicCalculatorCategory,
) {
    INCOME_ZAKAT(IslamicCalculatorCategory.ZAKAT),
    WEALTH_ZAKAT(IslamicCalculatorCategory.ZAKAT),
    FITR_ZAKAT(IslamicCalculatorCategory.ZAKAT),

    FIDYA(IslamicCalculatorCategory.RELIGIOUS_OBLIGATIONS),
    KAFFARAH(IslamicCalculatorCategory.RELIGIOUS_OBLIGATIONS),
}