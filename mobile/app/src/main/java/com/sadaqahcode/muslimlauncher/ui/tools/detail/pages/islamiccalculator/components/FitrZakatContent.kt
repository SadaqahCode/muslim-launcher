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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FitrZakatForm
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FitrZakatFulfillment
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.fitrZakatFoodUnits
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
internal fun FitrZakatContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.fitrZakatForm

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        FitrZakatResultContent(
            result = state.fitrZakatResult,
            form = form,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Eligibility
        // ──────────────────────────────────────

        CalculatorSection(
            title = fitrZakatEligibilitySectionLabel(
                language,
            ),
            description = fitrZakatEligibilityDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.peopleCount,
                onValueChange = { value ->

                    actions.onFitrZakatFormChange(
                        form.copy(
                            peopleCount = value,
                        ),
                    )
                },
                label = calculatorPeopleCountLabel(
                    language,
                ),
                language = language,
                colors = colors,
                integerOnly = true,
            )

            CalculatorConditionSelector(
                title = fitrZakatEligibilityQuestion(
                    language,
                ),
                selected = form.eligibility,
                onSelect = { status ->

                    actions.onFitrZakatFormChange(
                        form.copy(
                            eligibility = status,
                        ),
                    )
                },
                language = language,
                colors = colors,
            )
        }

        // ──────────────────────────────────────
        // Fulfillment
        // ──────────────────────────────────────

        CalculatorSection(
            title = calculatorFulfillmentLabel(
                language,
            ),
            description = fitrZakatFulfillmentDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = fitrZakatFulfillmentMethodLabel(
                    language,
                ),

                options = FitrZakatFulfillment
                    .values()
                    .toList(),

                selected = form.fulfillment,

                optionLabel = {

                    when (it) {

                        FitrZakatFulfillment.FOOD ->
                            calculatorFoodLabel(language)

                        FitrZakatFulfillment.CASH ->
                            calculatorCashLabel(language)
                    }
                },

                onSelect = { fulfillment ->

                    if (fulfillment != form.fulfillment) {

                        actions.onFitrZakatFormChange(
                            form.copy(
                                fulfillment = fulfillment,
                            ),
                        )
                    }
                },

                colors = colors,
            )

            when (form.fulfillment) {

                FitrZakatFulfillment.FOOD -> {

                    FitrZakatFoodFields(
                        state = state,
                        language = language,
                        actions = actions,
                        colors = colors,
                    )
                }

                FitrZakatFulfillment.CASH -> {

                    FitrZakatCashFields(
                        state = state,
                        language = language,
                        actions = actions,
                        colors = colors,
                    )
                }
            }
        }

        // ──────────────────────────────────────
        // Optional food cost estimate
        // ──────────────────────────────────────

        if (
            form.fulfillment ==
            FitrZakatFulfillment.FOOD
        ) {

            FitrZakatFoodCostSection(
                state = state,
                language = language,
                actions = actions,
                colors = colors,
            )
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.FITR_ZAKAT,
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
private fun FitrZakatFoodFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fitrZakatForm

    val selectedUnit = form.effectiveFoodUnit(
        preferredUnit =
            state.preferences.preferredFoodUnit,
    )

    CalculatorOptionSelector(
        title = calculatorFoodUnitLabel(language),

        options = fitrZakatFoodUnits,

        selected = selectedUnit,

        optionLabel = {
            it.calculatorUnitLabel(language)
        },

        onSelect = { unit ->

            if (unit != selectedUnit) {

                actions.onFitrZakatFormChange(
                    form.copy(
                        foodUnit = unit,
                        foodQuantityPerPerson = "",
                        estimatedCostPerPerson = "",
                    ),
                )

                actions.onFoodUnitChange(unit)
            }
        },

        colors = colors,
    )

    if (selectedUnit == FoodUnit.SA) {

        Text(
            text = fitrZakatOneSaDescription(
                language,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
        )

    } else {

        CalculatorAmountField(
            value = form.foodQuantityPerPerson,

            onValueChange = { value ->

                actions.onFitrZakatFormChange(
                    form.copy(
                        foodUnit = selectedUnit,
                        foodQuantityPerPerson = value,
                    ),
                )
            },

            label = "${calculatorQuantityPerPersonLabel(language)}" +
                    " (${selectedUnit.calculatorUnitSymbol(language)})",

            language = language,
            colors = colors,

            supportingText =
                fitrZakatFoodQuantityDescription(
                    language,
                ),
        )
    }
}

// ──────────────────────────────────────────────
// Cash fulfillment
// ──────────────────────────────────────────────

@Composable
private fun FitrZakatCashFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fitrZakatForm

    val currency = state.currency

    CalculatorConditionSelector(
        title = calculatorCashPermissionLabel(
            language,
        ),

        selected = form.cashPermission,

        onSelect = { status ->

            actions.onFitrZakatFormChange(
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
                text =
                    calculatorCashPermissionUnknownLabel(
                        language,
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        ConditionStatus.MET -> {

            CalculatorAmountField(
                value = form.cashAmountPerPerson,

                onValueChange = { value ->

                    actions.onFitrZakatFormChange(
                        form.copy(
                            cashAmountPerPerson = value,
                        ),
                    )
                },

                label = calculatorAmountPerPersonLabel(
                    language,
                ).withFitrCurrency(
                    currency?.currencyCode,
                ),

                language = language,
                colors = colors,

                enabled =
                    currency != null &&
                            !state.isPreferencesLoading,

                supportingText =
                    fitrZakatCashAmountDescription(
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
private fun FitrZakatFoodCostSection(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fitrZakatForm

    val currency = state.currency

    CalculatorSection(
        title = calculatorEstimatedCostLabel(language),

        description = calculatorFoodCostNotice(
            language,
        ),

        colors = colors,
    ) {

        CalculatorAmountField(
            value = form.estimatedCostPerPerson,

            onValueChange = { value ->

                actions.onFitrZakatFormChange(
                    form.copy(
                        estimatedCostPerPerson = value,
                    ),
                )
            },

            label = fitrZakatCostPerPersonLabel(
                language,
            ).withFitrCurrency(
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
private fun FitrZakatResultContent(
    result: CalculationResult<FitrZakatResult>?,
    form: FitrZakatForm,
    language: String,
    colors: ColorScheme,
) {

    when (result) {

        null -> {

            val description = when {

                form.fulfillment ==
                        FitrZakatFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.NOT_MET -> {

                    calculatorCashNotPermittedLabel(
                        language,
                    )
                }

                form.fulfillment ==
                        FitrZakatFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.UNKNOWN -> {

                    calculatorCashPermissionUnknownLabel(
                        language,
                    )
                }

                else ->
                    calculatorIncompleteLabel(language)
            }

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = description,
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            FitrZakatCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            FitrZakatCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
                estimated = true,
            )
        }

        is CalculationResult.NotDue -> {

            CalculatorResultCard(
                title = fitrZakatNotDueLabel(language),

                value = null,

                description =
                    fitrZakatNotDueDescription(
                        language,
                    ),

                colors = colors,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description =
                    fitrZakatEligibilityUnknownLabel(
                        language,
                    ),

                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .fitrZakatErrorLabel(language),

                colors = colors,

                isError = true,
            )
        }

        is CalculationResult.Unsupported -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description =
                    calculatorUnsupportedLabel(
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
private fun FitrZakatCalculatedCard(
    result: FitrZakatResult,
    language: String,
    colors: ColorScheme,
    estimated: Boolean = false,
) {

    val title = if (estimated) {

        fitrZakatEstimatedResultLabel(language)

    } else {

        fitrZakatResultLabel(language)
    }

    when (result) {

        is FitrZakatResult.Food -> {

            val breakdown = buildList {

                add(
                    calculatorPeopleCountLabel(language) to
                            result.peopleCount
                                .formatCalculatorCount(language),
                )

                add(
                    calculatorQuantityPerPersonLabel(language) to
                            result.quantityPerPerson
                                .formatCalculatorQuantity(language),
                )

                add(
                    calculatorFulfillmentLabel(language) to
                            calculatorFoodLabel(language),
                )

                result.estimatedTotalCost?.let { cost ->

                    add(
                        calculatorEstimatedCostLabel(language) to
                                cost.formatCalculatorAmount(
                                    language,
                                ),
                    )
                }
            }

            val description = if (estimated) {

                fitrZakatEstimateNotice(language)

            } else if (
                result.estimatedTotalCost != null
            ) {

                calculatorFoodCostNotice(language)

            } else {

                null
            }

            CalculatorResultCard(
                title = title,

                value = result.totalQuantity
                    .formatCalculatorQuantity(language),

                description = description,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }

        is FitrZakatResult.Cash -> {

            val breakdown = listOf(

                calculatorPeopleCountLabel(language) to
                        result.peopleCount
                            .formatCalculatorCount(language),

                calculatorAmountPerPersonLabel(language) to
                        result.amountPerPerson
                            .formatCalculatorAmount(language),

                calculatorFulfillmentLabel(language) to
                        calculatorCashLabel(language),
            )

            CalculatorResultCard(
                title = title,

                value = result.totalAmount
                    .formatCalculatorAmount(language),

                description = if (estimated) {

                    fitrZakatEstimateNotice(language)

                } else {

                    fitrZakatCashResultDescription(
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
// Currency label
// ──────────────────────────────────────────────

private fun String.withFitrCurrency(
    currencyCode: String?,
): String =
    if (currencyCode.isNullOrBlank()) {
        this
    } else {
        "$this ($currencyCode)"
    }

// ──────────────────────────────────────────────
// Eligibility labels
// ──────────────────────────────────────────────

@Composable
private fun fitrZakatEligibilitySectionLabel(
    language: String,
): String =
    stringResource(R.string.calculator_eligibility)

@Composable
private fun fitrZakatEligibilityQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_are_the_conditions_for_zakat_al)

@Composable
private fun fitrZakatEligibilityDescription(
    language: String,
): String =
    stringResource(R.string.calculator_include_only_people_whose_zakat_al)

// ──────────────────────────────────────────────
// Fulfillment labels
// ──────────────────────────────────────────────

@Composable
private fun fitrZakatFulfillmentMethodLabel(
    language: String,
): String =
    stringResource(R.string.calculator_how_will_you_fulfill_it)

@Composable
private fun fitrZakatFulfillmentDescription(
    language: String,
): String =
    stringResource(R.string.calculator_the_supported_food_calculation_is_based)

@Composable
private fun fitrZakatOneSaDescription(
    language: String,
): String =
    stringResource(R.string.calculator_1_sa_of_food_per_person)

@Composable
private fun fitrZakatFoodQuantityDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_the_applicable_equivalent_of_one)

@Composable
private fun fitrZakatCashAmountDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_the_applicable_zakat_al_fitr)

@Composable
private fun fitrZakatCostPerPersonLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food_cost_per_person)

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

@Composable
private fun fitrZakatResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_total_zakat_al_fitr)

@Composable
private fun fitrZakatEstimatedResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_estimated_zakat_al_fitr)

@Composable
private fun fitrZakatEstimateNotice(
    language: String,
): String =
    stringResource(R.string.calculator_an_estimate_not_a_confirmed_obligation)

@Composable
private fun fitrZakatCashResultDescription(
    language: String,
): String =
    stringResource(R.string.calculator_based_on_the_entered_amount_and)

@Composable
private fun fitrZakatNotDueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakat_al_fitr_not_due)

@Composable
private fun fitrZakatNotDueDescription(
    language: String,
): String =
    stringResource(R.string.calculator_the_conditions_of_obligation_are_not)

@Composable
private fun fitrZakatEligibilityUnknownLabel(
    language: String,
): String =
    stringResource(R.string.calculator_confirm_the_conditions_of_obligation_before)

// ──────────────────────────────────────────────
// Validation labels
// ──────────────────────────────────────────────

@Composable
private fun CalculationReason.fitrZakatErrorLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.INVALID_QUANTITY ->
            stringResource(R.string.calculator_the_number_of_people_must_be)

        CalculationReason.PAYMENT_NOT_PERMITTED ->
            calculatorCashNotPermittedLabel(
                language,
            )

        else ->
            calculatorInvalidParametersLabel(
                language,
            )
    }