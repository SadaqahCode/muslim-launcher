package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FastingDurationUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.OathKaffarahFulfillment
import javax.inject.Inject

/**
 * Calculates one confirmed kaffarah obligation.
 *
 * Supported types:
 * - Broken oath
 * - Intercourse during Ramadan fasting
 *
 * Practical scope excludes manumission.
 */
class CalculateKaffarahUseCase @Inject constructor() {

    operator fun invoke(
        input: KaffarahInput,
    ): CalculationResult<KaffarahResult> {

        when (input.obligationConfirmed) {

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

        return when (input) {

            is KaffarahInput.Oath ->
                oath(input)

            is KaffarahInput.RamadanIntercourse ->
                ramadan(input)
        }
    }

    private fun oath(
        input: KaffarahInput.Oath,
    ): CalculationResult<KaffarahResult> =

        when (input.fulfillment) {

            OathKaffarahFulfillment.FEEDING -> {

                when (input.feedingAbility) {

                    ConditionStatus.MET -> {
                        feeding(
                            type = input.type,
                            count = 10,
                            food = input.foodPerRecipient,
                            cost = input.estimatedFoodCostPerRecipient,
                        )
                    }

                    ConditionStatus.NOT_MET ->
                        unable()

                    ConditionStatus.UNKNOWN ->
                        unknown()
                }
            }

            OathKaffarahFulfillment.CLOTHING -> {

                when (input.clothingAbility) {

                    ConditionStatus.MET -> {

                        val cost =
                            input.estimatedClothingCostPerRecipient

                        if (cost?.isValidCost() == false) {
                            CalculationResult.Invalid(
                                CalculationReason.INVALID_PARAMETER,
                            )
                        } else {
                            CalculationResult.Calculated(
                                value = KaffarahResult.Clothing(
                                    type = input.type,
                                    recipientCount = 10,
                                    estimatedTotalCost = cost?.total(10),
                                ),
                            )
                        }
                    }

                    ConditionStatus.NOT_MET ->
                        unable()

                    ConditionStatus.UNKNOWN ->
                        unknown()
                }
            }

            OathKaffarahFulfillment.FASTING -> {

                when {
                    input.feedingAbility == ConditionStatus.MET ||
                            input.clothingAbility == ConditionStatus.MET -> {
                        CalculationResult.Invalid(
                            CalculationReason.PAYMENT_NOT_PERMITTED,
                        )
                    }

                    input.feedingAbility == ConditionStatus.UNKNOWN ||
                            input.clothingAbility == ConditionStatus.UNKNOWN -> {
                        unknown()
                    }

                    input.fastingAbility == ConditionStatus.UNKNOWN -> {
                        unknown()
                    }

                    input.fastingAbility == ConditionStatus.NOT_MET -> {
                        unable()
                    }

                    else -> {
                        // The supported opinion does not require
                        // three consecutive fasting days.

                        fasting(
                            type = input.type,
                            duration = 3,
                            unit = FastingDurationUnit.DAY,
                            consecutive = false,
                        )
                    }
                }
            }
        }

    private fun ramadan(
        input: KaffarahInput.RamadanIntercourse,
    ): CalculationResult<KaffarahResult> =

        when (input.fastingAbility) {

            ConditionStatus.MET -> {
                fasting(
                    type = input.type,
                    duration = 2,
                    unit = FastingDurationUnit.LUNAR_MONTH,
                    consecutive = true,
                )
            }

            ConditionStatus.UNKNOWN ->
                unknown()

            ConditionStatus.NOT_MET -> {

                when (input.feedingAbility) {

                    ConditionStatus.MET -> {
                        feeding(
                            type = input.type,
                            count = 60,
                            food = input.foodPerRecipient,
                            cost = input.estimatedFoodCostPerRecipient,
                        )
                    }

                    ConditionStatus.UNKNOWN ->
                        unknown()

                    ConditionStatus.NOT_MET ->
                        unable()
                }
            }
        }

    private fun feeding(
        type: KaffarahType,
        count: Int,
        food: FoodQuantity?,
        cost: MonetaryAmount?,
    ): CalculationResult<KaffarahResult> {

        if (
            food?.amount?.isPositive() == false ||
            cost?.isValidCost() == false
        ) {
            return CalculationResult.Invalid(
                CalculationReason.INVALID_PARAMETER,
            )
        }

        return CalculationResult.Calculated(
            value = KaffarahResult.Feeding(
                type = type,
                recipientCount = count,
                foodPerRecipient = food,
                totalFoodQuantity = food?.total(count),
                estimatedTotalCost = cost?.total(count),
            ),
        )
    }

    private fun fasting(
        type: KaffarahType,
        duration: Int,
        unit: FastingDurationUnit,
        consecutive: Boolean,
    ): CalculationResult<KaffarahResult> =

        CalculationResult.Calculated(
            value = KaffarahResult.Fasting(
                type = type,
                duration = duration,
                unit = unit,
                consecutiveRequired = consecutive,
            ),
        )

    private fun unable(): CalculationResult<KaffarahResult> =

        CalculationResult.Undetermined(
            reason = CalculationReason.UNABLE_TO_FULFILL,
        )

    private fun unknown(): CalculationResult<KaffarahResult> =

        CalculationResult.Undetermined(
            reason = CalculationReason.ELIGIBILITY_UNKNOWN,
        )
}