package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatInput
import java.util.Currency

/**
 * Session-only wealth zakat form.
 *
 * Monetary values use canonical decimal strings.
 * Only assets eligible under the supported calculation
 * method should be included.
 */
data class WealthZakatForm(
    val cash: String = "",
    val savings: String = "",
    val goldValue: String = "",
    val silverValue: String = "",
    val deductibleLiabilities: String = "",

    val nisabBasis: NisabBasis? = null,
    val nisabAmount: String = "",

    val haulStatus: ConditionStatus =
        ConditionStatus.UNKNOWN,
) {

    val hasAssetInput: Boolean
        get() = cash.isNotBlank() ||
                savings.isNotBlank() ||
                goldValue.isNotBlank() ||
                silverValue.isNotBlank()

    internal fun toInput(
        currency: Currency?,
    ): WealthZakatInput? {

        if (currency == null) return null

        val basis = nisabBasis
            ?: return null

        // An untouched form is not equivalent
        // to a confirmed zero-wealth declaration.
        if (!hasAssetInput) return null

        val cashAmount = cash
            .parseOptionalAmount()
            ?: return null

        val savingsAmount = savings
            .parseOptionalAmount()
            ?: return null

        val goldAmount = goldValue
            .parseOptionalAmount()
            ?: return null

        val silverAmount = silverValue
            .parseOptionalAmount()
            ?: return null

        val liabilities = deductibleLiabilities
            .parseOptionalAmount()
            ?: return null

        val nisab = nisabAmount
            .parseRequiredAmount()
            ?: return null

        return WealthZakatInput(
            currency = currency,

            cash = cashAmount,
            savings = savingsAmount,
            goldValue = goldAmount,
            silverValue = silverAmount,

            deductibleLiabilities = liabilities,

            nisabBasis = basis,
            nisabAmount = nisab,

            haulStatus = haulStatus,
        )
    }

    companion object {

        internal fun from(
            input: WealthZakatInput,
        ): WealthZakatForm =
            WealthZakatForm(
                cash = input.cash.toPlainString(),

                savings =
                    input.savings.toPlainString(),

                goldValue =
                    input.goldValue.toPlainString(),

                silverValue =
                    input.silverValue.toPlainString(),

                deductibleLiabilities =
                    input.deductibleLiabilities
                        .toPlainString(),

                nisabBasis = input.nisabBasis,

                nisabAmount =
                    input.nisabAmount.toPlainString(),

                haulStatus = input.haulStatus,
            )
    }
}