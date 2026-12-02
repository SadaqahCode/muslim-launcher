package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatPeriod
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatResult
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Annual net-income method.
 *
 * Monthly input represents a recurring-income projection,
 * not a definitive annual zakat obligation.
 */
class CalculateIncomeZakatUseCase @Inject constructor() {

    operator fun invoke(
        input: IncomeZakatInput,
    ): CalculationResult<IncomeZakatResult> {

        if (!input.currency.isSupportedMoney()) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_PARAMETER,
            )
        }

        val incomeValues = listOf(
            input.regularIncome,
            input.additionalIncome,
            input.deductibleExpenses,
        )

        if (incomeValues.any { it.isNegative() }) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_AMOUNT,
            )
        }

        if (!input.annualNisab.isPositive()) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_NISAB,
            )
        }

        val total = input.regularIncome.add(
            input.additionalIncome,
        )

        val net = total
            .subtract(input.deductibleExpenses)
            .max(BigDecimal.ZERO)

        val monthly =
            input.period == IncomeZakatPeriod.MONTHLY

        val annualNet = if (monthly) {
            net.multiply(monthsPerYear)
        } else {
            net
        }

        val reached =
            annualNet >= input.annualNisab

        val rawPeriod = if (reached) {
            net.multiply(zakatRate)
        } else {
            BigDecimal.ZERO
        }

        val rawAnnual = if (reached) {
            annualNet.multiply(zakatRate)
        } else {
            BigDecimal.ZERO
        }

        val result = IncomeZakatResult(
            currency = input.currency,
            period = input.period,
            totalIncome = total,
            deductibleExpenses = input.deductibleExpenses,
            netIncome = net,
            annualNetIncome = annualNet,
            annualNisab = input.annualNisab,
            zakatRate = zakatRate,
            annualZakatAmount = if (monthly) {
                rawAnnual.estimate(input.currency)
            } else {
                rawAnnual.payable(input.currency)
            },
            zakatAmount = if (monthly) {
                rawPeriod.estimate(input.currency)
            } else {
                rawPeriod.payable(input.currency)
            },
        )

        return when {
            monthly -> {
                CalculationResult.Estimated(
                    value = result,
                    reason = CalculationReason.MONTHLY_PROJECTION,
                )
            }

            !reached -> {
                CalculationResult.NotDue(
                    reason = CalculationReason.BELOW_NISAB,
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