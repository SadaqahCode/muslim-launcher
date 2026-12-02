package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

import java.math.BigDecimal
import java.util.Currency

enum class IncomeZakatPeriod {
    MONTHLY,
    ANNUAL,
}

data class IncomeZakatInput(
    val currency: Currency,
    val period: IncomeZakatPeriod,

    val regularIncome: BigDecimal,
    val additionalIncome: BigDecimal,

    // Deductions permitted by the supported method.
    val deductibleExpenses: BigDecimal,

    // Monetary equivalent of the annual nisab.
    val annualNisab: BigDecimal,
)

data class IncomeZakatResult(
    val currency: Currency,
    val period: IncomeZakatPeriod,

    val totalIncome: BigDecimal,
    val deductibleExpenses: BigDecimal,
    val netIncome: BigDecimal,

    val annualNetIncome: BigDecimal,
    val annualNisab: BigDecimal,

    val zakatRate: BigDecimal,
    val annualZakatAmount: BigDecimal,
    val zakatAmount: BigDecimal,
)