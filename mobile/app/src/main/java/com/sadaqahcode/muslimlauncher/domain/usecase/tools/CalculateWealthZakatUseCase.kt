package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatResult
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Calculates zakat using combined eligible assets,
 * permitted liabilities, nisab, and a confirmed lunar haul.
 */
class CalculateWealthZakatUseCase @Inject constructor() {

    operator fun invoke(
        input: WealthZakatInput,
    ): CalculationResult<WealthZakatResult> {

        if (!input.currency.isSupportedMoney()) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_PARAMETER,
            )
        }

        val assets = listOf(
            input.cash,
            input.savings,
            input.goldValue,
            input.silverValue,
        )

        if (
            assets.any { it.isNegative() } ||
            input.deductibleLiabilities.isNegative()
        ) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_AMOUNT,
            )
        }

        if (!input.nisabAmount.isPositive()) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_NISAB,
            )
        }

        val total = assets.fold(
            BigDecimal.ZERO,
            BigDecimal::add,
        )

        val net = total
            .subtract(input.deductibleLiabilities)
            .max(BigDecimal.ZERO)

        val reached =
            net >= input.nisabAmount

        val due =
            reached &&
                    input.haulStatus == ConditionStatus.MET

        val zakatAmount = if (due) {
            net.multiply(zakatRate)
        } else {
            BigDecimal.ZERO
        }

        val result = WealthZakatResult(
            currency = input.currency,
            totalAssets = total,
            deductibleLiabilities = input.deductibleLiabilities,
            netAssets = net,
            nisabBasis = input.nisabBasis,
            nisabAmount = input.nisabAmount,
            zakatRate = zakatRate,
            zakatAmount = zakatAmount.payable(
                input.currency,
            ),
        )

        return when {
            !reached -> {
                CalculationResult.NotDue(
                    reason = CalculationReason.BELOW_NISAB,
                    details = result,
                )
            }

            input.haulStatus == ConditionStatus.UNKNOWN -> {
                CalculationResult.Undetermined(
                    reason = CalculationReason.ELIGIBILITY_UNKNOWN,
                )
            }

            input.haulStatus == ConditionStatus.NOT_MET -> {
                CalculationResult.NotDue(
                    reason = CalculationReason.HAUL_NOT_MET,
                    details = result,
                )
            }

            else -> {
                CalculationResult.Calculated(
                    value = result,
                )
            }
        }
    }
}