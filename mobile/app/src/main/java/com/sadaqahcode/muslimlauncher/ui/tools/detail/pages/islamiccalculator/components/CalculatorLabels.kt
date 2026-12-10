package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodQuantity
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.MonetaryAmount
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.runtime.Composable
import java.math.BigDecimal

// ──────────────────────────────────────────────
// Conditions
// ──────────────────────────────────────────────

@Composable
internal fun ConditionStatus.calculatorConditionLabel(
    language: String,
): String =
    when (this) {

        ConditionStatus.MET ->
            stringResource(R.string.calculator_yes)

        ConditionStatus.NOT_MET ->
            stringResource(R.string.calculator_no)

        ConditionStatus.UNKNOWN ->
            stringResource(R.string.calculator_not_sure)
    }

// ──────────────────────────────────────────────
// Food units
// ──────────────────────────────────────────────

@Composable
internal fun FoodUnit.calculatorUnitLabel(
    language: String,
): String =
    when (this) {

        FoodUnit.KILOGRAM ->
            stringResource(R.string.calculator_kilogram_kg)

        FoodUnit.LITER ->
            stringResource(R.string.calculator_liter_l)

        FoodUnit.SA ->
            stringResource(R.string.calculator_sa)

        FoodUnit.MUDD ->
            stringResource(R.string.calculator_mudd)
    }

@Composable
internal fun FoodUnit.calculatorUnitSymbol(
    language: String,
): String =
    when (this) {

        FoodUnit.KILOGRAM -> "kg"

        FoodUnit.LITER -> "L"

        FoodUnit.SA,
        FoodUnit.MUDD,
            -> calculatorUnitLabel(language)
    }

// ──────────────────────────────────────────────
// Quantity formatting
// ──────────────────────────────────────────────

@Composable
internal fun FoodQuantity.formatCalculatorQuantity(
    language: String,
): String {

    val quantity = formatCalculatorNumber(
        amount = amount,
        language = language,
    )

    val symbol = unit.calculatorUnitSymbol(
        language,
    )

    return "$quantity $symbol"
}

internal fun MonetaryAmount.formatCalculatorAmount(
    language: String,
): String =
    formatCalculatorMoney(
        amount = amount,
        currency = currency,
        language = language,
    )

internal fun Int.formatCalculatorCount(
    language: String,
): String =
    formatCalculatorNumber(
        amount = BigDecimal.valueOf(toLong()),
        language = language,
    )

// ──────────────────────────────────────────────
// Shared labels
// ──────────────────────────────────────────────

@Composable
internal fun calculatorFoodLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food)

@Composable
internal fun calculatorCashLabel(
    language: String,
): String =
    stringResource(R.string.calculator_money)

@Composable
internal fun calculatorFoodUnitLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food_unit)

@Composable
internal fun calculatorPeopleCountLabel(
    language: String,
): String =
    stringResource(R.string.calculator_number_of_people)

@Composable
internal fun calculatorQuantityPerPersonLabel(
    language: String,
): String =
    stringResource(R.string.calculator_quantity_per_person)

@Composable
internal fun calculatorAmountPerPersonLabel(
    language: String,
): String =
    stringResource(R.string.calculator_amount_per_person)

@Composable
internal fun calculatorFulfillmentLabel(
    language: String,
): String =
    stringResource(R.string.calculator_form_of_fulfillment)

@Composable
internal fun calculatorEstimatedCostLabel(
    language: String,
): String =
    stringResource(R.string.calculator_estimated_cost)

@Composable
internal fun calculatorFoodCostNotice(
    language: String,
): String =
    stringResource(R.string.calculator_the_estimated_food_cost_is_not)

@Composable
internal fun calculatorCashPermissionLabel(
    language: String,
): String =
    stringResource(R.string.calculator_does_the_method_you_follow_permit)

@Composable
internal fun calculatorCashNotPermittedLabel(
    language: String,
): String =
    stringResource(R.string.calculator_payment_in_money_is_not_permitted)

@Composable
internal fun calculatorCashPermissionUnknownLabel(
    language: String,
): String =
    stringResource(R.string.calculator_confirm_whether_your_applicable_method_permits)

@Composable
internal fun calculatorInvalidParametersLabel(
    language: String,
): String =
    stringResource(R.string.calculator_check_the_entered_amounts_and_parameters)