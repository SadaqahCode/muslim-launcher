package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import java.math.BigDecimal

internal fun String.parseRequiredAmount(): BigDecimal? {

    if (
        isBlank() ||
        endsWith(".")
    ) {
        return null
    }

    return toBigDecimalOrNull()
}

internal fun String.parseOptionalAmount(): BigDecimal? =
    if (isBlank()) {
        BigDecimal.ZERO
    } else {
        parseRequiredAmount()
    }