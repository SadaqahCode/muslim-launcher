package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaCondition
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaPayment
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodPaymentPolicy
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import java.util.Currency

enum class FidyaFulfillment {
    FEEDING,
    CASH,
}

/**
 * Session-only fidya form.
 *
 * Supports confirmed permanent inability to fast.
 * Food quantities and monetary estimates are optional.
 */
data class FidyaForm(
    val condition: FidyaCondition =
        FidyaCondition.UNKNOWN,

    val missedDays: String = "",

    val financialAbility: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val fulfillment: FidyaFulfillment =
        FidyaFulfillment.FEEDING,

    val foodUnit: FoodUnit? = null,

    val foodQuantityPerDay: String = "",

    val estimatedCostPerDay: String = "",

    val cashPermission: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val cashAmountPerDay: String = "",
) {

    val isSupportedCondition: Boolean
        get() = condition == FidyaCondition.OLD_AGE ||
                condition == FidyaCondition.PERMANENT_INABILITY

    val canConfigureFulfillment: Boolean
        get() = isSupportedCondition &&
                financialAbility == ConditionStatus.MET

    internal fun effectiveFoodUnit(
        preferredUnit: FoodUnit?,
    ): FoodUnit? =
        foodUnit ?: preferredUnit

    internal fun toInput(
        currency: Currency?,
        preferredUnit: FoodUnit?,
    ): FidyaInput? {

        val days = missedDays.toIntOrNull()
            ?: return null

        // Eligibility can be evaluated independently
        // of food quantities and monetary parameters.
        if (!canConfigureFulfillment) {

            return FidyaInput(
                condition = condition,
                missedDays = days,
                financialAbility = financialAbility,
                paymentPolicy = FoodPaymentPolicy.FOOD_ONLY,
                payment = FidyaPayment.Feeding(),
            )
        }

        val payment: FidyaPayment

        val policy: FoodPaymentPolicy

        when (fulfillment) {

            FidyaFulfillment.FEEDING -> {

                val quantity = if (
                    foodQuantityPerDay.isBlank()
                ) {

                    null

                } else {

                    val unit = effectiveFoodUnit(
                        preferredUnit,
                    ) ?: return null

                    val amount = foodQuantityPerDay
                        .parseRequiredAmount()
                        ?: return null

                    FoodQuantity(
                        amount = amount,
                        unit = unit,
                    )
                }

                val estimatedCost = if (
                    estimatedCostPerDay.isBlank()
                ) {

                    null

                } else {

                    val selectedCurrency =
                        currency ?: return null

                    val amount = estimatedCostPerDay
                        .parseRequiredAmount()
                        ?: return null

                    MonetaryAmount(
                        amount = amount,
                        currency = selectedCurrency,
                    )
                }

                policy = FoodPaymentPolicy.FOOD_ONLY

                payment = FidyaPayment.Feeding(
                    quantityPerDay = quantity,
                    estimatedCostPerDay = estimatedCost,
                )
            }

            FidyaFulfillment.CASH -> {

                if (
                    cashPermission != ConditionStatus.MET
                ) {
                    return null
                }

                val selectedCurrency =
                    currency ?: return null

                val amount = cashAmountPerDay
                    .parseRequiredAmount()
                    ?: return null

                policy =
                    FoodPaymentPolicy.CASH_PERMITTED

                payment = FidyaPayment.Cash(
                    amountPerDay = MonetaryAmount(
                        amount = amount,
                        currency = selectedCurrency,
                    ),
                )
            }
        }

        return FidyaInput(
            condition = condition,
            missedDays = days,
            financialAbility = financialAbility,
            paymentPolicy = policy,
            payment = payment,
        )
    }

    companion object {

        internal fun from(
            input: FidyaInput,
        ): FidyaForm =

            when (val payment = input.payment) {

                is FidyaPayment.Feeding -> {

                    FidyaForm(
                        condition = input.condition,

                        missedDays =
                            input.missedDays.toString(),

                        financialAbility =
                            input.financialAbility,

                        fulfillment =
                            FidyaFulfillment.FEEDING,

                        foodUnit =
                            payment.quantityPerDay?.unit,

                        foodQuantityPerDay =
                            payment.quantityPerDay
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),

                        estimatedCostPerDay =
                            payment.estimatedCostPerDay
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),
                    )
                }

                is FidyaPayment.Cash -> {

                    FidyaForm(
                        condition = input.condition,

                        missedDays =
                            input.missedDays.toString(),

                        financialAbility =
                            input.financialAbility,

                        fulfillment =
                            FidyaFulfillment.CASH,

                        cashPermission = if (
                            input.paymentPolicy ==
                            FoodPaymentPolicy.CASH_PERMITTED
                        ) {
                            ConditionStatus.MET
                        } else {
                            ConditionStatus.NOT_MET
                        },

                        cashAmountPerDay =
                            payment.amountPerDay.amount
                                .toPlainString(),
                    )
                }
            }
    }
}