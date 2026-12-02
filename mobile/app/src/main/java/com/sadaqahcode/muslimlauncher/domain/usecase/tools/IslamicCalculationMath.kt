package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency

// Currency rounding is an application policy, not a fiqh rule.

internal val zakatRate = BigDecimal("0.025")

internal val monthsPerYear = BigDecimal("12")

internal fun BigDecimal.isPositive(): Boolean =
    signum() > 0

internal fun BigDecimal.isNegative(): Boolean =
    signum() < 0

internal fun Currency.isSupportedMoney(): Boolean =
    defaultFractionDigits >= 0

internal fun BigDecimal.payable(
    currency: Currency,
): BigDecimal =
    setScale(
        currency.defaultFractionDigits,
        RoundingMode.CEILING,
    )

internal fun BigDecimal.estimate(
    currency: Currency,
): BigDecimal =
    setScale(
        currency.defaultFractionDigits,
        RoundingMode.HALF_UP,
    )

internal fun MonetaryAmount.isValidCost(): Boolean =
    currency.isSupportedMoney() &&
            amount.isPositive()

internal fun MonetaryAmount.total(
    count: Int,
    payable: Boolean = false,
): MonetaryAmount {
    val value = amount.multiply(
        BigDecimal.valueOf(count.toLong()),
    )

    return copy(
        amount = if (payable) {
            value.payable(currency)
        } else {
            value.estimate(currency)
        },
    )
}

internal fun FoodQuantity.total(
    count: Int,
): FoodQuantity =
    copy(
        amount = amount.multiply(
            BigDecimal.valueOf(count.toLong()),
        ),
    )