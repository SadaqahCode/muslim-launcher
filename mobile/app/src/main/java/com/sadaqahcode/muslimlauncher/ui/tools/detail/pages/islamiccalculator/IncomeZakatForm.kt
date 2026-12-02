package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatPeriod
import java.util.Currency

/**
 * Session-only income zakat form.
 *
 * Decimal values use canonical digits and a decimal point.
 * Locale-specific presentation is handled by the input component.
 */
data class IncomeZakatForm(
    val period: IncomeZakatPeriod = IncomeZakatPeriod.ANNUAL,
    val regularIncome: String = "",
    val additionalIncome: String = "",
    val deductibleExpenses: String = "",
    val annualNisab: String = "",
) {

    internal fun toInput(
        currency: Currency?,
    ): IncomeZakatInput? {

        if (currency == null) return null

        val regular = regularIncome
            .parseRequiredAmount()
            ?: return null

        val additional = additionalIncome
            .parseOptionalAmount()
            ?: return null

        val deductions = deductibleExpenses
            .parseOptionalAmount()
            ?: return null

        val nisab = annualNisab
            .parseRequiredAmount()
            ?: return null

        return IncomeZakatInput(
            currency = currency,
            period = period,
            regularIncome = regular,
            additionalIncome = additional,
            deductibleExpenses = deductions,
            annualNisab = nisab,
        )
    }

    companion object {

        internal fun from(
            input: IncomeZakatInput,
        ): IncomeZakatForm =
            IncomeZakatForm(
                period = input.period,
                regularIncome =
                    input.regularIncome.toPlainString(),
                additionalIncome =
                    input.additionalIncome.toPlainString(),
                deductibleExpenses =
                    input.deductibleExpenses.toPlainString(),
                annualNisab =
                    input.annualNisab.toPlainString(),
            )
    }
}