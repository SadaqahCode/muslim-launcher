package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

enum class FidyaCondition {
    OLD_AGE,
    PERMANENT_INABILITY,
    TEMPORARY_ILLNESS,
    TRAVEL,
    OTHER,
    UNKNOWN,
}

sealed interface FidyaPayment {

    data class Feeding(
        val quantityPerDay: FoodQuantity? = null,
        val estimatedCostPerDay: MonetaryAmount? = null,
    ) : FidyaPayment

    data class Cash(
        val amountPerDay: MonetaryAmount,
    ) : FidyaPayment
}

data class FidyaInput(
    val condition: FidyaCondition,
    val missedDays: Int,

    val financialAbility: ConditionStatus,

    val paymentPolicy: FoodPaymentPolicy,
    val payment: FidyaPayment,
)

sealed interface FidyaResult {

    val missedDays: Int
    val feedingCount: Int

    data class Feeding(
        override val missedDays: Int,
        override val feedingCount: Int,

        val quantityPerDay: FoodQuantity?,
        val totalQuantity: FoodQuantity?,

        val estimatedTotalCost: MonetaryAmount?,
    ) : FidyaResult

    data class Cash(
        override val missedDays: Int,
        override val feedingCount: Int,

        val amountPerDay: MonetaryAmount,
        val totalAmount: MonetaryAmount,
    ) : FidyaResult
}