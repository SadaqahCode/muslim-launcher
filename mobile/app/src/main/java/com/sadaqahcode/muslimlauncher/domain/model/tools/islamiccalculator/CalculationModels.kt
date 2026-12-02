package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

import java.math.BigDecimal
import java.util.Currency

enum class ConditionStatus {
    MET,
    NOT_MET,
    UNKNOWN,
}

enum class FoodUnit {
    KILOGRAM,
    LITER,
    SA,
    MUDD,
}

data class FoodQuantity(
    val amount: BigDecimal,
    val unit: FoodUnit,
)

data class MonetaryAmount(
    val amount: BigDecimal,
    val currency: Currency,
)

enum class FoodPaymentPolicy {
    FOOD_ONLY,
    CASH_PERMITTED,
}

enum class CalculationReason {
    INVALID_AMOUNT,
    INVALID_QUANTITY,
    INVALID_PARAMETER,
    INVALID_NISAB,
    INCOMPATIBLE_CURRENCY,
    MISSING_PARAMETER,

    BELOW_NISAB,
    HAUL_NOT_MET,
    ELIGIBILITY_NOT_MET,
    ELIGIBILITY_UNKNOWN,

    QADA_REQUIRED,
    PAYMENT_NOT_PERMITTED,
    UNABLE_TO_FULFILL,
    UNSUPPORTED_CONDITION,

    MONTHLY_PROJECTION,
}

sealed interface CalculationResult<out T> {

    data class Calculated<T>(
        val value: T,
    ) : CalculationResult<T>

    data class Estimated<T>(
        val value: T,
        val reason: CalculationReason,
    ) : CalculationResult<T>

    data class NotDue<T>(
        val reason: CalculationReason,
        val details: T? = null,
    ) : CalculationResult<T>

    data class Undetermined(
        val reason: CalculationReason,
    ) : CalculationResult<Nothing>

    data class Invalid(
        val reason: CalculationReason,
    ) : CalculationResult<Nothing>

    data class Unsupported(
        val reason: CalculationReason,
    ) : CalculationResult<Nothing>
}