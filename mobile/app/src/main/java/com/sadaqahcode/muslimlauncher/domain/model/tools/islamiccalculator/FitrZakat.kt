package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

sealed interface FitrZakatPayment {

    data class Food(
        val quantityPerPerson: FoodQuantity,

        // Optional cost estimate, not a cash obligation.
        val estimatedCostPerPerson: MonetaryAmount? = null,
    ) : FitrZakatPayment

    data class Cash(
        val amountPerPerson: MonetaryAmount,
    ) : FitrZakatPayment
}

data class FitrZakatInput(
    val peopleCount: Int,
    val eligibility: ConditionStatus,
    val paymentPolicy: FoodPaymentPolicy,
    val payment: FitrZakatPayment,
)

sealed interface FitrZakatResult {

    val peopleCount: Int

    data class Food(
        override val peopleCount: Int,
        val quantityPerPerson: FoodQuantity,
        val totalQuantity: FoodQuantity,
        val estimatedTotalCost: MonetaryAmount?,
    ) : FitrZakatResult

    data class Cash(
        override val peopleCount: Int,
        val amountPerPerson: MonetaryAmount,
        val totalAmount: MonetaryAmount,
    ) : FitrZakatResult
}