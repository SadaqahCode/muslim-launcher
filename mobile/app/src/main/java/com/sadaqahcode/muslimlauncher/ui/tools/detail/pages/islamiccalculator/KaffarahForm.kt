package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.OathKaffarahFulfillment
import java.util.Currency

/**
 * Session-only form for one confirmed kaffarah obligation.
 *
 * Monetary values represent estimated fulfillment costs,
 * not permission to substitute the obligation with money.
 */
data class KaffarahForm(
    val type: KaffarahType? = null,

    val obligationConfirmed: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val oathFulfillment: OathKaffarahFulfillment =
        OathKaffarahFulfillment.FEEDING,

    val feedingAbility: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val clothingAbility: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val fastingAbility: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val foodUnit: FoodUnit? = null,

    val foodQuantityPerRecipient: String = "",

    val estimatedFoodCostPerRecipient: String = "",

    val estimatedClothingCostPerRecipient: String = "",
) {

    val canConfigureFulfillment: Boolean
        get() = type != null &&
                obligationConfirmed == ConditionStatus.MET

    val requiresFeedingParameters: Boolean
        get() = canConfigureFulfillment &&
                feedingAbility == ConditionStatus.MET &&
                when (type) {

                    KaffarahType.OATH ->
                        oathFulfillment ==
                                OathKaffarahFulfillment.FEEDING

                    KaffarahType.RAMADAN_INTERCOURSE ->
                        fastingAbility ==
                                ConditionStatus.NOT_MET

                    null -> false
                }

    val requiresClothingParameters: Boolean
        get() = canConfigureFulfillment &&
                type == KaffarahType.OATH &&
                oathFulfillment ==
                OathKaffarahFulfillment.CLOTHING &&
                clothingAbility == ConditionStatus.MET

    internal fun effectiveFoodUnit(
        preferredUnit: FoodUnit?,
    ): FoodUnit? =
        foodUnit ?: preferredUnit

    internal fun toInput(
        currency: Currency?,
        preferredUnit: FoodUnit?,
    ): KaffarahInput? {

        val selectedType = type
            ?: return null

        // Ignore parameters belonging to inactive branches.

        val foodQuantity = if (
            requiresFeedingParameters &&
            foodQuantityPerRecipient.isNotBlank()
        ) {

            val unit = effectiveFoodUnit(
                preferredUnit,
            ) ?: return null

            val amount = foodQuantityPerRecipient
                .parseRequiredAmount()
                ?: return null

            FoodQuantity(
                amount = amount,
                unit = unit,
            )

        } else {

            null
        }

        val foodCost = if (
            requiresFeedingParameters &&
            estimatedFoodCostPerRecipient.isNotBlank()
        ) {

            val selectedCurrency =
                currency ?: return null

            val amount = estimatedFoodCostPerRecipient
                .parseRequiredAmount()
                ?: return null

            MonetaryAmount(
                amount = amount,
                currency = selectedCurrency,
            )

        } else {

            null
        }

        val clothingCost = if (
            requiresClothingParameters &&
            estimatedClothingCostPerRecipient.isNotBlank()
        ) {

            val selectedCurrency =
                currency ?: return null

            val amount = estimatedClothingCostPerRecipient
                .parseRequiredAmount()
                ?: return null

            MonetaryAmount(
                amount = amount,
                currency = selectedCurrency,
            )

        } else {

            null
        }

        return when (selectedType) {

            KaffarahType.OATH -> {

                KaffarahInput.Oath(
                    obligationConfirmed =
                        obligationConfirmed,

                    feedingAbility = feedingAbility,

                    clothingAbility = clothingAbility,

                    fastingAbility = fastingAbility,

                    fulfillment = oathFulfillment,

                    foodPerRecipient = foodQuantity,

                    estimatedFoodCostPerRecipient =
                        foodCost,

                    estimatedClothingCostPerRecipient =
                        clothingCost,
                )
            }

            KaffarahType.RAMADAN_INTERCOURSE -> {

                KaffarahInput.RamadanIntercourse(
                    obligationConfirmed =
                        obligationConfirmed,

                    fastingAbility = fastingAbility,

                    feedingAbility = feedingAbility,

                    foodPerRecipient = foodQuantity,

                    estimatedFoodCostPerRecipient =
                        foodCost,
                )
            }
        }
    }

    companion object {

        internal fun from(
            input: KaffarahInput,
        ): KaffarahForm =

            when (input) {

                is KaffarahInput.Oath -> {

                    KaffarahForm(
                        type = input.type,

                        obligationConfirmed =
                            input.obligationConfirmed,

                        oathFulfillment =
                            input.fulfillment,

                        feedingAbility =
                            input.feedingAbility,

                        clothingAbility =
                            input.clothingAbility,

                        fastingAbility =
                            input.fastingAbility,

                        foodUnit =
                            input.foodPerRecipient?.unit,

                        foodQuantityPerRecipient =
                            input.foodPerRecipient
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),

                        estimatedFoodCostPerRecipient =
                            input.estimatedFoodCostPerRecipient
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),

                        estimatedClothingCostPerRecipient =
                            input.estimatedClothingCostPerRecipient
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),
                    )
                }

                is KaffarahInput.RamadanIntercourse -> {

                    KaffarahForm(
                        type = input.type,

                        obligationConfirmed =
                            input.obligationConfirmed,

                        fastingAbility =
                            input.fastingAbility,

                        feedingAbility =
                            input.feedingAbility,

                        foodUnit =
                            input.foodPerRecipient?.unit,

                        foodQuantityPerRecipient =
                            input.foodPerRecipient
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),

                        estimatedFoodCostPerRecipient =
                            input.estimatedFoodCostPerRecipient
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),
                    )
                }
            }
    }
}