package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatPayment
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodPaymentPolicy
import javax.inject.Inject

/**
 * Calculates zakat al-fitr using food quantities
 * or monetary values permitted by the applicable method.
 */
class CalculateFitrZakatUseCase @Inject constructor() {

    operator fun invoke(
        input: FitrZakatInput,
    ): CalculationResult<FitrZakatResult> {

        if (input.peopleCount <= 0) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_QUANTITY,
            )
        }

        when (input.eligibility) {
            ConditionStatus.UNKNOWN -> {
                return CalculationResult.Undetermined(
                    CalculationReason.ELIGIBILITY_UNKNOWN,
                )
            }

            ConditionStatus.NOT_MET -> {
                return CalculationResult.NotDue(
                    CalculationReason.ELIGIBILITY_NOT_MET,
                )
            }

            ConditionStatus.MET -> Unit
        }

        val count = input.peopleCount

        return when (val payment = input.payment) {

            is FitrZakatPayment.Food -> {

                if (
                    !payment.quantityPerPerson.amount.isPositive() ||
                    payment.estimatedCostPerPerson?.isValidCost() == false
                ) {
                    return CalculationResult.Invalid(
                        CalculationReason.INVALID_PARAMETER,
                    )
                }

                val result = FitrZakatResult.Food(
                    peopleCount = count,
                    quantityPerPerson = payment.quantityPerPerson,
                    totalQuantity = payment.quantityPerPerson.total(
                        count,
                    ),
                    estimatedTotalCost = payment
                        .estimatedCostPerPerson
                        ?.total(count),
                )

                CalculationResult.Calculated(
                    value = result,
                )
            }

            is FitrZakatPayment.Cash -> {

                if (
                    input.paymentPolicy !=
                    FoodPaymentPolicy.CASH_PERMITTED
                ) {
                    return CalculationResult.Invalid(
                        CalculationReason.PAYMENT_NOT_PERMITTED,
                    )
                }

                if (!payment.amountPerPerson.isValidCost()) {
                    return CalculationResult.Invalid(
                        CalculationReason.INVALID_PARAMETER,
                    )
                }

                val result = FitrZakatResult.Cash(
                    peopleCount = count,
                    amountPerPerson = payment.amountPerPerson,
                    totalAmount = payment.amountPerPerson.total(
                        count = count,
                        payable = true,
                    ),
                )

                CalculationResult.Calculated(
                    value = result,
                )
            }
        }
    }
}