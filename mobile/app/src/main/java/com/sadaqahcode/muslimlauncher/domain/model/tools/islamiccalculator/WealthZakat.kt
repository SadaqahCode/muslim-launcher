package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

import java.math.BigDecimal
import java.util.Currency

enum class NisabBasis {
    GOLD,
    SILVER,
}

data class WealthZakatInput(
    val currency: Currency,

    val cash: BigDecimal,
    val savings: BigDecimal,

    // Monetary values of zakatable precious metals.
    val goldValue: BigDecimal,
    val silverValue: BigDecimal,

    // Liabilities deductible under the supported method.
    val deductibleLiabilities: BigDecimal,

    val nisabBasis: NisabBasis,
    val nisabAmount: BigDecimal,

    val haulStatus: ConditionStatus,
)

data class WealthZakatResult(
    val currency: Currency,

    val totalAssets: BigDecimal,
    val deductibleLiabilities: BigDecimal,
    val netAssets: BigDecimal,

    val nisabBasis: NisabBasis,
    val nisabAmount: BigDecimal,

    val zakatRate: BigDecimal,
    val zakatAmount: BigDecimal,
)