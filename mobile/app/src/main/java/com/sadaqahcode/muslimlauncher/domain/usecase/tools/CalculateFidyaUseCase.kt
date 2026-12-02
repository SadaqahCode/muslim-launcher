package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaCondition
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaPayment
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodPaymentPolicy
import javax.inject.Inject

/**
 * Calculates fidya for confirmed permanent inability to fast.
 *
 * OLD_AGE represents confirmed inability due to old age,
 * not old age alone.
 */
class CalculateFidyaUseCase @Inject constructor() {

    operator fun invoke(
        input: FidyaInput,
    ): CalculationResult<FidyaResult> {

        if (input.missedDays <= 0) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_QUANTITY,
            )
        }

        when (input.condition) {

            FidyaCondition.TEMPORARY_ILLNESS,
            FidyaCondition.TRAVEL,
                -> {
                return CalculationResult.NotDue(
                    CalculationReason.QADA_REQUIRED,
                )
            }

            FidyaCondition.OTHER -> {
                return CalculationResult.Unsupported(
                    CalculationReason.UNSUPPORTED_CONDITION,
                )
            }

            FidyaCondition.UNKNOWN -> {
                return CalculationResult.Undetermined(
                    CalculationReason.ELIGIBILITY_UNKNOWN,
                )
            }

            FidyaCondition.OLD_AGE,
            FidyaCondition.PERMANENT_INABILITY,
                -> Unit
        }

        // Financial inability has method-specific consequences.
        // Do not automatically remove the obligation.

        when (input.financialAbility) {

            ConditionStatus.UNKNOWN -> {
                return CalculationResult.Undetermined(
                    CalculationReason.ELIGIBILITY_UNKNOWN,
                )
            }

            ConditionStatus.NOT_MET -> {
                return CalculationResult.Undetermined(
                    CalculationReason.UNABLE_TO_FULFILL,
                )
            }

            ConditionStatus.MET -> Unit
        }

        val days = input.missedDays

        return when (val payment = input.payment) {

            is FidyaPayment.Feeding -> {

                if (
                    payment.quantityPerDay?.amount?.isPositive() == false ||
                    payment.estimatedCostPerDay?.isValidCost() == false
                ) {
                    return CalculationResult.Invalid(
                        CalculationReason.INVALID_PARAMETER,
                    )
                }

                val result = FidyaResult.Feeding(
                    missedDays = days,
                    feedingCount = days,
                    quantityPerDay = payment.quantityPerDay,
                    totalQuantity = payment
                        .quantityPerDay
                        ?.total(days),
                    estimatedTotalCost = payment
                        .estimatedCostPerDay
                        ?.total(days),
                )

                CalculationResult.Calculated(
                    value = result,
                )
            }

            is FidyaPayment.Cash -> {

                if (
                    input.paymentPolicy !=
                    FoodPaymentPolicy.CASH_PERMITTED
                ) {
                    return CalculationResult.Invalid(
                        CalculationReason.PAYMENT_NOT_PERMITTED,
                    )
                }

                if (!payment.amountPerDay.isValidCost()) {
                    return CalculationResult.Invalid(
                        CalculationReason.INVALID_PARAMETER,
                    )
                }

                val result = FidyaResult.Cash(
                    missedDays = days,
                    feedingCount = days,
                    amountPerDay = payment.amountPerDay,
                    totalAmount = payment.amountPerDay.total(
                        count = days,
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