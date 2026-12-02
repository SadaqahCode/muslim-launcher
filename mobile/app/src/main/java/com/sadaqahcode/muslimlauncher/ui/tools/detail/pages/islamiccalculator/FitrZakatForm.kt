package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatPayment
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodPaymentPolicy
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import java.math.BigDecimal
import java.util.Currency

enum class FitrZakatFulfillment {
    FOOD,
    CASH,
}

internal val fitrZakatFoodUnits = listOf(
    FoodUnit.KILOGRAM,
    FoodUnit.LITER,
    FoodUnit.SA,
)

/**
 * Session-only zakat al-fitr form.
 *
 * Food fulfillment does not require a currency.
 * Monetary estimates are distinct from cash fulfillment.
 */
data class FitrZakatForm(
    val peopleCount: String = "",

    val eligibility: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val fulfillment: FitrZakatFulfillment =
        FitrZakatFulfillment.FOOD,

    val foodUnit: FoodUnit? = null,

    val foodQuantityPerPerson: String = "",

    val estimatedCostPerPerson: String = "",

    val cashPermission: ConditionStatus =
        ConditionStatus.UNKNOWN,

    val cashAmountPerPerson: String = "",
) {

    internal fun effectiveFoodUnit(
        preferredUnit: FoodUnit?,
    ): FoodUnit =
        foodUnit?.takeIf {
            it in fitrZakatFoodUnits
        } ?: preferredUnit?.takeIf {
            it in fitrZakatFoodUnits
        } ?: FoodUnit.SA

    internal fun toInput(
        currency: Currency?,
        preferredUnit: FoodUnit?,
    ): FitrZakatInput? {

        val count = peopleCount.toIntOrNull()
            ?: return null

        val payment: FitrZakatPayment

        val policy: FoodPaymentPolicy

        when (fulfillment) {

            FitrZakatFulfillment.FOOD -> {

                val unit = effectiveFoodUnit(
                    preferredUnit,
                )

                val quantity = if (
                    unit == FoodUnit.SA
                ) {

                    BigDecimal.ONE

                } else {

                    foodQuantityPerPerson
                        .parseRequiredAmount()
                        ?: return null
                }

                val estimatedCost = if (
                    estimatedCostPerPerson.isBlank()
                ) {

                    null

                } else {

                    val selectedCurrency =
                        currency ?: return null

                    val amount = estimatedCostPerPerson
                        .parseRequiredAmount()
                        ?: return null

                    MonetaryAmount(
                        amount = amount,
                        currency = selectedCurrency,
                    )
                }

                policy = FoodPaymentPolicy.FOOD_ONLY

                payment = FitrZakatPayment.Food(
                    quantityPerPerson = FoodQuantity(
                        amount = quantity,
                        unit = unit,
                    ),
                    estimatedCostPerPerson = estimatedCost,
                )
            }

            FitrZakatFulfillment.CASH -> {

                if (
                    cashPermission != ConditionStatus.MET
                ) {
                    return null
                }

                val selectedCurrency =
                    currency ?: return null

                val amount = cashAmountPerPerson
                    .parseRequiredAmount()
                    ?: return null

                policy =
                    FoodPaymentPolicy.CASH_PERMITTED

                payment = FitrZakatPayment.Cash(
                    amountPerPerson = MonetaryAmount(
                        amount = amount,
                        currency = selectedCurrency,
                    ),
                )
            }
        }

        return FitrZakatInput(
            peopleCount = count,
            eligibility = eligibility,
            paymentPolicy = policy,
            payment = payment,
        )
    }

    companion object {

        internal fun from(
            input: FitrZakatInput,
        ): FitrZakatForm =

            when (val payment = input.payment) {

                is FitrZakatPayment.Food -> {

                    FitrZakatForm(
                        peopleCount =
                            input.peopleCount.toString(),

                        eligibility = input.eligibility,

                        fulfillment =
                            FitrZakatFulfillment.FOOD,

                        foodUnit =
                            payment.quantityPerPerson.unit,

                        foodQuantityPerPerson =
                            payment.quantityPerPerson.amount
                                .toPlainString(),

                        estimatedCostPerPerson =
                            payment.estimatedCostPerPerson
                                ?.amount
                                ?.toPlainString()
                                .orEmpty(),
                    )
                }

                is FitrZakatPayment.Cash -> {

                    FitrZakatForm(
                        peopleCount =
                            input.peopleCount.toString(),

                        eligibility = input.eligibility,

                        fulfillment =
                            FitrZakatFulfillment.CASH,

                        cashPermission = if (
                            input.paymentPolicy ==
                            FoodPaymentPolicy.CASH_PERMITTED
                        ) {
                            ConditionStatus.MET
                        } else {
                            ConditionStatus.NOT_MET
                        },

                        cashAmountPerPerson =
                            payment.amountPerPerson.amount
                                .toPlainString(),
                    )
                }
            }
    }
}