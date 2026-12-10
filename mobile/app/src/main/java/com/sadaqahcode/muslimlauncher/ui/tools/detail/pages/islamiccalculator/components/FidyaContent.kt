package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaCondition
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FidyaForm
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FidyaFulfillment
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
internal fun FidyaContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.fidyaForm

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        FidyaResultContent(
            result = state.fidyaResult,
            form = form,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Fasting information
        // ──────────────────────────────────────

        CalculatorSection(
            title = fidyaFastingInformationLabel(language),
            description = fidyaScopeDescription(language),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = fidyaConditionLabel(language),

                options = FidyaCondition
                    .values()
                    .toList(),

                selected = form.condition,

                optionLabel = {
                    it.fidyaConditionLabel(language)
                },

                onSelect = { condition ->

                    if (condition != form.condition) {

                        actions.onFidyaFormChange(
                            form.copy(
                                condition = condition,
                                financialAbility =
                                    ConditionStatus.UNKNOWN,
                            ),
                        )
                    }
                },

                colors = colors,
            )

            CalculatorAmountField(
                value = form.missedDays,

                onValueChange = { value ->

                    actions.onFidyaFormChange(
                        form.copy(
                            missedDays = value,
                        ),
                    )
                },

                label = fidyaMissedDaysLabel(language),

                language = language,
                colors = colors,
                integerOnly = true,
            )
        }

        // ──────────────────────────────────────
        // Financial ability
        // ──────────────────────────────────────

        if (form.isSupportedCondition) {

            CalculatorSection(
                title = fidyaFinancialAbilityLabel(
                    language,
                ),
                colors = colors,
            ) {

                CalculatorConditionSelector(
                    title = fidyaFinancialAbilityQuestion(
                        language,
                    ),

                    selected = form.financialAbility,

                    onSelect = { status ->

                        actions.onFidyaFormChange(
                            form.copy(
                                financialAbility = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )

                if (
                    form.financialAbility ==
                    ConditionStatus.NOT_MET
                ) {

                    Text(
                        text = fidyaUnableDescription(
                            language,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        // ──────────────────────────────────────
        // Fulfillment
        // ──────────────────────────────────────

        if (form.canConfigureFulfillment) {

            CalculatorSection(
                title = calculatorFulfillmentLabel(
                    language,
                ),
                description = fidyaFulfillmentDescription(
                    language,
                ),
                colors = colors,
            ) {

                CalculatorOptionSelector(
                    title = fidyaFulfillmentQuestion(
                        language,
                    ),

                    options = FidyaFulfillment
                        .values()
                        .toList(),

                    selected = form.fulfillment,

                    optionLabel = {

                        when (it) {

                            FidyaFulfillment.FEEDING ->
                                fidyaFeedingLabel(language)

                            FidyaFulfillment.CASH ->
                                calculatorCashLabel(language)
                        }
                    },

                    onSelect = { fulfillment ->

                        actions.onFidyaFormChange(
                            form.copy(
                                fulfillment = fulfillment,
                            ),
                        )
                    },

                    colors = colors,
                )

                when (form.fulfillment) {

                    FidyaFulfillment.FEEDING -> {

                        FidyaFoodFields(
                            state = state,
                            language = language,
                            actions = actions,
                            colors = colors,
                        )
                    }

                    FidyaFulfillment.CASH -> {

                        FidyaCashFields(
                            state = state,
                            language = language,
                            actions = actions,
                            colors = colors,
                        )
                    }
                }
            }

            // Optional monetary estimate for feeding.

            if (
                form.fulfillment ==
                FidyaFulfillment.FEEDING
            ) {

                FidyaFoodCostSection(
                    state = state,
                    language = language,
                    actions = actions,
                    colors = colors,
                )
            }
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.FIDYA,
                )
            },
            colors = ButtonDefaults.textButtonColors(
                contentColor = lcColors.onSurface,
            ),
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(
                text = calculatorResetLabel(language),
            )
        }
    }
}

// ──────────────────────────────────────────────
// Food fulfillment
// ──────────────────────────────────────────────

@Composable
private fun FidyaFoodFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fidyaForm

    val selectedUnit = form.effectiveFoodUnit(
        preferredUnit =
            state.preferences.preferredFoodUnit,
    )

    Text(
        text = fidyaFoodQuantityDescription(language),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
    )

    CalculatorOptionSelector(
        title = calculatorFoodUnitLabel(language),

        options = FoodUnit
            .values()
            .toList(),

        selected = selectedUnit,

        optionLabel = {
            it.calculatorUnitLabel(language)
        },

        onSelect = { unit ->

            if (unit != selectedUnit) {

                actions.onFidyaFormChange(
                    form.copy(
                        foodUnit = unit,
                        foodQuantityPerDay = "",
                        estimatedCostPerDay = "",
                    ),
                )

                actions.onFoodUnitChange(unit)
            }
        },

        colors = colors,
    )

    val unitSymbol = selectedUnit
        ?.calculatorUnitSymbol(language)

    CalculatorAmountField(
        value = form.foodQuantityPerDay,

        onValueChange = { value ->

            actions.onFidyaFormChange(
                form.copy(
                    foodUnit = selectedUnit,
                    foodQuantityPerDay = value,
                ),
            )
        },

        label = fidyaQuantityPerDayLabel(
            language,
        ).withFidyaUnit(unitSymbol),

        language = language,
        colors = colors,

        enabled = selectedUnit != null,

        optional = true,
    )
}

// ──────────────────────────────────────────────
// Cash fulfillment
// ──────────────────────────────────────────────

@Composable
private fun FidyaCashFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fidyaForm

    val currency = state.currency

    CalculatorConditionSelector(
        title = calculatorCashPermissionLabel(
            language,
        ),

        selected = form.cashPermission,

        onSelect = { status ->

            actions.onFidyaFormChange(
                form.copy(
                    cashPermission = status,
                ),
            )
        },

        language = language,
        colors = colors,
    )

    when (form.cashPermission) {

        ConditionStatus.NOT_MET -> {

            Text(
                text = calculatorCashNotPermittedLabel(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        ConditionStatus.UNKNOWN -> {

            Text(
                text = calculatorCashPermissionUnknownLabel(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        ConditionStatus.MET -> {

            CalculatorAmountField(
                value = form.cashAmountPerDay,

                onValueChange = { value ->

                    actions.onFidyaFormChange(
                        form.copy(
                            cashAmountPerDay = value,
                        ),
                    )
                },

                label = fidyaAmountPerDayLabel(
                    language,
                ).withFidyaUnit(
                    currency?.currencyCode,
                ),

                language = language,
                colors = colors,

                enabled =
                    currency != null &&
                            !state.isPreferencesLoading,

                supportingText =
                    fidyaCashAmountDescription(
                        language,
                    ),
            )
        }
    }
}

// ──────────────────────────────────────────────
// Optional food cost estimate
// ──────────────────────────────────────────────

@Composable
private fun FidyaFoodCostSection(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fidyaForm

    val currency = state.currency

    CalculatorSection(
        title = calculatorEstimatedCostLabel(language),

        description = calculatorFoodCostNotice(
            language,
        ),

        colors = colors,
    ) {

        CalculatorAmountField(
            value = form.estimatedCostPerDay,

            onValueChange = { value ->

                actions.onFidyaFormChange(
                    form.copy(
                        estimatedCostPerDay = value,
                    ),
                )
            },

            label = fidyaCostPerDayLabel(
                language,
            ).withFidyaUnit(
                currency?.currencyCode,
            ),

            language = language,
            colors = colors,

            optional = true,

            enabled =
                currency != null &&
                        !state.isPreferencesLoading,
        )
    }
}

// ──────────────────────────────────────────────
// Result states
// ──────────────────────────────────────────────

@Composable
private fun FidyaResultContent(
    result: CalculationResult<FidyaResult>?,
    form: FidyaForm,
    language: String,
    colors: ColorScheme,
) {

    when (result) {

        null -> {

            val description = when {

                form.missedDays.isBlank() ->

                    calculatorIncompleteLabel(
                        language,
                    )

                form.canConfigureFulfillment &&
                        form.fulfillment ==
                        FidyaFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.NOT_MET ->

                    calculatorCashNotPermittedLabel(
                        language,
                    )

                form.canConfigureFulfillment &&
                        form.fulfillment ==
                        FidyaFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.UNKNOWN ->

                    calculatorCashPermissionUnknownLabel(
                        language,
                    )

                else ->

                    calculatorIncompleteLabel(
                        language,
                    )
            }

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = description,
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            FidyaCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            FidyaCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
                estimated = true,
            )
        }

        is CalculationResult.NotDue -> {

            val requiresQada =
                result.reason ==
                        CalculationReason.QADA_REQUIRED

            CalculatorResultCard(
                title = if (requiresQada) {

                    fidyaQadaRequiredLabel(
                        language,
                    )

                } else {

                    fidyaNotDueLabel(
                        language,
                    )
                },

                value = null,

                description = result.reason
                    .fidyaReasonLabel(language),

                colors = colors,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .fidyaReasonLabel(language),

                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .fidyaReasonLabel(language),

                colors = colors,

                isError = true,
            )
        }

        is CalculationResult.Unsupported -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = fidyaUnsupportedDescription(
                    language,
                ),

                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Calculated result
// ──────────────────────────────────────────────

@Composable
private fun FidyaCalculatedCard(
    result: FidyaResult,
    language: String,
    colors: ColorScheme,
    estimated: Boolean = false,
) {

    when (result) {

        is FidyaResult.Feeding -> {

            val breakdown = buildList {

                add(
                    fidyaMissedDaysLabel(language) to
                            result.missedDays
                                .formatCalculatorCount(
                                    language,
                                ),
                )

                add(
                    calculatorFulfillmentLabel(language) to
                            fidyaFeedingLabel(language),
                )

                result.quantityPerDay?.let { quantity ->

                    add(
                        fidyaQuantityPerDayLabel(language) to
                                quantity
                                    .formatCalculatorQuantity(
                                        language,
                                    ),
                    )
                }

                result.totalQuantity?.let { quantity ->

                    add(
                        fidyaTotalFoodLabel(language) to
                                quantity
                                    .formatCalculatorQuantity(
                                        language,
                                    ),
                    )
                }

                result.estimatedTotalCost?.let { cost ->

                    add(
                        calculatorEstimatedCostLabel(language) to
                                cost.formatCalculatorAmount(
                                    language,
                                ),
                    )
                }
            }

            val description = listOfNotNull(

                if (estimated) {
                    fidyaEstimateNotice(language)
                } else {
                    null
                },

                if (result.estimatedTotalCost != null) {
                    calculatorFoodCostNotice(language)
                } else {
                    null
                },

                ).joinToString("\n\n")
                .takeIf { it.isNotBlank() }

            CalculatorResultCard(
                title = if (estimated) {

                    fidyaEstimatedResultLabel(
                        language,
                    )

                } else {

                    fidyaFeedingCountLabel(
                        language,
                    )
                },

                value = fidyaFeedingCountValue(
                    count = result.feedingCount,
                    language = language,
                ),

                description = description,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }

        is FidyaResult.Cash -> {

            val breakdown = listOf(

                fidyaMissedDaysLabel(language) to
                        result.missedDays
                            .formatCalculatorCount(language),

                fidyaAmountPerDayLabel(language) to
                        result.amountPerDay
                            .formatCalculatorAmount(language),

                calculatorFulfillmentLabel(language) to
                        calculatorCashLabel(language),
            )

            CalculatorResultCard(
                title = if (estimated) {

                    fidyaEstimatedResultLabel(
                        language,
                    )

                } else {

                    fidyaTotalCashLabel(
                        language,
                    )
                },

                value = result.totalAmount
                    .formatCalculatorAmount(language),

                description = if (estimated) {

                    fidyaEstimateNotice(language)

                } else {

                    fidyaCashResultDescription(
                        language,
                    )
                },

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Label formatting
// ──────────────────────────────────────────────

private fun String.withFidyaUnit(
    unit: String?,
): String =
    if (unit.isNullOrBlank()) {
        this
    } else {
        "$this ($unit)"
    }

@Composable
private fun fidyaFeedingCountValue(
    count: Int,
    language: String,
): String {

    val value = count.formatCalculatorCount(
        language,
    )

    return pluralStringResource(R.plurals.calculator_fidya_feeding_count, count, value)
}

// ──────────────────────────────────────────────
// Fasting information labels
// ──────────────────────────────────────────────

@Composable
private fun fidyaFastingInformationLabel(
    language: String,
): String =
    stringResource(R.string.calculator_fasting_information)

@Composable
private fun fidyaScopeDescription(
    language: String,
): String =
    stringResource(R.string.calculator_this_calculator_supports_fidya_for_confirmed)

@Composable
private fun fidyaConditionLabel(
    language: String,
): String =
    stringResource(R.string.calculator_reason_for_missed_fasts)

@Composable
private fun FidyaCondition.fidyaConditionLabel(
    language: String,
): String =
    when (this) {

        FidyaCondition.OLD_AGE ->
            stringResource(R.string.calculator_unable_to_fast_due_to_old)

        FidyaCondition.PERMANENT_INABILITY ->
            stringResource(R.string.calculator_permanent_inability_to_fast)

        FidyaCondition.TEMPORARY_ILLNESS ->
            stringResource(R.string.calculator_temporary_illness)

        FidyaCondition.TRAVEL ->
            stringResource(R.string.calculator_travel)

        FidyaCondition.OTHER ->
            stringResource(R.string.calculator_other_condition)

        FidyaCondition.UNKNOWN ->
            stringResource(R.string.calculator_not_sure)
    }

@Composable
private fun fidyaMissedDaysLabel(
    language: String,
): String =
    stringResource(R.string.calculator_days_of_missed_fasting)

// ──────────────────────────────────────────────
// Financial ability labels
// ──────────────────────────────────────────────

@Composable
private fun fidyaFinancialAbilityLabel(
    language: String,
): String =
    stringResource(R.string.calculator_financial_ability)

@Composable
private fun fidyaFinancialAbilityQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_are_you_financially_able_to_fulfill)

@Composable
private fun fidyaUnableDescription(
    language: String,
): String =
    stringResource(R.string.calculator_financial_inability_may_have_different_rulings)

// ──────────────────────────────────────────────
// Fulfillment labels
// ──────────────────────────────────────────────

@Composable
private fun fidyaFulfillmentQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_how_will_you_fulfill_fidya)

@Composable
private fun fidyaFulfillmentDescription(
    language: String,
): String =
    stringResource(R.string.calculator_use_the_food_quantity_or_monetary)

@Composable
private fun fidyaFeedingLabel(
    language: String,
): String =
    stringResource(R.string.calculator_feeding)

@Composable
private fun fidyaFoodQuantityDescription(
    language: String,
): String =
    stringResource(R.string.calculator_food_quantity_is_optional_enter_the)

@Composable
private fun fidyaQuantityPerDayLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food_quantity_per_day)

@Composable
private fun fidyaAmountPerDayLabel(
    language: String,
): String =
    stringResource(R.string.calculator_fidya_amount_per_day)

@Composable
private fun fidyaCostPerDayLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food_cost_per_day)

@Composable
private fun fidyaCashAmountDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_the_applicable_fidya_amount_per)

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

@Composable
private fun fidyaFeedingCountLabel(
    language: String,
): String =
    stringResource(R.string.calculator_number_of_feedings)

@Composable
private fun fidyaTotalFoodLabel(
    language: String,
): String =
    stringResource(R.string.calculator_total_food_quantity)

@Composable
private fun fidyaTotalCashLabel(
    language: String,
): String =
    stringResource(R.string.calculator_total_fidya_amount)

@Composable
private fun fidyaEstimatedResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_estimated_fidya)

@Composable
private fun fidyaEstimateNotice(
    language: String,
): String =
    stringResource(R.string.calculator_an_estimate_not_a_confirmed_obligation)

@Composable
private fun fidyaCashResultDescription(
    language: String,
): String =
    stringResource(R.string.calculator_based_on_the_entered_amount_and)

@Composable
private fun fidyaQadaRequiredLabel(
    language: String,
): String =
    stringResource(R.string.calculator_make_up_fasting_required)

@Composable
private fun fidyaQadaDescription(
    language: String,
): String =
    stringResource(R.string.calculator_for_the_selected_temporary_condition_missed)

@Composable
private fun fidyaNotDueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_fidya_not_due)

@Composable
private fun fidyaEligibilityUnknownDescription(
    language: String,
): String =
    stringResource(R.string.calculator_confirm_the_reason_for_missed_fasts)

@Composable
private fun fidyaUnsupportedDescription(
    language: String,
): String =
    stringResource(R.string.calculator_this_condition_is_outside_the_supported)

@Composable
private fun fidyaInvalidDaysDescription(
    language: String,
): String =
    stringResource(R.string.calculator_the_number_of_days_must_be)

// ──────────────────────────────────────────────
// Calculation reasons
// ──────────────────────────────────────────────

@Composable
private fun CalculationReason.fidyaReasonLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.QADA_REQUIRED ->
            fidyaQadaDescription(language)

        CalculationReason.UNABLE_TO_FULFILL ->
            fidyaUnableDescription(language)

        CalculationReason.ELIGIBILITY_UNKNOWN ->
            fidyaEligibilityUnknownDescription(language)

        CalculationReason.ELIGIBILITY_NOT_MET ->
            fidyaNotDueLabel(language)

        CalculationReason.UNSUPPORTED_CONDITION ->
            fidyaUnsupportedDescription(language)

        CalculationReason.INVALID_QUANTITY ->
            fidyaInvalidDaysDescription(language)

        CalculationReason.PAYMENT_NOT_PERMITTED ->
            calculatorCashNotPermittedLabel(language)

        else ->
            calculatorInvalidParametersLabel(language)
    }